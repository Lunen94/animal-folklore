package com.example.animalfolklore.craft;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** 이야기 나무 꼭대기 매듭: 30초마다 수관(매듭 아래 5칸 · 가로세로 13칸)에 열매가 5개보다 적으면 하나를 맺는다. */
public class StoryCrownBlockEntity extends BlockEntity {
    public static final int PERIOD = 600, MAX_FRUIT = 5;
    private int timer;

    public StoryCrownBlockEntity(BlockPos pos, BlockState state) {
        super(CraftRegistry.STORY_CROWN_BE.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, StoryCrownBlockEntity be) {
        if (!(level instanceof ServerLevel server) || ++be.timer < PERIOD) return;
        be.timer = 0;
        be.setChanged();
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        int fruits = 0;
        for (int dx = -7; dx <= 7; dx++)
            for (int dz = -7; dz <= 7; dz++)
                for (int dy = -6; dy <= 1; dy++)
                    if (level.getBlockState(m.set(pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz)).is(CraftRegistry.STORY_FRUIT_BLOCK.get())) fruits++;
        if (fruits >= MAX_FRUIT) return;
        RandomSource r = level.getRandom();
        for (int tries = 0; tries < 24; tries++) {
            int x = pos.getX() + r.nextInt(13) - 6, z = pos.getZ() + r.nextInt(13) - 6;
            boolean hang = r.nextBoolean();
            BlockPos spot = null;
            if (hang) {   // 맨 아래 구름잎 밑에 매달린다
                for (int y = pos.getY() - 6; y <= pos.getY(); y++) {
                    if (level.getBlockState(m.set(x, y, z)).is(CraftRegistry.CLOUD_LEAVES.get())) {
                        if (level.getBlockState(m.set(x, y - 1, z)).isAir()) spot = m.immutable();
                        break;
                    }
                }
            } else {      // 맨 위 구름잎 위에 솟는다
                for (int y = pos.getY() + 1; y >= pos.getY() - 6; y--) {
                    if (level.getBlockState(m.set(x, y, z)).is(CraftRegistry.CLOUD_LEAVES.get())) {
                        if (level.getBlockState(m.set(x, y + 1, z)).isAir()) spot = m.immutable();
                        break;
                    }
                }
            }
            if (spot == null) continue;
            level.setBlock(spot, CraftRegistry.STORY_FRUIT_BLOCK.get().defaultBlockState().setValue(StoryFruitBlock.HANGING, hang), Block.UPDATE_ALL);
            server.sendParticles(ParticleTypes.HAPPY_VILLAGER, spot.getX() + 0.5, spot.getY() + 0.5, spot.getZ() + 0.5, 6, 0.3, 0.3, 0.3, 0.0);
            level.playSound(null, spot, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.0f, 1.4f);
            return;
        }
    }

    @Override
    protected void saveAdditional(ValueOutput out) {
        super.saveAdditional(out);
        out.putInt("Timer", this.timer);
    }

    @Override
    protected void loadAdditional(ValueInput in) {
        super.loadAdditional(in);
        this.timer = in.getIntOr("Timer", 0);
    }
}
