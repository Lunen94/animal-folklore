package com.example.animalfolklore.sea.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.sea.BuDaryaEntity;
import com.example.animalfolklore.sea.MermaidEntity;
import com.example.animalfolklore.sea.PincoyaEntity;
import com.example.animalfolklore.sea.SirenEntity;
import com.example.animalfolklore.sea.UmibozuEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;

/** 바다 설화 몹 공용 렌더러: 물속에서 움직이면 몸을 눕혀 헤엄친다. */
public class SeaMobRenderer<T extends Mob> extends MobRenderer<T, SeaMobRenderState, EntityModel<SeaMobRenderState>> {
    private final String name;
    private final float scale;

    public SeaMobRenderer(EntityRendererProvider.Context ctx, EntityModel<SeaMobRenderState> model, String name, float shadow, float scale) {
        super(ctx, model, shadow);
        this.name = name;
        this.scale = scale;
    }

    @Override
    public SeaMobRenderState createRenderState() {
        return new SeaMobRenderState();
    }

    @Override
    public void extractRenderState(T e, SeaMobRenderState s, float partial) {
        super.extractRenderState(e, s, partial);
        s.attackTime = e.getAttackAnim(partial);
        double speed = e.getDeltaMovement().horizontalDistance();
        boolean swimming = e.isInWater() && speed > 0.04;
        s.swim = swimming ? 1.0f : 0.0f;
        s.sitting = false;
        s.singing = false;
        s.revealed = false;
        s.dashing = false;
        if (e instanceof SirenEntity siren) {
            s.singing = siren.isSinging();
            s.revealed = siren.isRevealed();
            s.dashing = siren.isDashing();
            if (s.dashing) s.swim = 1.0f;
        } else if (e instanceof MermaidEntity m) {
            s.sitting = m.isSitting();
            if (s.sitting) s.swim = 0;
        } else if (e instanceof BuDaryaEntity b) {
            s.dashing = b.isRising();
            if (s.dashing) s.swim = 0;
        } else if (e instanceof PincoyaEntity p) {
            s.dance = p.getDance() + partial;
            s.swim = 0;
        } else if (e instanceof UmibozuEntity u) {
            s.rise = u.rise(partial);
            s.swim = 0;
        }
    }

    @Override
    protected void scale(SeaMobRenderState s, PoseStack pose) {
        pose.scale(this.scale, this.scale, this.scale);
    }

    @Override
    protected void setupRotations(SeaMobRenderState s, PoseStack pose, float bodyRot, float entityScale) {
        super.setupRotations(s, pose, bodyRot, entityScale);
        if (s.swim > 0) {
            pose.mulPose(Axis.XP.rotationDegrees(-85.0f * s.swim));
            pose.translate(0.0f, -0.9f * s.swim, 0.25f * s.swim);
        }
    }

    @Override
    public Identifier getTextureLocation(SeaMobRenderState s) {
        String tex = this.name;
        if (s.revealed) tex = this.name + "_revealed";
        return AnimalFolklore.id("textures/entity/" + tex + ".png");
    }
}
