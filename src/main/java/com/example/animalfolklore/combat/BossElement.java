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
 *   <li>예전에 물리(mobAttack)였던 공격: 방어력은 그대로 적용되고, 거기에 속성 저항·진화 갑옷의 속성 감소가 함께 듣는다. 난이도 배율도 물리 때와 같다.</li>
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

    /** 자동 시험: 종류마다 속성, 갑옷 없는 상대·다이아 갑옷·진화 갑옷을 입은 상대에게 들어가는 피해 (물리 20 과 견줌). */
    public static void selfTest(ServerLevel level) {
        var boss = net.minecraft.world.entity.EntityType.IRON_GOLEM.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        boss.setPos(44.5, 210, 40.5);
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
        String[][] kits = {{"bare"}, {"diamond", "minecraft:diamond_helmet", "minecraft:diamond_chestplate", "minecraft:diamond_leggings", "minecraft:diamond_boots"},
                {"evolved", "animalfolklore:black_tortoise_helmet", "animalfolklore:vermilion_chestplate", "animalfolklore:azure_dragon_leggings", "animalfolklore:white_tiger_boots"}};
        net.minecraft.world.entity.EquipmentSlot[] slots = {net.minecraft.world.entity.EquipmentSlot.HEAD, net.minecraft.world.entity.EquipmentSlot.CHEST, net.minecraft.world.entity.EquipmentSlot.LEGS, net.minecraft.world.entity.EquipmentSlot.FEET};
        for (String[] kit : kits) {
            var v = net.minecraft.world.entity.EntityType.IRON_GOLEM.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            v.setNoAi(true);
            v.setPos(40.5, 210, 40.5);
            for (int i = 1; i < kit.length; i++)
                v.setItemSlot(slots[i - 1], new net.minecraft.world.item.ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse(kit[i]))));
            v.tick();
            float before = v.getHealth();
            v.hurtServer(level, source, 20.0f);
            out.append(String.format(" %s(%d) %.2f", kit[0], v.getArmorValue(), before - v.getHealth()));
            v.discard();
        }
        return out.toString();
    }
}
