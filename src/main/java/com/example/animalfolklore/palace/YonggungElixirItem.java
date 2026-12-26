package com.example.animalfolklore.palace;

import com.example.animalfolklore.item.LifeBonus;
import com.example.animalfolklore.item.TooltipItem;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.ArrayList;

/**
 * 용궁의 영약: 메기 신하에게 토끼발을 건네면 받는다.
 * 마시면 해로운 효과를 모두 씻어 내고, 재생 II 30초 · 수중 호흡 10분 · 야간 투시 10분 · 돌고래의 은총 3분,
 * 그리고 최대 체력 +1칸 (용궁의 영약으로는 최대 6번).
 */
public class YonggungElixirItem extends TooltipItem {
    public YonggungElixirItem(Properties properties) {
        super(properties, "yonggung_elixir", 4);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide()) {
            for (MobEffectInstance e : new ArrayList<>(entity.getActiveEffects())) {
                if (e.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) entity.removeEffect(e.getEffect());
            }
            entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 600, 1));
            entity.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 12000, 0));
            entity.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 12000, 0));
            entity.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 3600, 0));
            if (entity instanceof ServerPlayer player) LifeBonus.eat(player, LifeBonus.Source.YONGGUNG, stack);
        }
        return super.finishUsingItem(stack, level, entity);
    }
}
