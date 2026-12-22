package com.example.animalfolklore.norse;

import com.example.animalfolklore.kfolk.Kfolk;
import com.example.animalfolklore.norse.dvergr.DvergrShop;
import com.example.animalfolklore.norse.dvergr.DvergrVillages;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/**
 * 드베르그 (북유럽) — 땅속 대장간에서 신들의 보물을 벼린 난쟁이 대장장이. 일반급 중립, 체력 16. 불에 타지 않는다.
 * 네더 지하의 대장장이 마을({@link com.example.animalfolklore.norse.dvergr.DvergrVillageStructure})에 살고, 현무암 삼각주·네더 황무지에도 가끔 혼자 돌아다닌다.
 * 우클릭하면 거래창({@link DvergrShop}): 많은 금속을 받고 오리할콘·아다만타이트를 내주고, 재료를 받아 마법이 깃든 장비를 벼려 준다.
 * 마을에서 금속을 훔친 사람에게는 마을 전체가 적대로 돌아선다 ({@link DvergrVillages}). 맞으면 망치로 반격한다. 드롭: 철 조각.
 */
public class DvergrEntity extends PathfinderMob {
    private long village = DvergrVillages.NONE;
    private @Nullable BlockPos workplace;

    public DvergrEntity(EntityType<? extends DvergrEntity> type, Level level) {
        super(type, level);
        this.xpReward = 3;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 16.0).add(Attributes.ARMOR, 2.0).add(Attributes.MOVEMENT_SPEED, 0.22)
                .add(Attributes.ATTACK_DAMAGE, 4.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.5).add(Attributes.FOLLOW_RANGE, 24.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.3, true));
        this.goalSelector.addGoal(5, new MoveTowardsRestrictionGoal(this, 0.8));
        this.goalSelector.addGoal(6, new RandomStrollGoal(this, 0.5, 240));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0f));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
                (e, level) -> e instanceof Player p && DvergrVillages.hostile(level, this.village, p)));
    }

    /** 마을 주민으로 자리 잡는다: 일터 둘레 14블록에서 지낸다. */
    public void settle(long village, BlockPos workplace) {
        this.village = village;
        this.workplace = workplace;
        this.setHomeTo(workplace, 14);
        this.setPersistenceRequired();
    }

    public long village() {
        return this.village;
    }

    /** 파프니르가 쓰러져 적대가 풀렸다. */
    public void calm() {
        this.setTarget(null);
        this.setLastHurtByMob(null);
        this.getNavigation().stop();
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND || !this.isAlive() || player.getItemInHand(hand).getItem() instanceof net.minecraft.world.item.SpawnEggItem) return super.mobInteract(player, hand);
        if (!(this.level() instanceof ServerLevel level) || !(player instanceof ServerPlayer sp)) return InteractionResult.SUCCESS;
        if (this.getTarget() == player || DvergrVillages.hostile(level, this.village, player)) {
            Kfolk.tell(player, "dvergr.refuse", ChatFormatting.RED);
            return InteractionResult.SUCCESS;
        }
        this.getNavigation().stop();
        this.getLookControl().setLookAt(player);
        DvergrShop.open(sp, this);
        return InteractionResult.SUCCESS;
    }

    /** 거래·제작이 끝났을 때의 망치질. */
    public void hammer() {
        this.swing(InteractionHand.MAIN_HAND);
        if (!(this.level() instanceof ServerLevel level)) return;
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ANVIL_USE, SoundSource.NEUTRAL, 0.8f, 1.0f);
        level.sendParticles(ParticleTypes.LAVA, this.getX(), this.getY() + 0.8, this.getZ(), 6, 0.2, 0.2, 0.2, 0.0);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        if (this.getTarget() == null && this.getNavigation().isDone() && this.tickCount % 30 == 0 && this.random.nextInt(4) == 0) {   // 탕, 탕
            this.swing(InteractionHand.MAIN_HAND);
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ANVIL_LAND, SoundSource.NEUTRAL, 0.12f, 1.6f);
            level.sendParticles(ParticleTypes.SMALL_FLAME, this.getX(), this.getY() + 0.5, this.getZ(), 2, 0.2, 0.1, 0.2, 0.02);
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        if (this.village != DvergrVillages.NONE) out.putLong("Village", this.village);
        if (this.workplace != null) out.putLong("Workplace", this.workplace.asLong());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        this.village = in.getLongOr("Village", DvergrVillages.NONE);
        long w = in.getLongOr("Workplace", Long.MIN_VALUE);
        if (w != Long.MIN_VALUE) {
            this.workplace = BlockPos.of(w);
            this.setHomeTo(this.workplace, 14);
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
