package com.example.animalfolklore.craft;

import java.util.ArrayList;
import java.util.List;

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

/**
 * 이야기 나무 꼭대기 매듭: 이 나무가 맺은 열매 자리를 기억한다 (나무당 최대 5개).
 * 30초마다, 기억한 열매 중 따였거나 부서진 것을 지우고, 5개보다 적으면 구름잎에 하나를 새로 맺는다.
 * 일반 열매나무처럼 따고 나면 다시 열린다 (사용자 결정 2026-12-20: 5개 맺은 뒤 더 안 열리던 문제).
 * 다른 나무의 열매나 둘레 블록을 세지 않으므로, 나무끼리 붙어 있거나 손이 안 닿는 열매가 있어도 이 나무 몫만 따진다.
 */
public class StoryCrownBlockEntity extends BlockEntity {
    public static final int PERIOD = 600, MAX_FRUIT = 5;
    private int timer;
    private final List<BlockPos> fruits = new ArrayList<>();
    /** 예전 버전 나무: 처음 한 번 둘레의 열매를 이 나무 몫으로 받아들인다. */
    private boolean adopted;

    public StoryCrownBlockEntity(BlockPos pos, BlockState state) {
        super(CraftRegistry.STORY_CROWN_BE.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, StoryCrownBlockEntity be) {
        if (!(level instanceof ServerLevel server) || ++be.timer < PERIOD) return;
        be.timer = 0;
        be.setChanged();
        BlockState fruitState = CraftRegistry.STORY_FRUIT_BLOCK.get().defaultBlockState();
        if (!be.adopted) {   // 예전 나무: 둘레에 이미 달린 열매를 이 나무 몫으로 (최대 5개)
            be.adopted = true;
            BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
            for (int dx = -7; dx <= 7 && be.fruits.size() < MAX_FRUIT; dx++)
                for (int dz = -7; dz <= 7 && be.fruits.size() < MAX_FRUIT; dz++)
                    for (int dy = -6; dy <= 1 && be.fruits.size() < MAX_FRUIT; dy++)
                        if (level.getBlockState(m.set(pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz)).is(fruitState.getBlock())) be.fruits.add(m.immutable());
        }
        be.fruits.removeIf(p -> !level.getBlockState(p).is(fruitState.getBlock()));   // 따였거나 부서진 열매
        if (be.fruits.size() >= MAX_FRUIT) return;
        RandomSource r = level.getRandom();
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        for (int tries = 0; tries < 48; tries++) {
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
            level.setBlock(spot, fruitState.setValue(StoryFruitBlock.HANGING, hang), Block.UPDATE_ALL);
            be.fruits.add(spot);
            server.sendParticles(ParticleTypes.HAPPY_VILLAGER, spot.getX() + 0.5, spot.getY() + 0.5, spot.getZ() + 0.5, 6, 0.3, 0.3, 0.3, 0.0);
            level.playSound(null, spot, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.0f, 1.4f);
            return;
        }
    }

    @Override
    protected void saveAdditional(ValueOutput out) {
        super.saveAdditional(out);
        out.putInt("Timer", this.timer);
        out.putBoolean("Adopted", this.adopted);
        int[] a = new int[this.fruits.size() * 3];
        for (int i = 0; i < this.fruits.size(); i++) {
            BlockPos p = this.fruits.get(i);
            a[i * 3] = p.getX();
            a[i * 3 + 1] = p.getY();
            a[i * 3 + 2] = p.getZ();
        }
        out.putIntArray("Fruits", a);
    }

    @Override
    protected void loadAdditional(ValueInput in) {
        super.loadAdditional(in);
        this.timer = in.getIntOr("Timer", 0);
        this.adopted = in.getBooleanOr("Adopted", false);
        this.fruits.clear();
        in.getIntArray("Fruits").ifPresent(a -> {
            for (int i = 0; i + 2 < a.length; i += 3) this.fruits.add(new BlockPos(a[i], a[i + 1], a[i + 2]));
        });
    }
}
