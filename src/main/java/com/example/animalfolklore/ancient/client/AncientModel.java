package com.example.animalfolklore.ancient.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.kelite.client.EliteRenderState;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * 멸종·설화 동물 공용 모델: 상자 표({@link AncientShapes}, tools/ancient_gen.py가 만듦)로 몸을 짓고,
 * 상자 이름으로 움직임을 붙인다 — head(바라보기), leg0~3(네 발 걷기), legL·legR(두 발), tail(흔들기),
 * fluke(꼬리지느러미 위아래), flipper_l·r(앞지느러미), wing_l·r(날갯짓), tentacle*(촉수).
 * 앉으면(길들인 동물) 몸을 낮추고 다리를 접는다.
 */
public class AncientModel extends EntityModel<EliteRenderState> {
    public static ModelLayerLocation layer(String kind) {
        return new ModelLayerLocation(AnimalFolklore.id(kind), "main");
    }

    private final AncientShapes.Shape shape;
    private final Map<String, ModelPart> parts = new HashMap<>();

    public AncientModel(ModelPart root, String kind) {
        super(root);
        this.shape = AncientShapes.get(kind);
        for (AncientShapes.P p : this.shape.parts()) {
            ModelPart parent = p.parent().isEmpty() ? root : this.parts.get(p.parent());
            this.parts.put(p.name(), parent.getChild(p.name()));
        }
    }

    public static LayerDefinition create(String kind) {
        AncientShapes.Shape shape = AncientShapes.get(kind);
        MeshDefinition mesh = new MeshDefinition();
        Map<String, PartDefinition> defs = new HashMap<>();
        for (AncientShapes.P p : shape.parts()) {
            PartDefinition parent = p.parent().isEmpty() ? mesh.getRoot() : defs.get(p.parent());
            defs.put(p.name(), parent.addOrReplaceChild(p.name(),
                    CubeListBuilder.create().texOffs(p.u(), p.v()).mirror(p.mirror()).addBox(p.x(), p.y(), p.z(), p.w(), p.h(), p.d()),
                    PartPose.offsetAndRotation(p.px(), p.py(), p.pz(), p.rx(), p.ry(), p.rz())));
        }
        return LayerDefinition.create(mesh, shape.texW(), shape.texH());
    }

    private ModelPart part(String name) {
        return this.parts.get(name);
    }

    @Override
    public void setupAnim(EliteRenderState s) {
        super.setupAnim(s);
        float t = s.ageInTicks;
        float swing = Mth.cos(s.walkAnimationPos * 0.6662f) * s.walkAnimationSpeed * 1.2f;
        ModelPart head = this.part("head");
        if (head != null) {
            head.yRot += Mth.clamp(s.yRot, -60.0f, 60.0f) * Mth.DEG_TO_RAD;
            head.xRot += s.xRot * Mth.DEG_TO_RAD - Mth.sin(s.attackTime * Mth.PI) * 0.4f;
        }
        for (int i = 0; i < 4; i++) {
            ModelPart leg = this.part("leg" + i);
            if (leg != null) leg.xRot += (i == 0 || i == 3) ? swing : -swing;
        }
        ModelPart l = this.part("legL"), r = this.part("legR");
        if (l != null) l.xRot += swing;
        if (r != null) r.xRot -= swing;
        ModelPart tail = this.part("tail");
        if (tail != null) tail.yRot += Mth.sin(t * 0.12f) * 0.15f + swing * 0.2f;
        ModelPart fluke = this.part("fluke");
        if (fluke != null) fluke.xRot += Mth.sin(t * 0.12f) * 0.25f;
        ModelPart fl = this.part("flipper_l"), fr = this.part("flipper_r");
        if (fl != null) fl.zRot += Mth.sin(t * 0.1f) * 0.2f;
        if (fr != null) fr.zRot -= Mth.sin(t * 0.1f) * 0.2f;
        ModelPart wl = this.part("wing_l"), wr = this.part("wing_r");
        float flap = s.airborne ? Mth.sin(t * 0.9f) * 0.8f : Mth.abs(swing) * 0.3f;
        if (wl != null) wl.zRot -= flap;
        if (wr != null) wr.zRot += flap;
        for (int i = 0; i < 8; i++) {
            ModelPart tc = this.part("tentacle" + i);
            if (tc != null) tc.xRot += Mth.sin(t * 0.2f + i) * 0.15f;
        }
        if (s.sitting) {
            float dy = this.shape.legLen() * 0.6f;
            for (AncientShapes.P p : this.shape.parts()) {
                if (p.parent().isEmpty()) this.part(p.name()).y += dy;
            }
            for (int i = 0; i < 4; i++) {
                ModelPart leg = this.part("leg" + i);
                if (leg != null) leg.xRot = i < 2 ? -1.45f : 1.45f;
            }
        }
    }
}
