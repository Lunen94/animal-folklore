package com.example.animalfolklore.qilin.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.qilin.QilinEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

/** 기린: 금신이면 금빛, 서리 갈기면 갈기가 하얗게. */
public class QilinRenderer extends MobRenderer<QilinEntity, QilinRenderState, QilinModel> {
    private static final Identifier NORMAL = AnimalFolklore.id("textures/entity/qilin.png");
    private static final Identifier GOLDEN = AnimalFolklore.id("textures/entity/qilin_golden.png");
    private static final Identifier FROST = AnimalFolklore.id("textures/entity/qilin_frost.png");

    public QilinRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new QilinModel(ctx.bakeLayer(QilinModel.LAYER)), 2.5f);
        this.addLayer(new com.example.animalfolklore.norse.client.GlowLayer<>(this, s -> s.golden ? "qilin_golden" : s.frost ? "qilin_frost" : "qilin"));
    }

    @Override
    public QilinRenderState createRenderState() {
        return new QilinRenderState();
    }

    @Override
    public void extractRenderState(QilinEntity e, QilinRenderState s, float partial) {
        super.extractRenderState(e, s, partial);
        s.cast = e.cast();
        s.castAge = com.example.animalfolklore.client.geo.BossPose.age(e, s.cast, partial);
        s.pose = com.example.animalfolklore.client.geo.BossPose.of(e, partial);
        s.left = com.example.animalfolklore.client.geo.BossPose.left(e, partial);
        s.golden = e.isGolden();
        s.frost = e.isFrostMane();
    }

    @Override
    protected void scale(QilinRenderState s, PoseStack pose) {
        pose.scale(2.52f, 2.52f, 2.52f);   // 키 약 7블록
    }

    @Override
    public Identifier getTextureLocation(QilinRenderState s) {
        return s.golden ? GOLDEN : s.frost ? FROST : NORMAL;
    }
}
