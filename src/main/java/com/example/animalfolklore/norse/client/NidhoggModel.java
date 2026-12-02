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
 * 니드호그 (텍스처 256x128): 네 다리에 박쥐 날개를 따로 단 서양 드래곤. 긴 목 끝에 뒤로 휜 뿔 두 쌍과 턱 가시,
 * 등줄기와 꼬리를 따라 가시가 늘어섰고 꼬리 끝은 칼날 같다. 늘 떠 있어 날개를 천천히 치고 다리는 뒤로 늘어뜨린다.
 * 좌표: Y=24 지면, 앞 -Z.
 */
public class NidhoggModel extends EntityModel<KfolkRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("nidhogg"), "main");
    private static final int TAIL = 5;
    private final ModelPart body, neck0, neck1, neck2, head, jaw, rWing, rTip, lWing, lTip;
    private final ModelPart[] tail = new ModelPart[TAIL];

    public NidhoggModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.neck0 = this.body.getChild("neck0");
        this.neck1 = this.neck0.getChild("neck1");
        this.neck2 = this.neck1.getChild("neck2");
        this.head = this.neck2.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.rWing = this.body.getChild("r_wing");
        this.rTip = this.rWing.getChild("tip");
        this.lWing = this.body.getChild("l_wing");
        this.lTip = this.lWing.getChild("tip");
        ModelPart p = this.body;
        for (int i = 0; i < TAIL; i++) {
            p = p.getChild("tail" + i);
            this.tail[i] = p;
        }
    }

    private static void spike(PartDefinition p, String name, float x, float y, float z, float lean) {
        p.addOrReplaceChild(name, CubeListBuilder.create().texOffs(176, 32).addBox(-1.0f, -5.0f, -1.0f, 2.0f, 5.0f, 2.0f), PartPose.offsetAndRotation(x, y, z, lean, 0.0f, 0.0f));
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-7.0f, -6.0f, -13.0f, 14.0f, 12.0f, 26.0f),
                PartPose.offset(0.0f, 4.0f, 0.0f));
        for (int i = 0; i < 5; i++) spike(body, "spike" + i, 0.0f, -6.0f, -10.0f + i * 5.0f, -0.35f);
        // 목 세 마디 → 머리
        PartDefinition n0 = body.addOrReplaceChild("neck0", CubeListBuilder.create().texOffs(80, 0).addBox(-4.5f, -4.5f, -9.0f, 9.0f, 9.0f, 9.0f),
                PartPose.offsetAndRotation(0.0f, -2.0f, -12.0f, -0.55f, 0.0f, 0.0f));
        spike(n0, "spike", 0.0f, -4.5f, -4.5f, -0.4f);
        PartDefinition n1 = n0.addOrReplaceChild("neck1", CubeListBuilder.create().texOffs(116, 0).addBox(-4.0f, -4.0f, -8.0f, 8.0f, 8.0f, 8.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -8.0f, -0.25f, 0.0f, 0.0f));
        spike(n1, "spike", 0.0f, -4.0f, -4.0f, -0.4f);
        PartDefinition n2 = n1.addOrReplaceChild("neck2", CubeListBuilder.create().texOffs(148, 0).addBox(-3.5f, -3.5f, -7.0f, 7.0f, 7.0f, 7.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -7.0f, 0.35f, 0.0f, 0.0f));
        spike(n2, "spike", 0.0f, -3.5f, -3.5f, -0.4f);
        PartDefinition head = n2.addOrReplaceChild("head", CubeListBuilder.create().texOffs(176, 0).addBox(-5.0f, -5.0f, -11.0f, 10.0f, 8.0f, 12.0f)
                        .texOffs(220, 0).addBox(-3.5f, -3.0f, -19.0f, 7.0f, 5.0f, 8.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -6.0f, 0.45f, 0.0f, 0.0f));
        PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(176, 20).addBox(-3.5f, 0.0f, -10.0f, 7.0f, 2.0f, 10.0f),
                PartPose.offset(0.0f, 2.0f, -9.0f));
        for (int s = -1; s <= 1; s += 2) {
            String side = s < 0 ? "r" : "l";
            // 뒤로 휜 큰 뿔
            PartDefinition horn = head.addOrReplaceChild(side + "_horn", CubeListBuilder.create().texOffs(210, 20).addBox(-1.0f, -1.0f, 0.0f, 2.0f, 2.0f, 10.0f),
                    PartPose.offsetAndRotation(s * 3.5f, -4.5f, -1.0f, 0.45f, s * 0.35f, 0.0f));
            horn.addOrReplaceChild("tip", CubeListBuilder.create().texOffs(234, 20).addBox(-1.0f, -1.0f, 0.0f, 2.0f, 2.0f, 7.0f), PartPose.offsetAndRotation(0.0f, 0.0f, 9.5f, -0.55f, 0.0f, 0.0f));
            // 옆으로 뻗은 작은 뿔
            head.addOrReplaceChild(side + "_horn2", CubeListBuilder.create().texOffs(234, 20).addBox(-1.0f, -1.0f, 0.0f, 2.0f, 2.0f, 7.0f),
                    PartPose.offsetAndRotation(s * 5.0f, -1.5f, -2.0f, 0.15f, s * 0.9f, 0.0f));
            // 턱 가장자리의 가시 지느러미
            for (int k = 0; k < 3; k++) {
                jaw.addOrReplaceChild(side + "_frill" + k, CubeListBuilder.create().texOffs(184, 32).addBox(-0.5f, -0.5f, 0.0f, 1.0f, 1.0f, 6.0f),
                        PartPose.offsetAndRotation(s * 3.5f, 1.0f, -2.0f - k * 3.0f, 0.5f + k * 0.1f, s * 0.6f, 0.0f));
            }
            head.addOrReplaceChild(side + "_fang", CubeListBuilder.create().texOffs(198, 32).addBox(-0.5f, 0.0f, -0.5f, 1.0f, 2.0f, 1.0f), PartPose.offset(s * 2.5f, 2.0f, -17.5f));
            // 앞다리
            PartDefinition fu = body.addOrReplaceChild(side + "_arm", CubeListBuilder.create().texOffs(0, 38).addBox(-2.0f, 0.0f, -2.5f, 4.0f, 9.0f, 5.0f),
                    PartPose.offsetAndRotation(s * 6.0f, 4.0f, -9.0f, 0.5f, 0.0f, 0.0f));
            PartDefinition fl = fu.addOrReplaceChild("fore", CubeListBuilder.create().texOffs(18, 38).addBox(-1.5f, 0.0f, -2.0f, 3.0f, 9.0f, 4.0f),
                    PartPose.offsetAndRotation(0.0f, 8.5f, 0.0f, -0.7f, 0.0f, 0.0f));
            fl.addOrReplaceChild("paw", CubeListBuilder.create().texOffs(32, 38).addBox(-2.0f, 0.0f, -4.0f, 4.0f, 2.0f, 5.0f), PartPose.offsetAndRotation(0.0f, 8.5f, 0.0f, 0.6f, 0.0f, 0.0f));
            // 뒷다리
            PartDefinition th = body.addOrReplaceChild(side + "_leg", CubeListBuilder.create().texOffs(50, 38).addBox(-3.0f, 0.0f, -4.0f, 6.0f, 11.0f, 8.0f),
                    PartPose.offsetAndRotation(s * 6.0f, 3.0f, 8.0f, 0.7f, 0.0f, 0.0f));
            PartDefinition sh = th.addOrReplaceChild("shin", CubeListBuilder.create().texOffs(78, 38).addBox(-2.0f, 0.0f, -2.5f, 4.0f, 10.0f, 5.0f),
                    PartPose.offsetAndRotation(0.0f, 10.5f, 0.0f, 0.5f, 0.0f, 0.0f));
            sh.addOrReplaceChild("foot", CubeListBuilder.create().texOffs(96, 38).addBox(-2.5f, 0.0f, -5.0f, 5.0f, 2.0f, 7.0f), PartPose.offsetAndRotation(0.0f, 9.5f, 0.0f, 0.4f, 0.0f, 0.0f));
            // 박쥐 날개: 뼈대 + 뒤로 펼친 막 (두께 0), 끝마디 따로
            PartDefinition wing = body.addOrReplaceChild(side + "_wing", CubeListBuilder.create()
                            .texOffs(0, 80).addBox(s < 0 ? -24.0f : 0.0f, -1.5f, -1.5f, 24.0f, 3.0f, 3.0f)
                            .texOffs(0, 90).addBox(s < 0 ? -24.0f : 0.0f, 0.0f, 1.5f, 24.0f, 0.0f, 22.0f),
                    PartPose.offset(s * 6.5f, -5.0f, -8.0f));
            wing.addOrReplaceChild("tip", CubeListBuilder.create()
                            .texOffs(54, 80).addBox(s < 0 ? -22.0f : 0.0f, -1.0f, -1.0f, 22.0f, 2.0f, 2.0f)
                            .texOffs(92, 90).addBox(s < 0 ? -22.0f : 0.0f, 0.0f, 1.0f, 22.0f, 0.0f, 22.0f),
                    PartPose.offset(s * 24.0f, 0.0f, 0.0f));
        }
        // 꼬리 다섯 마디 → 칼날 끝
        int[][] seg = {{9, 8, 12, 120, 38}, {7, 6, 12, 162, 38}, {5, 5, 12, 200, 38}, {4, 4, 12, 0, 60}, {3, 3, 10, 32, 60}};
        PartDefinition p = body;
        for (int i = 0; i < TAIL; i++) {
            int w = seg[i][0], h = seg[i][1], l = seg[i][2];
            PartDefinition t = p.addOrReplaceChild("tail" + i, CubeListBuilder.create().texOffs(seg[i][3], seg[i][4]).addBox(-w / 2.0f, -h / 2.0f, 0.0f, w, h, l),
                    PartPose.offsetAndRotation(0.0f, i == 0 ? -1.0f : 0.0f, i == 0 ? 12.5f : seg[i - 1][2] - 0.5f, 0.12f, 0.0f, 0.0f));
            if (i < 4) spike(t, "spike", 0.0f, -h / 2.0f, l / 2.0f, -0.5f);
            p = t;
        }
        p.addOrReplaceChild("blade", CubeListBuilder.create().texOffs(58, 60).addBox(-0.5f, -3.0f, 0.0f, 1.0f, 6.0f, 8.0f), PartPose.offset(0.0f, 0.0f, 9.5f));
        return LayerDefinition.create(mesh, 256, 128);
    }

    @Override
    public void setupAnim(KfolkRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks;
        float flap = Mth.sin(t * 0.13f);
        // 날개: 천천히 크게 치고, 끝마디는 한 박자 늦게 따라온다
        this.rWing.zRot = 0.3f + flap * 0.55f;
        this.lWing.zRot = -this.rWing.zRot;
        this.rTip.zRot = 0.25f + Mth.sin(t * 0.13f - 0.8f) * 0.45f;
        this.lTip.zRot = -this.rTip.zRot;
        this.body.y += -flap * 1.2f;                     // 날갯짓에 몸이 오르내림
        // 목과 머리: 바라보는 쪽으로, 숨 쉬듯 흔들림
        float yaw = Mth.clamp(s.yRot, -45.0f, 45.0f) * Mth.DEG_TO_RAD;
        this.neck0.yRot = yaw * 0.3f;
        this.neck1.yRot = yaw * 0.3f;
        this.neck2.yRot = yaw * 0.4f;
        this.head.xRot += s.xRot * Mth.DEG_TO_RAD * 0.5f + Mth.sin(t * 0.07f) * 0.05f;
        this.jaw.xRot = 0.1f + Mth.sin(s.attackTime * Mth.PI) * 0.7f + (s.hunting ? 0.2f : 0.0f);
        // 꼬리: 물결치듯
        for (int i = 0; i < TAIL; i++) this.tail[i].yRot = Mth.sin(t * 0.09f - i * 0.6f) * 0.12f;
    }
}
