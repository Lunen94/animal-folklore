package com.example.animalfolklore.client.model;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.geo.Beast;
import com.example.animalfolklore.client.geo.BossPose;
import com.example.animalfolklore.client.geo.Parts;
import com.example.animalfolklore.client.geo.RaijuGeo;
import com.example.animalfolklore.client.renderer.RaijuRenderState;
import com.example.animalfolklore.entity.RaijuEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 라이주: 족제비 모습과 늑대 모습을 한 모델에 두고 하나만 보인다. 모양은 tools/boss3d 에서 만든다. */
public class RaijuModel extends EntityModel<RaijuRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("raiju"), "main");
    private final ModelPart weasel, wolf;
    private final Beast w, f;

    public RaijuModel(ModelPart root) {
        super(root);
        this.weasel = root.getChild("weasel");
        this.wolf = root.getChild("wolf");
        this.w = new Beast(root, RaijuGeo.PATHS, RaijuGeo.RIG_W, "w_", this.weasel);
        this.f = new Beast(root, RaijuGeo.PATHS, RaijuGeo.RIG_F, "f_", this.wolf);
    }

    public static LayerDefinition createBodyLayer() {
        return RaijuGeo.layer();
    }

    @Override
    public void setupAnim(RaijuRenderState s) {
        super.setupAnim(s);
        this.weasel.visible = !s.wolf;
        this.wolf.visible = s.wolf;
        Beast b = s.wolf ? this.f : this.w;
        float t = s.ageInTicks, z = s.wolf ? 1.0f : 0.4f, k = BossPose.ease(s.stateAge / 8.0f);   // z = 몸 크기 비율
        b.reset();
        b.idle(t);
        b.look(s.yRot, s.xRot);
        b.wagSpeed = 0.22f;
        switch (s.state) {
            case RaijuEntity.CHARGING -> {            // 바짝 엎드려 꼬리를 세우고 번개를 두른다
                b.crouch(k, 3.4f * z);
                b.dz += 2.0f * z * k;
                b.tailX += 0.7f * k;
                b.roll += Mth.sin(t * 2.7f) * 0.03f * k;
                b.headX += 0.1f * k;
                b.open += 0.3f * k;
                b.wag = 0.25f;
                b.wagSpeed = 1.6f;
            }
            case RaijuEntity.DASH -> {
                b.gallop(t, 0.95f, 5.5f * z, 3.0f * z, 1.0f);
                b.neckX += 0.15f;
                b.open += 0.6f;
                b.wag = 0.05f;
            }
            case RaijuEntity.WAIT -> {                // 웅크려 기다린다
                b.lie(1.0f, (s.wolf ? 7.0f : 3.4f));
                b.headX += 0.2f;
                b.tailY += 0.35f;
                b.wagSpeed = 0.06f;
            }
            case RaijuEntity.STUNNED -> {
                b.crouch(1.0f, 2.0f * z);
                b.roll += Mth.sin(t * 0.22f) * 0.1f;
                b.headZ += Mth.sin(t * 0.22f + 0.7f) * 0.35f;
                b.tailX -= 0.5f;
                b.open += 0.3f;
            }
            default -> {
                b.gait(s.walkAnimationPos * (s.wolf ? 1.0f : 1.6f), s.walkAnimationSpeed, 3.8f * z, 2.8f * z);
                if (s.wolf) {
                    b.pose(s.pose, t);
                } else {
                    b.dy += 1.2f * s.pose.k();
                    b.tailX += 0.6f * s.pose.k();
                }
                b.bite(s.attackTime * (s.wolf ? 1.0f : 0.999f));
            }
        }
        b.apply(t);
    }
}
