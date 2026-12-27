package com.example.animalfolklore.gear.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import org.jspecify.annotations.Nullable;

/**
 * 인벤토리에서 제작법 책이 열렸을 때의 자리. 바닐라는 책을 인벤토리 바로 왼쪽에 붙이는데, 거기는 Curios 칸과 능력치 창이 쓰는 자리다.
 * 왼쪽부터 [능력치 창][책 갈피][책][Curios][인벤토리] 로 세우고 묶음을 화면 가운데에 둔다. 책의 자리는 RecipeBookLayoutMixin 이 여기서 가져간다.
 *
 * @param book  책의 왼쪽 끝
 * @param left  인벤토리의 왼쪽 끝
 * @param stats 능력치 창의 왼쪽 끝
 * @param wide  능력치 창의 너비 (0 = 자리가 없어 숨는다)
 */
public record BookLayout(int book, int left, int stats, int wide) {
    private static final int TABS = 32, BOOK = 147, INVENTORY = 176;
    /** 물약 효과 표시가 인벤토리 오른쪽에 쓰는 자리. */
    private static final int EFFECTS = 34;

    /** 이보다 좁으면 바닐라가 책을 인벤토리 위에 덮어 그린다. */
    public static boolean narrow(int width) {
        return width < 379;
    }

    public static boolean bookOpen(Screen s) {
        return s instanceof AbstractRecipeBookScreen<?> r && r.recipeBookComponent.isVisible();
    }

    /** 지금 화면의 자리. 바닐라 그대로 두면 되는 때(Curios 도 능력치 창도 없음)와 다른 화면에서는 null. */
    public static @Nullable BookLayout current(int width) {
        Screen s = Minecraft.getInstance().screen;
        if (s == null || !StatPanel.fits(s) || narrow(width)) return null;
        return of(width, StatPanel.curios((AbstractContainerScreen<?>) s), StatPanel.isOpen());
    }

    static @Nullable BookLayout of(int width, int curios, boolean open) {
        int base = TABS + BOOK + 2 + curios + INVENTORY;
        int wide = open ? Math.min(StatPanel.MAX_WIDTH, width - base - 8) : 0;
        if (wide < StatPanel.MIN_WIDTH) wide = 0;
        if (wide == 0 && curios == 0) return null;
        int total = base + (wide == 0 ? 0 : wide + 4), room = width - total;
        int start = Math.max(Math.min(0, room), Math.min(room / 2, room - EFFECTS));
        if (wide > 0) start = Math.max(2, start);
        int book = start + (wide == 0 ? 0 : wide + 4) + TABS;
        return new BookLayout(book, book + BOOK + 2 + curios, start, wide);
    }
}
