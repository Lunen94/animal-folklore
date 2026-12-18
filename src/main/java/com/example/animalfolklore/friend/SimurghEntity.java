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
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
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
 * 시무르그 (페르시아 신화 『샤나메』) — 모든 씨앗이 맺히는 나무에 둥지를 튼 신조. 잘과 루스탐을 길러 내고,
 * 깃털을 태우면 날아와 상처를 낫게 해 주었다.
 * <ul>
 *   <li>높은 산·초원·벚나무 숲에 아주 드물게 나타나는 우호 몹. 날아다니며, 맞으면 달아난다.</li>
 *   <li>아무 씨앗이나 건네면 <b>시무르그의 깃털</b>을 하나 떨어뜨려 준다 (한 마리당 10분에 한 번).</li>
 *   <li>때린 플레이어는 마크 하루 동안 깃털을 받지 못한다.</li>
 *   <li>깃털을 쓰면 그 자리에 <b>시무르그의 토템</b>이 서서 30초 동안 둘레를 계속 치유한다 ({@link SimurghTotem}).</li>
 * </ul>
 */
public class SimurghEntity extends Animal {
    private static final int FEATHER_COOLDOWN = 12000;   // 10분
    private static final List<Item> SEEDS = List.of(Items.WHEAT_SEEDS, Items.BEETROOT_SEEDS, Items.MELON_SEEDS, Items.PUMPKIN_SEEDS,
            Items.TORCHFLOWER_SEEDS, Items.PITCHER_POD);

    private int featherCooldown;
    private int waryTicks;
    private java.util.@Nullable UUID waryOf;

    public SimurghEntity(EntityType<? extends SimurghEntity> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this, 10, false);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes()
                .add(Attributes.MAX_HEALTH, 70.0)
                .add(Attributes.ARMOR, 4.0)
                .add(Attributes.ARMOR_TOUGHNESS, 1.0)
                .add(Attributes.FLYING_SPEED, 0.6)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.FOLLOW_RANGE, 24.0);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation nav = new FlyingPathNavigation(this, level);
        nav.setCanFloat(true);
        return nav;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.6));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomFlyingGoal(this, 1.0));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10.0f));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level() instanceof ServerLevel level) {
            if (this.featherCooldown > 0) this.featherCooldown--;
            if (this.waryTicks > 0 && --this.waryTicks == 0) this.waryOf = null;
            if (this.tickCount % 40 == 0 && this.featherCooldown == 0) {
                level.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 1.0, this.getZ(), 2, 0.6, 0.4, 0.6, 0.01);
            }
        }
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!SEEDS.contains(stack.getItem())) return super.mobInteract(player, hand);
        if (!(this.level() instanceof ServerLevel level)) return InteractionResult.SUCCESS;
        if (player.getUUID().equals(this.waryOf)) {
            player.displayClientMessage(Component.translatable("message.animalfolklore.simurgh.wary").withStyle(ChatFormatting.GRAY), true);
            level.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + 1.0, this.getZ(), 8, 0.4, 0.3, 0.4, 0.01);
            return InteractionResult.SUCCESS;
        }
        if (this.featherCooldown > 0) {
            player.displayClientMessage(Component.translatable("message.animalfolklore.simurgh.rest", (this.featherCooldown + 1199) / 1200)
                    .withStyle(ChatFormatting.GRAY), true);
            return InteractionResult.SUCCESS;
        }
        stack.consume(1, player);
        this.featherCooldown = FEATHER_COOLDOWN;
        this.spawnAtLocation(level, new ItemStack(FriendRegistry.SIMURGH_FEATHER.get()));
        this.playSound(FriendRegistry.SIMURGH_CALL.get(), 2.0f, 1.0f);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, this.getX(), this.getY() + 1.0, this.getZ(), 16, 0.8, 0.6, 0.8, 0.02);
        player.displayClientMessage(Component.translatable("message.animalfolklore.simurgh.feather").withStyle(ChatFormatting.AQUA), true);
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
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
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
        return FriendRegistry.SIMURGH_CALL.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 400;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.PARROT_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PARROT_DEATH;
    }

    @Override
    protected float getSoundVolume() {
        return 1.6f;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("FeatherCooldown", this.featherCooldown);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.featherCooldown = input.getIntOr("FeatherCooldown", 0);
    }
}
