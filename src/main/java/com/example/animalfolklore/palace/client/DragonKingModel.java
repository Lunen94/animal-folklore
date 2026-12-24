package com.example.animalfolklore.palace.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.geo.BossPose;
import com.example.animalfolklore.client.geo.DragonKingGeo;
import com.example.animalfolklore.client.geo.Human;
import com.example.animalfolklore.client.geo.Parts;
import com.example.animalfolklore.palace.DragonKingEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 용왕: 용의 머리에 면류관, 붉은 곤룡포, 오른손에 홀, 왼손에 여의주. 모양은 tools/boss3d 에서 만든다. */
public class DragonKingModel extends EntityModel<PalaceRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("dragon_king"), "main");
    private final Human h;
    private final ModelPart jaw, beard, hair, pearl, apron;
    private final ModelPart[] skirt;
    private final ModelPart[][] wisk = new ModelPart[2][];

    public DragonKingModel(ModelPart root) {
        super(root);
        this.h = new Human(root, DragonKingGeo.PATHS, "scepter");
        this.jaw = p("jaw");
        this.beard = p("beard0");
        this.hair = p("hairb");
        this.pearl = p("pearl");
        this.apron = p("apron");
        this.skirt = Parts.chain(root, DragonKingGeo.PATHS, "skirt");
        this.wisk[0] = Parts.chain(root, DragonKingGeo.PATHS, "wiskr");
        this.wisk[1] = Parts.chain(root, DragonKingGeo.PATHS, "wiskl");
    }

    private ModelPart p(String name) {
        return Parts.find(this.root(), DragonKingGeo.PATHS, name);
    }

    public static LayerDefinition createBodyLayer() {
        return DragonKingGeo.layer();
    }

    @Override
    public void setupAnim(PalaceRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks;
        Human h = this.h;
        float age = s.castAge, k = s.cast == 0 ? 0.0f : BossPose.ease(age / 9.0f), open = (s.angry ? 0.18f : 0.04f) + Mth.sin(t * 0.07f) * 0.04f, glow = 0.0f;
        h.reset(t);
        h.look(s.yRot, s.xRot);
        Human.set(h.r, -0.5f, 0.32f, 0, -0.85f);
        Human.set(h.l, -0.45f + 0.04f * Mth.sin(t * 0.06f), 0.28f, 0, -1.1f);   // 여의주를 받쳐 든다
        h.walk(s.walkAnimationPos, s.walkAnimationSpeed, 2.4f, 0.2f);
        if (s.cast == 0) h.pose(s.pose, t, true);
        switch (s.cast) {
            case DragonKingEntity.CAST_WAVE -> {      // 두 팔로 파도를 끌어올려 앞으로 민다
                float up = BossPose.ease(age / 12.0f), o = BossPose.ease((age - 14.0f) / 6.0f);
                Human.set(h.r, Mth.lerp(o, -2.6f * up, -1.4f), 0.3f, 0, -0.4f * (1 - o));
                Human.set(h.l, Mth.lerp(o, -2.6f * up, -1.4f), 0.3f, 0, -0.4f * (1 - o));
                h.lean += -0.2f * up * (1 - o) + 0.25f * o;
                h.poleTilt += 1.2f * o;
                h.capeLift += 0.4f * up + 0.8f * o;
                open += 0.4f * up;
            }
            case DragonKingEntity.CAST_GEYSER -> {
                Human.set(h.r, -2.95f * k, 0.4f, 0, -0.1f);
                Human.set(h.l, -2.95f * k, 0.4f, 0, -0.1f);
                h.dy += 1.0f * k;
                h.headX -= 0.35f * k;
                open += 0.45f * k;
                h.capeLift += 0.9f * k;
            }
            case DragonKingEntity.CAST_WRATH -> {     // 홀을 하늘로 들어 천둥을 부르고 여의주를 내민다
                Human.set(h.r, -3.0f * k, 0.18f, 0, -0.05f);
                Human.set(h.l, -1.45f * k, 0.15f, 0, -0.1f);
                h.twist -= 0.25f * k;
                h.headX -= 0.2f * k;
                h.roll += Mth.sin(t * 2.1f) * 0.012f * k;
                open += 0.65f * k;
                h.capeLift += 1.2f * k;
            }
            case DragonKingEntity.CAST_SUMMON -> {
                Human.set(h.r, -0.7f * k, 0.3f + 1.0f * k, 0, -0.3f);
                Human.set(h.l, -0.7f * k, 0.3f + 1.0f * k, 0, -0.3f);
                h.lean -= 0.12f * k;
                open += 0.35f * k;
                h.capeLift += 0.5f * k;
            }
            default -> { }
        }
        glow = Math.max(k, s.pose.k());
        h.attack(s.attackTime, false);
        h.apply(t);
        this.jaw.xRot += open + 0.4f * Mth.sin(s.attackTime * Mth.PI);
        this.pearl.xScale = this.pearl.yScale = this.pearl.zScale = 1.0f + 0.05f * Mth.sin(t * 0.17f) + 0.5f * glow;
        this.pearl.yRot += t * 0.05f;
        for (int i = 0; i < 2; i++) for (int j = 0; j < this.wisk[i].length; j++) {
            this.wisk[i][j].xRot += Mth.sin(t * 0.1f - j * 0.8f + i) * 0.16f;
            this.wisk[i][j].yRot += Mth.sin(t * 0.08f - j * 0.7f + i * 1.4f) * 0.12f;
        }
        float w = s.walkAnimationPos * 0.55f, sp = Math.min(1.0f, s.walkAnimationSpeed);
        for (int i = 0; i < this.skirt.length; i++) {
            this.skirt[i].zRot += Mth.sin(w - i * 0.7f) * 0.03f * sp;
            this.skirt[i].xRot += Mth.sin(t * 0.05f - i * 0.6f) * 0.008f + 0.03f * sp;
        }
        this.apron.xRot -= 0.08f * sp * Math.abs(Mth.sin(w));
        Human.sway(this.beard, t, 0.0f, 0.05f, -h.headX * 0.6f - open * 0.4f);
        Human.sway(this.hair, t, 1.0f, 0.04f, 0.15f * h.capeLift);
    }
}
