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
 * 바실리스크 모델 (텍스처 64x64, 렌더 1.3배): 목을 곧추세운 큰 뱀. 머리에 다섯 갈래 왕관 볏, 번득이는 눈,
 * 땅을 기는 네 마디 몸. 좌표계: Y=24 지면, 앞 -Z.
 */
public class BasiliskModel extends EntityModel<BeastRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("basilisk"), "main");

    private final ModelPart neck1, neck2, head;
    private final ModelPart[] body = new ModelPart[4];

    public BasiliskModel(ModelPart root) {
        super(root);
        this.neck1 = root.getChild("neck1");
        this.neck2 = this.neck1.getChild("neck2");
        this.head = this.neck2.getChild("head");
        ModelPart p = root;
        for (int i = 0; i < 4; i++) {
            p = p.getChild("body" + i);
            this.body[i] = p;
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        // 땅을 기는 몸 (뒤로 네 마디)
        PartDefinition p = root;
        for (int i = 0; i < 4; i++) {
            float w = 5.0f - i * 0.75f;
            p = p.addOrReplaceChild("body" + i, CubeListBuilder.create().texOffs(0, 12).addBox(-w / 2, -w / 2, 0.0f, w, w, 6.0f),
                    i == 0 ? PartPose.offset(0.0f, 21.5f, 0.0f) : PartPose.offset(0.0f, 0.0f, 6.0f));
        }
        // 곧추선 목과 머리
        PartDefinition n1 = root.addOrReplaceChild("neck1", CubeListBuilder.create().texOffs(22, 12).addBox(-2.0f, -2.0f, -6.0f, 4.0f, 4.0f, 6.0f),
                PartPose.offsetAndRotation(0.0f, 21.5f, 0.5f, -0.9f, 0.0f, 0.0f));
        PartDefinition n2 = n1.addOrReplaceChild("neck2", CubeListBuilder.create().texOffs(22, 12).addBox(-2.0f, -2.0f, -6.0f, 4.0f, 4.0f, 6.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -6.0f, -0.4f, 0.0f, 0.0f));
        PartDefinition head = n2.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0f, -2.5f, -7.0f, 6.0f, 5.0f, 7.0f),
                PartPose.offsetAndRotation(0.0f, 0.0f, -5.5f, 1.3f, 0.0f, 0.0f));
        // 다섯 갈래 왕관 볏
        for (int k = -2; k <= 2; k++) {
            head.addOrReplaceChild("crest" + (k + 2), CubeListBuilder.create().texOffs(26, 0).addBox(-0.5f, -3.0f, -0.5f, 1.0f, 3.0f, 1.0f),
                    PartPose.offsetAndRotation(k * 1.2f, -2.5f, -3.5f + Math.abs(k) * 0.5f, -0.2f, 0.0f, k * 0.25f));
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(BeastRenderState s) {
        super.setupAnim(s);
        float age = s.ageInTicks;
        float slither = s.walkAnimationPos * 0.6f;
        for (int i = 0; i < 4; i++) {
            this.body[i].yRot = Mth.sin(slither + age * 0.05f - i * 0.9f) * (0.25f + s.walkAnimationSpeed * 0.3f);
        }
        this.neck1.yRot = s.yRot * Mth.DEG_TO_RAD * 0.5f;
        this.neck2.yRot = s.yRot * Mth.DEG_TO_RAD * 0.5f;
        this.neck1.xRot = -0.9f + Mth.sin(age * 0.07f) * 0.05f;
        this.head.xRot = 1.3f + s.xRot * Mth.DEG_TO_RAD * 0.5f;
        float a = Mth.sin(s.attackTime * Mth.PI);
        // 앞으로 내리꽂아 문다
        this.neck1.xRot += a * 0.6f;
        this.neck2.xRot = -0.4f + a * 0.4f;
    }
}
