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

/** 거대 두꺼비 (64x64): 울퉁불퉁한 갈색 등에 독샘, 넓은 머리에 튀어나온 금빛 눈, 접힌 뒷다리. 혀를 길게 뻗는다. */
public class ToadModel extends EntityModel<KfolkRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("giant_toad"), "main");
    private final ModelPart body, head, tongue, rightFront, leftFront, rightBack, leftBack;

    public ToadModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.tongue = this.head.getChild("tongue");
        this.rightFront = root.getChild("right_front");
        this.leftFront = root.getChild("left_front");
        this.rightBack = root.getChild("right_back");
        this.leftBack = root.getChild("left_back");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-7.0f, -9.0f, -7.0f, 14.0f, 9.0f, 14.0f), PartPose.offset(0, 22.0f, 0));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 23).addBox(-6.0f, -6.0f, -5.0f, 12.0f, 6.0f, 5.0f), PartPose.offset(0, 20.0f, -6.0f));
        head.addOrReplaceChild("right_eye", CubeListBuilder.create().texOffs(34, 23).addBox(-1.5f, -2.0f, -1.5f, 3.0f, 2.0f, 3.0f), PartPose.offset(-3.5f, -6.0f, -2.5f));
        head.addOrReplaceChild("left_eye", CubeListBuilder.create().texOffs(34, 23).addBox(-1.5f, -2.0f, -1.5f, 3.0f, 2.0f, 3.0f), PartPose.offset(3.5f, -6.0f, -2.5f));
        head.addOrReplaceChild("tongue", CubeListBuilder.create().texOffs(24, 34).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 1.0f, 1.0f), PartPose.offset(0, -1.5f, -5.0f));
        root.addOrReplaceChild("right_front", CubeListBuilder.create().texOffs(46, 23).addBox(-1.5f, 0.0f, -1.5f, 3.0f, 5.0f, 3.0f), PartPose.offset(-5.0f, 19.0f, -5.0f));
        root.addOrReplaceChild("left_front", CubeListBuilder.create().texOffs(46, 23).mirror().addBox(-1.5f, 0.0f, -1.5f, 3.0f, 5.0f, 3.0f), PartPose.offset(5.0f, 19.0f, -5.0f));
        root.addOrReplaceChild("right_back", CubeListBuilder.create().texOffs(0, 34).addBox(-2.0f, -2.0f, -4.0f, 4.0f, 5.0f, 8.0f), PartPose.offset(-7.0f, 21.0f, 3.0f));
        root.addOrReplaceChild("left_back", CubeListBuilder.create().texOffs(0, 34).mirror().addBox(-2.0f, -2.0f, -4.0f, 4.0f, 5.0f, 8.0f), PartPose.offset(7.0f, 21.0f, 3.0f));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(KfolkRenderState s) {
        super.setupAnim(s);
        float breathe = Mth.sin(s.ageInTicks * 0.12f) * 0.03f;
        this.body.xScale = this.body.zScale = 1.0f + breathe;
        this.head.yRot = Mth.clamp(s.yRot, -30, 30) * Mth.DEG_TO_RAD;
        float hop = Math.abs(Mth.sin(s.walkAnimationPos * 0.5f)) * s.walkAnimationSpeed;
        this.body.y = this.head.y - 20.0f + 22.0f - hop * 2.5f;
        this.head.y = 20.0f - hop * 2.5f;
        this.rightBack.xRot = this.leftBack.xRot = -hop * 0.9f;
        this.rightFront.xRot = this.leftFront.xRot = hop * 0.6f;
        this.head.xRot = -Mth.sin(s.attackTime * Mth.PI) * 0.4f;
        this.tongue.visible = s.tongue > 0;
        this.tongue.zScale = Math.max(1, s.tongue * 16.0f);
    }
}
