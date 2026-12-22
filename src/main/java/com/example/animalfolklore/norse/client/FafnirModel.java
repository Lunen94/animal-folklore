package com.example.animalfolklore.norse.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.kfolk.client.KfolkRenderState;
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
 * 파프니르 (텍스처 256x256): 날개 없이 땅을 기는 용. 넓적한 머리와 악어 같은 주둥이, 짧고 굵은 네 다리, 여섯 마디 꼬리,
 * 등줄기의 금빛 가시, 왼뿔에 낀 안드바리의 반지. 상자·UV는 tools/fafnir_gen.py 가 만든다. 좌표: Y=24 지면, 앞 -Z.
 */
public class FafnirModel extends EntityModel<KfolkRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("fafnir"), "main");
    private static final int TAIL = 6;
    private final ModelPart body, rump, neck0, neck1, head, jaw, rArm, lArm, rLeg, lLeg;
    private final ModelPart[] tail = new ModelPart[TAIL];

    public FafnirModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.rump = this.body.getChild("rump");
        this.neck0 = this.body.getChild("neck0");
        this.neck1 = this.neck0.getChild("neck1");
        this.head = this.neck1.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.rArm = this.body.getChild("r_arm");
        this.lArm = this.body.getChild("l_arm");
        this.rLeg = this.rump.getChild("r_leg");
        this.lLeg = this.rump.getChild("l_leg");
        ModelPart p = this.rump;
        for (int i = 0; i < TAIL; i++) {
            p = p.getChild("tail" + i);
            this.tail[i] = p;
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        // <생성 시작: tools/fafnir_gen.py>
        PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(58, 0).addBox(-7.0f, -5.0f, -13.0f, 14.0f, 11.0f, 13.0f)
                        .texOffs(140, 45).addBox(-6.0f, 6.0f, -11.0f, 12.0f, 1.0f, 11.0f),
                PartPose.offsetAndRotation(0.0f, 11.4f, 2.0f, 0.0f, 0.0f, 0.0f));
        PartDefinition p_rump = p_body.addOrReplaceChild("rump", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-7.5f, -5.5f, 0.0f, 15.0f, 12.0f, 14.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -1.0f, 0.0f, 0.0f, 0.0f));
        PartDefinition p_neck0 = p_body.addOrReplaceChild("neck0", CubeListBuilder.create()
                        .texOffs(204, 0).addBox(-5.0f, -5.0f, -9.0f, 10.0f, 10.0f, 9.0f),
                PartPose.offsetAndRotation(0.0f, -1.0f, -12.0f, -0.35f, 0.0f, 0.0f));
        PartDefinition p_neck1 = p_neck0.addOrReplaceChild("neck1", CubeListBuilder.create()
                        .texOffs(132, 26).addBox(-4.0f, -4.0f, -8.0f, 8.0f, 8.0f, 8.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -8.0f, -0.2f, 0.0f, 0.0f));
        PartDefinition p_head = p_neck1.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(164, 26).addBox(-5.0f, -4.0f, -9.0f, 10.0f, 7.0f, 9.0f)
                        .texOffs(0, 45).addBox(-4.0f, -2.0f, -18.0f, 8.0f, 5.0f, 9.0f)
                        .texOffs(218, 59).addBox(-5.5f, -5.0f, -9.5f, 4.0f, 2.0f, 6.0f)
                        .texOffs(0, 70).addBox(1.5f, -5.0f, -9.5f, 4.0f, 2.0f, 6.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -7.0f, 0.55f, 0.0f, 0.0f));
        PartDefinition p_jaw = p_head.addOrReplaceChild("jaw", CubeListBuilder.create()
                        .texOffs(78, 45).addBox(-3.5f, 0.0f, -10.0f, 7.0f, 2.0f, 11.0f),
                PartPose.offsetAndRotation(0.0f, 3.0f, -7.0f, 0.08f, 0.0f, 0.0f));
        PartDefinition p_r_horn = p_head.addOrReplaceChild("r_horn", CubeListBuilder.create()
                        .texOffs(18, 59).addBox(-1.5f, -1.5f, 0.0f, 3.0f, 3.0f, 7.0f),
                PartPose.offsetAndRotation(-4.0f, -3.5f, -2.0f, 0.35f, -0.3f, 0.0f));
        PartDefinition p_r_horn_tip = p_r_horn.addOrReplaceChild("r_horn_tip", CubeListBuilder.create()
                        .texOffs(58, 59).addBox(-1.0f, -1.0f, 0.0f, 2.0f, 2.0f, 7.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 6.5f, 0.5f, 0.0f, 0.0f));
        PartDefinition p_r_fang = p_head.addOrReplaceChild("r_fang", CubeListBuilder.create()
                        .texOffs(130, 70).addBox(-0.5f, 0.0f, -0.5f, 1.0f, 3.0f, 1.0f),
                PartPose.offsetAndRotation(-3.0f, 2.5f, -16.5f, 0.0f, 0.0f, 0.0f));
        PartDefinition p_r_arm = p_body.addOrReplaceChild("r_arm", CubeListBuilder.create()
                        .texOffs(34, 45).addBox(-2.5f, -1.0f, -3.0f, 5.0f, 8.0f, 6.0f),
                PartPose.offsetAndRotation(-6.5f, 1.0f, -8.0f, 0.35f, 0.0f, 0.35f));
        PartDefinition p_r_fore = p_r_arm.addOrReplaceChild("r_fore", CubeListBuilder.create()
                        .texOffs(186, 45).addBox(-2.0f, 0.0f, -2.0f, 4.0f, 6.0f, 5.0f),
                PartPose.offsetAndRotation(0.0f, 6.5f, 0.0f, -0.6f, 0.0f, -0.35f));
        PartDefinition p_r_hand = p_r_fore.addOrReplaceChild("r_hand", CubeListBuilder.create()
                        .texOffs(76, 59).addBox(-3.0f, 0.0f, -5.0f, 6.0f, 2.0f, 7.0f),
                PartPose.offsetAndRotation(0.0f, 5.0f, 0.0f, 0.25f, 0.0f, 0.0f));
        PartDefinition p_r_leg = p_rump.addOrReplaceChild("r_leg", CubeListBuilder.create()
                        .texOffs(40, 26).addBox(-3.0f, -2.0f, -4.0f, 6.0f, 9.0f, 8.0f),
                PartPose.offsetAndRotation(-7.0f, 0.0f, 8.0f, -0.3f, 0.0f, 0.3f));
        PartDefinition p_r_shin = p_r_leg.addOrReplaceChild("r_shin", CubeListBuilder.create()
                        .texOffs(204, 45).addBox(-2.0f, 0.0f, -2.0f, 4.0f, 6.0f, 5.0f),
                PartPose.offsetAndRotation(0.0f, 6.0f, 1.0f, 0.6f, 0.0f, -0.3f));
        PartDefinition p_r_foot = p_r_shin.addOrReplaceChild("r_foot", CubeListBuilder.create()
                        .texOffs(102, 59).addBox(-3.0f, 0.0f, -5.0f, 6.0f, 2.0f, 7.0f),
                PartPose.offsetAndRotation(0.0f, 5.0f, 0.0f, -0.3f, 0.0f, 0.0f));
        PartDefinition p_l_horn = p_head.addOrReplaceChild("l_horn", CubeListBuilder.create()
                        .texOffs(38, 59).addBox(-1.5f, -1.5f, 0.0f, 3.0f, 3.0f, 7.0f),
                PartPose.offsetAndRotation(4.0f, -3.5f, -2.0f, 0.35f, 0.3f, 0.0f));
        PartDefinition p_l_horn_tip = p_l_horn.addOrReplaceChild("l_horn_tip", CubeListBuilder.create()
                        .texOffs(128, 59).addBox(-1.0f, -1.0f, 0.0f, 2.0f, 2.0f, 7.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 6.5f, 0.5f, 0.0f, 0.0f));
        PartDefinition p_l_fang = p_head.addOrReplaceChild("l_fang", CubeListBuilder.create()
                        .texOffs(134, 70).addBox(-0.5f, 0.0f, -0.5f, 1.0f, 3.0f, 1.0f),
                PartPose.offsetAndRotation(3.0f, 2.5f, -16.5f, 0.0f, 0.0f, 0.0f));
        PartDefinition p_l_arm = p_body.addOrReplaceChild("l_arm", CubeListBuilder.create()
                        .texOffs(56, 45).addBox(-2.5f, -1.0f, -3.0f, 5.0f, 8.0f, 6.0f),
                PartPose.offsetAndRotation(6.5f, 1.0f, -8.0f, 0.35f, 0.0f, -0.35f));
        PartDefinition p_l_fore = p_l_arm.addOrReplaceChild("l_fore", CubeListBuilder.create()
                        .texOffs(222, 45).addBox(-2.0f, 0.0f, -2.0f, 4.0f, 6.0f, 5.0f),
                PartPose.offsetAndRotation(0.0f, 6.5f, 0.0f, -0.6f, 0.0f, 0.35f));
        PartDefinition p_l_hand = p_l_fore.addOrReplaceChild("l_hand", CubeListBuilder.create()
                        .texOffs(146, 59).addBox(-3.0f, 0.0f, -5.0f, 6.0f, 2.0f, 7.0f),
                PartPose.offsetAndRotation(0.0f, 5.0f, 0.0f, 0.25f, 0.0f, 0.0f));
        PartDefinition p_l_leg = p_rump.addOrReplaceChild("l_leg", CubeListBuilder.create()
                        .texOffs(68, 26).addBox(-3.0f, -2.0f, -4.0f, 6.0f, 9.0f, 8.0f),
                PartPose.offsetAndRotation(7.0f, 0.0f, 8.0f, -0.3f, 0.0f, -0.3f));
        PartDefinition p_l_shin = p_l_leg.addOrReplaceChild("l_shin", CubeListBuilder.create()
                        .texOffs(0, 59).addBox(-2.0f, 0.0f, -2.0f, 4.0f, 6.0f, 5.0f),
                PartPose.offsetAndRotation(0.0f, 6.0f, 1.0f, 0.6f, 0.0f, 0.3f));
        PartDefinition p_l_foot = p_l_shin.addOrReplaceChild("l_foot", CubeListBuilder.create()
                        .texOffs(172, 59).addBox(-3.0f, 0.0f, -5.0f, 6.0f, 2.0f, 7.0f),
                PartPose.offsetAndRotation(0.0f, 5.0f, 0.0f, -0.3f, 0.0f, 0.0f));
        PartDefinition p_ring = p_l_horn.addOrReplaceChild("ring", CubeListBuilder.create()
                        .texOffs(120, 70).addBox(-2.0f, -2.0f, 0.0f, 4.0f, 4.0f, 1.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 3.0f, 0.0f, 0.0f, 0.0f));
        PartDefinition p_tail0 = p_rump.addOrReplaceChild("tail0", CubeListBuilder.create()
                        .texOffs(112, 0).addBox(-6.0f, -5.0f, 0.0f, 12.0f, 10.0f, 12.0f),
                PartPose.offsetAndRotation(0.0f, 0.5f, 13.0f, -0.12f, 0.0f, 0.0f));
        PartDefinition p_tail1 = p_tail0.addOrReplaceChild("tail1", CubeListBuilder.create()
                        .texOffs(160, 0).addBox(-5.0f, -4.0f, 0.0f, 10.0f, 8.0f, 12.0f),
                PartPose.offsetAndRotation(0.0f, 0.3f, 11.5f, -0.06f, 0.0f, 0.0f));
        PartDefinition p_tail2 = p_tail1.addOrReplaceChild("tail2", CubeListBuilder.create()
                        .texOffs(0, 26).addBox(-4.0f, -3.5f, 0.0f, 8.0f, 7.0f, 12.0f),
                PartPose.offsetAndRotation(0.0f, 0.3f, 11.5f, 0.04f, 0.0f, 0.0f));
        PartDefinition p_tail3 = p_tail2.addOrReplaceChild("tail3", CubeListBuilder.create()
                        .texOffs(96, 26).addBox(-3.0f, -2.5f, 0.0f, 6.0f, 5.0f, 12.0f),
                PartPose.offsetAndRotation(0.0f, 0.3f, 11.5f, 0.08f, 0.0f, 0.0f));
        PartDefinition p_tail4 = p_tail3.addOrReplaceChild("tail4", CubeListBuilder.create()
                        .texOffs(202, 26).addBox(-2.0f, -2.0f, 0.0f, 4.0f, 4.0f, 11.0f),
                PartPose.offsetAndRotation(0.0f, 0.3f, 11.5f, 0.06f, 0.0f, 0.0f));
        PartDefinition p_tail5 = p_tail4.addOrReplaceChild("tail5", CubeListBuilder.create()
                        .texOffs(114, 45).addBox(-1.5f, -1.5f, 0.0f, 3.0f, 3.0f, 10.0f),
                PartPose.offsetAndRotation(0.0f, 0.3f, 10.5f, 0.0f, 0.0f, 0.0f));
        PartDefinition p_spine0 = p_body.addOrReplaceChild("spine0", CubeListBuilder.create()
                        .texOffs(50, 70).addBox(-1.0f, -4.0f, -1.5f, 2.0f, 4.0f, 3.0f),
                PartPose.offsetAndRotation(0.0f, -4.5f, -11.0f, -0.45f, 0.0f, 0.0f));
        PartDefinition p_spine1 = p_body.addOrReplaceChild("spine1", CubeListBuilder.create()
                        .texOffs(20, 70).addBox(-1.0f, -5.0f, -1.5f, 2.0f, 5.0f, 3.0f),
                PartPose.offsetAndRotation(0.0f, -4.5f, -6.5f, -0.45f, 0.0f, 0.0f));
        PartDefinition p_spine2 = p_body.addOrReplaceChild("spine2", CubeListBuilder.create()
                        .texOffs(198, 59).addBox(-1.0f, -6.0f, -1.5f, 2.0f, 6.0f, 3.0f),
                PartPose.offsetAndRotation(0.0f, -4.5f, -2.0f, -0.45f, 0.0f, 0.0f));
        PartDefinition p_spine3 = p_rump.addOrReplaceChild("spine3", CubeListBuilder.create()
                        .texOffs(208, 59).addBox(-1.0f, -6.0f, -1.5f, 2.0f, 6.0f, 3.0f),
                PartPose.offsetAndRotation(0.0f, -5.0f, 3.0f, -0.45f, 0.0f, 0.0f));
        PartDefinition p_spine4 = p_rump.addOrReplaceChild("spine4", CubeListBuilder.create()
                        .texOffs(30, 70).addBox(-1.0f, -5.0f, -1.5f, 2.0f, 5.0f, 3.0f),
                PartPose.offsetAndRotation(0.0f, -5.0f, 7.5f, -0.45f, 0.0f, 0.0f));
        PartDefinition p_spine5 = p_rump.addOrReplaceChild("spine5", CubeListBuilder.create()
                        .texOffs(40, 70).addBox(-1.0f, -5.0f, -1.5f, 2.0f, 5.0f, 3.0f),
                PartPose.offsetAndRotation(0.0f, -5.0f, 12.0f, -0.45f, 0.0f, 0.0f));
        PartDefinition p_spine_n0 = p_neck0.addOrReplaceChild("spine_n0", CubeListBuilder.create()
                        .texOffs(60, 70).addBox(-1.0f, -4.0f, -1.5f, 2.0f, 4.0f, 3.0f),
                PartPose.offsetAndRotation(0.0f, -4.5f, -4.5f, -0.45f, 0.0f, 0.0f));
        PartDefinition p_spine_n1 = p_neck1.addOrReplaceChild("spine_n1", CubeListBuilder.create()
                        .texOffs(90, 70).addBox(-1.0f, -3.0f, -1.5f, 2.0f, 3.0f, 3.0f),
                PartPose.offsetAndRotation(0.0f, -3.5f, -4.0f, -0.45f, 0.0f, 0.0f));
        PartDefinition p_spine_t0 = p_tail0.addOrReplaceChild("spine_t0", CubeListBuilder.create()
                        .texOffs(70, 70).addBox(-1.0f, -4.0f, -1.5f, 2.0f, 4.0f, 3.0f),
                PartPose.offsetAndRotation(0.0f, -4.5f, 6.0f, -0.45f, 0.0f, 0.0f));
        PartDefinition p_spine_t1 = p_tail1.addOrReplaceChild("spine_t1", CubeListBuilder.create()
                        .texOffs(80, 70).addBox(-1.0f, -4.0f, -1.5f, 2.0f, 4.0f, 3.0f),
                PartPose.offsetAndRotation(0.0f, -3.5f, 6.0f, -0.45f, 0.0f, 0.0f));
        PartDefinition p_spine_t2 = p_tail2.addOrReplaceChild("spine_t2", CubeListBuilder.create()
                        .texOffs(100, 70).addBox(-1.0f, -3.0f, -1.5f, 2.0f, 3.0f, 3.0f),
                PartPose.offsetAndRotation(0.0f, -3.0f, 6.0f, -0.45f, 0.0f, 0.0f));
        PartDefinition p_spine_t3 = p_tail3.addOrReplaceChild("spine_t3", CubeListBuilder.create()
                        .texOffs(110, 70).addBox(-1.0f, -3.0f, -1.5f, 2.0f, 3.0f, 3.0f),
                PartPose.offsetAndRotation(0.0f, -2.0f, 6.0f, -0.45f, 0.0f, 0.0f));
        // <생성 끝>
        return LayerDefinition.create(mesh, 256, 256);
    }

    @Override
    public void setupAnim(KfolkRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks, w = s.walkAnimationPos * 0.6f, a = Math.min(1.0f, s.walkAnimationSpeed);
        // 도마뱀처럼 몸을 좌우로 틀며 긴다: 마주 보는 다리끼리 함께 움직인다
        float sway = Mth.sin(w) * 0.16f * a;
        this.rump.yRot = sway;
        this.rArm.xRot += Mth.cos(w) * 0.6f * a;
        this.lArm.xRot -= Mth.cos(w) * 0.6f * a;
        this.rLeg.xRot -= Mth.cos(w) * 0.5f * a;
        this.lLeg.xRot += Mth.cos(w) * 0.5f * a;
        this.body.y += Mth.sin(t * 0.06f) * 0.25f;            // 느린 숨
        float yaw = Mth.clamp(s.yRot, -50.0f, 50.0f) * Mth.DEG_TO_RAD;
        this.neck0.yRot = yaw * 0.35f - sway * 0.6f;
        this.neck1.yRot = yaw * 0.35f;
        this.head.yRot = yaw * 0.3f;
        float bite = Mth.sin(s.attackTime * Mth.PI);
        this.neck0.xRot += bite * 0.3f + Mth.sin(t * 0.05f) * 0.03f;
        this.head.xRot += s.xRot * Mth.DEG_TO_RAD * 0.5f;
        this.jaw.xRot += bite * 0.7f + (s.hunting ? 0.16f + Mth.sin(t * 0.12f) * 0.05f : 0.0f);
        for (int i = 0; i < TAIL; i++) this.tail[i].yRot = Mth.sin(t * 0.05f - i * 0.6f) * 0.1f - sway * 0.7f + Mth.sin(w - 0.6f * (i + 1)) * 0.12f * a;
    }
}
