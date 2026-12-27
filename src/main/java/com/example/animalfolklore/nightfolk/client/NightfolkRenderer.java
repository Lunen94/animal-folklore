package com.example.animalfolklore.nightfolk.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.nightfolk.EggGhostEntity;
import com.example.animalfolklore.nightfolk.GumihoCloneEntity;
import com.example.animalfolklore.nightfolk.GumihoEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.monster.Monster;

/** 밤길의 요괴들 공용 렌더러 (종류마다 모델·텍스처·그림자). */
public class NightfolkRenderer<T extends Monster> extends MobRenderer<T, NightfolkRenderState, EntityModel<NightfolkRenderState>> {
    private final Identifier texture;
    private float scale = 1.0f;

    public NightfolkRenderer(EntityRendererProvider.Context ctx, EntityModel<NightfolkRenderState> model, String name, float shadow) {
        super(ctx, model, shadow);
        this.texture = AnimalFolklore.id("textures/entity/" + name + ".png");
    }

    /** 새 모델: 빛나는 그림(<이름>_glow.png)을 겹치고 크기를 곱한다. */
    public NightfolkRenderer<T> glowing(String name, float scale) {
        this.addLayer(new com.example.animalfolklore.norse.client.GlowLayer<>(this, name));
        this.scale = scale;
        return this;
    }

    @Override
    protected void scale(NightfolkRenderState s, com.mojang.blaze3d.vertex.PoseStack pose) {
        if (this.scale != 1.0f) pose.scale(this.scale, this.scale, this.scale);
    }

    @Override
    protected net.minecraft.world.phys.AABB getBoundingBoxForCulling(T e) {
        return e.getBoundingBox().inflate(e.getBbWidth());   // 뿔·꼬리가 판정 상자 밖까지 뻗어도 잘리지 않게
    }

    @Override
    public NightfolkRenderState createRenderState() {
        return new NightfolkRenderState();
    }

    @Override
    public void extractRenderState(T e, NightfolkRenderState s, float partial) {
        super.extractRenderState(e, s, partial);
        s.attackTime = e.getAttackAnim(partial);
        s.hunting = e.isAggressive();
        s.turned = e instanceof EggGhostEntity g && g.isTurned();
        s.fox = e instanceof GumihoCloneEntity || (e instanceof GumihoEntity m && m.isFox());
    }

    @Override
    public Identifier getTextureLocation(NightfolkRenderState s) {
        return this.texture;
    }
}
