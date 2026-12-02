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
 * 고독 (128x64): 항아리 상태에서는 봉인 끈이 감긴 낡은 항아리만 보인다. 깨고 나오면 지네·구렁이·두꺼비가 한 몸이 된 독충:
 * 사마귀 돋은 두꺼비 몸통과 머리(튀어나온 금빛 눈, 접힌 뒷다리), 지네의 붉은 등딱지 마디·다리 여덟·독 집게·더듬이, 비늘 진 구렁이 꼬리.
 */
public class GuModel extends EntityModel<EliteRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("gu"), "main");
    private final ModelPart jar, body, head;
    private static final int LEGS = 8, TAIL = 4;
    private final ModelPart[] legs = new ModelPart[LEGS];
    private final ModelPart[] tail = new ModelPart[TAIL];

    public GuModel(ModelPart root) {
        super(root);
        this.jar = root.getChild("jar");
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        for (int i = 0; i < LEGS; i++) this.legs[i] = this.body.getChild("leg" + i);
        ModelPart p = this.body;
        for (int i = 0; i < TAIL; i++) {
            p = p.getChild("tail" + i);
            this.tail[i] = p;
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("jar", CubeListBuilder.create().texOffs(0, 0).addBox(-6, -14, -6, 12, 14, 12), PartPose.offset(0, 24, 0));
        // 두꺼비 몸통 위에 지네의 등딱지 마디 셋
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 26).addBox(-5, -6, -6, 10, 6, 12), PartPose.offset(0, 21, 0));
        for (int i = 0; i < 3; i++)
            body.addOrReplaceChild("plate" + i, CubeListBuilder.create().texOffs(48, 0).addBox(-4.5f, -1, -1.5f, 9, 1, 3), PartPose.offsetAndRotation(0, -5.6f, -4 + i * 4, 0.08f, 0, 0));
        // 두꺼비 머리: 툭 튀어나온 금빛 눈, 지네의 독 집게와 더듬이
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 44).addBox(-4, -4, -6, 8, 5, 6), PartPose.offset(0, -2, -6));
        head.addOrReplaceChild("r_eye", CubeListBuilder.create().texOffs(48, 4).addBox(-1, -2, -1, 2, 2, 2), PartPose.offset(-2.5f, -3.5f, -3.5f));
        head.addOrReplaceChild("l_eye", CubeListBuilder.create().texOffs(48, 4).mirror().addBox(-1, -2, -1, 2, 2, 2), PartPose.offset(2.5f, -3.5f, -3.5f));
        head.addOrReplaceChild("r_fang", CubeListBuilder.create().texOffs(56, 4).addBox(-0.5f, -0.5f, -4, 1, 1, 4), PartPose.offsetAndRotation(-3, 0.5f, -5.5f, 0.2f, -0.5f, 0));
        head.addOrReplaceChild("l_fang", CubeListBuilder.create().texOffs(56, 4).mirror().addBox(-0.5f, -0.5f, -4, 1, 1, 4), PartPose.offsetAndRotation(3, 0.5f, -5.5f, 0.2f, 0.5f, 0));
        head.addOrReplaceChild("r_antenna", CubeListBuilder.create().texOffs(48, 10).addBox(-0.5f, -0.5f, -7, 1, 1, 7), PartPose.offsetAndRotation(-1.5f, -4, -5, 0.7f, -0.35f, 0));
        head.addOrReplaceChild("l_antenna", CubeListBuilder.create().texOffs(48, 10).mirror().addBox(-0.5f, -0.5f, -7, 1, 1, 7), PartPose.offsetAndRotation(1.5f, -4, -5, 0.7f, 0.35f, 0));
        // 지네 다리 여덟
        for (int i = 0; i < LEGS; i++) {
            boolean right = i % 2 == 0;
            float z = -5 + (i / 2) * 3.2f;
            body.addOrReplaceChild("leg" + i, CubeListBuilder.create().texOffs(66, 4).addBox(right ? -4 : 0, -0.5f, -0.5f, 4, 1, 1),
                    PartPose.offsetAndRotation(right ? -5 : 5, -1, z, 0, 0, right ? -0.6f : 0.6f));
        }
        // 두꺼비 뒷다리 (접힌 허벅지와 넓적한 발)
        for (int s = -1; s <= 1; s += 2) {
            PartDefinition thigh = body.addOrReplaceChild((s < 0 ? "r" : "l") + "_thigh", CubeListBuilder.create().texOffs(72, 0).addBox(-1.5f, -1.5f, -3, 3, 3, 6),
                    PartPose.offsetAndRotation(s * 5.5f, -2, 4, -0.3f, s * 0.4f, 0));
            thigh.addOrReplaceChild("foot", CubeListBuilder.create().texOffs(90, 0).addBox(-1.5f, 0, -4, 3, 1, 4), PartPose.offset(0, 1.5f, -2.5f));
        }
        // 구렁이 꼬리 네 마디
        int[][] seg = {{5, 4, 44}, {4, 3, 66}, {3, 3, 86}, {2, 2, 104}};
        PartDefinition parent = body;
        for (int i = 0; i < TAIL; i++) {
            int w = seg[i][0], h = seg[i][1];
            parent = parent.addOrReplaceChild("tail" + i, CubeListBuilder.create().texOffs(seg[i][2], 26).addBox(-w / 2.0f, -h / 2.0f, 0, w, h, 6),
                    PartPose.offset(0, i == 0 ? -2 : 0, i == 0 ? 5.5f : 5.5f));
        }
        return LayerDefinition.create(mesh, 128, 64);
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
        for (int i = 0; i < LEGS; i++) this.legs[i].yRot = Mth.sin(t * 1.5f - i * 1.2f) * (0.15f + 0.4f * move);
        for (int i = 0; i < TAIL; i++) this.tail[i].yRot = Mth.sin(t * 0.3f - i) * 0.3f;
    }
}
