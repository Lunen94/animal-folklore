package com.example.animalfolklore.peril.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.peril.HumbabaEntity;
import com.example.animalfolklore.peril.HundunEntity;
import com.example.animalfolklore.peril.QiongqiEntity;
import com.example.animalfolklore.peril.TaotieEntity;
import com.example.animalfolklore.peril.TaowuEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;

/** 독립 중간보스 공용 렌더러. */
public class PerilRenderer<T extends Mob> extends MobRenderer<T, PerilRenderState, EntityModel<PerilRenderState>> {
    private final Identifier texture;
    private final float scale;

    public PerilRenderer(EntityRendererProvider.Context ctx, EntityModel<PerilRenderState> model, String name, float shadow, float scale) {
        super(ctx, model, shadow);
        this.texture = AnimalFolklore.id("textures/entity/" + name + ".png");
        this.scale = scale;
    }

    @Override
    protected net.minecraft.world.phys.AABB getBoundingBoxForCulling(T e) {
        return e.getBoundingBox().inflate(e.getBbWidth() * 7.0);   // 긴 몸(요르문간드)이 판정 상자 밖까지 뻗어도 잘리지 않게
    }

    /** 스스로 빛나는 부분을 덧그린다. */
    public PerilRenderer<T> withGlow(String name) {
        this.addLayer(new com.example.animalfolklore.norse.client.GlowLayer<>(this, name));
        return this;
    }

    @Override
    public PerilRenderState createRenderState() {
        return new PerilRenderState();
    }

    @Override
    public void extractRenderState(T e, PerilRenderState s, float partial) {
        super.extractRenderState(e, s, partial);
        s.attackTime = e.getAttackAnim(partial);
        s.hunting = e.getTarget() != null;
        s.flying = e instanceof QiongqiEntity q && q.isFlying();
        s.mode = e instanceof TaowuEntity w ? w.chargeState() : e instanceof TaotieEntity t ? t.state() : e instanceof HumbabaEntity hb ? hb.humbabaPose()
                : e instanceof com.example.animalfolklore.peril.ShunEntity u ? u.mode() : e instanceof com.example.animalfolklore.norse.JormungandrEntity j ? j.jPose() : 0;
        s.modeAge = com.example.animalfolklore.client.geo.BossPose.age(e, s.mode, partial);
        s.pose = com.example.animalfolklore.client.geo.BossPose.of(e, partial);
        s.left = com.example.animalfolklore.client.geo.BossPose.left(e, partial);
        s.count = e instanceof HundunEntity h ? h.holes() : e instanceof HumbabaEntity b ? b.auras() : 0;
    }

    @Override
    protected void scale(PerilRenderState s, PoseStack pose) {
        pose.scale(this.scale, this.scale, this.scale);
    }

    @Override
    public Identifier getTextureLocation(PerilRenderState s) {
        return this.texture;
    }
}
