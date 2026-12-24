package com.example.animalfolklore.qilin.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.model.AzureDragonModel;
import com.example.animalfolklore.client.model.BlackTortoiseModel;
import com.example.animalfolklore.client.model.VermilionBirdModel;
import com.example.animalfolklore.client.model.WhiteTigerModel;
import com.example.animalfolklore.client.renderer.AzureDragonRenderState;
import com.example.animalfolklore.client.renderer.BlackTortoiseRenderState;
import com.example.animalfolklore.client.renderer.VermilionBirdRenderState;
import com.example.animalfolklore.client.renderer.WhiteTigerRenderState;
import com.example.animalfolklore.entity.AzureDragonEntity;
import com.example.animalfolklore.entity.BlackTortoiseEntity;
import com.example.animalfolklore.entity.WhiteTigerEntity;
import com.example.animalfolklore.qilin.SacredStatueEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;

/**
 * 기린 신전 사방신 조각: 보스와 같은 모델·그림을 받침 위 덩어리 크기로 키워 그린다 (숨쉬기 같은 느린 몸짓은 그대로).
 * 크기: 현무 6.8배 · 백호 4.0배 · 주작 3.0배 · 청룡 1.8배(똬리). 영물 렌더러(pet/client/PetRenderers)와 같은 방식.
 */
public final class StatueRenderers {
    private StatueRenderers() {}

    public static class Tortoise extends MobRenderer<SacredStatueEntity, BlackTortoiseRenderState, BlackTortoiseModel> {
        private static final Identifier TEX = AnimalFolklore.id("textures/entity/black_tortoise.png");

        public Tortoise(EntityRendererProvider.Context ctx) {
            super(ctx, new BlackTortoiseModel(ctx.bakeLayer(BlackTortoiseModel.LAYER)), 0.0f);
            this.addLayer(new com.example.animalfolklore.norse.client.GlowLayer<>(this, "black_tortoise"));
        }

        @Override
        public BlackTortoiseRenderState createRenderState() {
            return new BlackTortoiseRenderState();
        }

        @Override
        public void extractRenderState(SacredStatueEntity e, BlackTortoiseRenderState s, float partial) {
            super.extractRenderState(e, s, partial);
            s.walkAnimationSpeed = 0.0f;
            s.bossState = BlackTortoiseEntity.ROAMING;
            s.stateAge = e.tickCount + partial;
        }

        @Override
        protected void scale(BlackTortoiseRenderState s, PoseStack pose) {
            pose.scale(6.8f, 6.8f, 6.8f);
        }

        @Override
        protected AABB getBoundingBoxForCulling(SacredStatueEntity e) {
            return e.getBoundingBox().inflate(8.0);
        }

        @Override
        protected int getBlockLightLevel(SacredStatueEntity e, BlockPos pos) {
            return Math.max(12, super.getBlockLightLevel(e, pos));
        }

        @Override
        public Identifier getTextureLocation(BlackTortoiseRenderState s) {
            return TEX;
        }
    }

    public static class Tiger extends MobRenderer<SacredStatueEntity, WhiteTigerRenderState, WhiteTigerModel> {
        private static final Identifier TEX = AnimalFolklore.id("textures/entity/white_tiger.png");

        public Tiger(EntityRendererProvider.Context ctx) {
            super(ctx, new WhiteTigerModel(ctx.bakeLayer(WhiteTigerModel.LAYER)), 0.0f);
            this.addLayer(new com.example.animalfolklore.norse.client.GlowLayer<>(this, "white_tiger"));
        }

        @Override
        public WhiteTigerRenderState createRenderState() {
            return new WhiteTigerRenderState();
        }

        @Override
        public void extractRenderState(SacredStatueEntity e, WhiteTigerRenderState s, float partial) {
            super.extractRenderState(e, s, partial);
            s.walkAnimationSpeed = 0.0f;
            s.bossState = WhiteTigerEntity.PROWL;
            s.stateAge = e.tickCount + partial;
        }

        @Override
        protected void scale(WhiteTigerRenderState s, PoseStack pose) {
            pose.scale(4.0f, 4.0f, 4.0f);
        }

        @Override
        protected AABB getBoundingBoxForCulling(SacredStatueEntity e) {
            return e.getBoundingBox().inflate(8.0);
        }

        @Override
        protected int getBlockLightLevel(SacredStatueEntity e, BlockPos pos) {
            return Math.max(12, super.getBlockLightLevel(e, pos));
        }

        @Override
        public Identifier getTextureLocation(WhiteTigerRenderState s) {
            return TEX;
        }
    }

    public static class Vermilion extends MobRenderer<SacredStatueEntity, VermilionBirdRenderState, VermilionBirdModel> {
        private static final Identifier TEX = AnimalFolklore.id("textures/entity/vermilion_bird.png");

        public Vermilion(EntityRendererProvider.Context ctx) {
            super(ctx, new VermilionBirdModel(ctx.bakeLayer(VermilionBirdModel.LAYER)), 0.0f);
            this.addLayer(new com.example.animalfolklore.norse.client.GlowLayer<>(this, "vermilion_bird"));
        }

        @Override
        public VermilionBirdRenderState createRenderState() {
            return new VermilionBirdRenderState();
        }

        @Override
        public void extractRenderState(SacredStatueEntity e, VermilionBirdRenderState s, float partial) {
            super.extractRenderState(e, s, partial);
            s.walkAnimationSpeed = 0.0f;
            s.attacking = false;
            s.scattering = false;
            s.perched = false;   // 날개를 펼친 모습
        }

        @Override
        protected void scale(VermilionBirdRenderState s, PoseStack pose) {
            pose.scale(3.0f, 3.0f, 3.0f);
        }

        @Override
        protected AABB getBoundingBoxForCulling(SacredStatueEntity e) {
            return e.getBoundingBox().inflate(8.0);
        }

        @Override
        protected int getBlockLightLevel(SacredStatueEntity e, BlockPos pos) {
            return Math.max(12, super.getBlockLightLevel(e, pos));
        }

        @Override
        public Identifier getTextureLocation(VermilionBirdRenderState s) {
            return TEX;
        }
    }

    public static class Dragon extends MobRenderer<SacredStatueEntity, AzureDragonRenderState, AzureDragonModel> {
        private static final Identifier TEX = AnimalFolklore.id("textures/entity/azure_dragon.png");

        public Dragon(EntityRendererProvider.Context ctx) {
            super(ctx, new AzureDragonModel(ctx.bakeLayer(AzureDragonModel.LAYER)), 0.0f);
            this.addLayer(new com.example.animalfolklore.norse.client.GlowLayer<>(this, s -> s.storm ? "azure_dragon_storm" : "azure_dragon"));
        }

        @Override
        public AzureDragonRenderState createRenderState() {
            return new AzureDragonRenderState();
        }

        @Override
        public void extractRenderState(SacredStatueEntity e, AzureDragonRenderState s, float partial) {
            super.extractRenderState(e, s, partial);
            s.walkAnimationSpeed = 0.0f;
            s.bossState = AzureDragonEntity.CIRCLING;
            s.stateAge = e.tickCount + partial;
            s.waveTime = e.tickCount + partial;
            s.waveSpeed = 0.5f;
            s.waveCoil = 1.0f;
            s.storm = false;
            s.coiled = true;   // 받침 위에 똬리
        }

        @Override
        protected void scale(AzureDragonRenderState s, PoseStack pose) {
            pose.scale(1.8f, 1.8f, 1.8f);
        }

        @Override
        protected AABB getBoundingBoxForCulling(SacredStatueEntity e) {
            return e.getBoundingBox().inflate(8.0);
        }

        @Override
        protected int getBlockLightLevel(SacredStatueEntity e, BlockPos pos) {
            return Math.max(12, super.getBlockLightLevel(e, pos));
        }

        @Override
        protected float getFlipDegrees() {
            return 0.0f;
        }

        @Override
        public Identifier getTextureLocation(AzureDragonRenderState s) {
            return TEX;
        }
    }
}
