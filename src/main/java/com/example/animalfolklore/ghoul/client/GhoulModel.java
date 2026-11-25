package com.example.animalfolklore.ghoul.client;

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
 * 구울 모델 (텍스처 128x64): 한 모델에 두 모습.
 * <ul>
 *   <li>{@code hyena}: 둔갑한 점박이 하이에나 (어깨가 높고 엉덩이가 낮은 네 발 짐승, 갈기, 둥근 귀). 텍스처 오른쪽 절반.</li>
 *   <li>{@code ghoul}: 정체 — 앞으로 구부정하게 선 깡마른 잿빛 식시귀, 땅에 닿을 듯 긴 팔과 검은 손톱, 앞으로 튀어나온 입. 텍스처 왼쪽 절반.</li>
 * </ul>
 * 두 묶음 모두 땅(Y 24)을 축으로 두어, 엎어질 때 묶음째 옆으로 눕힌다.
 * 좌표계: Y가 아래로 증가하고 Y=24가 지면, 모델의 앞쪽은 -Z. 아래 좌표는 묶음 기준(지면 = 0).
 */
public class GhoulModel extends EntityModel<GhoulRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("ghoul"), "main");

    private static final float LEAN = 0.55f;          // 구울 몸통 앞 숙임
    private static final float ARM_BASE = -LEAN - 0.25f;

    private final ModelPart hyena;
    private final ModelPart hBody;
    private final ModelPart hHead;
    private final ModelPart hTail;
    private final ModelPart hFrontRight, hFrontLeft, hHindRight, hHindLeft;

    private final ModelPart ghoul;
    private final ModelPart torso;
    private final ModelPart head;
    private final ModelPart rightArm, leftArm, rightLeg, leftLeg;

    public GhoulModel(ModelPart root) {
        super(root);
        this.hyena = root.getChild("hyena");
        this.hBody = this.hyena.getChild("body");
        this.hHead = this.hyena.getChild("head");
        this.hTail = this.hyena.getChild("tail");
        this.hFrontRight = this.hyena.getChild("front_right_leg");
        this.hFrontLeft = this.hyena.getChild("front_left_leg");
        this.hHindRight = this.hyena.getChild("hind_right_leg");
        this.hHindLeft = this.hyena.getChild("hind_left_leg");

        this.ghoul = root.getChild("ghoul");
        this.torso = this.ghoul.getChild("torso");
        this.head = this.torso.getChild("head");
        this.rightArm = this.torso.getChild("right_arm");
        this.leftArm = this.torso.getChild("left_arm");
        this.rightLeg = this.ghoul.getChild("right_leg");
        this.leftLeg = this.ghoul.getChild("left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // ---------------- 하이에나 (텍스처 x 64~) ----------------
        PartDefinition hy = root.addOrReplaceChild("hyena", CubeListBuilder.create(), PartPose.offset(0.0f, 24.0f, 0.0f));
        PartDefinition body = hy.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(64, 0).addBox(-3.0f, -3.5f, -7.0f, 6.0f, 7.0f, 13.0f),
                PartPose.offsetAndRotation(0.0f, -11.0f, 0.0f, -0.12f, 0.0f, 0.0f));
        // 목덜미부터 등까지 곤두선 갈기
        body.addOrReplaceChild("mane",
                CubeListBuilder.create().texOffs(102, 0).addBox(-0.5f, -5.5f, -7.0f, 1.0f, 2.0f, 9.0f),
                PartPose.ZERO);
        PartDefinition hHead = hy.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(64, 20).addBox(-2.5f, -2.5f, -4.0f, 5.0f, 5.0f, 4.0f)
                        .texOffs(82, 20).addBox(-1.5f, -0.5f, -7.0f, 3.0f, 3.0f, 3.0f),
                PartPose.offset(0.0f, -14.0f, -7.0f));
        hHead.addOrReplaceChild("right_ear",
                CubeListBuilder.create().texOffs(94, 20).addBox(-1.0f, -2.0f, -0.5f, 2.0f, 2.0f, 1.0f),
                PartPose.offsetAndRotation(-1.8f, -2.5f, -1.5f, 0.0f, 0.0f, -0.25f));
        hHead.addOrReplaceChild("left_ear",
                CubeListBuilder.create().texOffs(94, 20).mirror().addBox(-1.0f, -2.0f, -0.5f, 2.0f, 2.0f, 1.0f),
                PartPose.offsetAndRotation(1.8f, -2.5f, -1.5f, 0.0f, 0.0f, 0.25f));
        hy.addOrReplaceChild("front_right_leg",
                CubeListBuilder.create().texOffs(64, 30).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 9.0f, 2.0f),
                PartPose.offset(-2.0f, -9.0f, -5.0f));
        hy.addOrReplaceChild("front_left_leg",
                CubeListBuilder.create().texOffs(64, 30).mirror().addBox(-1.0f, 0.0f, -1.0f, 2.0f, 9.0f, 2.0f),
                PartPose.offset(2.0f, -9.0f, -5.0f));
        hy.addOrReplaceChild("hind_right_leg",
                CubeListBuilder.create().texOffs(72, 30).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 8.0f, 2.0f),
                PartPose.offset(-2.0f, -8.0f, 5.0f));
        hy.addOrReplaceChild("hind_left_leg",
                CubeListBuilder.create().texOffs(72, 30).mirror().addBox(-1.0f, 0.0f, -1.0f, 2.0f, 8.0f, 2.0f),
                PartPose.offset(2.0f, -8.0f, 5.0f));
        hy.addOrReplaceChild("tail",
                CubeListBuilder.create().texOffs(80, 30).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 6.0f, 2.0f),
                PartPose.offsetAndRotation(0.0f, -13.0f, 6.0f, 0.5f, 0.0f, 0.0f));

        // ---------------- 구울 (텍스처 x 0~63) ----------------
        PartDefinition gh = root.addOrReplaceChild("ghoul", CubeListBuilder.create(), PartPose.offset(0.0f, 24.0f, 0.0f));
        // 몸통: 엉덩이(지면 위 12)를 축으로 앞으로 숙임. 갈비뼈가 드러난 잿빛 몸
        PartDefinition torso = gh.addOrReplaceChild("torso",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4.0f, -12.0f, -2.0f, 8.0f, 12.0f, 4.0f),
                PartPose.offsetAndRotation(0.0f, -12.0f, 1.0f, LEAN, 0.0f, 0.0f));
        // 너덜너덜한 허리 천
        torso.addOrReplaceChild("loincloth",
                CubeListBuilder.create().texOffs(26, 16).addBox(-4.5f, -3.0f, -2.5f, 9.0f, 4.0f, 5.0f),
                PartPose.ZERO);
        // 머리: 몸통 꼭대기에서 앞을 보도록 숙임을 되돌림. 앞으로 튀어나온 입, 뾰족한 귀
        PartDefinition head = torso.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(24, 0).addBox(-3.0f, -6.0f, -4.0f, 6.0f, 6.0f, 6.0f)
                        .texOffs(48, 0).addBox(-2.0f, -2.5f, -7.0f, 4.0f, 2.0f, 3.0f),
                PartPose.offsetAndRotation(0.0f, -12.0f, 0.0f, -LEAN, 0.0f, 0.0f));
        head.addOrReplaceChild("right_ear",
                CubeListBuilder.create().texOffs(48, 6).addBox(-0.5f, -3.0f, -1.0f, 1.0f, 3.0f, 2.0f),
                PartPose.offsetAndRotation(-3.0f, -4.5f, -0.5f, -0.2f, 0.0f, -0.45f));
        head.addOrReplaceChild("left_ear",
                CubeListBuilder.create().texOffs(48, 6).mirror().addBox(-0.5f, -3.0f, -1.0f, 1.0f, 3.0f, 2.0f),
                PartPose.offsetAndRotation(3.0f, -4.5f, -0.5f, -0.2f, 0.0f, 0.45f));
        // 땅에 닿을 듯 긴 팔 + 검은 손톱
        PartDefinition ra = torso.addOrReplaceChild("right_arm",
                CubeListBuilder.create().texOffs(0, 16).addBox(-1.0f, -1.0f, -1.0f, 2.0f, 15.0f, 2.0f),
                PartPose.offsetAndRotation(-5.0f, -11.0f, 0.0f, ARM_BASE, 0.0f, 0.1f));
        ra.addOrReplaceChild("right_claws",
                CubeListBuilder.create().texOffs(20, 16).addBox(-1.0f, 0.0f, -1.2f, 2.0f, 3.0f, 1.0f),
                PartPose.offsetAndRotation(0.0f, 14.0f, 0.0f, -0.3f, 0.0f, 0.0f));
        PartDefinition la = torso.addOrReplaceChild("left_arm",
                CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-1.0f, -1.0f, -1.0f, 2.0f, 15.0f, 2.0f),
                PartPose.offsetAndRotation(5.0f, -11.0f, 0.0f, ARM_BASE, 0.0f, -0.1f));
        la.addOrReplaceChild("left_claws",
                CubeListBuilder.create().texOffs(20, 16).mirror().addBox(-1.0f, 0.0f, -1.2f, 2.0f, 3.0f, 1.0f),
                PartPose.offsetAndRotation(0.0f, 14.0f, 0.0f, -0.3f, 0.0f, 0.0f));
        gh.addOrReplaceChild("right_leg",
                CubeListBuilder.create().texOffs(8, 16).addBox(-1.5f, 0.0f, -1.5f, 3.0f, 12.0f, 3.0f),
                PartPose.offset(-2.2f, -12.0f, 1.0f));
        gh.addOrReplaceChild("left_leg",
                CubeListBuilder.create().texOffs(8, 16).mirror().addBox(-1.5f, 0.0f, -1.5f, 3.0f, 12.0f, 3.0f),
                PartPose.offset(2.2f, -12.0f, 1.0f));

        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(GhoulRenderState s) {
        super.setupAnim(s);
        this.hyena.visible = !s.revealed;
        this.ghoul.visible = s.revealed;

        float pos = s.walkAnimationPos;
        float speed = s.walkAnimationSpeed;
        float swing = Mth.cos(pos * 0.6662f) * speed;
        float age = s.ageInTicks;

        if (!s.revealed) {
            // 하이에나: 대각선 걸음, 고개는 시선, 꼬리 살랑
            this.hHead.yRot = s.yRot * Mth.DEG_TO_RAD;
            this.hHead.xRot = s.xRot * Mth.DEG_TO_RAD + 0.15f;
            this.hFrontRight.xRot = swing * 1.3f;
            this.hHindLeft.xRot = swing * 1.3f;
            this.hFrontLeft.xRot = -swing * 1.3f;
            this.hHindRight.xRot = -swing * 1.3f;
            this.hTail.yRot = Mth.sin(age * 0.25f) * 0.25f;
            this.hBody.zRot = Mth.sin(pos * 0.6662f) * speed * 0.05f;
            if (s.eating) {
                this.hHead.xRot = 0.9f + Mth.sin(age * 0.8f) * 0.15f;
                this.hHead.y += 2.0f;
            }
        } else {
            // 구울: 두 발 걸음 + 긴 팔 흔들기
            this.head.yRot = s.yRot * Mth.DEG_TO_RAD;
            this.head.xRot = -LEAN + s.xRot * Mth.DEG_TO_RAD;
            this.rightLeg.xRot = swing * 1.2f;
            this.leftLeg.xRot = -swing * 1.2f;
            this.rightArm.xRot = ARM_BASE - swing * 0.7f + Mth.sin(age * 0.08f) * 0.05f;
            this.leftArm.xRot = ARM_BASE + swing * 0.7f - Mth.sin(age * 0.08f) * 0.05f;
            // 할퀴기: 두 팔을 번쩍 들어 앞으로 내리친다
            float a = Mth.sin(s.attackTime * Mth.PI);
            this.rightArm.xRot -= a * 1.5f;
            this.leftArm.xRot -= a * 1.2f;
            this.torso.xRot = LEAN + a * 0.25f;
            if (s.eating) {
                // 쭈그려 앉아 고기를 뜯는다
                this.torso.xRot = LEAN + 0.45f;
                this.head.xRot = -LEAN + 0.2f;
                this.rightArm.xRot = ARM_BASE - 0.9f + Mth.sin(age * 0.9f) * 0.3f;
                this.leftArm.xRot = ARM_BASE - 0.9f - Mth.sin(age * 0.9f) * 0.3f;
            }
        }

        if (s.down) {
            // 엎어짐: 묶음째 옆으로 눕힌다
            ModelPart g = s.revealed ? this.ghoul : this.hyena;
            g.zRot = Mth.HALF_PI;
            g.y -= s.revealed ? 4.0f : 3.0f;
            this.hHead.xRot = 0.2f;
        }
    }
}
