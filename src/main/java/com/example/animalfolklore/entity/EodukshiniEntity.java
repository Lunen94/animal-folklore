package com.example.animalfolklore.entity;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 어둑시니 (한국 설화) - 어두운 밤길에 나타나는 그림자 요괴.
 * 쳐다보며 올려다볼수록 점점 커지고, 내려다보면 작아지다 사라진다.
 * <ul>
 *   <li>체력 12. 크기 0.5배~3배 사이에서 변하고, 공격력도 크기에 비례(2 x 크기).</li>
 *   <li><b>올려다보면</b>(쳐다보면서 위를 보면) 커진다. 2배가 넘으면 주변을 어둠으로 뒤덮는다.</li>
 *   <li><b>내려다보면</b>(쳐다보면서 아래를 보면) 작아진다. 0.5배까지 줄면 그림자 조각을 남기고 사라진다.</li>
 *   <li>날이 밝으면 줄어들며 사라진다.</li>
 * </ul>
 */
public class EodukshiniEntity extends Monster {
    private static final double MIN_SCALE = 0.5;
    private static final double MAX_SCALE = 3.0;
    private static final double GROW = 0.04;      // 5틱마다
    private static final double SHRINK = 0.07;
    private static final Identifier SIZE_POWER = AnimalFolklore.id("eodukshini_size_power");

    public EodukshiniEntity(EntityType<? extends EodukshiniEntity> type, Level level) {
        super(type, level);
        this.xpReward = 5;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 12.0)
                .add(Attributes.MOVEMENT_SPEED, 0.24)
                .add(Attributes.ATTACK_DAMAGE, 2.0)
                .add(Attributes.FOLLOW_RANGE, 24.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, false));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16.0f));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public double getSize() {
        return this.getAttributeValue(Attributes.SCALE);
    }

    private void setSize(double size) {
        size = Mth.clamp(size, MIN_SCALE, MAX_SCALE);
        AttributeInstance scale = this.getAttribute(Attributes.SCALE);
        AttributeInstance attack = this.getAttribute(Attributes.ATTACK_DAMAGE);
        if (scale != null) {
            scale.setBaseValue(size);
        }
        if (attack != null) {
            attack.removeModifier(SIZE_POWER);
            attack.addTransientModifier(new AttributeModifier(SIZE_POWER, size - 1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) {
            if (this.random.nextInt(4) == 0) {
                this.level().addParticle(ParticleTypes.SMOKE, this.getRandomX(0.6), this.getRandomY(), this.getRandomZ(0.6), 0.0, 0.01, 0.0);
            }
            return;
        }
        if (this.tickCount % 5 != 0) {
            return;
        }
        double size = this.getSize();
        if (this.isInDaylight(level)) {
            size -= SHRINK; // 날이 밝으면 줄어든다
        } else {
            for (Player player : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(16.0))) {
                if (player.isSpectator() || player.isCreative() || !this.hasLineOfSight(player)) {
                    continue;
                }
                Vec3 look = player.getViewVector(1.0f);
                Vec3 to = this.position().subtract(player.position());
                Vec3 lookFlat = new Vec3(look.x, 0.0, look.z).normalize();
                Vec3 toFlat = new Vec3(to.x, 0.0, to.z).normalize();
                if (lookFlat.dot(toFlat) < 0.85) {
                    continue; // 이쪽을 보고 있지 않다
                }
                if (player.getXRot() < -10.0f) {
                    size += GROW;       // 올려다본다
                } else if (player.getXRot() > 25.0f) {
                    size -= SHRINK;     // 내려다본다
                }
            }
        }
        if (size <= MIN_SCALE) {
            this.vanish(level);
            return;
        }
        if (Math.abs(size - this.getSize()) > 1.0e-4) {
            boolean grew = size > this.getSize();
            this.setSize(size);
            if (grew && this.tickCount % 20 == 0) {
                this.playSound(SoundEvents.WARDEN_HEARTBEAT, 0.6f, (float) (1.4 - size * 0.25));
            }
        }
        // 커다란 어둑시니는 쫓는 상대의 눈앞을 어둠으로 덮는다
        if (this.getSize() > 2.0 && this.getTarget() instanceof Player target && this.tickCount % 20 == 0
                && this.distanceToSqr(target) < 16.0 * 16.0) {
            target.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0), this);
        }
    }

    private boolean isInDaylight(ServerLevel level) {
        if (!level.dimensionType().hasSkyLight() || level.isRaining()) {
            return false;
        }
        long time = Math.floorMod(level.getDayTime(), 24000L);
        return time < 12500L && level.canSeeSky(BlockPos.containing(this.getX(), this.getEyeY(), this.getZ()));
    }

    /** 내려다보여 작아진 어둑시니는 그림자 조각을 남기고 흩어진다. */
    private void vanish(ServerLevel level) {
        level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 0.5, this.getZ(), 25, 0.3, 0.4, 0.3, 0.02);
        this.playSound(SoundEvents.PHANTOM_FLAP, 1.0f, 0.5f);
        this.spawnAtLocation(level, new ItemStack(ModItems.SHADOW_FRAGMENT.get()));
        this.discard();
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.PHANTOM_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.PHANTOM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PHANTOM_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.5f;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 240;
    }
}
