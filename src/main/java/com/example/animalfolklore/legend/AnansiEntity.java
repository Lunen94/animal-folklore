package com.example.animalfolklore.legend;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 아난시 (가나 아칸족 설화) — 세상의 모든 이야기를 하늘신에게서 꾀로 얻어 낸 거미 꾀돌이. 엘리트급 적대.
 * <ul>
 *   <li>사바나·정글의 밤에 나온다. 거미처럼 <b>벽을 타고</b> 오른다.</li>
 *   <li><b>거미줄 뭉치</b> (4초마다, 5~16블록): 맞으면 구속 III 3초, 그 자리에 거미줄이 쳐진다 (8초 뒤 걷힘).</li>
 *   <li><b>이야기 보따리</b>: 할퀼 때 30% 확률로 상대 가방(단축창 밖)에서 아이템 한 묶음을 <b>훔쳐</b> 5초 동안 달아난다.
 *       아난시를 쓰러뜨리면 훔친 것을 모두 돌려준다.</li>
 *   <li><b>분신</b>: 체력이 절반 아래로 떨어지면 한 번, 꼭 닮은 분신 둘을 만든다 (분신은 한 대에 사라지고 아무것도 떨구지 않는다, 10초).</li>
 * </ul>
 */
public class AnansiEntity extends Monster {
    private static final EntityDataAccessor<Boolean> DATA_ILLUSION = SynchedEntityData.defineId(AnansiEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_CLIMBING = SynchedEntityData.defineId(AnansiEntity.class, EntityDataSerializers.BOOLEAN);

    private final List<ItemStack> stolen = new ArrayList<>();
    private final List<long[]> webs = new ArrayList<>();   // {pos.asLong, 걷을 시각}
    private int webCooldown = 60;
    private int fleeTicks;
    private boolean splitDone;
    private int life = -1;

    public AnansiEntity(EntityType<? extends AnansiEntity> type, Level level) {
        super(type, level);
        this.xpReward = 30;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 90.0)
                .add(Attributes.ARMOR, 3.0)
                .add(Attributes.ARMOR_TOUGHNESS, 0.0)
                .add(Attributes.MOVEMENT_SPEED, 0.34)
                .add(Attributes.ATTACK_DAMAGE, 7.0)
                .add(Attributes.FOLLOW_RANGE, 32.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ILLUSION, false);
        builder.define(DATA_CLIMBING, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, true) {
            @Override
            public boolean canUse() {
                return AnansiEntity.this.fleeTicks <= 0 && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return AnansiEntity.this.fleeTicks <= 0 && super.canContinueToUse();
            }
        });
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new WallClimberNavigation(this, level);
    }

    public boolean isIllusion() {
        return this.entityData.get(DATA_ILLUSION);
    }

    /** 거미처럼 벽에 붙어 오른다. */
    @Override
    public boolean onClimbable() {
        return this.entityData.get(DATA_CLIMBING);
    }

    void rememberWeb(BlockPos pos) {
        this.webs.add(new long[] {pos.asLong(), this.level().getGameTime() + 160});
    }

    private void clearWebs(ServerLevel level, boolean all) {
        long now = level.getGameTime();
        this.webs.removeIf(w -> {
            if (!all && w[1] > now) return false;
            BlockPos p = BlockPos.of(w[0]);
            if (level.getBlockState(p).is(Blocks.COBWEB)) level.removeBlock(p, false);
            return true;
        });
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        this.entityData.set(DATA_CLIMBING, this.horizontalCollision);
        this.clearWebs(level, false);

        if (this.isIllusion()) {
            if (this.life > 0 && --this.life == 0) this.poof(level);
            return;
        }
        LivingEntity target = this.getTarget();
        if (this.fleeTicks > 0) {
            this.fleeTicks--;
            if (target != null && this.tickCount % 10 == 0) {
                Vec3 away = this.position().subtract(target.position()).normalize().scale(10.0).add(this.position());
                this.getNavigation().moveTo(away.x, away.y, away.z, 1.4);
            }
        }
        if (target != null && --this.webCooldown <= 0) {
            double d = this.distanceToSqr(target);
            if (d > 5 * 5 && d < 16 * 16 && this.hasLineOfSight(target)) {
                AnansiWeb web = new AnansiWeb(level, this);
                Vec3 to = target.getEyePosition().subtract(this.getEyePosition());
                web.shoot(to.x, to.y + Math.sqrt(to.x * to.x + to.z * to.z) * 0.12, to.z, 1.3f, 2.0f);
                level.addFreshEntity(web);
                this.playSound(SoundEvents.SPIDER_AMBIENT, 1.0f, 1.4f);
                this.webCooldown = 80;
            }
        }
    }

    private void poof(ServerLevel level) {
        level.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 0.4, this.getZ(), 15, 0.4, 0.3, 0.4, 0.05);
        this.discard();
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (this.isIllusion()) {
            if (source.getEntity() != null || source.getDirectEntity() != null) this.poof(level);
            return false;
        }
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && this.isAlive() && !this.splitDone && this.getHealth() < this.getMaxHealth() * 0.5f) {
            this.splitDone = true;
            for (int i = 0; i < 2; i++) {
                AnansiEntity copy = LegendRegistry.ANANSI.get().create(level, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
                if (copy == null) continue;
                copy.entityData.set(DATA_ILLUSION, true);
                copy.life = 200;
                copy.setHealth(1.0f);
                double a = this.random.nextDouble() * Math.PI * 2;
                copy.snapTo(this.getX() + Math.cos(a) * 2, this.getY(), this.getZ() + Math.sin(a) * 2, this.getYRot(), 0.0f);
                copy.setTarget(this.getTarget());
                level.addFreshEntity(copy);
            }
            level.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 0.4, this.getZ(), 30, 1.0, 0.3, 1.0, 0.05);
            this.playSound(SoundEvents.ILLUSIONER_MIRROR_MOVE, 1.5f, 1.0f);
        }
        return hurt;
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        if (this.isIllusion()) return false;
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof ServerPlayer p && this.random.nextFloat() < 0.3f) {
            Inventory inv = p.getInventory();
            List<Integer> slots = new ArrayList<>();
            for (int i = 9; i < 36; i++) if (!inv.getItem(i).isEmpty()) slots.add(i);
            if (!slots.isEmpty()) {
                int slot = slots.get(this.random.nextInt(slots.size()));
                ItemStack taken = inv.removeItemNoUpdate(slot);
                this.stolen.add(taken);
                this.fleeTicks = 100;
                level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ITEM_PICKUP, SoundSource.HOSTILE, 1.0f, 0.6f);
                p.displayClientMessage(Component.translatable("message.animalfolklore.anansi.steal", taken.getHoverName()).withStyle(ChatFormatting.GOLD), true);
            }
        }
        return hit;
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (this.level() instanceof ServerLevel level) {
            for (ItemStack s : this.stolen) this.spawnAtLocation(level, s);
            this.stolen.clear();
            this.clearWebs(level, true);
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        if (this.level() instanceof ServerLevel level) this.clearWebs(level, true);
        super.remove(reason);
    }

    @Override
    public boolean removeWhenFarAway(double dist) {
        return this.stolen.isEmpty() && super.removeWhenFarAway(dist);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("Stolen", ItemStack.OPTIONAL_CODEC.listOf(), List.copyOf(this.stolen));
        output.putBoolean("Illusion", this.isIllusion());
        output.putBoolean("Split", this.splitDone);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.stolen.clear();
        input.read("Stolen", ItemStack.OPTIONAL_CODEC.listOf()).ifPresent(this.stolen::addAll);
        if (input.getBooleanOr("Illusion", false)) {
            this.entityData.set(DATA_ILLUSION, true);
            this.life = 1;
        }
        this.splitDone = input.getBooleanOr("Split", false);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.SPIDER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.SPIDER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SPIDER_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.8f;
    }
}
