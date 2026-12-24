package com.example.animalfolklore.client.model;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.geo.AzureDragonGeo;
import com.example.animalfolklore.client.geo.BossPose;
import com.example.animalfolklore.client.geo.Parts;
import com.example.animalfolklore.client.geo.Serpent;
import com.example.animalfolklore.client.renderer.AzureDragonRenderState;
import com.example.animalfolklore.entity.AzureDragonBody;
import com.example.animalfolklore.entity.AzureDragonEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 청룡·신룡: 긴 몸은 AzureDragonBody 의 점(서버 히트박스와 같다)을 부드럽게 이어 놓는다. 모양은 tools/boss3d 에서 만든다. */
public class AzureDragonModel extends EntityModel<AzureDragonRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("azure_dragon"), "main");
    private final ModelPart[] segs, mane;
    private final ModelPart[] leg = new ModelPart[4], low = new ModelPart[4], foot = new ModelPart[4];
    private final ModelPart[][] wisk = new ModelPart[2][];
    private final ModelPart head, jaw, beard, tuft, pearl;

    public AzureDragonModel(ModelPart root) {
        super(root);
        this.segs = Parts.chain(root, AzureDragonGeo.PATHS, "seg");
        this.mane = Parts.chain(root, AzureDragonGeo.PATHS, "mane");
        for (int i = 0; i < 4; i++) {
            this.leg[i] = p("leg" + i);
            this.low[i] = p("low" + i);
            this.foot[i] = p("foot" + i);
        }
        this.wisk[0] = Parts.chain(root, AzureDragonGeo.PATHS, "wiskr");
        this.wisk[1] = Parts.chain(root, AzureDragonGeo.PATHS, "wiskl");
        this.head = p("head");
        this.jaw = p("jaw");
        this.beard = p("beard0");
        this.tuft = p("tuft");
        this.pearl = p("pearl");
    }

    private ModelPart p(String name) {
        return Parts.find(this.root(), AzureDragonGeo.PATHS, name);
    }

    public static LayerDefinition createBodyLayer() {
        return AzureDragonGeo.layer();
    }

    @Override
    public void setupAnim(AzureDragonRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks;
        float[][] p = s.coiled ? AzureDragonBody.coilPoints(s.waveTime) : AzureDragonBody.points(s.waveTime, s.waveSpeed, s.waveCoil);
        float[][] end = Serpent.place(this.segs, Serpent.smooth(p, 2), AzureDragonBody.SEG / 2, this.tuft);
        float[] d = end[0], belly = end[1];
        Serpent.head(this.head, p[0], new float[]{-d[0], s.coiled ? -d[1] * 0.15f : -d[1], -d[2]}, belly);
        int st = s.bossState;
        float age = s.stateAge, open = 0.1f + Mth.sin(t * 0.05f) * 0.05f, nod = 0.0f, blaze = s.storm ? 0.5f : 0.0f, reach = 0.0f;
        if (st == AzureDragonEntity.BREATH) {         // 고개를 뒤로 젖혀 번개를 머금었다가 뿜는다
            float in = BossPose.ease(age / (AzureDragonEntity.BREATH_WINDUP - 4.0f)), o = BossPose.ease((age - AzureDragonEntity.BREATH_WINDUP) / 3.0f);
            nod = -0.5f * in * (1 - o) + 0.05f * o + Mth.sin(t * 2.5f) * 0.02f * o;
            open = 0.15f + 0.25f * in * (1 - o) + 0.75f * o;
            blaze = Math.max(blaze, in);
        } else if (st == AzureDragonEntity.THUNDER || st == AzureDragonEntity.STORM_SHIFT || st == AzureDragonEntity.GATHERING) {
            float k = BossPose.ease(age / 10.0f);     // 하늘을 보고 울부짖어 벼락을 부른다
            nod = -0.55f * k;
            open = 0.1f + 0.75f * k;
            blaze = 1.0f;
        } else if (st == AzureDragonEntity.BLADES) {
            reach = BossPose.ease(age / 8.0f);
            nod = -0.1f * reach;
            open = 0.3f;
        }
        this.head.xRot += nod;
        this.head.zRot += Mth.sin(t * 0.07f) * 0.04f;
        this.jaw.xRot += open;
        for (int i = 0; i < 2; i++) for (int k = 0; k < this.wisk[i].length; k++) {
            this.wisk[i][k].xRot += Mth.sin(t * 0.13f - k * 0.8f + i * 1.3f) * 0.22f;
            this.wisk[i][k].yRot += Mth.sin(t * 0.1f - k * 0.7f + i) * 0.12f;
        }
        this.beard.xRot += Mth.sin(t * 0.12f) * 0.15f - nod;
        for (int i = 0; i < this.mane.length; i++) {
            this.mane[i].xRot += Mth.sin(t * 0.17f - i * 0.8f) * 0.08f + 0.2f * blaze;
            this.mane[i].zScale = 1.0f + 0.12f * Mth.sin(t * 0.24f + i) + 0.35f * blaze;
        }
        this.tuft.zRot += Mth.sin(t * 0.2f) * 0.3f;
        this.tuft.zScale = 1.0f + 0.1f * Mth.sin(t * 0.3f);
        // 다리: 헤엄치듯 젓는다. 여의주를 쥔 오른 앞발은 칼날을 날릴 때 앞으로 내민다
        for (int i = 0; i < 4; i++) {
            float w = Mth.sin(t * 0.12f + i * 1.6f), w2 = Mth.sin(t * 0.12f + i * 1.6f - 0.9f), g = i == 0 ? reach : 0.0f;
            if (s.coiled) {                           // 똬리: 다리를 몸에 붙인다
                this.leg[i].xRot += 1.35f;
                this.leg[i].zRot += (i % 2 == 0 ? 1.0f : -1.0f) * 0.35f;
                this.low[i].xRot -= 0.25f;
                this.foot[i].xRot += 0.5f;
                continue;
            }
            this.leg[i].xRot += Mth.lerp(g, 0.65f + w * 0.35f, -1.35f);
            this.leg[i].zRot += (i % 2 == 0 ? 1.0f : -1.0f) * 0.55f;
            this.low[i].xRot += Mth.lerp(g, -0.85f + w2 * 0.35f, -0.15f);
            this.foot[i].xRot += Mth.lerp(g, 0.45f + w2 * 0.25f, 0.5f);
        }
        float beat = 1.0f + 0.06f * Mth.sin(t * 0.2f) + 0.35f * reach;
        this.pearl.xScale = this.pearl.yScale = this.pearl.zScale = beat;
    }
}
