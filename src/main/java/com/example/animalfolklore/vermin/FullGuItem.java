package com.example.animalfolklore.vermin;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** 가득 찬 고독: 들고 쓰면 항아리가 깨지며 내 편 고독이 나온다 (1분 동안 둘레의 적과 싸운다). 하나를 쓰면 1초 쉰다. */
public class FullGuItem extends Item {
    public FullGuItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel sl) {
            GuSummonEntity gu = VerminRegistry.GU_SUMMON.get().create(sl, EntitySpawnReason.MOB_SUMMONED);
            if (gu == null) return InteractionResult.FAIL;
            Vec3 look = player.getLookAngle();
            Vec3 at = player.position().add(look.x * 1.6, 0, look.z * 1.6);
            gu.snapTo(at.x, player.getY(), at.z, player.getYRot(), 0);
            gu.setOwner(player);
            sl.addFreshEntity(gu);
            sl.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, net.minecraft.world.level.block.Blocks.TERRACOTTA.defaultBlockState()),
                    at.x, player.getY() + 0.5, at.z, 30, 0.4, 0.4, 0.4, 0.1);
            sl.sendParticles(ParticleTypes.ITEM_SLIME, at.x, player.getY() + 0.5, at.z, 12, 0.4, 0.4, 0.4, 0.05);
            sl.playSound(null, at.x, player.getY(), at.z, SoundEvents.DECORATED_POT_SHATTER, SoundSource.PLAYERS, 1.2f, 0.8f);
            stack.consume(1, player);
            player.getCooldowns().addCooldown(stack, 20);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        for (int i = 0; i < 3; i++) {
            tooltip.accept(Component.translatable("tooltip.animalfolklore.full_gu." + i).withStyle(i == 0 ? ChatFormatting.GOLD : ChatFormatting.GRAY));
        }
    }
}
