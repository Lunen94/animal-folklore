package com.example.animalfolklore.norse.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.geo.Beast;
import com.example.animalfolklore.client.geo.BossPose;
import com.example.animalfolklore.client.geo.FenrirGeo;
import com.example.animalfolklore.client.geo.Parts;
import com.example.animalfolklore.kelite.client.EliteRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 펜리르: 끊어진 사슬을 두른 거대한 늑대. 모양은 tools/boss3d 에서 만든다. */
public class FenrirModel extends EntityModel<EliteRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("fenrir"), "main");
    private final Beast b;
    private final ModelPart[] chain, cuff = new ModelPart[4];

    public FenrirModel(ModelPart root) {
        super(root);
        this.b = new Beast(root, FenrirGeo.PATHS, FenrirGeo.RIG, "", root);
        this.chain = Parts.chain(root, FenrirGeo.PATHS, "chain");
        String[] c = {"cuff0", "cuffb0", "cuff1", "cuffb1"};
        for (int i = 0; i < 4; i++) this.cuff[i] = Parts.find(root, FenrirGeo.PATHS, c[i]);
    }

    public static LayerDefinition createBodyLayer() {
        return FenrirGeo.layer();
    }

    @Override
    public void setupAnim(EliteRenderState s) {
        super.setupAnim(s);
        Beast b = this.b;
        float t = s.ageInTicks;
        b.reset();
        b.idle(t);
        b.look(s.yRot, s.xRot);
        BossPose p = s.pose;
        if (s.sitting) {
            b.sit(1.0f, 3.2f);
        } else if (s.airborne && p.kind() == 0 && s.hunting) {   // 덮치는 중
            b.leap(1.0f, 8.0f, 8.5f);
            b.open += 0.9f;
            b.pitch -= 0.1f;
        } else {
            b.gait(s.walkAnimationPos, s.walkAnimationSpeed, 4.0f, 3.0f);
            if (s.hunting) {                          // 사냥: 고개를 어깨 아래로 낮추고 으르렁댄다
                b.neckX += 0.28f;
                b.headX -= 0.12f;
                b.dy += 0.5f;
                b.open += 0.18f + Mth.sin(t * 0.9f) * 0.03f;
                b.tailX += 0.3f;
            }
            b.pose(p, t);
            b.bite(s.attackTime);
        }
        // 끊어진 사슬은 한 박자 늦게 흔들린다
        float sway = 0.12f + 0.35f * Math.min(1.0f, s.walkAnimationSpeed);
        for (int i = 0; i < this.chain.length; i++) {
            this.chain[i].zRot += Mth.sin(t * 0.13f - i * 0.7f) * sway * 0.5f;
            this.chain[i].xRot += Mth.sin(t * 0.17f - i * 0.6f) * sway * 0.6f - (i == 0 ? b.neckX : 0.0f);
        }
        for (int i = 0; i < 4; i++) this.cuff[i].xRot += Mth.sin(t * 0.2f - i) * sway;
        b.apply(t);
    }
}
