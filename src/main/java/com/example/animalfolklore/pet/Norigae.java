package com.example.animalfolklore.pet;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.util.ArrayList;
import java.util.List;

/** 영혼 노리개에 저장된 영혼들 (아이템의 사용자 데이터 "Spirits"). */
public final class Norigae {
    private Norigae() {}

    public record Spirit(SpiritKind kind, int growth, long restUntil) {
        public int stage() {
            return SpiritKind.stageOf(this.growth);
        }

        /** 다음 단계까지 (0~1), 성년기면 1. */
        public float progress() {
            int s = this.stage();
            if (s >= SpiritKind.GROWTH.length - 1) return 1.0f;
            return (this.growth - SpiritKind.GROWTH[s]) / (float) (SpiritKind.GROWTH[s + 1] - SpiritKind.GROWTH[s]);
        }
    }

    public static List<Spirit> read(ItemStack stack) {
        List<Spirit> out = new ArrayList<>();
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) return out;
        ListTag list = data.copyTag().getListOrEmpty("Spirits");
        for (int i = 0; i < list.size(); i++) {
            CompoundTag t = list.getCompoundOrEmpty(i);
            SpiritKind k = SpiritKind.byId(t.getStringOr("Kind", ""));
            if (k != null) out.add(new Spirit(k, t.getIntOr("Growth", 0), t.getLongOr("Rest", 0L)));
        }
        return out;
    }

    public static void write(ItemStack stack, List<Spirit> spirits) {
        CompoundTag tag = stack.has(DataComponents.CUSTOM_DATA) ? stack.get(DataComponents.CUSTOM_DATA).copyTag() : new CompoundTag();
        ListTag list = new ListTag();
        for (Spirit s : spirits) {
            CompoundTag t = new CompoundTag();
            t.putString("Kind", s.kind().id);
            t.putInt("Growth", s.growth());
            t.putLong("Rest", s.restUntil());
            list.add(t);
        }
        tag.put("Spirits", list);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    /** 아직 깨어나지 않은 영물의 쌓인 혼 수. */
    public static int souls(ItemStack stack, SpiritKind kind) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? 0 : data.copyTag().getCompoundOrEmpty("Souls").getIntOr(kind.id, 0);
    }

    /** 혼 하나를 쌓고 새 수를 돌려준다. */
    public static int addSoul(ItemStack stack, SpiritKind kind) {
        CompoundTag tag = stack.has(DataComponents.CUSTOM_DATA) ? stack.get(DataComponents.CUSTOM_DATA).copyTag() : new CompoundTag();
        CompoundTag souls = tag.getCompoundOrEmpty("Souls");
        int n = souls.getIntOr(kind.id, 0) + 1;
        souls.putInt(kind.id, n);
        tag.put("Souls", souls);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        return n;
    }

    public static Spirit get(ItemStack stack, SpiritKind kind) {
        for (Spirit s : read(stack)) if (s.kind() == kind) return s;
        return null;
    }

    public static void put(ItemStack stack, Spirit spirit) {
        List<Spirit> list = read(stack);
        boolean found = false;
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).kind() == spirit.kind()) {
                list.set(i, spirit);
                found = true;
            }
        }
        if (!found) list.add(spirit);
        write(stack, list);
    }
}
