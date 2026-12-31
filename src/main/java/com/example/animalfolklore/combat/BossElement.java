package com.example.animalfolklore.combat;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.gear.ElementCycle;
import java.util.Locale;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;

/**
 * 보스의 속성 공격 (사용자 결정 2026-12-27: 보스는 속성 피해로 한다). 피해 종류는 data/animalfolklore/damage_type/boss_*.json.
 * <ul>
 *   <li>모두 방어력을 무시하고 속성 저항으로만 줄인다 (2026-12-31 바로잡음, 규칙은 2026-12-23). 난이도 배율도 물리 때와 같다.</li>
 *   <li>LIGHTNING 은 is_lightning, FROST 는 is_freezing 이라 다른 모드의 번개·냉기 저항(음식)도 듣는다.</li>
 *   <li>FIRE·FLAME 은 일부러 is_fire 에 넣지 않는다: 넣으면 화염 저항 물약 하나로 주작·수르트의 큰 기술까지 0이 된다.</li>
 *   <li>THUNDER·FLAME: 예전에 마법이라 방어력을 무시하던 공격. 속성 저항으로만 줄인다.</li>
 * </ul>
 * 물기·꼬리·돌진처럼 몸으로 치는 공격은 물리(mobAttack)로 둔다.
 */
public enum BossElement {
    FIRE, WATER, FROST, LIGHTNING, WIND, METAL, THUNDER, FLAME;

    public final ResourceKey<DamageType> type = ResourceKey.create(Registries.DAMAGE_TYPE, AnimalFolklore.id("boss_" + this.name().toLowerCase(Locale.ROOT)));

    public DamageSource by(ServerLevel level, LivingEntity boss) {
        return new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(this.type), boss);
    }

    /**
     * 한 번의 타격에 두 종류의 피해를 준다 (물리 + 속성, 속성 + 마법. 사용자 결정 2026-12-31).
     * 작은 쪽을 먼저 주고 무적 시간을 풀어, 뒤의 큰 피해가 온전히 들어가고 다음 공격의 무적 시간도 그대로 남는다.
     */
    public static boolean both(ServerLevel level, LivingEntity t, DamageSource main, float amount, DamageSource extra, float more) {
        extra(level, t, extra, more);
        return t.isAlive() ? t.hurtServer(level, main, amount) : true;
    }

    /** 곧바로 이어질 타격에 얹는 피해. */
    public static void extra(ServerLevel level, LivingEntity t, DamageSource extra, float more) {
        if (t.hurtServer(level, extra, more)) t.invulnerableTime = 0;
    }

    /** 자동 시험: 종류마다 속성, 갑옷 없는 상대·다이아 갑옷·진화 갑옷을 입은 상대에게 들어가는 피해 (물리 20 과 견줌). */
    public static void selfTest(ServerLevel level) {
        var boss = net.minecraft.world.entity.EntityType.IRON_GOLEM.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        boss.setPos(44.5, 210, 40.5);
        com.example.animalfolklore.gear.DamageRules.capTest(level, boss);
        for (int i = 0; i < 2; i++) {
            var v = net.minecraft.world.entity.EntityType.IRON_GOLEM.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            v.setPos(40.5, 210, 40.5);
            float before = v.getHealth();
            if (i == 0) both(level, v, boss.damageSources().mobAttack(boss), 20.0f, WIND.by(level, boss), 8.0f);
            else both(level, v, FIRE.by(level, boss), 20.0f, boss.damageSources().indirectMagic(boss, boss), 8.0f);
            float once = before - v.getHealth();
            v.hurtServer(level, boss.damageSources().mobAttack(boss), 20.0f);   // 무적 시간 안의 다음 타격은 막힌다
            System.out.println(String.format("SMOKE bosselement both %.1f then %.1f", once, before - v.getHealth()));
            v.discard();
        }
        System.out.println("SMOKE bosselement MOB" + hits(level, boss.damageSources().mobAttack(boss)));
        for (BossElement e : values()) {
            DamageSource s = e.by(level, boss);
            System.out.println("SMOKE bosselement " + e + " " + ElementCycle.of(s) + " lightning " + s.is(net.minecraft.tags.DamageTypeTags.IS_LIGHTNING) + " freezing " + s.is(net.minecraft.tags.DamageTypeTags.IS_FREEZING)
                    + " fire " + s.is(net.minecraft.tags.DamageTypeTags.IS_FIRE) + hits(level, s));
        }
        boss.discard();
    }

    private static String hits(ServerLevel level, DamageSource source) {
        StringBuilder out = new StringBuilder();
        String[][] kits = {{"bare"}, {"protIV", "minecraft:diamond_helmet", "minecraft:diamond_chestplate", "minecraft:diamond_leggings", "minecraft:diamond_boots"}, {"ink", "animalfolklore:ink_silk_helmet", "animalfolklore:ink_silk_chestplate", "animalfolklore:ink_silk_leggings", "animalfolklore:ink_silk_boots"},
                {"turtle", "animalfolklore:earth_turtle_helmet", "animalfolklore:earth_turtle_chestplate", "animalfolklore:earth_turtle_leggings", "animalfolklore:earth_turtle_boots"}, {"tortoise", "animalfolklore:black_tortoise_guard_helmet", "animalfolklore:black_tortoise_guard_chestplate", "animalfolklore:black_tortoise_guard_leggings", "animalfolklore:black_tortoise_guard_boots"},
                {"diamond", "minecraft:diamond_helmet", "minecraft:diamond_chestplate", "minecraft:diamond_leggings", "minecraft:diamond_boots"},
                {"evolved", "animalfolklore:black_tortoise_helmet", "animalfolklore:vermilion_chestplate", "animalfolklore:azure_dragon_leggings", "animalfolklore:white_tiger_boots"}};
        net.minecraft.world.entity.EquipmentSlot[] slots = {net.minecraft.world.entity.EquipmentSlot.HEAD, net.minecraft.world.entity.EquipmentSlot.CHEST, net.minecraft.world.entity.EquipmentSlot.LEGS, net.minecraft.world.entity.EquipmentSlot.FEET};
        for (String[] kit : kits) {
            var v = net.minecraft.world.entity.EntityType.IRON_GOLEM.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            v.setNoAi(true);
            v.setPos(40.5, 210, 40.5);
            for (int i = 1; i < kit.length; i++)
                v.setItemSlot(slots[i - 1], new net.minecraft.world.item.ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse(kit[i]))));
            if (kit[0].equals("protIV")) for (var s : slots) v.getItemBySlot(s).enchant(level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(net.minecraft.world.item.enchantment.Enchantments.PROTECTION), 4);
            v.tick();
            float before = v.getHealth();
            v.hurtServer(level, source, 20.0f);
            out.append(String.format(" %s(%d) %.2f", kit[0], v.getArmorValue(), before - v.getHealth()));
            v.discard();
        }
        return out.toString();
    }
}
