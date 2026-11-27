package com.example.animalfolklore.kfolk.client;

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

/** 거대 구렁이 (64x64): 누런 바탕에 검은 그물 무늬, 납작한 머리와 갈라진 혀, 굵은 몸 여섯 마디와 가는 꼬리. */
public class SerpentModel extends EntityModel<KfolkRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("giant_serpent"), "main");
    private static final int SEGS = 6;
    private final ModelPart head, tongue;
    private final ModelPart[] segs = new ModelPart[SEGS];

    public SerpentModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        this.tongue = this.head.getChild("tongue");
        ModelPart p = root;
        for (int i = 0; i < SEGS; i++) {
            p = p.getChild("seg" + i);
            this.segs[i] = p;
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5f, -3.0f, -7.0f, 7.0f, 5.0f, 7.0f), PartPose.offset(0, 21.5f, -12.0f));
        head.addOrReplaceChild("tongue", CubeListBuilder.create().texOffs(28, 0).addBox(-0.5f, 0.0f, -3.0f, 1.0f, 1.0f, 3.0f), PartPose.offset(0, 0.5f, -7.0f));
        PartDefinition parent = root;
        for (int i = 0; i < SEGS; i++) {
            PartDefinition seg = parent.addOrReplaceChild("seg" + i, CubeListBuilder.create().texOffs(0, 12).addBox(-3.0f, -3.0f, 0.0f, 6.0f, 6.0f, 6.0f),
                    i == 0 ? PartPose.offset(0, 21.0f, -12.0f) : PartPose.offset(0, 0.15f, 5.8f));
            if (i == SEGS - 1) {
                seg.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(24, 12).addBox(-1.5f, -1.5f, 0.0f, 3.0f, 3.0f, 6.0f), PartPose.offset(0, 1.0f, 6.0f));
            }
            parent = seg;
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(KfolkRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks, move = Math.min(1.0f, s.walkAnimationSpeed * 1.5f);
        float sum = 0;
        for (int i = 0; i < SEGS; i++) {
            float a = Mth.sin(t * 0.35f - i * 1.0f) * (0.08f + 0.3f * move);
            this.segs[i].yRot = a;
            this.segs[i].xScale = this.segs[i].yScale = (i == 0) ? 1.0f : 0.95f;
            sum += a;
        }
        this.head.yRot = Mth.clamp(s.yRot, -35, 35) * Mth.DEG_TO_RAD - this.segs[0].yRot * 0.5f;
        this.head.xRot = s.xRot * Mth.DEG_TO_RAD - Mth.sin(s.attackTime * Mth.PI) * 0.5f;
        this.head.z = -12.0f - Mth.sin(s.attackTime * Mth.PI) * 4.0f;
        this.tongue.visible = (t % 40) < 6 || s.hunting && (t % 16) < 4;
    }
}
