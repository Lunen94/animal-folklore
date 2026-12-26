package com.example.animalfolklore.vermin.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.geo.Crawl;
import com.example.animalfolklore.client.geo.GiantMothGeo;
import com.example.animalfolklore.client.geo.Parts;
import com.example.animalfolklore.kfolk.client.KfolkRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 거대 나방: 눈알 무늬 날개 넷, 깃털 더듬이, 털 난 몸. 느리게 크게 펄럭인다. 모양은 tools/boss3d/vermin.py. */
public class MothModel extends EntityModel<KfolkRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("giant_moth"), "main");
    private final ModelPart body, head;
    private final ModelPart[] wingF, wingB, belly, ant;
    private final ModelPart[][] legs = new ModelPart[3][];

    public MothModel(ModelPart root) {
        super(root);
        this.body = p("body");
        this.head = p("head");
        this.wingF = pair("wingf_");
        this.wingB = pair("wingb_");
        this.belly = chain("ab");
        this.ant = pair("ant0_");
        for (int i = 0; i < 3; i++) this.legs[i] = pair("lg" + i + "_");
    }

    private ModelPart p(String name) {
        return Parts.find(this.root(), GiantMothGeo.PATHS, name);
    }

    private ModelPart[] pair(String name) {
        return Crawl.pair(this.root(), GiantMothGeo.PATHS, name);
    }

    private ModelPart[] chain(String name) {
        return Parts.chain(this.root(), GiantMothGeo.PATHS, name);
    }

    public static LayerDefinition createBodyLayer() {
        return GiantMothGeo.layer();
    }

    @Override
    public void setupAnim(KfolkRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks, move = Crawl.move(s.walkAnimationSpeed), pos = s.walkAnimationPos;
        float beat = t * 0.55f, flap = Mth.sin(beat), hit = Crawl.strike(s.attackTime);
        this.body.y -= Mth.cos(beat) * 1.3f;
        this.body.xRot += 0.1f * flap + 0.12f * move - 0.4f * hit;
        this.head.yRot += Mth.clamp(s.yRot, -30, 30) * Mth.DEG_TO_RAD;
        for (int i = 0; i < this.belly.length; i++) this.belly[i].xRot -= 0.06f * Mth.sin(beat - 0.6f - i * 0.4f) + 0.15f * hit;
        for (int d = 0; d < 2; d++) {
            int sd = d == 0 ? -1 : 1;
            this.wingF[d].zRot -= sd * (0.18f + 0.85f * flap);
            this.wingF[d].xRot += 0.18f * Mth.cos(beat);     // 내려칠 때 앞날을 숙인다
            this.wingB[d].zRot -= sd * (0.1f + 0.75f * Mth.sin(beat - 0.45f));
            this.ant[d].xRot += Mth.sin(t * 0.12f + d) * 0.07f;
            for (int i = 0; i < 3; i++) this.legs[i][d].zRot += sd * 0.08f * Mth.sin(t * 0.17f + i + d);
        }
    }
}
