package com.example.animalfolklore.registry;

import com.example.animalfolklore.AnimalFolklore;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;

/**
 * 크리에이티브 탭 나누기: 메인(재료·블록·소모품) / 장비(무기·방어구·도구) / 스폰 알(등급순: 동물 → 일반 → 엘리트 → 상급 엘리트 → 중간보스 → 사방신급 → 신급).
 * 등급은 몹 정리표·Jade 표시와 같다. 표에 없는 몹의 알은 맨 뒤.
 */
public final class CreativeTabSort {
    public enum Grade { OTHER, NORMAL, ELITE, UPPER_ELITE, MIDBOSS, GUARDIAN, GOD }

    public enum Kind { MAIN, GEAR }

    private static final Map<String, Grade> GRADE = new HashMap<>();

    private static void put(Grade g, String ids) {
        for (String id : ids.split(" ")) GRADE.put(id, g);
    }

    static {
        put(Grade.OTHER, "baekrok bulgae glyptodon steller_sea_cow aurochs entelodon irish_elk moa dodo ammonite trilobite");   // 동물 (가축·동반자)
        put(Grade.NORMAL, "hel_demon agwi alux ampaengi broom_dokkaebi brownie bu_darya byeoljubu catfish_minister chanterelle chupacabra dokkaebi_fire dvergr egg_ghost eodukshini fly_agaric gaekgwi ghost_sailor ghoul giant_centipede giant_serpent giant_toad giant_wasp giant_scorpion giant_moth giant_venom_spider gumiho gumiho_clone gusnsae hel_dead jackalope jangseung jiangshi kamaitachi kappa karakasa kikimora kobold korpokkur krasue leprechaun mermaid milk_cap mongdal_ghost muspel_minion nurikabe ovinnik pea_soldier poludnitsa popobawa qalupalik redcap saci siren son_gaksi sunakake_baba tokoloshe upir wendigo");
        put(Grade.ELITE, "ganglot ganglati hel_warrior svadilfari goinn moinn grafvitnir grabakr anansi asena aswang black_shuck borovik bunyip centaur cheonha_daejanggun curupira dead_captain dokkaebi gu hati jiha_yeojanggun kelpie krampus kui ningen nue nure_onna phoenix pincoya pooka sapsal simurgh skoll troll tsar_gorokh wanyudo werewolf yongma");
        put(Grade.UPPER_ELITE, "mammoth garuda hrymr modgudr umibozu grafvolludr ofnir svafnir amarok baekdaek basilisk bulgasari caleuche cockatrice draugr fire_rat garm harpy jangsanbeom jeoseung_saja minotaur mokele_mbembe olgoi_khorkhoi roc salamander utturi water_ghost wyvern");
        put(Grade.MIDBOSS, "sleipnir jormungandr surtr fenrir hel fafnir aspidochelone bifang haetae humbaba hundun kraken luwu qiongqi raiju taotie taowu");
        put(Grade.GUARDIAN, "nidhogg loki azure_dragon black_tortoise imugi thor vermilion_bird white_tiger");
        put(Grade.GOD, "divine_dragon dragon_king odin qilin shun");
    }

    private CreativeTabSort() {}

    public static boolean isGear(ItemStack s) {
        return s.has(DataComponents.EQUIPPABLE) || s.has(DataComponents.TOOL) || s.isDamageableItem()
                || s.getTags().anyMatch(t -> "curios".equals(t.location().getNamespace()));   // 장신구(Curios 칸)
    }

    /** 스폰 알은 빼고, kind 에 맞는 것만 넘긴다. */
    public static CreativeModeTab.Output only(CreativeModeTab.Output out, Kind kind) {
        return (stack, visibility) -> {
            if (stack.getItem() instanceof SpawnEggItem) return;
            if (isGear(stack) == (kind == Kind.GEAR)) out.accept(stack, visibility);
        };
    }

    private static int rank(Item item) {
        Identifier id = BuiltInRegistries.ITEM.getKey(item);
        String mob = id.getPath().replace("_spawn_egg", "");
        Grade g = GRADE.get(mob);
        return g == null ? Grade.values().length : g.ordinal();
    }

    /** 이 모드의 스폰 알 전부를 등급순(같은 등급은 등록 순서)으로. */
    public static void spawnEggs(CreativeModeTab.Output out) {
        List<Item> eggs = new ArrayList<>();
        for (Item item : BuiltInRegistries.ITEM) {
            Identifier id = BuiltInRegistries.ITEM.getKey(item);
            if (AnimalFolklore.MODID.equals(id.getNamespace()) && item instanceof SpawnEggItem) eggs.add(item);
        }
        eggs.sort(Comparator.comparingInt(CreativeTabSort::rank));
        for (Item e : eggs) out.accept(e);
    }
}
