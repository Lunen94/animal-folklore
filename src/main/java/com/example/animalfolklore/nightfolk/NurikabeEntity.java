package com.example.animalfolklore.nightfolk;

import java.util.EnumSet;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 누리카베 (일본 규슈 설화) — 밤길을 가는데 갑자기 눈앞에 보이지 않는 벽이 생겨 나아갈 수 없고,
 * 옆으로 돌아가려 해도 끝없이 막는다. 지팡이로 벽 <b>아랫부분</b>을 두드리면 사라진다고 한다. 일반급 (해치지는 않고 길을 막음).
 * <ul>
 *   <li>밤에 사람 곁에 오면 그 사람 <b>앞 3블록</b>에 쿵 하고 나타나(10초에 한 번) 옆으로 미끄러지며 계속 앞을 막는다. 단단한 벽이라 지나갈 수 없다.</li>
 *   <li>공격은 하지 않는다. 바짝 붙으면 밀어낸다.</li>
 *   <li><b>발치를 쳐야</b> 한다: 벽 아래쪽 1/3을 맞히면 피해 6배, 위쪽은 1/4만 들어간다.</li>
 *   <li>날이 밝으면 그냥 회벽 조각만 남기고 사라진다.</li>
 * </ul>
 */
public class NurikabeEntity extends Monster {
    private int appearCooldown;

    public NurikabeEntity(EntityType<? extends NurikabeEntity> type, Level level) {
        super(type, level);
        this.xpReward = 5;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 30.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ATTACK_DAMAGE, 0.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.FOLLOW_RANGE, 16.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new BlockPathGoal());
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    // ---- 단단한 벽 ----

    @Override
    public boolean canBeCollidedWith(Entity other) {
        return this.isAlive();
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(Entity entity) {}

    /** 정면 3블록 앞 (target 의 시선 방향) 땅 위. */
    private @Nullable Vec3 frontOf(LivingEntity target) {
        Vec3 dir = target.getViewVector(1.0f).multiply(1, 0, 1);
        if (dir.lengthSqr() < 1.0E-4) return null;
        dir = dir.normalize();
        Vec3 want = target.position().add(dir.scale(3.0));
        BlockPos base = BlockPos.containing(want);
        for (int dy = 2; dy >= -3; dy--) {
            BlockPos p = base.above(dy);
            if (this.level().getBlockState(p.below()).isFaceSturdy(this.level(), p.below(), Direction.UP)
                    && this.level().noCollision(this, this.getDimensions(this.getPose()).makeBoundingBox(Vec3.atBottomCenterOf(p)))) {
                return new Vec3(want.x, p.getY(), want.z);
            }
        }
        return null;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        if (this.appearCooldown > 0) this.appearCooldown--;

        // 날이 밝으면 사라진다
        if (NightfolkRegistry.isDay(level) && !this.isPersistenceRequired() && level.canSeeSky(this.blockPosition().above(2))) {
            this.vanish(level, true);
            return;
        }

        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive()) return;
        double d = this.distanceToSqr(target);
        if (this.appearCooldown <= 0 && d > 5 * 5 && d < 16 * 16) {
            Vec3 at = this.frontOf(target);
            if (at != null) {
                this.teleportTo(at.x, at.y, at.z);
                this.lookAt(target, 360.0f, 30.0f);
                this.setYBodyRot(this.getYRot());
                level.playSound(null, this.getX(), this.getY(), this.getZ(), NightfolkRegistry.NURIKABE_RUMBLE.get(), SoundSource.HOSTILE, 1.4f, 0.9f);
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DIRT.defaultBlockState()),
                        this.getX(), this.getY() + 0.2, this.getZ(), 30, 0.9, 0.1, 0.9, 0.1);
                this.appearCooldown = 200;
            }
        }
        // 바짝 붙으면 밀어낸다
        if (d < 2.2 * 2.2) {
            Vec3 push = target.position().subtract(this.position()).multiply(1, 0, 1);
            if (push.lengthSqr() > 1.0E-4) {
                push = push.normalize().scale(0.35);
                target.push(push.x, 0.05, push.z);
                target.hurtMarked = true;
            }
        }
    }

    private void vanish(ServerLevel level, boolean dropShard) {
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.CLAY.defaultBlockState()),
                this.getX(), this.getY() + 1.2, this.getZ(), 40, 0.8, 1.0, 0.8, 0.1);
        if (dropShard) this.spawnAtLocation(level, NightfolkRegistry.PLASTER_SHARD.get().getDefaultInstance());
        this.discard();
    }

    // ---- 발치를 쳐야 한다 ----

    /** 맞은 높이가 아래 1/3 인가. 근접은 공격자의 시선이 닿은 곳, 투사체는 그 위치로 본다. */
    private boolean hitLow(DamageSource source) {
        double low = this.getY() + this.getBbHeight() / 3.0;
        Entity direct = source.getDirectEntity();
        if (direct != null && direct != source.getEntity()) {
            return direct.getY() < low;
        }
        if (source.getEntity() instanceof LivingEntity attacker) {
            Vec3 eye = attacker.getEyePosition();
            Optional<Vec3> at = this.getBoundingBox().inflate(0.1).clip(eye, eye.add(attacker.getViewVector(1.0f).scale(8.0)));
            return at.isPresent() && at.get().y < low;
        }
        return false;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurtServer(level, source, amount);
        boolean low = this.hitLow(source);
        float dealt = low ? amount * 6.0f : amount * 0.25f;
        if (source.getEntity() instanceof ServerPlayer p) {
            p.displayClientMessage(Component.translatable(low ? "message.animalfolklore.nurikabe.low" : "message.animalfolklore.nurikabe.high")
                    .withStyle(low ? ChatFormatting.GOLD : ChatFormatting.GRAY), true);
        }
        return super.hurtServer(level, source, dealt);
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        return false;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ROOTED_DIRT_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.MUD_BRICKS_BREAK;
    }

    /** 앞을 막는다: 노리는 사람의 진행 방향 3블록 앞으로 옆걸음질. */
    class BlockPathGoal extends Goal {
        BlockPathGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return NurikabeEntity.this.getTarget() != null && NurikabeEntity.this.getTarget().isAlive();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity t = NurikabeEntity.this.getTarget();
            if (t == null) return;
            NurikabeEntity.this.getLookControl().setLookAt(t, 30.0f, 30.0f);
            Vec3 dir = t.getDeltaMovement().multiply(1, 0, 1);
            if (dir.lengthSqr() < 0.0004) dir = t.getViewVector(1.0f).multiply(1, 0, 1);
            if (dir.lengthSqr() < 1.0E-4) return;
            Vec3 want = t.position().add(dir.normalize().scale(3.0));
            if (NurikabeEntity.this.tickCount % 4 == 0) {
                NurikabeEntity.this.getMoveControl().setWantedPosition(want.x, t.getY(), want.z, 1.4);
            }
        }
    }
}
