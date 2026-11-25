package com.example.animalfolklore.peril;

import com.example.animalfolklore.registry.ModEffects;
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
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.event.level.BlockEvent;
import org.jspecify.annotations.Nullable;

/**
 * 훔바바 (메소포타미아 『길가메시 서사시』) — 신들이 삼나무 숲을 지키라고 둔 거인. 사자의 발톱, 창자가 얽힌 듯한 얼굴,
 * 몸에 <b>일곱 겹의 광휘(멜람무)</b>를 둘렀다. 길가메시와 엔키두는 숲의 나무를 베어 그를 불러냈고, 광휘를 하나씩 벗겨 쓰러뜨렸다. 독립 중간보스 (중립).
 * <ul>
 *   <li>거대 타이가·어두운 숲에 마인크래프트 하루 한 번쯤. 키 약 3.6블록, 체력 480, 방어 12(강도 6).</li>
 *   <li><b>숲을 지킨다</b>: 평소엔 덤비지 않는다. <b>48블록 안에서 나무(원목)를 베면</b> 벤 사람을 쫓아온다. 때려도 노한다.</li>
 *   <li><b>일곱 광휘</b>: 6 이상의 한 방은 피해 대신 광휘를 한 겹 벗긴다. 그보다 약한 공격은 10%만 들어간다.
 *       일곱 겹을 다 벗기면 그제야 제대로 다친다. 싸우지 않으면 15초마다 한 겹씩 되찾는다.</li>
 *   <li><b>포효</b> (10초마다, 12블록): 구속 II·나약함 5초. <b>숲의 뿌리</b> (12초마다): 상대 발밑에서 뿌리가 솟아 속박 3초 + 피해 8. 사자 발톱 16.</li>
 * </ul>
 */
public class HumbabaEntity extends PerilBoss {
    private static final EntityDataAccessor<Integer> DATA_AURAS = SynchedEntityData.defineId(HumbabaEntity.class, EntityDataSerializers.INT);
    public static final int MAX_AURAS = 7;
    private int roarCooldown = 100;
    private int rootCooldown = 140;
    private int calmTicks;

    public HumbabaEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level, BossEvent.BossBarColor.GREEN);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 480.0)
                .add(Attributes.ARMOR, 12.0)
                .add(Attributes.ARMOR_TOUGHNESS, 6.0)
                .add(Attributes.MOVEMENT_SPEED, 0.27)
                .add(Attributes.ATTACK_DAMAGE, 16.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.STEP_HEIGHT, 1.5)
                .add(Attributes.FOLLOW_RANGE, 48.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_AURAS, MAX_AURAS);
    }

    public int auras() {
        return this.entityData.get(DATA_AURAS);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, true));
        this.goalSelector.addGoal(6, new RandomStrollGoal(this, 0.6));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16.0f));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    /** 숲에서 나무를 베면 가까운 훔바바가 벤 사람을 쫓는다. */
    public static void onLogBroken(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !event.getState().is(BlockTags.LOGS)) return;
        Player p = event.getPlayer();
        if (p == null || p.isCreative() || p.isSpectator()) return;
        for (HumbabaEntity h : level.getEntitiesOfClass(HumbabaEntity.class, p.getBoundingBox().inflate(48))) {
            if (h.getTarget() == null) {
                h.setTarget(p);
                level.playSound(null, h.getX(), h.getY(), h.getZ(), PerilRegistry.HUMBABA_ROAR.get(), SoundSource.HOSTILE, 4.0f, 1.0f);
                if (p instanceof ServerPlayer sp) {
                    sp.displayClientMessage(Component.translatable("message.animalfolklore.humbaba.woken").withStyle(ChatFormatting.DARK_GREEN), true);
                }
            }
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        int auras = this.auras();
        if (auras > 0 && this.tickCount % 4 == 0) {
            level.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 1.8, this.getZ(), auras, 1.0, 1.4, 1.0, 0.01);
        }
        LivingEntity t = this.getTarget();
        if (t == null || !t.isAlive()) {
            if (auras < MAX_AURAS && ++this.calmTicks >= 300) {
                this.calmTicks = 0;
                this.entityData.set(DATA_AURAS, auras + 1);
            }
            return;
        }
        this.calmTicks = 0;
        double d = this.distanceToSqr(t);
        if (--this.roarCooldown <= 0 && d < 12 * 12) {
            this.roarCooldown = 200;
            level.playSound(null, this.getX(), this.getY(), this.getZ(), PerilRegistry.HUMBABA_ROAR.get(), SoundSource.HOSTILE, 4.0f, 0.9f);
            for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(12), pl -> pl.isAlive() && !pl.isSpectator())) {
                p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 100, 1), this);
                p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0), this);
            }
        }
        if (--this.rootCooldown <= 0 && d < 20 * 20) {
            this.rootCooldown = 240;
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ROOTED_DIRT.defaultBlockState()),
                    t.getX(), t.getY() + 0.3, t.getZ(), 50, 0.6, 0.4, 0.6, 0.2);
            level.playSound(null, t.getX(), t.getY(), t.getZ(), SoundEvents.ROOTED_DIRT_BREAK, SoundSource.HOSTILE, 2.0f, 0.6f);
            if (t.hurtServer(level, this.damageSources().mobAttack(this), 8.0f)) {
                t.addEffect(new MobEffectInstance(ModEffects.BINDING, 60, 0), this);
            }
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        int auras = this.auras();
        if (auras > 0 && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            if (source.getEntity() instanceof LivingEntity l && this.getTarget() == null) this.setTarget(l);
            if (amount >= 6.0f) {
                // 광휘를 한 겹 벗긴다
                this.entityData.set(DATA_AURAS, auras - 1);
                level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.HOSTILE, 2.0f, 0.6f);
                level.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 2.0, this.getZ(), 30, 0.8, 1.0, 0.8, 0.15);
                if (source.getEntity() instanceof ServerPlayer p) {
                    p.displayClientMessage(Component.translatable(auras - 1 == 0 ? "message.animalfolklore.humbaba.bare" : "message.animalfolklore.humbaba.aura", auras - 1)
                            .withStyle(auras - 1 == 0 ? ChatFormatting.GOLD : ChatFormatting.YELLOW), true);
                }
                return false;
            }
            amount *= 0.1f;
        }
        return super.hurtServer(level, source, amount);
    }

    @Override
    protected boolean showBar() {
        return this.getTarget() != null;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("Auras", this.auras());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.entityData.set(DATA_AURAS, input.getIntOr("Auras", MAX_AURAS));
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return this.getTarget() != null ? PerilRegistry.HUMBABA_ROAR.get() : null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.RAVAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.RAVAGER_DEATH;
    }
}
