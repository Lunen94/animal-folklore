package com.example.animalfolklore.compat.jei;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.registry.ModItems;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.ItemLike;

/**
 * JEI 연동 (JEI가 설치돼 있을 때만 불린다): 조합으로 얻을 수 없는 아이템의 얻는 법과
 * 특별한 쓰임새를 아이템 설명 탭에 보여 준다. 조합법 자체는 JEI가 알아서 보여 준다.
 * 문구는 lang 파일의 jei.animalfolklore.info.(아이템).(줄 번호).
 */
@JeiPlugin
public class AnimalFolkloreJeiPlugin implements IModPlugin {
    private static final Identifier UID = AnimalFolklore.id("jei_plugin");

    @Override
    public Identifier getPluginUid() {
        return UID;
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        // 몹 (생성 알)
        info(registration, ModItems.HAETAE_SPAWN_EGG.get(), "haetae_spawn_egg", 4);
        info(registration, ModItems.CHUPACABRA_SPAWN_EGG.get(), "chupacabra_spawn_egg", 3);
        info(registration, ModItems.JIANGSHI_SPAWN_EGG.get(), "jiangshi_spawn_egg", 4);
        info(registration, ModItems.PHOENIX_SPAWN_EGG.get(), "phoenix_spawn_egg", 3);
        info(registration, ModItems.REDCAP_SPAWN_EGG.get(), "redcap_spawn_egg", 3);
        info(registration, ModItems.REDCAP_BOOTS.get(), "redcap_boots", 2);
        info(registration, ModItems.DOKKAEBI_FIRE_SPAWN_EGG.get(), "dokkaebi_fire_spawn_egg", 3);
        info(registration, ModItems.KAPPA_SPAWN_EGG.get(), "kappa_spawn_egg", 3);
        info(registration, ModItems.EODUKSHINI_SPAWN_EGG.get(), "eodukshini_spawn_egg", 3);
        info(registration, ModItems.JACKALOPE_SPAWN_EGG.get(), "jackalope_spawn_egg", 3);
        info(registration, ModItems.BLUE_EMBER.get(), "blue_ember", 2);
        info(registration, ModItems.SHADOW_FRAGMENT.get(), "shadow_fragment", 2);
        info(registration, ModItems.JACKALOPE_ANTLER.get(), "jackalope_antler", 2);
        info(registration, ModItems.FIRE_RAT_SPAWN_EGG.get(), "fire_rat_spawn_egg", 3);
        info(registration, ModItems.JANGSANBEOM_SPAWN_EGG.get(), "jangsanbeom_spawn_egg", 3);
        info(registration, ModItems.JANGSANBEOM_FUR.get(), "jangsanbeom_fur", 2);
        info(registration, ModItems.BLACK_TORTOISE_SPAWN_EGG.get(), "black_tortoise_spawn_egg", 4);
        info(registration, ModItems.WHITE_TIGER_SPAWN_EGG.get(), "white_tiger_spawn_egg", 4);
        info(registration, ModItems.AZURE_DRAGON_SPAWN_EGG.get(), "azure_dragon_spawn_egg", 4);
        info(registration, ModItems.AZURE_DRAGON_ALTAR.get(), "azure_dragon_altar", 2);
        info(registration, ModItems.AZURE_DRAGON_OFFERING.get(), "azure_dragon_offering", 2);
        info(registration, ModItems.AZURE_DRAGON_SPIRIT.get(), "azure_dragon_spirit", 1);
        info(registration, ModItems.AZURE_DRAGON_SCALE.get(), "azure_dragon_scale", 1);
        info(registration, ModItems.WHITE_TIGER_ALTAR.get(), "white_tiger_altar", 2);
        info(registration, ModItems.WHITE_TIGER_OFFERING.get(), "white_tiger_offering", 2);
        info(registration, ModItems.WHITE_TIGER_SPIRIT.get(), "white_tiger_spirit", 1);
        info(registration, ModItems.WHITE_TIGER_CLAW.get(), "white_tiger_claw", 1);
        info(registration, ModItems.BLACK_TORTOISE_ALTAR.get(), "black_tortoise_altar", 2);
        info(registration, ModItems.BLACK_TORTOISE_OFFERING.get(), "black_tortoise_offering", 2);
        info(registration, ModItems.BLACK_TORTOISE_SPIRIT.get(), "black_tortoise_spirit", 1);
        info(registration, ModItems.BLACK_TORTOISE_SHELL.get(), "black_tortoise_shell", 1);
        info(registration, ModItems.SALAMANDER_SPAWN_EGG.get(), "salamander_spawn_egg", 3);
        info(registration, ModItems.FIRE_RAT_FUR.get(), "fire_rat_fur", 2);
        info(registration, ModItems.SALAMANDER_SCALE.get(), "salamander_scale", 2);
        info(registration, ModItems.KAPPA_DISH.get(), "kappa_dish", 2);
        info(registration, ModItems.SHADOW_CLOAK.get(), "shadow_cloak", 2);
        info(registration, ModItems.LUCKY_ANTLER_CHARM.get(), "lucky_antler_charm", 2);
        info(registration, ModItems.BULGASARI_SPAWN_EGG.get(), "bulgasari_spawn_egg", 4);
        info(registration, ModItems.IRON_BRISTLE.get(), "iron_bristle", 2);
        info(registration, ModItems.BRISTLE_MACE.get(), "bristle_mace", 2);
        info(registration, ModItems.HEATPROOF_SCALE_HELMET.get(), "heatproof_scale_armor", 3);
        info(registration, ModItems.HEATPROOF_SCALE_CHESTPLATE.get(), "heatproof_scale_armor", 3);
        info(registration, ModItems.HEATPROOF_SCALE_LEGGINGS.get(), "heatproof_scale_armor", 3);
        info(registration, ModItems.HEATPROOF_SCALE_BOOTS.get(), "heatproof_scale_armor", 3);
        info(registration, ModItems.BRISTLE_FUR_HELMET.get(), "bristle_fur_armor", 3);
        info(registration, ModItems.BRISTLE_FUR_CHESTPLATE.get(), "bristle_fur_armor", 3);
        info(registration, ModItems.BRISTLE_FUR_LEGGINGS.get(), "bristle_fur_armor", 3);
        info(registration, ModItems.BRISTLE_FUR_BOOTS.get(), "bristle_fur_armor", 3);
        info(registration, ModItems.DRAUGR_SPAWN_EGG.get(), "draugr_spawn_egg", 3);
        info(registration, ModItems.WATER_GHOST_SPAWN_EGG.get(), "water_ghost_spawn_egg", 3);
        info(registration, ModItems.FROZEN_ARMOR_SHARD.get(), "frozen_armor_shard", 1);
        info(registration, ModItems.FROST_BONE.get(), "frost_bone", 1);
        info(registration, ModItems.SOAKED_SOBOK.get(), "soaked_sobok", 1);
        info(registration, ModItems.FROST_DIAMOND_SWORD.get(), "frost_diamond_sword", 2);
        info(registration, ModItems.FLOWING_FROST_HELMET.get(), "flowing_frost_armor", 3);
        info(registration, ModItems.FLOWING_FROST_CHESTPLATE.get(), "flowing_frost_armor", 3);
        info(registration, ModItems.FLOWING_FROST_LEGGINGS.get(), "flowing_frost_armor", 3);
        info(registration, ModItems.FLOWING_FROST_BOOTS.get(), "flowing_frost_armor", 3);
        info(registration, ModItems.RAIJU_SPAWN_EGG.get(), "raiju_spawn_egg", 3);
        info(registration, ModItems.HARPY_SPAWN_EGG.get(), "harpy_spawn_egg", 3);
        info(registration, ModItems.POLUDNITSA_SPAWN_EGG.get(), "poludnitsa_spawn_egg", 3);
        info(registration, ModItems.BLOODY_SICKLE.get(), "bloody_sickle", 2);
        info(registration, ModItems.RAIJU_TAIL.get(), "raiju_tail", 1);
        info(registration, ModItems.HARPY_FEATHER.get(), "harpy_feather", 1);
        info(registration, ModItems.HARPY_TALON.get(), "harpy_talon", 1);
        info(registration, ModItems.STORM_WIND_SWORD.get(), "storm_wind_sword", 2);
        info(registration, ModItems.STORM_FEATHER_HELMET.get(), "storm_feather_armor", 3);
        info(registration, ModItems.STORM_FEATHER_CHESTPLATE.get(), "storm_feather_armor", 3);
        info(registration, ModItems.STORM_FEATHER_LEGGINGS.get(), "storm_feather_armor", 3);
        info(registration, ModItems.STORM_FEATHER_BOOTS.get(), "storm_feather_armor", 3);
        // 주작
        info(registration, ModItems.VERMILION_ALTAR.get(), "vermilion_altar", 2);
        info(registration, ModItems.VERMILION_OFFERING.get(), "vermilion_offering", 2);
        info(registration, ModItems.VERMILION_SPIRIT.get(), "vermilion_spirit", 1);
        info(registration, ModItems.VERMILION_PLUME.get(), "vermilion_plume", 1);
        info(registration, ModItems.VERMILION_BIRD_SPAWN_EGG.get(), "vermilion_bird_spawn_egg", 4);
        // 기린 (신급)
        info(registration, com.example.animalfolklore.qilin.QilinRegistry.QILIN_EGG.get(), "qilin_spawn_egg", 3);
        info(registration, com.example.animalfolklore.qilin.QilinRegistry.QILIN_SPIRIT.get(), "qilin_spirit", 1);
        info(registration, com.example.animalfolklore.qilin.QilinRegistry.QILIN_HORN.get(), "qilin_horn", 1);
        info(registration, com.example.animalfolklore.qilin.QilinRegistry.QILIN_SCALE.get(), "qilin_scale", 1);
        // 최대 체력
        info(registration, ModItems.WILD_GINSENG.get(), "wild_ginseng", 2);
        info(registration, ModItems.PEACH_OF_IMMORTALITY.get(), "peach_of_immortality", 2);
        info(registration, ModItems.ELIXIR_OF_LIFE.get(), "elixir_of_life", 2);
        // 몹 재료와 장비
        info(registration, ModItems.CHUPACABRA_FANG.get(), "chupacabra_fang", 2);
        info(registration, ModItems.CHUPACABRA_NECKLACE.get(), "chupacabra_necklace", 2);
        info(registration, ModItems.JIANGSHI_CLAW.get(), "jiangshi_claw", 2);
        info(registration, ModItems.CURSED_CLAW_BLADE.get(), "cursed_claw_blade", 3);
        info(registration, ModItems.TALISMAN.get(), "talisman", 2);
        info(registration, ModItems.HAETAE_MANE.get(), "haetae_mane", 2);
        info(registration, ModItems.HAETAE_NECKLACE.get(), "haetae_necklace", 4);
        // 불사조
        info(registration, ModItems.MORNING_DEW.get(), "morning_dew", 2);
        info(registration, ModItems.DAWN_ESSENCE.get(), "dawn_essence", 2);
        info(registration, ModItems.FIRE_ESSENCE.get(), "fire_essence", 2);
        info(registration, ModItems.PHOENIX_TREAT.get(), "phoenix_treat", 2);
        info(registration, ModItems.PHOENIX_FEATHER.get(), "phoenix_feather", 2);
        info(registration, ModItems.PHOENIX_ASHES.get(), "phoenix_ashes", 2);
        info(registration, ModItems.PHOENIX_WINGS.get(), "phoenix_wings", 2);
    }

    private static void info(IRecipeRegistration registration, ItemLike item, String name, int lines) {
        Component[] text = new Component[lines];
        for (int i = 0; i < lines; i++) {
            text[i] = Component.translatable("jei.animalfolklore.info." + name + "." + i);
        }
        registration.addIngredientInfo(item, text);
    }
}
