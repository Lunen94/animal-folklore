package com.example.animalfolklore.uelite;

import net.minecraft.util.Mth;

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
import com.example.animalfolklore.kelite.EliteVisual;
import com.example.animalfolklore.kelite.YongmaEntity;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.item.ItemStack;

/**
 * 우투리 (한국, 아기장수 설화) — 겨드랑이에 작은 날개가 돋은 채 태어난 아기 장수. 억새풀로 탯줄을 잘랐다는 이야기가 전한다.
 * 상급 엘리트 우호, 체력 220 · 방어 12. 물가 평원에서 드물게 만난다(나오는 곳은 사용자 결정 전의 임시 배치).
 * <ul>
 *   <li>구운 콩으로 길들인다(3분의 1 확률). 플레이어를 태우지 않고 곁에서 같이 싸우는 동료다(웅크려 우클릭하면 앉기/일어서기).</li>
 *   <li>완전체가 되면 주인의 길들인 용마(12블록 안)와 합쳐져 <b>용마 우투리</b>(최종 진화)가 된다. 한 몸이라 길찾기가 꼬이지 않는다.
 *       날아다니고 물속에도 들어가며(숨이 막히지 않음), 체력 +30 · 받는 피해 20% 감소 · 이동 속도 +30% · 떨어져도 다치지 않는다.
 *       용마의 안장·마갑은 바닥에 떨어진다. (사용자 결정 2026-12-19) 완전체가 아닌 우투리는 용마에 올라타지 않는다.</li>
 *   <li>길들인 뒤에는 혼자 돌아다니지 않고 주인을 따라온다(9블록 넘게 멀어지면 5.5블록까지). 4블록 안으로는 들어오지 않고, 주인이 구운 콩을 들면 다가온다 ({@link GiveSpaceGoal}). 주인과 24블록(싸우는 중엔 48블록) 넘게 떨어져야 순간이동한다.</li>
 *   <li>길들인 뒤 구운 콩을 100개 먹이면(콩 갑옷을 다 지어 주면) 완전체가 된다 — 체력 +100 · 공격 +8, 콩 갑옷을 두른다.
 *       완전체의 보상은 아직 사용자 결정 전이다.</li>
 * </ul>
 */
public class UtturiEntity extends TamableAnimal implements EliteVisual {
    private static final EntityDataAccessor<Integer> DATA_BEANS = SynchedEntityData.defineId(UtturiEntity.class, EntityDataSerializers.INT);
    public static final int FULL_BEANS = 100;
    /** 구운 콩 하나가 채우는 체력. 체력이 가득일 때 먹인 콩만 완전체 진행으로 센다. */
    public static final float BEAN_HEAL = 15.0f;
    private static final Identifier FULL_SCALE = com.example.animalfolklore.AnimalFolklore.id("utturi_full_scale");
    private static final Identifier FULL_HP = com.example.animalfolklore.AnimalFolklore.id("utturi_full_hp");
    private static final Identifier FULL_ATK = com.example.animalfolklore.AnimalFolklore.id("utturi_full_atk");
    /** 용마 우투리 (최종 진화): 완전체가 주인의 용마와 합쳐진 한 몸. 날고 물속에 들어가며, 체력 +30 · 받는 피해 20% 감소 · 이동 속도 +30%. */
    private static final EntityDataAccessor<Boolean> DATA_DRAGON = SynchedEntityData.defineId(UtturiEntity.class, EntityDataSerializers.BOOLEAN);
    /** 용마의 기본 이동 속도 (YongmaEntity.createAttributes 와 같은 값). 용마 우투리의 땅 이동·비행 이동 기준. */
    private static final double DRAGON_BASE_SPEED = 0.32;
    private static final Identifier DRAGON_HP = com.example.animalfolklore.AnimalFolklore.id("utturi_dragon_hp");
    private static final Identifier DRAGON_SPEED = com.example.animalfolklore.AnimalFolklore.id("utturi_dragon_speed");
    private static final Identifier DRAGON_FLY = com.example.animalfolklore.AnimalFolklore.id("utturi_dragon_fly");
    private static final Identifier DRAGON_SWIM = com.example.animalfolklore.AnimalFolklore.id("utturi_dragon_swim");
    /** 순간이동 거리: 싸우지 않을 때 24블록, 싸우는 중이면 48블록 넘게 주인과 떨어져야 주인 곁으로 간다. */
    private static final double TELEPORT_IDLE = 24.0, TELEPORT_COMBAT = 48.0;
    private static final double MAX_ABOVE_OWNER = 24.0;
    private Goal follow;
    private boolean dragonApplied;

    public UtturiEntity(EntityType<? extends UtturiEntity> type, Level level) {
        super(type, level);
        this.xpReward = 30;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 220.0).add(Attributes.ARMOR, 8.0)
                .add(Attributes.ARMOR_TOUGHNESS, 2.0).add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.ATTACK_DAMAGE, 10.0).add(Attributes.FOLLOW_RANGE, 32.0).add(Attributes.FLYING_SPEED, 0.45);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_BEANS, 0);
        builder.define(DATA_DRAGON, false);
    }

    public boolean isDragon() {
        return this.entityData.get(DATA_DRAGON);
    }

    @Override
    public boolean visualFlag() {
        return this.isDragon();
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA_DRAGON.equals(key)) this.refreshDimensions();
    }

    /** 용마 우투리는 용마 몸집(너비 1.4 · 키 2.5). getScale()이 곱해지므로 미리 나눈다. */
    @Override
    public net.minecraft.world.entity.EntityDimensions getDefaultDimensions(net.minecraft.world.entity.Pose pose) {
        if (!this.isDragon()) return super.getDefaultDimensions(pose);
        float sc = Math.max(0.1f, this.getScale());
        return net.minecraft.world.entity.EntityDimensions.scalable(1.4f / sc, 2.5f / sc);
    }

    public boolean isFull() {
        return this.entityData.get(DATA_BEANS) >= FULL_BEANS;
    }

    @Override
    public int visualForm() {
        return this.isFull() ? 1 : 0;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this) {
            @Override
            public boolean canUse() {   // 용마 우투리는 물속으로 들어간다 (떠오르지 않는다)
                return !UtturiEntity.this.isDragon() && super.canUse();
            }
        });
        this.goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.35, true) {
            @Override
            public boolean canUse() {   // 용마 위에서는 용마가 달려가고 우투리는 aiStep 에서 휘두른다
                return !UtturiEntity.this.isPassenger() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return !UtturiEntity.this.isPassenger() && super.canContinueToUse();
            }
        });
        this.goalSelector.addGoal(4, new GiveSpaceGoal(this));   // 주인과 거리 두기 · 콩을 들면 다가오기
        this.follow = this.makeFollow();
        this.goalSelector.addGoal(5, this.follow);
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.7) {
            @Override
            public boolean canUse() {   // 길들인 뒤에는 혼자 돌아다니지 않고 주인 곁에 있는다
                return !UtturiEntity.this.isTame() && !UtturiEntity.this.isPassenger() && super.canUse();
            }
        });
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0f));
        this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(3, new HurtByTargetGoal(this));
        // 길들인 우투리는 둘레 16블록의 적대 몹을 먼저 친다 (삽살개와 같은 기준: 중립 몹·보스급(최대 체력 200 넘음)·길들인 몬스터 제외). 앉아 있으면 하지 않는다.
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, net.minecraft.world.entity.Mob.class, 10, true, false,
                (t, l) -> UtturiEntity.this.isTame() && !UtturiEntity.this.isOrderedToSit()
                        && t instanceof net.minecraft.world.entity.monster.Enemy && !(t instanceof net.minecraft.world.entity.NeutralMob)
                        && t.getMaxHealth() <= 200.0f && !com.example.animalfolklore.entity.Allies.tamedMonster(t)
                        && t.distanceToSqr(UtturiEntity.this) < 16 * 16));
    }

    /** 따라가기 목표. 바닐라 FollowOwnerGoal 은 만들 때의 길찾기를 쥐고 있으므로, 용마 우투리가 되어 하늘 길찾기로 바꾸면 새로 만든다. */
    private Goal makeFollow() {
        return new FollowOwnerGoal(this, 1.35, 9.0f, 5.5f) {
            @Override
            public boolean canUse() {   // 끈에 묶였거나 앉아 있으면 따라오지도, 순간이동해 오지도 않는다
                return !UtturiEntity.this.isLeashed() && !UtturiEntity.this.isOrderedToSit() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return !UtturiEntity.this.isLeashed() && !UtturiEntity.this.isOrderedToSit() && super.canContinueToUse();
            }
        };
    }

    /** 주인 곁 순간이동: 바닐라(12블록)보다 멀리. 싸우는 중에는 더 멀어야 한다. */
    @Override
    public boolean shouldTryTeleportToOwner() {
        LivingEntity owner = this.getOwner();
        if (owner == null) return false;
        double r = this.getTarget() != null && this.getTarget().isAlive() ? TELEPORT_COMBAT : TELEPORT_IDLE;
        return this.distanceToSqr(owner) >= r * r;
    }

    @Override
    public boolean canBreatheUnderwater() {
        return this.isDragon() || super.canBreatheUnderwater();
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return false;
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return null;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(this.level() instanceof ServerLevel level)) return InteractionResult.SUCCESS;
        if (stack.is(UeliteRegistry.ROASTED_BEANS.get())) {
            if (!this.isTame()) {
                stack.consume(1, player);
                if (this.random.nextInt(3) == 0) {
                    this.tame(player);
                    this.setOrderedToSit(false);
                    level.broadcastEntityEvent(this, (byte) 7);
                    Kfolk.tell(player, "utturi.tamed", ChatFormatting.GOLD);
                } else {
                    level.broadcastEntityEvent(this, (byte) 6);
                }
                return InteractionResult.SUCCESS;
            }
            if (this.isOwnedBy(player) && this.getHealth() < this.getMaxHealth()) {   // 다쳤으면 콩은 치료에 쓴다 (진화 조건은 오르지 않는다)
                stack.consume(1, player);
                this.heal(BEAN_HEAL);
                level.sendParticles(ParticleTypes.HEART, this.getX(), this.getY() + 1.0, this.getZ(), 3, 0.3, 0.4, 0.3, 0.0);
                level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GENERIC_EAT.value(), SoundSource.NEUTRAL, 1.0f, 1.0f);
                player.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.animalfolklore.utturi.healed", (int) this.getHealth(), (int) this.getMaxHealth()), true);
                return InteractionResult.SUCCESS;
            }
            if (this.isOwnedBy(player) && !this.isFull()) {
                int n = player.isShiftKeyDown() ? Math.min(stack.getCount(), FULL_BEANS - this.entityData.get(DATA_BEANS)) : 1;
                stack.consume(n, player);
                this.entityData.set(DATA_BEANS, this.entityData.get(DATA_BEANS) + n);
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER, this.getX(), this.getY() + 1.0, this.getZ(), 4, 0.3, 0.4, 0.3, 0.0);
                if (this.isFull()) {
                    this.applyFull();
                    this.setHealth(this.getMaxHealth());
                    level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, this.getX(), this.getY() + 1.0, this.getZ(), 40, 0.4, 0.8, 0.4, 0.3);
                    level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.TOTEM_USE, SoundSource.NEUTRAL, 1.0f, 1.2f);
                    Kfolk.tell(player, "utturi.full", ChatFormatting.GOLD);
                    this.tryMerge(level);
                } else {
                    player.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.animalfolklore.utturi.beans", this.entityData.get(DATA_BEANS), FULL_BEANS), true);
                }
                return InteractionResult.SUCCESS;
            }
        }
        if (this.isTame() && this.isOwnedBy(player) && stack.isEmpty()) {
            if (this.isPassenger()) this.stopRiding();
            this.setOrderedToSit(!this.isOrderedToSit());
            this.navigation.stop();
            this.setTarget(null);
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    private void applyFull() {
        var hp = this.getAttribute(Attributes.MAX_HEALTH);
        var atk = this.getAttribute(Attributes.ATTACK_DAMAGE);
        if (!hp.hasModifier(FULL_HP)) hp.addPermanentModifier(new AttributeModifier(FULL_HP, 100.0, AttributeModifier.Operation.ADD_VALUE));
        var sc = this.getAttribute(Attributes.SCALE);   // 아기(0.75) → 스티브의 1.3배
        if (sc != null && !sc.hasModifier(FULL_SCALE)) sc.addPermanentModifier(new AttributeModifier(FULL_SCALE, 0.7333, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        if (!atk.hasModifier(FULL_ATK)) atk.addPermanentModifier(new AttributeModifier(FULL_ATK, 8.0, AttributeModifier.Operation.ADD_VALUE));
    }

    /**
     * 용마 우투리 비행 (크리에이티브 비행처럼): 바닐라 비행 몹은 공중 가속이 0.02로 고정이라 둥둥 떠다닌다.
     * 갈 곳(moveControl 목표)이 있으면 그쪽으로 속도를 직접 맞춰 곧장 날아가고, 갈 곳이 없으면 그 자리에 멈춰 떠 있다가
     * 땅 가까이면 내려앉는다. 날 때 속도는 같은 속성·배율로 땅에서 달릴 때의 최고 속도와 같다.
     */
    @Override
    public void travel(Vec3 input) {
        if (!this.isDragon() || this.isOrderedToSit() || this.isLeashed() || this.isPassenger() || !this.isEffectiveAi()) {
            super.travel(input);
            return;
        }
        var mc = this.getMoveControl();
        // moveControl.tick()이 목표를 쓰고 나면 hasWanted()가 꺼지므로, 길찾기가 진행 중인지로 판단하고 목표 좌표는 그대로 읽는다
        boolean wants = !this.getNavigation().isDone();
        if (!wants && this.onGround()) {   // 땅에서 쉬는 중: 걷기
            this.setNoGravity(false);
            super.travel(input);
            return;
        }
        this.setNoGravity(true);
        Vec3 want = Vec3.ZERO;
        if (wants) {
            Vec3 d = new Vec3(mc.getWantedX() - this.getX(), mc.getWantedY() - this.getY(), mc.getWantedZ() - this.getZ());
            double len = d.length();
            if (len > 0.05) want = d.scale(Math.min(this.dragonFlySpeed(mc.getSpeedModifier()), len) / len);
            if (d.horizontalDistanceSqr() > 0.01) {
                float yaw = (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90.0f;
                this.setYRot(Mth.approachDegrees(this.getYRot(), yaw, 20.0f));
                this.yBodyRot = this.getYRot();
                this.yHeadRot = this.getYRot();
            }
        } else if (!this.level().getBlockState(this.blockPosition().below(2)).isAir() || this.isInWater()) {
            want = new Vec3(0.0, -0.15, 0.0);   // 땅 가까이: 천천히 내려앉기
        }
        LivingEntity owner = this.getOwner();   // 주인보다 24칸 넘게 위로는 더 오르지 않는다 (나는 적을 하늘 끝까지 쫓지 않게)
        if (want.y > 0 && owner != null && !com.example.animalfolklore.combat.Patterns.uncapped && this.getY() > owner.getY() + MAX_ABOVE_OWNER) want = want.multiply(1, 0, 1);
        Vec3 v = this.getDeltaMovement().lerp(want, 0.4);
        this.setDeltaMovement(v);
        this.move(net.minecraft.world.entity.MoverType.SELF, v);
        this.calculateEntityAnimation(true);
    }

    /** 땅에서 같은 속성·배율로 달릴 때의 최고 속도 (블록/틱). 땅 마찰 0.6 기준: 속도² / (1 − 0.546). */
    private double dragonFlySpeed(double modifier) {
        double s = this.getAttributeValue(Attributes.MOVEMENT_SPEED) * Math.max(0.6, modifier);
        return Mth.clamp(s * s / 0.454, 0.2, 1.2);
    }

    /** 주인을 밀치지도, 주인에게 밀리지도 않는다. */
    @Override
    public void push(Entity e) {
        if (!this.isMine(e)) super.push(e);
    }

    @Override
    protected void doPush(Entity e) {
        if (!this.isMine(e)) super.doPush(e);
    }

    private boolean isMine(Entity e) {
        return this.isTame() && e instanceof LivingEntity l && this.isOwnedBy(l);
    }

    /** 주인이 블록·양동이·연장을 들고 있으면 조준이 우투리를 지나 뒤의 블록에 닿는다 (주인 화면에서만). 콩·빈손·끈·이름표는 그대로 우투리에 닿는다. */
    @Override
    public boolean isPickable() {
        if (this.level().isClientSide() && this.isTame() && this.getOwner() instanceof Player p && p.isLocalPlayer()) {
            ItemStack s = p.getMainHandItem();
            if (!GiveSpaceGoal.calling(p) && (s.getItem() instanceof net.minecraft.world.item.BlockItem || s.getItem() instanceof net.minecraft.world.item.BucketItem
                    || s.is(net.minecraft.tags.ItemTags.PICKAXES) || s.is(net.minecraft.tags.ItemTags.SHOVELS) || s.is(net.minecraft.tags.ItemTags.HOES))) return false;
        }
        return super.isPickable();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        this.blocksBuilding = !this.isTame();   // 길들인 우투리가 서 있는 칸에도 블록을 놓을 수 있다
        this.slowRegen();
        if (!(this.level() instanceof ServerLevel level) || !this.isTame()) return;
        this.shootBow(level);
        LivingEntity owner = this.getOwner();
        // 울타리 매듭에 끈으로 묶으면 '집 지키기': 앉은 채로 남는다. 끈이 끊어지거나 풀려도 따라오지 않는다(빈손 우클릭으로 일으키면 다시 따라온다).
        if (this.getLeashHolder() instanceof net.minecraft.world.entity.decoration.LeashFenceKnotEntity && !this.isOrderedToSit()) {
            this.setOrderedToSit(true);
            this.setTarget(null);
        }
        // 예전처럼 용마에 올라탄 채 저장된 우투리: 내린다 (완전체면 아래에서 바로 합쳐진다)
        if (this.getVehicle() instanceof YongmaEntity) this.stopRiding();
        if (this.isDragon() && !this.dragonApplied) this.applyDragon();
        if (this.isOrderedToSit() || this.tickCount % 20 != 0 || owner == null) return;
        this.tryMerge(level);
    }

    /** 완전체가 주인의 길들인 용마(12블록 안, 아무도 안 탄)를 만나면 합쳐져 용마 우투리가 된다. 용마의 안장·마갑은 바닥에 떨군다. */
    private void tryMerge(ServerLevel level) {
        LivingEntity owner = this.getOwner();
        if (!this.isFull() || this.isDragon() || owner == null || this.isOrderedToSit()) return;
        for (YongmaEntity horse : level.getEntitiesOfClass(YongmaEntity.class, this.getBoundingBox().inflate(12.0),
                h -> h.isAlive() && h.isTamed() && owner.getUUID().equals(h.getOwnerReference() == null ? null : h.getOwnerReference().getUUID()) && !h.isVehicle())) {
            for (net.minecraft.world.entity.EquipmentSlot slot : net.minecraft.world.entity.EquipmentSlot.values()) {
                ItemStack st = horse.getItemBySlot(slot);
                if (!st.isEmpty()) {
                    horse.spawnAtLocation(level, st.copy());
                    horse.setItemSlot(slot, ItemStack.EMPTY);
                }
            }
            this.snapTo(horse.getX(), horse.getY(), horse.getZ(), horse.getYRot(), 0.0f);
            horse.discard();
            this.entityData.set(DATA_DRAGON, true);
            this.applyDragon();
            this.setHealth(this.getMaxHealth());
            level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, this.getX(), this.getY() + 1.2, this.getZ(), 60, 0.6, 1.0, 0.6, 0.4);
            level.sendParticles(ParticleTypes.BUBBLE_COLUMN_UP, this.getX(), this.getY() + 0.5, this.getZ(), 40, 0.8, 0.4, 0.8, 0.1);
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.NEUTRAL, 0.8f, 1.4f);
            Kfolk.tell(owner, "utturi.dragon", ChatFormatting.AQUA);
            return;
        }
    }

    /** 용마 우투리의 능력을 붙인다: 체력 +30, 땅·하늘 속도 +30%, 물속 속도, 하늘 길찾기(물속 포함). 불러올 때도 다시 붙인다. */
    private void applyDragon() {
        this.dragonApplied = true;
        var hp = this.getAttribute(Attributes.MAX_HEALTH);
        if (!hp.hasModifier(DRAGON_HP)) hp.addPermanentModifier(new AttributeModifier(DRAGON_HP, 30.0, AttributeModifier.Operation.ADD_VALUE));
        // 기본 속도는 용마(0.32)로 맞추고, 땅 이동과 비행 이동을 같은 값으로 쓴다. 둘 다 +30%.
        var sp = this.getAttribute(Attributes.MOVEMENT_SPEED);
        sp.setBaseValue(DRAGON_BASE_SPEED);
        if (!sp.hasModifier(DRAGON_SPEED)) sp.addPermanentModifier(new AttributeModifier(DRAGON_SPEED, 0.3, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        var fly = this.getAttribute(Attributes.FLYING_SPEED);
        if (fly != null) {
            fly.setBaseValue(DRAGON_BASE_SPEED);
            if (!fly.hasModifier(DRAGON_FLY)) fly.addPermanentModifier(new AttributeModifier(DRAGON_FLY, 0.3, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        }
        var swim = this.getAttribute(Attributes.WATER_MOVEMENT_EFFICIENCY);
        if (swim != null && !swim.hasModifier(DRAGON_SWIM)) swim.addPermanentModifier(new AttributeModifier(DRAGON_SWIM, 1.0, AttributeModifier.Operation.ADD_VALUE));
        this.moveControl = new net.minecraft.world.entity.ai.control.FlyingMoveControl(this, 20, false);
        var nav = new net.minecraft.world.entity.ai.navigation.FlyingPathNavigation(this, this.level());
        nav.setCanFloat(true);
        nav.setCanOpenDoors(false);
        this.navigation = nav;
        this.setPathfindingMalus(net.minecraft.world.level.pathfinder.PathType.WATER, 0.0f);
        this.setPathfindingMalus(net.minecraft.world.level.pathfinder.PathType.WATER_BORDER, 0.0f);
        if (this.follow != null) this.goalSelector.removeGoal(this.follow);
        this.follow = this.makeFollow();
        this.goalSelector.addGoal(5, this.follow);
        this.refreshDimensions();
    }

    /** 시험용: 바로 용마 우투리로 만든다. */
    void dragonForTest() {
        this.applyFull();
        this.entityData.set(DATA_DRAGON, true);
        this.applyDragon();
        this.setHealth(this.getMaxHealth());
    }

    private int bowCd = 60;

    /** 활쏘기 (약패턴 5초): 6~16블록 떨어진 상대에게 화살 (기본 공격의 절반) */
    private void shootBow(ServerLevel level) {
        LivingEntity t = this.getTarget();
        if (--this.bowCd > 0 || t == null || !t.isAlive() || this.isOrderedToSit()) return;
        double d = this.distanceToSqr(t);
        if (d < 6 * 6 || d > 16 * 16 || !this.hasLineOfSight(t)) { this.bowCd = 10; return; }
        this.bowCd = 100;
        net.minecraft.world.entity.projectile.arrow.AbstractArrow arrow = net.minecraft.world.entity.projectile.ProjectileUtil.getMobArrow(this,
                new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.ARROW), 1.0f, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BOW));
        double dx = t.getX() - this.getX(), dz = t.getZ() - this.getZ(), dy = t.getY(0.33) - arrow.getY();
        arrow.setBaseDamage(com.example.animalfolklore.combat.Patterns.weak(this) / 3.0);
        arrow.shoot(dx, dy + Math.sqrt(dx * dx + dz * dz) * 0.2, dz, 3.0f, 1.0f);
        arrow.pickup = net.minecraft.world.entity.projectile.arrow.AbstractArrow.Pickup.DISALLOWED;
        level.addFreshEntity(arrow);
        this.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        this.playSound(SoundEvents.SKELETON_SHOOT, 1.0f, 1.2f);
    }

    /** 우투리 화살이 아군에 닿으면 맞히지 않고 그대로 지나간다: 주인, 같은 주인의 펫·탈것, 길들인 몬스터, 때릴 수 없는 플레이어. */
    public static void onArrowImpact(net.neoforged.neoforge.event.entity.ProjectileImpactEvent event) {
        if (!(event.getProjectile().getOwner() instanceof UtturiEntity u)
                || !(event.getRayTraceResult() instanceof net.minecraft.world.phys.EntityHitResult hit)) return;
        if (u.isFriendly(hit.getEntity())) event.setCanceled(true);
    }

    /** 같은 편은 노리지 않는다 (주인이 실수로 친 우투리를 다른 우투리가 공격하던 것도 막음). */
    @Override
    public boolean wantsToAttack(LivingEntity target, LivingEntity owner) {
        if (this.isFriendly(target)) return false;
        return super.wantsToAttack(target, owner);
    }

    @Override
    public void setTarget(LivingEntity target) {
        if (target != null && this.isTame() && (this.isFriendly(target) || target instanceof UtturiEntity u && u.isTame())) target = null;
        super.setTarget(target);
    }

    private boolean isFriendly(Entity e) {
        if (e == this) return true;
        if (com.example.animalfolklore.entity.Allies.tamedMonster(e)) return true;
        if (e instanceof UtturiEntity u && u.isTame() && this.isTame()) return true;   // 길들인 우투리끼리는 한편
        LivingEntity owner = this.getOwner();
        if (owner == null) return false;
        if (e == owner) return true;
        if (e instanceof net.minecraft.world.entity.OwnableEntity o && o.getOwner() != null && o.getOwner().getUUID().equals(owner.getUUID())) return true;
        return e instanceof Player p && owner instanceof Player op && !op.canHarmPlayer(p);
    }

    /** 천천히 체력 회복: 전투 중(목표가 있거나 최근 5초 안에 맞음)에는 멈춘다. 평소 2초에 1, 앉아 있거나 가만히 있으면 2초에 4. */
    private void slowRegen() {
        if (this.level().isClientSide() || !this.isAlive() || this.getHealth() >= this.getMaxHealth() || this.tickCount % 40 != 0) return;
        if (this.getTarget() != null || this.tickCount - this.getLastHurtByMobTimestamp() < 100) return;
        boolean still = this.isOrderedToSit() || this.getDeltaMovement().horizontalDistanceSqr() < 1.0e-4;
        this.heal(still ? 4.0f : 1.0f);
    }

    /** 말 등에 앉는 높이: 엉덩이(다리 길이 − 허벅지 두께)만큼 내려 앉힌다. 완전체는 키가 커진 만큼. */
    @Override
    public Vec3 getVehicleAttachmentPoint(Entity vehicle) {
        return new Vec3(0.0, 0.47 * this.getScale(), 0.0);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        // 같은 편(다른 우투리·같은 주인의 펫·켈피)에게서 받는 피해는 무시한다: 맞고 서로 반격하며 싸우는 것을 막는다
        Entity by = source.getEntity();
        if (by != null && by != this.getOwner() && this.isFriendly(by)) return false;
        if (this.isTame() && source.is(net.minecraft.world.damagesource.DamageTypes.IN_WALL)) return false;   // 주인이 놓은 블록에 끼어도 다치지 않는다
        if (this.isDragon()) {   // 용마 우투리: 떨어져도 다치지 않고, 받는 피해 20% 감소
            if (source.is(DamageTypeTags.IS_FALL)) return false;
            amount *= 0.8f;
        }
        return super.hurtServer(level, source, amount);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putInt("Beans", this.entityData.get(DATA_BEANS));
        out.putBoolean("Dragon", this.isDragon());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        this.entityData.set(DATA_BEANS, in.getIntOr("Beans", 0));
        if (this.isFull()) this.applyFull();
        if (in.getBooleanOr("Dragon", false)) {
            this.entityData.set(DATA_DRAGON, true);
            this.applyDragon();
        }
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.PLAYER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PLAYER_DEATH;
    }
}
