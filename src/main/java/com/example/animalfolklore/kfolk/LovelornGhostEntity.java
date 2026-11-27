package com.example.animalfolklore.kfolk;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 손각시·몽달귀신 공통: 짝을 못 이루고 죽은 처녀·총각 귀신.
 * <ul>
 *   <li>자연 스폰 때 40% 확률로 짝이 가까이에 같이 나온다.</li>
 *   <li><b>이어진 매듭</b>(붉은 댕기 + 쓰지 못한 갓)을 둘 중 하나에게 쓰면, 짝이 없으면 불러오고 둘이 마주 서서
 *       영혼 결혼식을 올린 뒤(5초) 사라지며 영혼횃불 2개와 실 1개를 남긴다. 결혼식 중에는 공격하지 않는다.</li>
 * </ul>
 */
public abstract class LovelornGhostEntity extends Monster {
    private static final EntityDataAccessor<Boolean> DATA_WEDDING = SynchedEntityData.defineId(LovelornGhostEntity.class, EntityDataSerializers.BOOLEAN);
    private static final int WEDDING_TICKS = 100;
    private int weddingTicks;
    private boolean leavesGifts;
    private @Nullable LovelornGhostEntity spouse;

    protected LovelornGhostEntity(EntityType<? extends LovelornGhostEntity> type, Level level) {
        super(type, level);
        this.xpReward = 5;
    }

    /** 짝이 될 쪽의 종류. */
    protected abstract EntityType<? extends LovelornGhostEntity> partnerType();

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_WEDDING, false);
    }

    public boolean isWedding() {
        return this.entityData.get(DATA_WEDDING);
    }

    /** 근처(12블록)에 짝이 있나. */
    public boolean partnerNear() {
        return !this.level().getEntities(this.partnerType(), this.getBoundingBox().inflate(12.0), e -> e.isAlive() && e != this).isEmpty();
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData data) {
        SpawnGroupData out = super.finalizeSpawn(level, difficulty, reason, data);
        if (reason == EntitySpawnReason.NATURAL && this.random.nextFloat() < 0.4f) {
            LovelornGhostEntity mate = this.partnerType().create(level.getLevel(), EntitySpawnReason.EVENT);
            if (mate != null) {
                mate.snapTo(this.getX() + this.random.nextInt(5) - 2, this.getY(), this.getZ() + this.random.nextInt(5) - 2, this.getYRot(), 0);
                if (level.noCollision(mate)) {
                    mate.finalizeSpawn(level, difficulty, EntitySpawnReason.EVENT, null);
                    level.addFreshEntity(mate);
                }
            }
        }
        return out;
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!stack.is(KfolkRegistry.TIED_KNOT.get()) || this.isWedding()) return super.mobInteract(player, hand);
        if (this.level() instanceof ServerLevel level) {
            List<? extends LovelornGhostEntity> near = level.getEntities(this.partnerType(), this.getBoundingBox().inflate(10.0), e -> e.isAlive() && !e.isWedding());
            LovelornGhostEntity mate = near.isEmpty() ? null : near.getFirst();
            if (mate == null) {
                mate = this.partnerType().create(level, EntitySpawnReason.EVENT);
                if (mate == null) return InteractionResult.FAIL;
                Vec3 side = player.position().subtract(this.position()).normalize().yRot((float) Math.PI / 2).scale(1.6);
                mate.snapTo(this.getX() + side.x, this.getY(), this.getZ() + side.z, this.getYRot() + 180.0f, 0);
                level.addFreshEntity(mate);
                level.sendParticles(ParticleTypes.SOUL, mate.getX(), mate.getY() + 1.0, mate.getZ(), 20, 0.3, 0.6, 0.3, 0.02);
            }
            this.startWedding(mate, true);
            mate.startWedding(this, false);
            stack.consume(1, player);
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.NEUTRAL, 1.0f, 0.7f);
            Kfolk.tell(player, "lovelorn.wedding", ChatFormatting.LIGHT_PURPLE);
        }
        return InteractionResult.SUCCESS;
    }

    private void startWedding(LovelornGhostEntity mate, boolean gifts) {
        this.spouse = mate;
        this.leavesGifts = gifts;
        this.weddingTicks = WEDDING_TICKS;
        this.entityData.set(DATA_WEDDING, true);
        this.setTarget(null);
        this.getNavigation().stop();
        this.setPersistenceRequired();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level) || !this.isWedding()) return;
        this.setTarget(null);
        this.getNavigation().stop();
        if (this.spouse != null) this.getLookControl().setLookAt(this.spouse, 30.0f, 30.0f);
        if (this.tickCount % 4 == 0) {
            level.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 1.2, this.getZ(), 1, 0.3, 0.5, 0.3, 0.01);
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, this.getX(), this.getY() + 0.3, this.getZ(), 1, 0.4, 0.1, 0.4, 0.0);
        }
        if (--this.weddingTicks > 0) return;
        level.sendParticles(ParticleTypes.SOUL, this.getX(), this.getY() + 1.0, this.getZ(), 30, 0.3, 0.8, 0.3, 0.05);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.SOUL_ESCAPE.value(), SoundSource.NEUTRAL, 1.2f, 1.0f);
        if (this.leavesGifts) {
            this.spawnAtLocation(level, new ItemStack(Items.SOUL_TORCH, 2));
            this.spawnAtLocation(level, new ItemStack(Items.STRING, 1));
        }
        this.discard();
    }

    @Override
    public boolean hurtServer(ServerLevel level, net.minecraft.world.damagesource.DamageSource source, float amount) {
        if (this.isWedding()) return false;   // 혼례 중인 영혼은 건드릴 수 없다
        return super.hurtServer(level, source, amount);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putInt("Wedding", this.weddingTicks);
        out.putBoolean("Gifts", this.leavesGifts);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        this.weddingTicks = in.getIntOr("Wedding", 0);
        this.leavesGifts = in.getBooleanOr("Gifts", false);
        this.entityData.set(DATA_WEDDING, this.weddingTicks > 0);
    }
}
