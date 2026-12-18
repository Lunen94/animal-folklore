package com.example.animalfolklore.beast;

import com.example.animalfolklore.registry.ModEffects;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 바실리스크 (유럽 설화, 플리니우스 『박물지』) — 머리에 왕관 같은 볏을 쓴 뱀의 왕. 눈빛만으로 사람을 죽이고, 숨결에 풀이 시들고
 * 바위가 갈라진다. 거울에 자기 눈빛이 비치면 스스로 쓰러진다고 한다. 상급 엘리트 적대.
 * <ul>
 *   <li>사막·악지의 밤에 나온다. 체력 180, 방어 12.</li>
 *   <li><b>죽음의 눈빛</b>: 16블록 안에서 그 눈을 <b>1.5초 동안 마주 보면</b> 시듦 II 5초 + 구속 IV 3초 + 피해 6 (5초에 한 번).
 *       눈을 마주 보기 시작하면 눈에서 붉은 빛이 인다. <b>방패를 들고 있으면</b> 눈빛이 되비쳐 바실리스크가 피해 20을 받고 3초 기절한다.</li>
 *   <li><b>독 숨결</b> (6초마다, 앞 8블록 부채꼴): 독 II 5초, 앞에 난 풀·꽃이 시든다.</li>
 *   <li>물기 10 + 독 4초.</li>
 * </ul>
 */
public class BasiliskEntity extends Monster {
    private final Map<UUID, Integer> gaze = new HashMap<>();
    private final Map<UUID, Long> gazeCooldown = new HashMap<>();
    private int breathCooldown = 80;

    public BasiliskEntity(EntityType<? extends BasiliskEntity> type, Level level) {
        super(type, level);
        this.xpReward = 40;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 200.0)
                .add(Attributes.ARMOR, 10.0)
                .add(Attributes.ARMOR_TOUGHNESS, 4.0)
                .add(Attributes.MOVEMENT_SPEED, 0.26)
                .add(Attributes.ATTACK_DAMAGE, 12.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6)
                .add(Attributes.FOLLOW_RANGE, 32.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16.0f));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level) || this.hasEffect(ModEffects.STUN)) return;
        Vec3 eye = this.getEyePosition();
        long now = level.getGameTime();
        for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(16), pl -> pl.isAlive() && !pl.isSpectator() && !pl.isCreative())) {
            UUID id = p.getUUID();
            Vec3 toEye = eye.subtract(p.getEyePosition()).normalize();
            boolean looking = p.getViewVector(1.0f).dot(toEye) > 0.93 && p.hasLineOfSight(this) && now >= this.gazeCooldown.getOrDefault(id, 0L);
            int n = looking ? this.gaze.getOrDefault(id, 0) + 1 : 0;
            this.gaze.put(id, n);
            if (n > 0 && n % 5 == 0) level.sendParticles(ParticleTypes.DUST_PLUME, eye.x, eye.y, eye.z, 3, 0.1, 0.1, 0.1, 0.0);
            if (n >= 30) {
                this.gaze.put(id, 0);
                this.gazeCooldown.put(id, now + 100);
                this.deadlyGaze(level, p);
            }
        }
        LivingEntity t = this.getTarget();
        if (t != null && --this.breathCooldown <= 0 && this.distanceToSqr(t) < 8 * 8) {
            this.breathCooldown = 120;
            this.breath(level);
        }
    }

    private void deadlyGaze(ServerLevel level, Player p) {
        if (p.isBlocking()) {
            // 방패에 되비친 제 눈빛에 쓰러진다
            this.hurtServer(level, this.damageSources().magic(), 20.0f);
            this.addEffect(new MobEffectInstance(ModEffects.STUN, 60, 0));
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.SHIELD_BLOCK.value(), SoundSource.HOSTILE, 2.0f, 0.6f);
            level.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getEyeY(), this.getZ(), 20, 0.3, 0.3, 0.3, 0.1);
            if (p instanceof ServerPlayer sp) sp.displayClientMessage(Component.translatable("message.animalfolklore.basilisk.reflect").withStyle(ChatFormatting.GOLD), true);
            return;
        }
        p.hurtServer(level, this.damageSources().indirectMagic(this, this), com.example.animalfolklore.combat.Patterns.weak(this));   // 약패턴
        p.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 1), this);
        p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 3), this);
        level.playSound(null, p.getX(), p.getY(), p.getZ(), BeastRegistry.BASILISK_HISS.get(), SoundSource.HOSTILE, 2.0f, 0.7f);
        if (p instanceof ServerPlayer sp) sp.displayClientMessage(Component.translatable("message.animalfolklore.basilisk.gaze").withStyle(ChatFormatting.DARK_RED), true);
    }

    private void breath(ServerLevel level) {
        Vec3 dir = this.getViewVector(1.0f).multiply(1, 0, 1).normalize();
        Vec3 mouth = this.getEyePosition();
        level.playSound(null, this.getX(), this.getY(), this.getZ(), BeastRegistry.BASILISK_HISS.get(), SoundSource.HOSTILE, 2.0f, 1.0f);
        for (int i = 1; i <= 8; i++) {
            Vec3 p = mouth.add(dir.scale(i));
            level.sendParticles(ParticleTypes.SNEEZE, p.x, p.y - 0.3, p.z, 6, 0.15 * i, 0.2, 0.15 * i, 0.01);
            // 앞에 난 풀·꽃이 시든다
            BlockPos b = BlockPos.containing(p.x, this.getY(), p.z);
            for (BlockPos q : new BlockPos[] {b, b.above()}) {
                var st = level.getBlockState(q);
                if (st.is(BlockTags.FLOWERS) || st.is(Blocks.SHORT_GRASS) || st.is(Blocks.TALL_GRASS) || st.is(Blocks.FERN)) {
                    level.setBlockAndUpdate(q, Blocks.AIR.defaultBlockState());
                    level.sendParticles(ParticleTypes.ASH, q.getX() + 0.5, q.getY() + 0.3, q.getZ() + 0.5, 4, 0.2, 0.2, 0.2, 0.0);
                }
            }
        }
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(8.0, 2.0, 8.0), e -> e != this && e.isAlive())) {
            Vec3 to = e.position().subtract(this.position()).multiply(1, 0, 1);
            if (to.lengthSqr() < 64 && to.normalize().dot(dir) > 0.6) {
                e.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1), this);
            }
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity l) l.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 0), this);
        return hit;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return BeastRegistry.BASILISK_HISS.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.HOGLIN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.HOGLIN_DEATH;
    }
}
