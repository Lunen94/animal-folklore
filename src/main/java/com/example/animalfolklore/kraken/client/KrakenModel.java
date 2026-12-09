package com.example.animalfolklore.kraken.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.kraken.KrakenEntity;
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
 * 크라켄: 뒤로 기운 외투막 + 큰 눈 + 부리 + 촉수 8개(마디 4개씩). 렌더러가 3배로 키운다.
 * 앞(-z)이 배 쪽. 배를 붙잡으면 촉수가 위로 솟아 앞으로 감아 내린다.
 */
public class KrakenModel extends EntityModel<KrakenRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("kraken"), "main");
    static final int ARMS = 8, SEGS = 4;
    private final ModelPart mantle, beak;
    /** 머리(외투막·눈·부리)는 0.8배로 줄이고, 촉수는 1.5배로 키운다. */
    private static final float HEAD = 0.8f, ARM = 1.5f;
    private final ModelPart[][] arms = new ModelPart[ARMS][SEGS];

    public KrakenModel(ModelPart root) {
        super(root);
        this.mantle = root.getChild("mantle");
        this.beak = root.getChild("beak");
        for (int i = 0; i < ARMS; i++) {
            ModelPart p = root.getChild("arm" + i);
            for (int j = 0; j < SEGS; j++) {
                this.arms[i][j] = p;
                if (j < SEGS - 1) p = p.getChild("seg" + (j + 1));
            }
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        // 외투막: 밑동(y=16)에서 위로 22칸, 뒤로 기운다
        PartDefinition mantle = root.addOrReplaceChild("mantle", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-8, -22, -8, 16, 22, 16)
                        .texOffs(64, 0).addBox(-5, -28, -5, 10, 6, 10),
                PartPose.offsetAndRotation(0, 16, 2, -0.35f, 0, 0));
        // 눈 (밑동 양옆 앞쪽)
        mantle.addOrReplaceChild("eyes", CubeListBuilder.create()
                .texOffs(64, 16).addBox(-9, -6, -6, 1, 5, 5)
                .texOffs(64, 16).mirror().addBox(8, -6, -6, 1, 5, 5), PartPose.ZERO);
        // 부리
        root.addOrReplaceChild("beak", CubeListBuilder.create().texOffs(80, 16).addBox(-3, 0, -3, 6, 4, 6), PartPose.offset(0, 16, -1));
        for (int i = 0; i < ARMS; i++) {
            float a = (float) (i * Math.PI * 2 / ARMS);
            float x = Mth.sin(a) * 6, z = -Mth.cos(a) * 6;
            float w = 4;
            PartDefinition p = root.addOrReplaceChild("arm" + i, CubeListBuilder.create().texOffs(0, 40).addBox(-w / 2, 0, -w / 2, w, 9, w),
                    PartPose.offsetAndRotation(x, 18, z, 0, -a, 0));
            for (int j = 1; j < SEGS; j++) {
                float sw = w - j * 0.8f;
                p = p.addOrReplaceChild("seg" + j, CubeListBuilder.create().texOffs(0, 40 + j * 14).addBox(-sw / 2, 0, -sw / 2, sw, 9, sw),
                        PartPose.offset(0, 8.5f, 0));
            }
        }
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(KrakenRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks;
        this.mantle.xRot = -0.35f + Mth.sin(t * 0.06f) * 0.05f;
        float pulse = s.cast == KrakenEntity.INK ? 1.12f : 1.0f + Mth.sin(t * 0.12f) * 0.02f;
        this.mantle.xScale = pulse * HEAD;
        this.mantle.zScale = pulse * HEAD;
        this.mantle.yScale = HEAD;
        this.beak.xScale = this.beak.yScale = this.beak.zScale = HEAD;
        for (int i = 0; i < ARMS; i++) {
            float ph = i * 0.9f;
            // 앞쪽 촉수(0, 1, 7)는 배를 휘감고, 내려치기 때 크게 휘두른다
            boolean front = i == 0 || i == 1 || i == ARMS - 1;
            for (int j = 0; j < SEGS; j++) {
                ModelPart p = this.arms[i][j];
                float sway = Mth.sin(t * 0.09f + ph + j * 0.7f) * 0.22f;
                float x;
                if (s.holding) {
                    // 위로 솟았다가 (뿌리 ≈ 위쪽 바깥), 끝으로 갈수록 앞·안쪽으로 감긴다
                    x = j == 0 ? -2.5f + sway * 0.5f : -0.45f + sway;
                    if (front && s.cast == KrakenEntity.SMASH && j == 0) x -= 0.5f;
                } else {
                    x = j == 0 ? 0.9f + sway : 0.25f + sway;   // 밑으로 늘어져 흔들린다
                }
                if (front && s.cast == KrakenEntity.SQUEEZE) x -= 0.25f;
                p.xRot = x;
            }
            ModelPart base = this.arms[i][0];
            base.xScale = base.yScale = base.zScale = ARM;
        }
    }
}
