package com.example.animalfolklore.client.renderer;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.model.KappaModel;
import com.example.animalfolklore.entity.KappaEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class KappaRenderer extends MobRenderer<KappaEntity, KappaRenderState, KappaModel> {
    private static final Identifier TEXTURE = AnimalFolklore.id("textures/entity/kappa.png");
    private static final Identifier DRY_TEXTURE = AnimalFolklore.id("textures/entity/kappa_dry.png");

    public KappaRenderer(EntityRendererProvider.Context context) {
        super(context, new KappaModel(context.bakeLayer(KappaModel.LAYER)), 0.35f);
        this.addLayer(new com.example.animalfolklore.norse.client.GlowLayer<>(this, s -> s.dishEmpty ? "kappa_dry" : "kappa"));
    }

    @Override
    protected void scale(KappaRenderState state, com.mojang.blaze3d.vertex.PoseStack pose) {
        pose.scale(0.72f, 0.72f, 0.72f);
    }

    @Override
    public KappaRenderState createRenderState() {
        return new KappaRenderState();
    }

    @Override
    public void extractRenderState(KappaEntity entity, KappaRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.dishEmpty = entity.isDishEmpty();
        int bow = entity.getBowTicks();
        // 절: 앞의 절반은 숙이고 뒤의 절반은 일어난다
        float t = bow <= 0 ? 0.0f : 1.0f - Math.abs((bow - partialTick) / com.example.animalfolklore.entity.KappaEntity.BOW_TICKS * 2.0f - 1.0f);
        state.bow = Math.max(0.0f, t);
        state.attackProgress = entity.getAttackAnim(partialTick);
    }

    @Override
    public Identifier getTextureLocation(KappaRenderState state) {
        return state.dishEmpty ? DRY_TEXTURE : TEXTURE;
    }
}
