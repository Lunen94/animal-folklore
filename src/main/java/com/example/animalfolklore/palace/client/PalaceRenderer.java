package com.example.animalfolklore.palace.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.palace.DragonKingEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;

/** 용왕·메기 신하 렌더러. */
public class PalaceRenderer<T extends Mob> extends MobRenderer<T, PalaceRenderState, EntityModel<PalaceRenderState>> {
    private final Identifier texture;
    private final float scale;

    public PalaceRenderer(EntityRendererProvider.Context ctx, EntityModel<PalaceRenderState> model, String name, float shadow, float scale) {
        super(ctx, model, shadow);
        this.texture = AnimalFolklore.id("textures/entity/" + name + ".png");
        this.scale = scale;
    }

    /** 스스로 빛나는 부분을 덧그린다. */
    public PalaceRenderer<T> withGlow(String name) {
        this.addLayer(new com.example.animalfolklore.norse.client.GlowLayer<>(this, name));
        return this;
    }

    @Override
    public PalaceRenderState createRenderState() {
        return new PalaceRenderState();
    }

    @Override
    public void extractRenderState(T e, PalaceRenderState s, float partial) {
        super.extractRenderState(e, s, partial);
        s.attackTime = e.getAttackAnim(partial);
        s.pose = com.example.animalfolklore.client.geo.BossPose.of(e, partial);
        if (e instanceof DragonKingEntity king) {
            s.cast = king.cast();
            s.angry = king.isAngry();
            s.castAge = com.example.animalfolklore.client.geo.BossPose.age(e, s.cast, partial);
        } else {
            s.cast = 0;
            s.angry = false;
        }
    }

    @Override
    protected void scale(PalaceRenderState s, PoseStack pose) {
        pose.scale(this.scale, this.scale, this.scale);
    }

    @Override
    public Identifier getTextureLocation(PalaceRenderState s) {
        return this.texture;
    }
}
