package com.example.animalfolklore.beast.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.beast.CockatriceEntity;
import com.example.animalfolklore.beast.RocEntity;
import com.example.animalfolklore.beast.WyvernEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.monster.Monster;

/** 전설의 괴수 공용 렌더러 (종류마다 모델·텍스처·크기). */
public class BeastRenderer<T extends Monster> extends MobRenderer<T, BeastRenderState, EntityModel<BeastRenderState>> {
    private final Identifier texture;
    private final float scale;

    public BeastRenderer(EntityRendererProvider.Context ctx, EntityModel<BeastRenderState> model, String name, float shadow, float scale) {
        super(ctx, model, shadow);
        this.texture = AnimalFolklore.id("textures/entity/" + name + ".png");
        this.scale = scale;
    }

    @Override
    public BeastRenderState createRenderState() {
        return new BeastRenderState();
    }

    @Override
    public void extractRenderState(T e, BeastRenderState s, float partial) {
        super.extractRenderState(e, s, partial);
        s.attackTime = e.getAttackAnim(partial);
        s.hunting = e.isAggressive() || e.getTarget() != null;
        s.carrying = e instanceof RocEntity r && r.isCarrying();
        s.afraid = e instanceof CockatriceEntity c && c.isAfraid();
        s.inWater = e.isInWater();
        s.wyvernState = e instanceof WyvernEntity w ? w.getState() : 0;
        s.tailRaised = e instanceof WyvernEntity w2 && w2.isTailRaised();
    }

    @Override
    protected void scale(BeastRenderState s, PoseStack pose) {
        pose.scale(this.scale, this.scale, this.scale);
    }

    @Override
    public Identifier getTextureLocation(BeastRenderState s) {
        return this.texture;
    }
}
