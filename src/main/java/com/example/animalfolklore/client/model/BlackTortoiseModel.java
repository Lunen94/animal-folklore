package com.example.animalfolklore.client.model;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.renderer.BlackTortoiseRenderState;
import com.example.animalfolklore.entity.BlackTortoiseEntity;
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
 * 현무 모델 (텍스처 128x64) — 사신도의 현무처럼 거북을 뱀이 휘감았다.
 * 네 겹으로 솟은 육각 등딱지, 굵은 네 다리, 앞으로 뺀 목과 머리.
 * 뱀은 꼬리에서 나와 등딱지 오른쪽을 감고 등 위를 가로질러 왼쪽 앞으로 솟아오른 뒤, 거북 머리 앞에서 마주 본다.
 * 뱀 마디는 점(SNAKE)을 이어 매 프레임 각도와 길이를 계산한다. 렌더러가 10배로 키운다.
 */
public class BlackTortoiseModel extends EntityModel<BlackTortoiseRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("black_tortoise"), "main");

    /** 뱀 몸의 마디 점 (모델 좌표, y 아래가 +). */
    private static final float[][] SNAKE = {
            {0, 18, 9.5f}, {3, 16, 13}, {7, 14, 10}, {7.5f, 13, 4}, {5, 11, -1}, {0, 9.5f, -3}, {-5, 11, -4},
            {-7.5f, 13, -7}, {-7, 10, -11}, {-5, 6, -14}, {-2, 3.5f, -18}, {0, 4.5f, -22}, {0, 8, -25}};
    private static final float SEG = 5.0f;

    private final ModelPart body, neck, head, jaw;
    private final ModelPart[] legs = new ModelPart[4];
    private final ModelPart[] snake = new ModelPart[SNAKE.length - 1];
    private final ModelPart snakeHead, snakeJaw;

    public BlackTortoiseModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.neck = this.body.getChild("neck");
        this.head = this.neck.getChild("head");
        this.jaw = this.head.getChild("jaw");
        for (int i = 0; i < 4; i++) {
            this.legs[i] = this.body.getChild("leg_" + i);
        }
        for (int i = 0; i < this.snake.length; i++) {
            this.snake[i] = root.getChild("snake_" + i);
        }
        this.snakeHead = root.getChild("snake_head");
        this.snakeJaw = this.snakeHead.getChild("jaw");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-7.0f, -1.0f, -8.0f, 14.0f, 2.0f, 16.0f)        // 테두리
                        .texOffs(60, 0).addBox(-6.5f, -4.0f, -7.5f, 13.0f, 3.0f, 15.0f)       // 등딱지 아래층
                        .texOffs(0, 18).addBox(-5.5f, -7.0f, -6.0f, 11.0f, 3.0f, 12.0f)       // 가운데층
                        .texOffs(46, 18).addBox(-3.5f, -9.0f, -4.0f, 7.0f, 2.0f, 8.0f)        // 꼭대기
                        .texOffs(76, 18).addBox(-1.5f, -10.0f, -3.5f, 3.0f, 1.0f, 3.0f)       // 등 위 판 셋
                        .texOffs(76, 18).addBox(-1.5f, -10.0f, -1.0f, 3.0f, 1.0f, 3.0f)
                        .texOffs(76, 18).addBox(-1.5f, -10.0f, 1.5f, 3.0f, 1.0f, 3.0f)
                        .texOffs(56, 33).addBox(-1.0f, -2.0f, 8.0f, 2.0f, 2.0f, 3.0f),         // 꼬리
                PartPose.offset(0.0f, 19.0f, 0.0f));
        PartDefinition neck = body.addOrReplaceChild("neck",
                CubeListBuilder.create().texOffs(88, 18).addBox(-2.0f, -2.0f, -5.0f, 4.0f, 4.0f, 5.0f),
                PartPose.offsetAndRotation(0.0f, -2.0f, -7.5f, 0.1f, 0.0f, 0.0f));
        PartDefinition head = neck.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 33).addBox(-2.5f, -2.5f, -6.0f, 5.0f, 4.0f, 6.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -5.0f, -0.1f, 0.0f, 0.0f));
        head.addOrReplaceChild("jaw",
                CubeListBuilder.create().texOffs(22, 33).addBox(-2.0f, 0.0f, -5.0f, 4.0f, 1.0f, 5.0f),
                PartPose.offset(0.0f, 1.5f, -0.5f));
        for (int i = 0; i < 4; i++) {
            int sx = (i % 2 == 0) ? -1 : 1, sz = i < 2 ? -1 : 1;
            body.addOrReplaceChild("leg_" + i,
                    CubeListBuilder.create().texOffs(40, 33).addBox(-2.0f, 0.0f, -2.0f, 4.0f, 5.0f, 4.0f),
                    PartPose.offset(sx * 5.0f, 1.0f, sz * 5.0f));
        }
        for (int i = 0; i < SNAKE.length - 1; i++) {
            root.addOrReplaceChild("snake_" + i,
                    CubeListBuilder.create().texOffs(66, 33).addBox(-1.0f, -1.0f, 0.0f, 2.0f, 2.0f, SEG),
                    PartPose.offset(SNAKE[i][0], SNAKE[i][1], SNAKE[i][2]));
        }
        PartDefinition snakeHead = root.addOrReplaceChild("snake_head",
                CubeListBuilder.create().texOffs(80, 33).addBox(-1.5f, -1.0f, 0.0f, 3.0f, 2.0f, 5.0f),
                PartPose.offset(0.0f, 8.0f, -25.0f));
        snakeHead.addOrReplaceChild("jaw",
                CubeListBuilder.create().texOffs(96, 33).addBox(-1.5f, 0.0f, 0.0f, 3.0f, 1.0f, 4.0f),
                PartPose.offset(0.0f, 1.0f, 0.5f));
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(BlackTortoiseRenderState state) {
        super.setupAnim(state);
        float t = state.ageInTicks;
        float age = state.stateAge;
        int s = state.bossState;
        boolean shell = s == BlackTortoiseEntity.SHELL || s == BlackTortoiseEntity.RESTING;
        float drop = shell ? 3.0f : 0.0f;

        // 몸통과 목
        this.body.y = 19.0f + drop;
        this.body.xRot = state.swimming ? 0.12f : 0.0f;
        this.neck.z = -7.5f + (shell ? 5.0f : 0.0f);
        float look = Mth.clamp(state.yRot, -40.0f, 40.0f) * Mth.DEG_TO_RAD;
        this.neck.yRot = look * 0.5f;
        this.head.yRot = look * 0.5f;
        this.neck.xRot = 0.1f + Mth.sin(t * 0.05f) * 0.03f;
        this.jaw.xRot = 0.0f;
        if (s == BlackTortoiseEntity.WAVE) {
            // 앞발을 들었다 내리찍는다
            float rear = age < 20.0f ? age / 20.0f : Math.max(0.0f, 1.0f - (age - 20.0f) / 3.0f);
            this.body.xRot = -0.35f * rear;
            this.jaw.xRot = 0.4f * rear;
        }
        if (s == BlackTortoiseEntity.BREATH) {
            // 서리를 모으며 고개를 들었다가, 목을 앞으로 뻗고 입을 크게 벌려 뿜는다
            boolean gathering = age < 20.0f;
            this.neck.xRot = gathering ? -0.35f : -0.05f;
            this.jaw.xRot = gathering ? 0.25f : 0.75f + Mth.sin(t * 0.8f) * 0.05f;
        }
        if (s == BlackTortoiseEntity.CHARGE || (s == BlackTortoiseEntity.WHIRLPOOL && age > 55.0f && age < 75.0f)) {
            this.jaw.xRot = 0.6f;
            this.neck.xRot = -0.1f;
        }
        if (s == BlackTortoiseEntity.FLOODING) {
            this.neck.xRot = -0.5f;                 // 고개를 쳐들고 포효
            this.jaw.xRot = 0.5f + Mth.sin(t * 0.5f) * 0.1f;
        }

        // 다리: 땅에선 느리게 걷고, 물속에선 노를 젓는다. 등딱지에 숨으면 집어넣는다.
        float pos = state.walkAnimationPos, speed = state.walkAnimationSpeed;
        for (int i = 0; i < 4; i++) {
            ModelPart leg = this.legs[i];
            int sx = (i % 2 == 0) ? -1 : 1;
            boolean diagonal = i == 0 || i == 3;
            leg.y = shell ? -3.0f : 1.0f;
            leg.xRot = 0.0f;
            leg.zRot = 0.0f;
            if (state.swimming) {
                leg.zRot = sx * (0.6f + Mth.sin(t * 0.15f + (i < 2 ? 0.0f : 1.5f)) * 0.5f);
                leg.xRot = Mth.sin(t * 0.15f + i) * 0.3f;
            } else if (!shell) {
                leg.xRot = Mth.cos(pos * 0.35f + (diagonal ? 0.0f : Mth.PI)) * 0.5f * speed;
            }
            if (s == BlackTortoiseEntity.WAVE && i < 2 && age < 22.0f) {
                leg.xRot = -0.6f * Math.min(1.0f, age / 20.0f);
            }
        }

        // 뱀: 쳐들기(raise)와 내리물기(strike)
        float raise = 0.0f, strike = 0.0f;
        if (s == BlackTortoiseEntity.SNAKE) {
            float a = age % 26.0f;
            raise = a < 20.0f ? a / 20.0f : 0.0f;
            strike = a >= 20.0f ? Math.max(0.0f, 1.0f - (a - 20.0f) / 6.0f) : 0.0f;
        }
        int n = SNAKE.length;
        float[][] p = new float[n][3];
        for (int i = 0; i < n; i++) {
            float k = Math.max(0.0f, (i - 7.0f) / (n - 8.0f));
            p[i][0] = SNAKE[i][0] + Mth.sin(t * 0.12f + i * 0.6f) * 0.8f * k;
            p[i][1] = SNAKE[i][1] + drop + Mth.sin(t * 0.09f + i * 0.5f) * 0.6f * k - raise * 3.0f * k + strike * 2.0f * k;
            p[i][2] = SNAKE[i][2] - strike * 6.0f * k;
        }
        for (int i = 0; i < n - 1; i++) {
            aim(this.snake[i], p[i], p[i + 1], true);
        }
        float[] tip = p[n - 1];
        float[] gaze = {0.0f, 15.0f + drop + strike * 4.0f, -21.0f - strike * 10.0f};
        aim(this.snakeHead, tip, gaze, false);
        this.snakeJaw.xRot = (raise > 0.5f ? 0.3f : 0.1f) + strike * 0.5f;
    }

    /** 마디를 a에 두고 b를 향하게 돌린다 (stretch면 길이도 맞춘다). */
    private static void aim(ModelPart part, float[] a, float[] b, boolean stretch) {
        float dx = b[0] - a[0], dy = b[1] - a[1], dz = b[2] - a[2];
        float len = Mth.sqrt(dx * dx + dy * dy + dz * dz);
        part.x = a[0];
        part.y = a[1];
        part.z = a[2];
        part.xRot = (float) Math.asin(Mth.clamp(-dy / Math.max(1.0e-4f, len), -1.0f, 1.0f));
        part.yRot = (float) Mth.atan2(dx, dz);
        part.zRot = 0.0f;
        if (stretch) {
            part.zScale = len / SEG;
        }
    }
}
