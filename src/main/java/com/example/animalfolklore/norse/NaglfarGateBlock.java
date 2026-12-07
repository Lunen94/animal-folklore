package com.example.animalfolklore.norse;

import com.example.animalfolklore.midboss.MidbossLair;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * 나글파르 항구의 문 블록 (보이지 않는 곳에 박혀 있다). 지키는 보스의 보금자리 돌이 쉬는 동안(쓰러진 뒤 7일) 길을 열고, 다시 깨면 닫는다.
 * GATE 0: 펜리르 → 광장에서 배로 가는 뼈 다리. GATE 1: 헬 → 갑판 승강구.
 */
public class NaglfarGateBlock extends Block {
    public static final IntegerProperty GATE = IntegerProperty.create("gate", 0, 1);
    public static final BooleanProperty OPEN = BooleanProperty.create("open");
    private static final int CHECK = 40, NEAR = 128;

    public NaglfarGateBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(GATE, 0).setValue(OPEN, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(GATE, OPEN);
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        this.tick(state, level, pos, random);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int gate = state.getValue(GATE);
        BlockPos c = pos.subtract(gate == 0 ? NorseSitePiece.GATE_BRIDGE : NorseSitePiece.GATE_HATCH);
        BlockPos den = c.offset(gate == 0 ? NorseSitePiece.FENRIR_DEN : NorseSitePiece.HEL_DEN);
        if (!level.isLoaded(den)) return;
        BlockState ds = level.getBlockState(den);
        if (!ds.hasProperty(MidbossLair.LAIR)) return;
        boolean open = ds.getValue(MidbossLair.LAIR) == MidbossLair.RESTING;
        if (open != state.getValue(OPEN)) {
            if (gate == 0) NorseSitePiece.bridge(level, c, open);
            else NorseSitePiece.hatch(level, c, open);
            level.setBlock(pos, state.setValue(OPEN, open), Block.UPDATE_CLIENTS);
        }
        if (level.getNearestPlayer(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, NEAR, e -> true) != null) {
            level.scheduleTick(pos, this, CHECK);
        }
    }
}
