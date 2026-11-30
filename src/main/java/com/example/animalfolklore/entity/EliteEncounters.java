package com.example.animalfolklore.entity;

import com.example.animalfolklore.registry.ModEntities;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.jetbrains.annotations.Nullable;

/**
 * 상급 엘리트 만남: 바닐라 자연 생성(무게 추첨) 대신, 그 몹의 지역에 있는 플레이어 곁(16~32블록)에 직접 불러낸다.
 * <ul>
 *   <li>상급 엘리트: 지역에 머물면 마인크래프트 하루(20분)에 약 <b>2마리</b> (1~3마리).
 *       밤에만 나오는 몹은 어두운 동안(약 10분)에, 네더·깊은 동굴은 하루 내내 나눠서.</li>
 *   <li>같은 몹이 64블록 안에 이미 있으면 더 부르지 않는다 (한 마리씩).</li>
 *   <li>중간보스: 종류와 상관없이 한 사람에게 마크 사흘에 한 마리, 128블록 안에 이미 중간보스가 있으면 나오지 않는다.</li>
 *   <li>초보 보호: 마크 사흘(72000틱) 넘게 놀았거나 방어구 방어 10 이상이어야 나온다.</li>
 *   <li>엘리트(우미보즈·누에·아난시·켈피·트롤·늑대인간·닌겐)는 하루 네 마리쯤으로 종종 보인다 (늑대인간은 보름달 밤에 두 배).</li>
 *   <li>중간보스(필방·사흉·훔바바·가루다)는 그 지역에 머물러도 사흘에 한 번쯤. 라이주는 뇌우 칠 때만, 뇌우 치는 밤 한 번에 한 번쯤
 *       (사방신 제단의 중간보스 자리는 MidbossLair, 쓰러지면 7일 뒤).</li>
 *   <li>평화로움·창작·관전에서는 나오지 않는다. 주작의 화산 둥지 안 화서·살라만더는 구조물 생성 규칙을 그대로 따른다.</li>
 * </ul>
 */
public final class EliteEncounters {
    /** 하루에 만나는 수: 상급 엘리트 (기본값). */
    public static final double PER_DAY = 2.0;
    /** 엘리트: 종종 보인다. */
    public static final double ELITE_PER_DAY = 4.0;
    /** 중간보스: 며칠에 한 번 (사흘에 한 번쯤). */
    public static final double MIDBOSS_PER_DAY = 1.0 / 3.0;
    /** 살피는 간격 (틱). */
    private static final int INTERVAL = 100;
    /** 밤(몹이 나올 만큼 어두운 시간)의 길이와 하루의 길이 (틱). */
    private static final double NIGHT_TICKS = 10000.0, DAY_TICKS = 24000.0;
    private static final int MAX_NEARBY = 1;
    /** 중간보스는 종류와 상관없이 한 사람에게 마크 사흘에 한 마리만, 128블록 안에 이미 중간보스가 있으면 나오지 않는다. */
    private static final long MIDBOSS_COOLDOWN = 72000L;
    private static final String MIDBOSS_TAG = "animalfolklore_last_midboss";
    /** 초보 보호: 이 시간(마크 사흘)을 넘게 놀았거나 방어구 방어가 10 이상(철 갑옷 정도)이어야 상급 엘리트가 나온다. */
    private static final int GRACE_PLAY_TICKS = 72000, GRACE_ARMOR = 10;

    private enum Where { SURFACE, AIR, WATER, DEEP_WATER, CAVE, NETHER, NETHER_LAVA }

    private record Encounter(Supplier<? extends EntityType<? extends Mob>> type, ResourceKey<Level> dimension,
                             Set<ResourceKey<Biome>> biomes, Where where, boolean night, boolean stormBoost,
                             double perDay, java.util.function.Predicate<ServerPlayer> when) {
        Encounter(Supplier<? extends EntityType<? extends Mob>> type, ResourceKey<Level> dimension,
                  Set<ResourceKey<Biome>> biomes, Where where, boolean night, boolean stormBoost) {
            this(type, dimension, biomes, where, night, stormBoost, PER_DAY, p -> true);
        }
    }

    private static Set<ResourceKey<Biome>> biomes(String... ids) {
        return Stream.of(ids).map(id -> ResourceKey.create(Registries.BIOME, Identifier.withDefaultNamespace(id))).collect(Collectors.toSet());
    }

    private static final List<Encounter> ALL = List.of(
            // 주작: 화서·살라만더 (네더)
            new Encounter(ModEntities.FIRE_RAT, Level.NETHER, biomes("nether_wastes", "crimson_forest", "basalt_deltas"), Where.NETHER, false, false),
            new Encounter(ModEntities.SALAMANDER, Level.NETHER, biomes("nether_wastes", "basalt_deltas"), Where.NETHER_LAVA, false, false),
            // 주작의 중간보스 필방: 악지에 하루 한 번쯤 (자리는 화산 둥지, MidbossLair)
            new Encounter(com.example.animalfolklore.midboss.MidbossRegistry.BIFANG, Level.OVERWORLD, biomes("badlands", "eroded_badlands",
                    "wooded_badlands"), Where.AIR, false, false, MIDBOSS_PER_DAY, p -> true),
            // 백호: 불가사리(깊은 동굴, 어느 지역이든)·장산범(산)
            new Encounter(ModEntities.BULGASARI, Level.OVERWORLD, Set.of(), Where.CAVE, false, false),
            new Encounter(ModEntities.JANGSANBEOM, Level.OVERWORLD, biomes("meadow", "grove", "snowy_slopes", "jagged_peaks", "frozen_peaks",
                    "stony_peaks", "windswept_hills", "windswept_forest", "cherry_grove"), Where.SURFACE, true, false),
            // 현무: 드라우그(언 바닷가)·물귀신(물속)
            new Encounter(ModEntities.DRAUGR, Level.OVERWORLD, biomes("snowy_beach", "frozen_river", "snowy_plains", "ice_spikes",
                    "frozen_ocean", "deep_frozen_ocean"), Where.SURFACE, true, false),
            new Encounter(ModEntities.WATER_GHOST, Level.OVERWORLD, biomes("river", "frozen_river", "swamp", "mangrove_swamp", "ocean",
                    "cold_ocean", "lukewarm_ocean", "deep_ocean", "deep_cold_ocean", "deep_lukewarm_ocean"), Where.WATER, true, false),
            // 청룡: 라이주(중간보스, 들판·숲의 뇌우 치는 밤에만 드물게 · 자리는 하늘섬 아래 승천 연못)·하피(바람 부는 산)
            new Encounter(ModEntities.RAIJU, Level.OVERWORLD, biomes("plains", "sunflower_plains", "meadow", "savanna", "savanna_plateau",
                    "forest", "birch_forest", "taiga", "windswept_hills", "cherry_grove", "river"), Where.SURFACE, true, false, 1.0,
                    p -> p.level().isThundering() && p.level().getEntitiesOfClass(AzureDragonEntity.class, p.getBoundingBox().inflate(160)).isEmpty()),
            new Encounter(ModEntities.HARPY, Level.OVERWORLD, biomes("windswept_hills", "windswept_gravelly_hills", "windswept_forest",
                    "stony_peaks", "jagged_peaks", "stony_shore"), Where.AIR, true, false),
            // 우미보즈 (엘리트): 깊은 바다에서 배를 타거나 헤엄치는 사람 곁에, 밤에 2마리쯤
            new Encounter(com.example.animalfolklore.sea.SeaMobs.UMIBOZU, Level.OVERWORLD, biomes("deep_ocean", "deep_cold_ocean",
                    "deep_lukewarm_ocean", "deep_frozen_ocean", "warm_ocean"), Where.DEEP_WATER, true, false, ELITE_PER_DAY,
                    p -> p.isInWater() || p.getVehicle() instanceof net.minecraft.world.entity.vehicle.boat.AbstractBoat),
            // 세계의 엘리트 요괴 (하루 두 마리쯤): 누에·아난시·켈피·트롤·늑대인간(보름달엔 두 배)·닌겐
            new Encounter(com.example.animalfolklore.legend.LegendRegistry.NUE, Level.OVERWORLD, biomes("forest", "flower_forest", "birch_forest", "old_growth_birch_forest", "dark_forest",
                    "cherry_grove", "bamboo_jungle"), Where.AIR, true, false, ELITE_PER_DAY, p -> true),
            new Encounter(com.example.animalfolklore.legend.LegendRegistry.ANANSI, Level.OVERWORLD, biomes("savanna", "savanna_plateau", "windswept_savanna", "jungle", "sparse_jungle",
                    "bamboo_jungle"), Where.SURFACE, true, false, ELITE_PER_DAY, p -> true),
            new Encounter(com.example.animalfolklore.legend.LegendRegistry.KELPIE, Level.OVERWORLD, biomes("river", "frozen_river", "swamp", "mangrove_swamp", "beach", "stony_shore"),
                    Where.SURFACE, false, false, ELITE_PER_DAY, p -> true),
            new Encounter(com.example.animalfolklore.legend.LegendRegistry.TROLL, Level.OVERWORLD, biomes("windswept_hills", "windswept_gravelly_hills", "windswept_forest", "stony_peaks",
                    "jagged_peaks", "frozen_peaks", "grove", "snowy_slopes", "old_growth_spruce_taiga", "old_growth_pine_taiga"), Where.SURFACE, true, false, ELITE_PER_DAY, p -> true),
            new Encounter(com.example.animalfolklore.legend.LegendRegistry.WEREWOLF, Level.OVERWORLD, biomes("forest", "birch_forest", "dark_forest", "taiga", "snowy_taiga",
                    "old_growth_spruce_taiga", "old_growth_pine_taiga"), Where.SURFACE, true, false, ELITE_PER_DAY, p -> true),
            new Encounter(com.example.animalfolklore.legend.LegendRegistry.WEREWOLF, Level.OVERWORLD, biomes("forest", "birch_forest", "dark_forest", "taiga", "snowy_taiga",
                    "old_growth_spruce_taiga", "old_growth_pine_taiga"), Where.SURFACE, true, false, ELITE_PER_DAY, p -> com.example.animalfolklore.legend.LegendRegistry.fullMoon(p.level())),
            new Encounter(com.example.animalfolklore.legend.LegendRegistry.NINGEN, Level.OVERWORLD, biomes("frozen_ocean", "deep_frozen_ocean", "cold_ocean", "deep_cold_ocean"),
                    Where.DEEP_WATER, true, false, ELITE_PER_DAY,
                    p -> p.isInWater() || p.getVehicle() instanceof net.minecraft.world.entity.vehicle.boat.AbstractBoat),
            // 전설의 괴수 (상급 엘리트, 하루 네 마리쯤): 로크(낮 하늘)·모켈레음벰베(물가)·바실리스크·코카트리스(밤)·와이번(산)
            new Encounter(com.example.animalfolklore.beast.BeastRegistry.ROC, Level.OVERWORLD, biomes("desert", "badlands", "eroded_badlands", "wooded_badlands", "windswept_hills",
                    "windswept_gravelly_hills", "stony_peaks", "jagged_peaks"), Where.AIR, false, false, PER_DAY, p -> com.example.animalfolklore.beast.BeastRegistry.isDay(p.level())),
            new Encounter(com.example.animalfolklore.beast.BeastRegistry.MOKELE_MBEMBE, Level.OVERWORLD, biomes("swamp", "mangrove_swamp", "jungle", "sparse_jungle", "river"),
                    Where.SURFACE, false, false, PER_DAY, p -> true),
            new Encounter(com.example.animalfolklore.beast.BeastRegistry.BASILISK, Level.OVERWORLD, biomes("desert", "badlands", "eroded_badlands", "wooded_badlands"),
                    Where.SURFACE, true, false, PER_DAY, p -> true),
            new Encounter(com.example.animalfolklore.beast.BeastRegistry.COCKATRICE, Level.OVERWORLD, biomes("plains", "sunflower_plains", "meadow", "forest", "flower_forest"),
                    Where.SURFACE, true, false, PER_DAY, p -> true),
            new Encounter(com.example.animalfolklore.beast.BeastRegistry.WYVERN, Level.OVERWORLD, biomes("windswept_hills", "windswept_gravelly_hills", "windswept_forest",
                    "stony_peaks", "jagged_peaks", "frozen_peaks", "snowy_slopes", "grove", "savanna_plateau", "old_growth_pine_taiga"),
                    Where.SURFACE, false, false, PER_DAY, p -> true),
            // 독립 중간보스 (사흘에 한 번쯤): 사흉·훔바바·가루다
            new Encounter(com.example.animalfolklore.peril.PerilRegistry.HUNDUN, Level.OVERWORLD, biomes("swamp", "mangrove_swamp"), Where.SURFACE, false, false, MIDBOSS_PER_DAY, p -> true),
            new Encounter(com.example.animalfolklore.peril.PerilRegistry.QIONGQI, Level.OVERWORLD, biomes("windswept_hills", "windswept_gravelly_hills", "windswept_forest", "stony_peaks"),
                    Where.SURFACE, false, false, MIDBOSS_PER_DAY, p -> true),
            new Encounter(com.example.animalfolklore.peril.PerilRegistry.TAOWU, Level.OVERWORLD, biomes("badlands", "eroded_badlands", "wooded_badlands"), Where.SURFACE, false, false, MIDBOSS_PER_DAY, p -> true),
            new Encounter(com.example.animalfolklore.peril.PerilRegistry.TAOTIE, Level.OVERWORLD, biomes("savanna", "savanna_plateau", "plains", "sunflower_plains"), Where.SURFACE, false, false, MIDBOSS_PER_DAY, p -> true),
            new Encounter(com.example.animalfolklore.peril.PerilRegistry.HUMBABA, Level.OVERWORLD, biomes("old_growth_spruce_taiga", "old_growth_pine_taiga", "dark_forest"),
                    Where.SURFACE, false, false, MIDBOSS_PER_DAY, p -> true),
            new Encounter(com.example.animalfolklore.peril.PerilRegistry.GARUDA, Level.OVERWORLD, biomes("jungle", "bamboo_jungle", "sparse_jungle"), Where.AIR, false, false, MIDBOSS_PER_DAY, p -> true));

    private EliteEncounters() {
    }

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % INTERVAL != 0
                || player.isCreative() || player.isSpectator()) {
            return;
        }
        ServerLevel level = (ServerLevel) player.level();
        if (level.getDifficulty() == Difficulty.PEACEFUL) {
            return;
        }
        if (player.getStats().getValue(net.minecraft.stats.Stats.CUSTOM.get(net.minecraft.stats.Stats.PLAY_TIME)) < GRACE_PLAY_TICKS
                && player.getArmorValue() < GRACE_ARMOR) {
            return;
        }
        RandomSource random = player.getRandom();
        BlockPos at = player.blockPosition();
        for (Encounter e : ALL) {
            if (level.dimension() != e.dimension()) {
                continue;
            }
            if (e.where() == Where.CAVE ? at.getY() >= 40 || level.canSeeSky(at)
                    : !e.biomes().isEmpty() && !e.biomes().stream().anyMatch(b -> level.getBiome(at).is(b))) {
                continue;
            }
            if (!e.when().test(player)) {
                continue;
            }
            double checks = (e.night() ? NIGHT_TICKS : DAY_TICKS) / INTERVAL;
            double chance = e.perDay() / checks * (e.stormBoost() && level.isThundering() ? 2.0 : 1.0);
            if (random.nextDouble() >= chance) {
                continue;
            }
            EntityType<? extends Mob> type = e.type().get();
            boolean midboss = e.perDay() == MIDBOSS_PER_DAY;
            if (midboss) {
                long last = player.getPersistentData().getLongOr(MIDBOSS_TAG, -MIDBOSS_COOLDOWN);
                if (level.getGameTime() - last < MIDBOSS_COOLDOWN && level.getGameTime() >= last) continue;
                if (!level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(128.0), m -> m.isAlive() && isMidboss(m.getType())).isEmpty()) continue;
            }
            if (level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(64.0), m -> m.getType() == type && m.isAlive()).size() >= MAX_NEARBY) {
                continue;
            }
            for (int attempt = 0; attempt < 12; attempt++) {
                BlockPos pos = findSpot(level, player, e, type, random);
                if (pos != null) {
                    if (type.spawn(level, pos, EntitySpawnReason.NATURAL) != null && midboss) {
                        player.getPersistentData().putLong(MIDBOSS_TAG, level.getGameTime());
                    }
                    break;
                }
            }
        }
    }

    private static boolean isMidboss(EntityType<?> type) {
        for (Encounter e : ALL) {
            if (e.perDay() == MIDBOSS_PER_DAY && e.type().get() == type) return true;
        }
        return false;
    }

    private static @Nullable BlockPos findSpot(ServerLevel level, ServerPlayer player, Encounter e, EntityType<?> type, RandomSource random) {
        double angle = random.nextDouble() * Math.PI * 2.0;
        double dist = 16.0 + random.nextDouble() * 16.0;
        int x = Mth.floor(player.getX() + Math.cos(angle) * dist);
        int z = Mth.floor(player.getZ() + Math.sin(angle) * dist);
        BlockPos pos;
        switch (e.where()) {
            case SURFACE, AIR -> {
                int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                BlockPos ground = new BlockPos(x, y, z);
                if (!level.getFluidState(ground.below()).isEmpty() && e.where() == Where.SURFACE) {
                    return null; // 물 위에는 세우지 않는다
                }
                if (e.night() && !Monster.isDarkEnoughToSpawn(level, ground, random)) {
                    return null;
                }
                pos = e.where() == Where.AIR ? ground.above(6 + random.nextInt(5)) : ground;
            }
            case WATER -> {
                int top = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
                int floor = level.getHeight(Heightmap.Types.OCEAN_FLOOR, x, z);
                if (top - floor < 2 || !level.getFluidState(new BlockPos(x, top, z)).is(FluidTags.WATER)) {
                    return null;
                }
                pos = new BlockPos(x, Math.max(floor, top - 3), z);
                if (!level.getFluidState(pos).is(FluidTags.WATER) || !level.getFluidState(pos.above()).is(FluidTags.WATER)) {
                    return null;
                }
                if (e.night() && !Monster.isDarkEnoughToSpawn(level, pos, random)) {
                    return null;
                }
                return level.noCollision(type.getSpawnAABB(x + 0.5, pos.getY(), z + 0.5)) ? pos : null;
            }
            case DEEP_WATER -> {
                // 몸집이 커서 물 위로 솟아오를 만큼 깊은 바다 (수면 아래 9칸에서 솟는다)
                int top = level.getSeaLevel() - 1;
                int floor = level.getHeight(Heightmap.Types.OCEAN_FLOOR, x, z);
                if (top - floor < 12 || !level.getFluidState(new BlockPos(x, top, z)).is(FluidTags.WATER)) {
                    return null;
                }
                if (e.night() && !Monster.isDarkEnoughToSpawn(level, new BlockPos(x, top + 1, z), random)) {
                    return null;
                }
                return new BlockPos(x, top - 9, z);
            }
            default -> {
                // 동굴·네더: 플레이어 높이 위아래로 바닥을 찾는다
                pos = null;
                int from = Mth.floor(player.getY()) + 8;
                for (int y = from; y > from - 16; y--) {
                    BlockPos p = new BlockPos(x, y, z);
                    BlockState below = level.getBlockState(p.below());
                    boolean floor = below.isFaceSturdy(level, p.below(), net.minecraft.core.Direction.UP)
                            || (e.where() == Where.NETHER_LAVA && level.getFluidState(p.below()).is(FluidTags.LAVA));
                    if (floor && level.getBlockState(p).isAir() && level.getBlockState(p.above()).isAir()) {
                        pos = p;
                        break;
                    }
                }
                if (pos == null || (e.where() == Where.CAVE && (level.canSeeSky(pos) || !Monster.isDarkEnoughToSpawn(level, pos, random)))) {
                    return null;
                }
            }
        }
        AABB box = type.getSpawnAABB(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        return level.noCollision(box) && !level.containsAnyLiquid(box) ? pos : null;
    }
}
