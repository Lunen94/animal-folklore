package com.example.animalfolklore.midboss;

import com.example.animalfolklore.norse.NorseRegistry;
import com.example.animalfolklore.peril.PerilBoss;
import com.example.animalfolklore.peril.PerilRegistry;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * 독립 중간보스의 보금자리: 구조물 한가운데의 <b>보금자리 돌</b>이 주인을 깨운다 (MidbossLair와 같은 자리 상태·7일 쉼).
 * 서바이벌 플레이어가 보금자리(반경 40)에 들어오면 돌 위에 주인이 나타나고, 쓰러지면 마크 7일 뒤 다시 나온다.
 */
public final class Den {
    private Den() {}

    /** 5(garuda)는 2026-12-16부터 보금자리를 만들지 않는다 (이미 생긴 돌의 번호를 지키려고 자리만 남김). */
    public static final String[] KEYS = {"hundun", "qiongqi", "taowu", "taotie", "humbaba", "garuda", "jormungandr", "surtr", "fenrir", "hel", "loki"};
    public static final IntegerProperty KIND = IntegerProperty.create("den", 0, KEYS.length - 1);
    private static final int CHECK = 40, REST_STEP = 1200, KEEP_AWAKE = 160, SEARCH = 192, RADIUS = 40;

    public static EntityType<? extends PerilBoss> type(int kind) {
        return switch (kind) {
            case 0 -> PerilRegistry.HUNDUN.get();
            case 1 -> PerilRegistry.QIONGQI.get();
            case 2 -> PerilRegistry.TAOWU.get();
            case 3 -> PerilRegistry.TAOTIE.get();
            case 4 -> PerilRegistry.HUMBABA.get();
            case 5 -> PerilRegistry.GARUDA.get();
            case 6 -> NorseRegistry.JORMUNGANDR.get();
            case 7 -> NorseRegistry.SURTR.get();
            case 8 -> NorseRegistry.FENRIR.get();
            case 9 -> NorseRegistry.HEL.get();
            default -> NorseRegistry.LOKI.get();
        };
    }

    public static void tick(BlockState state, ServerLevel level, BlockPos pos) {
        int kind = state.getValue(KIND);
        int stage = state.getValue(MidbossLair.LAIR);
        switch (stage) {
            case MidbossLair.READY -> {
                net.minecraft.world.entity.LivingEntity p = near(level, Vec3.atCenterOf(pos), kind == 6 || kind == 7 ? 22 : kind <= 3 ? 30 : RADIUS);   // 위그드라실 홀·사흉의 동굴은 안에 들어와야 깨어난다
                if (p != null && kind <= 3 && p.getY() > pos.getY() + 30) p = null;   // 사흉: 사당·계단 위쪽에선 아직 깨지 않는다
                if (p != null && kind == 8 && (p.getY() < pos.getY() - 2 || p.getY() > pos.getY() + 10)) p = null;   // 펜리르: 부두 광장에 올라와야
                if (p != null && kind == 9 && (p.getY() < pos.getY() || Vec3.atCenterOf(pos).distanceTo(p.position()) > 26)) p = null;   // 헬: 갑판에 올라와야
                if (p != null && kind == 10 && p.getY() > pos.getY() + 14) p = null;   // 로키: 선창에 내려와야
                if (p != null && summon(kind, level, pos)) {
                    level.setBlock(pos, state.setValue(MidbossLair.LAIR, MidbossLair.AWAKE), Block.UPDATE_CLIENTS);
                }
            }
            case MidbossLair.AWAKE -> {
                if (find(level, pos) == null) {
                    level.setBlock(pos, state.setValue(MidbossLair.LAIR, MidbossLair.READY), Block.UPDATE_CLIENTS);
                }
            }
            default -> {
                int passed = (MidbossLair.day(level) - state.getValue(MidbossLair.LAIR_DAY) + 64) % 64;
                if (passed >= MidbossLair.REST_DAYS) {
                    level.setBlock(pos, state.setValue(MidbossLair.LAIR, MidbossLair.READY), Block.UPDATE_CLIENTS);
                }
            }
        }
        if (level.getNearestPlayer(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, KEEP_AWAKE, e -> true) != null) {
            level.scheduleTick(pos, state.getBlock(), stage == MidbossLair.RESTING ? REST_STEP : CHECK);
        }
    }

    private static net.minecraft.world.entity.LivingEntity near(ServerLevel level, Vec3 c, int radius) {
        for (net.minecraft.world.entity.LivingEntity p : com.example.animalfolklore.standin.StandInEntity.watchers(level, c, radius, 48)) {   // 서바이벌 플레이어 또는 대타
            double dx = p.getX() - c.x, dz = p.getZ() - c.z;
            if (dx * dx + dz * dz <= radius * radius && Math.abs(p.getY() - c.y) <= 48) return p;
        }
        return null;
    }

    private static PerilBoss find(ServerLevel level, BlockPos den) {
        List<PerilBoss> found = level.getEntitiesOfClass(PerilBoss.class, new AABB(den).inflate(SEARCH), e -> e.isAlive() && den.equals(e.lair()));
        return found.isEmpty() ? null : found.get(0);
    }

    private static boolean summon(int kind, ServerLevel level, BlockPos den) {
        Mob mob = type(kind).create(level, EntitySpawnReason.TRIGGERED);
        if (!(mob instanceof PerilBoss boss)) return false;
        Vec3 at = Vec3.atBottomCenterOf(den.above());
        boss.snapTo(at.x, at.y, at.z, level.getRandom().nextFloat() * 360.0f, 0.0f);
        boss.setPersistenceRequired();
        boss.setLair(den);
        if (kind <= 3 || kind == 8) boss.seal();   // 사흉·펜리르(글레이프니르)   // 사흉: 산속 동굴에 사슬로 봉인된 채 나타난다
        level.addFreshEntity(boss);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 4.0f, 0.8f);
        for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, new AABB(at, at).inflate(96))) {
            p.sendSystemMessage(Component.translatable("message.animalfolklore.den." + KEYS[kind]).withStyle(ChatFormatting.GOLD));
        }
        return true;
    }
}
