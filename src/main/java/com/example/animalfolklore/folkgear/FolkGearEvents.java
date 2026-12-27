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
            STILL_KB = AnimalFolklore.id("nurikabe_still_knockback"), SWIM_SPEED = AnimalFolklore.id("mermaid_swim_speed"), SWIM_ARMOR = AnimalFolklore.id("mermaid_swim_armor"),
            TEAR_AIR = AnimalFolklore.id("mermaid_tear_air"), TEAR_AIR_TWICE = AnimalFolklore.id("mermaid_tear_air_twice");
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
        // 인어의 눈물 팔찌: 공기가 절반 속도로 줄고, 머리가 물에 잠기면 야간 투시 (깜빡이지 않게 11초로 1초마다 갱신)
        boolean tear = com.example.animalfolklore.compat.Accessories.isWearing(p, "bracelet", FolkGearRegistry.TEAR_BRACELET.get());
        tearAir(p, tear);
        boolean under = tear && p.isUnderWater();
        if (under) {
            if (p.tickCount % 20 == 0) {
                p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.NIGHT_VISION, 220, 0, true, false, true));
                TEAR_SIGHT.add(p.getUUID());
            }
        } else if (TEAR_SIGHT.remove(p.getUUID())) {
            var nv = p.getEffect(net.minecraft.world.effect.MobEffects.NIGHT_VISION);
            if (nv != null && nv.getDuration() <= 220 && nv.isAmbient()) p.removeEffect(net.minecraft.world.effect.MobEffects.NIGHT_VISION);
        }
    }

    /**
     * 공기 소모를 절반으로. 바닐라는 1/(보너스+1) 확률로만 공기를 깎으므로 보너스 b 를 2b+1 로 만들면
     * 호흡 인챈트가 몇 단계든 꼭 절반이 된다: (b + 0.5) × 2.
     */
    private static void tearAir(Player p, boolean on) {
        set(p, Attributes.OXYGEN_BONUS, TEAR_AIR, 0.5, on);
        AttributeInstance inst = p.getAttribute(Attributes.OXYGEN_BONUS);
        if (inst == null) return;
        if (on) inst.addOrUpdateTransientModifier(new AttributeModifier(TEAR_AIR_TWICE, 1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        else inst.removeModifier(TEAR_AIR_TWICE);
    }

    /** 자동 시험: 물속에서 공기가 줄어드는 속도 (맨몸·팔찌·호흡 III·둘 다). */
    public static void selfTest(net.minecraft.server.level.ServerLevel level) {
        var p = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
        var at = new net.minecraft.core.BlockPos(40, 210, 40);
        for (int y = 0; y < 3; y++) level.setBlockAndUpdate(at.above(y), net.minecraft.world.level.block.Blocks.WATER.defaultBlockState());
        p.setPos(40.5, 210, 40.5);
        AttributeInstance air = p.getAttribute(Attributes.OXYGEN_BONUS);
        Identifier test = AnimalFolklore.id("test_respiration");
        StringBuilder out = new StringBuilder("SMOKE tear");
        for (int kit = 0; kit < 4; kit++) {
            com.example.animalfolklore.compat.Accessories.wearForTest(p, "bracelet", kit % 2 == 1 ? new net.minecraft.world.item.ItemStack(FolkGearRegistry.TEAR_BRACELET.get()) : net.minecraft.world.item.ItemStack.EMPTY);
            air.removeModifier(test);
            if (kit > 1) air.addOrUpdateTransientModifier(new AttributeModifier(test, 3.0, AttributeModifier.Operation.ADD_VALUE));
            p.removeAllEffects();
            onPlayerTick(new PlayerTickEvent.Post(p));
            int lost = 0;
            for (int t = 0; t < 8000; t++) {
                p.setAirSupply(200);
                p.baseTick();
                lost += 200 - p.getAirSupply();
            }
            out.append(String.format(" %s%s bonus=%.1f lost/tick=%.3f breath=%.0fs breathing=%s", kit % 2 == 1 ? "bracelet" : "none", kit > 1 ? "+respiration3" : "",
                    air.getValue(), lost / 8000.0, lost == 0 ? -1.0 : 15.0 * 8000 / lost, p.hasEffect(net.minecraft.world.effect.MobEffects.WATER_BREATHING)));
        }
        air.removeModifier(test);
        com.example.animalfolklore.compat.Accessories.wearForTest(p, "bracelet", net.minecraft.world.item.ItemStack.EMPTY);
        onPlayerTick(new PlayerTickEvent.Post(p));
        p.removeAllEffects();
        p.setAirSupply(p.getMaxAirSupply());
        forget(p.getUUID());
        for (int y = 0; y < 3; y++) level.setBlockAndUpdate(at.above(y), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
        out.append(" removed=").append(air.getValue());
        System.out.println(out);
    }

    public static void forget(UUID player) {
        LAST.remove(player);
        TEAR_SIGHT.remove(player);
    }
}
