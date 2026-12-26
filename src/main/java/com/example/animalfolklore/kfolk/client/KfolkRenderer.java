package com.example.animalfolklore.kfolk.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.kfolk.AmpaengiEntity;
import com.example.animalfolklore.kfolk.BroomDokkaebiEntity;
import com.example.animalfolklore.kfolk.ByeoljubuEntity;
import com.example.animalfolklore.kfolk.GiantToadEntity;
import com.example.animalfolklore.kfolk.LovelornGhostEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;

/** 1묶음 공용 렌더러 (종류마다 모델·텍스처·그림자). */
public class KfolkRenderer<T extends Mob> extends MobRenderer<T, KfolkRenderState, EntityModel<KfolkRenderState>> {
    private final Identifier texture;
    private final float scale;

    public KfolkRenderer(EntityRendererProvider.Context ctx, EntityModel<KfolkRenderState> model, String name, float shadow) {
        this(ctx, model, name, shadow, 1.0f);
    }

    public KfolkRenderer(EntityRendererProvider.Context ctx, EntityModel<KfolkRenderState> model, String name, float shadow, float scale) {
        super(ctx, model, shadow * scale);
        this.texture = AnimalFolklore.id("textures/entity/" + name + ".png");
        this.scale = scale;
    }

    /** 빛나는 그림(<이름>_glow.png)까지 겹친 렌더러. */
    public static <E extends Mob> KfolkRenderer<E> glowing(EntityRendererProvider.Context ctx, EntityModel<KfolkRenderState> model, String name, float shadow, float scale) {
        return new KfolkRenderer<E>(ctx, model, name, shadow, scale).withGlow(name);
    }

    /** 스스로 빛나는 부분을 덧그린다. */
    public KfolkRenderer<T> withGlow(String name) {
        this.addLayer(new com.example.animalfolklore.norse.client.GlowLayer<>(this, name));
        return this;
    }

    @Override
    protected net.minecraft.world.phys.AABB getBoundingBoxForCulling(T e) {
        return e.getBoundingBox().inflate(e.getBbWidth());   // 날개가 판정 상자 밖까지 뻗어도 잘리지 않게
    }

    @Override
    protected void scale(KfolkRenderState s, com.mojang.blaze3d.vertex.PoseStack pose) {
        if (this.scale != 1.0f) pose.scale(this.scale, this.scale, this.scale);
    }

    @Override
    public KfolkRenderState createRenderState() {
        return new KfolkRenderState();
    }

    @Override
    public void extractRenderState(T e, KfolkRenderState s, float partial) {
        super.extractRenderState(e, s, partial);
        s.attackTime = e.getAttackAnim(partial);
        s.hunting = e.isAggressive();
        s.pose = com.example.animalfolklore.client.geo.BossPose.of(e, partial);
        s.lying = e instanceof BroomDokkaebiEntity b && b.isLying();
        s.counting = e instanceof AmpaengiEntity a && a.isCounting();
        s.shell = e instanceof ByeoljubuEntity t && t.inShell();
        s.tongue = e instanceof GiantToadEntity g ? g.tongueLength() : 0;
        s.wedding = e instanceof LovelornGhostEntity g && g.isWedding();
    }

    @Override
    public Identifier getTextureLocation(KfolkRenderState s) {
        return this.texture;
    }
}
