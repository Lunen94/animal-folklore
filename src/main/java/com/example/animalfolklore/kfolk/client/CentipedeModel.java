package com.example.animalfolklore.kfolk.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.geo.Crawl;
import com.example.animalfolklore.client.geo.GiantCentipedeGeo;
import com.example.animalfolklore.client.geo.Parts;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 거대 지네: 검붉은 등판 열 마디, 주황 다리, 큰 독턱. 다리가 뒤에서 앞으로 물결치고, 노릴 때는 앞몸을 쳐든다. 모양은 tools/boss3d/vermin.py. */
public class CentipedeModel extends EntityModel<KfolkRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("giant_centipede"), "main");
    private final ModelPart head;
    private final ModelPart[] back, front, jaw, jawTip, trail;
    private final ModelPart[][] legs = new ModelPart[10][];

    public CentipedeModel(ModelPart root) {
        super(root);
        this.head = p("head");
        this.back = chain("bk");
        this.front = chain("fr");
        this.jaw = pair("jaw_");
        this.jawTip = pair("jawt_");
        this.trail = pair("trail0_");
        for (int i = 0; i < 10; i++) this.legs[i] = pair(i < 4 ? "lg_fr" + (3 - i) + "_" : "lg_bk" + (i - 4) + "_");
    }

    private ModelPart p(String name) {
        return Parts.find(this.root(), GiantCentipedeGeo.PATHS, name);
    }

    private ModelPart[] pair(String name) {
        return Crawl.pair(this.root(), GiantCentipedeGeo.PATHS, name);
    }

    private ModelPart[] chain(String name) {
        return Parts.chain(this.root(), GiantCentipedeGeo.PATHS, name);
    }

    public static LayerDefinition createBodyLayer() {
        return GiantCentipedeGeo.layer();
    }

    @Override
    public void setupAnim(KfolkRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks, move = Crawl.move(s.walkAnimationSpeed), pos = s.walkAnimationPos;
        float bite = Crawl.strike(s.attackTime), rear = s.hunting ? 1.0f : 0.0f, amp = 0.04f + 0.11f * move;
        for (int i = 0; i < this.back.length; i++) this.back[i].yRot += Mth.sin(t * 0.4f - (i + 4) * 0.9f) * amp;
        for (int i = 0; i < this.front.length; i++) {
            this.front[i].yRot -= Mth.sin(t * 0.4f - (3 - i) * 0.9f) * amp;
            this.front[i].xRot += (i == 0 ? -0.22f : i == 1 ? -0.3f : 0.2f) * rear + (i == 1 ? 0.35f : 0.0f) * bite;
        }
        this.head.yRot += Mth.clamp(s.yRot, -35, 35) * Mth.DEG_TO_RAD;
        this.head.xRot += 0.1f * rear - 0.25f * bite;
        for (int d = 0; d < 2; d++) {
            int sd = d == 0 ? -1 : 1;
            this.jaw[d].yRot -= sd * (0.12f * rear * (1.0f + Mth.sin(t * 0.3f)) + 0.6f * bite);
            this.jawTip[d].yRot += sd * 0.2f * bite;
            this.trail[d].yRot += sd * 0.1f * Mth.sin(t * 0.15f + d);
            for (int i = 0; i < 10; i++) Crawl.step(this.legs[i][d], sd, pos * 1.5f + i * 0.75f + d * Mth.PI + (move < 0.05f ? t * 0.06f : 0.0f), 0.06f + 0.5f * move, 0.05f + 0.45f * move);
        }
    }
}
