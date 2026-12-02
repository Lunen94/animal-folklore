package com.example.animalfolklore.dev;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * 개발용 (-Danimalfolklore.dev=true 일 때만 등록): /afsection x y z r — 그 둘레를 지도 색으로 칠한 단면도
 * (동서 세로·남북 세로·바닥 평면·위에서 본 평면)를 서버 폴더 sections/에 PNG로 남긴다. CI에서 구조물 모양을 눈으로 확인하는 데 쓴다.
 */
public final class DevSection {
    private DevSection() {}

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("afsection").requires(s -> s.hasPermission(2))
                .then(Commands.argument("x", IntegerArgumentType.integer()).then(Commands.argument("y", IntegerArgumentType.integer())
                        .then(Commands.argument("z", IntegerArgumentType.integer()).then(Commands.argument("r", IntegerArgumentType.integer(4, 96))
                                .then(Commands.argument("name", com.mojang.brigadier.arguments.StringArgumentType.word()).executes(c -> {
                                    ServerLevel level = c.getSource().getLevel();
                                    int x = IntegerArgumentType.getInteger(c, "x"), y = IntegerArgumentType.getInteger(c, "y"), z = IntegerArgumentType.getInteger(c, "z");
                                    int r = IntegerArgumentType.getInteger(c, "r");
                                    String name = com.mojang.brigadier.arguments.StringArgumentType.getString(c, "name");
                                    try {
                                        dump(level, new BlockPos(x, y, z), r, name);
                                        c.getSource().sendSuccess(() -> Component.literal("afsection ok " + name), true);
                                    } catch (Exception e) {
                                        c.getSource().sendFailure(Component.literal("afsection failed " + e));
                                    }
                                    return 1;
                                })))))));
    }

    private static int col(ServerLevel level, BlockPos p) {
        BlockState s = level.getBlockState(p);
        if (s.isAir()) return 0xF4F0EA;
        if (!s.getFluidState().isEmpty() && s.getFluidState().is(net.minecraft.tags.FluidTags.LAVA)) return 0xFF6A00;
        int c = s.getMapColor(level, p).col;
        return c == 0 ? 0xFF00FF : c;
    }

    private static void dump(ServerLevel level, BlockPos c, int r, String name) throws Exception {
        int minY = level.getMinY(), maxY = Math.min(level.getMaxY(), c.getY() + 80);
        int lowY = Math.max(minY, c.getY() - 50), h = maxY - lowY + 1, w = 2 * r + 1, S = 3;
        new File("sections").mkdirs();
        BufferedImage ew = new BufferedImage(w * S, h * S, BufferedImage.TYPE_INT_RGB), ns = new BufferedImage(w * S, h * S, BufferedImage.TYPE_INT_RGB);
        BufferedImage floor = new BufferedImage(w * S, w * S, BufferedImage.TYPE_INT_RGB), top = new BufferedImage(w * S, w * S, BufferedImage.TYPE_INT_RGB);
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int a = -r; a <= r; a++) {
            for (int y = lowY; y <= maxY; y++) {
                fill(ew, (a + r) * S, (maxY - y) * S, S, col(level, p.set(c.getX() + a, y, c.getZ())));
                fill(ns, (a + r) * S, (maxY - y) * S, S, col(level, p.set(c.getX(), y, c.getZ() + a)));
            }
            for (int b = -r; b <= r; b++) {
                int f = 0, t = 0;
                for (int y = c.getY() + 27; y >= c.getY(); y--) { int k = col(level, p.set(c.getX() + a, y, c.getZ() + b)); if (k != 0xF4F0EA) { f = k; break; } }
                for (int y = maxY; y >= c.getY(); y--) { int k = col(level, p.set(c.getX() + a, y, c.getZ() + b)); if (k != 0xF4F0EA) { t = k; break; } }
                fill(floor, (a + r) * S, (b + r) * S, S, f);
                fill(top, (a + r) * S, (b + r) * S, S, t);
            }
        }
        ImageIO.write(ew, "png", new File("sections/" + name + "_side_ew.png"));
        ImageIO.write(ns, "png", new File("sections/" + name + "_side_ns.png"));
        ImageIO.write(floor, "png", new File("sections/" + name + "_floor.png"));
        ImageIO.write(top, "png", new File("sections/" + name + "_top.png"));
    }

    private static void fill(BufferedImage img, int x, int y, int s, int rgb) {
        for (int i = 0; i < s; i++) for (int j = 0; j < s; j++) img.setRGB(x + i, y + j, rgb);
    }
}
