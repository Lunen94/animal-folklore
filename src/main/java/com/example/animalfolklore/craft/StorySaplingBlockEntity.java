package com.example.animalfolklore.craft;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * 자라는 이야기 나무. 심고 10초 뒤부터 0.25초에 한 칸씩 실 줄기가 올라가 높이 200(낮게 심어도 최소 60칸, 세계 꼭대기 8칸 아래까지)에 닿거나
 * 막히면 멈추고, 꼭대기에 약 13×13 구름잎 수관(모양은 나무마다 다름)과 열매 맺는 매듭을 얹는다.
 */
public class StorySaplingBlockEntity extends BlockEntity {
    public static final int SPROUT = 200, STEP = 5;
    private int age, height, top;

    public StorySaplingBlockEntity(BlockPos pos, BlockState state) {
        super(CraftRegistry.STORY_SAPLING_BE.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, StorySaplingBlockEntity be) {
        if (!(level instanceof ServerLevel server)) return;
        if (be.top == 0) be.top = Math.min(level.getMaxY() - 8, Math.max(pos.getY() + 60, 200));
        be.age++;
        be.setChanged();
        if (be.age < SPROUT) {
            if (be.age % 20 == 0) server.sendParticles(ParticleTypes.WAX_ON, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 4, 0.25, 0.3, 0.25, 0.0);
            return;
        }
        if (be.age % STEP != 0) return;
        BlockPos next = pos.above(be.height + 1);
        if (next.getY() >= be.top || !level.getBlockState(next).canBeReplaced()) {
            finish(server, pos, be.height);
            return;
        }
        level.setBlock(next, CraftRegistry.STORY_TRUNK.get().defaultBlockState(), Block.UPDATE_ALL);
        be.height++;
        server.sendParticles(ParticleTypes.WAX_ON, next.getX() + 0.5, next.getY() + 0.5, next.getZ() + 0.5, 3, 0.3, 0.3, 0.3, 0.0);
        if (be.height % 4 == 0) level.playSound(null, next, SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 0.6f, 0.8f + level.getRandom().nextFloat() * 0.4f);
    }

    /** 다 자랐다: 모종 자리를 줄기로 바꾸고, 꼭대기에 구름잎과 매듭을 얹는다. */
    static void finish(ServerLevel level, BlockPos base, int height) {
        BlockPos c = base.above(Math.max(height, 1));
        level.setBlock(base, CraftRegistry.STORY_TRUNK.get().defaultBlockState(), Block.UPDATE_ALL);
        RandomSource r = level.getRandom();
        // 구름 덩어리 7~9개를 겹쳐 수관 모양을 정한다 (가운데 하나는 늘 있다)
        int n = 7 + r.nextInt(3);
        double[][] puffs = new double[n][3];
        puffs[0] = new double[]{0, 0, 3.6};
        for (int i = 1; i < n; i++) {
            double a = r.nextDouble() * Mth.TWO_PI, d = 1.5 + r.nextDouble() * 3.0;
            puffs[i] = new double[]{Math.cos(a) * d, Math.sin(a) * d, 2.2 + r.nextDouble() * 1.6};
        }
        int[] dy = {-2, -1, 0, 1, 2};
        double[] shrink = {1.6, 0.2, 0.0, 0.9, 2.1};
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        for (int li = 0; li < dy.length; li++) {
            for (int dx = -6; dx <= 6; dx++) {
                for (int dz = -6; dz <= 6; dz++) {
                    if (dx == 0 && dz == 0) continue;
                    boolean in = false;
                    for (double[] p : puffs) {
                        double ex = dx - p[0], ez = dz - p[1];
                        if (ex * ex + ez * ez <= (p[2] - shrink[li]) * (p[2] - shrink[li])) { in = true; break; }
                    }
                    if (!in) continue;
                    m.set(c.getX() + dx, c.getY() + dy[li], c.getZ() + dz);
                    if (level.getBlockState(m).canBeReplaced()) level.setBlock(m, CraftRegistry.CLOUD_LEAVES.get().defaultBlockState(), Block.UPDATE_CLIENTS);
                }
            }
        }
        // 줄기는 수관을 뚫고 맨 윗층까지, 끝에 열매 맺는 매듭
        BlockPos up1 = c.above(), crown = c.above(2);
        if (level.getBlockState(up1).canBeReplaced()) level.setBlock(up1, CraftRegistry.STORY_TRUNK.get().defaultBlockState(), Block.UPDATE_ALL);
        if (level.getBlockState(crown).canBeReplaced()) level.setBlock(crown, CraftRegistry.STORY_CROWN.get().defaultBlockState(), Block.UPDATE_ALL);
        level.sendParticles(ParticleTypes.CLOUD, c.getX() + 0.5, c.getY() + 0.5, c.getZ() + 0.5, 80, 4.0, 1.5, 4.0, 0.02);
        level.playSound(null, c, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 2.0f, 0.6f);
    }

    @Override
    protected void saveAdditional(ValueOutput out) {
        super.saveAdditional(out);
        out.putInt("Age", this.age);
        out.putInt("Height", this.height);
        out.putInt("Top", this.top);
    }

    @Override
    protected void loadAdditional(ValueInput in) {
        super.loadAdditional(in);
        this.age = in.getIntOr("Age", 0);
        this.height = in.getIntOr("Height", 0);
        this.top = in.getIntOr("Top", 0);
    }
}
