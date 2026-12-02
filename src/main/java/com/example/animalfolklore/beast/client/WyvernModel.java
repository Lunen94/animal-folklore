package com.example.animalfolklore.beast.client;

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
 * 와이번 모델 (텍스처 128x128): 박쥐처럼 날개가 곧 앞발인 네발짐승. 뒷다리 둘, 날개 팔 둘(위팔·아래팔·손목의 발톱·긴 날개 손가락),
 * 가시 돋은 등줄기, 끝에 독침이 달린 긴 꼬리.
 * 땅에서는 날개 손가락을 접어 팔에 붙이고 손목으로 땅을 짚어 네 발로 걷는다. 하늘에서는 팔과 손가락을 쭉 펴 날개막을 편다.
 * 상태: 0 앉음 · 1 비행 · 2 내려앉음(네 발로 버팀). 좌표계: Y=24 지면, 앞 -Z.
 */
public class WyvernModel extends EntityModel<BeastRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("wyvern"), "main");

    private final ModelPart body, neck, neck2, head, jaw, tail1, tail2, tail3, tail4;
    private final ModelPart lWing, lFore, rWing, rFore, lInner, lMem, rInner, rMem, lFinger, rFinger, lFold, rFold;
    private final ModelPart lThigh, lShin, lFoot, rThigh, rShin, rFoot;

    public WyvernModel(ModelPart root) {
        super(root);
        ModelPart all = root.getChild("all");
        this.body = all.getChild("body");
        this.neck = this.body.getChild("neck");
        this.neck2 = this.neck.getChild("neck2");
        this.head = this.neck2.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.tail1 = this.body.getChild("tail1");
        this.tail2 = this.tail1.getChild("tail2");
        this.tail3 = this.tail2.getChild("tail3");
        this.tail4 = this.tail3.getChild("tail4");
        this.lWing = this.body.getChild("l_wing");
        this.lFore = this.lWing.getChild("l_fore");
        this.rWing = this.body.getChild("r_wing");
        this.rFore = this.rWing.getChild("r_fore");
        this.lInner = this.lWing.getChild("l_inner");
        this.lFinger = this.lFore.getChild("l_finger");
        this.lMem = this.lFinger.getChild("l_mem");
        this.rInner = this.rWing.getChild("r_inner");
        this.rFinger = this.rFore.getChild("r_finger");
        this.rMem = this.rFinger.getChild("r_mem");
        this.lFold = this.body.getChild("l_fold");
        this.rFold = this.body.getChild("r_fold");
        this.lThigh = all.getChild("l_thigh");
        this.lShin = this.lThigh.getChild("l_shin");
        this.lFoot = this.lShin.getChild("l_foot");
        this.rThigh = all.getChild("r_thigh");
        this.rShin = this.rThigh.getChild("r_shin");
        this.rFoot = this.rShin.getChild("r_foot");
    }

    private static CubeListBuilder spike() {
        return CubeListBuilder.create().texOffs(28, 96).addBox(-0.5f, -3.0f, -0.5f, 1.0f, 3.0f, 1.0f);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition all = root.addOrReplaceChild("all", CubeListBuilder.create(), PartPose.ZERO);

        PartDefinition body = all.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0f, -5.0f, -11.0f, 12.0f, 10.0f, 22.0f),
                PartPose.offset(0.0f, 8.0f, 0.0f));
        for (int i = 0; i < 5; i++) {
            body.addOrReplaceChild("spike" + i, spike(), PartPose.offset(0.0f, -5.0f, -8.0f + i * 4.0f));
        }

        // 목 둘 + 머리
        PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(68, 0).addBox(-3.5f, -3.5f, -8.0f, 7.0f, 7.0f, 8.0f),
                PartPose.offsetAndRotation(0.0f, -1.0f, -10.0f, -0.55f, 0.0f, 0.0f));
        neck.addOrReplaceChild("spike_n", spike(), PartPose.offset(0.0f, -3.5f, -4.0f));
        PartDefinition neck2 = neck.addOrReplaceChild("neck2", CubeListBuilder.create().texOffs(68, 0).addBox(-3.5f, -3.5f, -8.0f, 7.0f, 7.0f, 8.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -7.5f, 0.4f, 0.0f, 0.0f));
        neck2.addOrReplaceChild("spike_n2", spike(), PartPose.offset(0.0f, -3.5f, -4.0f));
        PartDefinition head = neck2.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 32).addBox(-4.0f, -3.5f, -9.0f, 8.0f, 7.0f, 9.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -7.0f, 0.25f, 0.0f, 0.0f));
        PartDefinition snout = head.addOrReplaceChild("snout", CubeListBuilder.create().texOffs(34, 32).addBox(-3.0f, -2.0f, -6.0f, 6.0f, 4.0f, 6.0f),
                PartPose.offset(0.0f, 0.5f, -8.5f));
        // 독니: 위턱 앞 둘, 가운데 둘
        CubeListBuilder fang = CubeListBuilder.create().texOffs(80, 32).addBox(-0.5f, 0.0f, -0.5f, 1.0f, 2.0f, 1.0f);
        snout.addOrReplaceChild("fang_fl", fang, PartPose.offset(-2.3f, 2.0f, -5.0f));
        snout.addOrReplaceChild("fang_fr", fang, PartPose.offset(2.3f, 2.0f, -5.0f));
        snout.addOrReplaceChild("fang_bl", fang, PartPose.offset(-2.3f, 2.0f, -2.0f));
        snout.addOrReplaceChild("fang_br", fang, PartPose.offset(2.3f, 2.0f, -2.0f));
        head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(58, 32).addBox(-2.5f, 0.0f, -6.0f, 5.0f, 2.0f, 6.0f),
                PartPose.offset(0.0f, 2.2f, -8.0f));
        CubeListBuilder horn = CubeListBuilder.create().texOffs(84, 32).addBox(-1.0f, -1.0f, 0.0f, 2.0f, 2.0f, 7.0f);
        head.addOrReplaceChild("horn_l", horn, PartPose.offsetAndRotation(3.0f, -3.0f, -2.0f, 0.4f, 0.0f, -0.3f));
        head.addOrReplaceChild("horn_r", horn, PartPose.offsetAndRotation(-3.0f, -3.0f, -2.0f, 0.4f, 0.0f, 0.3f));

        // 꼬리 넷 + 독침
        PartDefinition t1 = body.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(0, 82).addBox(-3.0f, -3.0f, 0.0f, 6.0f, 6.0f, 8.0f),
                PartPose.offsetAndRotation(0.0f, 1.0f, 10.0f, -0.1f, 0.0f, 0.0f));
        t1.addOrReplaceChild("spike_t1", spike(), PartPose.offset(0.0f, -3.0f, 4.0f));
        PartDefinition t2 = t1.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(28, 82).addBox(-2.5f, -2.5f, 0.0f, 5.0f, 5.0f, 8.0f),
                PartPose.offset(0.0f, 0.0f, 8.0f));
        t2.addOrReplaceChild("spike_t2", spike(), PartPose.offset(0.0f, -2.5f, 4.0f));
        PartDefinition t3 = t2.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(54, 82).addBox(-2.0f, -2.0f, 0.0f, 4.0f, 4.0f, 8.0f),
                PartPose.offset(0.0f, 0.0f, 8.0f));
        PartDefinition t4 = t3.addOrReplaceChild("tail4", CubeListBuilder.create().texOffs(78, 82).addBox(-1.5f, -1.5f, 0.0f, 3.0f, 3.0f, 8.0f),
                PartPose.offset(0.0f, 0.0f, 8.0f));
        t4.addOrReplaceChild("barb_h", CubeListBuilder.create().texOffs(0, 96).addBox(-3.0f, -0.5f, 0.0f, 6.0f, 1.0f, 8.0f),
                PartPose.offset(0.0f, 0.0f, 8.0f));
        t4.addOrReplaceChild("barb_v", CubeListBuilder.create().texOffs(0, 106).addBox(-0.5f, -3.0f, 0.0f, 1.0f, 6.0f, 8.0f),
                PartPose.offset(0.0f, 0.0f, 8.0f));

        // 날개 (왼쪽: +x, 오른쪽: -x)
        PartDefinition lw = body.addOrReplaceChild("l_wing", CubeListBuilder.create().texOffs(64, 48).addBox(0.0f, -1.5f, -1.5f, 12.0f, 3.0f, 3.0f),
                PartPose.offset(6.0f, -3.0f, -5.0f));
        lw.addOrReplaceChild("l_inner", CubeListBuilder.create().texOffs(64, 64).addBox(0.0f, 0.0f, 1.5f, 12.0f, 1.0f, 12.0f), PartPose.ZERO);
        PartDefinition lf = lw.addOrReplaceChild("l_fore", CubeListBuilder.create().texOffs(94, 48).addBox(0.0f, -1.0f, -1.0f, 14.0f, 2.0f, 2.0f),
                PartPose.offset(12.0f, 0.0f, 0.0f));
        lf.addOrReplaceChild("l_hand", CubeListBuilder.create().texOffs(24, 48).addBox(-1.5f, -1.0f, -2.5f, 3.0f, 3.0f, 3.0f), PartPose.offset(14.0f, 0.0f, 0.0f));
        PartDefinition lfi = lf.addOrReplaceChild("l_finger", CubeListBuilder.create().texOffs(94, 48).addBox(0.0f, -1.0f, -1.0f, 14.0f, 2.0f, 2.0f),
                PartPose.offset(14.0f, 0.0f, 0.0f));
        lfi.addOrReplaceChild("l_mem", CubeListBuilder.create().texOffs(0, 64).addBox(-14.0f, 0.0f, 1.0f, 16.0f, 1.0f, 16.0f), PartPose.ZERO);
        PartDefinition rw = body.addOrReplaceChild("r_wing", CubeListBuilder.create().texOffs(64, 48).mirror().addBox(-12.0f, -1.5f, -1.5f, 12.0f, 3.0f, 3.0f),
                PartPose.offset(-6.0f, -3.0f, -5.0f));
        rw.addOrReplaceChild("r_inner", CubeListBuilder.create().texOffs(64, 64).mirror().addBox(-12.0f, 0.0f, 1.5f, 12.0f, 1.0f, 12.0f), PartPose.ZERO);
        PartDefinition rf = rw.addOrReplaceChild("r_fore", CubeListBuilder.create().texOffs(94, 48).mirror().addBox(-14.0f, -1.0f, -1.0f, 14.0f, 2.0f, 2.0f),
                PartPose.offset(-12.0f, 0.0f, 0.0f));
        rf.addOrReplaceChild("r_hand", CubeListBuilder.create().texOffs(24, 48).addBox(-1.5f, -1.0f, -2.5f, 3.0f, 3.0f, 3.0f), PartPose.offset(-14.0f, 0.0f, 0.0f));
        PartDefinition rfi = rf.addOrReplaceChild("r_finger", CubeListBuilder.create().texOffs(94, 48).mirror().addBox(-14.0f, -1.0f, -1.0f, 14.0f, 2.0f, 2.0f),
                PartPose.offset(-14.0f, 0.0f, 0.0f));
        rfi.addOrReplaceChild("r_mem", CubeListBuilder.create().texOffs(0, 64).mirror().addBox(-2.0f, 0.0f, 1.0f, 16.0f, 1.0f, 16.0f), PartPose.ZERO);

        // 땅에서 접은 날개: 옆구리에 세워 붙인 날개막 + 위 모서리의 날개 손가락뼈 (끝이 어깨 위로 솟는다)
        for (int side = 0; side < 2; side++) {
            float sx = side == 0 ? 6.3f : -7.3f;
            CubeListBuilder fold = CubeListBuilder.create().texOffs(40, 100).addBox(0.0f, -1.0f, 0.0f, 1.0f, 9.0f, 16.0f);
            if (side == 1) fold.mirror();
            PartDefinition f = body.addOrReplaceChild(side == 0 ? "l_fold" : "r_fold", fold,
                    PartPose.offsetAndRotation(sx, -7.0f, -7.0f, 0.12f, 0.0f, side == 0 ? -0.18f : 0.18f));
            f.addOrReplaceChild("rod", CubeListBuilder.create().texOffs(76, 100).addBox(-0.5f, -2.0f, -1.0f, 2.0f, 2.0f, 16.0f), PartPose.ZERO);
            f.addOrReplaceChild("tip", CubeListBuilder.create().texOffs(28, 96).addBox(-0.5f, -4.0f, -0.5f, 1.0f, 4.0f, 1.0f),
                    PartPose.offsetAndRotation(0.5f, -1.5f, 0.0f, -0.5f, 0.0f, 0.0f));
        }

        // 뒷다리 둘
        for (int side = 0; side < 2; side++) {
            String p = side == 0 ? "l_" : "r_";
            float x = side == 0 ? 6.0f : -6.0f;
            PartDefinition thigh = all.addOrReplaceChild(p + "thigh", CubeListBuilder.create().texOffs(0, 48).addBox(-3.0f, 0.0f, -3.0f, 6.0f, 8.0f, 6.0f),
                    PartPose.offsetAndRotation(x, 11.0f, 5.0f, -0.55f, 0.0f, 0.0f));
            PartDefinition shin = thigh.addOrReplaceChild(p + "shin", CubeListBuilder.create().texOffs(24, 48).addBox(-2.0f, 0.0f, -2.0f, 4.0f, 8.0f, 4.0f),
                    PartPose.offsetAndRotation(0.0f, 7.5f, 0.0f, 1.2f, 0.0f, 0.0f));
            shin.addOrReplaceChild(p + "foot", CubeListBuilder.create().texOffs(40, 48).addBox(-2.5f, -1.0f, -5.0f, 5.0f, 2.0f, 7.0f),
                    PartPose.offsetAndRotation(0.0f, 7.5f, 0.0f, -0.65f, 0.0f, 0.0f));
        }
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(BeastRenderState s) {
        super.setupAnim(s);
        float age = s.ageInTicks;
        int st = s.wyvernState;
        float atk = Mth.sin(s.attackTime * Mth.PI);
        float sway = Mth.sin(age * 0.08f);
        // 땅에서는 날개막을 손가락에 붙여 접는다 (하늘에서만 편다)
        boolean air = st == 1;
        for (ModelPart m : new ModelPart[] {this.lInner, this.lMem, this.rInner, this.rMem}) {
            m.visible = air;   // 땅에선 펼친 막 대신 옆구리에 접은 날개를 보인다
        }
        this.lFinger.visible = this.rFinger.visible = air;
        this.lFold.visible = this.rFold.visible = !air;
        // 머리: 바라보는 쪽으로, 물 때 아래턱이 열린다
        this.neck.xRot = -0.55f + (st == 1 ? -0.1f : 0.0f);
        this.neck2.xRot = 0.4f + atk * 0.5f;
        this.neck.yRot = s.yRot * 0.4f * Mth.DEG_TO_RAD;
        this.neck2.yRot = s.yRot * 0.4f * Mth.DEG_TO_RAD;
        this.head.xRot = 0.25f + s.xRot * 0.3f * Mth.DEG_TO_RAD;
        this.jaw.xRot = 0.1f + atk * 0.8f + (st == 0 ? 0.0f : 0.15f + Math.abs(sway) * 0.1f);

        // 꼬리: 느리게 흔들리고, 독침을 모을 때는 치켜든다
        float raise = s.tailRaised ? 1.0f : 0.0f;
        this.tail1.xRot = -0.1f - raise * 0.7f;
        this.tail2.xRot = -raise * 0.5f + 0.05f;
        this.tail3.xRot = -raise * 0.6f;
        this.tail4.xRot = -raise * 0.7f - 0.1f;
        this.tail1.yRot = Mth.sin(age * 0.07f) * 0.18f;
        this.tail2.yRot = Mth.sin(age * 0.07f - 0.7f) * 0.2f;
        this.tail3.yRot = Mth.sin(age * 0.07f - 1.4f) * 0.22f;
        this.tail4.yRot = Mth.sin(age * 0.07f - 2.1f) * 0.25f;

        float walk = Mth.cos(s.walkAnimationPos * 0.6f) * Math.min(1.0f, s.walkAnimationSpeed);
        if (air) {
            // 비행: 팔·손가락을 쭉 펴고 날갯짓, 뒷다리는 뒤로 접는다
            float flap = Mth.sin(age * 0.32f);
            this.lWing.zRot = -flap * 0.9f - 0.15f;
            this.rWing.zRot = flap * 0.9f + 0.15f;
            this.lFore.zRot = -flap * 0.4f;
            this.rFore.zRot = flap * 0.4f;
            this.lFinger.zRot = -flap * 0.25f;
            this.rFinger.zRot = flap * 0.25f;
            this.lWing.yRot = this.rWing.yRot = this.lFore.yRot = this.rFore.yRot = 0.0f;
            this.lFinger.yRot = this.rFinger.yRot = 0.0f;
            this.body.y = 8.0f + Mth.cos(age * 0.32f) * 0.8f;
            this.body.xRot = 0.0f;
            this.lThigh.xRot = this.rThigh.xRot = 0.7f;
            this.lShin.xRot = this.rShin.xRot = 0.9f;
            this.lFoot.xRot = this.rFoot.xRot = 0.2f;
        } else {
            // 땅: 박쥐처럼 날개 팔로 땅을 짚는다. 위팔은 아래·바깥으로, 아래팔은 손목이 땅에 닿게,
            // 날개 손가락은 팔을 따라 뒤·위로 접어 붙인다. 걸을 때 앞발(날개 팔)과 뒷다리가 엇갈린다.
            float crouch = st == 2 ? 1.0f : 0.0f;
            float breathe = st == 0 ? sway * 0.03f : 0.0f;
            this.lWing.zRot = 0.9f + breathe;
            this.rWing.zRot = -0.9f - breathe;
            this.lFore.zRot = -0.15f;
            this.rFore.zRot = 0.15f;
            this.lWing.yRot = 0.25f + walk * 0.35f;
            this.rWing.yRot = -0.25f + walk * 0.35f;
            this.lFore.yRot = -0.25f;
            this.rFore.yRot = 0.25f;
            this.lFinger.zRot = -2.7f;
            this.rFinger.zRot = 2.7f;
            this.lFinger.yRot = -0.6f;
            this.rFinger.yRot = 0.6f;
            this.body.y = 8.0f + sway * 0.2f + crouch * 0.6f;
            this.body.xRot = 0.0f;
            this.lThigh.xRot = -0.55f - walk * 0.4f;
            this.rThigh.xRot = -0.55f + walk * 0.4f;
            this.lShin.xRot = this.rShin.xRot = 1.2f;
            this.lFoot.xRot = this.rFoot.xRot = -0.65f;
        }
    }
}
