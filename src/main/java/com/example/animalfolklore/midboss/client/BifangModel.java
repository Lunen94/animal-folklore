package com.example.animalfolklore.midboss.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.geo.BifangGeo;
import com.example.animalfolklore.client.geo.BossPose;
import com.example.animalfolklore.client.geo.Parts;
import com.example.animalfolklore.midboss.BifangEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 필방: 푸른 몸에 붉은 무늬, 흰 부리, 다리는 하나. 모양은 tools/boss3d 에서 만든다. */
public class BifangModel extends EntityModel<BifangRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("bifang"), "main");
    private final ModelPart[] wing = new ModelPart[2], outer = new ModelPart[2];   // 오른쪽, 왼쪽
    private final ModelPart[][] prim = new ModelPart[2][6];
    private final ModelPart body, head, jaw, tail, flame, flame1, leg, low, foot;
    private final ModelPart[] neck, crest, fan;
    private final float bodyY, legY;

    public BifangModel(ModelPart root) {
        super(root);
        String[] sd = {"r", "l"};
        for (int i = 0; i < 2; i++) {
            this.wing[i] = p("wing_" + sd[i]);
            this.outer[i] = p("outer_" + sd[i]);
            for (int k = 0; k < 6; k++) this.prim[i][k] = p("prim" + k + "_" + sd[i]);
        }
        this.body = p("body");
        this.head = p("head");
        this.jaw = p("jaw");
        this.tail = p("tail");
        this.flame = p("flame");
        this.flame1 = p("flame1");
        this.leg = p("leg0");
        this.low = p("low0");
        this.foot = p("foot0");
        this.neck = Parts.chain(root, BifangGeo.PATHS, "neck");
        this.crest = Parts.chain(root, BifangGeo.PATHS, "crest");
        this.fan = Parts.chain(root, BifangGeo.PATHS, "fan");
        this.bodyY = this.body.y;
        this.legY = this.leg.y;
    }

    /** 날개 한 쌍. up·outer 양수 = 끝이 위로, sweep = 뒤로 젖힘, fold 0→1 = 몸에 접는다. */
    private void wings(float up, float outer, float sweep, float tip, float fold) {
        for (int i = 0; i < 2; i++) {
            float sd = i == 0 ? 1.0f : -1.0f;
            this.wing[i].zRot = sd * up * (1 - fold);
            this.wing[i].yRot = sd * Mth.lerp(fold, sweep, 1.5f);
            this.wing[i].xRot = -1.45f * fold;
            this.outer[i].zRot = sd * outer * (1 - fold);
            this.outer[i].yRot = sd * Mth.lerp(fold, sweep * 0.4f, 0.12f);
            this.outer[i].xScale = 1.0f - 0.38f * fold;
            for (int k = 0; k < 6; k++) {
                this.prim[i][k].zRot += sd * (tip + k * 0.025f) * (1 - fold);
                this.prim[i][k].yRot *= 1.0f - 0.55f * fold;
            }
        }
    }

    /** 목: 첫 마디 base, 나머지 세 마디가 bend 씩 굽고, 머리는 head. */
    private void neckCurve(float base, float bend, float head) {
        this.neck[0].xRot += base;
        for (int i = 1; i < this.neck.length; i++) this.neck[i].xRot += bend;
        this.head.xRot += head;
    }

    /** 외다리로 선다: 엉덩이 높이 hip 에서 발이 땅에 닿게 무릎을 굽힌다. */
    private void standOn(float hip, float hop) {
        float a = this.low.y, b = this.foot.y, dy = Mth.clamp(24.0f - 1.2f - hip - 1.5f * hop, 1.5f, a + b - 0.02f);
        float up = -(float) Math.acos(Mth.clamp((a * a + dy * dy - b * b) / (2 * a * dy), -1, 1)), knee = Mth.PI - (float) Math.acos(Mth.clamp((a * a + b * b - dy * dy) / (2 * a * b), -1, 1));
        this.leg.y = hip;
        this.leg.xRot += -up;                         // 새의 무릎은 뒤로 꺾인다
        this.low.xRot += -knee;
        this.foot.xRot += up + knee;
    }

    private ModelPart p(String name) {
        return Parts.find(this.root(), BifangGeo.PATHS, name);
    }

    public static LayerDefinition createBodyLayer() {
        return BifangGeo.layer();
    }

    @Override
    public void setupAnim(BifangRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks;
        float age = s.stateAge, yaw = Mth.clamp(s.yRot, -60, 60) * Mth.DEG_TO_RAD, open = 0.0f, hot = 0.0f;
        int st = s.state;
        boolean seat = st == BifangEntity.SIT || st == BifangEntity.WAKE, landed = st == BifangEntity.LANDED, fly = s.flying && !landed && !seat;
        if (seat) {                                   // 제단을 감싸고 앉음 → 깨어나며 날개를 하늘로 편다
            float k = st == BifangEntity.WAKE ? BossPose.ease(age / 20.0f) : 0.0f;
            this.body.y += 10.0f - 1.5f * k;
            this.body.xRot += -0.1f - 0.4f * k;
            this.leg.visible = false;
            this.neckCurve(0.55f, -0.35f - 0.1f * k, 0.65f - 0.05f * k);
            this.head.yRot += yaw * 0.4f;
            this.wings(Mth.lerp(k, -0.75f, 0.95f), Mth.lerp(k, -0.9f, 0.35f), Mth.lerp(k, -0.85f, 0.1f), 0.1f * k + Mth.sin(t * 0.9f) * 0.05f * k, 0.0f);
            open = 0.6f * k;
            hot = k;
            this.tail.xRot += 0.15f + Mth.sin(t * 0.05f) * 0.04f + 0.4f * k;
        } else if (!fly) {                            // 한 발로 선다. 걸을 때는 콩콩 뛴다
            float hop = Math.max(0.0f, Mth.sin(s.walkAnimationPos * 0.66f)) * Math.min(1.0f, s.walkAnimationSpeed * 1.5f), crouch = landed ? 1.0f - BossPose.ease((age - 6.0f) / 18.0f) : 0.0f;
            this.body.y += -2.2f * hop + 4.5f * crouch;
            this.body.xRot += -0.25f + 0.1f * hop + 0.2f * crouch;
            this.neckCurve(0.8f + Mth.sin(t * 0.06f) * 0.04f + 0.3f * crouch, -0.27f, 0.3f - 0.2f * crouch);
            this.head.yRot += yaw * 0.7f;
            this.standOn(this.body.y + 3.0f - this.bodyY + this.legY, hop);
            if (landed) this.wings(-0.45f - 0.25f * crouch, -0.3f, 0.1f, -0.1f, 0.0f);
            else this.wings(0, 0, 0, 0, 1.0f - 0.25f * hop);
            this.tail.xRot += Mth.sin(t * 0.1f) * 0.06f;
            hot = crouch;
        } else {                                      // 날기
            float speed = st == BifangEntity.EMBERS ? 0.8f : 0.4f, flap = Mth.sin(t * speed), lag = Mth.sin(t * speed - 0.9f), lag2 = Mth.sin(t * speed - 1.6f);
            float n0 = 1.15f, n1 = 0.1f, h = -1.45f, legx = 1.35f, body = 0.05f;
            float up = 0.1f + flap * 0.55f, out = lag * 0.45f, sweep = 0.12f;
            switch (st) {
                case BifangEntity.DIVE -> {           // 외발을 앞으로 내뻗고 내리꽂는다
                    float k = BossPose.ease(age / 10.0f);
                    body = -0.55f * k;
                    sweep = 0.12f + 0.55f * k;
                    up = Mth.lerp(k, up, 0.6f);
                    out = Mth.lerp(k, out, 0.15f);
                    legx = Mth.lerp(k, 1.35f, 0.25f);
                    n0 = 0.9f;
                    h = Mth.lerp(k, h, -0.65f);
                    hot = k;
                }
                case BifangEntity.BREATH -> {         // 목을 당겼다가 뻗어 불바람을 분다
                    float in = BossPose.ease(age / 12.0f), o = BossPose.ease((age - 16.0f) / 4.0f);
                    n0 += -0.75f * in * (1 - o) + 0.15f * o;
                    n1 += -0.3f * in * (1 - o);
                    h += 0.95f * in * (1 - o) + 0.4f * o;
                    open = 0.15f * in + 0.5f * o;
                    body = -0.3f * in;
                    hot = in;
                }
                case BifangEntity.CRY, BifangEntity.PILLAR -> {   // 고개를 쳐들고 운다
                    float k = BossPose.ease(age / 8.0f);
                    body = -0.55f * k;
                    n0 -= 0.75f * k;
                    n1 -= 0.15f * k;
                    h += 0.1f * k;
                    open = 0.65f * k;
                    up += 0.35f * k;
                    hot = k;
                }
                case BifangEntity.GLIDE -> {          // 날개를 곧게 펴고 스쳐 난다
                    up = 0.08f + 0.05f * Mth.sin(t * 0.3f);
                    out = 0.06f;
                    this.body.zRot += Mth.sin(t * 0.12f) * 0.15f;
                    hot = 0.6f;
                }
                case BifangEntity.EMBERS -> {
                    body = -0.35f;
                    up += 0.3f;
                    hot = 0.7f;
                }
                default -> { }
            }
            this.body.xRot += body;
            this.body.y += -flap * 0.8f;
            this.neckCurve(n0 - body * 0.6f, n1 / 2, h);
            this.head.yRot += yaw * 0.3f;
            this.wings(up, out, sweep, lag2 * 0.3f, 0.0f);
            this.leg.y = this.legY - 1.0f;
            this.leg.xRot += legx;
            this.low.xRot += 0.3f;
            this.foot.xRot += 0.9f;
            this.tail.xRot += -0.3f + Mth.sin(t * 0.25f) * 0.08f;
        }
        this.jaw.xRot += open;
        for (int i = 0; i < this.crest.length; i++) {
            this.crest[i].yScale = 1.0f + 0.14f * Mth.sin(t * 0.37f + i * 1.7f) + 0.5f * hot;
            this.crest[i].xRot += Mth.sin(t * 0.23f + i) * 0.08f;
        }
        this.flame.zScale = 1.0f + 0.15f * Mth.sin(t * 0.33f) + 0.6f * hot;
        this.flame1.zScale = 1.0f + 0.2f * Mth.sin(t * 0.41f + 1.0f) + 0.5f * hot;
        this.flame.yRot += Mth.sin(t * 0.2f) * 0.12f;
        for (int i = 0; i < this.fan.length; i++) this.fan[i].yRot *= 1.0f + 0.8f * hot;
    }
}
