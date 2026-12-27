package com.example.animalfolklore.client.renderer;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.model.DraugrModel;
import com.example.animalfolklore.entity.DraugrEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class DraugrRenderer extends MobRenderer<DraugrEntity, DraugrRenderState, DraugrModel> {
    private static final Identifier TEXTURE = AnimalFolklore.id("textures/entity/draugr.png");
    private static final Identifier TEXTURE_RAGE = AnimalFolklore.id("textures/entity/draugr_enraged.png");
    private static final float SCALE = 1.2f;

    public DraugrRenderer(EntityRendererProvider.Context context) {
        super(context, new DraugrModel(context.bakeLayer(DraugrModel.LAYER)), 0.8f);
        this.addLayer(new com.example.animalfolklore.norse.client.GlowLayer<>(this, s -> s.enraged ? "draugr_enraged" : "draugr"));
    }

    @Override
    public DraugrRenderState createRenderState() {
        return new DraugrRenderState();
    }

    @Override
    public void extractRenderState(DraugrEntity entity, DraugrRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.attackTime = entity.getAttackAnim(partialTick);
        state.leftSwing = entity.isLeftSwing();
        state.enraged = entity.isEnraged();
    }

    @Override
    protected void scale(DraugrRenderState state, PoseStack poseStack) {
        poseStack.scale(SCALE, SCALE, SCALE);
    }

    @Override
    public Identifier getTextureLocation(DraugrRenderState state) {
        return state.enraged ? TEXTURE_RAGE : TEXTURE;
    }
}
