package com.example.animalfolklore.midboss.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.midboss.BifangEntity;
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
 * 필방 모델 (텍스처 128x64): 학처럼 긴 목과 긴 흰 부리, 푸른 몸에 붉은 무늬, <b>다리는 하나</b>.
 * 서 있을 때는 날개를 접고 한 발로 서며, 날 때는 목을 앞으로 곧게 뻗고 다리를 뒤로 접는다. 꼬리는 불꽃.
 * 좌표계: Y가 아래로 증가하고 Y=24가 지면, 앞쪽은 -Z. 렌더러가 1.6배로 키운다.
 */
public class BifangModel extends EntityModel<BifangRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("bifang"), "main");

    private final ModelPart body;
    private final ModelPart neck1;
    private final ModelPart neck2;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart tail;
    private final ModelPart rightFolded;
    private final ModelPart leftFolded;
    private final ModelPart rightWing;
    private final ModelPart leftWing;
    private final ModelPart rightOuter;
    private final ModelPart leftOuter;
    private final ModelPart leg;
    private final ModelPart shin;

    public BifangModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.neck1 = this.body.getChild("neck1");
        this.neck2 = this.neck1.getChild("neck2");
        this.head = this.neck2.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.tail = this.body.getChild("tail");
        this.rightFolded = this.body.getChild("right_folded_wing");
        this.leftFolded = this.body.getChild("left_folded_wing");
        this.rightWing = this.body.getChild("right_wing");
        this.leftWing = this.body.getChild("left_wing");
        this.rightOuter = this.rightWing.getChild("outer");
        this.leftOuter = this.leftWing.getChild("outer");
        this.leg = root.getChild("leg");
        this.shin = this.leg.getChild("shin");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-3.5f, -3.5f, -6.0f, 7.0f, 7.0f, 12.0f),
                PartPose.offset(0.0f, 9.0f, 0.0f));

        // 꼬리: 짧은 꼬리 부채 + 불꽃 꼬리
        PartDefinition tail = body.addOrReplaceChild("tail",
                CubeListBuilder.create().texOffs(40, 0).addBox(-3.0f, 0.0f, 0.0f, 6.0f, 1.0f, 7.0f),
                PartPose.offsetAndRotation(0.0f, -1.5f, 5.5f, 0.35f, 0.0f, 0.0f));
        tail.addOrReplaceChild("flame",
                CubeListBuilder.create().texOffs(40, 10).addBox(-1.5f, -1.0f, 0.0f, 3.0f, 2.0f, 6.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, 5.0f, -0.25f, 0.0f, 0.0f));

        // 긴 목 두 마디 + 머리 + 긴 부리 + 아래 부리 + 불꽃 볏
        PartDefinition neck1 = body.addOrReplaceChild("neck1",
                CubeListBuilder.create().texOffs(0, 20).addBox(-1.5f, -8.0f, -1.5f, 3.0f, 8.0f, 3.0f),
                PartPose.offset(0.0f, -2.0f, -5.0f));
        PartDefinition neck2 = neck1.addOrReplaceChild("neck2",
                CubeListBuilder.create().texOffs(14, 20).addBox(-1.0f, -7.0f, -1.0f, 2.0f, 7.0f, 2.0f),
                PartPose.offset(0.0f, -7.5f, 0.0f));
        PartDefinition head = neck2.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(24, 20).addBox(-2.0f, -3.0f, -3.0f, 4.0f, 3.0f, 5.0f)
                        .texOffs(44, 20).addBox(-0.5f, -2.0f, -10.0f, 1.0f, 2.0f, 7.0f),
                PartPose.offset(0.0f, -6.5f, 0.0f));
        head.addOrReplaceChild("jaw",
                CubeListBuilder.create().texOffs(62, 20).addBox(-0.5f, 0.0f, -6.0f, 1.0f, 1.0f, 6.0f),
                PartPose.offset(0.0f, -0.5f, -3.0f));
        head.addOrReplaceChild("crest",
                CubeListBuilder.create().texOffs(78, 20).addBox(-0.5f, -3.0f, -1.0f, 1.0f, 3.0f, 3.0f),
                PartPose.offsetAndRotation(0.0f, -3.0f, 0.0f, -0.4f, 0.0f, 0.0f));

        // 접은 날개
        body.addOrReplaceChild("right_folded_wing",
                CubeListBuilder.create().texOffs(0, 32).addBox(-1.0f, 0.0f, 0.0f, 1.0f, 6.0f, 13.0f),
                PartPose.offsetAndRotation(-3.5f, -3.0f, -5.0f, 0.0f, 0.0f, 0.06f));
        body.addOrReplaceChild("left_folded_wing",
                CubeListBuilder.create().texOffs(0, 32).mirror().addBox(0.0f, 0.0f, 0.0f, 1.0f, 6.0f, 13.0f),
                PartPose.offsetAndRotation(3.5f, -3.0f, -5.0f, 0.0f, 0.0f, -0.06f));

        // 펼친 날개: 안쪽 13 + 바깥쪽 12
        for (int side = -1; side <= 1; side += 2) {
            boolean right = side < 0;
            CubeListBuilder inner = CubeListBuilder.create().texOffs(30, 32);
            CubeListBuilder outer = CubeListBuilder.create().texOffs(30, 44);
            if (!right) {
                inner.mirror();
                outer.mirror();
            }
            PartDefinition wing = body.addOrReplaceChild(right ? "right_wing" : "left_wing",
                    inner.addBox(right ? -13.0f : 0.0f, -0.5f, 0.0f, 13.0f, 1.0f, 9.0f),
                    PartPose.offset(side * 3.5f, -2.5f, -4.0f));
            wing.addOrReplaceChild("outer",
                    outer.addBox(right ? -12.0f : 0.0f, -0.5f, 0.0f, 12.0f, 1.0f, 8.0f),
                    PartPose.offset(side * 13.0f, 0.0f, 0.5f));
        }

        // 하나뿐인 다리: 허벅지 + 정강이 + 발
        PartDefinition leg = root.addOrReplaceChild("leg",
                CubeListBuilder.create().texOffs(76, 32).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 4.0f, 2.0f),
                PartPose.offset(0.0f, 12.0f, 1.0f));
        leg.addOrReplaceChild("shin",
                CubeListBuilder.create()
                        .texOffs(86, 32).addBox(-0.5f, 0.0f, -0.5f, 1.0f, 8.0f, 1.0f)
                        .texOffs(92, 32).addBox(-1.5f, 7.0f, -3.0f, 3.0f, 1.0f, 4.0f),
                PartPose.offset(0.0f, 4.0f, 0.0f));

        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(BifangRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks;
        if (s.state == BifangEntity.SIT || s.state == BifangEntity.WAKE) {
            this.seated(s, t);
            return;
        }
        boolean landed = s.state == BifangEntity.LANDED;
        boolean flying = s.flying && !landed;

        if (!flying) {
            // 한 발로 서서 몸 앞을 들고, 목을 S자로 굽힌다
            this.body.xRot = -0.25f;
            this.neck1.xRot = 0.35f + Mth.sin(t * 0.06f) * 0.05f;
            this.neck2.xRot = -0.55f;
            this.head.xRot = 0.45f;
            this.head.yRot = s.yRot * Mth.DEG_TO_RAD * 0.6f;
            this.tail.xRot = 0.35f + Mth.sin(t * 0.1f) * 0.06f;
            boolean spread = landed;
            this.rightFolded.visible = !spread;
            this.leftFolded.visible = !spread;
            this.rightWing.visible = spread;
            this.leftWing.visible = spread;
            if (spread) {
                // 내려앉은 자세: 날개를 아래로 펼쳐 버틴다
                this.setWings(-0.55f, -0.35f, 0.1f);
            }
            float walk = Mth.cos(s.walkAnimationPos * 0.6662f) * 0.6f * s.walkAnimationSpeed;
            this.leg.xRot = walk;
        } else {
            // 날기: 몸을 눕히고 목을 앞으로 곧게, 다리는 뒤로 접는다
            this.body.xRot = 0.05f;
            this.neck1.xRot = 1.25f;
            this.neck2.xRot = 0.2f;
            this.head.xRot = -1.4f;
            this.tail.xRot = 0.05f + Mth.sin(t * 0.25f) * 0.08f;
            this.rightFolded.visible = false;
            this.leftFolded.visible = false;
            this.rightWing.visible = true;
            this.leftWing.visible = true;
            float speed = s.state == BifangEntity.EMBERS ? 0.8f : 0.4f;
            float flap = Mth.sin(t * speed);
            float lag = Mth.sin(t * speed - 0.9f);
            if (s.state == BifangEntity.DIVE) {
                this.setWings(0.25f, 0.1f, 0.65f);   // 뒤로 젖혀 내리꽂는다
            } else {
                this.setWings(flap * 0.55f + 0.1f, lag * 0.45f, 0.12f);
            }
            this.leg.xRot = 1.35f;
            this.leg.y -= 1.0f;
            this.shin.xRot = 0.2f;
        }

        // 불바람·울음: 부리를 벌린다
        if (s.state == BifangEntity.BREATH || s.state == BifangEntity.CRY) {
            this.jaw.xRot = 0.45f + Mth.sin(t * 0.8f) * 0.05f;
        }
        if (s.state == BifangEntity.CRY) {
            this.head.xRot -= 0.8f;
            this.neck1.xRot -= 0.3f;
        }
    }

    /**
     * 제단을 감싸고 앉은 자세(SIT): 배를 제단에 대고, 날개를 늘어뜨려 앞으로 감싸며, 목을 S자로 세운다.
     * 깨어날 때(WAKE): 1.5초에 걸쳐 날개를 하늘로 활짝 펴고 고개를 쳐들어 운다.
     */
    private void seated(BifangRenderState s, float t) {
        this.rightFolded.visible = false;
        this.leftFolded.visible = false;
        this.rightWing.visible = true;
        this.leftWing.visible = true;
        this.body.y += 10.0f;
        this.leg.visible = false;
        this.tail.xRot = 0.5f + Mth.sin(t * 0.05f) * 0.04f;
        if (s.state == BifangEntity.SIT) {
            this.body.xRot = -0.1f;
            this.neck1.xRot = 0.2f + Mth.sin(t * 0.04f) * 0.04f;
            this.neck2.xRot = -0.45f;
            this.head.xRot = 0.5f;
            // 날개를 아래로 늘어뜨리고 앞으로 둘러 제단을 감싼다
            this.setWings(-0.75f, -0.9f, -0.85f);
            return;
        }
        float k = Mth.clamp(s.stateAge / 20.0f, 0.0f, 1.0f);
        this.body.xRot = -0.35f * k;
        this.neck1.xRot = 0.2f - 0.3f * k;
        this.neck2.xRot = -0.45f;
        this.head.xRot = 0.5f - 1.1f * k;
        this.jaw.xRot = 0.5f * k;
        this.setWings(-0.75f + 1.6f * k, -0.9f + 1.3f * k, -0.85f + 0.95f * k);
    }

    /** 오른쪽 기준으로 양쪽 날개를 대칭으로 둔다 (양수 = 날개 끝이 위로, sweep = 뒤로 젖힘). */
    private void setWings(float inner, float outer, float sweep) {
        this.rightWing.zRot = inner;
        this.leftWing.zRot = -inner;
        this.rightOuter.zRot = outer;
        this.leftOuter.zRot = -outer;
        this.rightWing.yRot = sweep;
        this.leftWing.yRot = -sweep;
    }
}
