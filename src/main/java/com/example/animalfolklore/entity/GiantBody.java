package com.example.animalfolklore.entity;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 거대 몹의 몸: 모델 모양에서 뽑은 부위 상자(data/animalfolklore/giant_parts/&lt;id&gt;.json, tools/sizechart가 만든다)로
 * 부위 판정을 붙인다. 겉모습은 SCALE 속성으로 키우고, 본체 상자는 길찾기가 되도록 조금만 키운다.
 * 쓰는 쪽: 생성자에서 {@link #create}, aiStep에서 {@link #tick}, 그리고 getParts·setId·getDefaultDimensions·getAttackBoundingBox를 넘겨준다.
 */
public final class GiantBody {
    /** 본체 상자는 원래 크기의 이 배수까지만 키운다 (나머지는 부위 판정이 맡는다). */
    public static final float BODY_MAX = 2.5f;

    private record Box(float cx, float y0, float cz, float w, float h) {}

    private final Mob owner;
    private final Box[] boxes;
    public final BossPart[] parts;

    private GiantBody(Mob owner, List<Box> boxes) {
        this.owner = owner;
        this.boxes = boxes.toArray(new Box[0]);
        this.parts = new BossPart[this.boxes.length];
        for (int i = 0; i < this.boxes.length; i++) {
            Box b = this.boxes[i];
            this.parts[i] = new BossPart(owner, "giant_" + i, EntityDimensions.scalable(b.w, b.h), 1.0f);
        }
    }

    /** 부위 상자 파일이 있고 몸이 커졌을 때만 만든다. scale = 렌더 배율에 곱해질 SCALE 속성 값. */
    public static @Nullable GiantBody create(Mob owner, String id) {
        float s = owner.getScale();
        if (s <= 1.01f) return null;
        List<Box> raw = load(id, s);
        return raw.isEmpty() ? null : new GiantBody(owner, raw);
    }

    private static List<Box> load(String id, float s) {
        List<Box> out = new ArrayList<>();
        try (InputStream in = GiantBody.class.getResourceAsStream("/data/animalfolklore/giant_parts/" + id + ".json")) {
            if (in == null) return out;
            JsonArray arr = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonArray();
            List<float[]> bs = new ArrayList<>();
            for (JsonElement e : arr) {
                JsonArray b = e.getAsJsonObject().getAsJsonArray("b");
                float[] f = new float[6];
                for (int i = 0; i < 6; i++) f[i] = b.get(i).getAsFloat() * s;
                if (Math.max(f[3] - f[0], Math.max(f[4] - f[1], f[5] - f[2])) < 1.0f) continue;   // 아주 작은 조각은 본체가 맡는다
                bs.add(f);
            }
            bs.sort(Comparator.comparingDouble(f -> -(f[3] - f[0]) * (f[4] - f[1]) * (f[5] - f[2])));
            for (float[] f : bs) {
                float dx = f[3] - f[0], dy = f[4] - f[1], dz = f[5] - f[2];
                // 긴 부위(꼬리·날개·목)는 길이 방향으로 나눠 상자가 부풀지 않게
                boolean alongZ = dz >= dx;
                float lng = Math.max(dx, dz), sht = Math.max(0.8f, Math.min(dx, dz));
                int n = Math.max(1, Math.min(6, Math.round(lng / Math.max(sht, dy * 0.8f))));
                for (int k = 0; k < n; k++) {
                    float t = (k + 0.5f) / n;
                    float cx = alongZ ? (f[0] + f[3]) / 2 : f[0] + dx * t;
                    float cz = alongZ ? f[2] + dz * t : (f[2] + f[5]) / 2;
                    out.add(new Box(cx, f[1], cz, Math.max(sht, lng / n), Math.max(0.8f, dy)));
                }
                if (out.size() >= 16) break;
            }
        } catch (Exception e) {
            out.clear();
        }
        return out;
    }

    /** 부위를 몸 방향에 맞춰 놓는다. 매 틱 부른다. */
    public void tick() {
        double a = Math.toRadians(180.0f - this.owner.yBodyRot);
        double c = Math.cos(a), sn = Math.sin(a);
        Vec3 o = this.owner.position();
        for (int i = 0; i < this.boxes.length; i++) {
            Box b = this.boxes[i];
            double x = b.cx * c + b.cz * sn, z = -b.cx * sn + b.cz * c;
            this.parts[i].moveTo(o.add(x, b.y0, z));
        }
    }

    public void setIds(int id) {
        for (int i = 0; i < this.parts.length; i++) this.parts[i].setId(id + i + 1);
    }

    /** 본체 상자: 원래 크기 × min(배율, BODY_MAX). LivingEntity가 배율을 곱하므로 미리 나눠 둔다. */
    public static EntityDimensions bodyDimensions(EntityDimensions base, float scale) {
        return scale <= BODY_MAX ? base : base.scale(BODY_MAX / scale);
    }

    /** 근접 공격 상자: 본체를 줄인 만큼 옆으로 넓혀 실제 몸 크기에서 닿게. */
    public static AABB attackBox(AABB box, float scale, float baseWidth) {
        if (scale <= BODY_MAX) return box;
        double extra = baseWidth * (scale - BODY_MAX) * 0.5;
        return box.inflate(extra, 0.0, extra);
    }

    public static boolean hurt(Mob owner, ServerLevel level, DamageSource source, float amount) {
        return owner.hurtServer(level, source, amount);
    }
}
