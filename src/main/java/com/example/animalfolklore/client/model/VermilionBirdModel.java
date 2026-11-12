package com.example.animalfolklore.client.model;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.renderer.VermilionBirdRenderState;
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
 * 주작 모델 (텍스처 128x64) — 고구려 사신도의 주작처럼:
 * S자로 휜 긴 목, 뒤로 휘어 넘어간 볏, 갈고리 부리에 문 구슬, 손가락처럼 갈라진 날개깃 넷,
 * 넓은 꼬리 부채와 위로 말려 올라가는 긴 꼬리 리본 둘, 늘어뜨린 발톱. 렌더러가 6배로 키운다.
 */
public class VermilionBirdModel extends EntityModel<VermilionBirdRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("vermilion_bird"), "main");

    private final ModelPart body;
    private final ModelPart neck1, neck2, neck3, head, lowerBeak;
    private final ModelPart[] crest = new ModelPart[3];
    private final ModelPart rightWing, leftWing, rightOuter, leftOuter;
    private final ModelPart[] rightPrimaries = new ModelPart[4];
    private final ModelPart[] leftPrimaries = new ModelPart[4];
    private final ModelPart tail;
    private final ModelPart[][] streamers = new ModelPart[2][3];
    private final ModelPart rightLeg, leftLeg;

    public VermilionBirdModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.neck1 = this.body.getChild("neck1");
        this.neck2 = this.neck1.getChild("neck2");
        this.neck3 = this.neck2.getChild("neck3");
        this.head = this.neck3.getChild("head");
        this.lowerBeak = this.head.getChild("lower_beak");
        for (int i = 0; i < 3; i++) {
            this.crest[i] = this.head.getChild("crest_" + i);
        }
        this.rightWing = this.body.getChild("right_wing");
        this.leftWing = this.body.getChild("left_wing");
        this.rightOuter = this.rightWing.getChild("outer");
        this.leftOuter = this.leftWing.getChild("outer");
        for (int i = 0; i < 4; i++) {
            this.rightPrimaries[i] = this.rightOuter.getChild("primary_" + i);
            this.leftPrimaries[i] = this.leftOuter.getChild("primary_" + i);
        }
        this.tail = this.body.getChild("tail");
        for (int s = 0; s < 2; s++) {
            ModelPart seg = this.tail.getChild("streamer_" + s);
            for (int i = 0; i < 3; i++) {
                this.streamers[s][i] = seg;
                if (i < 2) {
                    seg = seg.getChild("seg");
                }
            }
        }
        this.rightLeg = this.body.getChild("right_leg");
        this.leftLeg = this.body.getChild("left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-3.0f, -3.0f, -6.0f, 6.0f, 6.0f, 12.0f),
                PartPose.offset(0.0f, 16.0f, 0.0f));

        // S자 목 -> 머리
        PartDefinition neck1 = body.addOrReplaceChild("neck1",
                CubeListBuilder.create().texOffs(36, 0).addBox(-1.5f, -1.5f, -4.0f, 3.0f, 3.0f, 4.0f),
                PartPose.offsetAndRotation(0.0f, -1.5f, -6.0f, -0.6f, 0.0f, 0.0f));
        PartDefinition neck2 = neck1.addOrReplaceChild("neck2",
                CubeListBuilder.create().texOffs(36, 0).addBox(-1.5f, -1.5f, -4.0f, 3.0f, 3.0f, 4.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -3.5f, -0.3f, 0.0f, 0.0f));
        PartDefinition neck3 = neck2.addOrReplaceChild("neck3",
                CubeListBuilder.create().texOffs(36, 0).addBox(-1.5f, -1.5f, -4.0f, 3.0f, 3.0f, 4.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -3.5f, 0.7f, 0.0f, 0.0f));
        PartDefinition head = neck3.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(50, 0).addBox(-2.0f, -2.5f, -5.0f, 4.0f, 4.0f, 5.0f)
                        .texOffs(68, 0).addBox(-1.0f, -1.0f, -9.0f, 2.0f, 1.0f, 4.0f),          // 윗부리
                PartPose.offsetAndRotation(0.0f, 0.0f, -3.5f, 0.2f, 0.0f, 0.0f));
        PartDefinition lowerBeak = head.addOrReplaceChild("lower_beak",
                CubeListBuilder.create().texOffs(80, 0).addBox(-1.0f, 0.0f, -3.0f, 2.0f, 1.0f, 3.0f),
                PartPose.offset(0.0f, 0.0f, -5.0f));
        lowerBeak.addOrReplaceChild("pearl",                                                    // 부리에 문 구슬
                CubeListBuilder.create().texOffs(90, 0).addBox(-1.0f, -1.0f, -1.0f, 2.0f, 2.0f, 2.0f),
                PartPose.offset(0.0f, 0.0f, -3.5f));
        for (int i = 0; i < 3; i++) {                                                           // 뒤로 휘어 넘어간 볏
            PartDefinition c = head.addOrReplaceChild("crest_" + i,
                    CubeListBuilder.create().texOffs(98, 0).addBox(-0.5f, -6.0f, -0.5f, 1.0f, 6.0f, 1.0f),
                    PartPose.offsetAndRotation((i - 1) * 0.8f, -2.5f, -3.5f + i * 1.2f, -0.5f - i * 0.2f, 0.0f, (i - 1) * 0.25f));
            c.addOrReplaceChild("tip",
                    CubeListBuilder.create().texOffs(98, 0).addBox(-0.5f, -6.0f, -0.5f, 1.0f, 6.0f, 1.0f),
                    PartPose.offsetAndRotation(0.0f, -6.0f, 0.0f, -0.7f, 0.0f, 0.0f));
        }

        // 날개: 안쪽 + 바깥쪽 + 손가락처럼 갈라진 날개깃 넷
        for (int side = -1; side <= 1; side += 2) {
            boolean right = side < 0;
            CubeListBuilder inner = CubeListBuilder.create().texOffs(0, 18);
            CubeListBuilder outer = CubeListBuilder.create().texOffs(44, 18);
            if (!right) {
                inner.mirror();
                outer.mirror();
            }
            PartDefinition wing = body.addOrReplaceChild(right ? "right_wing" : "left_wing",
                    inner.addBox(right ? -12.0f : 0.0f, -0.5f, 0.0f, 12.0f, 1.0f, 10.0f),
                    PartPose.offset(side * 3.0f, -2.5f, -3.0f));
            PartDefinition outerPart = wing.addOrReplaceChild("outer",
                    outer.addBox(right ? -12.0f : 0.0f, -0.5f, 0.0f, 12.0f, 1.0f, 8.0f),
                    PartPose.offset(side * 12.0f, 0.0f, 0.5f));
            for (int i = 0; i < 4; i++) {
                CubeListBuilder primary = CubeListBuilder.create().texOffs(84, 18);
                if (!right) {
                    primary.mirror();
                }
                float sweep = 0.05f + i * 0.17f;
                outerPart.addOrReplaceChild("primary_" + i,
                        primary.addBox(right ? -9.0f : 0.0f, -0.5f, -1.0f, 9.0f, 1.0f, 2.0f),
                        PartPose.offsetAndRotation(side * 12.0f, 0.0f, 1.0f + i * 2.0f, 0.0f, right ? sweep : -sweep, 0.0f));
            }
        }

        // 꼬리: 넓은 부채 + 위로 말려 올라가는 긴 리본 둘(세 마디)
        PartDefinition tail = body.addOrReplaceChild("tail",
                CubeListBuilder.create().texOffs(0, 29).addBox(-4.0f, 0.0f, 0.0f, 8.0f, 1.0f, 10.0f),
                PartPose.offsetAndRotation(0.0f, -1.0f, 6.0f, 0.1f, 0.0f, 0.0f));
        for (int s = 0; s < 2; s++) {
            float side = s == 0 ? -1.0f : 1.0f;
            PartDefinition seg = tail.addOrReplaceChild("streamer_" + s,
                    CubeListBuilder.create().texOffs(36, 29).addBox(-1.0f, -0.5f, 0.0f, 2.0f, 1.0f, 10.0f),
                    PartPose.offsetAndRotation(side * 2.0f, 0.0f, 2.0f, 0.0f, side * 0.3f, 0.0f));
            for (int i = 0; i < 2; i++) {
                seg = seg.addOrReplaceChild("seg",
                        CubeListBuilder.create().texOffs(36, 29).addBox(-1.0f, -0.5f, 0.0f, 2.0f, 1.0f, 10.0f),
                        PartPose.offsetAndRotation(0.0f, 0.0f, 9.5f, 0.2f, side * 0.1f, 0.0f));
            }
        }

        // 늘어뜨린 다리와 발톱
        for (int side = -1; side <= 1; side += 2) {
            PartDefinition leg = body.addOrReplaceChild(side < 0 ? "right_leg" : "left_leg",
                    CubeListBuilder.create().texOffs(60, 29).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 5.0f, 2.0f),
                    PartPose.offsetAndRotation(side * 1.5f, 3.0f, 2.0f, 0.9f, 0.0f, 0.0f));
            leg.addOrReplaceChild("talon",
                    CubeListBuilder.create().texOffs(68, 29).addBox(-1.5f, 0.0f, -2.0f, 3.0f, 1.0f, 3.0f),
                    PartPose.offset(0.0f, 5.0f, 0.0f));
        }
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(VermilionBirdRenderState state) {
        super.setupAnim(state);
        float t = state.ageInTicks;
        // 위엄 있게 느린 날갯짓 (바깥 마디와 날개깃이 늦게 따라온다)
        float speed = state.scattering ? 0.6f : 0.22f;
        float flap = Mth.sin(t * speed);
        float lag = Mth.sin(t * speed - 0.8f);
        float lag2 = Mth.sin(t * speed - 1.5f);
        float inner = state.scattering ? 0.9f + flap * 0.25f : 0.15f + flap * 0.55f;
        float outer = state.scattering ? -0.3f + lag * 0.3f : lag * 0.4f;
        this.rightWing.zRot = inner;
        this.leftWing.zRot = -inner;
        this.rightOuter.zRot = outer;
        this.leftOuter.zRot = -outer;
        for (int i = 0; i < 4; i++) {
            float p = lag2 * 0.25f + i * 0.04f;
            this.rightPrimaries[i].zRot = p;
            this.leftPrimaries[i].zRot = -p;
        }
        // 목은 숨 쉬듯, 머리는 상대를 본다
        float breathe = Mth.sin(t * 0.08f) * 0.06f;
        this.neck1.xRot = -0.6f + breathe;
        this.neck1.yRot = state.yRot * Mth.DEG_TO_RAD * 0.3f;
        this.head.yRot = state.yRot * Mth.DEG_TO_RAD * 0.4f;
        this.lowerBeak.xRot = 0.0f;
        if (state.attacking) {
            // 목을 앞으로 곧게 뻗고 부리를 크게 벌린다
            this.neck1.xRot = -0.25f;
            this.neck2.xRot = -0.05f;
            this.neck3.xRot = 0.25f;
            this.lowerBeak.xRot = 0.5f;
        }
        for (int i = 0; i < 3; i++) {
            this.crest[i].xRot = -0.5f - i * 0.2f + Mth.sin(t * 0.2f + i) * 0.06f;
        }
        // 꼬리 리본이 물결치며 위로 말린다
        for (int s = 0; s < 2; s++) {
            for (int i = 0; i < 3; i++) {
                this.streamers[s][i].xRot = (i == 0 ? 0.0f : 0.2f) + Mth.sin(t * 0.15f + i * 0.9f + s * 1.6f) * 0.12f;
            }
        }
        this.tail.xRot = 0.1f + Mth.sin(t * 0.1f) * 0.05f;
        this.rightLeg.xRot = 0.9f + Mth.sin(t * 0.1f) * 0.05f;
        this.leftLeg.xRot = this.rightLeg.xRot;
        if (state.perched) {
            // 날개를 등 뒤로 접고, 다리로 서고, 꼬리 리본을 늘어뜨린다
            this.rightWing.zRot = -0.25f;
            this.leftWing.zRot = 0.25f;
            this.rightWing.yRot = 1.3f;
            this.leftWing.yRot = -1.3f;
            this.rightOuter.zRot = 0.0f;
            this.leftOuter.zRot = 0.0f;
            this.rightOuter.yRot = 0.2f;
            this.leftOuter.yRot = -0.2f;
            for (int i = 0; i < 4; i++) {
                this.rightPrimaries[i].zRot = 0.0f;
                this.leftPrimaries[i].zRot = 0.0f;
            }
            this.rightLeg.xRot = 0.0f;
            this.leftLeg.xRot = 0.0f;
            this.tail.xRot = -0.15f;
            for (int s = 0; s < 2; s++) {
                for (int i = 0; i < 3; i++) {
                    this.streamers[s][i].xRot = (i == 0 ? -0.2f : 0.05f) + Mth.sin(t * 0.08f + i * 0.9f + s * 1.6f) * 0.06f;
                }
            }
        }
    }
}
