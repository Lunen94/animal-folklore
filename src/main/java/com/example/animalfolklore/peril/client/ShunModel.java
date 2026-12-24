package com.example.animalfolklore.peril.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.geo.BossPose;
import com.example.animalfolklore.client.geo.Human;
import com.example.animalfolklore.client.geo.Parts;
import com.example.animalfolklore.client.geo.ShunGeo;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 순임금: 면류관과 곤룡포의 성군. 증표를 받으면 오현금을 타고(mode 1), 보상을 내릴 땐 두 팔을 벌린다(mode 2). 모양은 tools/boss3d 에서 만든다. */
public class ShunModel extends EntityModel<PerilRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("shun"), "main");
    private final Human h;
    private final ModelPart beard, zither, apron, scepter;
    private final ModelPart[] skirt, orb;

    public ShunModel(ModelPart root) {
        super(root);
        this.h = new Human(root, ShunGeo.PATHS, "scepter");
        this.beard = p("beard0");
        this.zither = p("zither");
        this.apron = p("apron");
        this.scepter = p("scepter");
        this.skirt = Parts.chain(root, ShunGeo.PATHS, "skirt");
        this.orb = Parts.chain(root, ShunGeo.PATHS, "orb");
    }

    private ModelPart p(String name) {
        return Parts.find(this.root(), ShunGeo.PATHS, name);
    }

    public static LayerDefinition createBodyLayer() {
        return ShunGeo.layer();
    }

    @Override
    public void setupAnim(PerilRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks;
        Human h = this.h;
        float k = BossPose.ease(s.modeAge / 14.0f), play = s.mode == 1 ? k : 0.0f, give = s.mode == 2 ? k : 0.0f;
        h.reset(t);
        h.look(s.yRot * (1 - play), s.xRot);
        Human.set(h.r, -0.55f, 0.3f, 0, -0.8f);
        Human.set(h.l, -0.35f, 0.2f, 0.2f, -0.9f);
        h.walk(s.walkAnimationPos, s.walkAnimationSpeed, 2.2f, 0.2f);
        if (play > 0) {                               // 오현금: 오른손은 뜯고 왼손은 누른다
            float pluck = Mth.sin(t * 0.55f);
            Human.set(h.r, Mth.lerp(play, h.r[0], -0.75f + 0.1f * Math.max(0.0f, pluck)), 0.12f + 0.2f * Mth.sin(t * 0.13f), 0, Mth.lerp(play, h.r[3], -0.7f - 0.25f * Math.max(0.0f, pluck)));
            Human.set(h.l, Mth.lerp(play, h.l[0], -0.8f), 0.15f + 0.25f * Mth.sin(t * 0.09f + 1.0f), 0, Mth.lerp(play, h.l[3], -0.75f));
            h.headX += 0.3f * play + 0.04f * Mth.sin(t * 0.14f);
        }
        if (give > 0) {
            Human.set(h.r, -0.9f * give, 0.3f + 0.85f * give, 0, -0.25f);
            Human.set(h.l, -0.9f * give, 0.3f + 0.85f * give, 0, -0.25f);
            h.headX -= 0.12f * give;
        }
        h.pose(s.pose, t, true);
        h.attack(s.attackTime, false);
        h.apply(t);
        this.zither.visible = play > 0.02f;
        this.zither.xRot -= h.lean;
        this.scepter.visible = play < 0.5f;
        for (int i = 0; i < this.orb.length; i++) {   // 오현금의 다섯 소리 · 다섯 상서로운 빛
            float show = Math.max(play, give), a = t * 0.05f + i * Mth.TWO_PI / 5, r = 9.0f + 3.0f * give;
            this.orb[i].visible = show > 0.05f;
            this.orb[i].x = Mth.cos(a) * r * show;
            this.orb[i].z = Mth.sin(a) * r * show;
            this.orb[i].y = -6.0f - 6.0f * give + 2.0f * Mth.sin(t * 0.11f + i * 1.9f);
            this.orb[i].yRot = a * 2;
        }
        float w = s.walkAnimationPos * 0.55f, sp = Math.min(1.0f, s.walkAnimationSpeed);
        for (int i = 0; i < this.skirt.length; i++) {
            this.skirt[i].zRot += Mth.sin(w - i * 0.7f) * 0.03f * sp;
            this.skirt[i].xRot += Mth.sin(t * 0.05f - i * 0.6f) * 0.008f + 0.03f * sp;
        }
        this.apron.xRot -= 0.08f * sp * Math.abs(Mth.sin(w));
        Human.sway(this.beard, t, 0.0f, 0.03f, -h.headX * 0.7f);
    }
}
