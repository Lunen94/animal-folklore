package com.example.animalfolklore.ship.client;

import com.example.animalfolklore.ship.ShipMenu;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** 배 보관함: 상자 화면 아래에 [조타륜 잡기] [배 회수하기] 단추. */
public class ShipScreen extends ContainerScreen {
    public ShipScreen(ShipMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
    }

    @Override
    protected void init() {
        super.init();
        int y = this.topPos + this.imageHeight + 4;
        int w = (this.imageWidth - 6) / 2;
        this.addRenderableWidget(Button.builder(Component.translatable("gui.animalfolklore.ship.helm"), b -> this.press(ShipMenu.BUTTON_HELM))
                .bounds(this.leftPos, y, w, 20).build());
        this.addRenderableWidget(Button.builder(Component.translatable("gui.animalfolklore.ship.pack"), b -> this.press(ShipMenu.BUTTON_PACK))
                .bounds(this.leftPos + w + 6, y, w, 20).build());
    }

    private void press(int id) {
        if (this.minecraft != null && this.minecraft.gameMode != null) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, id);
        }
    }
}
