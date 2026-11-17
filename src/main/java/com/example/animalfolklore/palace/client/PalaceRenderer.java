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

    @Override
    public PalaceRenderState createRenderState() {
        return new PalaceRenderState();
    }

    @Override
    public void extractRenderState(T e, PalaceRenderState s, float partial) {
        super.extractRenderState(e, s, partial);
        s.attackTime = e.getAttackAnim(partial);
        if (e instanceof DragonKingEntity king) {
            s.cast = king.cast();
            s.angry = king.isAngry();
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
