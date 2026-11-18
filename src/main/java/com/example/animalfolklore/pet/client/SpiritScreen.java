package com.example.animalfolklore.pet.client;

import com.example.animalfolklore.pet.Norigae;
import com.example.animalfolklore.pet.PetManager;
import com.example.animalfolklore.pet.SpiritKind;
import com.example.animalfolklore.pet.SpiritSelectPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import java.util.List;

/** G 키: 영혼 노리개의 영혼 목록. 고르면 부르고, 나와 있는 영물을 고르면 거둔다. */
public class SpiritScreen extends Screen {
    private List<Norigae.Spirit> spirits = List.of();

    public SpiritScreen() {
        super(Component.translatable("screen.animalfolklore.spirits"));
    }

    @Override
    protected void init() {
        var player = Minecraft.getInstance().player;
        if (player == null) return;
        this.spirits = Norigae.read(PetManager.norigae(player));
        int w = 220, h = 22, top = this.height / 2 - (this.spirits.size() * (h + 4)) / 2;
        long now = player.level().getGameTime();
        for (int i = 0; i < this.spirits.size(); i++) {
            Norigae.Spirit s = this.spirits.get(i);
            Component label = Component.translatable("spirit.animalfolklore." + s.kind().id).append(" · ")
                    .append(Component.translatable("spirit.animalfolklore.stage." + SpiritKind.STAGE_KEYS[s.stage()]))
                    .append(s.stage() < 3 ? Component.literal(" (" + (int) (s.progress() * 100) + "%)") : Component.empty());
            long rest = s.restUntil() - now;
            if (rest > 0) label = label.copy().append(Component.translatable("screen.animalfolklore.spirits.resting", (rest + 19) / 20));
            int kind = s.kind().ordinal();
            Button b = Button.builder(label, btn -> {
                ClientPacketDistributor.sendToServer(new SpiritSelectPayload(kind));
                this.onClose();
            }).bounds(this.width / 2 - w / 2, top + i * (h + 4), w, h).build();
            b.active = rest <= 0;
            this.addRenderableWidget(b);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.render(g, mouseX, mouseY, partial);
        int top = this.height / 2 - (this.spirits.size() * 26) / 2 - 20;
        g.drawCenteredString(this.font, this.title, this.width / 2, top, 0xFFFFD34A);
        if (this.spirits.isEmpty()) {
            g.drawCenteredString(this.font, Component.translatable(PetManager.norigae(Minecraft.getInstance().player).isEmpty()
                    ? "screen.animalfolklore.spirits.no_norigae" : "screen.animalfolklore.spirits.empty"), this.width / 2, this.height / 2, 0xFFCCCCCC);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
