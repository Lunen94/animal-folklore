package com.example.animalfolklore.norse;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** 헬의 망자 전사 — 녹슨 투구와 칼을 든 망자. 엘리트급, 체력 110 · 방어 8 · 공격 10. 헬이 망자 무리 속에 섞어 부른다. 붙잡으면 망자처럼 나약함·구속. */
public class HelWarriorEntity extends HelDeadEntity {
    public HelWarriorEntity(EntityType<? extends HelWarriorEntity> type, Level level) {
        super(type, level);
        this.xpReward = 20;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 110.0).add(Attributes.ARMOR, 8.0)
                .add(Attributes.ARMOR_TOUGHNESS, 1.0).add(Attributes.MOVEMENT_SPEED, 0.24)
                .add(Attributes.ATTACK_DAMAGE, 8.0).add(Attributes.FOLLOW_RANGE, 32.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.4);
    }
}
