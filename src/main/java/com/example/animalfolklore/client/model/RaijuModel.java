package com.example.animalfolklore.client.model;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.renderer.RaijuRenderState;
import com.example.animalfolklore.entity.RaijuEntity;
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
 * 라이주 모델 (텍스처 128x64): 족제비 모습과 늑대 모습을 한 모델에 두고 진화 여부로 하나만 보인다.
 * 좌표계: Y가 아래로 증가하고 Y=24가 지면, 앞쪽은 -Z.
 */
public class RaijuModel extends EntityModel<RaijuRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("raiju"), "main");

    private final ModelPart weasel;
    private final ModelPart wHead, wBody, wTail;
    private final ModelPart[] wLegs = new ModelPart[4];
    private final ModelPart wolf;
    private final ModelPart fHead, fBody, fTail, fMane;
    private final ModelPart[] fLegs = new ModelPart[4];
    private static final String[] LEGS = {"leg_fr", "leg_fl", "leg_br", "leg_bl"};

    public RaijuModel(ModelPart root) {
        super(root);
        this.weasel = root.getChild("weasel");
        this.wHead = this.weasel.getChild("head");
        this.wBody = this.weasel.getChild("body");
        this.wTail = this.weasel.getChild("tail");
        this.wolf = root.getChild("wolf");
        this.fHead = this.wolf.getChild("head");
        this.fBody = this.wolf.getChild("body");
        this.fTail = this.wolf.getChild("tail");
        this.fMane = this.wolf.getChild("mane");
        for (int i = 0; i < 4; i++) {
            this.wLegs[i] = this.weasel.getChild(LEGS[i]);
            this.fLegs[i] = this.wolf.getChild(LEGS[i]);
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // ---- 족제비: 길쭉한 몸, 작은 머리, 짧은 다리, 굵은 꼬리 ----
        PartDefinition weasel = root.addOrReplaceChild("weasel", CubeListBuilder.create(), PartPose.ZERO);
        weasel.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0f, 0.0f, -5.0f, 4.0f, 4.0f, 10.0f),
                PartPose.offset(0.0f, 17.0f, 0.0f));
        weasel.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(28, 0).addBox(-2.0f, -2.0f, -4.0f, 4.0f, 4.0f, 4.0f)
                        .texOffs(44, 0).addBox(-1.0f, 0.0f, -6.0f, 2.0f, 2.0f, 2.0f)
                        .texOffs(52, 0).addBox(-1.8f, -3.5f, -2.0f, 1.0f, 2.0f, 1.0f)
                        .texOffs(52, 0).mirror().addBox(0.8f, -3.5f, -2.0f, 1.0f, 2.0f, 1.0f),
                PartPose.offset(0.0f, 18.0f, -5.0f));
        weasel.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 14).addBox(-1.5f, -1.5f, 0.0f, 3.0f, 3.0f, 8.0f),
                PartPose.offsetAndRotation(0.0f, 18.0f, 4.5f, 0.6f, 0.0f, 0.0f));
        float[][] wl = {{-1.2f, -3.5f}, {1.2f, -3.5f}, {-1.2f, 3.5f}, {1.2f, 3.5f}};
        for (int i = 0; i < 4; i++) {
            weasel.addOrReplaceChild(LEGS[i], CubeListBuilder.create().texOffs(56, 0).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 3.0f, 2.0f),
                    PartPose.offset(wl[i][0], 21.0f, wl[i][1]));
        }

        // ---- 늑대: 진화한 모습, 목갈기와 번개 무늬 ----
        PartDefinition wolf = root.addOrReplaceChild("wolf", CubeListBuilder.create(), PartPose.ZERO);
        wolf.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 26).addBox(-3.5f, 0.0f, -6.0f, 7.0f, 7.0f, 12.0f),
                PartPose.offset(0.0f, 9.0f, 1.0f));
        wolf.addOrReplaceChild("mane", CubeListBuilder.create().texOffs(64, 45).addBox(-4.0f, -1.0f, -2.5f, 8.0f, 8.0f, 5.0f),
                PartPose.offset(0.0f, 9.0f, -4.0f));
        wolf.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(38, 26).addBox(-3.0f, -3.0f, -5.0f, 6.0f, 6.0f, 6.0f)
                        .texOffs(62, 26).addBox(-1.5f, 0.0f, -9.0f, 3.0f, 3.0f, 4.0f)
                        .texOffs(76, 26).addBox(-3.0f, -6.0f, -2.0f, 2.0f, 3.0f, 1.0f)
                        .texOffs(76, 26).mirror().addBox(1.0f, -6.0f, -2.0f, 2.0f, 3.0f, 1.0f),
                PartPose.offset(0.0f, 10.0f, -7.0f));
        wolf.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(38, 45).addBox(-1.5f, -1.5f, 0.0f, 3.0f, 3.0f, 10.0f),
                PartPose.offsetAndRotation(0.0f, 10.0f, 6.5f, 0.9f, 0.0f, 0.0f));
        float[][] fl = {{-2.2f, -3.5f}, {2.2f, -3.5f}, {-2.2f, 5.5f}, {2.2f, 5.5f}};
        for (int i = 0; i < 4; i++) {
            wolf.addOrReplaceChild(LEGS[i], CubeListBuilder.create().texOffs(82, 26).addBox(-1.5f, 0.0f, -1.5f, 3.0f, 8.0f, 3.0f),
                    PartPose.offset(fl[i][0], 16.0f, fl[i][1]));
        }
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(RaijuRenderState state) {
        super.setupAnim(state);
        this.weasel.visible = !state.wolf;
        this.wolf.visible = state.wolf;
        float pos = state.walkAnimationPos, speed = Math.min(state.walkAnimationSpeed, 1.0f);
        float t = state.ageInTicks;
        ModelPart head = state.wolf ? this.fHead : this.wHead;
        ModelPart body = state.wolf ? this.fBody : this.wBody;
        ModelPart tail = state.wolf ? this.fTail : this.wTail;
        ModelPart[] legs = state.wolf ? this.fLegs : this.wLegs;
        float baseTail = state.wolf ? 0.9f : 0.6f;

        head.yRot = state.yRot * Mth.DEG_TO_RAD;
        head.xRot = state.xRot * Mth.DEG_TO_RAD;
        float swing = Mth.cos(pos * (state.wolf ? 0.66f : 0.9f)) * 1.2f * speed;
        legs[0].xRot = swing;
        legs[1].xRot = -swing;
        legs[2].xRot = -swing;
        legs[3].xRot = swing;
        tail.xRot = baseTail + Mth.sin(t * 0.3f) * 0.08f;
        tail.yRot = Mth.sin(t * 0.2f) * 0.25f;
        float crouch = 0.0f;
        switch (state.state) {
            case RaijuEntity.CHARGING -> {
                // 바짝 엎드리고 꼬리를 곧추세우며 떤다
                crouch = state.wolf ? 3.0f : 1.5f;
                tail.xRot = baseTail + 0.6f + Mth.sin(t * 2.5f) * 0.12f;
                head.xRot = 0.2f;
                for (int i = 0; i < 4; i++) {
                    legs[i].xRot = i < 2 ? -0.5f : 0.6f;
                }
            }
            case RaijuEntity.DASH -> {
                // 앞다리 뻗고 뒷다리 차며 쭉 늘어난다
                legs[0].xRot = legs[1].xRot = -1.2f;
                legs[2].xRot = legs[3].xRot = 1.2f;
                tail.xRot = baseTail - 0.5f;
                head.xRot = 0.35f;
            }
            case RaijuEntity.WAIT -> {
                // 입구에 웅크려 엎드려 기다린다: 머리를 앞발에 얹고 꼬리를 몸에 감는다
                crouch = state.wolf ? 4.0f : 2.0f;
                head.xRot = 0.25f;
                tail.xRot = baseTail + 0.9f;
                tail.yRot = 0.9f + Mth.sin(t * 0.08f) * 0.1f;
                for (int i = 0; i < 4; i++) {
                    legs[i].xRot = i < 2 ? -1.45f : 1.45f;
                }
            }
            case RaijuEntity.STUNNED -> {
                head.zRot = Mth.sin(t * 0.5f) * 0.4f;   // 어질어질
                tail.xRot = baseTail - 0.4f;
            }
            default -> head.zRot = 0.0f;
        }
        if (state.state != RaijuEntity.STUNNED) {
            head.zRot = 0.0f;
        }
        float bodyY = state.wolf ? 9.0f : 17.0f;
        body.y = bodyY + crouch;
        head.y = (state.wolf ? 10.0f : 18.0f) + crouch;
        tail.y = (state.wolf ? 10.0f : 18.0f) + crouch;
        if (state.wolf) {
            this.fMane.y = 9.0f + crouch;
        }
    }
}
