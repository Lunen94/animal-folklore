package com.example.animalfolklore.entity;

import com.example.animalfolklore.legend.KelpieEntity;
import net.minecraft.world.entity.Entity;

/** 적대 몹 종류(Enemy)이지만 플레이어가 길들여 아군이 된 것. 아군 펫·소환수·방어 장치가 자동으로 노리지 않는다. */
public final class Allies {
    private Allies() {}

    public static boolean tamedMonster(Entity e) {
        return e instanceof KelpieEntity k && k.isTamed();
    }

    /** 이 사람이 타고 있는 것(과 함께 탄 이): 제 공격이 맞히지 않는다 (사용자 지적 2026-12-26: 말을 타고 쏘면 말 뒤통수를 때린다). */
    public static boolean sharesMount(net.minecraft.world.entity.Entity rider, net.minecraft.world.entity.Entity e) {
        return rider != null && e != rider && rider.isPassenger() && e.getRootVehicle() == rider.getRootVehicle();
    }

    /** 이 사람이 길들인 것 (개·고양이뿐 아니라 말도). */
    public static boolean ownedBy(net.minecraft.world.entity.Entity e, net.minecraft.world.entity.player.Player p) {
        return e instanceof net.minecraft.world.entity.OwnableEntity o && o.getOwner() == p;
    }

    /** 플레이어가 쏜 화살·불꽃·창은 타고 있는 동물을 지나간다. */
    public static void onProjectile(net.neoforged.neoforge.event.entity.ProjectileImpactEvent event) {
        if (event.getRayTraceResult() instanceof net.minecraft.world.phys.EntityHitResult hit
                && event.getProjectile().getOwner() instanceof net.minecraft.world.entity.player.Player p && sharesMount(p, hit.getEntity())) event.setCanceled(true);
    }
}
