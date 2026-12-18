package com.example.animalfolklore.entity;

import java.util.EnumSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.event.EventHooks;
import org.jspecify.annotations.Nullable;

/**
 * 불가사리 (한국 설화, 고려 말) - 쇠를 먹고 자라는 괴물. 곰의 몸, 코끼리 코, 소 꼬리, 범의 다리, 온몸에 쇠바늘 털.
 * 쇠붙이로는 죽일 수 없었고, 불로 물리쳤다고 한다.
 * <ul>
 *   <li><b>중립</b>: 먼저 건드리지 않으면 공격하지 않는다. 동굴 깊은 곳(높이 40 아래)에서만 드물게 나타난다.</li>
 *   <li><b>쇠를 먹는다</b>: 맨눈에 보이는 가까운 <b>철광석</b>(5초에 한 번, 돌로 바뀜)과 바닥에 떨어진
 *       <b>철 주괴·원석·조각·블록</b>만 먹는다. 플레이어가 입고 든 장비는 절대 먹지 않는다.</li>
 *   <li><b>자란다</b>: 먹은 쇠만큼 커지고(최대 2배) 체력·방어가 오른다.</li>
 *   <li><b>돌려받기</b>: 먹은 쇠는 몸속에 쌓여, 쓰러뜨리면 <b>1.5배의 철 원석</b>으로 돌아온다.</li>
 *   <li><b>약점</b>: 쇠로 된 근접 무기는 절반만 들어가고, <b>불 피해는 3배</b>. (납탄 총은 그대로)</li>
 *   <li><b>불사의 쇠 몸</b>: 불이 붙어 있지 않으면 체력 1 아래로 쓰러지지 않는다. 불로 태워야 끝낼 수 있다.</li>
 * </ul>
 */
public class BulgasariEntity extends Monster {
    private static final EntityDataAccessor<Integer> DATA_EATING =
            SynchedEntityData.defineId(BulgasariEntity.class, EntityDataSerializers.INT);
    private static final int MAX_IRON = 32;            // 이만큼 먹으면 2배 크기
    private static final int ORE_COOLDOWN = 100;       // 5초
    private static final int EAT_ANIM = 20;

    private int ironEaten;
    private int oreCooldown;
    /** 쇠 먹기 흡입 / 쇠가시 털 (약패턴 5초씩 번갈아) */
    private int skillCd = 80, inhaleWind, bristleTicks;
    private boolean nextBristle;
    private int warnedAt = -1000;

    public BulgasariEntity(EntityType<? extends BulgasariEntity> type, Level level) {
        super(type, level);
        this.xpReward = 40;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 200.0)
                .add(Attributes.ARMOR, 10.0)                // 쇠바늘 털
                .add(Attributes.ARMOR_TOUGHNESS, 4.0)
                .add(Attributes.MOVEMENT_SPEED, 0.22)
                .add(Attributes.ATTACK_DAMAGE, 12.0)
                .add(Attributes.ATTACK_KNOCKBACK, 1.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8)
                .add(Attributes.FOLLOW_RANGE, 20.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.3, true));
        this.goalSelector.addGoal(4, new SeekIronGoal(this));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        // 중립: 맞았을 때만 반격한다
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    // ------------------------------------------------------------------ 상태

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_EATING, 0);
    }

    /** 먹는 동작 남은 틱. */
    public int getEatingTicks() {
        return this.entityData.get(DATA_EATING);
    }

    public int getIronEaten() {
        return this.ironEaten;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("IronEaten", this.ironEaten);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.ironEaten = input.getIntOr("IronEaten", 0);
        this.applyGrowth(false);
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return this.ironEaten == 0 && super.removeWhenFarAway(distanceToClosestPlayer); // 쇠를 먹은 녀석은 남는다
    }

    /** 먹은 쇠만큼 크기·체력·방어를 올린다. */
    private void applyGrowth(boolean heal) {
        double growth = Math.min(this.ironEaten, MAX_IRON) / (double) MAX_IRON; // 0~1
        setBase(Attributes.SCALE, 1.0 + growth);
        setBase(Attributes.MAX_HEALTH, 200.0 + growth * 100.0);  // 최대 300
        setBase(Attributes.ARMOR, 10.0 + growth * 4.0);          // 최대 14
        setBase(Attributes.ARMOR_TOUGHNESS, 4.0 + growth * 2.0);  // 최대 6
        setBase(Attributes.ATTACK_DAMAGE, 12.0 + growth * 6.0);  // 최대 18
        if (heal) {
            this.heal(4.0f);
        }
    }

    private void setBase(net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute, double value) {
        AttributeInstance instance = this.getAttribute(attribute);
        if (instance != null) {
            instance.setBaseValue(value);
        }
    }

    // ------------------------------------------------------------------ 쇠 먹기

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        this.combatSkills(level);
        int eating = this.getEatingTicks();
        if (eating > 0) {
            this.entityData.set(DATA_EATING, eating - 1);
        }
        if (this.oreCooldown > 0) {
            this.oreCooldown--;
        }
        if (this.getTarget() != null || this.tickCount % 10 != 0) {
            return;
        }
        // 바닥에 떨어진 쇠붙이를 먹는다
        for (ItemEntity drop : level.getEntitiesOfClass(ItemEntity.class, this.getBoundingBox().inflate(1.5), e -> ironValue(e.getItem()) > 0)) {
            ItemStack stack = drop.getItem();
            int units = ironValue(stack) * stack.getCount();
            this.eat(level, Math.max(1, units / 9), new ItemParticleOption(ParticleTypes.ITEM, stack)); // 주괴 하나 = 1
            drop.discard();
            return;
        }
        // 맨눈에 보이는 가까운 철광석을 먹는다 (5초에 한 번)
        if (this.oreCooldown <= 0 && EventHooks.canEntityGrief(level, this)) {
            BlockPos ore = this.findExposedOre(level, 2);
            if (ore != null) {
                BlockState state = level.getBlockState(ore);
                level.setBlock(ore, state.is(Blocks.DEEPSLATE_IRON_ORE) ? Blocks.DEEPSLATE.defaultBlockState() : Blocks.STONE.defaultBlockState(), 3);
                this.getLookControl().setLookAt(ore.getX() + 0.5, ore.getY() + 0.5, ore.getZ() + 0.5);
                this.eat(level, 1, new BlockParticleOption(ParticleTypes.BLOCK, state));
                this.oreCooldown = ORE_COOLDOWN;
            }
        }
    }

    private void eat(ServerLevel level, int units, net.minecraft.core.particles.ParticleOptions particle) {
        this.ironEaten = Math.min(this.ironEaten + units, 999);
        this.applyGrowth(true);
        this.entityData.set(DATA_EATING, EAT_ANIM);
        level.sendParticles(particle, this.getX(), this.getY() + this.getBbHeight() * 0.5, this.getZ(), 12, 0.4, 0.3, 0.4, 0.08);
        this.playSound(SoundEvents.ANVIL_LAND, 0.4f, 1.6f);
        this.playSound(SoundEvents.GRINDSTONE_USE, 0.8f, 0.6f); // 와작와작
    }

    /**
     * 쇠붙이 값 (9 = 주괴 하나). 바닥에 있는 것만 먹으므로, 입거나 든 장비는 대상이 아니다.
     */
    static int ironValue(ItemStack stack) {
        Item item = stack.getItem();
        if (item == Items.IRON_INGOT || item == Items.RAW_IRON) return 9;
        if (item == Items.IRON_NUGGET) return 1;
        if (item == Items.IRON_BLOCK || item == Items.RAW_IRON_BLOCK) return 81;
        // 바닥에 버려지거나 떨어진 쇠 장비 (만드는 데 든 주괴 수만큼)
        if (item == Items.IRON_HELMET) return 45;
        if (item == Items.IRON_CHESTPLATE) return 72;
        if (item == Items.IRON_LEGGINGS) return 63;
        if (item == Items.IRON_BOOTS) return 36;
        if (item == Items.CHAINMAIL_HELMET || item == Items.CHAINMAIL_BOOTS) return 18;
        if (item == Items.CHAINMAIL_CHESTPLATE || item == Items.CHAINMAIL_LEGGINGS) return 36;
        if (item == Items.IRON_SWORD || item == Items.IRON_HOE || item == Items.SHEARS) return 18;
        if (item == Items.IRON_AXE || item == Items.IRON_PICKAXE || item == Items.BUCKET) return 27;
        if (item == Items.IRON_SHOVEL) return 9;
        return 0;
    }

    /** 쇠로 된 장비인가 (불가사리에게 맞거나 불가사리를 때리면 내구도가 3배로 닳는다). */
    static boolean isIronGear(ItemStack stack) {
        Item item = stack.getItem();
        return item == Items.IRON_HELMET || item == Items.IRON_CHESTPLATE || item == Items.IRON_LEGGINGS || item == Items.IRON_BOOTS
                || item == Items.CHAINMAIL_HELMET || item == Items.CHAINMAIL_CHESTPLATE || item == Items.CHAINMAIL_LEGGINGS
                || item == Items.CHAINMAIL_BOOTS || isIronWeapon(stack) || item == Items.SHEARS;
    }

    /** 반경 안에서 공기와 맞닿은(맨눈에 보이는) 철광석. */
    @Nullable BlockPos findExposedOre(Level level, int radius) {
        BlockPos center = BlockPos.containing(this.getX(), this.getY() + 0.5, this.getZ());
        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, -1, -radius), center.offset(radius, 2, radius))) {
            if (!level.getBlockState(pos).is(BlockTags.IRON_ORES)) {
                continue;
            }
            boolean exposed = false;
            for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.values()) {
                if (level.getBlockState(pos.relative(dir)).isAir()) {
                    exposed = true;
                    break;
                }
            }
            double d = pos.distSqr(center);
            if (exposed && d < bestDist) {
                bestDist = d;
                best = pos.immutable();
            }
        }
        return best;
    }

    /**
     * 불사의 쇠 몸: 불이 붙어 있지 않으면 쓰러지지 않는다 (체력 1로 버틴다). 불 피해나 /kill은 그대로 들어간다.
     */
    public static void onDeath(net.neoforged.neoforge.event.entity.living.LivingDeathEvent event) {
        if (!(event.getEntity() instanceof BulgasariEntity b) || !(b.level() instanceof ServerLevel level)) return;
        DamageSource src = event.getSource();
        if (b.isOnFire() || src.is(DamageTypeTags.IS_FIRE) || src.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        event.setCanceled(true);
        b.setHealth(1.0f);
        level.sendParticles(ParticleTypes.CRIT, b.getX(), b.getY(0.6), b.getZ(), 20, b.getBbWidth() * 0.5, b.getBbHeight() * 0.3, b.getBbWidth() * 0.5, 0.2);
        b.playSound(SoundEvents.ANVIL_USE, 1.2f, 0.7f);
        if (b.tickCount - b.warnedAt > 200) {
            b.warnedAt = b.tickCount;
            for (net.minecraft.server.level.ServerPlayer p : level.getEntitiesOfClass(net.minecraft.server.level.ServerPlayer.class, b.getBoundingBox().inflate(24))) {
                p.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.animalfolklore.bulgasari.immortal")
                        .withStyle(net.minecraft.ChatFormatting.GOLD), true);
            }
        }
    }

    // ------------------------------------------------------------------ 전투

    private void combatSkills(ServerLevel level) {
        if (this.bristleTicks > 0) {
            this.bristleTicks--;
            if (this.tickCount % 4 == 0) level.sendParticles(ParticleTypes.CRIT, this.getX(), this.getY() + this.getBbHeight() * 0.7, this.getZ(), 6, 0.6, 0.4, 0.6, 0.05);
        }
        LivingEntity t = this.getTarget();
        if (this.inhaleWind > 0) {   // 입을 벌리고 빨아들인다
            this.getNavigation().stop();
            if (--this.inhaleWind == 0 && t != null && this.distanceToSqr(t) < 5 * 5) {
                if (com.example.animalfolklore.combat.Patterns.hitWeak(level, this, t)) {
                    t.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOWNESS, 40, 0), this);
                    for (net.minecraft.world.entity.EquipmentSlot slot : new net.minecraft.world.entity.EquipmentSlot[] {net.minecraft.world.entity.EquipmentSlot.HEAD, net.minecraft.world.entity.EquipmentSlot.CHEST,
                            net.minecraft.world.entity.EquipmentSlot.LEGS, net.minecraft.world.entity.EquipmentSlot.FEET, net.minecraft.world.entity.EquipmentSlot.MAINHAND}) {
                        ItemStack st = t.getItemBySlot(slot);
                        if (!st.isEmpty() && st.isDamageableItem() && net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(st.getItem()).getPath().matches(".*(iron|chainmail|chain).*")) st.hurtAndBreak(3, t, slot);
                    }
                }
                this.playSound(SoundEvents.ANVIL_HIT, 1.0f, 0.6f);
            }
            return;
        }
        if (t == null || !t.isAlive() || --this.skillCd > 0) return;
        if (this.distanceToSqr(t) > 5 * 5) { this.skillCd = 10; return; }
        this.skillCd = 100;
        if (this.nextBristle) {
            this.bristleTicks = 60;
            this.playSound(SoundEvents.ARMOR_EQUIP_IRON.value(), 1.5f, 0.6f);
        } else {
            this.inhaleWind = 14;
            this.playSound(SoundEvents.PANDA_SNEEZE, 1.2f, 0.4f);
        }
        this.nextBristle = !this.nextBristle;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (this.bristleTicks > 0 && source.getDirectEntity() instanceof LivingEntity att && att == source.getEntity() && att != this && att.distanceToSqr(this) < 6 * 6) {
            if (att.hurtServer(level, this.damageSources().thorns(this), com.example.animalfolklore.combat.Patterns.weak(this))) att.addEffect(com.example.animalfolklore.registry.ModEffects.bleeding(40), this);   // 쇠가시 털
        }
        if (source.is(DamageTypeTags.IS_FIRE)) {
            amount *= 3.0f; // 불로 물리친다
        } else if (source.getDirectEntity() instanceof LivingEntity attacker && source.getDirectEntity() == source.getEntity()
                && !source.is(DamageTypeTags.IS_PROJECTILE)
                && isIronWeapon(attacker.getMainHandItem())) {
            amount *= 0.5f; // 쇠붙이는 먹어 버린다
            attacker.getMainHandItem().hurtAndBreak(2, attacker, net.minecraft.world.entity.EquipmentSlot.MAINHAND); // 내구도 3배(기본 1 + 2)
            level.sendParticles(ParticleTypes.CRIT, this.getX(), this.getY() + this.getBbHeight() * 0.6, this.getZ(), 6, 0.3, 0.3, 0.3, 0.1);
            this.playSound(SoundEvents.ANVIL_HIT, 0.5f, 1.8f);
        }
        return super.hurtServer(level, source, amount);
    }

    private static boolean isIronWeapon(ItemStack stack) {
        Item item = stack.getItem();
        return item == Items.IRON_SWORD || item == Items.IRON_AXE || item == Items.IRON_PICKAXE
                || item == Items.IRON_SHOVEL || item == Items.IRON_HOE
                || item == com.example.animalfolklore.registry.ModItems.CURSED_CLAW_BLADE.get(); // 철 검이 바탕
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit) {
            this.playSound(SoundEvents.IRON_GOLEM_ATTACK, 1.0f, 0.7f);
            if (target instanceof LivingEntity living) {
                this.gnawIronGear(level, living);
            }
        }
        return hit;
    }

    /**
     * 맞은 상대가 입고 든 쇠 장비의 내구도가 3배로 닳는다.
     * 갑옷은 맞을 때마다 보통 (피해/4, 최소 1)만큼 닳으니 그 2배를 더 깎고, 든 쇠 무기·도구도 같은 만큼 3배로 깎는다.
     */
    private void gnawIronGear(ServerLevel level, LivingEntity target) {
        int wear = Math.max(1, (int) (this.getAttributeValue(Attributes.ATTACK_DAMAGE) / 4.0f));
        boolean any = false;
        for (net.minecraft.world.entity.EquipmentSlot slot : net.minecraft.world.entity.EquipmentSlot.values()) {
            ItemStack stack = target.getItemBySlot(slot);
            if (stack.isEmpty() || !isIronGear(stack)) {
                continue;
            }
            boolean armor = slot.getType() == net.minecraft.world.entity.EquipmentSlot.Type.HUMANOID_ARMOR;
            stack.hurtAndBreak(armor ? wear * 2 : wear * 3, target, slot);
            any = true;
        }
        if (any) {
            this.playSound(SoundEvents.GRINDSTONE_USE, 0.7f, 1.4f);
            level.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY(0.5), target.getZ(), 8, 0.3, 0.4, 0.3, 0.05);
        }
    }

    /** 먹은 쇠를 1.5배의 철 원석으로 돌려준다 (드롭 테이블의 기본 드롭과 별도). */
    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (this.level() instanceof ServerLevel level && this.ironEaten > 0 && this.isDeadOrDying()) { // 불사로 버티면 돌려주지 않는다
            int raw = Mth.ceil(this.ironEaten * 1.5);
            while (raw > 0) {
                int n = Math.min(raw, 64);
                this.spawnAtLocation(level, new ItemStack(Items.RAW_IRON, n));
                raw -= n;
            }
        }
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.RAVAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.IRON_GOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.IRON_GOLEM_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.7f;
    }

    /** 근처(8블록)의 맨눈에 보이는 철광석이나 떨어진 쇠붙이 쪽으로 걸어간다. */
    static class SeekIronGoal extends Goal {
        private final BulgasariEntity bulgasari;
        private @Nullable BlockPos goal;

        SeekIronGoal(BulgasariEntity bulgasari) {
            this.bulgasari = bulgasari;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (bulgasari.getTarget() != null || bulgasari.tickCount % 40 != 0) {
                return false;
            }
            List<ItemEntity> drops = bulgasari.level().getEntitiesOfClass(ItemEntity.class, bulgasari.getBoundingBox().inflate(8.0),
                    e -> ironValue(e.getItem()) > 0);
            if (!drops.isEmpty()) {
                this.goal = drops.get(0).blockPosition();
                return true;
            }
            if (bulgasari.oreCooldown > 0) {
                return false;
            }
            this.goal = bulgasari.findExposedOre(bulgasari.level(), 8);
            return this.goal != null && bulgasari.findExposedOre(bulgasari.level(), 2) == null;
        }

        @Override
        public boolean canContinueToUse() {
            return this.goal != null && bulgasari.getTarget() == null && !bulgasari.getNavigation().isDone();
        }

        @Override
        public void start() {
            if (this.goal != null) {
                bulgasari.getNavigation().moveTo(this.goal.getX() + 0.5, this.goal.getY(), this.goal.getZ() + 0.5, 0.9);
            }
        }

        @Override
        public void stop() {
            this.goal = null;
        }
    }
}
