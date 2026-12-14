import com.example.animalfolklore.folkgear.client.BoneWingsGeometry;
import com.example.animalfolklore.folkgear.client.BoneWingsModel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.player.PlayerModel;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

/**
 * 등 날개 장식 오프라인 렌더 (CI). 게임 화면이 아니라, 컴파일된 진짜 모델(바닐라 PlayerModel·갑옷 모델·BoneWingsModel)을
 * 바닐라와 같은 PoseStack 변환으로 굴려 소프트웨어로 그린다. 조명·렌더 타입·셰이더는 게임과 다르다.
 * 출력: 정지 화면 + 프레임(접힘→펼침, 갑옷 걷기·달리기·웅크리기) + 날개가 갑옷 팔·몸통을 뚫는지 검사 기록.
 * java WingShots <우리 텍스처 폴더> <출력 폴더>
 */
public final class WingShots {
    static final int W = 480, H = 480;
    static final float PPB = 150f;                // 1블록 = 150픽셀
    static String texDir;
    static PrintWriter log;

    record Poly(float[][] v, BufferedImage tex) {}   // v[i] = {x, y, z (월드, 블록), u, v}

    // ---------------------------------------------------------------- 모델
    static PlayerModel player;
    static HumanoidModel<?> armor;
    static BoneWingsModel demon, dragon;
    static BufferedImage steve, iron, demonTex, dragonTex;

    public static void main(String[] args) throws Exception {
        texDir = args[0];
        File out = new File(args[1]);
        out.mkdirs();
        log = new PrintWriter(new File(out, "wingshots.txt"), "UTF-8");
        player = new PlayerModel(LayerDefinition.create(PlayerModel.createMesh(CubeDeformation.NONE, false), 64, 64).bakeRoot(), false);
        try {
            java.lang.reflect.Method m = HumanoidModel.class.getMethod("createMesh", CubeDeformation.class, float.class);
            MeshDefinition mesh = (MeshDefinition) m.invoke(null, new CubeDeformation(1.0F), 0.0F);
            armor = new HumanoidModel<>(LayerDefinition.create(mesh, 64, 32).bakeRoot());
        } catch (Throwable t) {
            log.println("armor model: " + t);
        }
        demon = BoneWingsModel.demon(BoneWingsGeometry.demon().bakeRoot());
        dragon = BoneWingsModel.dragon(BoneWingsGeometry.dragon().bakeRoot());
        steve = res("assets/minecraft/textures/entity/player/wide/steve.png");
        iron = res("assets/minecraft/textures/entity/equipment/humanoid/iron.png");
        demonTex = ImageIO.read(new File(texDir, "wings/demon.png"));
        dragonTex = ImageIO.read(new File(texDir, "wings/dragon.png"));
        log.println("steve " + (steve != null) + " iron " + (iron != null) + " armor model " + (armor != null));

        for (String kind : new String[]{"demon", "dragon"}) {
            BoneWingsModel wm = kind.equals("demon") ? demon : dragon;
            BufferedImage wt = kind.equals("demon") ? demonTex : dragonTex;
            // 정지 화면: 접힘 측면·후면·후측면, 펼침 후면, 갑옷 입고 접힘 측면
            shot(out, kind + "_fold_side", wm, wt, 0f, 0f, 0f, 0f, false, false, 90f, 8f, 1f);
            shot(out, kind + "_fold_back", wm, wt, 0f, 0f, 0f, 0f, false, false, 0f, 12f, 1f);
            shot(out, kind + "_fold_back34", wm, wt, 0f, 0f, 0f, 0f, false, false, 38f, 18f, 1f);
            shot(out, kind + "_spread_back", wm, wt, 1f, 0f, 0f, 0f, false, false, 0f, 10f, 0.72f);
            shot(out, kind + "_armor_fold_side", wm, wt, 0f, 0f, 0f, 0f, false, true, 90f, 8f, 1f);
            shot(out, kind + "_armor_fold_back34", wm, wt, 0f, 0f, 0f, 0f, false, true, 38f, 18f, 1f);
            // 접힘 → 펼침 → 접힘 (72장, 24fps 로 3초)
            for (int i = 0; i < 72; i++) {
                float o = i < 10 ? 0f : i < 34 ? smooth((i - 10) / 24f) : i < 48 ? 1f : 1f - smooth((i - 48) / 24f);
                shot(out, String.format("%s_open_%03d", kind, i), wm, wt, o, 0f, 0f, i, false, false, 30f, 14f, 0.78f);
            }
            // 갑옷 입고 걷기·달리기·웅크려 걷기 (각 40장, 20fps)
            int hits = 0;
            for (int i = 0; i < 40; i++) hits += shot(out, String.format("%s_walk_%03d", kind, i), wm, wt, 0f, i * 0.55f, 0.55f, i, false, true, 65f, 10f, 0.85f);
            log.println(kind + " walk: 팔·몸통 침범 점 " + hits);
            hits = 0;
            for (int i = 0; i < 40; i++) hits += shot(out, String.format("%s_run_%03d", kind, i), wm, wt, 0f, i * 0.95f, 1.0f, i, false, true, 65f, 10f, 0.85f);
            log.println(kind + " run: 팔·몸통 침범 점 " + hits);
            hits = 0;
            for (int i = 0; i < 40; i++) hits += shot(out, String.format("%s_crouch_%03d", kind, i), wm, wt, 0f, i * 0.3f, 0.3f, i, true, true, 65f, 10f, 0.85f);
            log.println(kind + " crouch: 팔·몸통 침범 점 " + hits);
        }
        log.close();
    }

    static float[] lerp(float[] a, float[] b, float t) {
        float[] r = new float[a.length];
        for (int i = 0; i < a.length; i++) r[i] = a[i] + (b[i] - a[i]) * t;
        return r;
    }

    static float smooth(float t) {
        t = Math.max(0f, Math.min(1f, t));
        return t * t * (3f - 2f * t);
    }

    static BufferedImage res(String path) {
        try (InputStream in = WingShots.class.getClassLoader().getResourceAsStream(path)) {
            return in == null ? null : ImageIO.read(in);
        } catch (Exception e) {
            return null;
        }
    }

    // ---------------------------------------------------------------- 자세 (HumanoidModel.setupAnim 의 걷기·웅크리기 식)
    static final java.util.Map<ModelPart, net.minecraft.client.model.geom.PartPose> INIT = new java.util.IdentityHashMap<>();

    static void posePlayer(HumanoidModel<?> m, float pos, float speed, boolean crouch) {
        for (ModelPart p : new ModelPart[]{m.head, m.hat, m.body, m.rightArm, m.leftArm, m.rightLeg, m.leftLeg}) {
            net.minecraft.client.model.geom.PartPose init = INIT.computeIfAbsent(p, ModelPart::storePose);
            p.loadPose(init);
        }
        float c = (float) Math.cos(pos * 0.6662F);
        m.rightArm.xRot = (float) Math.cos(pos * 0.6662F + Math.PI) * 2.0F * speed * 0.5F;
        m.leftArm.xRot = c * 2.0F * speed * 0.5F;
        m.rightArm.zRot = 0f;
        m.leftArm.zRot = 0f;
        m.rightLeg.xRot = c * 1.4F * speed;
        m.leftLeg.xRot = (float) Math.cos(pos * 0.6662F + Math.PI) * 1.4F * speed;
        if (crouch) {
            m.body.xRot = 0.5F;
            m.rightArm.xRot += 0.4F;
            m.leftArm.xRot += 0.4F;
            m.rightLeg.z += 4.0F;
            m.leftLeg.z += 4.0F;
            m.head.y += 4.2F;
            m.body.y += 3.2F;
            m.leftArm.y += 3.2F;
            m.rightArm.y += 3.2F;
            m.rightLeg.y += 0.2F;
            m.leftLeg.y += 0.2F;
        }
    }

    // ---------------------------------------------------------------- 한 장
    /** @return 날개 점 중 갑옷 팔·몸통 상자 안에 든 수 (갑옷 있을 때) */
    static int shot(File out, String name, BoneWingsModel wm, BufferedImage wt, float open, float walkPos, float walkSpeed, float age,
                    boolean crouch, boolean withArmor, float yawDeg, float pitchDeg, float zoom) throws Exception {
        posePlayer(player, walkPos, walkSpeed, crouch);
        if (armor != null) {
            posePlayer(armor, walkPos, walkSpeed, crouch);
            armor.head.visible = false;
            armor.hat.visible = false;
            armor.rightLeg.visible = false;
            armor.leftLeg.visible = false;
        }
        wm.body.loadPose(player.body.storePose());
        wm.pose(open, withArmor ? 1.0F : 0.0F, walkPos, walkSpeed, age, crouch, false);

        List<Poly> polys = new ArrayList<>();
        add(polys, player.root(), steve);
        List<float[][]> boxes = new ArrayList<>(), bodyBox = new ArrayList<>();
        if (withArmor && armor != null) {
            add(polys, armor.root(), iron);
            collectBoxes(armor.body, bodyBox);
            collectBoxes(armor.rightArm, boxes);
            collectBoxes(armor.leftArm, boxes);
        }
        List<float[]> wingPts = new ArrayList<>();
        int before = polys.size();
        add(polys, wm.root(), wt);
        int tw = wt.getWidth(), th = wt.getHeight();
        for (int i = before; i < polys.size(); i++) {
            float[][] v = polys.get(i).v;
            if (v.length != 4) continue;
            // 면 위를 7×7 로 짚어, 텍스처가 비어 있지 않은 곳만 (실제로 보이는 날개 부분)
            for (int a = 0; a <= 6; a++) for (int c = 0; c <= 6; c++) {
                float fu = a / 6f, fv = c / 6f;
                float[] top = lerp(v[0], v[1], fu), bot = lerp(v[3], v[2], fu), p = lerp(top, bot, fv);
                int tx = Math.min(tw - 1, Math.max(0, (int) (p[3] * tw))), ty = Math.min(th - 1, Math.max(0, (int) (p[4] * th)));
                if ((wt.getRGB(tx, ty) >>> 24) < 26) continue;
                wingPts.add(p);
            }
        }
        int armHits = 0, bodyHits = 0;
        float deepest = 0f;
        for (float[] p : wingPts) {
            for (float[][] b : boxes) if (inside(b, p)) { armHits++; break; }
            for (float[][] b : bodyBox) {
                if (!inside(b, p)) continue;
                // 등판에 1.2픽셀까지 박힌 뿌리(견갑골 받침)는 일부러 그런 것 → 더 깊이 들어간 것만 센다
                float depth = backDepth(b, p) * 16f;
                deepest = Math.max(deepest, depth);
                if (depth > 1.2f) bodyHits++;
            }
        }
        if (withArmor) log.println(String.format("%s 팔 침범 %d · 몸통 깊이 침범 %d · 가장 깊이 %.2fpx", name, armHits, bodyHits, deepest));
        int hits = armHits + bodyHits;
        render(polys, new File(out, name + ".png"), yawDeg, pitchDeg, zoom);
        return hits;
    }

    /** 모델 전체를 바닐라 LivingEntityRenderer 처럼 (scale -1,-1,1 · 위로 1.501) 월드로 옮겨 다각형을 모은다. */
    static void add(List<Poly> polys, ModelPart root, BufferedImage tex) {
        PoseStack pose = new PoseStack();
        pose.scale(-1.0F, -1.0F, 1.0F);
        pose.translate(0.0F, -1.501F, 0.0F);
        root.visit(pose, (p, path, index, cube) -> {
            Matrix4f m = p.pose();
            for (ModelPart.Polygon poly : cube.polygons) {
                ModelPart.Vertex[] vs = poly.vertices();
                float[][] q = new float[vs.length][];
                for (int i = 0; i < vs.length; i++) {
                    Vector3f w = m.transformPosition(vs[i].worldX(), vs[i].worldY(), vs[i].worldZ(), new Vector3f());
                    q[i] = new float[]{w.x, w.y, w.z, vs[i].u(), vs[i].v()};
                }
                polys.add(new Poly(q, tex));
            }
        });
    }

    /** 부위의 상자들을 (역변환 행렬, 최소·최대) 로 모은다. */
    static void collectBoxes(ModelPart part, List<float[][]> boxes) {
        if (!part.visible) return;
        PoseStack pose = new PoseStack();
        pose.scale(-1.0F, -1.0F, 1.0F);
        pose.translate(0.0F, -1.501F, 0.0F);
        part.translateAndRotate(pose);
        Matrix4f inv = new Matrix4f(pose.last().pose()).invert();
        part.visit(new PoseStack(), (p, path, index, cube) -> {
            float[] mm = new float[16];
            inv.get(mm);
            // 갑옷 판은 1픽셀 부풀어 있다 (CubeDeformation 1.0) — 정점에서 범위를 잰다
            float x0 = 1e9f, y0 = 1e9f, z0 = 1e9f, x1 = -1e9f, y1 = -1e9f, z1 = -1e9f;
            for (ModelPart.Polygon poly : cube.polygons) for (ModelPart.Vertex v : poly.vertices()) {
                x0 = Math.min(x0, v.worldX()); x1 = Math.max(x1, v.worldX());
                y0 = Math.min(y0, v.worldY()); y1 = Math.max(y1, v.worldY());
                z0 = Math.min(z0, v.worldZ()); z1 = Math.max(z1, v.worldZ());
            }
            boxes.add(new float[][]{mm, {x0, y0, z0, x1, y1, z1}});
        });
    }

    /** 상자 뒤판(+z)에서 안쪽으로 들어간 거리 (블록). */
    static float backDepth(float[][] b, float[] p) {
        Vector3f l = new Matrix4f().set(b[0]).transformPosition(p[0], p[1], p[2], new Vector3f());
        return b[1][5] - l.z;
    }

    static boolean inside(float[][] b, float[] p) {
        Matrix4f inv = new Matrix4f().set(b[0]);
        Vector3f l = inv.transformPosition(p[0], p[1], p[2], new Vector3f());
        float e = 0.2f / 16f;   // 0.2픽셀 안쪽만 침범으로 센다 (맞닿음은 제외)
        float[] r = b[1];
        return l.x > r[0] + e && l.x < r[3] - e && l.y > r[1] + e && l.y < r[4] - e && l.z > r[2] + e && l.z < r[5] - e;
    }

    // ---------------------------------------------------------------- 그리기
    static void render(List<Poly> polys, File file, float yawDeg, float pitchDeg, float zoom) throws Exception {
        Matrix4f cam = new Matrix4f().rotateX((float) Math.toRadians(pitchDeg)).rotateY((float) Math.toRadians(yawDeg));
        BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
        int bg = 0xFFD6D0CC;
        for (int y = 0; y < H; y++) for (int x = 0; x < W; x++) img.setRGB(x, y, bg);
        float[] zbuf = new float[W * H];
        java.util.Arrays.fill(zbuf, Float.NEGATIVE_INFINITY);
        Vector3f light = new Vector3f(-0.45f, 0.75f, 0.5f).normalize();
        float ppb = PPB * zoom;
        Vector3f center = cam.transformPosition(new Vector3f(0, 1.05f, 0), new Vector3f());
        for (Poly pl : polys) {
            float[][] q = pl.v;
            if (q.length < 3) continue;
            float[][] s = new float[q.length][];
            for (int i = 0; i < q.length; i++) {
                Vector3f c = cam.transformPosition(new Vector3f(q[i][0], q[i][1], q[i][2]), new Vector3f());
                s[i] = new float[]{W / 2f + (c.x - center.x) * ppb, H / 2f - (c.y - center.y) * ppb, c.z, q[i][3], q[i][4]};
            }
            Vector3f a = new Vector3f(q[0][0], q[0][1], q[0][2]), b = new Vector3f(q[1][0], q[1][1], q[1][2]), c = new Vector3f(q[2][0], q[2][1], q[2][2]);
            Vector3f n = new Vector3f(b).sub(a).cross(new Vector3f(c).sub(a));
            float shade = 1f;
            if (n.lengthSquared() > 1e-14) shade = 0.62f + 0.38f * Math.abs(n.normalize().dot(light));
            for (int t = 1; t + 1 < s.length; t++) raster(img, zbuf, s[0], s[t], s[t + 1], pl.tex, shade);
        }
        ImageIO.write(img, "png", file);
    }

    static void raster(BufferedImage img, float[] zbuf, float[] a, float[] b, float[] c, BufferedImage tex, float shade) {
        double area = (b[0] - a[0]) * (c[1] - a[1]) - (c[0] - a[0]) * (b[1] - a[1]);
        if (Math.abs(area) < 1e-9 || tex == null) return;
        int tw = tex.getWidth(), th = tex.getHeight();
        int x0 = Math.max(0, (int) Math.floor(Math.min(a[0], Math.min(b[0], c[0]))));
        int x1 = Math.min(W - 1, (int) Math.ceil(Math.max(a[0], Math.max(b[0], c[0]))));
        int y0 = Math.max(0, (int) Math.floor(Math.min(a[1], Math.min(b[1], c[1]))));
        int y1 = Math.min(H - 1, (int) Math.ceil(Math.max(a[1], Math.max(b[1], c[1]))));
        for (int y = y0; y <= y1; y++) for (int x = x0; x <= x1; x++) {
            double px = x + 0.5, py = y + 0.5;
            double w0 = ((b[0] - px) * (c[1] - py) - (c[0] - px) * (b[1] - py)) / area;
            double w1 = ((c[0] - px) * (a[1] - py) - (a[0] - px) * (c[1] - py)) / area;
            double w2 = 1 - w0 - w1;
            if (w0 < -1e-6 || w1 < -1e-6 || w2 < -1e-6) continue;
            float z = (float) (w0 * a[2] + w1 * b[2] + w2 * c[2]);
            int idx = y * W + x;
            if (z <= zbuf[idx]) continue;
            double u = w0 * a[3] + w1 * b[3] + w2 * c[3], v = w0 * a[4] + w1 * b[4] + w2 * c[4];
            int tx = Math.floorMod((int) Math.floor(u * tw), tw), ty = Math.floorMod((int) Math.floor(v * th), th);
            int argb = tex.getRGB(tx, ty);
            if ((argb >>> 24) < 26) continue;
            zbuf[idx] = z;
            int r = (int) (((argb >> 16) & 255) * shade), g = (int) (((argb >> 8) & 255) * shade), bl = (int) ((argb & 255) * shade);
            img.setRGB(x, y, 0xFF000000 | (r << 16) | (g << 8) | bl);
        }
    }
}
