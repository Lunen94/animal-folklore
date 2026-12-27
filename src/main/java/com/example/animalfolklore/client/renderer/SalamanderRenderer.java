package com.example.animalfolklore.client.renderer;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.model.SalamanderModel;
import com.example.animalfolklore.entity.SalamanderEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

/** 살라만더: 불씨 같은 점무늬가 은은하게 빛난다. */
public class SalamanderRenderer extends MobRenderer<SalamanderEntity, SalamanderRenderState, SalamanderModel> {
    private static final Identifier TEXTURE = AnimalFolklore.id("textures/entity/salamander.png");

    public SalamanderRenderer(EntityRendererProvider.Context context) {
        super(context, new SalamanderModel(context.bakeLayer(SalamanderModel.LAYER)), 0.45f);
        this.addLayer(new com.example.animalfolklore.norse.client.GlowLayer<>(this, "salamander"));
    }

    @Override
    protected void scale(SalamanderRenderState state, com.mojang.blaze3d.vertex.PoseStack pose) {
        pose.scale(0.5f, 0.5f, 0.5f);
    }

    @Override
    public SalamanderRenderState createRenderState() {
        return new SalamanderRenderState();
    }

    @Override
    public void extractRenderState(SalamanderEntity entity, SalamanderRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.spitting = entity.isSpitting();
    }

    @Override
    protected int getBlockLightLevel(SalamanderEntity entity, BlockPos pos) {
        return Math.max(10, super.getBlockLightLevel(entity, pos));
    }

    @Override
    public Identifier getTextureLocation(SalamanderRenderState state) {
        return TEXTURE;
    }
}
