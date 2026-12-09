package com.example.animalfolklore.midboss;

import com.example.animalfolklore.aspido.AspidoRegistry;
import com.example.animalfolklore.aspido.AspidochelonEntity;
import com.example.animalfolklore.aspido.SleepingIsland;
import com.example.animalfolklore.entity.RaijuEntity;
import com.example.animalfolklore.registry.ModEntities;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * 사방신의 중간보스 자리: 사방신의 제단이 자기 영역 입구를 지키는 중간보스를 깨운다.
 * <ul>
 *   <li>주작의 화산 둥지 → <b>필방</b> (제단을 감싸고 앉아 있다가, 다리를 건너오면 날개를 펴고 깨어난다)</li>
 *   <li>백호의 산신각 → <b>육오</b> (돌 마당 한가운데 앉아 동쪽 문을 지킨다)</li>
 *   <li>청룡의 하늘섬 → <b>라이주</b> (물기둥으로 올라온 입구의 돌길에 웅크려 기다린다)</li>
 *   <li>현무의 해저 신전 → <b>아스피도켈론</b> (수면 위 정자 남쪽 30칸의 잠든 섬. 섬은 미리 떠 있고, 둘레 40칸에 오면 깨어난다)</li>
 * </ul>
 * 제단 블록 상태에 자리 상태(LAIR)와 쓰러진 날(LAIR_DAY)을 적는다. 그래서 이미 만들어진 월드의 제단도 그대로 쓴다.
 * 제단은 무작위 틱(플레이어 곁 청크에서 평균 약 1분)에 깨어나, 둘레에 플레이어가 있는 동안 2초마다 살핀다.
 * <ul>
 *   <li>준비(0): 서바이벌 플레이어가 영역에 들어오면 중간보스가 나타난다.</li>
 *   <li>깨어남(1): 중간보스가 있다. 아무도 없어 떠나면 다시 준비.</li>
 *   <li>쉼(2): 쓰러졌다. 마크 7일 뒤 다시 나온다 (월드 날짜로 센다).</li>
 * </ul>
 */
public final class MidbossLair {
    private MidbossLair() {}

    public static final IntegerProperty LAIR = IntegerProperty.create("lair", 0, 2);
    public static final IntegerProperty LAIR_DAY = IntegerProperty.create("lair_day", 0, 63);
    public static final int READY = 0, AWAKE = 1, RESTING = 2;
    public static final int REST_DAYS = 7;
    private static final int CHECK = 40, REST_STEP = 1200, KEEP_AWAKE = 160, SEARCH = 192;
    /** 중간보스가 혼자 이만큼(1분) 있으면 자리로 돌아간다. */
    public static final int ALONE_LIMIT = 1200;

    /** 자리를 기억하는 중간보스. */
    public interface Bound {
        @Nullable BlockPos lair();

        void setLair(@Nullable BlockPos lair);

        /** 자리에 앉아 기다리게 한다 (깨어나기 전 자세). */
        default void setSeat(Vec3 seat, float yaw) {
        }
    }

    public enum Kind { BIFANG, LUWU, RAIJU, ASPIDOCHELONE }

    public static BlockState defaults(BlockState state) {
        return state.setValue(LAIR, READY).setValue(LAIR_DAY, 0);
    }

    static int day(Level level) {
        return (int) ((level.getGameTime() / 24000L) % 64L);
    }

    /** 무작위 틱: 살피기를 시작한다. */
    public static void randomTick(BlockState state, ServerLevel level, BlockPos pos) {
        if (!level.getBlockTicks().hasScheduledTick(pos, state.getBlock())) {
            level.scheduleTick(pos, state.getBlock(), 20);
        }
    }

    public static void tick(Kind kind, BlockState state, ServerLevel level, BlockPos pos) {
        int stage = state.getValue(LAIR);
        switch (stage) {
            case READY -> {
                Entity already = kind == Kind.ASPIDOCHELONE ? find(kind, level, pos) : null;
                if (already != null) {
                    // 섬의 빛·발길로 이미 깨어난 거북이 있다: 새 섬을 또 띄우지 않고 자리에 묶는다 (예전엔 불붙은 섬에서 계속 복사됐다)
                    if (already instanceof Bound b && b.lair() == null) b.setLair(pos);
                    level.setBlock(pos, state.setValue(LAIR, AWAKE), Block.UPDATE_CLIENTS);
                } else {
                    if (kind == Kind.ASPIDOCHELONE) islandHeart(level, pos, true);   // 잠든 섬은 멀리서도 보이게 미리 띄워 둔다
                    net.minecraft.world.entity.LivingEntity p = trigger(kind, level, pos);
                    if (p != null && summon(kind, level, pos, p)) {
                        level.setBlock(pos, state.setValue(LAIR, AWAKE), Block.UPDATE_CLIENTS);
                    }
                }
            }
            case AWAKE -> {
                if (find(kind, level, pos) == null) {
                    level.setBlock(pos, state.setValue(LAIR, READY), Block.UPDATE_CLIENTS);
                }
            }
            default -> {
                int passed = (day(level) - state.getValue(LAIR_DAY) + 64) % 64;
                if (passed >= REST_DAYS) {
                    level.setBlock(pos, state.setValue(LAIR, READY), Block.UPDATE_CLIENTS);
                }
            }
        }
        boolean anyone = level.getNearestPlayer(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, KEEP_AWAKE, e -> true) != null;
        if (anyone) {
            level.scheduleTick(pos, state.getBlock(), stage == RESTING ? REST_STEP : CHECK);
        }
    }

    /** 중간보스가 쓰러졌다. */
    public static void report(ServerLevel level, @Nullable BlockPos lair) {
        if (lair == null || !level.isLoaded(lair)) return;
        BlockState s = level.getBlockState(lair);
        if (!s.hasProperty(LAIR)) return;
        level.setBlock(lair, s.setValue(LAIR, RESTING).setValue(LAIR_DAY, day(level)), Block.UPDATE_CLIENTS);
        level.scheduleTick(lair, s.getBlock(), REST_STEP);
        String key = nest(level, lair) ? "vermilion" : cavern(level, lair) ? "white_tiger" : sky(level, lair) ? "azure_dragon" : null;
        if (key != null) revealed(level, lair, key);   // 현무 제단은 물이 다 빠질 때 알린다
    }

    /** 숨어 있던 사방신 제단이 드러났다고 둘레 플레이어에게 알린다. */
    public static void revealed(ServerLevel level, BlockPos altar, String key) {
        level.playSound(null, altar, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 4.0f, 0.6f);
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD, altar.getX() + 0.5, altar.getY() + 1.0, altar.getZ() + 0.5, 40, 0.6, 0.8, 0.6, 0.05);
        for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, new AABB(altar).inflate(96.0))) {
            p.sendSystemMessage(Component.translatable("message.animalfolklore.altar_revealed." + key).withStyle(ChatFormatting.GOLD));
        }
    }

    // ------------------------------------------------------------------ 영역

    private static boolean survival(Entity e) {
        return com.example.animalfolklore.standin.StandInEntity.counts(e);   // 서바이벌 플레이어 또는 시험용 대타
    }

    /** 영역 기준점과 반경 안의 서바이벌 플레이어. */
    private static @Nullable net.minecraft.world.entity.LivingEntity near(ServerLevel level, Vec3 c, double r, double below, double above) {
        for (net.minecraft.world.entity.LivingEntity p : com.example.animalfolklore.standin.StandInEntity.watchers(level, c, r, Math.max(below, above))) {
            if (!survival(p)) continue;
            double dx = p.getX() - c.x, dz = p.getZ() - c.z;
            if (dx * dx + dz * dz <= r * r && p.getY() >= c.y - below && p.getY() <= c.y + above) return p;
        }
        return null;
    }

    /** 사방신 신전 밖 중간보스 전용 자리(둥지 돌)인가. */
    private static boolean standalone(ServerLevel level, BlockPos a) {
        return level.getBlockState(a).getBlock() instanceof com.example.animalfolklore.block.MidbossNestBlock;
    }

    private static @Nullable net.minecraft.world.entity.LivingEntity trigger(Kind kind, ServerLevel level, BlockPos a) {
        if (standalone(level, a)) return near(level, Vec3.atCenterOf(a), 40, 16, 48);   // 둥지 둘레 40칸
        return switch (kind) {
            // 화산 둥지 (반경 56)가 보이는 곳까지 오면 제단 위에 앉아 있다
            case BIFANG -> nest(level, a)
                    ? near(level, Vec3.atCenterOf(a.offset(0, com.example.animalfolklore.worldgen.VermilionVolcanoPiece.BIFANG_DY, com.example.animalfolklore.worldgen.VermilionVolcanoPiece.BIFANG_DZ)), 26, 10, 24)   // 새 화산: 분화구 문 앞 마당
                    : near(level, Vec3.atCenterOf(a), 96, 48, 80);
            // 산신각 돌 마당 (제단 서쪽 21칸이 마당 중심, 반경 28)과 동쪽 돌계단
            case LUWU -> cavern(level, a)
                    ? near(level, Vec3.atCenterOf(a.offset(0, com.example.animalfolklore.worldgen.WhiteTigerShrinePiece.ARENA_DY, com.example.animalfolklore.worldgen.WhiteTigerShrinePiece.ARENA_DZ)),
                        com.example.animalfolklore.worldgen.WhiteTigerShrinePiece.CR - 4, 4, com.example.animalfolklore.worldgen.WhiteTigerShrinePiece.CH)   // 바위산 공동에 들어서면
                    : near(level, Vec3.atCenterOf(a.offset(-21, -1, 0)), 72, 48, 40);
            // 하늘섬 (반경 26)과 그 아래 땅의 승천 연못
            case RAIJU -> sky(level, a)
                    ? near(level, Vec3.atCenterOf(a.east(com.example.animalfolklore.worldgen.AzureDragonIslandPiece.TR)), 16, 14, 20)   // 나선 길 끝 꼭대기 입구
                    : near(level, Vec3.atCenterOf(a), 64, 160, 40);
            // 정자 남쪽 30칸의 잠든 섬 (제단 남쪽 65칸): 섬 둘레 40칸에 들어오면 (날아와도) 깨어난다
            case ASPIDOCHELONE -> dome(level, a)
                    ? near(level, Vec3.atBottomCenterOf(a), com.example.animalfolklore.worldgen.BlackTortoiseTemplePiece.R - 2, 4, com.example.animalfolklore.worldgen.BlackTortoiseTemplePiece.H)   // 물 돔 가운데 방에 들어서면
                    : near(level, new Vec3(a.getX() + 0.5, level.getSeaLevel(), a.getZ() + 65.5), 40, 16, 96);
        };
    }

    private static boolean sky(ServerLevel level, BlockPos a) {
        BlockState s = level.getBlockState(a);
        return s.hasProperty(com.example.animalfolklore.block.AzureDragonAltarBlock.SKY) && s.getValue(com.example.animalfolklore.block.AzureDragonAltarBlock.SKY);
    }

    private static boolean cavern(ServerLevel level, BlockPos a) {
        BlockState s = level.getBlockState(a);
        return s.hasProperty(com.example.animalfolklore.block.WhiteTigerAltarBlock.CAVERN) && s.getValue(com.example.animalfolklore.block.WhiteTigerAltarBlock.CAVERN);
    }

    private static boolean dome(ServerLevel level, BlockPos a) {
        BlockState s = level.getBlockState(a);
        return s.hasProperty(com.example.animalfolklore.block.BlackTortoiseAltarBlock.DOME) && s.getValue(com.example.animalfolklore.block.BlackTortoiseAltarBlock.DOME);
    }

    private static boolean nest(ServerLevel level, BlockPos a) {
        BlockState s = level.getBlockState(a);
        return s.hasProperty(com.example.animalfolklore.block.VermilionAltarBlock.NEST) && s.getValue(com.example.animalfolklore.block.VermilionAltarBlock.NEST);
    }

    static @Nullable Entity find(Kind kind, ServerLevel level, BlockPos lair) {
        Class<? extends Entity> cls = switch (kind) {
            case BIFANG -> BifangEntity.class;
            case LUWU -> LuwuEntity.class;
            case RAIJU -> RaijuEntity.class;
            case ASPIDOCHELONE -> AspidochelonEntity.class;
        };
        List<? extends Entity> found = level.getEntitiesOfClass(cls, new AABB(lair).inflate(SEARCH),
                e -> e.isAlive() && e instanceof Bound b && (lair.equals(b.lair()) || (kind == Kind.ASPIDOCHELONE && b.lair() == null)));
        return found.isEmpty() ? null : found.get(0);
    }

    private static boolean summon(Kind kind, ServerLevel level, BlockPos a, net.minecraft.world.entity.LivingEntity who) {
        if (standalone(level, a)) {   // 둥지 돌 위에 나타나 다가온 플레이어를 바라본다
            Vec3 at = Vec3.atBottomCenterOf(a.above());
            float yaw = (float) (Math.atan2(-(who.getX() - at.x), who.getZ() - at.z) * 180.0 / Math.PI);
            return switch (kind) {
                case BIFANG -> spawnMob(level, MidbossRegistry.BIFANG.get(), a, at, yaw, "bifang");
                case LUWU -> spawnMob(level, MidbossRegistry.LUWU.get(), a, at, yaw, "luwu");
                case RAIJU -> spawnMob(level, ModEntities.RAIJU.get(), a, at, yaw, "raiju");
                case ASPIDOCHELONE -> false;   // 아스피도켈론은 따뜻한 바다의 잠든 섬이 따로 있다
            };
        }
        return switch (kind) {
            // 제단 위 (북쪽 다리를 바라본다)
            case BIFANG -> nest(level, a)
                    ? spawnMob(level, MidbossRegistry.BIFANG.get(), a, Vec3.atBottomCenterOf(a.offset(0, com.example.animalfolklore.worldgen.VermilionVolcanoPiece.BIFANG_DY,
                            com.example.animalfolklore.worldgen.VermilionVolcanoPiece.BIFANG_DZ)), 0.0f, "bifang")   // 문 마당 한가운데, 산등성이(남쪽)를 바라본다
                    : spawnMob(level, MidbossRegistry.BIFANG.get(), a, Vec3.atBottomCenterOf(a.above()), 180.0f, "bifang");
            // 마당 한가운데에서 조금 동쪽, 동쪽 문을 바라본다
            case LUWU -> cavern(level, a)
                    ? spawnMob(level, MidbossRegistry.LUWU.get(), a, Vec3.atBottomCenterOf(a.offset(0, com.example.animalfolklore.worldgen.WhiteTigerShrinePiece.ARENA_DY,
                            com.example.animalfolklore.worldgen.WhiteTigerShrinePiece.LUWU_DZ)), 0.0f, "luwu")   // 산신각 앞 돌길, 남쪽(동굴 쪽)을 바라본다
                    : spawnMob(level, MidbossRegistry.LUWU.get(), a, Vec3.atBottomCenterOf(a.offset(-17, -1, 0)), -90.0f, "luwu");
            // 물기둥에서 정자로 가는 돌길 가운데, 물기둥(남쪽)을 바라본다
            case RAIJU -> {
                Vec3 at = sky(level, a) ? Vec3.atBottomCenterOf(a.east(com.example.animalfolklore.worldgen.AzureDragonIslandPiece.RAIJU_DX))   // 꼭대기 입구 안쪽
                        : Vec3.atBottomCenterOf(a.offset(0, 0, 10));
                LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);
                if (bolt != null) {
                    bolt.snapTo(at.x, at.y, at.z);
                    bolt.setVisualOnly(true);
                    level.addFreshEntity(bolt);
                }
                yield spawnMob(level, ModEntities.RAIJU.get(), a, at, sky(level, a) ? -90.0f : 0.0f, "raiju");   // 회오리 산: 입구(동쪽)를 바라본다
            }
            case ASPIDOCHELONE -> wakeTurtle(level, a, who);
        };
    }

    private static <T extends Mob> boolean spawnMob(ServerLevel level, EntityType<T> type, BlockPos lair, Vec3 at, float yaw, String key) {
        T mob = type.create(level, EntitySpawnReason.TRIGGERED);
        if (mob == null) return false;
        mob.snapTo(at.x, at.y, at.z, yaw, 0.0f);
        mob.setYHeadRot(yaw);
        mob.setYBodyRot(yaw);
        mob.setPersistenceRequired();
        if (mob instanceof Bound b) {
            b.setLair(lair);
            b.setSeat(at, yaw);
        }
        level.addFreshEntity(mob);
        announce(level, at, key);
        return true;
    }

    private static void announce(ServerLevel level, Vec3 at, String key) {
        level.playSound(null, at.x, at.y, at.z, SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 3.0f, 1.4f);
        for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, new AABB(at, at).inflate(96))) {
            p.sendSystemMessage(Component.translatable("message.animalfolklore.midboss." + key).withStyle(ChatFormatting.GOLD));
        }
    }

    /** 정자 남쪽의 잠든 섬을 깨운다. 섬이 없으면 하나 띄운다. */
    private static boolean wakeTurtle(ServerLevel level, BlockPos a, net.minecraft.world.entity.LivingEntity who) {
        BlockPos heart = islandHeart(level, a, true);
        if (heart == null) return false;
        AspidochelonEntity turtle = SleepingIsland.wakeAt(level, heart);
        if (turtle == null) return false;
        turtle.setLair(a);
        announce(level, Vec3.atCenterOf(heart), "aspidochelone");
        return true;
    }

    /** 제단 남쪽 65칸 둘레의 잠든 섬 심장. 없고 place 이면 섬 템플릿을 띄운다 (청크가 안 불러졌으면 null). */
    private static @Nullable BlockPos islandHeart(ServerLevel level, BlockPos a, boolean place) {
        int sea = level.getSeaLevel() - 1;
        BlockPos spot = dome(level, a) ? a.above(com.example.animalfolklore.worldgen.BlackTortoiseTemplePiece.W - 1)   // 물 돔: 가운데 방 물 위 한가운데
                : new BlockPos(a.getX(), sea, a.getZ() + 65);
        if (!level.isLoaded(spot.offset(-24, 0, -24)) || !level.isLoaded(spot.offset(24, 0, 24))) return null;
        for (BlockPos p : BlockPos.betweenClosed(spot.offset(-24, -1, -24), spot.offset(24, 1, 24))) {
            if (level.getBlockState(p).is(AspidoRegistry.SLEEPING_HEART.get())) return p.immutable();
        }
        if (!place) return null;
        StructureTemplate template = level.getStructureManager().get(com.example.animalfolklore.aspido.SleepingIslandPiece.TEMPLATE).orElse(null);
        if (template == null) return null;
        BlockPos corner = spot.offset(-8, -7, -8);
        template.placeInWorld(level, corner, corner, new StructurePlaceSettings(), level.getRandom(), Block.UPDATE_CLIENTS);
        return spot;
    }
}
