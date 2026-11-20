package com.example.animalfolklore.caleuche;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** 칼레우체의 뱃고동 (창작 전용, 생성 알 대신): 바다에서 불면 바라보는 쪽 48블록에 칼레우체가 나타난다. */
public class CaleucheHornItem extends Item {
    public CaleucheHornItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
        double a = Math.atan2(player.getLookAngle().z, player.getLookAngle().x);
        for (int i = 0; i < 6; i++) {
            if (CaleucheEncounter.summonNear(server, player.position(), a + (i % 2 == 0 ? 1 : -1) * i * 0.25, 48) != null) {
                if (!player.getAbilities().instabuild) player.getItemInHand(hand).shrink(1);
                return InteractionResult.SUCCESS;
            }
        }
        player.displayClientMessage(Component.translatable("message.animalfolklore.caleuche.no_sea").withStyle(ChatFormatting.RED), true);
        return InteractionResult.FAIL;
    }
}
