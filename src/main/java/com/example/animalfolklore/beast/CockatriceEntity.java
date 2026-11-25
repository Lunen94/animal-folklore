package com.example.animalfolklore.beast;

import com.example.animalfolklore.registry.ModEffects;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.BlockParticleOption;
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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 코카트리스 (유럽 설화) — 수탉이 낳은 알을 두꺼비가 품어 깨어났다는, 수탉 머리에 용의 날개와 뱀 꼬리를 한 괴물.
 * 닿기만 해도 돌로 굳게 하지만, <b>수탉 울음</b>을 들으면 죽는다고 한다. 상급 엘리트 적대.
 * <ul>
 *   <li>들판·초원·숲의 밤에 나온다. 체력 160, 방어 12. 날개를 퍼덕이며 4~12블록을 <b>뛰어올라 덮친다</b> (5초마다), 떨어져도 다치지 않는다.</li>
 *   <li><b>돌로 굳히는 손길</b>: 쪼이면 <b>기절 1.5초</b>(돌처럼 굳음) + 구속 III 3초. 같은 상대는 6초에 한 번만 굳는다.</li>
 *   <li><b>닭이 약점</b>: 8블록 안에 닭이 있으면 그 울음에 괴로워해 닭을 피해 달아나고, 받는 피해 1.5배, 2초마다 피해 3을 입으며 굳히지 못한다.
 *       닭을 끈으로 데려가 싸우자.</li>
 * </ul>
 */
public class CockatriceEntity extends Monster {
    private static final EntityDataAccessor<Boolean> DATA_AFRAID = SynchedEntityData.defineId(CockatriceEntity.class, EntityDataSerializers.BOOLEAN);
    private final Map<UUID, Long> petrifyCooldown = new HashMap<>();
    private int leapCooldown = 60;

    public CockatriceEntity(EntityType<? extends CockatriceEntity> type, Level level) {
        super(type, level);
        this.xpReward = 40;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 160.0)
                .add(Attributes.ARMOR, 12.0)
                .add(Attributes.ARMOR_TOUGHNESS, 6.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ATTACK_DAMAGE, 9.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.5)
                .add(Attributes.FOLLOW_RANGE, 32.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_AFRAID, false);
    }

    public boolean isAfraid() {
        return this.entityData.get(DATA_AFRAID);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new AvoidEntityGoal<>(this, Chicken.class, 8.0f, 1.2, 1.5));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12.0f));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        // 날개로 천천히 내려앉는다
        if (!this.onGround() && this.getDeltaMovement().y < -0.1) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(1, 0.7, 1));
        }
        if (!(this.level() instanceof ServerLevel level)) return;
        if (this.tickCount % 10 == 0) {
            List<Chicken> chickens = level.getEntitiesOfClass(Chicken.class, this.getBoundingBox().inflate(8.0));
            this.entityData.set(DATA_AFRAID, !chickens.isEmpty());
        }
        if (this.isAfraid() && this.tickCount % 40 == 0) {
            this.hurtServer(level, this.damageSources().magic(), 3.0f);
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.CHICKEN_AMBIENT, SoundSource.NEUTRAL, 2.0f, 0.8f);
            level.sendParticles(ParticleTypes.ANGRY_VILLAGER, this.getX(), this.getEyeY() + 0.3, this.getZ(), 2, 0.3, 0.2, 0.3, 0.0);
        }
        LivingEntity t = this.getTarget();
        if (t == null || this.isAfraid()) return;
        double d = this.distanceToSqr(t);
        if (--this.leapCooldown <= 0 && this.onGround() && d > 4 * 4 && d < 12 * 12) {
            this.leapCooldown = 100;
            Vec3 to = t.position().subtract(this.position());
            Vec3 h = new Vec3(to.x, 0, to.z).normalize().scale(Math.min(1.4, Math.sqrt(d) * 0.13));
            this.setDeltaMovement(h.x, 0.75, h.z);
            this.hurtMarked = true;
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.HOSTILE, 1.0f, 1.6f);
            level.playSound(null, this.getX(), this.getY(), this.getZ(), BeastRegistry.COCKATRICE_SCREECH.get(), SoundSource.HOSTILE, 1.5f, 1.0f);
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (this.isAfraid()) amount *= 1.5f;
        return super.hurtServer(level, source, amount);
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit && !this.isAfraid() && target instanceof LivingEntity l) {
            long now = level.getGameTime();
            if (now >= this.petrifyCooldown.getOrDefault(l.getUUID(), 0L)) {
                this.petrifyCooldown.put(l.getUUID(), now + 120);
                l.addEffect(new MobEffectInstance(ModEffects.STUN, 30, 0), this);
                l.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 2), this);
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.STONE.defaultBlockState()),
                        l.getX(), l.getY() + 1.0, l.getZ(), 30, 0.3, 0.6, 0.3, 0.05);
                if (l instanceof ServerPlayer p) {
                    p.displayClientMessage(Component.translatable("message.animalfolklore.cockatrice.stone").withStyle(ChatFormatting.GRAY), true);
                }
            }
        }
        return hit;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return BeastRegistry.COCKATRICE_SCREECH.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.CHICKEN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.CHICKEN_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.6f;
    }
}
