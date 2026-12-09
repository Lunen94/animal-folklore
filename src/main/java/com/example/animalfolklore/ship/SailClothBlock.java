package com.example.animalfolklore.ship;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 돛천: 현수막처럼 얇은 천 한 장 (두께 2/16). axis=x면 동서로 펼쳐져 블록의 북쪽 면에 붙고, axis=z면 남북으로 펼쳐져 동쪽 면에 붙는다.
 * billow(0~2)만큼 천이 뒤로 밀려나 바람에 부푼 돛을 만든다 (0 = 면에 붙음, 2 = 4/16 뒤). 놓으면 놓는 사람을 바라보게 펼쳐진다.
 */
public class SailClothBlock extends Block {
    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
    public static final net.minecraft.world.level.block.state.properties.IntegerProperty BILLOW = net.minecraft.world.level.block.state.properties.IntegerProperty.create("billow", 0, 2);
    private static final VoxelShape[] ALONG_X = new VoxelShape[3], ALONG_Z = new VoxelShape[3];
    static {
        for (int b = 0; b < 3; b++) {
            ALONG_X[b] = Block.box(0, 0, b * 2, 16, 16, b * 2 + 2);
            ALONG_Z[b] = Block.box(14 - b * 2, 0, 0, 16 - b * 2, 16, 16);
        }
    }

    public SailClothBlock(Properties p) {
        super(p);
        this.registerDefaultState(this.stateDefinition.any().setValue(AXIS, Direction.Axis.X).setValue(BILLOW, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(AXIS, BILLOW);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Direction look = ctx.getHorizontalDirection();
        return this.defaultBlockState().setValue(AXIS, look.getAxis() == Direction.Axis.Z ? Direction.Axis.X : Direction.Axis.Z);
    }

    @Override
    protected VoxelShape getShape(BlockState s, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return (s.getValue(AXIS) == Direction.Axis.X ? ALONG_X : ALONG_Z)[s.getValue(BILLOW)];
    }
}
