package com.example.animalfolklore.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 던전 입구용 네모 나선 계단 (안 5x5, 가운데 3x3 기둥, 둘레 16칸을 한 칸에 한 단씩 내려간다).
 * 수직 통로 대신 써서 떨어져 다치지 않게 한다. 좌표는 계단 굴 가운데 기준.
 */
public final class SpiralStair {
    private SpiralStair() {}

    /** 둘레 16칸 (한 바퀴): 남서 → 남동 → 북동 → 북서. */
    public static final int[][] PATH = {{-2, 2}, {-1, 2}, {0, 2}, {1, 2}, {2, 2}, {2, 1}, {2, 0}, {2, -1}, {2, -2}, {1, -2}, {0, -2}, {-1, -2}, {-2, -2}, {-2, -1}, {-2, 0}, {-2, 1}};

    /** 둘레 칸 번호 (둘레가 아니면 -1). */
    public static int index(int dx, int dz) {
        for (int i = 0; i < 16; i++) if (PATH[i][0] == dx && PATH[i][1] == dz) return i;
        return -1;
    }

    /** 위층 바닥이 topY 일 때 i 번째 계단의 높이 (첫 계단이 topY - 1). */
    public static int stepY(int topY, int i) {
        return topY - 1 - i;
    }

    /** 둘레 칸 p 에서 높이 y 가 계단 자리인가. */
    public static boolean isStep(int topY, int p, int y) {
        return y < topY && Math.floorMod(topY - 1 - y - p, 16) == 0;
    }

    /** 위층 바닥에서 계단으로 들어가는 구멍 (첫 세 칸: 셋째 단으로 내려설 때 머리가 바닥에 닿지 않게). */
    public static boolean isOpening(int dx, int dz) {
        int p = index(dx, dz);
        return p >= 0 && p <= 2;
    }

    /** 칸 p 의 계단 블록: 올라가는 쪽(한 칸 앞 계단 방향)을 향한다. */
    public static BlockState step(BlockState stairs, int p) {
        int[] here = PATH[p], prev = PATH[Math.floorMod(p - 1, 16)];
        int ddx = prev[0] - here[0], ddz = prev[1] - here[1];
        Direction d = ddx > 0 ? Direction.EAST : ddx < 0 ? Direction.WEST : ddz > 0 ? Direction.SOUTH : Direction.NORTH;
        if (p == 0) d = Direction.NORTH;      // 첫 계단은 위층 바닥(북쪽 칸)에서 내려선다
        return stairs.setValue(StairBlock.FACING, d);
    }
}
