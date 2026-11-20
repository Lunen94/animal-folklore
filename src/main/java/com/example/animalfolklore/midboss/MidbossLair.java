package com.example.animalfolklore.midboss;

import com.example.animalfolklore.aspido.AspidoRegistry;
import com.example.animalfolklore.aspido.AspidochelonEntity;
import com.example.animalfolklore.aspido.SleepingIsland;
import com.example.animalfolklore.entity.BulgasariEntity;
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
 *   <li>주작의 화산 둥지 → <b>필방</b> (북쪽 테두리 위 하늘)</li>
 *   <li>백호의 산신각 → <b>불가사리</b> (돌 마당)</li>
 *   <li>청룡의 하늘섬 → <b>라이주</b> (땅의 승천 연못가, 번개와 함께 떨어진다)</li>
 *   <li>현무의 해저 신전 → <b>아스피도켈론</b> (수면 위 정자 남쪽의 잠든 섬)</li>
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
    }

    public enum Kind { BIFANG, BULGASARI, RAIJU, ASPIDOCHELONE }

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
                Player p = trigger(kind, level, pos);
                if (p != null && summon(kind, level, pos, p)) {
                    level.setBlock(pos, state.setValue(LAIR, AWAKE), Block.UPDATE_CLIENTS);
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
    }

    // ------------------------------------------------------------------ 영역

    private static boolean survival(Entity e) {
        return e instanceof Player p && !p.isCreative() && !p.isSpectator() && p.isAlive();
    }

    /** 영역 기준점과 반경 안의 서바이벌 플레이어. */
    private static @Nullable Player near(ServerLevel level, Vec3 c, double r, double below, double above) {
        for (Player p : level.players()) {
            if (!survival(p)) continue;
            double dx = p.getX() - c.x, dz = p.getZ() - c.z;
            if (dx * dx + dz * dz <= r * r && p.getY() >= c.y - below && p.getY() <= c.y + above) return p;
        }
        return null;
    }

    private static @Nullable Player trigger(Kind kind, ServerLevel level, BlockPos a) {
        return switch (kind) {
            // 화산 둥지 (반경 56): 비탈에 들어서면
            case BIFANG -> near(level, Vec3.atCenterOf(a), 64, 48, 64);
            // 산신각 돌 마당 (제단 서쪽 21칸이 마당 중심, 반경 28)
            case BULGASARI -> near(level, Vec3.atCenterOf(a.offset(-21, -2, 0)), 32, 8, 24);
            // 하늘섬 아래 땅의 승천 연못가
            case RAIJU -> {
                BlockPos g = raijuGround(level, a);
                yield g == null ? null : near(level, Vec3.atCenterOf(g), 40, 16, 30);
            }
            // 수면 위 정자 (제단 남쪽 35칸)
            case ASPIDOCHELONE -> near(level, new Vec3(a.getX() + 0.5, level.getSeaLevel(), a.getZ() + 35.5), 40, 10, 24);
        };
    }

    /** 승천 연못가의 땅: 섬 중심 남쪽 23칸, 섬 아래로 내려가며 처음 만나는 땅. */
    private static @Nullable BlockPos raijuGround(ServerLevel level, BlockPos a) {
        int x = a.getX(), z = a.getZ() + 23;
        if (!level.isLoaded(new BlockPos(x, a.getY(), z))) return null;
        for (int y = a.getY() - 32; y > level.getMinY() + 1; y--) {
            BlockPos p = new BlockPos(x, y, z);
            BlockState s = level.getBlockState(p);
            if (!s.isAir() || !level.getFluidState(p).isEmpty()) {
                return p.above();
            }
        }
        return null;
    }

    static @Nullable Entity find(Kind kind, ServerLevel level, BlockPos lair) {
        Class<? extends Entity> cls = switch (kind) {
            case BIFANG -> BifangEntity.class;
            case BULGASARI -> BulgasariEntity.class;
            case RAIJU -> RaijuEntity.class;
            case ASPIDOCHELONE -> AspidochelonEntity.class;
        };
        List<? extends Entity> found = level.getEntitiesOfClass(cls, new AABB(lair).inflate(SEARCH),
                e -> e.isAlive() && e instanceof Bound b && lair.equals(b.lair()));
        return found.isEmpty() ? null : found.get(0);
    }

    private static boolean summon(Kind kind, ServerLevel level, BlockPos a, Player who) {
        return switch (kind) {
            case BIFANG -> spawnMob(level, MidbossRegistry.BIFANG.get(), a, Vec3.atBottomCenterOf(a).add(0, 16, -30), who, "bifang");
            case BULGASARI -> spawnMob(level, ModEntities.BULGASARI.get(), a, Vec3.atBottomCenterOf(a.offset(-17, -1, 0)), who, "bulgasari");
            case RAIJU -> {
                BlockPos g = raijuGround(level, a);
                if (g == null) yield false;
                Vec3 at = Vec3.atBottomCenterOf(g);
                LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);
                if (bolt != null) {
                    bolt.snapTo(at.x, at.y, at.z);
                    bolt.setVisualOnly(true);
                    level.addFreshEntity(bolt);
                }
                yield spawnMob(level, ModEntities.RAIJU.get(), a, at, who, "raiju");
            }
            case ASPIDOCHELONE -> wakeTurtle(level, a, who);
        };
    }

    private static <T extends Mob> boolean spawnMob(ServerLevel level, EntityType<T> type, BlockPos lair, Vec3 at, Player who, String key) {
        T mob = type.create(level, EntitySpawnReason.TRIGGERED);
        if (mob == null) return false;
        float yaw = (float) (Mth.atan2(who.getZ() - at.z, who.getX() - at.x) * Mth.RAD_TO_DEG) - 90.0f;
        mob.snapTo(at.x, at.y, at.z, yaw, 0.0f);
        mob.setPersistenceRequired();
        if (mob instanceof Bound b) b.setLair(lair);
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
    private static boolean wakeTurtle(ServerLevel level, BlockPos a, Player who) {
        int sea = level.getSeaLevel() - 1;
        BlockPos spot = new BlockPos(a.getX(), sea, a.getZ() + 65);
        if (!level.isLoaded(spot)) return false;
        BlockPos heart = null;
        for (BlockPos p : BlockPos.betweenClosed(spot.offset(-24, -1, -24), spot.offset(24, 1, 24))) {
            if (level.getBlockState(p).is(AspidoRegistry.SLEEPING_HEART.get())) {
                heart = p.immutable();
                break;
            }
        }
        if (heart == null) {
            StructureTemplate template = level.getStructureManager().get(com.example.animalfolklore.aspido.SleepingIslandPiece.TEMPLATE).orElse(null);
            if (template == null) return false;
            BlockPos corner = spot.offset(-8, -7, -8);
            template.placeInWorld(level, corner, corner, new StructurePlaceSettings(), level.getRandom(), Block.UPDATE_CLIENTS);
            heart = spot;
        }
        AspidochelonEntity turtle = SleepingIsland.wakeAt(level, heart);
        if (turtle == null) return false;
        turtle.setLair(a);
        announce(level, Vec3.atCenterOf(heart), "aspidochelone");
        return true;
    }
}
