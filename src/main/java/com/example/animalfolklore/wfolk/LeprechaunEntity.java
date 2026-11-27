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
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;

/**
 * 레프러콘 (아일랜드) — 무지개 끝에 금 단지를 숨겨 둔다는 구두장이 요정. 일반급 중립, 체력 10.
 * 8블록 안에 떨어진 금(금 주괴·금 조각·금덩이·금 블록)을 보면 달려가 주워 간다. 근처(12블록)에서 누가 금을 주워 가면
 * (플레이어 포함) 그 상대를 쫓아가 때린다. 죽으면 모은 금을 모두 떨어뜨린다. 드롭: 네잎클로버.
 */
public class LeprechaunEntity extends PathfinderMob {
    private final List<ItemStack> hoard = new ArrayList<>();

    public LeprechaunEntity(EntityType<? extends LeprechaunEntity> type, Level level) {
        super(type, level);
        this.xpReward = 3;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 10.0).add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.ATTACK_DAMAGE, 2.0).add(Attributes.FOLLOW_RANGE, 16.0);
    }

    static boolean isGold(ItemStack s) {
        return s.is(Items.GOLD_INGOT) || s.is(Items.GOLD_NUGGET) || s.is(Items.RAW_GOLD) || s.is(Items.GOLD_BLOCK) || s.is(Items.RAW_GOLD_BLOCK);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2, true));
        this.goalSelector.addGoal(3, new GrabGoldGoal());
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0f));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    class GrabGoldGoal extends Goal {
        private @Nullable ItemEntity gold;

        GrabGoldGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (LeprechaunEntity.this.getTarget() != null || LeprechaunEntity.this.tickCount % 5 != 0) return false;
            this.gold = Kfolk.nearestItem(LeprechaunEntity.this, 8.0, LeprechaunEntity::isGold);
            return this.gold != null;
        }

        @Override
        public boolean canContinueToUse() {
            return this.gold != null && this.gold.isAlive() && LeprechaunEntity.this.getTarget() == null;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            if (this.gold == null) return;
            LeprechaunEntity self = LeprechaunEntity.this;
            if (self.distanceToSqr(this.gold) > 1.5 * 1.5) {
                self.getNavigation().moveTo(this.gold, 1.3);
                return;
            }
            self.hoard.add(this.gold.getItem().copy());
            self.take(this.gold, this.gold.getItem().getCount());
            this.gold.discard();
            self.playSound(SoundEvents.ITEM_PICKUP, 0.6f, 1.6f);
        }
    }

    /** 근처에서 누가 금을 주워 가면 그 사람을 쫓는다. */
    public static void onPickup(ItemEntityPickupEvent.Post event) {
        Player p = event.getPlayer();
        if (!(p.level() instanceof ServerLevel level) || p.isCreative() || !isGold(event.getOriginalStack())) return;
        for (LeprechaunEntity l : level.getEntitiesOfClass(LeprechaunEntity.class, p.getBoundingBox().inflate(12.0))) {
            l.setTarget(p);
            Kfolk.tell(p, "leprechaun.angry", ChatFormatting.GREEN);
        }
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        for (ItemStack s : this.hoard) this.spawnAtLocation(level, s);
        this.hoard.clear();
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        int n = 0;
        for (ItemStack s : this.hoard) if (s.is(Items.GOLD_NUGGET)) n += s.getCount(); else n += s.getCount() * 9;
        out.putInt("GoldNuggets", n);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        this.hoard.clear();
        int n = in.getIntOr("GoldNuggets", 0);
        if (n >= 9) this.hoard.add(new ItemStack(Items.GOLD_INGOT, Math.min(64, n / 9)));
        if (n % 9 > 0) this.hoard.add(new ItemStack(Items.GOLD_NUGGET, n % 9));
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.VILLAGER_AMBIENT;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 1.6f;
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
