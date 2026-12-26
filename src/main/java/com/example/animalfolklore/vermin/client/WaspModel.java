package com.example.animalfolklore.vermin.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.geo.Crawl;
import com.example.animalfolklore.client.geo.GiantWaspGeo;
import com.example.animalfolklore.client.geo.Parts;
import com.example.animalfolklore.kfolk.client.KfolkRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 거대 말벌: 겹눈, 비치는 날개 넷, 줄무늬 배 네 마디와 긴 침. 쏠 때 배를 앞으로 말아 찌른다. 모양은 tools/boss3d/vermin.py. */
public class WaspModel extends EntityModel<KfolkRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("giant_wasp"), "main");
    private final ModelPart thorax, head;
    private final ModelPart[] wingF, wingB, belly, ant;
    private final ModelPart[][] legs = new ModelPart[3][];

    public WaspModel(ModelPart root) {
        super(root);
        this.thorax = p("thorax");
        this.head = p("head");
        this.wingF = pair("wingf_");
        this.wingB = pair("wingb_");
        this.belly = chain("ab");
        this.ant = pair("ant0_");
        for (int i = 0; i < 3; i++) this.legs[i] = pair("lg" + i + "_");
    }

    private ModelPart p(String name) {
        return Parts.find(this.root(), GiantWaspGeo.PATHS, name);
    }

    private ModelPart[] pair(String name) {
        return Crawl.pair(this.root(), GiantWaspGeo.PATHS, name);
    }

    private ModelPart[] chain(String name) {
        return Parts.chain(this.root(), GiantWaspGeo.PATHS, name);
    }

    public static LayerDefinition createBodyLayer() {
        return GiantWaspGeo.layer();
    }

    @Override
    public void setupAnim(KfolkRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks, move = Crawl.move(s.walkAnimationSpeed), pos = s.walkAnimationPos;
        float sting = Crawl.strike(s.attackTime), buzz = Mth.sin(t * 2.7f);
        this.thorax.y += Mth.sin(t * 0.25f) * 0.8f;
        this.thorax.xRot += (s.hunting ? 0.12f : 0.0f) + 0.22f * move - 0.55f * sting;
        this.thorax.zRot += Mth.sin(t * 0.13f) * 0.06f;
        this.head.yRot += Mth.clamp(s.yRot, -40, 40) * Mth.DEG_TO_RAD;
        this.head.xRot += 0.4f * sting;
        for (int i = 0; i < this.belly.length; i++) this.belly[i].xRot += -0.42f * sting + Mth.sin(t * 0.18f - i * 0.5f) * 0.03f - (s.hunting ? 0.08f : 0.0f);
        for (int d = 0; d < 2; d++) {
            int sd = d == 0 ? -1 : 1;
            this.wingF[d].zRot -= sd * (0.3f + 0.75f * buzz);
            this.wingB[d].zRot -= sd * (0.25f + 0.65f * Mth.sin(t * 2.7f - 0.5f));
            this.ant[d].xRot += Mth.sin(t * 0.21f + d * 1.7f) * 0.12f;
            for (int i = 0; i < 3; i++) {
                this.legs[i][d].zRot += sd * (0.12f + 0.06f * Mth.sin(t * 0.2f + i + d));
                this.legs[i][d].yRot -= sd * (0.25f * move - 0.4f * sting);
            }
        }
    }
}
