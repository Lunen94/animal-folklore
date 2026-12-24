package com.example.animalfolklore.norse.client;

import com.example.animalfolklore.kelite.client.EliteRenderer;
import com.example.animalfolklore.norse.ThorEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

/** 토르: 2단계에 갑옷을 입는다 (ThorModel 의 plate_* 부위가 나타난다). */
public class ThorRenderer extends EliteRenderer<ThorEntity> {
    public ThorRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new ThorModel(ctx.bakeLayer(ThorModel.LAYER)), "thor", 0.5f, 2.9f, false);
        this.withGlow("thor");
    }
}
