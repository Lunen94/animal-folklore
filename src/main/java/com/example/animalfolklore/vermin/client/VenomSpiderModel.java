package com.example.animalfolklore.vermin.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.geo.Crawl;
import com.example.animalfolklore.client.geo.GiantVenomSpiderGeo;
import com.example.animalfolklore.client.geo.Parts;
import com.example.animalfolklore.kfolk.client.KfolkRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 거대 독거미: 털북숭이 몸, 초록으로 빛나는 여덟 눈과 배 무늬, 독이 맺힌 송곳니. 노릴 때 앞다리를 쳐든다. 모양은 tools/boss3d/vermin.py. */
public class VenomSpiderModel extends EntityModel<KfolkRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("giant_venom_spider"), "main");
    private final ModelPart body, abdomen, head;
    private final ModelPart[] chel, fangs, palp;
    private final ModelPart[][] legs = new ModelPart[4][];

    public VenomSpiderModel(ModelPart root) {
        super(root);
        this.body = p("body");
        this.abdomen = p("abdomen");
        this.head = p("head");
        this.chel = pair("chel_");
        this.fangs = pair("venomf_");
        this.palp = pair("palp_");
        for (int i = 0; i < 4; i++) this.legs[i] = pair("lg" + i + "_");
    }

    private ModelPart p(String name) {
        return Parts.find(this.root(), GiantVenomSpiderGeo.PATHS, name);
    }

    private ModelPart[] pair(String name) {
        return Crawl.pair(this.root(), GiantVenomSpiderGeo.PATHS, name);
    }

    private ModelPart[] chain(String name) {
        return Parts.chain(this.root(), GiantVenomSpiderGeo.PATHS, name);
    }

    public static LayerDefinition createBodyLayer() {
        return GiantVenomSpiderGeo.layer();
    }

    @Override
    public void setupAnim(KfolkRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks, move = Crawl.move(s.walkAnimationSpeed), pos = s.walkAnimationPos;
        float bite = Crawl.lunge(s.attackTime), rear = s.hunting ? 1.0f : 0.0f;
        this.body.y += Mth.sin(t * 0.09f) * 0.2f - 0.4f * Math.abs(Mth.sin(pos * 1.2f)) * move;
        this.body.z -= 2.0f * bite;
        this.body.xRot += -0.1f * rear + 0.18f * bite;
        this.abdomen.xRot += Mth.sin(t * 0.08f) * 0.03f + 0.08f * rear;
        this.head.yRot += Mth.clamp(s.yRot, -30, 30) * Mth.DEG_TO_RAD;
        this.head.xRot += Mth.clamp(s.xRot, -25, 25) * Mth.DEG_TO_RAD * 0.6f;
        for (int d = 0; d < 2; d++) {
            int sd = d == 0 ? -1 : 1;
            this.chel[d].xRot -= 0.3f * rear + 0.3f * Math.max(0.0f, bite);
            this.fangs[d].xRot -= 0.5f * rear - 0.7f * Math.max(0.0f, bite);
            this.palp[d].xRot += Mth.sin(t * 0.25f + d * 2.0f) * 0.1f;
            for (int i = 0; i < 4; i++) Crawl.step(this.legs[i][d], sd, pos * 1.25f + (i % 2 == d ? 0.0f : Mth.PI) + i * 0.25f, 0.32f * move, 0.35f * move);
            this.legs[0][d].zRot -= sd * (0.35f * rear + 0.05f * rear * Mth.sin(t * 0.3f + d) - 0.4f * Math.max(0.0f, bite));
        }
    }
}
