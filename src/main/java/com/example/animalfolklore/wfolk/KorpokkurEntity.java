package com.example.animalfolklore.wfolk;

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
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * 코로폭쿠루 (아이누) — 머위 잎 아래 사는 작은 사람들. 일반급 우호, 체력 8.
 * 사람이 없으면 큰 잎 아래 웅크려 숨어 있다가, 4블록 안으로 다가오면 나온다. 만난 사람에게 가끔(그 사람마다 2분에 한 번,
 * 40% 확률) 말린 고기나 생선을 던져 준다. 겁이 많아 맞으면 달아난다.
 */
public class KorpokkurEntity extends PathfinderMob {
    private static final EntityDataAccessor<Boolean> DATA_HIDING = SynchedEntityData.defineId(KorpokkurEntity.class, EntityDataSerializers.BOOLEAN);
    private final Map<UUID, Long> lastGift = new HashMap<>();

    public KorpokkurEntity(EntityType<? extends KorpokkurEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 8.0).add(Attributes.MOVEMENT_SPEED, 0.28);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_HIDING, true);
    }

    public boolean isHiding() {
        return this.entityData.get(DATA_HIDING);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.6));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.6) {
            @Override
            public boolean canUse() {
                return !KorpokkurEntity.this.isHiding() && super.canUse();
            }
        });
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0f));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level) || this.tickCount % 10 != 0) return;
        Player near = level.getNearestPlayer(this, 4.0);
        boolean hide = near == null && this.getLastHurtByMob() == null;
        if (hide != this.isHiding()) this.entityData.set(DATA_HIDING, hide);
        if (near == null || near.isSpectator()) return;
        long now = level.getGameTime();
        Long last = this.lastGift.get(near.getUUID());
        if (last != null && now - last < 2400) return;
        this.lastGift.put(near.getUUID(), now);
        if (this.random.nextFloat() >= 0.4f) return;
        ItemStack gift = new ItemStack(switch (this.random.nextInt(4)) {
            case 0 -> Items.COOKED_SALMON;
            case 1 -> Items.COOKED_COD;
            case 2 -> Items.COOKED_PORKCHOP;
            default -> Items.COOKED_MUTTON;
        });
        ItemEntity it = new ItemEntity(level, this.getX(), this.getEyeY(), this.getZ(), gift);
        Vec3 to = near.position().subtract(this.position()).normalize().scale(0.25);
        it.setDeltaMovement(to.x, 0.25, to.z);
        level.addFreshEntity(it);
        this.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        Kfolk.tell(near, "korpokkur.gift", ChatFormatting.GREEN);
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return this.isHiding() ? null : SoundEvents.VILLAGER_AMBIENT;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 1.8f;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.VILLAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.VILLAGER_DEATH;
    }
}
