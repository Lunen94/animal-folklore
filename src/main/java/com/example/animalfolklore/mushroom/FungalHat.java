package com.example.animalfolklore.mushroom;

import com.example.animalfolklore.compat.Accessories;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 합성 버섯 모자: 장신구 머리 칸 (Curios가 없으면 왼손). 버섯 백성이 공격하지 않고,
 * 30초마다 10초 동안 재생 II·힘 I·신속 I.
 */
public final class FungalHat {
    private FungalHat() {}

    public static boolean wearing(Player p) {
        return Accessories.isWearing(p, "head", MushroomRegistry.FUNGAL_HAT.get());
    }

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        if (p.level().isClientSide() || p.tickCount % 600 != 0 || !wearing(p)) return;
        p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1));
        p.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 200, 0));
        p.addEffect(new MobEffectInstance(MobEffects.SPEED, 200, 0));
    }
}
