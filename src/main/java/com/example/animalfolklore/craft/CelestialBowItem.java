package com.example.animalfolklore.craft;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

/**
 * 천상의 궁: 시위를 놓으면 화살이 두 발 나간다 (두 번째 화살은 화살을 더 쓰지 않고, 주울 수 없다).
 * 쏠 때 하프 줄을 튕기는 소리. 마법부여 최대 단계 +1 (태그 animalfolklore:tier/lesser, 모루).
 */
public class CelestialBowItem extends BowItem {
    public CelestialBowItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        ItemStack ammo = entity instanceof Player p ? p.getProjectile(stack).copyWithCount(1) : ItemStack.EMPTY;
        float power = getPowerForTime(this.getUseDuration(stack, entity) - timeLeft);
        boolean fired = super.releaseUsing(stack, level, entity, timeLeft);
        if (!fired || power < 0.1f || !(level instanceof ServerLevel server)) return fired;
        if (ammo.isEmpty()) ammo = new ItemStack(Items.ARROW);
        Projectile second = this.createProjectile(level, entity, stack, ammo, power == 1.0f);
        if (second instanceof AbstractArrow arrow) arrow.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
        second.shootFromRotation(entity, entity.getXRot(), entity.getYRot() + 3.5f, 0.0f, power * 3.0f, 1.0f);
        server.addFreshEntity(second);
        level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), SkyRegistry.HARP_SHOT.get(), SoundSource.PLAYERS,
                1.0f, 0.94f + level.getRandom().nextFloat() * 0.12f);
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        for (int i = 0; i < 3; i++) {
            tooltip.accept(Component.translatable("tooltip.animalfolklore.celestial_bow." + i).withStyle(i == 0 ? ChatFormatting.GOLD : ChatFormatting.GRAY));
        }
        com.example.animalfolklore.gear.DamageRules.tooltip(stack, tooltip);
    }
}
