package com.example.animalfolklore.midboss.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.midboss.LuwuEntity;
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
 * 육오 모델 (텍스처 128x128): 범의 몸, 사람의 얼굴(검은 머리칼과 수염), 부채처럼 펼친 아홉 꼬리.
 * 좌표계: Y가 아래로 증가하고 Y=24가 지면, 앞쪽은 -Z. 렌더러가 2.4배로 키운다 (몸 높이 약 3블록, 꼬리 끝 약 5블록).
 */
public class LuwuModel extends EntityModel<LuwuRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("luwu"), "main");
    private static final int TAILS = 9;
    private static final String[] LEGS = {"front_right", "front_left", "back_right", "back_left"};

    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart tailRoot;
    private final ModelPart[] tails = new ModelPart[TAILS];
    private final ModelPart[] tips = new ModelPart[TAILS];
    private final ModelPart[] legs = new ModelPart[4];

    public LuwuModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.tailRoot = this.body.getChild("tails");
        for (int i = 0; i < TAILS; i++) {
            this.tails[i] = this.tailRoot.getChild("tail" + i);
            this.tips[i] = this.tails[i].getChild("tip");
        }
        for (int i = 0; i < 4; i++) {
            this.legs[i] = root.getChild(LEGS[i]);
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-5.0f, -5.0f, -11.0f, 10.0f, 10.0f, 22.0f),
                PartPose.offset(0.0f, 9.0f, 0.0f));
        // 목갈기(검은 머리칼이 어깨까지)
        body.addOrReplaceChild("mane",
                CubeListBuilder.create().texOffs(0, 32).addBox(-6.0f, -6.0f, -3.0f, 12.0f, 12.0f, 6.0f),
                PartPose.offset(0.0f, -1.0f, -10.0f));
        // 사람 얼굴의 머리 + 머리칼
        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(40, 32).addBox(-4.0f, -5.0f, -7.0f, 8.0f, 9.0f, 7.0f)
                        .texOffs(72, 32).addBox(-4.5f, -6.0f, -6.5f, 9.0f, 2.0f, 7.0f),
                PartPose.offset(0.0f, -2.0f, -12.0f));
        head.addOrReplaceChild("beard",
                CubeListBuilder.create().texOffs(106, 32).addBox(-2.0f, 0.0f, -1.0f, 4.0f, 4.0f, 2.0f),
                PartPose.offsetAndRotation(0.0f, 4.0f, -6.0f, 0.2f, 0.0f, 0.0f));
        // 아홉 꼬리
        PartDefinition tails = body.addOrReplaceChild("tails", CubeListBuilder.create(), PartPose.offset(0.0f, -3.0f, 10.5f));
        for (int i = 0; i < TAILS; i++) {
            PartDefinition t = tails.addOrReplaceChild("tail" + i,
                    CubeListBuilder.create().texOffs(0, 52).addBox(-1.0f, -1.0f, 0.0f, 2.0f, 2.0f, 14.0f),
                    PartPose.ZERO);
            t.addOrReplaceChild("tip",
                    CubeListBuilder.create().texOffs(34, 52).addBox(-1.0f, -1.0f, 0.0f, 2.0f, 2.0f, 10.0f),
                    PartPose.offset(0.0f, 0.0f, 13.5f));
        }
        float[][] lp = {{-3.5f, -7.5f}, {3.5f, -7.5f}, {-3.5f, 7.5f}, {3.5f, 7.5f}};
        for (int i = 0; i < 4; i++) {
            root.addOrReplaceChild(LEGS[i],
                    CubeListBuilder.create().texOffs(64, 0).addBox(-2.0f, 0.0f, -2.0f, 4.0f, 10.0f, 4.0f),
                    PartPose.offset(lp[i][0], 14.0f, lp[i][1]));
        }
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(LuwuRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks;
        float pos = s.walkAnimationPos, speed = s.walkAnimationSpeed;
        float swing = Mth.cos(pos * 0.6f) * 0.9f * speed;
        this.legs[0].xRot = swing;
        this.legs[1].xRot = -swing;
        this.legs[2].xRot = -swing;
        this.legs[3].xRot = swing;
        this.head.yRot = s.yRot * Mth.DEG_TO_RAD * 0.7f;
        this.head.xRot = s.xRot * Mth.DEG_TO_RAD * 0.5f;

        // 꼬리: 기본은 부채처럼 비스듬히 치켜세움
        float raise = 0.75f, spread = 0.2f, curl = 0.35f;   // raise 양수 = 꼬리를 치켜세움
        float sweep = 0.0f;
        switch (s.state) {
            case LuwuEntity.SIT -> {
                // 앞다리를 내밀고 엎드린 스핑크스 자세, 꼬리는 몸 둘레로 늘어뜨림
                this.body.y += 6.0f;
                this.legs[0].xRot = this.legs[1].xRot = -1.5f;
                this.legs[0].y += 6.0f;
                this.legs[1].y += 6.0f;
                this.legs[2].xRot = this.legs[3].xRot = 1.5f;
                this.legs[2].y += 6.0f;
                this.legs[3].y += 6.0f;
                this.head.xRot = -0.1f;
                raise = -0.1f;
                spread = 0.12f;
                curl = 0.2f + Mth.sin(t * 0.05f) * 0.05f;
            }
            case LuwuEntity.WAKE, LuwuEntity.ROAR -> {
                this.head.xRot = -0.5f;
                raise = 1.25f;
                spread = 0.28f;
            }
            case LuwuEntity.POUNCE_WIND -> {
                this.body.y += 3.0f;
                for (ModelPart l : this.legs) l.y += 3.0f;
                this.legs[0].xRot = this.legs[1].xRot = -0.6f;
                this.legs[2].xRot = this.legs[3].xRot = 0.6f;
                raise = 0.3f;
            }
            case LuwuEntity.POUNCE -> {
                this.legs[0].xRot = this.legs[1].xRot = -1.2f;
                this.legs[2].xRot = this.legs[3].xRot = 1.1f;
                raise = -0.2f;
                spread = 0.1f;
            }
            case LuwuEntity.TAIL_WIND -> {
                raise = 1.45f;
                spread = 0.32f;
                curl = 0.6f;
            }
            case LuwuEntity.TAIL_SWEEP -> {
                raise = 0.2f;
                spread = 0.3f;
                sweep = t * 1.6f;   // 한 바퀴 휘두른다
            }
            case LuwuEntity.BOUNDARY -> {
                this.head.xRot = -0.35f;
                raise = 1.35f;
                spread = 0.34f + Mth.sin(t * 0.6f) * 0.03f;
            }
            default -> { }
        }
        this.tailRoot.yRot = sweep;
        for (int i = 0; i < TAILS; i++) {
            float k = i - (TAILS - 1) / 2.0f;
            float sway = Mth.sin(t * 0.12f + i * 0.7f) * 0.08f;
            this.tails[i].yRot = k * spread + sway;
            this.tails[i].xRot = raise - Math.abs(k) * 0.06f;
            this.tips[i].xRot = curl + Mth.sin(t * 0.15f + i) * 0.06f;
        }
    }
}
