package com.example.animalfolklore.gear;

import net.minecraft.world.item.equipment.ArmorMaterial;

/**
 * 신수 갑주 5벌의 능력치. 모든 갑옷은 이 다섯 벌과 견주어 정한다 (사용자 결정 2026-12-23, 네 부위 합 방어·강도):
 * <pre>
 * 다이아몬드 20·8     네더라이트 20·12
 * 하위신수   진화 20·10 / 재료 하늘 깃털 19·9, 내열 비늘 20·10, 쇠바늘 흰털 21·11, 먹빛 물비단 23·13
 * 얼어붙은 오리할콘 22·12
 * 중간보스   진화 23·13 / 재료 라이주 21·12, 필방 22·13, 육오 23·14, 대지거북 25·15
 * 이무기 25·16
 * 사신수     진화 26·16 / 청룡 24·15, 주작 25·15, 백호 26·16, 현무 30·18
 * 기린       진화 28·18 / 갑주 30·20
 * </pre>
 * 내구 배수: 하위신수 35 (다이아몬드 33 과 네더라이트 37 사이), 중간보스 48 (네더라이트 1.3배), 사방신 74 (2배), 기린 93 (2.5배).
 */
final class BeastArmorStats {
    private BeastArmorStats() {}

    /** 방어 = 투구·갑옷·각반·장화, 강도는 부위마다. */
    static ArmorMaterial of(String set) {
        return switch (set) {
            case "qilin" -> make(set, 93, new int[]{5, 11, 9, 5}, 22, 5.0f, 0.2f);
            case "black_tortoise" -> make(set, 74, new int[]{5, 11, 9, 5}, 18, 4.5f, 0.15f);
            case "white_tiger" -> make(set, 74, new int[]{5, 9, 8, 4}, 18, 4.0f, 0.15f);
            case "vermilion" -> make(set, 74, new int[]{4, 9, 8, 4}, 18, 3.75f, 0.15f);
            case "azure_dragon" -> make(set, 74, new int[]{4, 9, 7, 4}, 18, 3.75f, 0.15f);
            default -> throw new IllegalArgumentException(set);
        };
    }

    private static ArmorMaterial make(String set, int durability, int[] def, int enchant, float tough, float kb) {
        return GearRegistry.material("beast_" + set, durability, def, enchant, tough, kb, "repairs_" + set + "_guard");
    }
}
