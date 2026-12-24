package com.example.animalfolklore.peril.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.geo.Beast;
import com.example.animalfolklore.client.geo.BossPose;
import com.example.animalfolklore.client.geo.Parts;
import com.example.animalfolklore.client.geo.TaowuGeo;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 도올: 성난 사람 얼굴에 범의 몸, 멧돼지 엄니, 몸보다 긴 꼬리. 모양은 tools/boss3d 에서 만든다. */
public class TaowuModel extends EntityModel<PerilRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("taowu"), "main");
    private final Beast b;

    public TaowuModel(ModelPart root) {
        super(root);
        this.b = new Beast(root, TaowuGeo.PATHS, TaowuGeo.RIG, "", root);
    }

    public static LayerDefinition createBodyLayer() {
        return TaowuGeo.layer();
    }

    @Override
    public void setupAnim(PerilRenderState s) {
        super.setupAnim(s);
        Beast b = this.b;
        float t = s.ageInTicks;
        b.reset();
        b.idle(t);
        b.look(s.yRot, s.xRot);
        b.tailCurl += 0.02f;
        if (s.mode == 1) {                            // 들이받기: 머리를 처박고 내달린다
            float k = BossPose.ease(s.modeAge / 5.0f);
            b.gallop(t, 0.62f, 6.0f, 4.0f, k);
            b.dy += 1.6f * k;
            b.headX += 0.5f * k;
            b.open += 0.2f;
        } else if (s.mode == 2) {                     // 벽에 박고 멍함
            b.crouch(1.0f, 2.4f);
            b.roll += Mth.sin(t * 0.17f) * 0.1f;
            b.headZ += Mth.sin(t * 0.17f + 0.7f) * 0.3f;
            b.headX += 0.3f + Mth.sin(t * 0.34f) * 0.08f;
            b.open += 0.35f;
            b.tailX -= 0.5f;
        } else {
            b.gait(s.walkAnimationPos, s.walkAnimationSpeed, 3.4f, 2.4f);
            b.pose(s.pose, t);
            b.swipe(s.attackTime, s.left, 1.0f);
        }
        b.apply(t);
    }
}
