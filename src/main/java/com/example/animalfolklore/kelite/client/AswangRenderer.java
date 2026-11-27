package com.example.animalfolklore.kelite.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.kelite.AswangEntity;
import com.example.animalfolklore.wfolk.client.WHumanoidModel;
import com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

/** 아스왕: 낮에는 변장(평범한 이웃) 텍스처, 밤에는 본모습 텍스처. */
public class AswangRenderer extends EliteRenderer<AswangEntity> {
    private static final Identifier DISGUISE = AnimalFolklore.id("textures/entity/aswang_disguise.png");

    public AswangRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new WHumanoidModel(ctx.bakeLayer(WHumanoidModel.layer(Kind.ASWANG)), Kind.ASWANG), "aswang", 0.5f, 1.0f, false);
    }

    @Override
    public Identifier getTextureLocation(EliteRenderState s) {
        return s.form == AswangEntity.DISGUISED ? DISGUISE : this.texture;
    }
}
