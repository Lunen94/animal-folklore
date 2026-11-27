package com.example.animalfolklore.kelite;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

/**
 * 기의 북 — 황제가 기의 가죽으로 북을 만들고 뼈로 쳤더니 소리가 오백 리를 울렸다는 이야기에서.
 * 다른 손에 기의 북채를 들고 쓰면 천둥 같은 북소리와 함께 16블록 안 플레이어에게 힘 Ⅰ·신속 Ⅰ 20초 (1분에 한 번).
 */
public class KuiDrumItem extends Item {
    public KuiDrumItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        InteractionHand other = hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        if (!player.getItemInHand(other).is(KeliteRegistry.KUI_DRUMSTICK.get())) {
            if (!level.isClientSide()) player.displayClientMessage(Component.translatable("message.animalfolklore.kui_drum.stick").withStyle(ChatFormatting.GRAY), true);
            return InteractionResult.FAIL;
        }
        if (level instanceof ServerLevel server) {
            server.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.NOTE_BLOCK_BASEDRUM.value(), SoundSource.PLAYERS, 3.0f, 0.5f);
            server.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 0.6f, 1.6f);
            server.sendParticles(ParticleTypes.SONIC_BOOM, player.getX(), player.getY() + 1.0, player.getZ(), 1, 0, 0, 0, 0);
            for (Player p : server.getEntitiesOfClass(Player.class, player.getBoundingBox().inflate(16.0))) {
                p.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 400, 0));
                p.addEffect(new MobEffectInstance(MobEffects.SPEED, 400, 0));
            }
            player.getCooldowns().addCooldown(player.getItemInHand(hand), 1200);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("tooltip.animalfolklore.kui_drum.0").withStyle(ChatFormatting.GOLD));
        tooltip.accept(Component.translatable("tooltip.animalfolklore.kui_drum.1").withStyle(ChatFormatting.GRAY));
    }
}
