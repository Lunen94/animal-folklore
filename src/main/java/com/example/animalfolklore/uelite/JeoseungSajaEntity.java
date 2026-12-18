package com.example.animalfolklore.uelite;

import com.example.animalfolklore.kfolk.Kfolk;
import com.example.animalfolklore.registry.ModEffects;
import java.util.EnumSet;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import java.util.UUID;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * 저승사자 (한국) — 검은 갓에 검은 도포, 명부를 들고 죽을 사람을 데리러 오는 저승의 사자. 상급 엘리트 적대, 체력 240 · 방어 14 · 공격 16.
 * 밤의 묘지·사당 근처에 나온다. <b>한 번에 한 사람만</b> 노린다 — 정한 상대가 죽거나 멀리 사라지기 전에는 다른 누가 때려도 돌아보지 않는다.
 * 7초마다 6~16블록 떨어진 상대를 사슬로 묶어(속박 3초) 끌어오고, 바로 다음 일격은 큰 베기(피해 1.8배 + 주변 3블록 휩쓸기).
 * 드롭: 사자 명부 조각.
 */
public class JeoseungSajaEntity extends Monster {
    private @Nullable UUID marked;
    private int chain = 80;
    /** 명부 호령(약패턴: 사슬로 묶어 끌어옴) 뒤, 문이 열리면 다음 일격이 영혼 수확(큰 패턴 1.5배 + 3블록 휩쓸기) */
    private final com.example.animalfolklore.combat.Patterns.BigGate reapGate = new com.example.animalfolklore.combat.Patterns.BigGate(20, 5);
    private boolean bigSlash;

    public JeoseungSajaEntity(EntityType<? extends JeoseungSajaEntity> type, Level level) {
        super(type, level);
        this.xpReward = 40;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 260.0).add(Attributes.ARMOR, 10.0)
                .add(Attributes.ARMOR_TOUGHNESS, 4.0).add(Attributes.MOVEMENT_SPEED, 0.28)
                .add(Attributes.ATTACK_DAMAGE, 15.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.7).add(Attributes.FOLLOW_RANGE, 48.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.6));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16.0f));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, (t, l) -> this.marked == null || t.getUUID().equals(this.marked)));
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (target != null && this.marked != null && !target.getUUID().equals(this.marked) && this.getTarget() != null) return;   // 정한 사람만
        super.setTarget(target);
        if (target instanceof Player p && this.marked == null) {
            this.marked = p.getUUID();
            Kfolk.tell(p, "saja.marked", ChatFormatting.DARK_RED);
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        LivingEntity t = this.getTarget();
        if (this.marked != null && (t == null || !t.isAlive())) {
            Player p = level.getPlayerByUUID(this.marked);
            if (p == null || !p.isAlive() || p.distanceToSqr(this) > 64 * 64) this.marked = null;
        }
        if (this.tickCount % 6 == 0) level.sendParticles(ParticleTypes.SOUL, this.getX(), this.getY() + 0.2, this.getZ(), 1, 0.3, 0.1, 0.3, 0.0);
        if (--this.chain > 0 || t == null) return;
        double d = this.distanceToSqr(t);
        if (d < 6 * 6 || d > 16 * 16 || !this.hasLineOfSight(t)) return;
        this.chain = 140;
        Vec3 a = this.getEyePosition().add(0, -0.4, 0), b = t.position().add(0, 1.0, 0);
        for (int i = 0; i <= 16; i++) {
            Vec3 p = a.lerp(b, i / 16.0);
            level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.IRON_NUGGET)), p.x, p.y, p.z, 1, 0, 0, 0, 0);
        }
        Vec3 pull = this.position().subtract(t.position()).normalize().scale(1.3);
        t.setDeltaMovement(pull.x, 0.3, pull.z);
        t.hurtMarked = true;
        t.addEffect(new MobEffectInstance(ModEffects.BINDING, 60, 0), this);
        com.example.animalfolklore.combat.Patterns.hitWeak(level, this, t);
        this.reapGate.weakUsed();
        if (this.reapGate.ready(this.tickCount)) {
            this.reapGate.bigUsed(this.tickCount);
            this.bigSlash = true;
        }
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.6f, 0.6f);
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        if (!this.bigSlash) return super.doHurtTarget(level, target);
        this.bigSlash = false;
        var atk = this.getAttribute(Attributes.ATTACK_DAMAGE);
        double base = atk.getBaseValue();
        atk.setBaseValue(base * 1.5);
        boolean hit = super.doHurtTarget(level, target);
        atk.setBaseValue(base);
        level.sendParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY() + 1.0, target.getZ(), 3, 0.8, 0.2, 0.8, 0.0);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(3.0), e -> e != this && e != target)) {
            e.hurtServer(level, this.damageSources().mobAttack(this), com.example.animalfolklore.combat.Patterns.weak(this));
        }
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.5f, 0.6f);
        return hit;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.SOUL_ESCAPE.value();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.WITHER_SKELETON_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WITHER_SKELETON_DEATH;
    }
}
