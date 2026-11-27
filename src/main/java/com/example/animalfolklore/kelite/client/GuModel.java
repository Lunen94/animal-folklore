package com.example.animalfolklore.kelite.client;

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
 * 고독 (64x64): 항아리 상태에서는 봉인 끈이 감긴 낡은 항아리만 보인다. 깨고 나오면 두꺼비 몸에 지네 다리 여섯·뱀 꼬리·큰 독니.
 * UV: 항아리 (0,0) 12x14x12 · 몸 (0,26) 10x6x12 · 머리 (0,44) 8x5x6 · 다리 (44,26) 4x1x1 · 꼬리 마디 (28,44) 4x4x6.
 */
public class GuModel extends EntityModel<EliteRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("gu"), "main");
    private final ModelPart jar, body, head;
    private final ModelPart[] legs = new ModelPart[6];
    private final ModelPart[] tail = new ModelPart[3];

    public GuModel(ModelPart root) {
        super(root);
        this.jar = root.getChild("jar");
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        for (int i = 0; i < 6; i++) this.legs[i] = this.body.getChild("leg" + i);
        ModelPart p = this.body;
        for (int i = 0; i < 3; i++) {
            p = p.getChild("tail" + i);
            this.tail[i] = p;
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("jar", CubeListBuilder.create().texOffs(0, 0).addBox(-6, -14, -6, 12, 14, 12), PartPose.offset(0, 24, 0));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 26).addBox(-5, -6, -6, 10, 6, 12), PartPose.offset(0, 21, 0));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 44).addBox(-4, -4, -6, 8, 5, 6), PartPose.offset(0, -2, -6));
        head.addOrReplaceChild("fangs", CubeListBuilder.create().texOffs(48, 0).addBox(-3, 0, -6, 1, 3, 1).texOffs(48, 0).addBox(2, 0, -6, 1, 3, 1), PartPose.ZERO);
        for (int i = 0; i < 6; i++) {
            boolean right = i % 2 == 0;
            float z = -4 + (i / 2) * 4;
            body.addOrReplaceChild("leg" + i, CubeListBuilder.create().texOffs(44, 26).addBox(right ? -4 : 0, -0.5f, -0.5f, 4, 1, 1),
                    PartPose.offsetAndRotation(right ? -5 : 5, -1, z, 0, 0, right ? -0.6f : 0.6f));
        }
        PartDefinition parent = body;
        for (int i = 0; i < 3; i++) {
            parent = parent.addOrReplaceChild("tail" + i, CubeListBuilder.create().texOffs(28, 44).addBox(-2, -2, 0, 4, 4, 6), PartPose.offset(0, i == 0 ? -2 : 0, i == 0 ? 6 : 5.5f));
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(EliteRenderState s) {
        super.setupAnim(s);
        this.jar.visible = s.flag;
        this.body.visible = !s.flag;
        if (s.flag) {
            this.jar.zRot = Mth.sin(s.ageInTicks * 0.9f) * (Mth.sin(s.ageInTicks * 0.05f) > 0.8f ? 0.04f : 0.0f);   // 가끔 덜컥거린다
            return;
        }
        float t = s.ageInTicks, move = Math.min(1.0f, s.walkAnimationSpeed * 1.5f);
        this.head.yRot = Mth.clamp(s.yRot, -30, 30) * Mth.DEG_TO_RAD;
        this.head.xRot = -Mth.sin(s.attackTime * Mth.PI) * 0.5f;
        for (int i = 0; i < 6; i++) this.legs[i].yRot = Mth.sin(t * 1.5f - i * 1.2f) * (0.15f + 0.4f * move);
        for (int i = 0; i < 3; i++) this.tail[i].yRot = Mth.sin(t * 0.3f - i) * 0.3f;
    }
}
