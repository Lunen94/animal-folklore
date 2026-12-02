import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import javax.imageio.ImageIO;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.state.BlockState;

/** 위그드라실 단면도 (게임과 무관, CI 확인용): YggdrasilPiece의 block(...)을 그대로 불러 칸마다 지도 색으로 칠한다. */
public class StructSection {
    static Object piece;
    static Method block;
    static final int F = 64, S = 4;

    static int color(int dx, int dy, int dz) {
        double r = Math.sqrt(dx * dx + dz * dz), ang = Math.atan2(dz, dx);
        try {
            BlockState st = (BlockState) block.invoke(piece, dx, dy, dz, r, ang, null, null);
            if (st == null) return dy <= 0 ? 0x5a2f2f : 0x8a5a5a;          // 손대지 않은 네더 땅
            if (st.isAir()) return 0xf4f0ea;
            int c = st.getMapColor(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).col;
            return c == 0 ? 0xff00ff : c;
        } catch (Throwable t) {
            return 0xffd700;                                                  // 모드 블록(제단·보금자리 돌)
        }
    }

    static void save(BufferedImage img, String name) throws Exception {
        ImageIO.write(img, "png", new File(name));
    }

    public static void main(String[] args) throws Exception {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        Class<?> cls = Class.forName("com.example.animalfolklore.norse.ygg.YggdrasilPiece");
        Field uf = Class.forName("sun.misc.Unsafe").getDeclaredField("theUnsafe");
        uf.setAccessible(true);
        Object unsafe = uf.get(null);
        piece = unsafe.getClass().getMethod("allocateInstance", Class.class).invoke(unsafe, cls);
        Field fc = cls.getDeclaredField("c"); fc.setAccessible(true); fc.set(piece, new BlockPos(0, F, 0));
        Field ft = cls.getDeclaredField("top"); ft.setAccessible(true); ft.setInt(piece, Math.min(F + 72, 112));
        Method plan = cls.getDeclaredMethod("plan"); plan.setAccessible(true); plan.invoke(piece);
        block = cls.getDeclaredMethod("block", int.class, int.class, int.class, double.class, double.class,
                net.minecraft.world.level.WorldGenLevel.class, BlockPos.class);
        block.setAccessible(true);
        String out = args[0];
        int R = 62, y0 = -44, y1 = 121 - F;
        // 옆 단면 (z = 0): 동서, 위아래
        BufferedImage side = new BufferedImage((2 * R + 1) * S, (y1 - y0 + 1) * S, BufferedImage.TYPE_INT_RGB);
        BufferedImage front = new BufferedImage((2 * R + 1) * S, (y1 - y0 + 1) * S, BufferedImage.TYPE_INT_RGB);
        Graphics2D gs = side.createGraphics(), gf = front.createGraphics();
        for (int a = -R; a <= R; a++) {
            for (int y = y0; y <= y1; y++) {
                gs.setColor(new Color(color(a, y, 0)));
                gs.fillRect((a + R) * S, (y1 - y) * S, S, S);
                gf.setColor(new Color(color(0, y, a)));
                gf.fillRect((a + R) * S, (y1 - y) * S, S, S);
            }
        }
        save(side, out + "/ygg_side.png");
        save(front, out + "/ygg_front.png");
        // 평면: 바닥 (홀 높이 안에서 위에서 내려다본 첫 칸), 우듬지 (맨 위에서), 뿌리 방 (F-30)
        BufferedImage floor = new BufferedImage((2 * R + 1) * S, (2 * R + 1) * S, BufferedImage.TYPE_INT_RGB);
        BufferedImage canopy = new BufferedImage((2 * R + 1) * S, (2 * R + 1) * S, BufferedImage.TYPE_INT_RGB);
        BufferedImage room = new BufferedImage((2 * R + 1) * S, (2 * R + 1) * S, BufferedImage.TYPE_INT_RGB);
        Graphics2D g1 = floor.createGraphics(), g2 = canopy.createGraphics(), g3 = room.createGraphics();
        for (int x = -R; x <= R; x++) {
            for (int z = -R; z <= R; z++) {
                int c1 = 0, c2 = 0;
                for (int y = 27; y >= 0; y--) { int c = color(x, y, z); if (c != 0xf4f0ea) { c1 = c; break; } }
                for (int y = y1; y >= 0; y--) { int c = color(x, y, z); if (c != 0xf4f0ea && c != 0x8a5a5a) { c2 = c; break; } }
                g1.setColor(new Color(c1)); g1.fillRect((x + R) * S, (z + R) * S, S, S);
                g2.setColor(new Color(c2)); g2.fillRect((x + R) * S, (z + R) * S, S, S);
                g3.setColor(new Color(color(x, -30, z))); g3.fillRect((x + R) * S, (z + R) * S, S, S);
            }
        }
        save(floor, out + "/ygg_floor.png");
        save(canopy, out + "/ygg_canopy.png");
        save(room, out + "/ygg_room.png");
        System.out.println("OK ygg sections");
    }
}
