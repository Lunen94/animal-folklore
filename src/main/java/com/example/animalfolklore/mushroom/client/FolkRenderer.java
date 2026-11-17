package com.example.animalfolklore.mushroom.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.mushroom.WarFolkEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

/** 버섯 백성·완두콩 군대 렌더러 (종류마다 텍스처와 크기). */
public class FolkRenderer extends MobRenderer<WarFolkEntity, FolkRenderState, EntityModel<FolkRenderState>> {
    private final Identifier texture;
    private final float scale;

    public FolkRenderer(EntityRendererProvider.Context ctx, EntityModel<FolkRenderState> model, String name, float shadow, float scale) {
        super(ctx, model, shadow);
        this.texture = AnimalFolklore.id("textures/entity/" + name + ".png");
        this.scale = scale;
    }

    @Override
    public FolkRenderState createRenderState() {
        return new FolkRenderState();
    }

    @Override
    public void extractRenderState(WarFolkEntity e, FolkRenderState s, float partial) {
        super.extractRenderState(e, s, partial);
        s.attackTime = e.getAttackAnim(partial);
        s.kind = e.kind();
        s.atWar = e.isAtWar();
    }

    @Override
    protected void scale(FolkRenderState s, PoseStack pose) {
        pose.scale(this.scale, this.scale, this.scale);
    }

    @Override
    public Identifier getTextureLocation(FolkRenderState s) {
        return this.texture;
    }
}
