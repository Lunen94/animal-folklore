package com.example.animalfolklore.ship;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;

/**
 * 배 보관함 화면: 상자와 같은 칸 + 아래 단추 둘 (0 = 조타륜 잡기, 1 = 배 회수하기).
 * 단추는 바닐라 "메뉴 단추" 통신(마법 부여대와 같은 것)으로 서버에 간다.
 */
public class ShipMenu extends ChestMenu {
    public static final int BUTTON_HELM = 0, BUTTON_PACK = 1;
    private final int shipId;

    /** 서버 쪽: 배의 보관함. */
    public ShipMenu(int containerId, Inventory inv, Container container, int rows, ShipEntity ship) {
        super(ShipRegistry.SHIP_MENU.get(), containerId, inv, container, rows);
        this.shipId = ship.getId();
    }

    /** 손님 쪽: 줄 수와 배 번호를 받아 빈 칸을 만든다. */
    public ShipMenu(int containerId, Inventory inv, RegistryFriendlyByteBuf buf) {
        this(containerId, inv, buf.readVarInt(), buf.readVarInt());
    }

    private ShipMenu(int containerId, Inventory inv, int rows, int shipId) {
        super(ShipRegistry.SHIP_MENU.get(), containerId, inv, new SimpleContainer(rows * 9), rows);
        this.shipId = shipId;
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (!(player.level() instanceof ServerLevel level)) return true;
        Entity e = level.getEntity(this.shipId);
        if (!(e instanceof ShipEntity ship) || ship.isRemoved()) return false;
        player.closeContainer();
        if (id == BUTTON_HELM) ship.takeHelm(player);
        else if (id == BUTTON_PACK) ShipCapsuleItem.pack(level, ship, player);
        return true;
    }
}
