package com.example.animalfolklore.ancient;

import java.util.function.Predicate;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * 멸종·설화 동물의 종류별 값 (체력·속도·방어·공격·먹이). 엔티티는 생성자 안(registerGoals)에서도 쓸 수 있게
 * 필드 대신 {@link #of(EntityType)}로 자기 종류를 찾는다.
 */
public enum AncientKind {
    BAEKROK("baekrok", 40, 0.30, 2, 0, s -> s.is(Items.APPLE), false),
    BULGAE("bulgae", 40, 0.32, 4, 7, s -> s.is(ItemTags.MEAT), true),
    GLYPTODON("glyptodon", 30, 0.14, 12, 0, s -> s.is(Items.SWEET_BERRIES), false),
    STELLER("steller_sea_cow", 60, 0.6, 2, 0, s -> s.is(Items.KELP), false),
    MAMMOTH("mammoth", 300, 0.20, 12, 10, s -> s.is(Items.WHEAT), true),   // 상급 엘리트급 (방어 강도 7, 창만큼 긴 공격 거리)
    AUROCHS("aurochs", 30, 0.25, 2, 6, s -> s.is(Items.WHEAT), true),
    ENTELODON("entelodon", 28, 0.27, 2, 6, s -> s.is(Items.CARROT) || s.is(Items.POTATO) || s.is(Items.BEETROOT), true),
    IRISH_ELK("irish_elk", 28, 0.30, 1, 0, s -> s.is(Items.WHEAT), false),
    MOA("moa", 30, 0.28, 2, 0, s -> s.is(Items.APPLE) || s.is(Items.SWEET_BERRIES), false),
    DODO("dodo", 8, 0.22, 0, 0, s -> s.is(Items.MELON_SLICE) || s.is(Items.WHEAT_SEEDS) || s.is(Items.BEETROOT_SEEDS), false),
    AMMONITE("ammonite", 6, 1.0, 0, 0, s -> false, false),
    TRILOBITE("trilobite", 4, 1.0, 2, 0, s -> false, false);

    public final String id;
    public final double health, speed, armor, attack;
    /** 꾀기·번식·회복 먹이. */
    public final Predicate<ItemStack> food;
    /** 맞으면 맞서 싸운다 (아니면 달아난다). */
    public final boolean fightsBack;

    AncientKind(String id, double health, double speed, double armor, double attack, Predicate<ItemStack> food, boolean fightsBack) {
        this.id = id;
        this.health = health;
        this.speed = speed;
        this.armor = armor;
        this.attack = attack;
        this.food = food;
        this.fightsBack = fightsBack;
    }

    public static AncientKind of(EntityType<?> type) {
        String path = EntityType.getKey(type).getPath();
        for (AncientKind k : values()) {
            if (k.id.equals(path)) return k;
        }
        return GLYPTODON;
    }
}
