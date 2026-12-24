package com.example.animalfolklore.kraken.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.geo.BossPose;
import com.example.animalfolklore.client.geo.KrakenGeo;
import com.example.animalfolklore.client.geo.Parts;
import com.example.animalfolklore.kraken.KrakenEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 크라켄: 흉터와 따개비의 외투막, 여덟 마디짜리 촉수 여덟. 앞(-z)이 배 쪽이고, 배를 붙잡으면 촉수가 솟아 감아 내린다. 모양은 tools/boss3d 에서 만든다. */
public class KrakenModel extends EntityModel<KrakenRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("kraken"), "main");
    static final int ARMS = 8;
    /** 머리는 0.8배로 줄이고 촉수는 1.5배로 키운다. */
    private static final float HEAD = 0.8f, ARM = 1.5f;
    private final ModelPart mantle, beak, beak2, finR, finL;
    private final ModelPart[][] arms = new ModelPart[ARMS][];

    public KrakenModel(ModelPart root) {
        super(root);
        this.mantle = p("mantle");
        this.beak = p("jaw");
        this.beak2 = p("jaw2");
        this.finR = p("fin_r");
        this.finL = p("fin_l");
        for (int i = 0; i < ARMS; i++) this.arms[i] = Parts.chain(root, KrakenGeo.PATHS, "arm" + i + "_");
    }

    private ModelPart p(String name) {
        return Parts.find(this.root(), KrakenGeo.PATHS, name);
    }

    public static LayerDefinition createBodyLayer() {
        return KrakenGeo.layer();
    }

    @Override
    public void setupAnim(KrakenRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks;
        float age = s.castAge, k = BossPose.ease(age / 5.0f), swell = 0.0f;
        if (s.cast == KrakenEntity.INK) swell = 0.16f * Mth.sin(Mth.clamp(age / 14.0f, 0, 1) * Mth.PI);
        float pulse = 1.0f + Mth.sin(t * 0.12f) * 0.03f + swell;
        this.mantle.xRot += Mth.sin(t * 0.06f) * 0.05f + (s.cast == KrakenEntity.BITE ? 0.3f * k : 0.0f) - (s.holding ? 0.1f : 0.0f);
        this.mantle.zRot += Mth.sin(t * 0.045f) * 0.04f;
        this.mantle.xScale = this.mantle.zScale = pulse * HEAD;
        this.mantle.yScale = HEAD * (2.0f - pulse);
        this.finR.yRot += Mth.sin(t * 0.14f) * 0.3f;
        this.finL.yRot -= Mth.sin(t * 0.14f) * 0.3f;
        this.beak.xScale = this.beak.yScale = this.beak.zScale = HEAD * (s.cast == KrakenEntity.BITE ? 1.35f : 1.0f);
        this.beak2.xRot += s.cast == KrakenEntity.BITE ? 0.9f * Math.abs(Mth.sin(t * 0.6f)) : 0.1f + 0.08f * Mth.sin(t * 0.1f);
        for (int i = 0; i < ARMS; i++) {
            float ph = i * 0.9f;
            boolean front = i == 0 || i == 1 || i == ARMS - 1;
            // 내려치기: 앞 촉수를 뒤로 크게 젖혔다가 휘둘러 내린다
            float up = front && s.cast == KrakenEntity.SMASH ? BossPose.ease(age / 6.0f) * (1.0f - BossPose.ease((age - 7.0f) / 3.0f)) : 0.0f, down = front && s.cast == KrakenEntity.SMASH ? BossPose.ease((age - 7.0f) / 3.0f) : 0.0f;
            float squeeze = s.cast == KrakenEntity.SQUEEZE ? k : 0.0f;
            for (int j = 0; j < this.arms[i].length; j++) {
                ModelPart p = this.arms[i][j];
                float sway = Mth.sin(t * 0.09f + ph - j * 0.45f) * (0.1f + 0.012f * j), x;
                if (s.holding) {                      // 위로 솟았다가 끝으로 갈수록 앞·안쪽으로 감긴다
                    x = j == 0 ? -2.5f + sway - 0.55f * up + 0.35f * down : -0.21f - 0.012f * j + sway * 0.7f + 0.16f * up - 0.1f * down - 0.07f * squeeze;
                } else {                              // 물속에 늘어져 물결친다
                    x = j == 0 ? 0.9f + sway - 1.4f * up : 0.11f + sway + 0.05f * j * 0.3f - 0.1f * squeeze;
                    if (swell > 0) x += j == 0 ? -0.5f * swell * 5 : 0.0f;
                }
                p.xRot += x;
                p.zRot += Mth.sin(t * 0.07f + ph * 1.3f - j * 0.5f) * 0.06f;
            }
            ModelPart base = this.arms[i][0];
            base.xScale = base.yScale = base.zScale = ARM;
        }
    }
}
