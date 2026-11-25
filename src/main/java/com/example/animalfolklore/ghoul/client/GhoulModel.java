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
 *   <li>{@code ghoul}: 정체 — 등이 솟도록 몸을 푹 숙인 덩치 큰 잿빛 식시귀. 천을 감은 굵고 긴 팔로 땅을 짚고, 어깨·등·팔꿈치에 뼈 가시,
 *       해골 같은 얼굴에 벌어진 턱과 늘어진 혀, 헝클어진 긴 머리. 텍스처 왼쪽 절반.</li>
 * </ul>
 * 두 묶음 모두 땅(Y 24)을 축으로 두어, 엎어질 때 묶음째 옆으로 눕힌다.
 * 좌표계: Y가 아래로 증가하고 Y=24가 지면, 모델의 앞쪽은 -Z. 아래 좌표는 묶음 기준(지면 = 0).
 */
public class GhoulModel extends EntityModel<GhoulRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("ghoul"), "main");

    private static final float BELLY_LEAN = 0.5f;
    private static final float CHEST_LEAN = 0.45f;
    private static final float LEAN = BELLY_LEAN + CHEST_LEAN;     // 가슴이 숙인 각도 (합)
    private static final float HEAD_BASE = -LEAN;                  // 머리는 정면을 보도록
    private static final float ARM_BASE = -LEAN - 0.5f;            // 위팔: 앞으로 비스듬히
    private static final float ELBOW = 0.2f;
    private static final float WRIST = 0.3f;
    private static final float JAW_BASE = 0.3f;
    private static final float THIGH = -0.45f;
    private static final float KNEE = 0.85f;

    private final ModelPart hyena;
    private final ModelPart hBody;
    private final ModelPart hHead;
    private final ModelPart hTail;
    private final ModelPart hFrontRight, hFrontLeft, hHindRight, hHindLeft;

    private final ModelPart ghoul;
    private final ModelPart chest;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart tongue;
    private final ModelPart rightArm, leftArm, rightForearm, leftForearm, rightLeg, leftLeg;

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
        this.chest = this.ghoul.getChild("belly").getChild("chest");
        this.head = this.chest.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.tongue = this.jaw.getChild("tongue");
        this.rightArm = this.chest.getChild("right_arm");
        this.leftArm = this.chest.getChild("left_arm");
        this.rightForearm = this.rightArm.getChild("right_forearm");
        this.leftForearm = this.leftArm.getChild("left_forearm");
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
        // 덩치 큰 몸을 앞으로 푹 숙이고(굽은 등이 솟음), 굵고 긴 팔로 땅을 짚는다. 팔뚝·정강이엔 해진 천을 감았다.
        PartDefinition gh = root.addOrReplaceChild("ghoul", CubeListBuilder.create(), PartPose.offset(0.0f, 24.0f, 0.0f));
        PartDefinition belly = gh.addOrReplaceChild("belly",
                CubeListBuilder.create().texOffs(34, 0).addBox(-3.5f, -6.0f, -2.5f, 7.0f, 6.0f, 5.0f),
                PartPose.offsetAndRotation(0.0f, -11.0f, 2.0f, BELLY_LEAN, 0.0f, 0.0f));
        belly.addOrReplaceChild("loincloth",
                CubeListBuilder.create().texOffs(0, 45).addBox(-4.0f, -1.0f, -3.0f, 8.0f, 5.0f, 6.0f),
                PartPose.rotation(-BELLY_LEAN, 0.0f, 0.0f));
        PartDefinition chest = belly.addOrReplaceChild("chest",
                CubeListBuilder.create().texOffs(0, 0).addBox(-5.0f, -9.0f, -3.5f, 10.0f, 9.0f, 7.0f),
                PartPose.offsetAndRotation(0.0f, -6.0f, 0.0f, CHEST_LEAN, 0.0f, 0.0f));
        // 어깨·등에서 뼈 가시가 뚫고 나왔다
        chest.addOrReplaceChild("right_shoulder_spike", CubeListBuilder.create().texOffs(58, 6).addBox(-0.5f, -4.0f, -0.5f, 1.0f, 4.0f, 1.0f),
                PartPose.offsetAndRotation(-5.0f, -7.5f, 0.5f, 0.3f, 0.0f, -0.45f));
        chest.addOrReplaceChild("left_shoulder_spike", CubeListBuilder.create().texOffs(58, 6).mirror().addBox(-0.5f, -4.0f, -0.5f, 1.0f, 4.0f, 1.0f),
                PartPose.offsetAndRotation(5.0f, -7.5f, 0.5f, 0.3f, 0.0f, 0.45f));
        chest.addOrReplaceChild("back_spike_1", CubeListBuilder.create().texOffs(58, 6).addBox(-0.5f, -3.0f, -0.5f, 1.0f, 3.0f, 1.0f),
                PartPose.offsetAndRotation(-1.5f, -8.0f, 3.0f, 0.9f, 0.0f, -0.2f));
        chest.addOrReplaceChild("back_spike_2", CubeListBuilder.create().texOffs(58, 6).addBox(-0.5f, -3.0f, -0.5f, 1.0f, 3.0f, 1.0f),
                PartPose.offsetAndRotation(1.5f, -5.0f, 3.5f, 1.0f, 0.0f, 0.2f));
        // 머리: 굽은 어깨 아래로 내려와 앞을 노려본다. 해골 같은 얼굴, 벌어진 턱, 늘어진 혀, 헝클어진 긴 머리
        PartDefinition head = chest.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 16).addBox(-3.0f, -4.0f, -6.0f, 6.0f, 6.0f, 6.0f),
                PartPose.offsetAndRotation(0.0f, -6.0f, -4.0f, HEAD_BASE, 0.0f, 0.0f));
        head.addOrReplaceChild("hair",
                CubeListBuilder.create().texOffs(0, 28).addBox(-3.5f, -4.5f, -4.0f, 7.0f, 9.0f, 5.0f),
                PartPose.ZERO);
        PartDefinition jaw = head.addOrReplaceChild("jaw",
                CubeListBuilder.create().texOffs(24, 16).addBox(-2.5f, 0.0f, -5.0f, 5.0f, 2.0f, 5.0f),
                PartPose.offsetAndRotation(0.0f, 2.0f, -1.0f, JAW_BASE, 0.0f, 0.0f));
        jaw.addOrReplaceChild("tongue",
                CubeListBuilder.create().texOffs(28, 45).addBox(-1.0f, 0.0f, -0.5f, 2.0f, 5.0f, 1.0f),
                PartPose.offsetAndRotation(0.0f, 1.0f, -4.0f, 0.2f, 0.0f, 0.0f));
        arm(chest, "right", -1);
        arm(chest, "left", 1);
        leg(gh, "right", -1);
        leg(gh, "left", 1);

        return LayerDefinition.create(mesh, 128, 64);
    }

    /** 굵고 긴 팔: 위팔 → 천 감은 팔뚝(팔꿈치 뼈 가시) → 큰 손 + 갈고리 손톱 셋. side -1 = 오른쪽. */
    private static void arm(PartDefinition chest, String name, int side) {
        boolean m = side > 0;
        PartDefinition upper = chest.addOrReplaceChild(name + "_arm",
                CubeListBuilder.create().texOffs(24, 23).mirror(m).addBox(-1.5f, -1.5f, -1.5f, 3.0f, 9.0f, 3.0f),
                PartPose.offsetAndRotation(6.0f * side, -7.0f, -1.0f, ARM_BASE, 0.0f, 0.12f * side));
        PartDefinition fore = upper.addOrReplaceChild(name + "_forearm",
                CubeListBuilder.create().texOffs(36, 23).mirror(m).addBox(-2.0f, 0.0f, -2.0f, 4.0f, 9.0f, 4.0f),
                PartPose.offsetAndRotation(0.0f, 7.5f, 0.0f, ELBOW, 0.0f, 0.0f));
        fore.addOrReplaceChild(name + "_elbow_spike",
                CubeListBuilder.create().texOffs(58, 6).addBox(-0.5f, -4.0f, -0.5f, 1.0f, 4.0f, 1.0f),
                PartPose.offsetAndRotation(0.0f, 1.0f, 1.5f, -1.2f, 0.0f, 0.0f));
        PartDefinition hand = fore.addOrReplaceChild(name + "_hand",
                CubeListBuilder.create().texOffs(44, 16).mirror(m).addBox(-2.0f, 0.0f, -2.0f, 4.0f, 2.0f, 4.0f),
                PartPose.offsetAndRotation(0.0f, 9.0f, 0.0f, WRIST, 0.0f, 0.0f));
        hand.addOrReplaceChild(name + "_claws",
                CubeListBuilder.create().texOffs(58, 0)
                        .addBox(-2.0f, 0.0f, -1.0f, 1.0f, 4.0f, 1.0f)
                        .addBox(-0.5f, 0.0f, -1.3f, 1.0f, 5.0f, 1.0f)
                        .addBox(1.0f, 0.0f, -1.0f, 1.0f, 4.0f, 1.0f),
                PartPose.offsetAndRotation(0.0f, 1.5f, -1.5f, -0.7f, 0.0f, 0.0f));
    }

    /** 짧고 굽은 다리: 넓적다리 → 천 감은 정강이 → 발톱 달린 발. */
    private static void leg(PartDefinition gh, String name, int side) {
        boolean m = side > 0;
        PartDefinition thigh = gh.addOrReplaceChild(name + "_leg",
                CubeListBuilder.create().texOffs(24, 36).mirror(m).addBox(-1.5f, 0.0f, -1.5f, 3.0f, 6.0f, 3.0f),
                PartPose.offsetAndRotation(3.0f * side, -11.0f, 2.0f, THIGH, 0.0f, 0.0f));
        PartDefinition shin = thigh.addOrReplaceChild(name + "_shin",
                CubeListBuilder.create().texOffs(36, 36).mirror(m).addBox(-1.5f, 0.0f, -1.5f, 3.0f, 6.0f, 3.0f),
                PartPose.offsetAndRotation(0.0f, 5.5f, 0.0f, KNEE, 0.0f, 0.0f));
        shin.addOrReplaceChild(name + "_foot",
                CubeListBuilder.create().texOffs(48, 36).mirror(m).addBox(-1.5f, 0.0f, -3.0f, 3.0f, 1.0f, 4.0f),
                PartPose.offsetAndRotation(0.0f, 5.5f, 0.0f, -(THIGH + KNEE), 0.0f, 0.0f));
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
            // 구울: 굽은 다리로 걷고 긴 팔로 땅을 짚으며 나아간다 (손짚고 걷기)
            this.head.yRot = s.yRot * Mth.DEG_TO_RAD * 0.8f;
            this.head.xRot = HEAD_BASE + s.xRot * Mth.DEG_TO_RAD * 0.6f;
            this.rightLeg.xRot = THIGH + swing * 0.8f;
            this.leftLeg.xRot = THIGH - swing * 0.8f;
            this.rightArm.xRot = ARM_BASE - swing * 0.6f;
            this.leftArm.xRot = ARM_BASE + swing * 0.6f;
            this.chest.xRot = CHEST_LEAN + Mth.sin(age * 0.09f) * 0.03f;        // 숨 쉬며 어깨가 들썩
            this.jaw.xRot = JAW_BASE + Mth.sin(age * 0.11f) * 0.06f;
            this.tongue.zRot = Mth.sin(age * 0.15f) * 0.15f;
            // 할퀴기: 몸을 일으키며 오른팔을 크게 휘두르고 턱을 쩍 벌린다
            float a = Mth.sin(s.attackTime * Mth.PI);
            this.chest.xRot -= a * 0.35f;
            this.rightArm.xRot -= a * 1.7f;
            this.rightArm.zRot -= a * 0.4f;
            this.rightForearm.xRot = ELBOW - a * 0.6f;
            this.leftArm.xRot -= a * 0.7f;
            this.jaw.xRot += a * 0.45f;
            if (s.eating) {
                // 웅크려 고기를 뜯는다
                this.chest.xRot = CHEST_LEAN + 0.35f;
                this.head.xRot = HEAD_BASE + 0.3f;
                this.jaw.xRot = JAW_BASE + 0.2f + Mth.sin(age * 0.9f) * 0.2f;
                this.rightArm.xRot = ARM_BASE - 0.3f + Mth.sin(age * 0.9f) * 0.3f;
                this.leftArm.xRot = ARM_BASE - 0.3f - Mth.sin(age * 0.9f) * 0.3f;
                this.leftForearm.xRot = ELBOW - 0.8f;
                this.rightForearm.xRot = ELBOW - 0.8f;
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
