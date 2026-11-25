package com.example.animalfolklore.friend.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.friend.SimurghTotem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;

/** 우호 신수 공용 렌더러. */
public class FriendRenderer<T extends Mob> extends MobRenderer<T, FriendRenderState, EntityModel<FriendRenderState>> {
    private final Identifier texture;
    private final float scale;

    public FriendRenderer(EntityRendererProvider.Context ctx, EntityModel<FriendRenderState> model, String name, float shadow, float scale) {
        super(ctx, model, shadow);
        this.texture = AnimalFolklore.id("textures/entity/" + name + ".png");
        this.scale = scale;
    }

    @Override
    public FriendRenderState createRenderState() {
        return new FriendRenderState();
    }

    @Override
    public void extractRenderState(T e, FriendRenderState s, float partial) {
        super.extractRenderState(e, s, partial);
        s.attackTime = e.getAttackAnim(partial);
        s.flying = !e.onGround();
        s.hunting = e.getTarget() != null;
        s.life = e instanceof SimurghTotem t ? t.life() : 0;
    }

    @Override
    protected void scale(FriendRenderState s, PoseStack pose) {
        pose.scale(this.scale, this.scale, this.scale);
    }

    @Override
    public Identifier getTextureLocation(FriendRenderState s) {
        return this.texture;
    }
}
