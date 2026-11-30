package com.example.animalfolklore.ancient;

import com.example.animalfolklore.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/**
 * 같이 다니는 설화 동물.
 * <ul>
 *   <li>백록 (한국, 한라산 백록담의 흰 사슴 — 신선이 탄다): 산삼으로 길들임(3분의 1). 싸우지 않고 달아나지만,
 *       곁(10블록)의 주인에게 5초마다 재생 I을 걸어 주고, 길들이면 10~20분마다 녹용을 떨어뜨린다. 사과로 번식·회복.</li>
 *   <li>불개 (한국, 가막나라 임금의 개 — 해와 달을 물려다 일식·월식을 낸다): 블레이즈 막대로 길들임(3분의 1).
 *       불에 타지 않고, 문 상대에게 불을 붙인다(4초). 고기로 번식·회복.</li>
 * </ul>
 * 웅크리거나 빈손으로 우클릭하면 앉기/따라오기.
 */
public class AncientCompanion extends TamableAnimal {
    private int auraTimer = 100;
    private int velvetTimer = 12000 + 12000;

    public AncientCompanion(EntityType<? extends AncientCompanion> type, Level level) {
        super(type, level);
    }

    public AncientKind kind() {
        return AncientKind.of(this.getType());
    }

    private boolean isBulgae() {
        return this.kind() == AncientKind.BULGAE;
    }

    public static AttributeSupplier.Builder attributes(AncientKind k) {
        return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, k.health).add(Attributes.MOVEMENT_SPEED, k.speed)
                .add(Attributes.ARMOR, k.armor).add(Attributes.ATTACK_DAMAGE, Math.max(1.0, k.attack)).add(Attributes.FOLLOW_RANGE, 24.0);
    }

    @Override
    protected void registerGoals() {
        boolean fighter = this.kind().fightsBack;
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
        if (fighter) {
            this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.2, true));
        } else {
            this.goalSelector.addGoal(3, new PanicGoal(this, 1.5));
        }
        this.goalSelector.addGoal(4, new BreedGoal(this, 1.0));
        this.goalSelector.addGoal(5, new FollowOwnerGoal(this, 1.1, 8.0f, 2.5f));
        this.goalSelector.addGoal(6, new FollowParentGoal(this, 1.1));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0f));
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
        if (fighter) {
            this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
            this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
            this.targetSelector.addGoal(3, new HurtByTargetGoal(this));
        }
    }

    private boolean isTameItem(ItemStack stack) {
        return this.isBulgae() ? stack.is(Items.BLAZE_ROD) : stack.is(ModItems.WILD_GINSENG.get());
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return this.kind().food.test(stack);
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        Entity e = this.getType().create(level, EntitySpawnReason.BREEDING);
        if (!(e instanceof AncientCompanion baby)) return null;
        if (this.isTame() && this.getOwner() instanceof Player p) {
            baby.tame(p);
        }
        return baby;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(this.level() instanceof ServerLevel level)) return InteractionResult.SUCCESS;
        if (!this.isTame() && this.isTameItem(stack)) {
            stack.consume(1, player);
            if (this.random.nextInt(3) == 0) {
                this.tame(player);
                this.navigation.stop();
                this.setTarget(null);
                this.setOrderedToSit(true);
                level.broadcastEntityEvent(this, (byte) 7);
            } else {
                level.broadcastEntityEvent(this, (byte) 6);
            }
            return InteractionResult.SUCCESS;
        }
        if (this.isTame() && this.isOwnedBy(player)) {
            if (this.isFood(stack) && this.getHealth() < this.getMaxHealth()) {
                stack.consume(1, player);
                this.heal(8.0f);
                return InteractionResult.SUCCESS;
            }
            if (stack.isEmpty() || player.isShiftKeyDown()) {
                this.setOrderedToSit(!this.isOrderedToSit());
                this.navigation.stop();
                this.setTarget(null);
                return InteractionResult.SUCCESS;
            }
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide()) {
            if (this.isBulgae() && this.random.nextInt(4) == 0) {
                this.level().addParticle(ParticleTypes.FLAME, this.getRandomX(0.6), this.getRandomY(), this.getRandomZ(0.6), 0.0, 0.03, 0.0);
            }
            return;
        }
        if (this.isBulgae() || !this.isTame() || this.isBaby()) return;
        // 백록: 신선의 기운 — 곁의 주인에게 재생, 가끔 녹용
        if (--this.auraTimer <= 0) {
            this.auraTimer = 100;
            if (this.getOwner() instanceof Player owner && owner.distanceToSqr(this) < 100.0) {
                owner.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 0, true, true));
            }
        }
        if (--this.velvetTimer <= 0) {
            this.velvetTimer = 12000 + this.random.nextInt(12000);
            if (this.level() instanceof ServerLevel level) {
                this.spawnAtLocation(level, new ItemStack(AncientRegistry.BAEKROK_VELVET.get()));
                if (this.getOwner() instanceof Player owner && owner.distanceToSqr(this) < 1024.0) {
                    owner.displayClientMessage(Component.translatable("message.animalfolklore.baekrok.velvet").withStyle(ChatFormatting.GRAY), true);
                }
            }
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit && this.isBulgae()) target.igniteForSeconds(4.0f);
        return hit;
    }

    @Override
    public boolean wantsToAttack(LivingEntity target, LivingEntity owner) {
        return !(target instanceof TamableAnimal t && t.isTame() && t.getOwner() == owner) && !(target instanceof Player p && owner instanceof Player o && !o.canHarmPlayer(p));
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        if (this.isBulgae()) return this.getTarget() != null ? SoundEvents.FOX_AGGRO : SoundEvents.FOX_AMBIENT;
        return this.random.nextInt(3) == 0 ? SoundEvents.HORSE_AMBIENT : null;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * (this.isBulgae() ? 0.7f : 1.5f);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBulgae() ? SoundEvents.FOX_HURT : SoundEvents.HORSE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return this.isBulgae() ? SoundEvents.FOX_DEATH : SoundEvents.HORSE_DEATH;
    }
}
