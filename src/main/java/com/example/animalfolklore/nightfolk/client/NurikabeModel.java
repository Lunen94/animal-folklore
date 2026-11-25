package com.example.animalfolklore.nightfolk.client;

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
 * 누리카베 모델 (텍스처 128x64): 이끼 낀 낡은 흙벽 한 칸. 금 간 회벽 한가운데 졸린 듯 가느다란 두 눈이 뜨였다 감기고,
 * 아래쪽 금이 입처럼 벌어져 있다. 팔다리는 없다. 좌표계: Y=24 지면, 앞 -Z.
 */
public class NurikabeModel extends EntityModel<NightfolkRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("nurikabe"), "main");

    private final ModelPart wall, lids;

    public NurikabeModel(ModelPart root) {
        super(root);
        this.wall = root.getChild("wall");
        this.lids = this.wall.getChild("lids");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition wall = root.addOrReplaceChild("wall",
                CubeListBuilder.create().texOffs(0, 0).addBox(-16.0f, -40.0f, -3.0f, 32.0f, 40.0f, 6.0f),
                PartPose.offset(0.0f, 24.0f, 0.0f));
        wall.addOrReplaceChild("eyes", CubeListBuilder.create()
                        .texOffs(80, 0).addBox(-9.0f, -30.0f, -3.5f, 5.0f, 2.0f, 1.0f)
                        .texOffs(80, 0).mirror().addBox(4.0f, -30.0f, -3.5f, 5.0f, 2.0f, 1.0f),
                PartPose.ZERO);
        wall.addOrReplaceChild("lids", CubeListBuilder.create()
                        .texOffs(80, 4).addBox(-9.2f, -30.2f, -3.7f, 5.4f, 2.4f, 1.0f)
                        .texOffs(80, 4).mirror().addBox(3.8f, -30.2f, -3.7f, 5.4f, 2.4f, 1.0f),
                PartPose.ZERO);
        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(NightfolkRenderState s) {
        super.setupAnim(s);
        // 미끄러질 때 살짝 흔들리고, 가만히 있으면 거의 움직이지 않는다
        this.wall.zRot = Mth.sin(s.walkAnimationPos * 0.6f) * s.walkAnimationSpeed * 0.03f;
        this.wall.yRot = s.yRot * Mth.DEG_TO_RAD * 0.2f;
        // 눈: 노리는 사람이 없으면 졸린 듯 감고, 가끔 껌뻑
        float blink = (s.ageInTicks % 90.0f);
        this.lids.visible = !s.hunting || blink < 4.0f;
    }
}
