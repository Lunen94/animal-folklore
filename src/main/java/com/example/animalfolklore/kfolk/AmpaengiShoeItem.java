package com.example.animalfolklore.kfolk;

import com.example.animalfolklore.item.TooltipItem;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** 암팽이의 신발 한 짝: 64개까지 쌓이고, 눈덩이처럼 던진다 (맞으면 피해 1.5). */
public class AmpaengiShoeItem extends TooltipItem {
    public AmpaengiShoeItem(Properties properties) {
        super(properties, "ampaengi_shoe", 2);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SNOWBALL_THROW, SoundSource.NEUTRAL, 0.5f,
                0.4f / (level.getRandom().nextFloat() * 0.4f + 0.8f));
        if (level instanceof ServerLevel sl) {
            AmpaengiShoeProjectile shoe = new AmpaengiShoeProjectile(sl, player, stack.copyWithCount(1));
            shoe.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0f, 1.5f, 1.0f);
            sl.addFreshEntity(shoe);
        }
        player.awardStat(net.minecraft.stats.Stats.ITEM_USED.get(this));
        stack.consume(1, player);
        return InteractionResult.SUCCESS;
    }
}
