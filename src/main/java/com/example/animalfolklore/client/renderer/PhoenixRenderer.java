package com.example.animalfolklore.client.renderer;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.model.PhoenixModel;
import com.example.animalfolklore.entity.PhoenixEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

public class PhoenixRenderer extends MobRenderer<PhoenixEntity, PhoenixRenderState, PhoenixModel> {
    private static final Identifier TEXTURE = AnimalFolklore.id("textures/entity/phoenix.png");
    private static final Identifier AWAKENED_TEXTURE = AnimalFolklore.id("textures/entity/phoenix_awakened.png");

    public PhoenixRenderer(EntityRendererProvider.Context context) {
        super(context, new PhoenixModel(context.bakeLayer(PhoenixModel.LAYER)), 0.35f);
    }

    @Override
    public PhoenixRenderState createRenderState() {
        return new PhoenixRenderState();
    }

    @Override
    public void extractRenderState(PhoenixEntity entity, PhoenixRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.flying = entity.isFlying();
        state.sitting = entity.isInSittingPose();
        state.attackProgress = entity.getAttackAnim(partialTick);
        state.awakened = entity.isAwakened();
    }

    /** 스스로 빛나는 불새: 어두운 곳에서도 밝게 그린다 (블레이즈와 같은 방식). */
    @Override
    protected int getBlockLightLevel(PhoenixEntity entity, BlockPos pos) {
        return 15;
    }

    @Override
    public Identifier getTextureLocation(PhoenixRenderState state) {
        return state.awakened ? AWAKENED_TEXTURE : TEXTURE;
    }
}
