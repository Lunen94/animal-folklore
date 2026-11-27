package com.example.animalfolklore.norse;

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
import com.example.animalfolklore.kfolk.Kfolk;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * 드베르그 (북유럽) — 땅속 대장간에서 신들의 보물을 벼린 난쟁이 대장장이. 일반급 중립, 체력 16. 네더 현무암 지대에 산다. 불에 타지 않는다.
 * 가만히 서서 광석을 두드린다. 철 주괴 4개를 건네면 쇠 연장·무기·사슬 갑옷 가운데 하나를, 금 주괴 4개를 건네면 황금 사과를 돌려준다
 * (한 번 받으면 30초 쉰다). 맞으면 망치로 반격한다. 드롭: 드베르그의 쇠망치 조각.
 */
public class DvergrEntity extends PathfinderMob {
    private static final Item[] IRON_GIFTS = {Items.IRON_PICKAXE, Items.IRON_SWORD, Items.IRON_AXE, Items.IRON_SHOVEL, Items.CHAINMAIL_CHESTPLATE, Items.CHAINMAIL_HELMET, Items.SHIELD};
    private int forgeCooldown;

    public DvergrEntity(EntityType<? extends DvergrEntity> type, Level level) {
        super(type, level);
        this.xpReward = 3;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 16.0).add(Attributes.ARMOR, 2.0).add(Attributes.MOVEMENT_SPEED, 0.22)
                .add(Attributes.ATTACK_DAMAGE, 4.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.5).add(Attributes.FOLLOW_RANGE, 16.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, true));
        this.goalSelector.addGoal(6, new RandomStrollGoal(this, 0.5, 240));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0f));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean iron = stack.is(Items.IRON_INGOT), gold = stack.is(Items.GOLD_INGOT);
        if (!(iron || gold) || this.getTarget() != null) return super.mobInteract(player, hand);
        if (!(this.level() instanceof ServerLevel level)) return InteractionResult.SUCCESS;
        if (this.forgeCooldown > 0 || stack.getCount() < 4) {
            Kfolk.tell(player, this.forgeCooldown > 0 ? "dvergr.busy" : "dvergr.more", ChatFormatting.GRAY);
            return InteractionResult.SUCCESS;
        }
        stack.consume(4, player);
        ItemStack gift = gold ? new ItemStack(Items.GOLDEN_APPLE) : new ItemStack(IRON_GIFTS[this.random.nextInt(IRON_GIFTS.length)]);
        ItemEntity it = new ItemEntity(level, this.getX(), this.getEyeY(), this.getZ(), gift);
        Vec3 to = player.position().subtract(this.position()).normalize().scale(0.25);
        it.setDeltaMovement(to.x, 0.25, to.z);
        level.addFreshEntity(it);
        this.forgeCooldown = 600;
        this.swing(InteractionHand.MAIN_HAND);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ANVIL_USE, SoundSource.NEUTRAL, 1.0f, 1.0f);
        level.sendParticles(ParticleTypes.LAVA, this.getX(), this.getY() + 0.8, this.getZ(), 6, 0.2, 0.2, 0.2, 0.0);
        Kfolk.tell(player, "dvergr.gift", ChatFormatting.GOLD);
        return InteractionResult.SUCCESS;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        if (this.forgeCooldown > 0) this.forgeCooldown--;
        if (this.getTarget() == null && this.getNavigation().isDone() && this.tickCount % 30 == 0) {   // 탕, 탕
            this.swing(InteractionHand.MAIN_HAND);
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ANVIL_LAND, SoundSource.NEUTRAL, 0.25f, 1.6f);
            level.sendParticles(ParticleTypes.SMALL_FLAME, this.getX(), this.getY() + 0.5, this.getZ(), 2, 0.2, 0.1, 0.2, 0.02);
        }
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.VINDICATOR_AMBIENT;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.7f;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.VINDICATOR_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.VINDICATOR_DEATH;
    }
}
