package com.example.animalfolklore.norse.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.geo.Beast;
import com.example.animalfolklore.client.geo.BossPose;
import com.example.animalfolklore.client.geo.FafnirGeo;
import com.example.animalfolklore.client.geo.Parts;
import com.example.animalfolklore.kfolk.client.KfolkRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 파프니르: 황금을 품고 누운 날개 없는 용. 왼뿔에 안드바리의 반지. 모양은 tools/boss3d 에서 만든다. */
public class FafnirModel extends EntityModel<KfolkRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("fafnir"), "main");
    private final Beast b;
    private final ModelPart neckB, neckC;

    public FafnirModel(ModelPart root) {
        super(root);
        this.b = new Beast(root, FafnirGeo.PATHS, FafnirGeo.RIG, "", root);
        this.neckB = p("neckb");
        this.neckC = p("neckc");
    }

    private ModelPart p(String name) {
        return Parts.find(this.root(), FafnirGeo.PATHS, name);
    }

    public static LayerDefinition createBodyLayer() {
        return FafnirGeo.layer();
    }

    @Override
    public void setupAnim(KfolkRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks;
        Beast b = this.b;
        BossPose q = s.pose;
        b.reset();
        b.idle(t);
        b.look(s.yRot * 0.7f, s.xRot);
        b.wagSpeed = 0.06f;
        b.gait(s.walkAnimationPos * 0.8f, s.walkAnimationSpeed, 3.4f, 2.0f);
        float sway = Mth.sin(s.walkAnimationPos * 0.5f) * Math.min(1.0f, s.walkAnimationSpeed);
        b.yaw += sway * 0.12f;                        // 도마뱀처럼 몸을 틀며 긴다
        b.tailY -= sway * 0.06f;
        if (s.hunting) b.open += 0.16f + Mth.sin(t * 0.12f) * 0.05f;
        b.pose(q, t);
        if (!q.is(com.example.animalfolklore.combat.BossPosePayload.SPIN)) b.bite(s.attackTime);
        float yaw = Mth.clamp(s.yRot, -50, 50) * Mth.DEG_TO_RAD, breath = q.is(com.example.animalfolklore.combat.BossPosePayload.BREATH) ? 1.0f : 0.0f;
        this.neckB.yRot += yaw * 0.18f - sway * 0.08f;
        this.neckC.yRot += yaw * 0.15f - sway * 0.05f;
        this.neckB.xRot += Mth.sin(t * 0.05f) * 0.03f - 0.35f * q.k() * breath + 0.2f * q.hit() * breath;
        this.neckC.xRot += 0.3f * q.k() * breath;
        b.apply(t);
    }
}
