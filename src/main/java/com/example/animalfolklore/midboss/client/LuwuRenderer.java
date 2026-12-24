package com.example.animalfolklore.midboss.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.midboss.LuwuEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class LuwuRenderer extends MobRenderer<LuwuEntity, LuwuRenderState, LuwuModel> {
    private static final Identifier TEX = AnimalFolklore.id("textures/entity/luwu.png");
    public static final float SCALE = 2.4f;

    public LuwuRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new LuwuModel(ctx.bakeLayer(LuwuModel.LAYER)), 1.6f);
        this.addLayer(new com.example.animalfolklore.norse.client.GlowLayer<>(this, "luwu"));
    }

    @Override
    public LuwuRenderState createRenderState() {
        return new LuwuRenderState();
    }

    @Override
    public void extractRenderState(LuwuEntity e, LuwuRenderState s, float partial) {
        super.extractRenderState(e, s, partial);
        s.state = e.getState();
        s.stateAge = com.example.animalfolklore.client.geo.BossPose.age(e, s.state, partial);
        s.attackTime = e.getAttackAnim(partial);
        s.pose = com.example.animalfolklore.client.geo.BossPose.of(e, partial);
        s.left = com.example.animalfolklore.client.geo.BossPose.left(e, partial);
    }

    @Override
    protected void scale(LuwuRenderState s, PoseStack pose) {
        pose.scale(SCALE, SCALE, SCALE);
    }

    @Override
    public Identifier getTextureLocation(LuwuRenderState s) {
        return TEX;
    }
}
