package com.example.animalfolklore.entity;

import com.example.animalfolklore.legend.KelpieEntity;
import net.minecraft.world.entity.Entity;

/** 적대 몹 종류(Enemy)이지만 플레이어가 길들여 아군이 된 것. 아군 펫·소환수·방어 장치가 자동으로 노리지 않는다. */
public final class Allies {
    private Allies() {}

    public static boolean tamedMonster(Entity e) {
        return e instanceof KelpieEntity k && k.isTamed();
    }
}
