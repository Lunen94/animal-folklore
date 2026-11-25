package com.example.animalfolklore.friend.client;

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
 * 아세나 모델 (텍스처 128x64, 렌더 1.3배): 푸른빛 도는 잿빛 암늑대. 두툼한 목털, 곧은 귀, 길게 늘어진 꼬리.
 * 싸울 때는 머리를 낮추고 꼬리를 든다. 좌표계: Y=24 지면, 앞 -Z.
 */
public class AsenaModel extends EntityModel<FriendRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("asena"), "main");

    private final ModelPart body, head, tail, legFR, legFL, legBR, legBL;

    public AsenaModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.tail = root.getChild("tail");
        this.legFR = root.getChild("leg_fr");
        this.legFL = root.getChild("leg_fl");
        this.legBR = root.getChild("leg_br");
        this.legBL = root.getChild("leg_bl");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0f, -4.0f, -7.0f, 8.0f, 8.0f, 14.0f),
                PartPose.offset(0.0f, 11.0f, 1.0f));
        body.addOrReplaceChild("mane", CubeListBuilder.create().texOffs(44, 0).addBox(-5.0f, -5.0f, -3.0f, 10.0f, 10.0f, 6.0f),
                PartPose.offset(0.0f, -0.5f, -5.0f));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(76, 0).addBox(-3.5f, -3.5f, -5.0f, 7.0f, 6.0f, 6.0f)
                        .texOffs(102, 0).addBox(-1.5f, -0.5f, -9.0f, 3.0f, 3.0f, 4.0f),
                PartPose.offset(0.0f, 8.0f, -8.0f));
        head.addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(116, 0).addBox(-1.0f, -3.0f, -0.5f, 2.0f, 3.0f, 1.0f),
                PartPose.offsetAndRotation(-2.2f, -3.5f, -1.0f, 0.0f, 0.0f, -0.15f));
        head.addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(116, 0).mirror().addBox(-1.0f, -3.0f, -0.5f, 2.0f, 3.0f, 1.0f),
                PartPose.offsetAndRotation(2.2f, -3.5f, -1.0f, 0.0f, 0.0f, 0.15f));
        root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(12, 22).addBox(-1.0f, -1.0f, 0.0f, 2.0f, 2.0f, 12.0f),
                PartPose.offsetAndRotation(0.0f, 9.0f, 7.5f, -0.6f, 0.0f, 0.0f));
        root.addOrReplaceChild("leg_fr", CubeListBuilder.create().texOffs(0, 22).addBox(-1.5f, 0.0f, -1.5f, 3.0f, 9.0f, 3.0f), PartPose.offset(-2.5f, 15.0f, -4.0f));
        root.addOrReplaceChild("leg_fl", CubeListBuilder.create().texOffs(0, 22).mirror().addBox(-1.5f, 0.0f, -1.5f, 3.0f, 9.0f, 3.0f), PartPose.offset(2.5f, 15.0f, -4.0f));
        root.addOrReplaceChild("leg_br", CubeListBuilder.create().texOffs(0, 22).addBox(-1.5f, 0.0f, -1.5f, 3.0f, 9.0f, 3.0f), PartPose.offset(-2.5f, 15.0f, 6.0f));
        root.addOrReplaceChild("leg_bl", CubeListBuilder.create().texOffs(0, 22).mirror().addBox(-1.5f, 0.0f, -1.5f, 3.0f, 9.0f, 3.0f), PartPose.offset(2.5f, 15.0f, 6.0f));
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(FriendRenderState s) {
        super.setupAnim(s);
        float pos = s.walkAnimationPos, spd = s.walkAnimationSpeed;
        this.legFR.xRot = Mth.cos(pos * 0.6662f) * 1.3f * spd;
        this.legBL.xRot = Mth.cos(pos * 0.6662f) * 1.3f * spd;
        this.legFL.xRot = Mth.cos(pos * 0.6662f + Mth.PI) * 1.3f * spd;
        this.legBR.xRot = Mth.cos(pos * 0.6662f + Mth.PI) * 1.3f * spd;
        this.head.yRot = s.yRot * Mth.DEG_TO_RAD;
        this.head.xRot = s.xRot * Mth.DEG_TO_RAD + (s.hunting ? 0.3f : 0.0f);
        this.head.y = s.hunting ? 9.0f : 8.0f;
        float bite = Mth.sin(s.attackTime * Mth.PI);
        this.head.z = -8.0f - bite * 2.0f;
        this.tail.xRot = s.hunting ? -1.0f : -0.6f + Mth.cos(s.ageInTicks * 0.1f) * 0.05f;
        this.tail.yRot = Mth.cos(pos * 0.6662f) * 0.4f * spd + Mth.sin(s.ageInTicks * 0.15f) * 0.08f;
    }
}
