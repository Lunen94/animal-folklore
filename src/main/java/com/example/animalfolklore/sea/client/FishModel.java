package com.example.animalfolklore.sea.client;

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
 * 몸통형 물고기(고등어·삼치·참치) 공용 모델. 앞(-Z)이 머리.
 * 텍스처 배치 규칙은 tools/sea_textures.py 와 같다:
 * 몸통 (0,0) / 머리 (0, L+H+1) / 꼬리 (2L+2W+2, 0) / 등지느러미 (2L+2W+2, TL+TH+1).
 */
public class FishModel extends EntityModel<SeaFishRenderState> {
    public record Spec(String name, int w, int h, int l, int hl, int th, int tl, int dh, int dl, int texW, int texH) {
        public ModelLayerLocation layer() {
            return new ModelLayerLocation(AnimalFolklore.id(name), "main");
        }
    }

    public static final Spec MACKEREL = new Spec("mackerel", 2, 3, 7, 3, 4, 3, 2, 3, 32, 32);
    public static final Spec SPANISH_MACKEREL = new Spec("spanish_mackerel", 2, 3, 10, 4, 5, 3, 2, 4, 64, 32);
    public static final Spec TUNA = new Spec("tuna", 5, 7, 12, 5, 11, 4, 4, 4, 64, 64);

    private final ModelPart body;
    private final ModelPart tail;
    private final float speed;

    public FishModel(ModelPart root, float speed) {
        super(root);
        this.body = root.getChild("body");
        this.tail = this.body.getChild("tail");
        this.speed = speed;
    }

    public static LayerDefinition create(Spec s) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        float center = (s.l() + s.tl() - s.hl()) / 2.0f;
        int tailU = 2 * s.l() + 2 * s.w() + 2;
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-s.w() / 2.0f, -s.h() / 2.0f, 0, s.w(), s.h(), s.l())
                        .texOffs(0, s.l() + s.h() + 1).addBox(-s.w() / 2.0f, -s.h() / 2.0f, -s.hl(), s.w(), s.h(), s.hl()),
                PartPose.offset(0, 24.0f - s.h() / 2.0f, -center));
        body.addOrReplaceChild("tail",
                CubeListBuilder.create().texOffs(tailU, 0).addBox(0, -s.th() / 2.0f, 0, 0, s.th(), s.tl()),
                PartPose.offset(0, 0, s.l()));
        body.addOrReplaceChild("dorsal",
                CubeListBuilder.create().texOffs(tailU, s.tl() + s.th() + 1).addBox(0, -s.dh(), 0, 0, s.dh(), s.dl()),
                PartPose.offset(0, -s.h() / 2.0f, s.l() * 0.25f));
        body.addOrReplaceChild("anal",
                CubeListBuilder.create().texOffs(tailU, s.tl() + s.th() + 1).addBox(0, 0, 0, 0, Math.max(1, s.dh() - 1), s.dl()),
                PartPose.offset(0, s.h() / 2.0f, s.l() * 0.55f));
        body.addOrReplaceChild("fin_left",
                CubeListBuilder.create().texOffs(tailU, s.tl() + s.th() + 1).addBox(0, 0, 0, 0, Math.max(1, s.dh() - 1), s.dl()),
                PartPose.offsetAndRotation(s.w() / 2.0f, s.h() / 4.0f, -s.hl() * 0.2f, 0, 0.6f, -0.5f));
        body.addOrReplaceChild("fin_right",
                CubeListBuilder.create().texOffs(tailU, s.tl() + s.th() + 1).addBox(0, 0, 0, 0, Math.max(1, s.dh() - 1), s.dl()),
                PartPose.offsetAndRotation(-s.w() / 2.0f, s.h() / 4.0f, -s.hl() * 0.2f, 0, -0.6f, 0.5f));
        return LayerDefinition.create(mesh, s.texW(), s.texH());
    }

    @Override
    public void setupAnim(SeaFishRenderState state) {
        super.setupAnim(state);
        float k = state.inWater ? 1.0f : 1.5f;
        this.tail.yRot = -k * 0.45f * Mth.sin(this.speed * 0.6f * state.ageInTicks);
    }
}
