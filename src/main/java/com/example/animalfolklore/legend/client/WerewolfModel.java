package com.example.animalfolklore.legend.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.geo.Human;
import com.example.animalfolklore.client.geo.Parts;
import com.example.animalfolklore.client.geo.WerewolfGeo;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 늑대인간 (2026-12-27 새 모델): 찢어진 바지와 셔츠 조각을 걸친 거대한 두 발 늑대. 곤두선 갈기, 긴 주둥이와 혀, 발끝으로 선 짐승 다리. 렌더러가 1.25배로 키운다. 모양은 tools/boss3d/early4.py. */
public class WerewolfModel extends EntityModel<LegendRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("werewolf"), "main");
    private final Human h;
    private final ModelPart jaw, tongue, earR, earL, mane, shirt;
    private final ModelPart[] tail;

    public WerewolfModel(ModelPart root) {
        super(root);
        this.h = new Human(root, WerewolfGeo.PATHS, null);
        this.jaw = p("jaw");
        this.tongue = p("tongue");
        this.earR = p("ear_r");
        this.earL = p("ear_l");
        this.mane = p("mane");
        this.shirt = p("shirt");
        this.tail = Parts.chain(root, WerewolfGeo.PATHS, "tail");
    }

    private ModelPart p(String name) {
        return Parts.find(this.root(), WerewolfGeo.PATHS, name);
    }

    public static LayerDefinition createBodyLayer() {
        return WerewolfGeo.layer();
    }

    @Override
    public void setupAnim(LegendRenderState s) {
        super.setupAnim(s);
        Human h = this.h;
        float t = s.ageInTicks, breath = Mth.sin(t * 0.06f), speed = Math.min(1.0f, s.walkAnimationSpeed * 1.3f), step = s.walkAnimationPos;
        float a = s.attackTime, up = a <= 0.0f ? 0.0f : a < 0.35f ? a / 0.35f : Math.max(0.0f, 1.0f - (a - 0.35f) / 0.2f), hit = a < 0.35f ? 0.0f : Mth.sin((a - 0.35f) / 0.65f * Mth.PI), k = Math.min(1.0f, up + hit);
        float hunt = s.hunting ? 1.0f : 0.0f, pant = Mth.sin(t * (0.12f + 0.2f * hunt));
        h.reset(t);
        h.look(s.yRot, s.xRot);
        h.dy += 0.9f + 0.7f * hunt;                    // 무릎을 굽힌 채 앞으로 숙인다
        h.lean += 0.42f + 0.22f * hunt + 0.015f * pant;
        h.side[0] = 0.1f;
        h.side[1] = -0.1f;
        for (int i = 0; i < 2; i++) h.tz[i] += 1.2f;
        Human.set(h.r, -0.75f - 0.25f * hunt, 0.3f, 0.0f, -0.6f + 0.03f * pant);
        Human.set(h.l, -0.6f - 0.25f * hunt, 0.3f, 0.0f, -0.65f + 0.03f * pant);
        h.walk(step * 0.9f, s.walkAnimationSpeed, 4.0f, 0.9f);
        if (a > 0.0f) {                                // 두 앞발로 번갈아 할퀸다
            Human.set(h.r, Mth.lerp(k, h.r[0], -2.8f * up - 1.25f * hit), Mth.lerp(k, h.r[1], 0.9f * up - 0.4f * hit), 0.0f, Mth.lerp(k, h.r[3], -0.9f * up - 0.15f * hit));
            Human.set(h.l, Mth.lerp(k, h.l[0], -1.3f * up - 1.9f * hit), Mth.lerp(k, h.l[1], 0.6f * up + 0.4f * hit), 0.0f, Mth.lerp(k, h.l[3], -1.2f));
            h.lean += -0.3f * up + 0.25f * hit;
            h.headX -= 0.25f * hit;
            h.twist += 0.4f * up - 0.45f * hit;
            h.headY -= 0.4f * up - 0.45f * hit;
        }
        h.apply(t);
        this.jaw.xRot += 0.08f + 0.04f * pant + 0.28f * hunt + 0.4f * k;
        this.tongue.xRot += 0.08f * pant + 0.1f * hunt;
        this.mane.xRot += 0.02f * pant - 0.12f * hunt;
        this.shirt.xRot += 0.03f * breath;
        float twitch = Mth.sin(t * 0.05f) > 0.95f ? Mth.sin(t * 1.6f) * 0.2f : 0.0f;
        this.earR.zRot += twitch;
        this.earL.zRot -= twitch * 0.6f;
        this.earR.xRot -= 0.3f * hunt;
        this.earL.xRot -= 0.3f * hunt;
        for (int i = 0; i < this.tail.length; i++) {
            this.tail[i].yRot += (0.1f + 0.05f * i) * Mth.sin(t * (0.09f + 0.06f * hunt) - i * 0.7f);
            this.tail[i].xRot += i == 0 ? 0.35f * speed + 0.25f * hunt : 0.05f * speed;
        }
    }
}
