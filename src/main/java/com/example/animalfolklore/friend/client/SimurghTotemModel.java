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
 * 시무르그의 토템 모델 (텍스처 64x32): 돌받침에 꽂힌 나무 장대, 장대 끝 금빛 고리 위로 펼쳐진 깃털 셋과 푸른 보석.
 * 깃털 부채는 천천히 돌고 보석은 오르내린다.
 */
public class SimurghTotemModel extends EntityModel<FriendRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("simurgh_totem"), "main");

    private final ModelPart crown, gem;

    public SimurghTotemModel(ModelPart root) {
        super(root);
        this.crown = root.getChild("crown");
        this.gem = this.crown.getChild("gem");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("base", CubeListBuilder.create().texOffs(8, 0).addBox(-3.0f, -2.0f, -3.0f, 6.0f, 2.0f, 6.0f), PartPose.offset(0.0f, 24.0f, 0.0f));
        root.addOrReplaceChild("pole", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0f, -18.0f, -1.0f, 2.0f, 18.0f, 2.0f), PartPose.offset(0.0f, 22.0f, 0.0f));
        PartDefinition crown = root.addOrReplaceChild("crown", CubeListBuilder.create().texOffs(8, 8).addBox(-2.5f, -0.5f, -2.5f, 5.0f, 1.0f, 5.0f),
                PartPose.offset(0.0f, 4.0f, 0.0f));
        for (int i = 0; i < 3; i++) {
            float yaw = i * Mth.TWO_PI / 3.0f;
            crown.addOrReplaceChild("feather" + i, CubeListBuilder.create().texOffs(32, 0).addBox(-2.0f, -12.0f, -0.5f, 4.0f, 12.0f, 1.0f),
                    PartPose.offsetAndRotation(Mth.sin(yaw) * 1.5f, 0.0f, Mth.cos(yaw) * 1.5f, 0.0f, yaw, 0.0f));
        }
        crown.addOrReplaceChild("gem", CubeListBuilder.create().texOffs(44, 0).addBox(-1.0f, -1.0f, -1.0f, 2.0f, 2.0f, 2.0f), PartPose.offset(0.0f, -6.0f, 0.0f));
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(FriendRenderState s) {
        super.setupAnim(s);
        this.crown.yRot = s.ageInTicks * 0.05f;
        this.gem.y = -6.0f + Mth.sin(s.ageInTicks * 0.15f) * 1.0f;
        this.gem.yRot = s.ageInTicks * 0.2f;
        // 마지막 3초에는 깃털이 기울며 흩어질 채비를 한다
        float fade = s.life > 0 && s.life < 60 ? (60 - s.life) / 60.0f : 0.0f;
        for (int i = 0; i < 3; i++) {
            this.crown.getChild("feather" + i).xRot = -0.25f - fade * 0.8f;
        }
    }
}
