package com.example.animalfolklore.friend;

import java.util.List;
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
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/**
 * 아세나 (튀르크 건국 신화) — 돌궐의 조상을 기른 푸른빛 잿빛 암늑대.
 * <ul>
 *   <li>눈 덮인 타이가·숲·바람 부는 언덕에 드물게 나타나는 우호 몹. 먼저 건드리지 않으면 덤비지 않는다.</li>
 *   <li>날고기를 건네면 길게 울부짖으며 <b>아세나의 축복</b>(5분)을 내린다 (한 마리당 5분에 한 번).
 *       축복을 받으면 근접으로 때릴 때 {@link AsenaBlessingEffect#CHANCE} 확률로 추가 피해가 들어간다.</li>
 *   <li>때린 플레이어에게는 마크 하루 동안 축복을 내리지 않는다.</li>
 * </ul>
 */
public class AsenaEntity extends Animal {
    public static final int BLESSING_TIME = 6000;   // 5분
    private static final List<Item> MEAT = List.of(Items.BEEF, Items.MUTTON, Items.PORKCHOP, Items.CHICKEN, Items.RABBIT);

    private int blessCooldown;
    private int waryTicks;
    private java.util.@Nullable UUID waryOf;

    public AsenaEntity(EntityType<? extends AsenaEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes()
                .add(Attributes.MAX_HEALTH, 90.0)
                .add(Attributes.ARMOR, 4.0)
                .add(Attributes.ARMOR_TOUGHNESS, 1.0)
                .add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.ATTACK_DAMAGE, 8.0)
                .add(Attributes.FOLLOW_RANGE, 24.0)
                .add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.3, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level() instanceof ServerLevel level) {
            if (this.blessCooldown > 0) this.blessCooldown--;
            if (this.waryTicks > 0 && --this.waryTicks == 0) this.waryOf = null;
            if (this.tickCount % 30 == 0) {
                level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, this.getX(), this.getY() + 0.8, this.getZ(), 1, 0.4, 0.3, 0.4, 0.0);
            }
        }
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!MEAT.contains(stack.getItem())) return super.mobInteract(player, hand);
        if (!(this.level() instanceof ServerLevel level)) return InteractionResult.SUCCESS;
        if (player.getUUID().equals(this.waryOf) || this.getTarget() == player) {
            player.displayClientMessage(Component.translatable("message.animalfolklore.asena.wary").withStyle(ChatFormatting.GRAY), true);
            return InteractionResult.SUCCESS;
        }
        if (this.blessCooldown > 0) {
            player.displayClientMessage(Component.translatable("message.animalfolklore.asena.rest", (this.blessCooldown + 1199) / 1200)
                    .withStyle(ChatFormatting.GRAY), true);
            return InteractionResult.SUCCESS;
        }
        stack.consume(1, player);
        this.blessCooldown = BLESSING_TIME;
        this.heal(10.0f);
        player.addEffect(new MobEffectInstance(FriendRegistry.ASENA_BLESSING, BLESSING_TIME, 0), this);
        this.playSound(FriendRegistry.ASENA_HOWL.get(), 2.5f, 1.0f);
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, player.getX(), player.getY() + 1.0, player.getZ(), 30, 0.5, 0.8, 0.5, 0.03);
        player.displayClientMessage(Component.translatable("message.animalfolklore.asena.blessing").withStyle(ChatFormatting.AQUA), true);
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && source.getEntity() instanceof Player p) {
            this.waryOf = p.getUUID();
            this.waryTicks = 24000;   // 마크 하루
        }
        return hurt;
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
    protected @Nullable SoundEvent getAmbientSound() {
        return this.random.nextInt(4) == 0 ? FriendRegistry.ASENA_HOWL.get() : null;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 600;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.POLAR_BEAR_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.POLAR_BEAR_DEATH;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("BlessCooldown", this.blessCooldown);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.blessCooldown = input.getIntOr("BlessCooldown", 0);
    }
}
