package com.example.animalfolklore.ghoul.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.ghoul.GhoulEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class GhoulRenderer extends MobRenderer<GhoulEntity, GhoulRenderState, GhoulModel> {
    private static final Identifier TEXTURE = AnimalFolklore.id("textures/entity/ghoul.png");

    public GhoulRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new GhoulModel(ctx.bakeLayer(GhoulModel.LAYER)), 0.45f);
        this.addLayer(new com.example.animalfolklore.norse.client.GlowLayer<>(this, "ghoul"));
    }

    @Override
    protected void scale(GhoulRenderState state, com.mojang.blaze3d.vertex.PoseStack pose) {
        pose.scale(0.95f, 0.95f, 0.95f);
    }

    @Override
    public GhoulRenderState createRenderState() {
        return new GhoulRenderState();
    }

    @Override
    public void extractRenderState(GhoulEntity e, GhoulRenderState s, float partial) {
        super.extractRenderState(e, s, partial);
        s.revealed = e.isRevealed();
        s.down = e.isDown();
        s.eating = e.isEating();
        s.attackTime = e.getAttackAnim(partial);
    }

    @Override
    public Identifier getTextureLocation(GhoulRenderState s) {
        return TEXTURE;
    }
}
