package com.example.animalfolklore.palace;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 메기 신하: 용궁전에서 용왕을 모시는 신하 (우호).
 * <ul>
 *   <li>제자리에 서서 손님을 바라본다. 수염을 쓰다듬으며 가끔 혼잣말을 한다.</li>
 *   <li><b>토끼발</b>을 들고 우클릭하면 받아 가고 <b>용궁의 영약</b> 한 병을 준다 (별주부전: 용왕은 토끼의 간이 필요했다).</li>
 *   <li>때리면 달아나고, 곁의 용왕이 노한다.</li>
 * </ul>
 */
public class CatfishMinisterEntity extends PathfinderMob {
    private @Nullable BlockPos post;

    public CatfishMinisterEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 30.0)
                .add(Attributes.MOVEMENT_SPEED, 0.25);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.4));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 10.0f));
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean removeWhenFarAway(double dist) {
        return false;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(DamageTypes.DROWN) || source.is(DamageTypes.IN_WALL)) return false;
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && source.getEntity() instanceof LivingEntity attacker && !(attacker instanceof DragonKingEntity)) {
            for (DragonKingEntity king : level.getEntitiesOfClass(DragonKingEntity.class, this.getBoundingBox().inflate(40.0))) {
                king.provoke(attacker);
            }
        }
        return hurt;
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(this.level() instanceof ServerLevel level)) return InteractionResult.SUCCESS;
        this.getLookControl().setLookAt(player);
        if (!stack.is(Items.RABBIT_FOOT)) {
            com.example.animalfolklore.talk.Talk.say(player, this, com.example.animalfolklore.talk.Talk.SEA, Component.translatable("message.animalfolklore.catfish_minister.hint"));
            return InteractionResult.SUCCESS;
        }
        stack.consume(1, player);
        ItemStack elixir = new ItemStack(PalaceRegistry.YONGGUNG_ELIXIR.get());
        if (!player.getInventory().add(elixir)) player.drop(elixir, false);
        com.example.animalfolklore.talk.Talk.say(player, this, com.example.animalfolklore.talk.Talk.SEA, Component.translatable("message.animalfolklore.catfish_minister.trade"));
        level.sendParticles(ParticleTypes.BUBBLE, this.getX(), this.getY() + 1.6, this.getZ(), 20, 0.3, 0.3, 0.3, 0.05);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, this.getX(), this.getY() + 2.0, this.getZ(), 6, 0.4, 0.3, 0.4, 0.0);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.VILLAGER_YES, SoundSource.NEUTRAL, 1.0f, 0.6f);
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (this.post == null) this.post = this.blockPosition();
        // 달아난 뒤에는 제자리로 돌아온다
        if (this.getLastHurtByMob() == null && this.getNavigation().isDone()) {
            Vec3 p = Vec3.atBottomCenterOf(this.post);
            if (this.position().distanceToSqr(p) > 1.0) this.getNavigation().moveTo(p.x, p.y, p.z, 0.8);
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        if (this.post != null) out.putLong("Post", this.post.asLong());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        in.getLong("Post").ifPresent(h -> this.post = BlockPos.of(h));
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.VILLAGER_AMBIENT;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 400;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.COD_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.COD_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.55f;
    }
}
