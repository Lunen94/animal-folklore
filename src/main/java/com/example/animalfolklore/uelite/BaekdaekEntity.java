package com.example.animalfolklore.uelite;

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
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;

/**
 * 백택 (중국) — 세상의 모든 요괴를 알고 그 생김새와 물리치는 법을 황제에게 일러 주었다는 흰 영물. 상급 엘리트 우호, 체력 200 · 방어 10.
 * 산·평원을 느긋하게 거닌다. 맨손으로 말을 걸면 그 사람에게 한 번 백택의 도감을 준다. 공격받으면 맞서지 않고 사라진다.
 */
public class BaekdaekEntity extends PathfinderMob {
    private final Set<UUID> given = new HashSet<>();

    public BaekdaekEntity(EntityType<? extends BaekdaekEntity> type, Level level) {
        super(type, level);
        this.xpReward = 0;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 200.0).add(Attributes.ARMOR, 8.0)
                .add(Attributes.ARMOR_TOUGHNESS, 2.0).add(Attributes.MOVEMENT_SPEED, 0.22);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.5));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!player.getItemInHand(hand).isEmpty()) return super.mobInteract(player, hand);
        if (this.level() instanceof ServerLevel level) {
            if (this.given.add(player.getUUID())) {
                net.minecraft.world.item.ItemStack book = UeliteRegistry.BESTIARY.get().getDefaultInstance();
                if (!player.getInventory().add(book)) this.spawnAtLocation(level, book);
                level.sendParticles(ParticleTypes.ENCHANT, this.getX(), this.getEyeY(), this.getZ(), 30, 0.5, 0.5, 0.5, 0.5);
                Kfolk.tell(player, "baekdaek.gift", ChatFormatting.GOLD);
            } else {
                Kfolk.tell(player, "baekdaek.again", ChatFormatting.GRAY);
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.getEntity() instanceof Player) {
            level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 1.0, this.getZ(), 40, 0.6, 0.8, 0.6, 0.05);
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ILLUSIONER_MIRROR_MOVE, SoundSource.NEUTRAL, 1.0f, 0.7f);
            this.discard();
            return false;
        }
        return super.hurtServer(level, source, amount);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putString("Given", String.join(",", this.given.stream().map(UUID::toString).toList()));
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        this.given.clear();
        for (String s : in.getStringOr("Given", "").split(",")) if (!s.isEmpty()) this.given.add(UUID.fromString(s));
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.CAMEL_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.CAMEL_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.CAMEL_DEATH;
    }
}
