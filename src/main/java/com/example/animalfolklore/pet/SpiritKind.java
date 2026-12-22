package com.example.animalfolklore.pet;

import com.example.animalfolklore.gear.GearRegistry;
import net.minecraft.world.item.Item;

import java.util.function.Supplier;

/** 영혼 노리개에 깃드는 영물. */
public enum SpiritKind {
    VERMILION("vermilion_bird", () -> GearRegistry.VERMILION_SOUL.get(), Mount.FLY, 1.0f, 0xE0302A),
    BLACK_TORTOISE("black_tortoise", () -> GearRegistry.BLACK_TORTOISE_SOUL.get(), Mount.SWIM, 1.5f, 0x2F6A5A),
    WHITE_TIGER("white_tiger", () -> GearRegistry.WHITE_TIGER_SOUL.get(), Mount.GROUND, 1.1f, 0xE8E8E0),
    AZURE_DRAGON("azure_dragon", () -> GearRegistry.AZURE_DRAGON_SOUL.get(), Mount.FLY, 1.0f, 0x2F6BD0),
    QILIN("qilin", () -> GearRegistry.QILIN_SOUL.get(), Mount.AIR, 1.4f, 0xFFD34A),
    // 수호 영물 (사방신을 지키다 타락한 중간보스, 쓰러뜨리면 혼이 정화되어 깃든다): 혼 아이템 없음, 끝까지 타지 않는다 (사용자 결정 2026-12-21)
    BIFANG("bifang", () -> null, Mount.NONE, 0.9f, 0xE05A2A),
    LUWU("luwu", () -> null, Mount.NONE, 1.2f, 0xC9A24A),
    RAIJU("raiju", () -> null, Mount.NONE, 0.8f, 0xF2E25A),
    EARTH_TURTLE("aspidochelone", () -> null, Mount.NONE, 1.5f, 0x4F8A6A),
    /** 해태 (한옥 마을의 수호수, 2026-12-22): 목걸이 대신 노리개로. 목걸이 때처럼 탈 수 있다. */
    HAETAE("haetae", () -> null, Mount.GROUND, 1.4f, 0x4FA8A0);

    public enum Mount { GROUND, FLY, SWIM, AIR, NONE }

    /** 단계마다 필요한 누적 혼 기운: 새끼 → 조금 자람 → 청년기 → 성년기. */
    public static final int[] GROWTH = {0, 100, 300, 800};
    public static final String[] STAGE_KEYS = {"baby", "young", "adolescent", "adult"};

    public final String id;
    private final Supplier<Item> soul;
    public final Mount mount;
    public final float sturdiness;
    public final int color;

    SpiritKind(String id, Supplier<Item> soul, Mount mount, float sturdiness, int color) {
        this.id = id;
        this.soul = soul;
        this.mount = mount;
        this.sturdiness = sturdiness;
        this.color = color;
    }

    /** 깃든 뒤 먹이는 혼 아이템. 수호 영물(필방·육오·라이주·대지거북·해태)은 혼 아이템이 없다 → null. */
    public Item soul() {
        return this.soul.get();
    }

    /** 사방신·기린·해태는 청년기부터 탄다. */
    public boolean large() {
        return this.mount != Mount.NONE;
    }

    public static int stageOf(int growth) {
        int s = 0;
        for (int i = 0; i < GROWTH.length; i++) if (growth >= GROWTH[i]) s = i;
        return s;
    }

    public static SpiritKind byId(String id) {
        for (SpiritKind k : values()) if (k.id.equals(id)) return k;
        return null;
    }

    /** 노리개에 혼이 다 차기까지 잡아야 하는 수: 모든 영물 1 (사방신·기린·수호 영물 모두 보스급). */
    public int soulsNeeded() {
        return 1;
    }

    /** 이 몹을 잡으면 혼이 쌓이는 영물 (몹 ID = 영물 ID). */
    public static SpiritKind byEntity(net.minecraft.world.entity.EntityType<?> type) {
        var key = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(type);
        return key != null && key.getNamespace().equals(com.example.animalfolklore.AnimalFolklore.MODID) ? byId(key.getPath()) : null;
    }

    public static SpiritKind bySoul(net.minecraft.world.item.ItemStack stack) {
        for (SpiritKind k : values()) if (k.soul() != null && stack.is(k.soul())) return k;
        return null;
    }
}
