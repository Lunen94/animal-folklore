package com.example.animalfolklore.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 피 묻은 낫 (폴루드니차): 철 검보다 빠르고 약한 무기 (피해 4.5, 공격 속도 2.1, 내구도 철과 같음).
 * 작물이나 밭에 우클릭하면 둘레 3x3의 다 자란 작물을 한 번에 거두고, 거둔 씨앗 하나로 그 자리에 다시 심는다.
 */
public class BloodySickleItem extends TooltipItem {
    public BloodySickleItem(Properties properties) {
        super(properties, "bloody_sickle", 2);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos clicked = context.getClickedPos();
        BlockPos center = level.getBlockState(clicked).is(Blocks.FARMLAND) ? clicked.above() : clicked;
        boolean any = false;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                BlockPos pos = center.offset(dx, 0, dz);
                BlockState state = level.getBlockState(pos);
                if (state.getBlock() instanceof CropBlock crop && crop.isMaxAge(state)) {
                    any = true;
                    if (level instanceof ServerLevel server) {
                        harvest(server, pos, state, crop, context.getPlayer(), context.getItemInHand());
                    }
                }
            }
        }
        if (!any) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel server) {
            Player player = context.getPlayer();
            level.playSound(null, center, SoundEvents.CROP_BREAK, SoundSource.BLOCKS, 1.0f, 1.0f);
            level.playSound(null, center, SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.6f, 1.4f);
            server.sendParticles(ParticleTypes.SWEEP_ATTACK, center.getX() + 0.5, center.getY() + 0.4, center.getZ() + 0.5, 1, 0, 0, 0, 0);
            if (player != null) {
                context.getItemInHand().hurtAndBreak(1, player, context.getHand() == net.minecraft.world.InteractionHand.MAIN_HAND
                        ? net.minecraft.world.entity.EquipmentSlot.MAINHAND : net.minecraft.world.entity.EquipmentSlot.OFFHAND);
            }
        }
        return InteractionResult.SUCCESS;
    }

    private static void harvest(ServerLevel level, BlockPos pos, BlockState state, CropBlock crop, Player player, ItemStack tool) {
        var drops = Block.getDrops(state, level, pos, null, player, tool);
        var seed = crop.getStateForAge(0).getBlock().asItem();
        boolean replanted = false;
        for (ItemStack drop : drops) {
            if (!replanted && drop.is(seed)) {
                drop.shrink(1);   // 씨앗 하나는 다시 심는다
                replanted = true;
            }
            if (!drop.isEmpty()) {
                Block.popResource(level, pos, drop);
            }
        }
        level.setBlock(pos, replanted ? crop.getStateForAge(0) : Blocks.AIR.defaultBlockState(), 3);
    }
}
