package com.example.animalfolklore.norse;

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
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.item.ItemStack;

/**
 * 오딘 (북유럽) — 아스가르드의 주신. 여덟 다리 말 슬레이프니르를 타고 창 궁니르를 든다. 신급 중립, 체력 2600 · 방어 20 · 공격 24.
 * 네더 어딘가의 신전(왕좌가 있는 곳)에 있다. 묠니르를 지니고 말을 걸면 "자격 있는 자"라며 싸울지 묻는다(예·아니오).
 * 결투: 4초마다 궁니르를 던진다(방어를 무시하는 14 피해), 10초마다 바람을 일으켜 8블록 안을 밀쳐 낸다, 슬레이프니르를 몰아 쫓는다.
 * 이기면: 궁니르·오딘의 투구·오딘의 망토 가운데 하나를 주고, 슬레이프니르가 이긴 사람의 것이 되며, 64블록 안 왕좌가 그 사람의 권역이 된다.
 */
public class OdinEntity extends DuelBoss {
    private int spear = 80, gale = 200;

    public OdinEntity(EntityType<? extends OdinEntity> type, Level level) {
        super(type, level, BossEvent.BossBarColor.YELLOW);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return base(2600, 20, 24, 0.3);
    }

    @Override
    protected String key() {
        return "odin";
    }

    @Override
    protected @Nullable String unworthy(Player p) {
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
            if (p.getInventory().getItem(i).is(NorseRegistry.MJOLNIR.get())) return null;
        }
        return "message.animalfolklore.odin.unworthy";
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level) || !this.dueling()) return;
        LivingEntity t = this.getTarget();
        if (t == null) return;
        if (this.getVehicle() instanceof Mob horse && this.tickCount % 10 == 0) {
            if (this.distanceToSqr(t) > 3.5 * 3.5) horse.getNavigation().moveTo(t, 1.4); else horse.getNavigation().stop();
        }
        if (this.distanceToSqr(t) < 4 * 4 && this.tickCount % 25 == 0) {
            this.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            this.doHurtTarget(level, t);
        }
        if (--this.spear <= 0 && this.inRange(t, 0, 24)) {
            this.spear = 80;
            this.line(level, this.getEyePosition(), t.getEyePosition(), ParticleTypes.END_ROD, 20);
            t.hurtServer(level, this.damageSources().indirectMagic(this, this), 14.0f);
            this.playSound(SoundEvents.TRIDENT_THROW.value(), 2.0f, 0.7f);
        }
        if (--this.gale <= 0) {
            this.gale = 200;
            level.sendParticles(ParticleTypes.GUST_EMITTER_LARGE, this.getX(), this.getY() + 1.0, this.getZ(), 1, 0, 0, 0, 0);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(8.0), e -> e != this && e != this.getVehicle())) {
                e.knockback(2.5, this.getX() - e.getX(), this.getZ() - e.getZ());
                e.setDeltaMovement(e.getDeltaMovement().add(0, 0.6, 0));
            }
            this.playSound(SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), 2.0f, 0.6f);
        }
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        ItemStack gift = switch (this.random.nextInt(3)) {
            case 0 -> NorseRegistry.GUNGNIR.get().getDefaultInstance();
            case 1 -> NorseRegistry.ODIN_HELM.get().getDefaultInstance();
            default -> NorseRegistry.ODIN_CLOAK.get().getDefaultInstance();
        };
        this.spawnAtLocation(level, gift);
        ServerPlayer winner = this.challengerPlayer(level);
        if (winner == null && source.getEntity() instanceof ServerPlayer sp) winner = sp;
        if (winner == null) return;
        if (this.getVehicle() instanceof SleipnirEntity horse) {
            this.stopRiding();
            horse.tameWithName(winner);
        }
        ThroneBlockEntity throne = ThroneBlockEntity.nearest(level, this.blockPosition(), 64);
        if (throne != null) throne.claim(winner);
        Kfolk.tell(winner, "odin.won", ChatFormatting.GOLD);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.EVOKER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.EVOKER_DEATH;
    }
}
