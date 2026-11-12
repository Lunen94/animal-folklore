package com.example.animalfolklore.item;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * 아침 이슬 모으기: 맑은 날 새벽(해 뜨기 전후 약 2분 반)에 빈 유리병으로
 * 하늘이 보이는 풀·꽃·나뭇잎을 우클릭하면 이슬을 받는다.
 */
public final class DewCollecting {
    /** 이슬이 맺히는 블록. data/animalfolklore/tags/block/dew_sources.json */
    public static final TagKey<Block> DEW_SOURCES = TagKey.create(Registries.BLOCK, AnimalFolklore.id("dew_sources"));
    private static final long DAWN_START = 22500;   // 해 뜨기 직전
    private static final long DAWN_END = 1500;      // 해가 막 떠오른 뒤

    private DewCollecting() {}

    public static boolean isDawn(Level level) {
        long time = Math.floorMod(level.getDayTime(), 24000L);
        return time >= DAWN_START || time < DAWN_END;
    }

    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        ItemStack stack = event.getItemStack();
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        if (!stack.is(Items.GLASS_BOTTLE) || !level.getBlockState(pos).is(DEW_SOURCES)) {
            return;
        }
        Player player = event.getEntity();
        boolean canCollect = level.dimension() == Level.OVERWORLD && isDawn(level) && !level.isRaining()
                && level.canSeeSky(pos.above());
        if (!canCollect) {
            if (player instanceof ServerPlayer serverPlayer) {
                serverPlayer.sendSystemMessage(Component.translatable("message.animalfolklore.no_dew")
                        .withStyle(ChatFormatting.GRAY), true);
            }
            return; // 다른 동작(물 뜨기 등)은 그대로
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (level instanceof ServerLevel serverLevel) {
            ItemStack filled = ItemUtils.createFilledResult(stack, player, new ItemStack(ModItems.MORNING_DEW.get()));
            player.setItemInHand(event.getHand(), filled);
            serverLevel.sendParticles(ParticleTypes.DRIPPING_WATER, pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5,
                    8, 0.3, 0.1, 0.3, 0.0);
            serverLevel.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5,
                    3, 0.3, 0.2, 0.3, 0.01);
            level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 1.0f, 1.4f);
        }
    }
}
