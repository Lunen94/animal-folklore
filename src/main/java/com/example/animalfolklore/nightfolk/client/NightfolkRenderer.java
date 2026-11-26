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

    public NightfolkRenderer(EntityRendererProvider.Context ctx, EntityModel<NightfolkRenderState> model, String name, float shadow) {
        super(ctx, model, shadow);
        this.texture = AnimalFolklore.id("textures/entity/" + name + ".png");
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
