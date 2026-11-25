package com.example.animalfolklore.peril.client;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * 혼돈 모델 (텍스처 128x64, 렌더 2배): 불처럼 붉은 누런 자루 같은 둥근 몸, 얼굴은 없고, 짧은 다리 여섯과 날개 넷.
 * 늘 춤추듯 몸을 들썩인다. 좌표계: Y=24 지면, 앞 -Z.
 */
public class HundunModel extends EntityModel<PerilRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("hundun"), "main");

    private final ModelPart body;
    private final ModelPart[] legs = new ModelPart[6];
    private final ModelPart[] wings = new ModelPart[4];

    public HundunModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        for (int i = 0; i < 6; i++) this.legs[i] = root.getChild("leg" + i);
        for (int i = 0; i < 4; i++) this.wings[i] = this.body.getChild("wing" + i);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-7.0f, -12.0f, -7.0f, 14.0f, 12.0f, 14.0f),
                PartPose.offset(0.0f, 20.0f, 0.0f));
        for (int i = 0; i < 6; i++) {
            int side = i < 3 ? -1 : 1;
            float z = -4.5f + (i % 3) * 4.5f;
            root.addOrReplaceChild("leg" + i, CubeListBuilder.create().texOffs(0, 26).mirror(side > 0).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 4.0f, 2.0f),
                    PartPose.offset(4.5f * side, 20.0f, z));
        }
        for (int i = 0; i < 4; i++) {
            int side = i < 2 ? -1 : 1;
            float y = i % 2 == 0 ? -10.0f : -6.0f;
            body.addOrReplaceChild("wing" + i, CubeListBuilder.create().texOffs(8, 26).mirror(side > 0)
                            .addBox(side < 0 ? -10.0f : 0.0f, -0.5f, -3.0f, 10.0f, 1.0f, 6.0f),
                    PartPose.offsetAndRotation(7.0f * side, y, 1.0f, 0.0f, 0.0f, side * (i % 2 == 0 ? -0.3f : 0.2f)));
        }
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(PerilRenderState s) {
        super.setupAnim(s);
        float age = s.ageInTicks;
        // 노래하며 춤추듯 들썩
        this.body.y = 20.0f - Math.abs(Mth.sin(age * 0.2f)) * 1.5f;
        this.body.zRot = Mth.sin(age * 0.1f) * 0.08f;
        this.body.yRot = s.yRot * Mth.DEG_TO_RAD * 0.3f + Mth.sin(age * 0.05f) * 0.2f;
        for (int i = 0; i < 4; i++) {
            int side = i < 2 ? -1 : 1;
            float base = side * (i % 2 == 0 ? -0.3f : 0.2f);
            this.wings[i].zRot = base + side * Mth.sin(age * 0.6f + i) * 0.4f;
        }
        float pos = s.walkAnimationPos * 1.2f;
        for (int i = 0; i < 6; i++) this.legs[i].xRot = Mth.cos(pos + i * 1.1f) * 0.8f * s.walkAnimationSpeed;
        float a = Mth.sin(s.attackTime * Mth.PI);
        this.body.xRot = a * 0.4f;
    }
}
