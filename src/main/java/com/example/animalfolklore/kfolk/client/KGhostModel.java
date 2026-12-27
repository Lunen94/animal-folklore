package com.example.animalfolklore.kfolk.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.geo.AgwiGeo;
import com.example.animalfolklore.client.geo.Drape;
import com.example.animalfolklore.client.geo.GaekgwiGeo;
import com.example.animalfolklore.client.geo.Human;
import com.example.animalfolklore.client.geo.MongdalGhostGeo;
import com.example.animalfolklore.client.geo.Parts;
import com.example.animalfolklore.client.geo.SonGaksiGeo;
import java.util.function.Supplier;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/**
 * 사람꼴 귀신 넷 (2026-12-27 새 모델): 손각시(피 흘리는 입, 풀어 헤친 긴 머리와 붉은 댕기, 발 없이 떠다님) · 몽달귀신(눈물 자국, 총각 댕기머리, 가슴에 맺힌 혼불)
 * · 객귀(삿갓과 누더기, 봇짐·바가지·지팡이) · 아귀(바늘 같은 목, 불빛이 비치는 부푼 배, 입에서 새는 불). 모양은 tools/boss3d/early4.py.
 */
public class KGhostModel extends EntityModel<KfolkRenderState> {
    public enum Kind {
        SON_GAKSI("son_gaksi", SonGaksiGeo.PATHS, SonGaksiGeo::layer, 0.93f), MONGDAL("mongdal_ghost", MongdalGhostGeo.PATHS, MongdalGhostGeo::layer, 0.97f),
        GAEKGWI("gaekgwi", GaekgwiGeo.PATHS, GaekgwiGeo::layer, 0.9f), AGWI("agwi", AgwiGeo.PATHS, AgwiGeo::layer, 0.95f);

        public final String id;
        public final ModelLayerLocation at;
        public final Supplier<LayerDefinition> layer;
        /** 렌더러가 곱하는 크기. */
        public final float scale;
        private final String paths;

        Kind(String id, String paths, Supplier<LayerDefinition> layer, float scale) {
            this.id = id;
            this.paths = paths;
            this.layer = layer;
            this.scale = scale;
            this.at = new ModelLayerLocation(AnimalFolklore.id(id), "main");
        }
    }

    private final Kind kind;
    private final Human h;
    private final Drape drape;
    private final ModelPart jaw, belly, fire, soul, gourd, pack;

    public KGhostModel(ModelPart root, Kind kind) {
        super(root);
        this.kind = kind;
        this.h = new Human(root, kind.paths, kind == Kind.GAEKGWI ? "staff" : null);
        this.drape = new Drape(root, kind.paths);
        this.jaw = opt("jaw");
        this.belly = opt("belly");
        this.fire = opt("fire0");
        this.soul = opt("soul");
        this.gourd = opt("gourd");
        this.pack = opt("pack");
    }

    private ModelPart opt(String name) {
        return Parts.has(this.kind.paths, name) ? Parts.find(this.root(), this.kind.paths, name) : null;
    }

    @Override
    public void setupAnim(KfolkRenderState s) {
        super.setupAnim(s);
        Human h = this.h;
        float t = s.ageInTicks, breath = Mth.sin(t * 0.06f), speed = Math.min(1.0f, s.walkAnimationSpeed * 1.3f), step = s.walkAnimationPos;
        float a = s.attackTime, up = a <= 0.0f ? 0.0f : a < 0.35f ? a / 0.35f : Math.max(0.0f, 1.0f - (a - 0.35f) / 0.2f), hit = a < 0.35f ? 0.0f : Mth.sin((a - 0.35f) / 0.65f * Mth.PI), k = Math.min(1.0f, up + hit);
        boolean son = this.kind == Kind.SON_GAKSI, agwi = this.kind == Kind.AGWI, traveler = this.kind == Kind.GAEKGWI;
        float hunt = s.hunting ? 1.0f : 0.0f;
        h.reset(t);
        h.look(s.yRot, s.xRot);
        switch (this.kind) {
            case SON_GAKSI -> {                        // 발 없이 떠서, 팔을 앞으로 내밀고 흘러온다
                this.root().y += Mth.sin(t * 0.08f) * 1.2f - 2.0f;
                h.lean += 0.1f + 0.14f * speed;
                h.head.zRot += 0.1f * Mth.sin(t * 0.05f);
                Human.set(h.r, -0.15f + 0.05f * breath - hunt * 1.2f, 0.08f, 0.0f, -0.15f);
                Human.set(h.l, -0.1f - 0.05f * breath - hunt * 1.1f, 0.08f, 0.0f, -0.2f);
                h.tz[0] = h.tz[1] = 0.6f + 0.8f * speed;
            }
            case MONGDAL -> {                          // 어깨를 늘어뜨리고 터덜터덜
                h.lean += 0.16f;
                h.headX += 0.12f;
                Human.set(h.r, 0.04f - hunt * 1.35f, 0.1f, 0.0f, -0.15f);
                Human.set(h.l, 0.04f - hunt * 1.2f, 0.1f, 0.0f, -0.2f);
                h.walk(step, s.walkAnimationSpeed, 2.6f, s.hunting ? 0.0f : 0.8f);
            }
            case GAEKGWI -> {                          // 지팡이를 짚고 절뚝거린다
                h.lean += 0.26f;
                h.headX -= 0.05f;
                Human.set(h.r, -0.75f, 0.12f, 0.0f, -0.55f);
                Human.set(h.l, -0.15f, 0.14f, 0.0f, -0.4f);
                h.walk(step, s.walkAnimationSpeed, 2.6f, 0.25f);
                h.roll += 0.07f * speed * Mth.sin(step * 0.55f);
                h.poleTilt = 0.08f;
            }
            case AGWI -> {                             // 부푼 배를 내밀고 두 손으로 먹을 것을 더듬는다
                h.dy += 0.5f;
                h.lean -= 0.04f;
                h.headX -= 0.05f;
                h.side[0] = 0.08f;
                h.side[1] = -0.08f;
                Human.set(h.r, -0.45f - 0.8f * hunt + 0.12f * Mth.sin(t * 0.11f), 0.32f, 0.0f, -0.5f);
                Human.set(h.l, -0.45f - 0.7f * hunt - 0.12f * Mth.sin(t * 0.11f), 0.32f, 0.0f, -0.5f);
                h.walk(step, s.walkAnimationSpeed, 2.4f, 0.4f);
                h.roll += 0.08f * speed * Mth.sin(step * 0.55f);   // 뒤뚱뒤뚱
            }
        }
        if (a > 0.0f) {
            Human.set(h.r, Mth.lerp(k, h.r[0], -2.5f * up - 1.2f * hit), Mth.lerp(k, h.r[1], 0.5f * up - 0.25f * hit), 0.0f, Mth.lerp(k, h.r[3], -0.6f * up - 0.1f * hit));
            if (!traveler) Human.set(h.l, Mth.lerp(k, h.l[0], -2.1f * up - 1.3f * hit), Mth.lerp(k, h.l[1], 0.4f * up - 0.2f * hit), 0.0f, Mth.lerp(k, h.l[3], -0.6f * up - 0.1f * hit));
            h.lean += -0.14f * up + 0.28f * hit;
            h.headX -= 0.12f * hit;
            h.poleTilt += 0.2f * up + 1.5f * hit;      // 객귀: 지팡이로 내려친다
        }
        if (s.wedding) {                               // 혼례: 두 손을 모으고 고개를 숙인다
            Human.set(h.r, -0.8f, -0.1f, -0.45f, -0.75f);
            Human.set(h.l, -0.8f, -0.1f, -0.45f, -0.75f);
            h.headX = 0.32f;
            h.headY = 0.0f;
            h.lean = 0.06f;
        }
        h.apply(t);
        this.drape.apply(h, t, speed, son ? 0.6f : 0.0f, step * 0.55f);
        if (agwi) {
            float gulp = 1.0f + 0.025f * Mth.sin(t * 0.09f) + 0.04f * k;
            this.belly.xScale = this.belly.zScale = gulp;
            this.jaw.xRot += 0.08f * Mth.sin(t * 0.13f) + 0.2f * hunt + 0.4f * k;
            this.fire.yScale = 0.8f + 0.2f * Mth.sin(t * 0.7f) + 0.5f * hunt;
            this.fire.xRot -= this.jaw.xRot;
        }
        if (this.soul != null) {                       // 가슴 앞 혼불이 가물거린다
            this.soul.y += 0.6f * Mth.sin(t * 0.1f);
            this.soul.xRot -= h.lean;
            this.soul.yScale = 1.0f + 0.14f * Mth.sin(t * 0.6f);
            this.soul.xScale = this.soul.zScale = 1.0f - 0.08f * Mth.sin(t * 0.6f);
        }
        if (traveler) {
            float bob = speed * Mth.sin(step * 1.1f);
            this.gourd.zRot += 0.12f * bob;
            this.gourd.xRot += 0.1f * bob;
            this.pack.zRot += 0.05f * bob;
        }
    }
}
