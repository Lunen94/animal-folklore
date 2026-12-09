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
 * 돛천: 현수막처럼 얇은 천 한 장 (두께 2/16). axis=x면 동서로 펼쳐지고(남북을 바라봄), axis=z면 남북으로 펼쳐진다.
 * 놓으면 놓는 사람을 바라보게 펼쳐진다.
 */
public class SailClothBlock extends Block {
    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
    private static final VoxelShape ALONG_X = Block.box(0, 0, 7, 16, 16, 9);
    private static final VoxelShape ALONG_Z = Block.box(7, 0, 0, 9, 16, 16);

    public SailClothBlock(Properties p) {
        super(p);
        this.registerDefaultState(this.stateDefinition.any().setValue(AXIS, Direction.Axis.X));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(AXIS);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Direction look = ctx.getHorizontalDirection();
        return this.defaultBlockState().setValue(AXIS, look.getAxis() == Direction.Axis.Z ? Direction.Axis.X : Direction.Axis.Z);
    }

    @Override
    protected VoxelShape getShape(BlockState s, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return s.getValue(AXIS) == Direction.Axis.X ? ALONG_X : ALONG_Z;
    }
}
