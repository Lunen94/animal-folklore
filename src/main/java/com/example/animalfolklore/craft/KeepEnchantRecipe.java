package com.example.animalfolklore.craft;

import com.example.animalfolklore.AnimalFolklore;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 장비를 재료로 쓰는 작업대 조합: 모양은 보통 조합과 같고, 재료 장비의 마법부여와 붙인 이름이 완성품으로 옮겨 간다
 * (사용자 지적 2026-12-26: 비늘 방패로 독 비늘 방패를 만들면 마법부여가 사라진다). 여러 개면 마법부여마다 높은 단계를 남긴다.
 * 조합법 파일의 type 은 tools/repair_data.py 가 바꾼다.
 */
public class KeepEnchantRecipe extends ShapedRecipe {
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, AnimalFolklore.MODID);
    public static final DeferredHolder<RecipeSerializer<?>, Serializer> SERIALIZER = SERIALIZERS.register("crafting_keep_enchantments", Serializer::new);

    private final ShapedRecipePattern shape;
    private final ItemStack made;

    public KeepEnchantRecipe(String group, CraftingBookCategory category, ShapedRecipePattern shape, ItemStack made, boolean notify) {
        super(group, category, shape, made, notify);
        this.shape = shape;
        this.made = made;
    }

    public static void init(IEventBus modBus) {
        SERIALIZERS.register(modBus);
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        ItemStack out = super.assemble(input, registries);
        carry(out, input.items());
        return out;
    }

    /** 재료들의 마법부여·이름·수리 비용을 완성품에 옮긴다. 마법부여마다 높은 단계를 남기고, 붙을 수 없거나 함께 붙지 않는 것은 뺀다. */
    public static void carry(ItemStack out, List<ItemStack> sources) {
        ItemEnchantments.Mutable all = new ItemEnchantments.Mutable(out.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY));
        int cost = out.getOrDefault(DataComponents.REPAIR_COST, 0);
        for (ItemStack s : sources) {
            if (s.isEmpty()) continue;
            if (s.has(DataComponents.CUSTOM_NAME) && !out.has(DataComponents.CUSTOM_NAME)) out.set(DataComponents.CUSTOM_NAME, s.get(DataComponents.CUSTOM_NAME));
            cost = Math.max(cost, s.getOrDefault(DataComponents.REPAIR_COST, 0));
            for (var e : s.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY).entrySet()) {
                if (!out.supportsEnchantment(e.getKey())) continue;
                if (all.getLevel(e.getKey()) == 0 && !EnchantmentHelper.isEnchantmentCompatible(all.keySet(), e.getKey())) continue;
                all.upgrade(e.getKey(), e.getIntValue());
            }
        }
        ItemEnchantments kept = all.toImmutable();
        if (!kept.isEmpty()) out.set(DataComponents.ENCHANTMENTS, kept);
        if (cost > 0) out.set(DataComponents.REPAIR_COST, cost);
    }

    @Override
    public RecipeSerializer<? extends ShapedRecipe> getSerializer() {
        return SERIALIZER.get();
    }

    public static class Serializer implements RecipeSerializer<KeepEnchantRecipe> {
        private static final MapCodec<KeepEnchantRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Codec.STRING.optionalFieldOf("group", "").forGetter(KeepEnchantRecipe::group),
                CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.MISC).forGetter(KeepEnchantRecipe::category),
                ShapedRecipePattern.MAP_CODEC.forGetter(r -> r.shape),
                ItemStack.STRICT_CODEC.fieldOf("result").forGetter(r -> r.made),
                Codec.BOOL.optionalFieldOf("show_notification", true).forGetter(KeepEnchantRecipe::showNotification)).apply(i, KeepEnchantRecipe::new));
        private static final StreamCodec<RegistryFriendlyByteBuf, KeepEnchantRecipe> STREAM = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, KeepEnchantRecipe::group, CraftingBookCategory.STREAM_CODEC, KeepEnchantRecipe::category,
                ShapedRecipePattern.STREAM_CODEC, r -> r.shape, ItemStack.STREAM_CODEC, r -> r.made, ByteBufCodecs.BOOL, KeepEnchantRecipe::showNotification, KeepEnchantRecipe::new);

        @Override
        public MapCodec<KeepEnchantRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, KeepEnchantRecipe> streamCodec() {
            return STREAM;
        }
    }

    // ---- 개발용 (CI 서버 시험) ----
    private static ItemStack item(String id) {
        return net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse(id)).getDefaultInstance();
    }

    @SafeVarargs
    private static ItemStack with(ServerLevel level, String id, java.util.Map.Entry<net.minecraft.resources.ResourceKey<net.minecraft.world.item.enchantment.Enchantment>, Integer>... es) {
        ItemStack s = item(id);
        for (var e : es) s.enchant(level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(e.getKey()), e.getValue());
        return s;
    }

    private static void craft(ServerLevel level, String what, ItemStack... grid) {
        CraftingInput in = CraftingInput.of(3, 3, List.of(grid));
        var r = level.recipeAccess().getRecipeFor(RecipeType.CRAFTING, in, level);
        if (r.isEmpty()) {
            System.out.println("SMOKE keep " + what + " NO RECIPE");
            return;
        }
        ItemStack out = r.get().value().assemble(in, level.registryAccess());
        StringBuilder b = new StringBuilder("SMOKE keep " + what + " -> " + out.getItem() + " \"" + out.getHoverName().getString() + "\"");
        for (var e : out.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY).entrySet()) b.append(' ').append(e.getKey().getKey().identifier().getPath()).append(e.getIntValue());
        System.out.println(b);
    }

    private static void forge(ServerLevel level, String what, ItemStack base, ItemStack addition) {
        var in = new net.minecraft.world.item.crafting.SmithingRecipeInput(ItemStack.EMPTY, base, addition);
        var r = level.recipeAccess().getRecipeFor(RecipeType.SMITHING, in, level);
        if (r.isEmpty()) {
            System.out.println("SMOKE forge " + what + " NO RECIPE");
            return;
        }
        ItemStack out = r.get().value().assemble(in, level.registryAccess());
        StringBuilder b = new StringBuilder("SMOKE forge " + what + " -> " + out.getItem() + " damage " + out.getDamageValue());
        for (var e : out.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY).entrySet()) b.append(' ').append(e.getKey().getKey().identifier().getPath()).append(e.getIntValue());
        System.out.println(b);
    }

    public static void selfTest(ServerLevel level) {
        var protection = net.minecraft.world.item.enchantment.Enchantments.PROTECTION;
        ItemStack red = with(level, "animalfolklore:vermilion_chestplate", java.util.Map.entry(protection, 4), java.util.Map.entry(net.minecraft.world.item.enchantment.Enchantments.UNBREAKING, 1));
        ItemStack wings = with(level, "animalfolklore:phoenix_wings", java.util.Map.entry(net.minecraft.world.item.enchantment.Enchantments.UNBREAKING, 3), java.util.Map.entry(net.minecraft.world.item.enchantment.Enchantments.MENDING, 1));
        forge(level, "winged vermilion (protection4 unbreaking1 + unbreaking3 mending1)", red, wings);
        forge(level, "winged vermilion plain", item("animalfolklore:vermilion_chestplate"), item("animalfolklore:phoenix_wings"));
        forge(level, "winged qilin (protection4)", with(level, "animalfolklore:vermilion_winged_chestplate", java.util.Map.entry(protection, 4)), item("animalfolklore:qilin_soul"));
        ItemStack sc = item("animalfolklore:sail_cloth"), rs = item("animalfolklore:red_sail_cloth"), fence = item("minecraft:oak_fence");
        craft(level, "galleon with heart of the sea", sc, fence, sc, rs, item("animalfolklore:sailboat_capsule"), item("minecraft:heart_of_the_sea"), item("animalfolklore:ship_bow"), item("animalfolklore:ship_cabin"), item("animalfolklore:ship_stern"));
        var unbreaking = net.minecraft.world.item.enchantment.Enchantments.UNBREAKING;
        var mending = net.minecraft.world.item.enchantment.Enchantments.MENDING;
        var sharp = net.minecraft.world.item.enchantment.Enchantments.SHARPNESS;
        String a = "animalfolklore:";
        ItemStack o = ItemStack.EMPTY, w = item(a + "wyvern_scale"), n = item(a + "nue_snake_scale"), f = item(a + "phoenix_feather"), c = item(a + "jiangshi_claw");
        ItemStack first = with(level, a + "scale_shield", java.util.Map.entry(unbreaking, 2));
        first.set(DataComponents.CUSTOM_NAME, net.minecraft.network.chat.Component.literal("my shield"));
        craft(level, "venom shield (unbreaking2 named + unbreaking3 mending1)", w, first, w, n, with(level, a + "scale_shield", java.util.Map.entry(unbreaking, 3), java.util.Map.entry(mending, 1)), n, o, n, o);
        craft(level, "venom shield plain", w, item(a + "scale_shield"), w, n, item(a + "scale_shield"), n, o, n, o);
        craft(level, "phoenix wings (elytra unbreaking3 mending1)", f, f, f, f, with(level, "minecraft:elytra", java.util.Map.entry(unbreaking, 3), java.util.Map.entry(mending, 1)), f, f, f, f);
        craft(level, "claw blade (iron sword sharpness4)", o, c, o, o, c, o, o, with(level, "minecraft:iron_sword", java.util.Map.entry(sharp, 4)), o);
        int kinds = 0;
        for (var r : level.recipeAccess().getRecipes()) if (r.value() instanceof KeepEnchantRecipe) kinds++;
        System.out.println("SMOKE keep recipes loaded " + kinds);
    }
}
