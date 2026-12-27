package com.example.animalfolklore.norse.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.norse.DuelBoss;
import com.example.animalfolklore.norse.DuelTalk;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;

/** 토르·오딘과의 대화 창: 화면 아래에 초상과 말, 그 밑에 선택지. 게임은 멈추지 않는다. */
public class DuelScreen extends Screen {
    private static final int FACE = 72, BUTTON = 20;
    private final int boss, accent;
    private final String key;
    private final boolean worthy;
    private String line;
    private boolean declined;
    private int ticks, closeAt = -1;
    private int x, y, w, h;

    public DuelScreen(DuelTalk.Open open) {
        super(Component.translatable("entity.animalfolklore." + open.key()));
        this.boss = open.boss();
        this.key = open.key();
        this.worthy = open.worthy();
        this.accent = open.key().equals("thor") ? 0xFF7FD4FF : 0xFFFFD34A;
        this.line = say(open.worthy() ? "ask" : "unworthy");
    }

    private String say(String what) {
        return Component.translatable("talk.animalfolklore." + this.key + "." + what).getString();
    }

    @Override
    protected void init() {
        this.w = Math.min(340, this.width - 16);
        this.h = FACE + 12;
        this.x = (this.width - this.w) / 2;
        this.y = this.height - this.h - 12;
        if (this.declined) return;
        int left = this.x + FACE + 14, room = this.x + this.w - 8 - left, at = this.y + this.h - BUTTON - 6;
        if (!this.worthy) {
            this.addRenderableWidget(new Choice(left, at, room, "talk.animalfolklore.duel.leave", 0xFF9A9A9A, b -> this.onClose()));
            return;
        }
        int half = (room - 6) / 2;
        this.addRenderableWidget(new Choice(left, at, half, "talk.animalfolklore.duel.accept", 0xFFE8604A, b -> {
            ClientPacketDistributor.sendToServer(new DuelTalk.Accept(this.boss));
            this.onClose();
        }));
        this.addRenderableWidget(new Choice(left + half + 6, at, half, "talk.animalfolklore.duel.decline", 0xFF9A9A9A, b -> {   // 한마디 듣고 닫힌다
            this.declined = true;
            this.line = say("no");
            this.ticks = 0;
            this.closeAt = this.line.length() / 2 + 40;
            this.rebuildWidgets();
        }));
    }

    @Override
    public void tick() {
        this.ticks++;
        Entity e = entity();
        if (e == null || !e.isAlive() || this.minecraft.player == null || this.minecraft.player.distanceToSqr(e) > 20 * 20 || this.closeAt >= 0 && this.ticks > this.closeAt) this.onClose();
    }

    private static Entity entity(int id) {
        var level = Minecraft.getInstance().level;
        return level == null ? null : level.getEntity(id);
    }

    private Entity entity() {
        return entity(this.boss);
    }

    /** 싸움터가 보이도록 뒤를 흐리지 않는다. */
    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        g.fill(this.x - 1, this.y - 1, this.x + this.w + 1, this.y + this.h + 1, 0xFF0A0806);
        g.fill(this.x, this.y, this.x + this.w, this.y + this.h, 0xFF8A6A36);
        g.fill(this.x + 1, this.y + 1, this.x + this.w - 1, this.y + this.h - 1, 0xF01A1512);
        g.fill(this.x + 5, this.y + 5, this.x + 7 + FACE, this.y + 7 + FACE, this.accent);
        g.fillGradient(this.x + 6, this.y + 6, this.x + 6 + FACE, this.y + 6 + FACE, 0xFF26303E, 0xFF0E1218);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.render(g, mouseX, mouseY, partial);
        if (entity() instanceof DuelBoss e) {          // 초상: 가슴 위
            float tall = e.getBbHeight();
            int left = this.x + 6, top = this.y + 6;
            InventoryScreen.renderEntityInInventoryFollowsMouse(g, left, top, left + FACE, top + FACE, Math.round(FACE / (tall * 0.5f)), tall * 0.28f, mouseX, mouseY, e);
        }
        int left = this.x + FACE + 14, room = this.x + this.w - 8 - left, at = this.y + 8;
        g.drawString(this.font, this.title, left, at, this.accent, true);
        g.fill(left, at + 11, left + room, at + 12, 0x60FFFFFF);
        at += 16;
        String shown = this.line.substring(0, Math.min(this.line.length(), (int) ((this.ticks + partial) * 1.5f)));   // 한 글자씩
        for (FormattedCharSequence s : this.font.split(Component.literal(shown), room)) {
            g.drawString(this.font, s, left, at, 0xFFF4EEDC, false);
            at += 10;
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private static final class Choice extends Button.Plain {
        private final int color;

        Choice(int x, int y, int w, String text, int color, OnPress press) {
            super(x, y, w, BUTTON, Component.translatable(text), press, DEFAULT_NARRATION);
            this.color = color;
        }

        @Override
        public void renderContents(GuiGraphics g, int mouseX, int mouseY, float partial) {
            boolean on = this.isHoveredOrFocused();
            int x = this.getX(), y = this.getY(), r = x + this.getWidth(), b = y + this.getHeight();
            g.fill(x, y, r, b, on ? this.color : 0xFF5A4628);
            g.fill(x + 1, y + 1, r - 1, b - 1, on ? 0xFF3C2E20 : 0xFF241C16);
            g.fill(x + 1, y + 1, x + 3, b - 1, this.color);
            g.drawCenteredString(Minecraft.getInstance().font, this.getMessage(), (x + r) / 2 + 1, y + (this.getHeight() - 8) / 2, on ? 0xFFFFFFFF : 0xFFE0D4BC);
        }
    }

    @EventBusSubscriber(modid = AnimalFolklore.MODID, value = Dist.CLIENT)
    static final class Opener {
        private Opener() {}

        @SubscribeEvent
        static void payloads(RegisterClientPayloadHandlersEvent event) {
            event.register(DuelTalk.Open.TYPE, (payload, ctx) -> ctx.enqueueWork(() -> {
                if (entity(payload.boss()) != null) Minecraft.getInstance().setScreen(new DuelScreen(payload));
            }));
        }
    }
}
