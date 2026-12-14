package com.example.animalfolklore.folkgear;

import com.example.animalfolklore.AnimalFolklore;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** 누리카베 투구(가만히 서 있으면 단단해진다)와 인어의 비늘 바지(물속에서 빨라지고 단단해진다)의 상황별 효과. */
public final class FolkGearEvents {
    private static final Identifier STILL_ARMOR = AnimalFolklore.id("nurikabe_still_armor"), STILL_TOUGH = AnimalFolklore.id("nurikabe_still_toughness"),
            STILL_KB = AnimalFolklore.id("nurikabe_still_knockback"), SWIM_SPEED = AnimalFolklore.id("mermaid_swim_speed"), SWIM_ARMOR = AnimalFolklore.id("mermaid_swim_armor");
    private static final Map<UUID, Vec3> LAST = new HashMap<>();
    /** 팔찌로 물속 야간 투시를 받는 중인 플레이어 (물 밖으로 나오면 바로 걷어 낸다). */
    private static final java.util.Set<UUID> TEAR_SIGHT = new java.util.HashSet<>();

    private FolkGearEvents() {}

    private static void set(Player p, Holder<Attribute> attr, Identifier id, double amount, boolean on) {
        AttributeInstance inst = p.getAttribute(attr);
        if (inst == null) return;
        if (on) inst.addOrUpdateTransientModifier(new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_VALUE));
        else inst.removeModifier(id);
    }

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        if (p.level().isClientSide()) return;
        Vec3 now = p.position();
        Vec3 last = LAST.put(p.getUUID(), now);
        boolean still = last != null && last.distanceToSqr(now) < 1.0E-4 && p.onGround();
        boolean helmet = p.getItemBySlot(EquipmentSlot.HEAD).is(FolkGearRegistry.NURIKABE_HELMET.get());
        boolean wall = helmet && still;
        set(p, Attributes.ARMOR, STILL_ARMOR, 1.0, wall);
        set(p, Attributes.ARMOR_TOUGHNESS, STILL_TOUGH, 1.0, wall);
        set(p, Attributes.KNOCKBACK_RESISTANCE, STILL_KB, 0.05, wall);
        boolean swim = p.isInWater() && p.getItemBySlot(EquipmentSlot.LEGS).is(FolkGearRegistry.MERMAID_LEGGINGS.get());
        set(p, Attributes.WATER_MOVEMENT_EFFICIENCY, SWIM_SPEED, 0.5, swim);
        set(p, Attributes.ARMOR, SWIM_ARMOR, 2.0, swim);
        // 인어의 눈물 팔찌: 머리가 물에 잠기면 야간 투시 + 수중 호흡 (깜빡이지 않게 11초로 1초마다 갱신)
        boolean under = p.isUnderWater() && com.example.animalfolklore.compat.Accessories.isWearing(p, "bracelet", FolkGearRegistry.TEAR_BRACELET.get());
        if (under) {
            if (p.tickCount % 20 == 0) {
                p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.NIGHT_VISION, 220, 0, true, false, true));
                p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.WATER_BREATHING, 40, 0, true, false, true));
                TEAR_SIGHT.add(p.getUUID());
            }
        } else if (TEAR_SIGHT.remove(p.getUUID())) {
            var nv = p.getEffect(net.minecraft.world.effect.MobEffects.NIGHT_VISION);
            if (nv != null && nv.getDuration() <= 220 && nv.isAmbient()) p.removeEffect(net.minecraft.world.effect.MobEffects.NIGHT_VISION);
        }
    }

    public static void forget(UUID player) {
        LAST.remove(player);
        TEAR_SIGHT.remove(player);
    }
}
