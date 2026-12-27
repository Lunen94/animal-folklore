package com.example.animalfolklore.uelite.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.geo.Drape;
import com.example.animalfolklore.client.geo.Human;
import com.example.animalfolklore.client.geo.JeoseungSajaGeo;
import com.example.animalfolklore.client.geo.Parts;
import com.example.animalfolklore.kelite.client.EliteRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 저승사자 (2026-12-27 새 모델): 챙이 비쳐 보이는 넓은 갓과 구슬 갓끈, 검은 도포에 붉은 띠, 창백한 얼굴에 푸른 눈, 왼손에 펼친 명부. 모양은 tools/boss3d/early4.py. */
public class SajaModel extends EntityModel<EliteRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("jeoseung_saja"), "main");
    private final Human h;
    private final Drape drape;
    private final ModelPart scroll, page;

    public SajaModel(ModelPart root) {
        super(root);
        this.h = new Human(root, JeoseungSajaGeo.PATHS, null);
        this.drape = new Drape(root, JeoseungSajaGeo.PATHS);
        this.scroll = p("scroll");
        this.page = p("page");
    }

    private ModelPart p(String name) {
        return Parts.find(this.root(), JeoseungSajaGeo.PATHS, name);
    }

    public static LayerDefinition createBodyLayer() {
        return JeoseungSajaGeo.layer();
    }

    @Override
    public void setupAnim(EliteRenderState s) {
        super.setupAnim(s);
        Human h = this.h;
        float t = s.ageInTicks, breath = Mth.sin(t * 0.06f), speed = Math.min(1.0f, s.walkAnimationSpeed * 1.3f), step = s.walkAnimationPos;
        float a = s.attackTime, up = a <= 0.0f ? 0.0f : a < 0.35f ? a / 0.35f : Math.max(0.0f, 1.0f - (a - 0.35f) / 0.2f), hit = a < 0.35f ? 0.0f : Mth.sin((a - 0.35f) / 0.65f * Mth.PI), k = Math.min(1.0f, up + hit);
        h.reset(t);
        h.look(s.yRot, s.xRot);
        h.headX += 0.06f;                              // 갓 아래로 내려다본다
        Human.set(h.r, -0.1f, 0.14f, 0.0f, -0.25f);
        Human.set(h.l, -0.55f, 0.06f, -0.25f, -0.95f + 0.02f * breath);   // 명부를 펴 들고 있다
        if (s.hunting) {                               // 이름을 불러 오른손으로 가리킨다
            Human.set(h.r, -1.35f + 0.04f * breath, 0.1f, 0.0f, -0.1f);
            h.lean += 0.04f;
        }
        h.walk(step * 0.9f, s.walkAnimationSpeed, 2.4f, s.hunting ? 0.0f : 0.5f);
        h.l[0] = -0.55f;
        h.lift[0] *= 0.4f;                             // 발소리 없이 미끄러지듯
        h.lift[1] *= 0.4f;
        if (a > 0.0f) {                                // 소매를 휘둘러 벤다
            Human.set(h.r, Mth.lerp(k, h.r[0], -2.4f * up - 1.2f * hit), Mth.lerp(k, h.r[1], 0.9f * up - 0.5f * hit), 0.0f, Mth.lerp(k, h.r[3], -0.5f * up - 0.05f * hit));
            h.lean += -0.1f * up + 0.25f * hit;
            h.twist += 0.4f * up - 0.45f * hit;
            h.headY -= 0.4f * up - 0.45f * hit;
        }
        h.capeLift += 0.2f * hit;
        h.apply(t);
        this.drape.apply(h, t, speed, 0.15f, step * 0.5f);
        this.scroll.xRot -= h.lArm.xRot + h.lFore.xRot + h.lean;   // 명부는 늘 곧게 늘어진다
        Human.sway(this.page, t, 0.7f, 0.05f, 0.2f * speed);
    }
}
