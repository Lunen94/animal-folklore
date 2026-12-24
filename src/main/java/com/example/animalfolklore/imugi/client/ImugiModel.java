package com.example.animalfolklore.imugi.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.geo.BossPose;
import com.example.animalfolklore.client.geo.ImugiGeo;
import com.example.animalfolklore.client.geo.Parts;
import com.example.animalfolklore.client.geo.Serpent;
import com.example.animalfolklore.imugi.ImugiBody;
import com.example.animalfolklore.imugi.ImugiEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 이무기: 이끼 낀 검푸른 비늘의 뿔 없는 용. 몸은 ImugiBody 의 점(서버 히트박스와 같다)을 부드럽게 이어 놓는다. 모양은 tools/boss3d 에서 만든다. */
public class ImugiModel extends EntityModel<ImugiRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("imugi"), "main");
    private final ModelPart[] segs, weed = new ModelPart[4];
    private final ModelPart head, jaw, tongue, tail;
    private final ModelPart[][] frill = new ModelPart[2][4];

    public ImugiModel(ModelPart root) {
        super(root);
        this.segs = Parts.chain(root, ImugiGeo.PATHS, "seg");
        int[] w = {2, 5, 9, 14};
        for (int i = 0; i < 4; i++) {
            this.weed[i] = p("weed" + w[i]);
            this.frill[0][i] = p("frill" + i + "_r");
            this.frill[1][i] = p("frill" + i + "_l");
        }
        this.head = p("head");
        this.jaw = p("jaw");
        this.tongue = p("tongue");
        this.tail = p("tail");
    }

    private ModelPart p(String name) {
        return Parts.find(this.root(), ImugiGeo.PATHS, name);
    }

    public static LayerDefinition createBodyLayer() {
        return ImugiGeo.layer();
    }

    @Override
    public void setupAnim(ImugiRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks;
        float[][] p = ImugiBody.points(s.waveTime, s.bossState, s.stateAge, s.drop);
        float[][] end = Serpent.place(this.segs, Serpent.smooth(p, 2), ImugiBody.SEG / 2, this.tail);
        float[] d = end[0], belly = end[1];
        Serpent.head(this.head, p[0], new float[]{-d[0], -d[1], -d[2]}, belly);
        int st = s.bossState;
        float age = s.stateAge, open = 0.08f + Mth.sin(t * 0.05f) * 0.04f, flare = 0.0f, nod = 0.0f;
        switch (st) {
            case ImugiEntity.REAR, ImugiEntity.CONSTRICT, ImugiEntity.TAIL_WINDUP, ImugiEntity.TAIL_EXPOSED -> {
                open = 0.38f + Mth.sin(t * 0.07f) * 0.1f;     // 몸을 세우고 으르렁댄다
                flare = 0.6f + 0.1f * Mth.sin(t * 0.3f);
            }
            case ImugiEntity.FANG -> {                // 뒤로 움츠리며 아가리를 벌렸다가 내리꽂아 다문다
                float in = BossPose.ease(age / (ImugiEntity.FANG_WINDUP - 2.0f)), o = BossPose.ease((age - ImugiEntity.FANG_WINDUP) / 3.0f);
                open = 1.15f * in * (1 - o) + 0.12f * o;
                nod = -0.35f * in * (1 - o) + 0.15f * o;
                flare = 1.0f;
            }
            case ImugiEntity.REND -> {
                open = age < 6 ? 0.85f : 0.1f;
                nod = age < 6 ? -0.2f : 0.1f + Mth.sin(t * 1.6f) * 0.12f;    // 물고 흔든다
                flare = 0.8f;
            }
            case ImugiEntity.JET -> {                 // 물을 머금어 부풀렸다가 뿜는다
                float in = BossPose.ease(age / (ImugiEntity.JET_CHARGE - 4.0f)), o = BossPose.ease((age - ImugiEntity.JET_CHARGE) / 3.0f);
                nod = -0.4f * in * (1 - o);
                open = 0.1f + 0.7f * o;
                flare = in;
                this.head.xScale = this.head.yScale = 1.0f + 0.07f * in * (1 - o);
            }
            case ImugiEntity.ASCEND -> open = 0.45f;
            default -> { }
        }
        this.head.xRot += nod;
        this.head.xScale *= 1.12f;                     // 목보다 큰 머리
        this.head.yScale *= 1.12f;
        this.head.zScale = 1.12f;
        this.jaw.xRot += open;
        this.tongue.zScale = open > 0.8f ? 0.5f : 0.25f + 0.75f * Math.max(0.0f, Mth.sin(t * 0.19f));
        this.tongue.xRot += Mth.sin(t * 0.8f) * 0.1f;
        for (int i = 0; i < 2; i++) for (int k = 0; k < 4; k++) {
            float sd = i == 0 ? -1.0f : 1.0f;
            this.frill[i][k].xRot += 0.45f * flare + Mth.sin(t * 0.13f + k) * 0.04f;
            this.frill[i][k].zRot += sd * 0.14f * flare;
        }
        for (int i = 0; i < 4; i++) this.weed[i].zRot += Mth.sin(t * 0.1f + i) * 0.25f;
        this.tail.yRot += Mth.sin(t * 0.3f) * 0.2f;
    }
}
