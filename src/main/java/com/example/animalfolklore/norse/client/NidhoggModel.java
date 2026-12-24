package com.example.animalfolklore.norse.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.kfolk.client.KfolkRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

/**
 * 니드호그 (모양: tools/boss3d/nid.py): 세계수의 뿌리를 갉는 검은 용. 늘 떠 있어 날개를 크게 치고(위팔 → 아래팔 → 손끝이 한 박자씩 늦게) 다리는 늘어뜨린다.
 * 비늘 틈의 독과 눈이 빛난다. 좌표: Y=24 지면, 앞 -Z.
 */
public class NidhoggModel extends EntityModel<KfolkRenderState> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(AnimalFolklore.id("nidhogg"), "main");
    private static final int NECK = 5, TAIL = 8;
    private final ModelPart body, head, jaw, rWing, rTip, rEnd, lWing, lTip, lEnd;
    private final ModelPart[] neck = new ModelPart[NECK], tail = new ModelPart[TAIL], legs = new ModelPart[4], shins = new ModelPart[4];

    public NidhoggModel(ModelPart root) {
        super(root);
        this.body = p("body");
        this.head = p("head");
        this.jaw = p("jaw");
        this.rWing = p("r_wing");
        this.rTip = p("r_tip");
        this.rEnd = p("r_end");
        this.lWing = p("l_wing");
        this.lTip = p("l_tip");
        this.lEnd = p("l_end");
        for (int i = 0; i < NECK; i++) this.neck[i] = p("neck" + i);
        for (int i = 0; i < TAIL; i++) this.tail[i] = p("tail" + i);
        String[] l = {"r_arm", "l_arm", "r_leg", "l_leg"};
        for (int i = 0; i < 4; i++) {
            this.legs[i] = p(l[i]);
            this.shins[i] = p(l[i] + "1");
        }
    }

    private ModelPart p(String name) {
        return NorseBossGeo.find(this.root(), NorseBossGeo.NIDHOGG_PATHS, name);
    }

    public static LayerDefinition createBodyLayer() {
        return NorseBossGeo.nidhogg();
    }

    @Override
    public void setupAnim(KfolkRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks, flap = Mth.sin(t * 0.13f);
        float up = -0.28f - flap * 0.5f, tip = 0.38f - Mth.sin(t * 0.13f - 0.8f) * 0.4f, end = 0.27f - Mth.sin(t * 0.13f - 1.5f) * 0.35f;
        this.rWing.zRot = -up;
        this.lWing.zRot = up;
        this.rWing.yRot = 0.1f;
        this.lWing.yRot = -0.1f;
        this.rTip.zRot = -tip;
        this.lTip.zRot = tip;
        this.rTip.yRot = -0.18f;
        this.lTip.yRot = 0.18f;
        this.rEnd.zRot = -end;
        this.lEnd.zRot = end;
        this.rEnd.yRot = -0.3f;
        this.lEnd.yRot = 0.3f;
        this.body.y += -flap * 1.4f;                     // 날갯짓에 몸이 오르내림
        // 목과 머리: 바라보는 쪽으로, 숨 쉬듯 흔들림
        float yaw = Mth.clamp(s.yRot, -60.0f, 60.0f) * Mth.DEG_TO_RAD;
        for (int i = 0; i < NECK; i++) {
            this.neck[i].yRot += yaw * 0.16f + Mth.sin(t * 0.06f - i * 0.5f) * 0.03f;
            this.neck[i].xRot += Mth.sin(t * 0.07f - i * 0.4f) * 0.02f;
        }
        this.head.yRot += yaw * 0.2f;
        this.head.xRot += s.xRot * Mth.DEG_TO_RAD * 0.5f + Mth.sin(t * 0.07f) * 0.04f;
        this.jaw.xRot += Mth.sin(s.attackTime * Mth.PI) * 0.7f + (s.hunting ? 0.25f : 0.05f) + 0.03f * Mth.sin(t * 0.1f);
        for (int i = 0; i < 4; i++) {                    // 늘어뜨린 다리
            this.legs[i].xRot += 0.18f + Mth.sin(t * 0.09f + i * 1.1f) * 0.05f;
            this.shins[i].xRot += Mth.sin(t * 0.09f + i * 1.1f - 0.6f) * 0.06f;
        }
        for (int i = 0; i < TAIL; i++) {
            this.tail[i].yRot += Mth.sin(t * 0.09f - i * 0.55f) * 0.12f;
            this.tail[i].xRot += Mth.sin(t * 0.13f - i * 0.4f) * 0.03f;
        }
    }
}
