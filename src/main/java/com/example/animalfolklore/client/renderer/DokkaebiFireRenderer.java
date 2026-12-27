package com.example.animalfolklore.client.renderer;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.model.DokkaebiFireModel;
import com.example.animalfolklore.entity.DokkaebiFireEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

public class DokkaebiFireRenderer extends MobRenderer<DokkaebiFireEntity, DokkaebiFireRenderState, DokkaebiFireModel> {
    private static final Identifier TEXTURE = AnimalFolklore.id("textures/entity/dokkaebi_fire.png");

    public DokkaebiFireRenderer(EntityRendererProvider.Context context) {
        super(context, new DokkaebiFireModel(context.bakeLayer(DokkaebiFireModel.LAYER)), 0.0f);
        this.addLayer(new com.example.animalfolklore.norse.client.GlowLayer<>(this, "dokkaebi_fire"));
    }

    @Override
    protected void scale(DokkaebiFireRenderState state, com.mojang.blaze3d.vertex.PoseStack pose) {
        pose.scale(1.0f / 3.0f, 1.0f / 3.0f, 1.0f / 3.0f);
    }

    @Override
    public DokkaebiFireRenderState createRenderState() {
        return new DokkaebiFireRenderState();
    }

    @Override
    public void extractRenderState(DokkaebiFireEntity entity, DokkaebiFireRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
    }

    /** 스스로 빛나는 불덩이. */
    @Override
    protected int getBlockLightLevel(DokkaebiFireEntity entity, BlockPos pos) {
        return 15;
    }

    @Override
    public Identifier getTextureLocation(DokkaebiFireRenderState state) {
        return TEXTURE;
    }
}
