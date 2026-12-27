package com.example.animalfolklore.ghoul.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.geo.Beast;
import com.example.animalfolklore.client.geo.Human;
import com.example.animalfolklore.client.geo.Parts;
import com.example.animalfolklore.client.geo.GhoulGeo;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 구울 (2026-12-27 새 모델): 한 모델에 두 모습. hyena = 둔갑한 점박이 하이에나, ghoul = 정체(등이 굽고 등뼈 가시가 솟은 식시귀. 천 감은 긴 팔로 땅을 짚고, 벌어진 턱에서 혀가 늘어진다). 엎어질 때는 묶음째 옆으로 눕힌다. 모양은 tools/boss3d/early2.py. */
public class GhoulModel extends EntityModel<GhoulRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("ghoul"), "main");
    private final Human h;
    private final Beast b;
    private final ModelPart hyena, ghoul, jaw, tongue0, tongue1, lockR, lockL, ragR, ragL, loinF, loinB, earR, earL;
    private final ModelPart[] hair;

    public GhoulModel(ModelPart root) {
        super(root);
        this.h = new Human(root, GhoulGeo.PATHS, null);
        this.hyena = p("hyena");
        this.ghoul = p("ghoul");
        this.jaw = p("jaw");
        this.tongue0 = p("tongue0");
        this.tongue1 = p("tongue1");
        this.lockR = p("lock_r");
        this.lockL = p("lock_l");
        this.ragR = p("rag_r");
        this.ragL = p("rag_l");
        this.loinF = p("loinf");
        this.loinB = p("loinb");
        this.earR = p("h_ear_r");
        this.earL = p("h_ear_l");
        this.b = new Beast(root, GhoulGeo.PATHS, GhoulGeo.RIG, "h_", this.hyena);
        this.hair = Parts.chain(root, GhoulGeo.PATHS, "hairb");
    }

    private ModelPart p(String name) {
        return Parts.find(this.root(), GhoulGeo.PATHS, name);
    }

    public static LayerDefinition createBodyLayer() {
        return GhoulGeo.layer();
    }

    @Override
    public void setupAnim(GhoulRenderState s) {
        super.setupAnim(s);
        this.hyena.visible = !s.revealed;
        this.ghoul.visible = s.revealed;
        if (s.revealed) this.unmasked(s);
        else this.disguised(s);
        if (s.down) {                                  // 엎어짐: 묶음째 옆으로 눕힌다
            ModelPart g = s.revealed ? this.ghoul : this.hyena;
            g.zRot = Mth.HALF_PI;
            g.x = s.revealed ? 13.0f : 12.0f;
            g.y = s.revealed ? 17.0f : 20.3f;
        }
    }

    private void disguised(GhoulRenderState s) {
        Beast b = this.b;
        float t = s.ageInTicks;
        b.reset();
        b.idle(t);
        b.wagSpeed = 0.2f;
        b.wag = 0.18f;
        if (s.down) {
            b.leap(1.0f, 4.0f, 3.0f);
            b.open += 0.25f;
        } else {
            b.look(s.yRot, s.xRot);
            b.gait(s.walkAnimationPos, s.walkAnimationSpeed, 3.6f, 2.4f);
            b.neckX += 0.12f;
            if (s.eating) {                            // 고개를 박고 뜯는다
                b.pitch += 0.12f;
                b.dy += 0.8f;
                b.neckX += 0.85f;
                b.headX += 0.2f + 0.14f * Mth.sin(t * 0.8f);
                b.headZ += 0.12f * Mth.sin(t * 0.4f);
                b.open += 0.2f + 0.2f * Mth.sin(t * 0.8f);
            }
            b.bite(s.attackTime);
        }
        b.apply(t);
        float twitch = Mth.sin(t * 0.05f) > 0.96f ? Mth.sin(t * 1.6f) * 0.2f : 0.0f;
        this.earR.zRot += twitch;
        this.earL.zRot -= twitch * 0.6f;
    }

    private void unmasked(GhoulRenderState s) {
        Human h = this.h;
        float t = s.ageInTicks, breath = Mth.sin(t * 0.09f), speed = Math.min(1.0f, s.walkAnimationSpeed * 1.3f), pos = s.walkAnimationPos * 0.55f;
        float a = s.attackTime, up = a <= 0.0f ? 0.0f : a < 0.35f ? a / 0.35f : Math.max(0.0f, 1.0f - (a - 0.35f) / 0.2f), hit = a < 0.35f ? 0.0f : Mth.sin((a - 0.35f) / 0.65f * Mth.PI);
        h.reset(t);
        h.look(s.yRot * 0.8f, s.xRot * 0.7f);
        h.dy += 1.2f;                                  // 무릎을 굽히고 몸을 푹 숙인다
        h.lean += 1.02f + 0.03f * breath;
        h.side[0] = 0.14f;
        h.side[1] = -0.14f;
        Human.set(h.r, -1.35f, 0.14f, 0.0f, -0.12f);   // 긴 팔로 땅을 짚는다
        Human.set(h.l, -1.15f, 0.14f, 0.0f, -0.12f);
        h.walk(s.walkAnimationPos, s.walkAnimationSpeed, 3.0f, 0.0f);
        h.r[0] += 0.42f * speed * Mth.cos(pos);        // 손짚고 걷기: 반대쪽 발과 함께 나간다
        h.l[0] -= 0.42f * speed * Mth.cos(pos);
        h.r[3] -= 0.5f * speed * Math.max(0.0f, Mth.sin(pos));
        h.l[3] = -0.12f - 0.5f * speed * Math.max(0.0f, -Mth.sin(pos));
        if (a > 0.0f) {                                // 몸을 일으키며 오른팔을 크게 휘두른다
            h.lean -= 0.4f * up + 0.15f * hit;
            h.headX -= 0.1f * hit;
            float k = Math.min(1.0f, up + hit);
            Human.set(h.r, Mth.lerp(k, h.r[0], -2.9f * up - 1.9f * hit), Mth.lerp(k, h.r[1], 0.7f * up - 0.35f * hit), 0.0f, Mth.lerp(k, h.r[3], -0.6f * up - 0.1f * hit));
            h.l[0] -= 0.5f * hit;
            h.twist += 0.35f * up - 0.45f * hit;
            h.headY -= 0.35f * up - 0.45f * hit;
        }
        if (s.eating) {                                // 웅크려 두 손으로 뜯는다
            float c = Mth.sin(t * 0.9f);
            h.dy += 1.6f;
            h.lean += 0.12f;
            h.headX += 0.3f + 0.1f * c;
            Human.set(h.r, -1.35f + 0.15f * c, 0.0f, 0.0f, -1.2f);
            Human.set(h.l, -1.35f - 0.15f * c, 0.0f, 0.0f, -1.2f);
        }
        if (s.down) {
            h.lean -= 0.35f;
            Human.set(h.r, -0.9f, 0.1f, 0.0f, -0.6f);
            Human.set(h.l, -0.6f, 0.05f, 0.0f, -0.5f);
        }
        h.apply(t);
        this.jaw.xRot += 0.06f * breath + 0.45f * hit + (s.eating ? 0.2f * Mth.sin(t * 0.9f) : 0.0f);
        this.tongue0.zRot += 0.12f * Mth.sin(t * 0.15f);
        this.tongue1.zRot += 0.2f * Mth.sin(t * 0.15f - 0.8f);
        this.tongue1.xRot += 0.1f * breath;
        float bob = speed * Mth.sin(pos * 2.0f);
        Human.sway(this.lockR, t, 0.0f, 0.03f, 0.08f * bob - 0.15f * hit);
        Human.sway(this.lockL, t, 1.3f, 0.03f, 0.08f * bob - 0.15f * hit);
        for (int i = 0; i < this.hair.length; i++) Human.sway(this.hair[i], t, -i * 0.9f, 0.03f, 0.08f * bob);
        Human.sway(this.ragR, t, 0.5f, 0.07f, 0.1f * bob);
        Human.sway(this.ragL, t, 1.9f, 0.07f, 0.1f * bob);
        this.loinF.xRot -= 0.25f * speed * Math.abs(Mth.cos(pos)) + 0.35f;
        Human.sway(this.loinB, t, 0.7f, 0.03f, 0.15f * speed);
    }
}
