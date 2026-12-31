package com.example.animalfolklore.gear.client;

import com.example.animalfolklore.AnimalFolklore;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** 입는 장비 → 입체 모델 표 (tools/worn_gear.py 가 만든다, 손으로 고치지 말 것). */
public final class WornGear {
    private WornGear() {}

    public static final String[] SETS = {"qilin", "azure_dragon", "black_tortoise", "vermilion", "white_tiger", "evo_guardian", "imugi_metalhide", "frozen_orichalcum", "jormungandr", "qilin_divine", "heat_scale", "bifang_flame", "ink_silk", "earth_turtle", "bristle_white_fur", "luwu_pelt", "sky_feather", "raiju_hide", "heatproof_scale", "blazing_heatproof_scale", "flowing_frost", "earth_turtle_flowing_frost", "storm_feather", "thunder_storm_feather", "bristle_fur", "luwu_bristle_fur", "dead_captain", "ghost_sailor", "nurikabe", "werewolf_pelt", "nure_onna_scale", "wendigo_antler", "ampaengi_shoes", "mermaid_scale", "odin", "dokkaebi_gamtu", "mammoth_bone_armor", "humbaba_radiant_mantle", "crimson_white_fur_coat", "amarok_claw_gloves", "light_white_tiger_belt", "black_wave_silk_cape", "garuda_golden_wings", "wyvern_scale_cape", "hel_half"};
    public static final Identifier[] TEXTURES = new Identifier[SETS.length];
    static {
        for (int i = 0; i < SETS.length; i++) TEXTURES[i] = AnimalFolklore.id("textures/entity/beast_armor/" + SETS[i] + ".png");
    }

    @SuppressWarnings("unchecked")
    static final Supplier<LayerDefinition>[] MODELS = new Supplier[] {
            (Supplier<LayerDefinition>) BeastArmorModels::qilin,
            (Supplier<LayerDefinition>) BeastArmorModels::azureDragon,
            (Supplier<LayerDefinition>) BeastArmorModels::blackTortoise,
            (Supplier<LayerDefinition>) BeastArmorModels::vermilion,
            (Supplier<LayerDefinition>) BeastArmorModels::whiteTiger,
            (Supplier<LayerDefinition>) BeastArmorModels::evoGuardian,
            (Supplier<LayerDefinition>) BeastArmorModels::imugiMetalhide,
            (Supplier<LayerDefinition>) BeastArmorModels::frozenOrichalcum,
            (Supplier<LayerDefinition>) BeastArmorModels::jormungandr,
            (Supplier<LayerDefinition>) BeastArmorModels::qilinDivine,
            (Supplier<LayerDefinition>) BeastArmorModels::heatScale,
            (Supplier<LayerDefinition>) BeastArmorModels::bifangFlame,
            (Supplier<LayerDefinition>) BeastArmorModels::inkSilk,
            (Supplier<LayerDefinition>) BeastArmorModels::earthTurtle,
            (Supplier<LayerDefinition>) BeastArmorModels::bristleWhiteFur,
            (Supplier<LayerDefinition>) BeastArmorModels::luwuPelt,
            (Supplier<LayerDefinition>) BeastArmorModels::skyFeather,
            (Supplier<LayerDefinition>) BeastArmorModels::raijuHide,
            (Supplier<LayerDefinition>) BeastArmorModels::heatproofScale,
            (Supplier<LayerDefinition>) BeastArmorModels::blazingHeatproofScale,
            (Supplier<LayerDefinition>) BeastArmorModels::flowingFrost,
            (Supplier<LayerDefinition>) BeastArmorModels::earthTurtleFlowingFrost,
            (Supplier<LayerDefinition>) BeastArmorModels::stormFeather,
            (Supplier<LayerDefinition>) BeastArmorModels::thunderStormFeather,
            (Supplier<LayerDefinition>) BeastArmorModels::bristleFur,
            (Supplier<LayerDefinition>) BeastArmorModels::luwuBristleFur,
            (Supplier<LayerDefinition>) BeastArmorModels::deadCaptain,
            (Supplier<LayerDefinition>) BeastArmorModels::ghostSailor,
            (Supplier<LayerDefinition>) BeastArmorModels::nurikabe,
            (Supplier<LayerDefinition>) BeastArmorModels::werewolfPelt,
            (Supplier<LayerDefinition>) BeastArmorModels::nureOnnaScale,
            (Supplier<LayerDefinition>) BeastArmorModels::wendigoAntler,
            (Supplier<LayerDefinition>) BeastArmorModels::ampaengiShoes,
            (Supplier<LayerDefinition>) BeastArmorModels::mermaidScale,
            (Supplier<LayerDefinition>) BeastArmorModels::odin,
            (Supplier<LayerDefinition>) BeastArmorModels::dokkaebiGamtu,
            (Supplier<LayerDefinition>) BeastArmorModels::mammothBoneArmor,
            (Supplier<LayerDefinition>) BeastArmorModels::humbabaRadiantMantle,
            (Supplier<LayerDefinition>) BeastArmorModels::crimsonWhiteFurCoat,
            (Supplier<LayerDefinition>) BeastArmorModels::amarokClawGloves,
            (Supplier<LayerDefinition>) BeastArmorModels::lightWhiteTigerBelt,
            (Supplier<LayerDefinition>) BeastArmorModels::blackWaveSilkCape,
            (Supplier<LayerDefinition>) BeastArmorModels::garudaGoldenWings,
            (Supplier<LayerDefinition>) BeastArmorModels::wyvernScaleCape,
            (Supplier<LayerDefinition>) BeastArmorModels::helHalf,
    };

    private static final String[][] ITEMS = {
            {"qilin_guard_helmet", "qilin_guard_chestplate", "qilin_guard_leggings", "qilin_guard_boots"},
            {"azure_dragon_guard_helmet", "azure_dragon_guard_chestplate", "azure_dragon_guard_leggings", "azure_dragon_guard_boots"},
            {"black_tortoise_guard_helmet", "black_tortoise_guard_chestplate", "black_tortoise_guard_leggings", "black_tortoise_guard_boots"},
            {"vermilion_guard_helmet", "vermilion_guard_chestplate", "vermilion_guard_leggings", "vermilion_guard_boots"},
            {"white_tiger_guard_helmet", "white_tiger_guard_chestplate", "white_tiger_guard_leggings", "white_tiger_guard_boots"},
            {"black_tortoise_helmet", "vermilion_chestplate", "vermilion_winged_chestplate", "azure_dragon_leggings", "white_tiger_boots"},
            {"imugi_helmet", "imugi_chestplate", "imugi_leggings", "imugi_boots"},
            {"frozen_orichalcum_helmet", "frozen_orichalcum_chestplate", "frozen_orichalcum_leggings", "frozen_orichalcum_boots"},
            {"jormungandr_helmet", "jormungandr_chestplate", "jormungandr_leggings", "jormungandr_boots"},
            {"qilin_helmet", "qilin_chestplate", "qilin_leggings", "qilin_boots", "qilin_winged_chestplate"},
            {"heat_scale_helmet", "heat_scale_chestplate", "heat_scale_leggings", "heat_scale_boots"},
            {"bifang_flame_helmet", "bifang_flame_chestplate", "bifang_flame_leggings", "bifang_flame_boots"},
            {"ink_silk_helmet", "ink_silk_chestplate", "ink_silk_leggings", "ink_silk_boots"},
            {"earth_turtle_helmet", "earth_turtle_chestplate", "earth_turtle_leggings", "earth_turtle_boots"},
            {"bristle_white_fur_helmet", "bristle_white_fur_chestplate", "bristle_white_fur_leggings", "bristle_white_fur_boots"},
            {"luwu_pelt_helmet", "luwu_pelt_chestplate", "luwu_pelt_leggings", "luwu_pelt_boots"},
            {"sky_feather_helmet", "sky_feather_chestplate", "sky_feather_leggings", "sky_feather_boots"},
            {"raiju_hide_helmet", "raiju_hide_chestplate", "raiju_hide_leggings", "raiju_hide_boots"},
            {"heatproof_scale_chestplate"},
            {"blazing_heatproof_scale_chestplate"},
            {"flowing_frost_helmet"},
            {"earth_turtle_flowing_frost_helmet"},
            {"storm_feather_leggings"},
            {"thunder_storm_feather_leggings"},
            {"bristle_fur_boots"},
            {"luwu_bristle_fur_boots"},
            {"dead_captain_hat", "dead_captain_coat", "dead_captain_trousers", "dead_captain_boots"},
            {"ghost_sailor_cap", "ghost_sailor_shirt", "ghost_sailor_trousers", "ghost_sailor_boots"},
            {"nurikabe_helmet"},
            {"werewolf_pelt_helmet", "werewolf_pelt_chestplate", "werewolf_pelt_leggings", "werewolf_pelt_boots"},
            {"nure_onna_scale_helmet", "nure_onna_scale_chestplate"},
            {"wendigo_antler_helmet"},
            {"ampaengi_odd_shoes"},
            {"mermaid_scale_leggings"},
            {"odin_helm", "odin_cloak"},
            {"dokkaebi_gamtu"},
            {},
            {},
            {},
            {},
            {},
            {},
            {},
            {},
            {"hel_half_helmet"},
    };

    /** 장신구 겉옷 (장비 칸 아이템 없음). */
    static boolean isAccessory(int set) {
        return ITEMS[set].length == 0;
    }

    private static Map<Item, Integer> map;

    /** 이 아이템을 그리는 모델 번호, 없으면 -1. */
    public static int of(ItemStack stack) {
        if (stack.isEmpty()) return -1;
        if (map == null) {
            Map<Item, Integer> m = new IdentityHashMap<>();
            for (int s = 0; s < ITEMS.length; s++) for (String id : ITEMS[s]) m.put(BuiltInRegistries.ITEM.getValue(AnimalFolklore.id(id)), s);
            map = m;
        }
        return map.getOrDefault(stack.getItem(), -1);
    }
}
