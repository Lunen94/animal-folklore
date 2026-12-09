package com.example.animalfolklore.qilin.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.qilin.QilinEntity;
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
 * 기린 (텍스처 128x128): 사슴의 몸, 말의 발굽, 소의 꼬리, 용의 머리(주둥이·아래턱·수염·턱수염)에 외뿔, 목덜미의 불꽃 갈기, 등의 비늘 지느러미.
 * 렌더러가 2배로 키운다.
 */
public class QilinModel extends EntityModel<QilinRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("qilin"), "main");
    private static final float NECK_TILT = 0.45f;
    private final ModelPart body, neck, head, jaw, mane, tail, frontR, frontL, backR, backL, whiskerR, whiskerL;

    public QilinModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.neck = root.getChild("neck");
        this.head = this.neck.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.whiskerR = this.head.getChild("whisker_r");
        this.whiskerL = this.head.getChild("whisker_l");
        this.mane = this.neck.getChild("mane");
        this.tail = root.getChild("tail");
        this.frontR = root.getChild("front_r");
        this.frontL = root.getChild("front_l");
        this.backR = root.getChild("back_r");
        this.backL = root.getChild("back_l");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-6, -6, -15, 12, 10, 30), PartPose.offset(0, 11, 0));
        body.addOrReplaceChild("ridge", CubeListBuilder.create().texOffs(40, 64).addBox(-1, -2, -14, 2, 2, 28), PartPose.offset(0, -6, 0));
        PartDefinition neck = root.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(0, 40).addBox(-3, -16, -3, 6, 16, 6),
                PartPose.offsetAndRotation(0, 8, -12, NECK_TILT, 0, 0));
        neck.addOrReplaceChild("mane", CubeListBuilder.create().texOffs(96, 0).addBox(0, 0, 0, 0, 16, 5), PartPose.offset(0, -16, 2.5f));
        PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(24, 40).addBox(-4, -6, -5, 8, 7, 9)
                .texOffs(58, 40).addBox(-3, -4, -12, 6, 5, 7), PartPose.offsetAndRotation(0, -16, 0, -NECK_TILT, 0, 0));
        head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(84, 40).addBox(-2.5f, 0, -6, 5, 2, 6), PartPose.offset(0, 1, -5.5f));
        head.addOrReplaceChild("horn", CubeListBuilder.create().texOffs(88, 0).addBox(-1, -9, -1, 2, 9, 2),
                PartPose.offsetAndRotation(0, -6, -2, -0.55f, 0, 0));
        head.addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(108, 0).addBox(-1, -3, 0, 2, 3, 1),
                PartPose.offsetAndRotation(-3.5f, -5, 1, 0, 0, -0.7f));
        head.addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(108, 0).mirror().addBox(-1, -3, 0, 2, 3, 1),
                PartPose.offsetAndRotation(3.5f, -5, 1, 0, 0, 0.7f));
        head.addOrReplaceChild("beard", CubeListBuilder.create().texOffs(108, 8).addBox(-2, 0, 0, 4, 5, 0), PartPose.offset(0, 1, -9));
        head.addOrReplaceChild("whisker_r", CubeListBuilder.create().texOffs(0, 124).addBox(-8, -0.5f, 0, 8, 1, 0),
                PartPose.offsetAndRotation(-3, -2, -11, 0, 0.5f, 0.3f));
        head.addOrReplaceChild("whisker_l", CubeListBuilder.create().texOffs(0, 124).mirror().addBox(0, -0.5f, 0, 8, 1, 0),
                PartPose.offsetAndRotation(3, -2, -11, 0, -0.5f, -0.3f));
        PartDefinition tail = root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(16, 64).addBox(-1, 0, -1, 2, 12, 2),
                PartPose.offsetAndRotation(0, 7, 15, 0.5f, 0, 0));
        tail.addOrReplaceChild("tuft", CubeListBuilder.create().texOffs(24, 64).addBox(-2, 0, -2, 4, 6, 4), PartPose.offset(0, 11, 0));
        // 다리 바깥면이 몸통 옆면(x = ±6)과 겹치면 깜빡이므로 0.2만큼 안으로 넣는다
        root.addOrReplaceChild("front_r", CubeListBuilder.create().texOffs(0, 64).addBox(-2, 0, -2, 4, 13, 4), PartPose.offset(-3.8f, 11, -11));
        root.addOrReplaceChild("front_l", CubeListBuilder.create().texOffs(0, 64).mirror().addBox(-2, 0, -2, 4, 13, 4), PartPose.offset(3.8f, 11, -11));
        root.addOrReplaceChild("back_r", CubeListBuilder.create().texOffs(0, 64).addBox(-2, 0, -2, 4, 13, 4), PartPose.offset(-3.8f, 11, 11));
        root.addOrReplaceChild("back_l", CubeListBuilder.create().texOffs(0, 64).mirror().addBox(-2, 0, -2, 4, 13, 4), PartPose.offset(3.8f, 11, 11));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(QilinRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks;
        float walk = s.walkAnimationPos, amt = Math.min(1.0f, s.walkAnimationSpeed);
        this.neck.yRot = Mth.clamp(s.yRot, -40, 40) * Mth.DEG_TO_RAD * 0.6f;
        this.head.yRot = Mth.clamp(s.yRot, -40, 40) * Mth.DEG_TO_RAD * 0.4f;
        this.neck.xRot = NECK_TILT + s.xRot * Mth.DEG_TO_RAD * 0.5f + Mth.sin(t * 0.06f) * 0.03f;
        this.jaw.xRot = 0.05f + Mth.sin(t * 0.08f) * 0.04f;
        this.mane.yRot = Mth.sin(t * 0.12f) * 0.15f;
        this.whiskerR.yRot = 0.5f + Mth.sin(t * 0.09f) * 0.15f;
        this.whiskerL.yRot = -0.5f - Mth.sin(t * 0.09f + 1.0f) * 0.15f;
        this.tail.xRot = 0.5f + Mth.sin(t * 0.1f) * 0.1f + amt * 0.3f;
        this.tail.zRot = Mth.sin(t * 0.07f) * 0.15f;
        float stride = 0.9f;
        this.frontR.xRot = Mth.cos(walk * 0.6662f) * stride * amt;
        this.frontL.xRot = Mth.cos(walk * 0.6662f + Mth.PI) * stride * amt;
        this.backR.xRot = Mth.cos(walk * 0.6662f + Mth.PI) * stride * amt;
        this.backL.xRot = Mth.cos(walk * 0.6662f) * stride * amt;
        switch (s.cast) {
            case QilinEntity.KICK -> {          // 앞발을 치켜들어 내려찬다
                this.body.xRot = -0.25f;
                this.frontR.xRot = -1.5f + Mth.sin(t * 0.8f) * 0.4f;
                this.frontL.xRot = -1.2f - Mth.sin(t * 0.8f) * 0.4f;
                this.frontR.y = 8; this.frontL.y = 8;
                this.neck.xRot -= 0.3f;
            }
            case QilinEntity.DASH, QilinEntity.SCALES -> {      // 질주 · 허공 달리기
                float g = t * 0.9f;
                this.frontR.xRot = Mth.cos(g) * 1.2f;
                this.frontL.xRot = Mth.cos(g + 0.6f) * 1.2f;
                this.backR.xRot = Mth.cos(g + Mth.PI) * 1.2f;
                this.backL.xRot = Mth.cos(g + Mth.PI + 0.6f) * 1.2f;
                this.neck.xRot += 0.35f;
                this.tail.xRot = 1.3f;
            }
            case QilinEntity.THUNDER -> {       // 고개를 숙여 뿔을 앞으로
                this.neck.xRot += 0.8f;
                this.head.xRot = -NECK_TILT + 0.4f;
            }
            case QilinEntity.GALE -> {          // 고개를 쳐들고 크게 울부짖는다
                this.neck.xRot -= 0.45f;
                this.head.xRot = -NECK_TILT - 0.35f;
                this.jaw.xRot = 0.7f;
            }
            case QilinEntity.MIASMA -> {        // 몸을 떨며 독기를 뿜는다
                this.body.zRot = Mth.sin(t * 2.5f) * 0.06f;
                this.neck.xRot += 0.2f;
            }
            case QilinEntity.FROST -> {         // 갈기를 턴다
                this.neck.zRot = Mth.sin(t * 1.6f) * 0.35f;
                this.mane.yRot = Mth.sin(t * 1.6f) * 0.6f;
            }
            case QilinEntity.GOLDEN -> {        // 앞발로 땅을 구른다
                this.frontR.xRot = -0.8f + Mth.sin(t * 0.9f) * 0.8f;
            }
            default -> { }
        }
    }
}
