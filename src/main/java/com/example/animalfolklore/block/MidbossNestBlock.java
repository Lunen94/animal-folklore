package com.example.animalfolklore.block;

import com.example.animalfolklore.midboss.MidbossLair;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * 중간보스의 둥지 돌: 사방신 신전 밖 중간보스 전용 자리(장비 재료를 얻으러 오는 곳)에 놓인다.
 * 서바이벌 플레이어가 다가오면 그 중간보스가 돌 위에 나타나고, 쓰러지면 7일 쉰다. 최종보스와는 이어지지 않는다.
 * KIND: {@link MidbossLair.Kind} 순서 (0 필방, 1 육오, 2 라이주, 3 아스피도켈론).
 */
public class MidbossNestBlock extends Block {
    public static final IntegerProperty KIND = IntegerProperty.create("kind", 0, 3);

    public MidbossNestBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(MidbossLair.defaults(this.stateDefinition.any()).setValue(KIND, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(MidbossLair.LAIR, MidbossLair.LAIR_DAY, KIND);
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
        MidbossLair.tick(MidbossLair.Kind.values()[state.getValue(KIND)], state, level, pos);
    }
}
