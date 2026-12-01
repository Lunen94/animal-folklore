package com.example.animalfolklore.norse.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.kelite.client.EliteRenderState;
import com.example.animalfolklore.kelite.client.EliteRenderer;
import com.example.animalfolklore.norse.ThorEntity;
import com.example.animalfolklore.wfolk.client.WHumanoidModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

/** 토르: 2단계에 갑옷(thor_armored.png)을 입는다. */
public class ThorRenderer extends EliteRenderer<ThorEntity> {
    private static final Identifier ARMORED = AnimalFolklore.id("textures/entity/thor_armored.png");

    public ThorRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new WHumanoidModel(ctx.bakeLayer(WHumanoidModel.layer(WHumanoidModel.Kind.DVERGR)), WHumanoidModel.Kind.DVERGR), "thor", 0.5f, 1.45f, false);
    }

    @Override
    public Identifier getTextureLocation(EliteRenderState s) {
        return s.flag ? ARMORED : this.texture;
    }
}
