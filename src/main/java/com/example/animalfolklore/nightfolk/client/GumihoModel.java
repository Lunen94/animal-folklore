package com.example.animalfolklore.nightfolk.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.geo.Beast;
import com.example.animalfolklore.client.geo.Drape;
import com.example.animalfolklore.client.geo.GumihoGeo;
import com.example.animalfolklore.client.geo.Human;
import com.example.animalfolklore.client.geo.Parts;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 구미호 (2026-12-27 새 모델): 한 모델에 두 모습. human = 꽃무늬 다홍치마에 연분홍 저고리, 금빛 눈의 미인. 소매에 두 손을 모으고 미끄러지듯 걷는다. fox = 붉은 무늬의 흰 여우, 끝에 푸른 여우불이 타는 네 마디 꼬리 아홉. 렌더러가 0.9배로 줄인다. 모양은 tools/boss3d/early4.py. */
public class GumihoModel extends EntityModel<NightfolkRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("gumiho"), "main");
    private final Human h;
    private final Drape drape;
    private final Beast b;
    private final ModelPart human, fox, earR, earL;
    private final ModelPart[][] tails = new ModelPart[9][];
    private final ModelPart[] fire;

    public GumihoModel(ModelPart root) {
        super(root);
        this.h = new Human(root, GumihoGeo.PATHS, null);
        this.drape = new Drape(root, GumihoGeo.PATHS);
        this.human = p("human");
        this.fox = p("fox");
        this.b = new Beast(root, GumihoGeo.PATHS, GumihoGeo.RIG, "f_", this.fox);
        this.earR = p("f_ear_r");
        this.earL = p("f_ear_l");
        for (int i = 0; i < 9; i++) this.tails[i] = Parts.chain(root, GumihoGeo.PATHS, "nt" + i + "_");
        this.fire = Parts.chain(root, GumihoGeo.PATHS, "nf");
    }

    private ModelPart p(String name) {
        return Parts.find(this.root(), GumihoGeo.PATHS, name);
    }

    public static LayerDefinition createBodyLayer() {
        return GumihoGeo.layer();
    }

    @Override
    public void setupAnim(NightfolkRenderState s) {
        super.setupAnim(s);
        this.human.visible = !s.fox;
        this.fox.visible = s.fox;
        if (s.fox) this.trueForm(s);
        else this.maiden(s);
    }

    private void maiden(NightfolkRenderState s) {
        Human h = this.h;
        float t = s.ageInTicks, breath = Mth.sin(t * 0.06f), speed = Math.min(1.0f, s.walkAnimationSpeed * 1.3f), step = s.walkAnimationPos;
        float a = s.attackTime, up = a <= 0.0f ? 0.0f : a < 0.35f ? a / 0.35f : Math.max(0.0f, 1.0f - (a - 0.35f) / 0.2f), hit = a < 0.35f ? 0.0f : Mth.sin((a - 0.35f) / 0.65f * Mth.PI), k = Math.min(1.0f, up + hit);
        h.reset(t);
        h.look(s.yRot, s.xRot);
        h.head.zRot += 0.07f * Mth.sin(t * 0.04f);     // 고개를 살짝 갸웃
        Human.set(h.r, -0.72f, -0.08f, -0.5f, -0.85f + 0.02f * breath);   // 소매에 두 손을 모은다
        Human.set(h.l, -0.72f, -0.08f, -0.5f, -0.8f + 0.02f * breath);
        h.walk(step, s.walkAnimationSpeed, 1.5f, 0.0f);
        h.l[0] = -0.72f;
        h.twist += 0.04f * speed * Mth.sin(step * 0.55f);
        if (a > 0.0f) {                                // 소매를 휘둘러 할퀸다
            Human.set(h.r, Mth.lerp(k, h.r[0], -2.2f * up - 1.2f * hit), Mth.lerp(k, h.r[1], 0.7f * up - 0.4f * hit), Mth.lerp(k, h.r[2], 0.0f), Mth.lerp(k, h.r[3], -0.6f * up - 0.1f * hit));
            h.lean += -0.08f * up + 0.22f * hit;
            h.twist += 0.3f * up - 0.35f * hit;
            h.headY -= 0.3f * up - 0.35f * hit;
        }
        h.apply(t);
        this.drape.apply(h, t, speed, 0.0f, step * 0.55f);
    }

    private void trueForm(NightfolkRenderState s) {
        Beast b = this.b;
        float t = s.ageInTicks, breath = Mth.sin(t * 0.06f), speed = Math.min(1.0f, s.walkAnimationSpeed * 1.3f), step = s.walkAnimationPos;
        b.reset();
        b.idle(t);
        b.look(s.yRot, s.xRot);
        b.gait(step, s.walkAnimationSpeed, 3.4f, 2.4f);
        if (s.hunting) {
            b.crouch(0.6f, 1.2f);
            b.open += 0.18f;
            b.headX += 0.08f;
        }
        b.bite(s.attackTime);
        b.apply(t);
        float twitch = Mth.sin(t * 0.05f) > 0.95f ? Mth.sin(t * 1.6f) * 0.2f : 0.0f, spread = s.hunting ? 1.12f : 0.92f;
        this.earR.zRot += twitch;
        this.earL.zRot -= twitch * 0.6f;
        for (int i = 0; i < 9; i++) {                  // 꼬리 아홉이 저마다 물결친다
            float o = i - 4.0f, ph = t * 0.07f + i * 0.75f;
            for (int j = 0; j < this.tails[i].length; j++) {
                ModelPart q = this.tails[i][j];
                if (j == 0) q.zRot *= spread;
                q.zRot += Mth.sin(ph - j * 0.8f) * (0.04f + 0.035f * j);
                q.xRot += Mth.cos(ph * 0.85f - j * 0.7f) * (0.03f + 0.03f * j) + (j == 0 ? -0.45f * speed : 0.09f + 0.12f * speed);
                if (j > 0) q.zRot += o * 0.02f;
            }
            this.fire[i].yScale = 1.0f + 0.25f * Mth.sin(t * 0.6f + i * 1.7f);
        }
    }
}
