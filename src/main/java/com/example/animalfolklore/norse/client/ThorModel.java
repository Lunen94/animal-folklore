package com.example.animalfolklore.norse.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.geo.Human;
import com.example.animalfolklore.client.geo.Parts;
import com.example.animalfolklore.client.geo.ThorGeo;
import com.example.animalfolklore.kelite.client.EliteRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/** 토르: 붉은 수염의 천둥신. s.flag 면 갑옷(plate_*)을 입는다. 모양은 tools/boss3d 에서 만든다. */
public class ThorModel extends EntityModel<EliteRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("thor_boss"), "main");
    private static final String[] PLATES = {"plate_sh_right", "plate_sh_left", "plate_fa_right", "plate_fa_left", "plate_sn_right", "plate_sn_left", "plate_ch"};
    private final Human h;
    private final ModelPart[] plates = new ModelPart[PLATES.length];
    private final ModelPart hammer, beard, hair, braidR, braidL, kilt;

    public ThorModel(ModelPart root) {
        super(root);
        this.h = new Human(root, ThorGeo.PATHS, null);
        for (int i = 0; i < PLATES.length; i++) this.plates[i] = p(PLATES[i]);
        this.hammer = p("hammer");
        this.beard = p("beard0");
        this.hair = p("hairb");
        this.braidR = p("braid_r");
        this.braidL = p("braid_l");
        this.kilt = p("kilt");
    }

    private ModelPart p(String name) {
        return Parts.find(this.root(), ThorGeo.PATHS, name);
    }

    public static LayerDefinition createBodyLayer() {
        return ThorGeo.layer();
    }

    @Override
    public void setupAnim(EliteRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks;
        for (ModelPart m : this.plates) m.visible = s.flag;
        Human h = this.h;
        h.reset(t);
        h.look(s.yRot, s.xRot);
        h.r[3] -= 0.35f;
        if (s.airborne && s.pose.kind() == 0 && s.hunting) {   // 하늘에서: 망치를 치켜들고 떠 있다
            Human.set(h.r, -2.7f, 0.2f, 0, -0.3f);
            Human.set(h.l, -0.5f, 0.6f, 0, -0.5f);
            h.capeLift += 1.0f;
            h.lift[0] = 1.0f;
            h.lift[1] = 2.6f;
        } else {
            h.walk(s.walkAnimationPos, s.walkAnimationSpeed, 3.4f, 0.8f);
        }
        h.pose(s.pose, t, true);
        h.attack(s.attackTime, s.left);
        h.apply(t);
        this.hammer.xRot += -0.55f * s.pose.k() + 0.3f * s.pose.hit();
        Human.sway(this.beard, t, 0.0f, 0.03f, -h.headX * 0.5f);
        Human.sway(this.hair, t, 1.0f, 0.04f, 0.12f * h.capeLift - Math.min(0.0f, h.headX) * 0.5f);
        Human.sway(this.braidR, t, 2.0f, 0.06f, -h.headX * 0.6f);
        Human.sway(this.braidL, t, 3.0f, 0.06f, -h.headX * 0.6f);
        this.kilt.xRot += 0.06f * Mth.sin(s.walkAnimationPos * 0.55f) * Math.min(1.0f, s.walkAnimationSpeed);
    }
}
