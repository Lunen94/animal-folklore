package com.example.animalfolklore.norse.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.kelite.client.EliteRenderState;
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
 * 펜리르 (텍스처 128x64): 날렵한 거대 늑대. 깊은 가슴과 잘록한 허리, 어깨를 덮은 갈기, 낮게 내민 목과 긴 주둥이, 곧게 선 뾰족한 귀,
 * 긴 다리(뒷다리는 꺾인 관절), 덥수룩한 긴 꼬리, 앞발목에 끊어진 글레이프니르의 고리. 좌표계: Y=24 지면, 앞 -Z.
 */
public class FenrirModel extends EntityModel<EliteRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("fenrir"), "main");

    private final ModelPart body, neck, head, jaw, tail1, tail2;
    private final ModelPart[] fore = new ModelPart[2], hind = new ModelPart[2], hock = new ModelPart[2];

    public FenrirModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.neck = this.body.getChild("neck");
        this.head = this.neck.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.tail1 = this.body.getChild("tail1");
        this.tail2 = this.tail1.getChild("tail2");
        for (int i = 0; i < 2; i++) {
            this.fore[i] = root.getChild("fore" + i);
            this.hind[i] = root.getChild("hind" + i);
            this.hock[i] = this.hind[i].getChild("hock");
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        // 몸: 깊은 가슴 + 잘록한 허리(배가 올라붙음) + 어깨 갈기
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.5f, -4.5f, -9.0f, 7, 9, 9)
                .texOffs(32, 0).addBox(-2.5f, -4.0f, -0.5f, 5, 6, 9), PartPose.offset(0, 9, 0));
        body.addOrReplaceChild("ruff", CubeListBuilder.create().texOffs(60, 0).addBox(-4.5f, -5.5f, -10.5f, 9, 7, 5), PartPose.ZERO);
        // 목은 낮게 앞으로, 머리는 길쭉하게
        PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(88, 0).addBox(-2.5f, -2.5f, -5.0f, 5, 5, 5),
                PartPose.offsetAndRotation(0, -1.5f, -9.5f, 0.35f, 0, 0));
        PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 20).addBox(-3.0f, -3.0f, -5.0f, 6, 6, 5)
                .texOffs(22, 20).addBox(-1.5f, -1.0f, -10.0f, 3, 3, 5), PartPose.offsetAndRotation(0, 0, -4.5f, -0.25f, 0, 0));
        head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(38, 20).addBox(-1.5f, 0, -5.0f, 3, 1, 5), PartPose.offset(0, 2.0f, -4.8f));
        head.addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(54, 20).addBox(-1, -4, -0.5f, 2, 4, 1), PartPose.offsetAndRotation(-2.0f, -2.8f, -1.5f, -0.2f, 0, -0.18f));
        head.addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(54, 20).mirror().addBox(-1, -4, -0.5f, 2, 4, 1), PartPose.offsetAndRotation(2.0f, -2.8f, -1.5f, -0.2f, 0, 0.18f));
        // 끊어진 사슬 한 가닥이 목에서 늘어진다
        body.addOrReplaceChild("chain", CubeListBuilder.create().texOffs(54, 34).addBox(-0.5f, 0, -0.5f, 1, 5, 1), PartPose.offsetAndRotation(1.5f, 1.5f, -10.0f, 0.1f, 0, 0.1f));
        // 꼬리: 처지다가 끝이 덥수룩하게
        PartDefinition t1 = body.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(0, 34).addBox(-1.5f, -1.5f, 0, 3, 3, 6),
                PartPose.offsetAndRotation(0, -3.0f, 8.0f, -0.6f, 0, 0));
        t1.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(18, 34).addBox(-2.0f, -2.0f, 0, 4, 4, 8), PartPose.offsetAndRotation(0, 0, 5.5f, -0.3f, 0, 0));
        // 앞다리: 위팔 + 아래팔 + 발, 발목에 고리
        for (int i = 0; i < 2; i++) {
            float x = i == 0 ? -2.3f : 2.3f;
            CubeListBuilder up = CubeListBuilder.create().texOffs(60, 20).addBox(-1.5f, 0, -1.5f, 3, 6, 3);
            PartDefinition f = root.addOrReplaceChild("fore" + i, i == 1 ? up.mirror() : up, PartPose.offset(x, 12.0f, -5.5f));
            PartDefinition low = f.addOrReplaceChild("low", CubeListBuilder.create().texOffs(72, 20).addBox(-1.0f, 0, -1.0f, 2, 5, 2), PartPose.offset(0, 6.0f, 0));
            low.addOrReplaceChild("cuff", CubeListBuilder.create().texOffs(42, 34).addBox(-1.5f, 0, -1.5f, 3, 1, 3), PartPose.offset(0, 2.5f, 0));
            low.addOrReplaceChild("paw", CubeListBuilder.create().texOffs(80, 20).addBox(-1.5f, 0, -2.5f, 3, 1, 4), PartPose.offset(0, 5.0f, 0));
        }
        // 뒷다리: 넓적다리는 앞으로, 정강이는 뒤로 꺾인다
        for (int i = 0; i < 2; i++) {
            float x = i == 0 ? -2.2f : 2.2f;
            CubeListBuilder th = CubeListBuilder.create().texOffs(94, 20).addBox(-2.0f, -1.0f, -2.0f, 4, 6, 4);
            PartDefinition h = root.addOrReplaceChild("hind" + i, i == 1 ? th.mirror() : th, PartPose.offsetAndRotation(x, 11.0f, 6.5f, -0.4f, 0, 0));
            PartDefinition hk = h.addOrReplaceChild("hock", CubeListBuilder.create().texOffs(110, 20).addBox(-1.0f, 0, -1.0f, 2, 9, 2), PartPose.offsetAndRotation(0, 4.5f, 0, 0.75f, 0, 0));
            hk.addOrReplaceChild("paw", CubeListBuilder.create().texOffs(80, 20).addBox(-1.5f, 0, -2.5f, 3, 1, 4), PartPose.offsetAndRotation(0, 8.5f, 0, -0.35f, 0, 0));
        }
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(EliteRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks;
        float pos = s.walkAnimationPos, spd = Math.min(1.0f, s.walkAnimationSpeed);
        float sw = Mth.cos(pos * 0.6662f) * spd;
        // 고개: 목은 좌우로, 머리는 위아래로. 사냥 중엔 머리를 더 낮추고 으르렁댄다
        this.neck.yRot = Mth.clamp(s.yRot, -60.0f, 60.0f) * Mth.DEG_TO_RAD * 0.6f;
        this.head.yRot = Mth.clamp(s.yRot, -60.0f, 60.0f) * Mth.DEG_TO_RAD * 0.4f;
        this.neck.xRot = s.hunting ? 0.6f : 0.35f;
        this.head.xRot = (s.hunting ? -0.45f : -0.25f) + s.xRot * Mth.DEG_TO_RAD * 0.5f;
        float bite = Mth.sin(s.attackTime * Mth.PI);
        this.jaw.xRot = (s.hunting ? 0.25f + Mth.sin(t * 0.3f) * 0.05f : 0.05f) + bite * 0.8f;
        this.neck.xRot -= bite * 0.4f;
        // 걸음: 대각선 다리가 같이 나간다
        this.fore[0].xRot = sw * 1.1f;
        this.fore[1].xRot = -sw * 1.1f;
        this.hind[0].xRot = -0.4f - sw * 1.0f;
        this.hind[1].xRot = -0.4f + sw * 1.0f;
        this.hock[0].xRot = this.hock[1].xRot = 0.75f;
        this.body.xRot = 0.0f;
        this.body.y = 9.0f + Mth.abs(sw) * 0.4f;
        // 꼬리: 평소엔 늘어뜨리고, 사냥 중엔 수평으로 세운다
        this.tail1.xRot = s.hunting ? -0.15f : -0.6f;
        this.tail2.xRot = s.hunting ? 0.05f : -0.3f;
        this.tail1.yRot = Mth.sin(t * (s.hunting ? 0.25f : 0.08f)) * 0.25f;
        if (s.sitting) {   // 앉음: 뒷다리를 접고 앞다리로 버틴다
            this.body.xRot = -0.45f;
            this.body.y = 11.0f;
            this.hind[0].xRot = this.hind[1].xRot = -1.4f;
            this.hock[0].xRot = this.hock[1].xRot = 1.5f;
            this.hind[0].y = this.hind[1].y = 18.5f;
            this.hind[0].z = this.hind[1].z = 4.0f;
            this.tail1.xRot = 0.4f;
            this.neck.xRot = -0.1f;
        }
    }
}
