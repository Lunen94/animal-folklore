package com.example.animalfolklore.talk.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.talk.Talk;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import org.jspecify.annotations.Nullable;

/** 대화 창: 화면 가운데에 초상과 말, 그 밑에 계속·선택지. 게임은 멈추지 않고, 다치면 닫힌다. */
public class TalkScreen extends Screen {
    private static final int FACE = 72, BUTTON = 20, LINE = 10;
    private final Talk.Open talk;
    private final @Nullable LivingEntity speaker;
    private int page, ticks;
    private int x, y, w, h;

    public TalkScreen(Talk.Open talk, @Nullable LivingEntity speaker) {
        super(speaker != null ? speaker.getType().getDescription() : BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.parse(talk.mob())).getDescription());
        this.talk = talk;
        this.speaker = speaker;
    }

    private String line() {
        return this.talk.lines().get(this.page).getString();
    }

    private boolean last() {
        return this.page >= this.talk.lines().size() - 1;
    }

    private boolean choosing() {
        return this.last() && !this.talk.ask().isEmpty();
    }

    private int textRoom() {
        return this.w - FACE - 22;
    }

    @Override
    protected void init() {
        this.w = Math.min(340, this.width - 16);
        int rows = 1;
        for (Component c : this.talk.lines()) rows = Math.max(rows, this.font.split(c, textRoom()).size());
        this.h = Math.max(FACE + 12, 24 + rows * LINE + 4 + BUTTON + 6);
        this.x = (this.width - this.w) / 2;
        this.y = (this.height - this.h) / 2;
        int left = this.x + FACE + 14, room = this.textRoom(), at = this.y + this.h - BUTTON - 6, half = (room - 6) / 2;
        if (this.choosing()) {
            String key = "talk.animalfolklore." + this.talk.ask();
            this.addRenderableWidget(new Choice(left, at, half, key + ".accept", 0xFFE8604A, b -> this.answer(true)));
            this.addRenderableWidget(new Choice(left + half + 6, at, half, key + ".decline", 0xFF9A9A9A, b -> this.answer(false)));
        } else {
            Choice next = new Choice(left + half + 6, at, half, this.last() ? "talk.animalfolklore.close" : "talk.animalfolklore.next", this.last() ? 0xFF9A9A9A : this.talk.accent(), b -> this.advance());
            this.addRenderableWidget(next);
            this.setInitialFocus(next);   // 스페이스·엔터로도 넘긴다
        }
    }

    private void answer(boolean yes) {
        this.onClose();
        ClientPacketDistributor.sendToServer(new Talk.Answer(this.talk.speaker(), this.talk.ask(), yes));
    }

    /** 글자가 다 안 나왔으면 다 보여 주고, 다 나왔으면 다음 말로. */
    private void advance() {
        if (this.ticks * 1.5f < this.line().length()) this.ticks = this.line().length();
        else if (this.last()) this.onClose();
        else {
            this.page++;
            this.ticks = 0;
            this.rebuildWidgets();
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean twice) {
        if (super.mouseClicked(event, twice)) return true;
        if (this.choosing() && this.ticks * 1.5f >= this.line().length() || event.x() < this.x || event.x() > this.x + this.w || event.y() < this.y || event.y() > this.y + this.h) return false;
        this.advance();
        return true;
    }

    @Override
    public void tick() {
        this.ticks++;
        var p = this.minecraft.player;
        if (p == null || !p.isAlive() || p.hurtTime > 0 || this.speaker != null && (this.speaker.isRemoved() || !this.speaker.isAlive() ? this.choosing() : p.distanceToSqr(this.speaker) > 32 * 32)) this.onClose();
    }

    /** 둘레가 보이도록 뒤를 흐리지 않는다. */
    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        g.fill(this.x - 1, this.y - 1, this.x + this.w + 1, this.y + this.h + 1, 0xFF0A0806);
        g.fill(this.x, this.y, this.x + this.w, this.y + this.h, 0xFF8A6A36);
        g.fill(this.x + 1, this.y + 1, this.x + this.w - 1, this.y + this.h - 1, 0xF01A1512);
        g.fill(this.x + 5, this.y + 5, this.x + 7 + FACE, this.y + 7 + FACE, this.talk.accent());
        g.fillGradient(this.x + 6, this.y + 6, this.x + 6 + FACE, this.y + 6 + FACE, 0xFF26303E, 0xFF0E1218);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.render(g, mouseX, mouseY, partial);
        if (this.speaker != null) {
            float tall = this.speaker.getBbHeight(), wide = this.speaker.getBbWidth();
            boolean person = tall > wide * 1.6f;   // 사람 꼴은 가슴 위, 납작한 몹은 온몸
            int left = this.x + 6, top = this.y + 6, size = Math.round(FACE / (person ? tall * 0.5f : Math.max(tall, wide) * 1.5f));
            InventoryScreen.renderEntityInInventoryFollowsMouse(g, left, top, left + FACE, top + FACE, size, person ? tall * 0.28f : 0.0f, mouseX, mouseY, this.speaker);
        }
        int left = this.x + FACE + 14, room = this.textRoom(), at = this.y + 8;
        g.drawString(this.font, this.title, left, at, this.talk.accent(), true);
        int n = this.talk.lines().size();
        if (n > 1) {
            String count = (this.page + 1) + "/" + n;
            g.drawString(this.font, count, left + room - this.font.width(count), at, 0xFF9A8C74, false);
        }
        g.fill(left, at + 11, left + room, at + 12, 0x60FFFFFF);
        at += 16;
        String line = this.line();
        int left2 = Math.min(line.length(), (int) ((this.ticks + partial) * 1.5f));   // 한 글자씩
        for (FormattedCharSequence s : this.font.split(Component.literal(line.substring(0, left2)), room)) {
            g.drawString(this.font, s, left, at, 0xFFF4EEDC, false);
            at += LINE;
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

    /** 받은 대화는 다른 창(차원 이동 화면 따위)이 닫히고 말하는 몹이 보일 때 연다. */
    @EventBusSubscriber(modid = AnimalFolklore.MODID, value = Dist.CLIENT)
    static final class Opener {
        private static Talk.@Nullable Open waiting;
        private static int waited;

        private Opener() {}

        @SubscribeEvent
        static void payloads(RegisterClientPayloadHandlersEvent event) {
            event.register(Talk.Open.TYPE, (payload, ctx) -> ctx.enqueueWork(() -> {
                waiting = payload.lines().isEmpty() ? null : payload;
                waited = 0;
            }));
        }

        @SubscribeEvent
        static void tick(ClientTickEvent.Post event) {
            if (waiting == null) return;
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || ++waited > 1200) {
                waiting = null;
                return;
            }
            if (mc.screen != null && !(mc.screen instanceof TalkScreen)) return;
            LivingEntity who = find(mc, waiting);
            if (who == null && waited < 60) return;
            Talk.Open open = waiting;
            waiting = null;
            if (who != null || open.ask().isEmpty()) mc.setScreen(new TalkScreen(open, who));
        }

        private static @Nullable LivingEntity find(Minecraft mc, Talk.Open open) {
            if (open.speaker() >= 0) return mc.level.getEntity(open.speaker()) instanceof LivingEntity e ? e : null;
            var type = BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.parse(open.mob()));
            LivingEntity best = null;
            for (LivingEntity e : mc.level.getEntitiesOfClass(LivingEntity.class, mc.player.getBoundingBox().inflate(32), e -> e.getType() == type)) if (best == null || mc.player.distanceToSqr(e) < mc.player.distanceToSqr(best)) best = e;
            return best;
        }
    }
}
