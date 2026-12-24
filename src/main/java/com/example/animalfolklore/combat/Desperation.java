package com.example.animalfolklore.combat;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * 발악 패턴: 체력 구간에 한 번, 긴 전조 뒤 범위 안 모두에게
 * 반칸형(체력 반칸만 남김) 또는 전멸형(방어 무시 즉사급) — 생존 기믹을 만족하면 무사.
 * 전조 동안 보스는 멈춰 있다({@link #active()}).
 */
public final class Desperation {
    public enum Kind { HALF, WIPE }

    @FunctionalInterface
    public interface Safe {
        boolean test(ServerLevel level, Mob boss, LivingEntity e);

        default Safe or(Safe o) {
            return (l, b, e) -> this.test(l, b, e) || o.test(l, b, e);
        }
    }

    @FunctionalInterface
    public interface Hook {
        void run(ServerLevel level, Mob boss, int left, int total);
    }

    private final String key;
    private final float hpFrac;
    private final int telegraph;
    private final Kind kind;
    private final double radius;
    private Safe safe = (l, b, e) -> false;
    private Hook onTick = (l, b, left, total) -> {};
    private Hook onStart = (l, b, left, total) -> {};
    private Hook onEnd = (l, b, left, total) -> {};
    private com.example.animalfolklore.arena.@org.jspecify.annotations.Nullable ArenaDevices devices;
    private com.example.animalfolklore.arena.GimmickPadBlock.Kind[] deviceKinds = {};
    private boolean fired, cancelled, seen;
    private int left;
    /** 땅에 그린 예고 (취소되면 지운다). */
    private final List<AttackMark> marks = new ArrayList<>();
    /** 전조를 시작한 순간 보스의 위치·높이 (안전 판정 기준) */
    public Vec3 origin = Vec3.ZERO;
    /** 안전 원 (반칸형 등에서 쓰는 흰 원) */
    public final List<Vec3> safeSpots = new ArrayList<>();
    public double safeSpotRadius = 2.0;

    /**
     * @param key   lang 키 접두사 (예: desperation.animalfolklore.haetae.0) — 이름은 key, 힌트는 key + ".hint"
     */
    public Desperation(String key, float hpFrac, double telegraphSeconds, Kind kind, double radius) {
        this.key = key;
        this.hpFrac = hpFrac;
        this.telegraph = Patterns.sec(telegraphSeconds);
        this.kind = kind;
        this.radius = radius;
    }

    /** 싸움터 장치: 발악이 시작되면 이 종류의 발판이 빛난다. */
    public Desperation devices(com.example.animalfolklore.arena.ArenaDevices d, com.example.animalfolklore.arena.GimmickPadBlock.Kind... kinds) {
        this.devices = d;
        this.deviceKinds = kinds;
        return this;
    }

    public Desperation safe(Safe s) { this.safe = s; return this; }
    public Desperation onTick(Hook h) { this.onTick = h; return this; }
    public Desperation onStart(Hook h) { this.onStart = h; return this; }
    public Desperation onEnd(Hook h) { this.onEnd = h; return this; }

    public boolean active() { return this.left > 0; }
    public boolean fired() { return this.fired; }
    public int left() { return this.left; }
    public double radius() { return this.radius; }

    /** 생존 기믹으로 취소 (예: 혼돈의 구멍을 모두 닫음) */
    public void cancel(ServerLevel level, Mob boss) {
        if (!this.active()) return;
        this.cancelled = true;
        for (AttackMark m : this.marks) m.discard();
        this.marks.clear();
        this.left = 0;
        if (this.devices != null) this.devices.quiet(level);
        level.playSound(null, boss.getX(), boss.getY(), boss.getZ(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 2.0f, 0.8f);
        for (ServerPlayer p : this.players(level, boss)) {
            p.displayClientMessage(Component.translatable("message.animalfolklore.desperation.cancel", Component.translatable(this.key)).withStyle(ChatFormatting.GREEN), true);
        }
    }

    /** 보스 aiStep 에서 매 틱 부른다. 발악 중이면 true (보스는 다른 행동을 멈춘다). */
    public boolean tick(ServerLevel level, Mob boss) {
        float frac = boss.getHealth() / boss.getMaxHealth();
        if (!this.seen) {   // 불러온 뒤 이미 구간 아래면 다시 쓰지 않는다
            this.seen = true;
            if (frac <= this.hpFrac && boss.tickCount > 5) this.fired = true;
        }
        if (!this.fired) {
            if (frac > this.hpFrac || !boss.isAlive()) return false;
            this.fired = true;
            this.left = this.telegraph;
            this.origin = boss.position();
            this.onStart.run(level, boss, this.left, this.telegraph);
            this.announce(level, boss);
            this.mark(level, boss);
        }
        if (this.left <= 0) return false;
        boss.getNavigation().stop();
        boss.setDeltaMovement(0, Math.min(0, boss.getDeltaMovement().y), 0);
        this.onTick.run(level, boss, this.left, this.telegraph);
        this.drawRing(level, boss);
        if (this.left % 20 == 0) {
            int s = this.left / 20;
            for (ServerPlayer p : this.players(level, boss)) {
                p.displayClientMessage(Component.translatable("message.animalfolklore.desperation.count", Component.translatable(this.key), s).withStyle(ChatFormatting.RED), true);
            }
            level.playSound(null, boss.getX(), boss.getY(), boss.getZ(), SoundEvents.NOTE_BLOCK_BASEDRUM.value(), SoundSource.HOSTILE, 3.0f, 0.5f + 0.1f * Math.max(0, 6 - s));
        }
        if (--this.left == 0 && !this.cancelled) {
            this.resolve(level, boss);
            if (this.devices != null) this.devices.quiet(level);
        }
        return true;
    }

    /** 닿는 범위 전체를 붉게, 안전한 원은 초록으로 그린다. 다 차오르는 순간 터진다. */
    private void mark(ServerLevel level, Mob boss) {
        this.marks.clear();
        double y = this.origin.y;
        Player near = level.getNearestPlayer(boss, this.radius + 16);
        if (near != null && Math.abs(near.getY() - y) > 5.0) y = near.getY();   // 하늘에 뜬 보스: 사람들이 선 높이에
        AttackMark area = Cue.circle(level, boss, new Vec3(this.origin.x, y, this.origin.z), this.radius, this.telegraph, this.kind == Kind.WIPE ? 0xD81038 : Cue.DANGER);
        if (area != null) this.marks.add(area);
        for (Vec3 s : this.safeSpots) {
            AttackMark safeMark = Cue.pool(level, boss, s, this.safeSpotRadius, this.telegraph, Cue.SAFE);
            if (safeMark != null) this.marks.add(safeMark);
        }
        if (this.devices != null) this.devices.call(level, boss, this.telegraph, this.marks, this.deviceKinds);
        Cue.warn(level, boss, true);
    }

    private void announce(ServerLevel level, Mob boss) {
        level.playSound(null, boss.getX(), boss.getY(), boss.getZ(), SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 3.0f, 0.7f);
        for (ServerPlayer p : this.players(level, boss)) {
            p.connection.send(new ClientboundSetTitlesAnimationPacket(5, 50, 10));
            p.connection.send(new ClientboundSetTitleTextPacket(Component.translatable(this.key).withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD)));
            p.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable(this.key + ".hint").withStyle(ChatFormatting.GOLD)));
        }
    }

    private void drawRing(ServerLevel level, Mob boss) {
        if (this.left % 4 != 0) return;
        ParticleOptions red = new DustParticleOptions(0xD02020, 2.0f);
        int n = (int) Math.min(120, this.radius * 3);
        for (int i = 0; i < n; i++) {
            double a = (i + this.left * 0.05) * Math.PI * 2 / n;
            level.sendParticles(red, this.origin.x + Math.cos(a) * this.radius, this.origin.y + 0.3, this.origin.z + Math.sin(a) * this.radius, 1, 0, 0, 0, 0);
        }
        for (Vec3 s : this.safeSpots) {
            for (int i = 0; i < 16; i++) {
                double a = i * Math.PI / 8;
                level.sendParticles(ParticleTypes.END_ROD, s.x + Math.cos(a) * this.safeSpotRadius, s.y + 0.2, s.z + Math.sin(a) * this.safeSpotRadius, 1, 0, 0.02, 0, 0);
            }
        }
    }

    private void resolve(ServerLevel level, Mob boss) {
        this.onEnd.run(level, boss, 0, this.telegraph);
        Cue.impact(level, boss, this.marks.isEmpty() ? this.origin : this.marks.getFirst().position(), this.radius, 2.4f, Cue.DANGER);
        this.marks.clear();
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, boss.getBoundingBox().inflate(this.radius, this.radius, this.radius),
                e -> e != boss && e.isAlive() && !(e instanceof Enemy) && e.distanceToSqr(this.origin.x, e.getY(), this.origin.z) <= this.radius * this.radius)) {
            if (e instanceof Player p && (p.isCreative() || p.isSpectator())) continue;
            if (this.safe.test(level, boss, e)) {
                if (e instanceof ServerPlayer sp) sp.displayClientMessage(Component.translatable("message.animalfolklore.desperation.safe").withStyle(ChatFormatting.GREEN), true);
                continue;
            }
            e.setAbsorptionAmount(0);
            if (this.kind == Kind.HALF) {
                if (e.getHealth() > 1.0f) e.setHealth(1.0f);
                e.hurtServer(level, boss.damageSources().indirectMagic(boss, boss), 0.0f);
                level.sendParticles(ParticleTypes.DAMAGE_INDICATOR, e.getX(), e.getY() + 1, e.getZ(), 8, 0.3, 0.5, 0.3, 0.1);
            } else {
                e.hurtServer(level, com.example.animalfolklore.gear.DamageRules.source(level, com.example.animalfolklore.gear.DamageRules.TRUE_DAMAGE, boss, boss), 200.0f);
            }
        }
    }

    private List<ServerPlayer> players(ServerLevel level, Mob boss) {
        return level.getEntitiesOfClass(ServerPlayer.class, boss.getBoundingBox().inflate(this.radius + 16));
    }

    // ---------------- 자주 쓰는 생존 기믹 ----------------

    /** 물(또는 물 블록) 안·위 */
    public static Safe inWater() {
        return (l, b, e) -> e.isInWater() || l.getFluidState(e.blockPosition()).is(net.minecraft.tags.FluidTags.WATER)
                || l.getFluidState(e.blockPosition().below()).is(net.minecraft.tags.FluidTags.WATER);
    }

    /** 깊은 물속 (머리 위로 depth 칸 이상 물) */
    public static Safe underwater(int depth) {
        return (l, b, e) -> {
            BlockPos p = BlockPos.containing(e.getEyePosition());
            for (int i = 0; i < depth; i++) if (!l.getFluidState(p.above(i)).is(net.minecraft.tags.FluidTags.WATER)) return false;
            return true;
        };
    }

    /** 머리 위 6칸 안에 단단한 블록이 n개 이상 (땅속 방공호·건물 안) */
    public static Safe covered(int n) {
        return (l, b, e) -> {
            BlockPos p = BlockPos.containing(e.getEyePosition());
            int c = 0;
            for (int i = 1; i <= 6; i++) if (l.getBlockState(p.above(i)).isSolidRender()) c++;
            return c >= n;
        };
    }

    /** 발악 시작 위치보다 dy 칸 이상 높이 */
    public static Safe high(Desperation d, double dy) {
        return (l, b, e) -> e.getY() >= d.origin.y + dy;
    }

    /** 보스 눈에서 대상까지 블록에 가려짐 */
    public static Safe hidden() {
        return (l, b, e) -> l.clip(new ClipContext(b.getEyePosition(), e.getEyePosition(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, b)).getType() == HitResult.Type.BLOCK;
    }

    /** 근처 r 칸 안에 특정 블록 */
    public static Safe near(Block block, int r) {
        return (l, b, e) -> {
            BlockPos c = e.blockPosition();
            for (BlockPos p : BlockPos.betweenClosed(c.offset(-r, -r, -r), c.offset(r, r, r))) if (l.getBlockState(p).is(block)) return true;
            return false;
        };
    }

    /** 옆으로 r 칸 안에 이름에 word 가 든 블록 (예: lightning_rod — 녹슨·밀랍 칠한 것까지). 기둥 꼭대기에 달린 것도 되게 위로는 8칸까지 */
    public static Safe nearNamed(String word, int r) {
        return (l, b, e) -> {
            BlockPos c = e.blockPosition();
            for (BlockPos p : BlockPos.betweenClosed(c.offset(-r, -r, -r), c.offset(r, Math.max(r, 8), r))) {
                if (!l.getBlockState(p).isAir() && net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(l.getBlockState(p).getBlock()).getPath().contains(word)) return true;
            }
            return false;
        };
    }

    /** 근처 r 칸 안에 불·용암 */
    public static Safe nearHeat(int r) {
        return (l, b, e) -> {
            BlockPos c = e.blockPosition();
            for (BlockPos p : BlockPos.betweenClosed(c.offset(-r, -r, -r), c.offset(r, r, r))) {
                var s = l.getBlockState(p);
                if (s.is(net.minecraft.tags.BlockTags.FIRE) || s.is(net.minecraft.world.level.block.Blocks.LAVA) || s.is(net.minecraft.tags.BlockTags.CAMPFIRES)) return true;
            }
            return false;
        };
    }

    /** 효과를 지님 (예: 화염 저항) */
    public static Safe hasEffect(Holder<MobEffect> eff) {
        return (l, b, e) -> e.hasEffect(eff);
    }

    /** 탈것 위 */
    public static Safe riding() {
        return (l, b, e) -> e.isPassenger();
    }

    /** 안전 원 안 */
    public static Safe inSpots(Desperation d) {
        return (l, b, e) -> {
            for (Vec3 s : d.safeSpots) if (Math.hypot(e.getX() - s.x, e.getZ() - s.z) <= d.safeSpotRadius) return true;
            return false;
        };
    }

    /** 보스 둘레 n 줄의 방사선(위험) — 줄 사이 틈은 안전. halfDeg = 줄 반쪽 너비(도) */
    public static Safe radialGap(Desperation d, int n, double halfDeg) {
        return (l, b, e) -> {
            double a = Math.toDegrees(Math.atan2(e.getZ() - d.origin.z, e.getX() - d.origin.x));
            double step = 360.0 / n;
            double off = ((a % step) + step) % step;
            return Math.min(off, step - off) > halfDeg;
        };
    }

    /** 방사선 전조 그리기 */
    public static void drawRadial(ServerLevel level, Desperation d, int n, double len, ParticleOptions p) {
        for (int i = 0; i < n; i++) {
            double a = Math.toRadians(i * 360.0 / n);
            for (double r = 1; r <= len; r += 1.0) {
                level.sendParticles(p, d.origin.x + Math.cos(a) * r, d.origin.y + 0.2, d.origin.z + Math.sin(a) * r, 1, 0, 0, 0, 0);
            }
        }
    }

    /** 무작위 안전 원 n 개를 고른다 (보스로부터 minR~maxR, 지면 높이) */
    public void pickSpots(ServerLevel level, Mob boss, int n, double minR, double maxR, double spotR) {
        this.safeSpots.clear();
        this.safeSpotRadius = spotR;
        for (int i = 0; i < n; i++) {
            double a = boss.getRandom().nextDouble() * Math.PI * 2, r = minR + boss.getRandom().nextDouble() * (maxR - minR);
            double x = this.origin.x + Math.cos(a) * r, z = this.origin.z + Math.sin(a) * r;
            int y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), (int) Math.floor(z));
            if (Math.abs(y - this.origin.y) > 6) y = (int) Math.floor(this.origin.y);
            this.safeSpots.add(new Vec3(x, y, z));
        }
    }

    /** 원 그리기 (전조용) */
    public static void drawCircle(ServerLevel level, Vec3 c, double r, ParticleOptions p) {
        int n = (int) Math.max(12, r * 4);
        for (int i = 0; i < n; i++) {
            double a = i * Math.PI * 2 / n;
            level.sendParticles(p, c.x + Math.cos(a) * r, c.y + 0.2, c.z + Math.sin(a) * r, 1, 0, 0, 0, 0);
        }
    }
}
