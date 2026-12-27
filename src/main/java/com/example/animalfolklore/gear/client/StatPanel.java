package com.example.animalfolklore.gear.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.gear.StatSheet;
import com.example.animalfolklore.gear.StatSheet.Stat;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import org.jspecify.annotations.Nullable;

/**
 * 상세 능력치 창: 인벤토리의 [능력치] 단추를 누르면 오른쪽(자리가 없으면 왼쪽)에 펼쳐진다 (사용자 결정 2026-12-28). Curios 창에서도 열린다.
 * 휠로 넘기고, 줄에 마우스를 올리면 뜻이 나온다. 제작법 책이 열려도 오른쪽에 남는다 (BookLayout). 물약 효과 표시는 창 바깥으로 비킨다.
 */
@EventBusSubscriber(modid = AnimalFolklore.MODID, value = Dist.CLIENT)
public final class StatPanel {
    private StatPanel() {}

    static final int MAX_WIDTH = 140, MIN_WIDTH = 112;
    private static final int ROW = 11, HEAD = 16;
    private static boolean open;
    private static double scroll;
    private static int contentHeight;
    private static StatSheet.@Nullable Answer latest;

    // ------------------------------------------------------------------ 자리

    public static boolean isOpen() {
        return open;
    }

    static boolean fits(Screen s) {
        return s instanceof InventoryScreen || s.getClass().getName().equals("top.theillusivec4.curios.client.screen.CuriosScreen");
    }

    /** Curios 가 인벤토리 왼쪽에 붙이는 칸의 너비. */
    static int curios(AbstractContainerScreen<?> s) {
        if (s instanceof InventoryScreen) return 0;
        try {   // 화면의 panelWidth 는 자리를 잡은 뒤에야 채워지므로 메뉴에서 읽는다
            Object menu = s.getMenu();
            return menu.getClass().getField("panelWidth").getInt(menu) + 2;
        } catch (ReflectiveOperationException e) {
            return 36;
        }
    }

    /** {x, y, 너비, 높이}. 보이지 않을 때는 null. */
    public static int @Nullable [] bounds(@Nullable Screen screen) {
        if (!open || screen == null || !fits(screen) || !(screen instanceof AbstractContainerScreen<?> s)) return null;
        if (BookLayout.bookOpen(s)) {
            BookLayout l = BookLayout.narrow(s.width) ? null : BookLayout.current(s.width);
            if (l == null || l.wide() == 0 || l.left() != s.getGuiLeft()) return null;
            return new int[]{l.stats(), s.getGuiTop(), l.wide(), s.getYSize()};
        }
        int left = s.getGuiLeft() - curios(s) - 6, right = s.width - s.getGuiLeft() - s.getXSize() - 6;
        boolean onLeft = right < MIN_WIDTH && left > right;
        int w = Math.min(MAX_WIDTH, Math.max(MIN_WIDTH, onLeft ? left : right));
        int x = onLeft ? Math.max(2, s.getGuiLeft() - curios(s) - 4 - w) : Math.min(s.width - w - 2, s.getGuiLeft() + s.getXSize() + 4);
        return new int[]{x, s.getGuiTop(), w, s.getYSize()};
    }

    private static boolean inside(int[] b, double x, double y) {
        return x >= b[0] && x < b[0] + b[2] && y >= b[1] && y < b[1] + b[3];
    }

    /** 열고 닫는다. 책이 열려 있으면 자리를 다시 잡고, 그래도 자리가 없으면 책을 접는다. */
    private static void show(AbstractContainerScreen<?> s, boolean on) {
        open = on;
        if (BookLayout.bookOpen(s)) {
            s.resize(s.width, s.height);
            if (on && bounds(s) == null && s instanceof AbstractRecipeBookScreen<?> r) {
                r.recipeBookComponent.toggleVisibility();
                s.resize(s.width, s.height);
            }
        }
        if (on) ask();
    }

    // ------------------------------------------------------------------ 이벤트

    /** 물약 효과 표시는 바닐라가 인벤토리 바로 오른쪽에 그린다. 능력치 창 바깥으로 밀고, 자리가 없으면 왼쪽 빈 곳에 작게. */
    @SubscribeEvent
    static void effects(ScreenEvent.RenderInventoryMobEffects event) {
        int[] b = bounds(event.getScreen());
        if (b == null || !(event.getScreen() instanceof AbstractContainerScreen<?> s) || b[0] < s.getGuiLeft()) return;
        int x = b[0] + b[2] + 2, room = s.width - x;
        if (room >= 32) {
            event.setHorizontalOffset(x);
            event.setCompact(room < 120);
            return;
        }
        int left = s.getGuiLeft() - curios(s) - 34;
        if (left < 0 || BookLayout.bookOpen(s)) {
            event.setCanceled(true);
            return;
        }
        event.setHorizontalOffset(left);
        event.setCompact(true);
    }

    private static int curiosLeft = Integer.MIN_VALUE;

    /** Curios 는 책을 여닫을 때 칸 위의 작은 표시 단추를 옛 자리에 남겨 둔다. 인벤토리가 움직였으면 다시 놓게 한다. */
    @SubscribeEvent
    static void moved(ScreenEvent.Render.Pre event) {
        if (!fits(event.getScreen()) || event.getScreen() instanceof InventoryScreen || !(event.getScreen() instanceof AbstractContainerScreen<?> s)) return;
        if (curiosLeft == s.getGuiLeft()) return;
        curiosLeft = s.getGuiLeft();
        try {
            s.getClass().getMethod("updateRenderButtons").invoke(s);
        } catch (ReflectiveOperationException ignored) {
            // 다른 판의 Curios: 단추 자리만 어긋난다
        }
    }

    @SubscribeEvent
    static void payloads(RegisterClientPayloadHandlersEvent event) {
        event.register(StatSheet.Answer.TYPE, (payload, ctx) -> ctx.enqueueWork(() -> latest = payload));
    }

    @SubscribeEvent
    static void init(ScreenEvent.Init.Post event) {
        if (!fits(event.getScreen()) || !(event.getScreen() instanceof AbstractContainerScreen<?> s)) return;
        curiosLeft = s.getGuiLeft();
        event.addListener(new Toggle(s));
    }

    /** 제작법 책 단추 옆. 책이 열리면 인벤토리가 밀리므로 따라 움직인다. */
    private static final class Toggle extends Button.Plain {
        private final AbstractContainerScreen<?> on;

        Toggle(AbstractContainerScreen<?> on) {
            super(on.getGuiLeft() + 127, on.getGuiTop() + 61, 43, 18, Component.translatable("screen.animalfolklore.stats.button"), b -> {
                show(on, bounds(on) == null);
            }, DEFAULT_NARRATION);
            this.on = on;
        }

        @Override
        public void renderContents(GuiGraphics g, int mouseX, int mouseY, float partial) {
            this.setX(this.on.getGuiLeft() + 127);
            this.setY(this.on.getGuiTop() + 61);
            super.renderContents(g, mouseX, mouseY, partial);
            // 창도 여기서 그린다: 화면이 다 그려진 뒤(Render.Post)에는 설명 말풍선을 띄울 수 없고 들고 있는 아이템을 덮는다
            int[] b = bounds(this.on);
            Player p = Minecraft.getInstance().player;
            if (b != null && p != null) draw(g, Minecraft.getInstance().font, p, b, mouseX, mouseY);
        }
    }

    private static void ask() {
        if (Minecraft.getInstance().getConnection() != null) ClientPacketDistributor.sendToServer(StatSheet.Ask.INSTANCE);
    }

    @SubscribeEvent
    static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.player.tickCount % 10 == 0 && bounds(mc.screen) != null) ask();
    }

    @SubscribeEvent
    static void scrolled(ScreenEvent.MouseScrolled.Pre event) {
        int[] b = bounds(event.getScreen());
        if (b == null || !inside(b, event.getMouseX(), event.getMouseY())) return;
        scroll -= event.getScrollDeltaY() * ROW * 2;
        event.setCanceled(true);
    }

    /** 창 위를 눌러도 들고 있던 아이템을 바닥에 버리지 않게. 오른쪽 위 × 는 닫기. */
    @SubscribeEvent
    static void clicked(ScreenEvent.MouseButtonPressed.Pre event) {
        int[] b = bounds(event.getScreen());
        if (b == null || !inside(b, event.getMouseX(), event.getMouseY())) return;
        if (event.getMouseX() >= b[0] + b[2] - 14 && event.getMouseY() < b[1] + HEAD) show((AbstractContainerScreen<?>) event.getScreen(), false);
        event.setCanceled(true);
    }

    @SubscribeEvent
    static void released(ScreenEvent.MouseButtonReleased.Pre event) {
        int[] b = bounds(event.getScreen());
        if (b != null && inside(b, event.getMouseX(), event.getMouseY())) event.setCanceled(true);
    }

    // ------------------------------------------------------------------ 그리기

    private record Line(@Nullable FormattedCharSequence label, String value, int color, int kind, @Nullable Component help) {}

    private static final int TITLE = 1, TEXT = 0;

    private static int color(Stat s) {
        String n = s.name();
        if (n.endsWith("_FIRE")) return 0xFFFF7A5C;
        if (n.endsWith("_WATER")) return 0xFF6FA8FF;
        if (n.endsWith("_WIND")) return 0xFF7FE08A;
        if (n.endsWith("_METAL")) return 0xFFE4E8EE;
        if (n.endsWith("_GOLD")) return 0xFFFFCB4A;
        return s == Stat.MAGIC || s == Stat.MAGIC_CUT ? 0xFFE08CFF : 0xFFFFFFFF;
    }

    private static List<Line> lines(Font font, Player p, int width) {
        List<Line> out = new ArrayList<>();
        title(out, "life");
        text(out, "health", StatSheet.number(Math.ceil(p.getHealth() * 10) / 10) + " / " + StatSheet.number(p.getMaxHealth()));
        if (p.getAbsorptionAmount() > 0) text(out, "absorption", StatSheet.number(p.getAbsorptionAmount()));
        // 배고픔·갈증은 농작물 모드가 맡는다 (사용자 결정 2026-12-26). 최대치도 그쪽이 늘리므로 지금 값만 보인다
        text(out, "food", String.valueOf(p.getFoodData().getFoodLevel()));
        text(out, "saturation", StatSheet.number(Math.round(p.getFoodData().getSaturationLevel() * 10) / 10.0));
        if (latest == null) return out;
        String section = "";
        Stat[] all = Stat.values();
        for (int i = 0; i < all.length && i < latest.values().size(); i++) {
            float v = latest.values().get(i);
            if (all[i].optional && Math.abs(v) < 0.005f) continue;
            if (!all[i].section.equals(section)) title(out, section = all[i].section);
            out.add(new Line(Component.translatable(all[i].key()).getVisualOrderText(), StatSheet.show(all[i], v), color(all[i]), TEXT, Component.translatable(all[i].key() + ".desc")));
        }
        title(out, "climate");
        for (Component c : latest.climate()) for (FormattedCharSequence s : font.split(c, width)) out.add(new Line(s, "", 0xFFFFFFFF, TEXT, null));
        return out;
    }

    private static void title(List<Line> out, String key) {
        out.add(new Line(Component.translatable("screen.animalfolklore.stats." + key).getVisualOrderText(), "", 0xFFFFD34A, TITLE, null));
    }

    private static void text(List<Line> out, String key, String value) {
        out.add(new Line(Component.translatable("stat.animalfolklore." + key).getVisualOrderText(), value, 0xFFFFFFFF, TEXT, null));
    }

    private static void draw(GuiGraphics g, Font font, Player p, int[] b, int mouseX, int mouseY) {
        int x = b[0], y = b[1], w = b[2], h = b[3];
        g.fill(x, y, x + w, y + h, 0xFF14100C);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF8A6A36);
        g.fill(x + 2, y + 2, x + w - 2, y + h - 2, 0xF0231C18);
        g.fill(x + 2, y + 2, x + w - 2, y + HEAD, 0xFF4A3620);
        g.drawString(font, Component.translatable("screen.animalfolklore.stats"), x + 6, y + 5, 0xFFFFE9B0, false);
        boolean close = mouseX >= x + w - 14 && mouseX < x + w && mouseY >= y && mouseY < y + HEAD;
        g.drawString(font, "x", x + w - 11, y + 4, close ? 0xFFFFFFFF : 0xFFC8A870, false);

        List<Line> lines = lines(font, p, w - 16);
        int top = y + HEAD + 2, bottom = y + h - 4, view = bottom - top;
        contentHeight = 0;
        for (Line l : lines) contentHeight += l.kind() == TITLE ? ROW + 4 : ROW;
        scroll = Math.max(0, Math.min(scroll, contentHeight - view));
        int at = top - (int) scroll;
        Component help = null;
        g.enableScissor(x + 2, top, x + w - 2, bottom);
        for (Line l : lines) {
            int tall = l.kind() == TITLE ? ROW + 4 : ROW;
            if (at + tall > top && at < bottom) {
                if (l.kind() == TITLE) {
                    g.drawString(font, l.label(), x + 6, at + 4, l.color(), false);
                    g.fill(x + 6, at + 13, x + w - 9, at + 14, 0x60FFD34A);
                } else {
                    boolean over = mouseX >= x + 3 && mouseX < x + w - 6 && mouseY >= Math.max(top, at) && mouseY < Math.min(bottom, at + tall);
                    if (over && l.help() != null) {
                        g.fill(x + 3, at, x + w - 6, at + tall, 0x30FFFFFF);
                        help = l.help();
                    }
                    boolean plain = l.color() == 0xFFFFFFFF && !l.value().isEmpty();
                    g.drawString(font, l.label(), x + 6, at + 2, plain ? 0xFFCDC3B4 : l.color(), false);
                    if (!l.value().isEmpty()) g.drawString(font, l.value(), x + w - 9 - font.width(l.value()), at + 2, l.color(), false);
                }
            }
            at += tall;
        }
        g.disableScissor();
        if (contentHeight > view) {   // 스크롤 막대
            int bar = Math.max(12, view * view / contentHeight), pos = top + (int) ((view - bar) * scroll / (contentHeight - view));
            g.fill(x + w - 5, top, x + w - 3, bottom, 0x40FFFFFF);
            g.fill(x + w - 5, pos, x + w - 3, pos + bar, 0xFFC8A870);
        }
        if (help != null) g.setTooltipForNextFrame(font, font.split(help, 180), mouseX, mouseY);
    }
}
