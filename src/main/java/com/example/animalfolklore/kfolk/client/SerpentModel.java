package com.example.animalfolklore.kfolk.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.geo.Crawl;
import com.example.animalfolklore.client.geo.GiantSerpentGeo;
import com.example.animalfolklore.client.geo.Parts;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 거대 구렁이: 마름모 무늬 비늘, 배 비늘. 목을 세우고 혀를 날름거리다 입을 벌려 내지른다. 모양은 tools/boss3d/vermin.py. */
public class SerpentModel extends EntityModel<KfolkRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("giant_serpent"), "main");
    private final ModelPart head, jaw, tongue;
    private final ModelPart[] back, front;

    public SerpentModel(ModelPart root) {
        super(root);
        this.head = p("head");
        this.jaw = p("jaw");
        this.tongue = p("tongue");
        this.back = chain("bk");
        this.front = chain("fr");
    }

    private ModelPart p(String name) {
        return Parts.find(this.root(), GiantSerpentGeo.PATHS, name);
    }

    private ModelPart[] pair(String name) {
        return Crawl.pair(this.root(), GiantSerpentGeo.PATHS, name);
    }

    private ModelPart[] chain(String name) {
        return Parts.chain(this.root(), GiantSerpentGeo.PATHS, name);
    }

    public static LayerDefinition createBodyLayer() {
        return GiantSerpentGeo.layer();
    }

    @Override
    public void setupAnim(KfolkRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks, move = Crawl.move(s.walkAnimationSpeed), pos = s.walkAnimationPos;
        float lunge = Math.max(-0.15f, Crawl.lunge(s.attackTime)), rear = s.hunting ? 1.0f : 0.0f;
        for (int i = 0; i < this.back.length; i++) {      // 기는 동안 굽이가 뒤로 흘러간다
            float wave = Mth.sin(t * 0.32f - i * 1.05f);
            this.back[i].yRot = this.back[i].yRot * (1.0f - 0.55f * move) + wave * (0.05f + 0.36f * move);
        }
        for (int i = 0; i < this.front.length; i++) {
            this.front[i].yRot += Mth.sin(t * 0.1f + i * 0.7f) * 0.05f + Mth.sin(t * 0.32f + i) * 0.14f * move;
            float lift = new float[]{-0.12f, -0.18f, 0.12f, 0.2f}[i];
            this.front[i].xRot += lift * rear + new float[]{0.2f, 0.38f, -0.18f, -0.4f}[i] * lunge;
        }
        this.head.yRot += Mth.clamp(s.yRot, -45, 45) * Mth.DEG_TO_RAD;
        this.head.xRot += Mth.clamp(s.xRot, -30, 30) * Mth.DEG_TO_RAD * 0.7f - 0.25f * Math.max(0, lunge);
        this.jaw.xRot += 0.85f * Math.max(0.0f, lunge) + (s.hunting ? 0.12f : 0.0f);
        boolean out = (t % 46) < 9 || s.hunting && (t % 18) < 6;
        this.tongue.visible = out;
        this.tongue.xRot += Mth.sin(t * 1.9f) * 0.18f;
    }
}
