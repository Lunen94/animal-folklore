package com.example.animalfolklore.aspido;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * 대지거북의 방패: 이끼 낀 거대한 거북 등딱지. 손(어느 손이든)에 들고만 있으면 우클릭하지 않아도
 * 앞쪽 반원(180°)에서 오는 공격을 막는다. 한 번 막으면 0.3초 동안은 다시 못 막는다. 막은 피해만큼 내구도가 준다.
 */
public final class EarthTurtleShield {
    private EarthTurtleShield() {}

    public static final int COOLDOWN = 6;

    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof Player player) || !(player.level() instanceof ServerLevel level)) return;
        var source = event.getSource();
        if (source.is(DamageTypeTags.BYPASSES_SHIELD) || source.getSourcePosition() == null) return;
        InteractionHand hand = player.getOffhandItem().is(AspidoRegistry.EARTH_TURTLE_SHIELD.get()) ? InteractionHand.OFF_HAND
                : player.getMainHandItem().is(AspidoRegistry.EARTH_TURTLE_SHIELD.get()) ? InteractionHand.MAIN_HAND : null;
        if (hand == null) return;
        ItemStack shield = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(shield)) return;
        Vec3 to = source.getSourcePosition().subtract(player.position()).multiply(1, 0, 1);
        Vec3 look = player.getViewVector(1.0f).multiply(1, 0, 1);
        if (to.lengthSqr() > 1.0e-4 && look.lengthSqr() > 1.0e-4 && to.normalize().dot(look.normalize()) < 0.0) return;   // 뒤쪽
        event.setCanceled(true);
        player.getCooldowns().addCooldown(shield, COOLDOWN);
        shield.hurtAndBreak(Math.max(1, (int) event.getAmount()), player, hand == InteractionHand.OFF_HAND ? EquipmentSlot.OFFHAND : EquipmentSlot.MAINHAND);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SHIELD_BLOCK.value(), SoundSource.PLAYERS, 1.0f, 0.7f);
    }
}
