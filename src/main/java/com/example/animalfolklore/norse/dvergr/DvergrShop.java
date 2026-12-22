package com.example.animalfolklore.norse.dvergr;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.norse.DvergrEntity;
import com.example.animalfolklore.registry.CreativeTabSort;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

/**
 * 드베르그의 거래창 (바닐라 상자 화면을 그대로 쓰므로 클라이언트 코드가 없다). 재고는 끝이 없다.
 * <ul>
 *   <li>금속 교환 (사용자 결정): 오리할콘 = 철 64 + 금 32 + 다이아 8 + 네더 석영 64, 아다만타이트 = 구리 128 + 금 32 + 다이아 8 + 청금석 64.</li>
 *   <li>제작 의뢰: 철·금·구리·다이아 장비와 이 모드의 장비 전부. 재료는 그 장비의 제작법(제작대·대장장이 작업대) 그대로이고,
 *       저주를 뺀 모든 마법 가운데 그 장비에 맞는 것이 30레벨 수준으로 붙어 나온다. 마법이 붙은 물건은 재료로 받지 않는다(날려 먹지 않게).</li>
 * </ul>
 */
public final class DvergrShop {
    private DvergrShop() {}

    public static final int POWER = 30;

    public record Cost(Item item, int n) {}

    public static List<Cost> orichalcumCost() {
        return List.of(new Cost(Items.IRON_INGOT, 64), new Cost(Items.GOLD_INGOT, 32), new Cost(Items.DIAMOND, 8), new Cost(Items.QUARTZ, 64));
    }

    public static List<Cost> adamantiteCost() {
        return List.of(new Cost(Items.COPPER_INGOT, 128), new Cost(Items.GOLD_INGOT, 32), new Cost(Items.DIAMOND, 8), new Cost(Items.LAPIS_LAZULI, 64));
    }

    public enum Tab { IRON, GOLD, COPPER, DIAMOND, FOLKLORE }

    /** 만들어 주는 장비 하나: 결과와 재료 (재료는 한 칸에 하나씩). */
    public record Order(ItemStack result, List<Ingredient> needs, Tab tab) {}

    public static void open(ServerPlayer p, DvergrEntity smith) {
        p.openMenu(new SimpleMenuProvider((id, inv, pl) -> new Menu(id, inv, smith), Component.translatable("menu.animalfolklore.dvergr")));
    }

    // ---------------------------------------------------------------- 금속 교환
    private static int have(Player p, Item item) {
        int n = 0;
        Inventory inv = p.getInventory();
        for (int i = 0; i < 36; i++) if (inv.getItem(i).is(item)) n += inv.getItem(i).getCount();
        return n;
    }

    public static boolean exchange(ServerPlayer p, Item give, List<Cost> cost) {
        if (!p.isCreative()) {
            for (Cost c : cost) if (have(p, c.item) < c.n) return false;
            Inventory inv = p.getInventory();
            for (Cost c : cost) {
                int left = c.n;
                for (int i = 0; i < 36 && left > 0; i++) {
                    ItemStack s = inv.getItem(i);
                    if (!s.is(c.item)) continue;
                    int k = Math.min(left, s.getCount());
                    s.shrink(k);
                    left -= k;
                }
            }
        }
        p.getInventory().placeItemBackInInventory(new ItemStack(give));
        return true;
    }

    // ---------------------------------------------------------------- 장비 목록
    private static Tab tab(Identifier id) {
        if (id.getNamespace().equals(AnimalFolklore.MODID)) return Tab.FOLKLORE;
        if (!id.getNamespace().equals("minecraft")) return null;
        String s = id.getPath();
        return s.startsWith("iron_") ? Tab.IRON : s.startsWith("golden_") ? Tab.GOLD : s.startsWith("copper_") ? Tab.COPPER : s.startsWith("diamond_") ? Tab.DIAMOND : null;
    }

    private static List<Holder<Enchantment>> fitting(ServerLevel level, ItemStack s) {
        List<Holder<Enchantment>> out = new ArrayList<>();
        level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).listElements()
                .filter(h -> !h.is(EnchantmentTags.CURSE) && s.supportsEnchantment(h)).forEach(out::add);
        return out;
    }

    public static List<Order> catalogue(ServerLevel level) {
        Map<Item, Order> out = new LinkedHashMap<>();
        var ctx = SlotDisplayContext.fromLevel(level);
        for (RecipeHolder<?> h : level.recipeAccess().getRecipes()) {
            Recipe<?> r = h.value();
            if (!(r instanceof ShapedRecipe || r instanceof ShapelessRecipe || r instanceof SmithingTransformRecipe) || r.display().isEmpty()) continue;
            ItemStack result = r.display().getFirst().result().resolveForFirstStack(ctx).copy();
            if (result.isEmpty() || result.getCount() != 1) continue;
            Tab tab = tab(BuiltInRegistries.ITEM.getKey(result.getItem()));
            if (tab == null || !CreativeTabSort.isGear(result) || result.is(Items.SHEARS)) continue;
            List<Ingredient> needs = List.copyOf(r.placementInfo().ingredients());
            if (needs.isEmpty() || fitting(level, result).isEmpty()) continue;
            result = new ItemStack(result.getItem());
            Order old = out.get(result.getItem());
            if (old == null || needs.size() < old.needs.size()) out.put(result.getItem(), new Order(result, needs, tab));
        }
        List<Order> list = new ArrayList<>(out.values());
        list.sort(Comparator.comparingInt((Order o) -> o.tab.ordinal()).thenComparingInt(o -> BuiltInRegistries.ITEM.getId(o.result.getItem())));
        return list;
    }

    /** 재료마다 가방의 어느 칸에서 뺄지. 모자라면 null. 마법이 붙은 물건은 쓰지 않는다. */
    private static int[] pick(Player p, List<Ingredient> needs) {
        Inventory inv = p.getInventory();
        int[] used = new int[36], out = new int[needs.size()];
        for (int k = 0; k < needs.size(); k++) {
            out[k] = -1;
            for (int i = 0; i < 36 && out[k] < 0; i++) {
                ItemStack s = inv.getItem(i);
                if (s.isEmpty() || used[i] >= s.getCount() || s.isEnchanted() || !needs.get(k).test(s)) continue;
                out[k] = i;
                used[i]++;
            }
            if (out[k] < 0) return null;
        }
        return out;
    }

    public static boolean forge(ServerPlayer p, Order o) {
        ServerLevel level = (ServerLevel) p.level();
        if (!p.isCreative()) {
            int[] from = pick(p, o.needs);
            if (from == null) return false;
            for (int i : from) p.getInventory().getItem(i).shrink(1);
        }
        p.getInventory().placeItemBackInInventory(enchant(level, o.result.copy(), p.getRandom()));
        return true;
    }

    /** 30레벨 마법부여대 수준. 부여 수치가 없는 장비는 맞는 마법 가운데 1~3개를 직접 고른다. */
    public static ItemStack enchant(ServerLevel level, ItemStack s, RandomSource rnd) {
        List<Holder<Enchantment>> all = fitting(level, s);
        ItemStack out = EnchantmentHelper.enchantItem(rnd, s, POWER, all.stream());
        if (out.isEnchanted()) return out;
        int n = 1 + rnd.nextInt(3);
        List<Holder<Enchantment>> got = new ArrayList<>();
        while (!all.isEmpty() && got.size() < n) {
            Holder<Enchantment> e = all.remove(rnd.nextInt(all.size()));
            if (!EnchantmentHelper.isEnchantmentCompatible(got, e)) continue;
            got.add(e);
            int max = e.value().getMaxLevel();
            out.enchant(e, Math.max(1, max - rnd.nextInt(2)));
        }
        return out;
    }

    // ---------------------------------------------------------------- 화면
    private static MutableComponent line(Component name, int need, int have) {
        return Component.literal("• ").append(name).append(" ×" + need + " ").append(Component.translatable("menu.animalfolklore.dvergr.have", have))
                .withStyle(st -> st.withItalic(false).withColor(have >= need ? ChatFormatting.GREEN : ChatFormatting.RED));
    }

    private static Component text(String key, ChatFormatting c) {
        return Component.translatable("menu.animalfolklore.dvergr." + key).withStyle(st -> st.withItalic(false).withColor(c));
    }

    private static ItemStack icon(Item item, Component name, List<Component> lore) {
        ItemStack s = new ItemStack(item);
        if (name != null) s.set(DataComponents.CUSTOM_NAME, name);
        s.set(DataComponents.LORE, new ItemLore(lore));
        return s;
    }

    static class Menu extends ChestMenu {
        private static final int PAGE = 45;
        private final SimpleContainer view;
        private final DvergrEntity smith;
        private final Player player;
        private List<Order> all = List.of();
        private Tab tab;                                                      // null = 첫 화면
        private int page;

        Menu(int id, Inventory inv, DvergrEntity smith) {
            this(id, inv, new SimpleContainer(54), smith);
        }

        private Menu(int id, Inventory inv, SimpleContainer view, DvergrEntity smith) {
            super(MenuType.GENERIC_9x6, id, inv, view, 6);
            this.view = view;
            this.smith = smith;
            this.player = inv.player;
            if (inv.player.level() instanceof ServerLevel level) this.all = catalogue(level);
            this.draw();
        }

        private List<Order> list() {
            return this.all.stream().filter(o -> o.tab == this.tab).toList();
        }

        private void draw() {
            this.view.clearContent();
            if (this.tab == null) {
                this.view.setItem(20, this.metal(DvergrRegistry.ORICHALCUM.get(), orichalcumCost()));
                this.view.setItem(24, this.metal(DvergrRegistry.ADAMANTITE.get(), adamantiteCost()));
                this.view.setItem(22, icon(Items.ANVIL, text("order", ChatFormatting.GOLD), List.of(text("order.0", ChatFormatting.GRAY), text("order.1", ChatFormatting.GRAY), text("order.2", ChatFormatting.GRAY))));
                return;
            }
            List<Order> list = this.list();
            for (int i = 0; i < PAGE && this.page * PAGE + i < list.size(); i++) this.view.setItem(i, this.gear(list.get(this.page * PAGE + i)));
            this.view.setItem(45, icon(Items.OAK_DOOR, text("back", ChatFormatting.WHITE), List.of()));
            Item[] tabs = {Items.IRON_INGOT, Items.GOLD_INGOT, Items.COPPER_INGOT, Items.DIAMOND, DvergrRegistry.ORICHALCUM.get()};
            for (Tab t : Tab.values()) this.view.setItem(46 + t.ordinal(), icon(tabs[t.ordinal()], text("tab." + t.name().toLowerCase(java.util.Locale.ROOT), t == this.tab ? ChatFormatting.YELLOW : ChatFormatting.WHITE), List.of()));
            if (this.page > 0) this.view.setItem(52, icon(Items.ARROW, text("prev", ChatFormatting.WHITE), List.of()));
            if ((this.page + 1) * PAGE < list.size()) this.view.setItem(53, icon(Items.SPECTRAL_ARROW, text("next", ChatFormatting.WHITE), List.of()));
        }

        private ItemStack metal(Item item, List<Cost> cost) {
            List<Component> lore = new ArrayList<>();
            lore.add(text("cost", ChatFormatting.GRAY));
            for (Cost c : cost) lore.add(line(new ItemStack(c.item).getHoverName(), c.n, have(this.player, c.item)));
            return icon(item, null, lore);
        }

        private ItemStack gear(Order o) {
            Map<String, int[]> need = new LinkedHashMap<>();                  // 같은 재료끼리 묶는다
            Map<String, Component> names = new LinkedHashMap<>();
            for (Ingredient ing : o.needs) {
                ItemStack first = ing.items().findFirst().map(ItemStack::new).orElse(ItemStack.EMPTY);
                String key = BuiltInRegistries.ITEM.getKey(first.getItem()).toString();
                names.putIfAbsent(key, first.getHoverName());
                int[] n = need.computeIfAbsent(key, k -> {
                    int have = 0;
                    for (int i = 0; i < 36; i++) {
                        ItemStack s = this.player.getInventory().getItem(i);
                        if (!s.isEmpty() && !s.isEnchanted() && ing.test(s)) have += s.getCount();
                    }
                    return new int[]{0, have};
                });
                n[0]++;
            }
            List<Component> lore = new ArrayList<>();
            lore.add(text("cost", ChatFormatting.GRAY));
            need.forEach((k, n) -> lore.add(line(names.get(k), n[0], n[1])));
            lore.add(text("random", ChatFormatting.LIGHT_PURPLE));
            ItemStack s = o.result.copy();
            s.set(DataComponents.LORE, new ItemLore(lore));
            return s;
        }

        @Override
        public boolean stillValid(Player p) {
            return this.smith.isAlive() && this.smith.distanceToSqr(p) < 64.0 && this.smith.getTarget() != p;
        }

        @Override
        public ItemStack quickMoveStack(Player p, int slot) {
            return ItemStack.EMPTY;
        }

        @Override
        public void clicked(int slot, int button, ClickType type, Player p) {
            if (p instanceof ServerPlayer sp && slot >= 0 && slot < 54 && (type == ClickType.PICKUP || type == ClickType.QUICK_MOVE) && this.stillValid(p)) this.press(slot, sp);
            this.sendAllDataToRemote();                                       // 진열품은 집을 수 없다: 화면을 서버 것으로 되돌린다
        }

        private void press(int slot, ServerPlayer p) {
            if (this.tab == null) {
                if (slot == 20) this.done(p, exchange(p, DvergrRegistry.ORICHALCUM.get(), orichalcumCost()));
                else if (slot == 24) this.done(p, exchange(p, DvergrRegistry.ADAMANTITE.get(), adamantiteCost()));
                else if (slot == 22) this.go(Tab.IRON, 0);
                return;
            }
            List<Order> list = this.list();
            int i = this.page * PAGE + slot;
            if (slot < PAGE) {
                if (i < list.size()) this.done(p, forge(p, list.get(i)));
            } else if (slot == 45) this.go(null, 0);
            else if (slot < 46 + Tab.values().length) this.go(Tab.values()[slot - 46], 0);
            else if (slot == 52 && this.page > 0) this.go(this.tab, this.page - 1);
            else if (slot == 53 && (this.page + 1) * PAGE < list.size()) this.go(this.tab, this.page + 1);
        }

        private void go(Tab t, int page) {
            this.tab = t;
            this.page = page;
            this.draw();
        }

        private void done(ServerPlayer p, boolean ok) {
            if (ok) this.smith.hammer();
            else p.displayClientMessage(Component.translatable("message.animalfolklore.dvergr.short").withStyle(ChatFormatting.GRAY), true);
            this.draw();
        }
    }
}
