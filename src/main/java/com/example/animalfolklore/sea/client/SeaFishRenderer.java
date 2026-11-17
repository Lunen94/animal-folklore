package com.example.animalfolklore.sea.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.sea.ScallopEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.fish.AbstractFish;

/** 바다 먹거리 몹 공용 렌더러: 헤엄칠 때 몸을 흔들고, 물 밖에서는 옆으로 누워 파닥인다. */
public class SeaFishRenderer<T extends AbstractFish> extends MobRenderer<T, SeaFishRenderState, EntityModel<SeaFishRenderState>> {
    private final Identifier texture;
    private final float wiggle;
    private final float scale;

    public SeaFishRenderer(EntityRendererProvider.Context ctx, EntityModel<SeaFishRenderState> model, String name, float shadow, float wiggle, float scale) {
        super(ctx, model, shadow);
        this.texture = AnimalFolklore.id("textures/entity/" + name + ".png");
        this.wiggle = wiggle;
        this.scale = scale;
    }

    @Override
    public SeaFishRenderState createRenderState() {
        return new SeaFishRenderState();
    }

    @Override
    public void extractRenderState(T entity, SeaFishRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.inWater = entity.isInWater();
        if (entity instanceof ScallopEntity s) {
            float since = entity.tickCount + partialTick - s.getClapTick();
            float clap = since < 0 || since > 10 ? 0 : (since < 4 ? since / 4.0f : 1.0f - (since - 4) / 6.0f);
            float rest = 0.18f + 0.06f * Mth.sin(state.ageInTicks * 0.05f);
            state.open = Math.max(clap, rest);
        }
    }

    @Override
    protected void scale(SeaFishRenderState state, PoseStack pose) {
        pose.scale(this.scale, this.scale, this.scale);
    }

    @Override
    protected void setupRotations(SeaFishRenderState state, PoseStack pose, float bodyRot, float entityScale) {
        super.setupRotations(state, pose, bodyRot, entityScale);
        float w = this.wiggle * Mth.sin(0.6f * state.ageInTicks);
        pose.mulPose(Axis.YP.rotationDegrees(w));
        if (!state.inWater && this.wiggle > 0) {
            pose.translate(0.1f, 0.1f, -0.1f);
            pose.mulPose(Axis.ZP.rotationDegrees(90.0f));
        }
    }

    @Override
    public Identifier getTextureLocation(SeaFishRenderState state) {
        return this.texture;
    }
}
