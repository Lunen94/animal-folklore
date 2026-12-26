package com.example.animalfolklore.wfolk.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.wfolk.BrownieEntity;
import com.example.animalfolklore.wfolk.KamaitachiEntity;
import com.example.animalfolklore.wfolk.KorpokkurEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;

/** 2묶음 공용 렌더러 (종류마다 모델·텍스처·그림자·크기, 스스로 빛나는지). */
public class WfolkRenderer<T extends Mob> extends MobRenderer<T, WfolkRenderState, EntityModel<WfolkRenderState>> {
    private final Identifier texture;
    private final float scale;
    private final boolean glow;

    public WfolkRenderer(EntityRendererProvider.Context ctx, EntityModel<WfolkRenderState> model, String name, float shadow, float scale, boolean glow) {
        super(ctx, model, shadow * scale);
        this.texture = AnimalFolklore.id("textures/entity/" + name + ".png");
        this.scale = scale;
        this.glow = glow;
    }

    public WfolkRenderer(EntityRendererProvider.Context ctx, EntityModel<WfolkRenderState> model, String name, float shadow) {
        this(ctx, model, name, shadow, 1.0f, false);
    }

    /** 어두운 곳에서도 빛나는 부분 (눈 등): name_glow.png. */
    public void glowing(String name) {
        this.addLayer(new com.example.animalfolklore.norse.client.GlowLayer<>(this, name));
    }

    @Override
    public WfolkRenderState createRenderState() {
        return new WfolkRenderState();
    }

    @Override
    public void extractRenderState(T e, WfolkRenderState s, float partial) {
        super.extractRenderState(e, s, partial);
        s.attackTime = e.getAttackAnim(partial);
        s.hunting = e.isAggressive() || e.getTarget() != null;
        s.airborne = !e.onGround();
        s.role = e instanceof KamaitachiEntity k ? k.role() : e instanceof com.example.animalfolklore.norse.ModgudrEntity m && m.frenzied() ? 1 : 0;
        s.hiding = e instanceof KorpokkurEntity k && k.isHiding();
        s.sitting = e instanceof BrownieEntity b && b.isInSittingPose();
    }

    @Override
    protected void scale(WfolkRenderState s, PoseStack pose) {
        if (this.scale != 1.0f) pose.scale(this.scale, this.scale, this.scale);
    }

    @Override
    protected int getBlockLightLevel(T e, BlockPos pos) {
        return this.glow ? 15 : super.getBlockLightLevel(e, pos);
    }

    @Override
    public Identifier getTextureLocation(WfolkRenderState s) {
        return this.texture;
    }
}
