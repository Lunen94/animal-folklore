package com.example.animalfolklore.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 초가(짚) 블록들. 건초 더미처럼 불이 잘 붙고 잘 번진다.
 * 그래서 해태의 불막이 능력이 의미가 있다.
 */
public final class ThatchBlocks {
    /** 불이 옮겨붙는 정도 (건초 더미와 같음). */
    static final int IGNITE_ODDS = 60;
    /** 불에 타 없어지는 정도 (건초 더미와 같음). */
    static final int BURN_ODDS = 20;

    private ThatchBlocks() {}

    public static class Thatch extends Block {
        public Thatch(Properties properties) {
            super(properties);
        }

        @Override
        public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
            return BURN_ODDS;
        }

        @Override
        public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
            return IGNITE_ODDS;
        }
    }

    public static class ThatchStairs extends StairBlock {
        public ThatchStairs(BlockState baseState, Properties properties) {
            super(baseState, properties);
        }

        @Override
        public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
            return BURN_ODDS;
        }

        @Override
        public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
            return IGNITE_ODDS;
        }
    }

    public static class ThatchSlab extends SlabBlock {
        public ThatchSlab(Properties properties) {
            super(properties);
        }

        @Override
        public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
            return BURN_ODDS;
        }

        @Override
        public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
            return IGNITE_ODDS;
        }
    }
}
