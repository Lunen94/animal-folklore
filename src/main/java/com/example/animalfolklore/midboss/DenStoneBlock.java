package com.example.animalfolklore.midboss;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/** 보금자리 돌: 독립 중간보스 보금자리 한가운데에 박혀, 서바이벌 플레이어가 오면 주인을 깨운다 ({@link Den}). 부서지지 않는다. */
public class DenStoneBlock extends Block {
    public DenStoneBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(MidbossLair.defaults(this.stateDefinition.any()).setValue(Den.KIND, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(Den.KIND, MidbossLair.LAIR, MidbossLair.LAIR_DAY);
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        MidbossLair.randomTick(state, level, pos);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        Den.tick(state, level, pos);
    }
}
