package com.example.animalfolklore.kfolk;

import java.util.List;
import java.util.function.Predicate;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/** 1묶음 몹들이 같이 쓰는 작은 도우미. */
public final class Kfolk {
    private Kfolk() {}

    /** 낮인가 (해 뜬 뒤 ~ 해 지기 전). */
    public static boolean isDay(Level level) {
        long t = level.getDayTime() % 24000L;
        return t < 12500L || t > 23500L;
    }

    public static void tell(Entity e, String key, ChatFormatting color) {
        if (e instanceof ServerPlayer p) p.displayClientMessage(Component.translatable("message.animalfolklore." + key).withStyle(color), true);
    }

    /** 가까이 떨어진 아이템 가운데 조건에 맞는 가장 가까운 것. */
    public static @Nullable ItemEntity nearestItem(Mob mob, double r, Predicate<ItemStack> test) {
        List<ItemEntity> list = mob.level().getEntitiesOfClass(ItemEntity.class, mob.getBoundingBox().inflate(r, 3, r),
                e -> e.isAlive() && !e.getItem().isEmpty() && test.test(e.getItem()));
        ItemEntity best = null;
        double bestD = Double.MAX_VALUE;
        for (ItemEntity e : list) {
            double d = e.distanceToSqr(mob);
            if (d < bestD) { bestD = d; best = e; }
        }
        return best;
    }

    public static boolean isFood(ItemStack stack) {
        return stack.has(net.minecraft.core.component.DataComponents.FOOD);
    }
}
