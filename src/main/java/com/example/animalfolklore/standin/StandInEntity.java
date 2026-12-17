package com.example.animalfolklore.standin;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * 대타 (시험용): 크리에이티브로 구경할 때 서바이벌 플레이어 대신 "사람이 있다"는 판정을 내 주는 허수아비 전사.
 * 2026-12-17부터 "스티브"에 맞췄다: 체력 30, 다이아 투구·갑옷·바지·신발(보호 IV·내구성 III), 날카로움 V·내구성 III 다이아 검,
 * 무한·힘 V 활, 왼손에 내구성 III 방패(8블록 안이면 든다), 체력 10 이하면 무한 황금사과를 먹는다. 6블록보다 멀고 24블록 안에서 눈에 보이면 활(풀 차지, 1초에 한 발), 가까우면 검으로 싸운다.
 * <ul>
 *   <li>중간보스 자리(사방신 제단·둥지 돌·사흉 보금자리)와 사방신이 나오는 곳(분화구·물 빠진 방·산신각·정자)이 이 대타도 사람으로 센다.</li>
 *   <li>제자리에 서 있다가 둘레 16블록의 적대 몹에게 덤빈다. 맞으면 맞받아친다. 사라지지 않는다.</li>
 *   <li>보스가 플레이어만 노리는 기술은 대타를 노리지 않을 수 있다 (대타가 먼저 때리면 대부분 맞받아친다).</li>
 * </ul>
 */
public class StandInEntity extends PathfinderMob {
    public StandInEntity(EntityType<? extends StandInEntity> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
        this.setCustomName(Component.translatable("entity.animalfolklore.stand_in"));
        this.setCustomNameVisible(true);
        if (!level.isClientSide()) this.equipSteve();
    }

    // ------------------------------------------------------------------ 스티브 장비 (다이아 보호 IV · 날카 V 검 · 무한 힘 V 활)

    /** 황금사과를 먹는 중인지 (먹는 동안은 방패를 내린다). */
    private boolean eatingNow;
    /** 방패는 2초(40틱)마다 57% 확률로 들어서, 들어 올리는 지연을 빼면 실제로는 약 절반만 막는다 (사람이 타이밍을 놓치는 것처럼). */
    private static final float SHIELD_RAISE_CHANCE = 0.57f;
    private static final int SHIELD_WINDOW = 40;
    private int shieldWindow;
    private boolean shieldUp;

    private ItemStack enchanted(ItemStack stack, ResourceKey<Enchantment> key, int lvl) {
        var reg = this.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        stack.enchant(reg.getOrThrow(key), lvl);
        return stack;
    }

    private ItemStack armor(net.minecraft.world.item.Item item) {
        return enchanted(enchanted(new ItemStack(item), Enchantments.PROTECTION, 4), Enchantments.UNBREAKING, 3);
    }

    private ItemStack sword() {
        return enchanted(enchanted(new ItemStack(Items.DIAMOND_SWORD), Enchantments.SHARPNESS, 5), Enchantments.UNBREAKING, 3);
    }

    private ItemStack shield() {
        return enchanted(new ItemStack(Items.SHIELD), Enchantments.UNBREAKING, 3);
    }

    private ItemStack bow() {
        return enchanted(enchanted(new ItemStack(Items.BOW), Enchantments.POWER, 5), Enchantments.INFINITY, 1);
    }

    private void equipSteve() {
        this.setItemSlot(EquipmentSlot.HEAD, armor(Items.DIAMOND_HELMET));
        this.setItemSlot(EquipmentSlot.CHEST, armor(Items.DIAMOND_CHESTPLATE));
        this.setItemSlot(EquipmentSlot.LEGS, armor(Items.DIAMOND_LEGGINGS));
        this.setItemSlot(EquipmentSlot.FEET, armor(Items.DIAMOND_BOOTS));
        this.setItemSlot(EquipmentSlot.MAINHAND, sword());
        this.setItemSlot(EquipmentSlot.OFFHAND, shield());   // 방패 (내구성 III). 황금사과는 무한이라 먹을 때만 주 손에 든다.
        for (EquipmentSlot slot : EquipmentSlot.values()) this.setDropChance(slot, 0.0f);   // 시험용: 장비를 떨구지 않는다
    }

    private void holdBow(boolean bow) {
        boolean has = this.getMainHandItem().is(Items.BOW);
        if (bow && !has) this.setItemSlot(EquipmentSlot.MAINHAND, bow());
        else if (!bow && has) this.setItemSlot(EquipmentSlot.MAINHAND, sword());
    }

    /** 체력 10 이하면 황금사과를 먹는다 (1.6초, 그동안은 싸우지 못한다): 재생 II 5초 + 흡수 I. 사과는 무한이라 줄지 않는다. */
    private static final class EatAppleGoal extends Goal {
        private final StandInEntity me;
        private int eating;

        EatAppleGoal(StandInEntity me) {
            this.me = me;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            return this.me.getHealth() <= 10.0f && this.me.isAlive();
        }

        @Override
        public boolean canContinueToUse() {
            return this.eating > 0;
        }

        private ItemStack prevMain = ItemStack.EMPTY;

        @Override
        public void start() {
            this.eating = 32;
            this.me.getNavigation().stop();
            if (this.me.isUsingItem()) this.me.stopUsingItem();
            this.me.eatingNow = true;
            this.prevMain = this.me.getMainHandItem().copy();
            this.me.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.GOLDEN_APPLE));
        }

        @Override
        public void stop() {
            this.me.eatingNow = false;
            if (!this.prevMain.isEmpty()) this.me.setItemSlot(EquipmentSlot.MAINHAND, this.prevMain);
            this.prevMain = ItemStack.EMPTY;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            if (this.eating % 4 == 0) this.me.playSound(SoundEvents.GENERIC_EAT.value(), 0.8f, 1.0f);
            if (--this.eating > 0) return;
            this.me.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1));
            this.me.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 2400, 0));
            this.me.playSound(SoundEvents.PLAYER_BURP, 0.6f, 1.0f);
        }
    }

    /** 먼 거리에서 활을 쏜다: 풀 차지(화살 속도 3.0) 치명타 화살, 무한이라 화살은 줄지 않고 주울 수도 없다. */
    private static final class BowGoal extends Goal {
        private final StandInEntity me;
        private int cooldown = 10;

        BowGoal(StandInEntity me) {
            this.me = me;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        private boolean inRange() {
            LivingEntity t = this.me.getTarget();
            if (t == null || !t.isAlive()) return false;
            double d = this.me.distanceToSqr(t);
            return d > 6.0 * 6.0 && d < 24.0 * 24.0 && this.me.hasLineOfSight(t);
        }

        @Override
        public boolean canUse() {
            return this.inRange();
        }

        @Override
        public boolean canContinueToUse() {
            return this.inRange();
        }

        @Override
        public void start() {
            this.me.holdBow(true);
            this.me.getNavigation().stop();
            this.cooldown = Math.max(this.cooldown, 10);
        }

        @Override
        public void stop() {
            this.me.holdBow(false);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity t = this.me.getTarget();
            if (t == null) return;
            this.me.getLookControl().setLookAt(t, 30.0f, 30.0f);
            if (--this.cooldown > 0) return;
            this.cooldown = 20;
            ItemStack bow = this.me.getMainHandItem();
            AbstractArrow arrow = ProjectileUtil.getMobArrow(this.me, new ItemStack(Items.ARROW), 1.0f, bow);
            double dx = t.getX() - this.me.getX(), dz = t.getZ() - this.me.getZ();
            double dy = t.getY(0.33) - arrow.getY();
            arrow.shoot(dx, dy + Math.sqrt(dx * dx + dz * dz) * 0.2, dz, 3.0f, 1.0f);
            arrow.setCritArrow(true);
            arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
            this.me.level().addFreshEntity(arrow);
            this.me.playSound(SoundEvents.SKELETON_SHOOT, 1.0f, 1.0f);
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 30.0)
                .add(Attributes.ATTACK_DAMAGE, 1.0)   // 맨손 기본 1 + 손에 든 검의 피해 (플레이어와 같다)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.FOLLOW_RANGE, 24.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(0, new EatAppleGoal(this));
        this.goalSelector.addGoal(1, new BowGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, true));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Mob.class, 10, true, false, (t, l) -> t instanceof Enemy && !com.example.animalfolklore.entity.Allies.tamedMonster(t) && t.distanceTo(this) < 16));
    }

    /** 상대가 8블록 안이고 활을 들지 않았으며 먹는 중이 아니면 왼손 방패를 든다. 방패가 부서지면 새 방패를 꺼낸다(예비 방패). */
    private void shieldTick() {
        ItemStack off = this.getOffhandItem();
        if (off.isEmpty()) {
            if (this.tickCount % 100 == 0) this.setItemSlot(EquipmentSlot.OFFHAND, shield());
            return;
        }
        if (!off.is(Items.SHIELD)) return;
        LivingEntity t = this.getTarget();
        boolean want = t != null && t.isAlive() && this.distanceToSqr(t) < 64.0 && !this.eatingNow && !this.getMainHandItem().is(Items.BOW);
        if (want && --this.shieldWindow <= 0) {
            this.shieldWindow = SHIELD_WINDOW;
            this.shieldUp = this.random.nextFloat() < SHIELD_RAISE_CHANCE;
        }
        boolean raise = want && this.shieldUp;
        if (raise && !this.isUsingItem()) this.startUsingItem(net.minecraft.world.InteractionHand.OFF_HAND);
        else if (!raise && this.isUsingItem() && this.getUsedItemHand() == net.minecraft.world.InteractionHand.OFF_HAND) this.stopUsingItem();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide()) this.shieldTick();
        // 둘레 적대 몹이 상대가 없거나 크리에이티브 플레이어만 보고 있으면 대타를 노리게 한다 (플레이어 대신 맞아 준다)
        if (this.level() instanceof ServerLevel level && this.tickCount % 20 == 3) {
            for (Mob m : level.getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(24.0), e -> e instanceof net.minecraft.world.entity.monster.Enemy && e.isAlive() && e != this)) {
                LivingEntity t = m.getTarget();
                if (t == null || !t.isAlive() || t instanceof Player p && (p.isCreative() || p.isSpectator())) m.setTarget(this);
            }
        }
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    // ------------------------------------------------------------------ "사람이 있다" 판정

    /** 서바이벌 플레이어인가, 또는 대타인가. */
    public static boolean counts(net.minecraft.world.entity.Entity e) {
        if (e instanceof Player p) return !p.isCreative() && !p.isSpectator() && p.isAlive();
        return e instanceof StandInEntity s && s.isAlive();
    }

    /** 둘레의 대타들 (서바이벌 플레이어 판정에 덧붙인다). */
    public static List<StandInEntity> near(ServerLevel level, Vec3 c, double r, double h) {
        return new ArrayList<>(level.getEntitiesOfClass(StandInEntity.class, new AABB(c, c).inflate(r, h, r), LivingEntity::isAlive));
    }

    /** 판정 대상들: 서바이벌 플레이어 + 대타. */
    public static List<LivingEntity> watchers(ServerLevel level, Vec3 c, double r, double h) {
        List<LivingEntity> out = new ArrayList<>();
        for (Player p : level.players()) if (counts(p)) out.add(p);
        out.addAll(near(level, c, r, h));
        return out;
    }
}
