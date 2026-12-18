package com.example.animalfolklore.kelite;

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
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * 삽살개 (한국) — 귀신을 쫓는다는 털북숭이 토종개. 엘리트 우호, 체력 60 · 방어 4 · 공격 8.
 * 고기(날것·익힌 것, 태그 minecraft:meat)로 길들인다(3분의 1 확률). 길들이면 따라다니며 주인을 지키고, 웅크려 우클릭하면 앉는다.
 * 길들인 삽살개 둘에게 고기를 주면(체력이 가득할 때) 새끼를 낳는다. 다쳤을 때 고기를 주면 회복. 새끼도 같은 주인을 따른다.
 * 귀신 계열(태그 animalfolklore:ghosts — 손각시·몽달귀신·객귀·아귀·달걀귀신·물귀신·구울 등)은 길들이지 않아도 먼저 문다(귀신에게 피해 2배).
 * 주인이 <b>삽살개 방어구</b>를 들고 우클릭하면 입힌다(방어 +12 · 강도 +3 · 체력 +20). 빈손으로 웅크려 우클릭하면 벗긴다.
 */
public class SapsalEntity extends TamableAnimal {
    public static final TagKey<EntityType<?>> GHOSTS = TagKey.create(Registries.ENTITY_TYPE, KeliteRegistry.id("ghosts"));

    public SapsalEntity(EntityType<? extends SapsalEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 70.0).add(Attributes.ARMOR, 3.0)
                .add(Attributes.ARMOR_TOUGHNESS, 0.0).add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.ATTACK_DAMAGE, 7.0).add(Attributes.FOLLOW_RANGE, 24.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.2, true));
        this.goalSelector.addGoal(4, new BreedGoal(this, 1.0));
        this.goalSelector.addGoal(5, new FollowOwnerGoal(this, 1.1, 8.0f, 2.5f));
        this.goalSelector.addGoal(6, new FollowParentGoal(this, 1.1));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0f));
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(3, new HurtByTargetGoal(this));
        // 귀신 + 둘레의 적대 몹 모두 (크리퍼·거미·좀비 등, 사용자 결정 2026-12-11). 중립 몹(엔더맨·좀비 피글린 등)과 보스급(최대 체력 200 넘음)은 건드리지 않는다.
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Mob.class, 10, true, false, (t, l) -> t.getType().is(GHOSTS)
                || (t instanceof Enemy && !(t instanceof net.minecraft.world.entity.NeutralMob) && t.getMaxHealth() <= 200.0f && !com.example.animalfolklore.entity.Allies.tamedMonster(t))));
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(net.minecraft.tags.ItemTags.MEAT);
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        SapsalEntity baby = KeliteRegistry.SAPSAL.get().create(level, net.minecraft.world.entity.EntitySpawnReason.BREEDING);
        if (baby != null && this.isTame() && this.getOwner() instanceof Player p) baby.tame(p);   // 새끼도 주인을 따른다
        return baby;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(this.level() instanceof ServerLevel level)) return InteractionResult.SUCCESS;
        if (!this.isTame() && this.isFood(stack)) {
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
            if ((stack.is(KeliteRegistry.SAPSAL_ARMOR.get()) || stack.is(net.minecraft.world.item.Items.WOLF_ARMOR)) && this.getItemBySlot(EquipmentSlot.BODY).isEmpty()) {   // 바닐라 늑대 갑옷도 입는다
                this.setItemSlot(EquipmentSlot.BODY, stack.split(1));
                this.playSound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.0f, 0.8f);
                return InteractionResult.SUCCESS;
            }
            if (stack.isEmpty() && player.isShiftKeyDown() && !this.getItemBySlot(EquipmentSlot.BODY).isEmpty()) {
                ItemStack old = this.getItemBySlot(EquipmentSlot.BODY);
                this.setItemSlot(EquipmentSlot.BODY, ItemStack.EMPTY);
                if (!player.getInventory().add(old)) this.spawnAtLocation(level, old);
                this.playSound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.0f, 1.2f);
                return InteractionResult.SUCCESS;
            }
            if (stack.isEmpty() || player.isShiftKeyDown()) {
                this.setOrderedToSit(!this.isOrderedToSit());
                this.navigation.stop();
                this.setTarget(null);
                return InteractionResult.SUCCESS;
            }
            if (this.isFood(stack) && this.getHealth() < this.getMaxHealth()) {
                stack.consume(1, player);
                this.heal(10.0f);
                return InteractionResult.SUCCESS;
            }
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target.getType().is(GHOSTS) && target instanceof LivingEntity l) {
            l.hurtServer(level, this.damageSources().magic(), 8.0f);
            level.sendParticles(ParticleTypes.END_ROD, l.getX(), l.getY() + 1.0, l.getZ(), 8, 0.3, 0.5, 0.3, 0.05);
        }
        return hit;
    }

    @Override
    public boolean wantsToAttack(LivingEntity target, LivingEntity owner) {
        return !com.example.animalfolklore.entity.Allies.tamedMonster(target) && !(target instanceof TamableAnimal t && t.isTame() && t.getOwner() == owner) && !(target instanceof Player p && owner instanceof Player o && !o.canHarmPlayer(p));
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        ItemStack armor = this.getItemBySlot(EquipmentSlot.BODY);
        if (!armor.isEmpty()) {
            this.spawnAtLocation(level, armor);
            this.setItemSlot(EquipmentSlot.BODY, ItemStack.EMPTY);
        }
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return this.getTarget() != null ? SoundEvents.FOX_AGGRO : SoundEvents.FOX_AMBIENT;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.55f;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.FOX_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.FOX_DEATH;
    }
}
