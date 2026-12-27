package com.example.animalfolklore.legend.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.legend.AnansiEntity;
import com.example.animalfolklore.legend.KelpieEntity;
import com.example.animalfolklore.legend.NingenEntity;
import com.example.animalfolklore.legend.NueEntity;
import com.example.animalfolklore.legend.TrollEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.monster.Monster;

/** 세계의 엘리트 요괴 공용 렌더러 (종류마다 모델·텍스처·크기). 트롤은 반쯤 굳으면 돌 텍스처. */
public class LegendRenderer<T extends Monster> extends MobRenderer<T, LegendRenderState, EntityModel<LegendRenderState>> {
    private final Identifier texture;
    private final Identifier stoneTexture;
    private final float scale;

    public LegendRenderer(EntityRendererProvider.Context ctx, EntityModel<LegendRenderState> model, String name, float shadow, float scale) {
        super(ctx, model, shadow);
        this.texture = AnimalFolklore.id("textures/entity/" + name + ".png");
        this.stoneTexture = AnimalFolklore.id("textures/entity/" + name + "_stone.png");
        this.scale = scale;
    }

    /** 스스로 빛나는 부분을 덧그린다. */
    public LegendRenderer<T> withGlow(String name) {
        this.addLayer(new com.example.animalfolklore.norse.client.GlowLayer<>(this, name));
        return this;
    }

    @Override
    public LegendRenderState createRenderState() {
        return new LegendRenderState();
    }

    @Override
    public void extractRenderState(T e, LegendRenderState s, float partial) {
        super.extractRenderState(e, s, partial);
        s.attackTime = e.getAttackAnim(partial);
        s.hunting = e.isAggressive() || e.getTarget() != null;
        s.grounded = e instanceof NueEntity n && n.isGrounded();
        s.climbing = e instanceof AnansiEntity a && a.onClimbable();
        s.tamed = e instanceof KelpieEntity k && k.isTamed();
        s.sticky = e instanceof KelpieEntity k2 && k2.isSticky();
        s.ridden = e.isVehicle();
        s.stone = e instanceof TrollEntity t ? t.stone() : 0.0f;
        s.awake = !(e instanceof NingenEntity g) || g.isAwake();
    }

    @Override
    protected void scale(LegendRenderState s, PoseStack pose) {
        pose.scale(this.scale, this.scale, this.scale);
    }

    @Override
    public Identifier getTextureLocation(LegendRenderState s) {
        return s.stone > 0.5f ? this.stoneTexture : this.texture;
    }
}
