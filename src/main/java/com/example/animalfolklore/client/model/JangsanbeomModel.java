package com.example.animalfolklore.client.model;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.geo.Beast;
import com.example.animalfolklore.client.geo.Human;
import com.example.animalfolklore.client.geo.JangsanbeomGeo;
import com.example.animalfolklore.client.geo.Parts;
import com.example.animalfolklore.nightfolk.client.NightfolkRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 장산범 (2026-12-27 새 모델): 땅까지 늘어진 비단 같은 흰 털, 그 사이로 보이는 창백한 사람 얼굴과 뚫린 검은 눈, 사람 손 같은 발. 렌더러가 1.35배로 키운다. 모양은 tools/boss3d/early4.py. */
public class JangsanbeomModel extends EntityModel<NightfolkRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("jangsanbeom"), "main");
    private final Beast b;
    private final ModelPart[] furR, furL, tipR, tipL;
    private final ModelPart rump, neckR, neckL, bangR, bangL, sideR, sideL, wisp;

    public JangsanbeomModel(ModelPart root) {
        super(root);
        this.b = new Beast(root, JangsanbeomGeo.PATHS, JangsanbeomGeo.RIG, "", root);
        this.furR = Parts.chain(root, JangsanbeomGeo.PATHS, "furr");
        this.furL = Parts.chain(root, JangsanbeomGeo.PATHS, "furl");
        this.tipR = Parts.chain(root, JangsanbeomGeo.PATHS, "furtr");
        this.tipL = Parts.chain(root, JangsanbeomGeo.PATHS, "furtl");
        this.rump = p("rumph");
        this.neckR = p("nfur_r");
        this.neckL = p("nfur_l");
        this.bangR = p("bang_r");
        this.bangL = p("bang_l");
        this.sideR = p("hside_r");
        this.sideL = p("hside_l");
        this.wisp = p("wisp");
    }

    private ModelPart p(String name) {
        return Parts.find(this.root(), JangsanbeomGeo.PATHS, name);
    }

    public static LayerDefinition createBodyLayer() {
        return JangsanbeomGeo.layer();
    }

    @Override
    public void setupAnim(NightfolkRenderState s) {
        super.setupAnim(s);
        Beast b = this.b;
        float t = s.ageInTicks, breath = Mth.sin(t * 0.06f), speed = Math.min(1.0f, s.walkAnimationSpeed * 1.3f), step = s.walkAnimationPos;
        b.reset();
        b.idle(t);
        b.wagSpeed = 0.06f;
        b.wag = 0.1f;
        b.look(s.yRot, s.xRot);
        b.gait(step * 1.1f, s.walkAnimationSpeed, 3.8f, 2.0f);
        b.dy += 0.7f + (s.hunting ? 1.1f : 0.0f);      // 기어가듯 낮게
        b.neckX += 0.1f;
        b.headX += 0.12f;
        b.headZ += 0.28f * Mth.sin(t * 0.05f) * (1.0f - 0.6f * speed);   // 고개를 갸웃거린다
        b.open += s.hunting ? 0.3f + 0.05f * Mth.sin(t * 0.7f) : 0.05f;
        b.bite(s.attackTime);
        b.apply(t);
        float swing = Mth.sin(step * 0.68f) * speed, nod = -(b.neckX + b.headX) * 0.7f;
        for (int i = 0; i < this.furR.length; i++) {   // 긴 털이 걸음마다 출렁인다
            float w = Mth.sin(t * 0.07f + i * 0.9f) * 0.03f, q = 0.09f * Mth.sin(step * 0.68f - i * 0.7f) * speed;
            this.furR[i].zRot += w + q + 0.05f * speed;
            this.furL[i].zRot += w + q - 0.05f * speed;
            this.tipR[i].zRot += w * 1.5f + q;
            this.tipL[i].zRot += w * 1.5f + q;
            this.furR[i].xRot += 0.2f * speed;
            this.furL[i].xRot += 0.2f * speed;
            this.tipR[i].xRot += 0.1f * speed;
            this.tipL[i].xRot += 0.1f * speed;
        }
        Human.sway(this.rump, t, 0.5f, 0.03f, 0.2f * speed);
        Human.sway(this.neckR, t, 0.0f, 0.03f, nod * 0.4f + 0.12f * speed);
        Human.sway(this.neckL, t, 1.0f, 0.03f, nod * 0.4f + 0.12f * speed);
        Human.sway(this.bangR, t, 0.2f, 0.03f, Math.min(0.0f, nod) + 0.04f * swing);
        Human.sway(this.bangL, t, 1.4f, 0.03f, Math.min(0.0f, nod) + 0.04f * swing);
        Human.sway(this.wisp, t, 2.2f, 0.05f, Math.min(0.0f, nod));
        Human.sway(this.sideR, t, 0.6f, 0.03f, nod + 0.12f * speed);
        Human.sway(this.sideL, t, 1.8f, 0.03f, nod + 0.12f * speed);
    }
}
