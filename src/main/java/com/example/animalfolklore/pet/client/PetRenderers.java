package com.example.animalfolklore.pet.client;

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
import com.example.animalfolklore.pet.SpiritPetEntity;
import com.example.animalfolklore.qilin.client.QilinModel;
import com.example.animalfolklore.qilin.client.QilinRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

/**
 * 영물 렌더러: 보스 모델을 작게 그린다 (성년기 크기 기준, 단계마다 크기 능력치로 줄어든다).
 * 주작 0.7배 (보스 7.8배), 현무 2.4배 (보스 13배), 백호 1.6배 (보스 7.8배), 청룡 0.45배 (보스 4.5배), 기린 0.8배 (보스 2배).
 */
public final class PetRenderers {
    private PetRenderers() {}

    public static class Vermilion extends MobRenderer<SpiritPetEntity, VermilionBirdRenderState, VermilionBirdModel> {
        private static final Identifier TEX = AnimalFolklore.id("textures/entity/vermilion_bird.png");

        public Vermilion(EntityRendererProvider.Context ctx) {
            super(ctx, new VermilionBirdModel(ctx.bakeLayer(VermilionBirdModel.LAYER)), 0.4f);
        }

        @Override
        public VermilionBirdRenderState createRenderState() {
            return new VermilionBirdRenderState();
        }

        @Override
        public void extractRenderState(SpiritPetEntity e, VermilionBirdRenderState s, float partial) {
            super.extractRenderState(e, s, partial);
            s.attacking = e.isCasting();
            s.scattering = false;
            s.perched = e.isPassenger() || (e.onGround() && e.getDeltaMovement().horizontalDistanceSqr() < 1.0e-3);
        }

        @Override
        protected void scale(VermilionBirdRenderState s, PoseStack pose) {
            pose.scale(0.7f, 0.7f, 0.7f);
            pose.translate(0.0f, s.perched ? -0.06f : 0.25f, 0.0f);
        }

        @Override
        protected int getBlockLightLevel(SpiritPetEntity e, BlockPos pos) {
            return 15;
        }

        @Override
        public Identifier getTextureLocation(VermilionBirdRenderState s) {
            return TEX;
        }
    }

    public static class Tortoise extends MobRenderer<SpiritPetEntity, BlackTortoiseRenderState, BlackTortoiseModel> {
        private static final Identifier TEX = AnimalFolklore.id("textures/entity/black_tortoise.png");

        public Tortoise(EntityRendererProvider.Context ctx) {
            super(ctx, new BlackTortoiseModel(ctx.bakeLayer(BlackTortoiseModel.LAYER)), 0.6f);
        }

        @Override
        public BlackTortoiseRenderState createRenderState() {
            return new BlackTortoiseRenderState();
        }

        @Override
        public void extractRenderState(SpiritPetEntity e, BlackTortoiseRenderState s, float partial) {
            super.extractRenderState(e, s, partial);
            s.bossState = BlackTortoiseEntity.ROAMING;
            s.stateAge = e.tickCount + partial;
            s.swimming = e.isInWater();
        }

        @Override
        protected void scale(BlackTortoiseRenderState s, PoseStack pose) {
            pose.scale(2.4f, 2.4f, 2.4f);
        }

        @Override
        public Identifier getTextureLocation(BlackTortoiseRenderState s) {
            return TEX;
        }
    }

    public static class Tiger extends MobRenderer<SpiritPetEntity, WhiteTigerRenderState, WhiteTigerModel> {
        private static final Identifier TEX = AnimalFolklore.id("textures/entity/white_tiger.png");

        public Tiger(EntityRendererProvider.Context ctx) {
            super(ctx, new WhiteTigerModel(ctx.bakeLayer(WhiteTigerModel.LAYER)), 0.5f);
        }

        @Override
        public WhiteTigerRenderState createRenderState() {
            return new WhiteTigerRenderState();
        }

        @Override
        public void extractRenderState(SpiritPetEntity e, WhiteTigerRenderState s, float partial) {
            super.extractRenderState(e, s, partial);
            s.bossState = WhiteTigerEntity.PROWL;
            s.stateAge = e.tickCount + partial;
        }

        @Override
        protected void scale(WhiteTigerRenderState s, PoseStack pose) {
            pose.scale(1.6f, 1.6f, 1.6f);
        }

        @Override
        public Identifier getTextureLocation(WhiteTigerRenderState s) {
            return TEX;
        }
    }

    public static class Dragon extends MobRenderer<SpiritPetEntity, AzureDragonRenderState, AzureDragonModel> {
        private static final Identifier TEX = AnimalFolklore.id("textures/entity/azure_dragon.png");

        public Dragon(EntityRendererProvider.Context ctx) {
            super(ctx, new AzureDragonModel(ctx.bakeLayer(AzureDragonModel.LAYER)), 0.0f);
        }

        @Override
        public AzureDragonRenderState createRenderState() {
            return new AzureDragonRenderState();
        }

        @Override
        public void extractRenderState(SpiritPetEntity e, AzureDragonRenderState s, float partial) {
            super.extractRenderState(e, s, partial);
            s.bossState = AzureDragonEntity.CIRCLING;
            s.stateAge = e.tickCount + partial;
            s.waveTime = e.tickCount + partial;
            s.waveSpeed = 1.0f;
            s.waveCoil = 1.0f;
            s.storm = e.isCasting();
            s.coiled = e.isPassenger() || (e.onGround() && e.getDeltaMovement().horizontalDistanceSqr() < 1.0e-3);   // 어깨 위·쉴 때 똬리
        }

        @Override
        protected void scale(AzureDragonRenderState s, PoseStack pose) {
            pose.scale(0.45f, 0.45f, 0.45f);
        }

        @Override
        protected float getFlipDegrees() {
            return 0.0f;
        }

        @Override
        protected int getBlockLightLevel(SpiritPetEntity e, BlockPos pos) {
            return Math.max(10, super.getBlockLightLevel(e, pos));
        }

        @Override
        public Identifier getTextureLocation(AzureDragonRenderState s) {
            return TEX;
        }
    }

    public static class Qilin extends MobRenderer<SpiritPetEntity, QilinRenderState, QilinModel> {
        private static final Identifier TEX = AnimalFolklore.id("textures/entity/qilin.png");

        public Qilin(EntityRendererProvider.Context ctx) {
            super(ctx, new QilinModel(ctx.bakeLayer(QilinModel.LAYER)), 0.6f);
        }

        @Override
        public QilinRenderState createRenderState() {
            return new QilinRenderState();
        }

        @Override
        public void extractRenderState(SpiritPetEntity e, QilinRenderState s, float partial) {
            super.extractRenderState(e, s, partial);
            s.cast = e.isCasting() ? com.example.animalfolklore.qilin.QilinEntity.KICK : 0;
        }

        @Override
        protected void scale(QilinRenderState s, PoseStack pose) {
            pose.scale(0.8f, 0.8f, 0.8f);
        }

        @Override
        public Identifier getTextureLocation(QilinRenderState s) {
            return TEX;
        }
    }

    /** 소형 영물: 몹 모델을 그대로 (성년기 = 원래 크기). */
    public static class FireRat extends MobRenderer<SpiritPetEntity, com.example.animalfolklore.client.renderer.FireRatRenderState, com.example.animalfolklore.client.model.FireRatModel> {
        private static final Identifier TEX = AnimalFolklore.id("textures/entity/fire_rat.png");

        public FireRat(EntityRendererProvider.Context ctx) {
            super(ctx, new com.example.animalfolklore.client.model.FireRatModel(ctx.bakeLayer(com.example.animalfolklore.client.model.FireRatModel.LAYER)), 0.25f);
        }

        @Override
        public com.example.animalfolklore.client.renderer.FireRatRenderState createRenderState() {
            return new com.example.animalfolklore.client.renderer.FireRatRenderState();
        }

        @Override
        public Identifier getTextureLocation(com.example.animalfolklore.client.renderer.FireRatRenderState s) {
            return TEX;
        }
    }

    public static class Bulgasari extends MobRenderer<SpiritPetEntity, com.example.animalfolklore.client.renderer.BulgasariRenderState, com.example.animalfolklore.client.model.BulgasariModel> {
        private static final Identifier TEX = AnimalFolklore.id("textures/entity/bulgasari.png");

        public Bulgasari(EntityRendererProvider.Context ctx) {
            super(ctx, new com.example.animalfolklore.client.model.BulgasariModel(ctx.bakeLayer(com.example.animalfolklore.client.model.BulgasariModel.LAYER)), 0.6f);
        }

        @Override
        public com.example.animalfolklore.client.renderer.BulgasariRenderState createRenderState() {
            return new com.example.animalfolklore.client.renderer.BulgasariRenderState();
        }

        @Override
        public void extractRenderState(SpiritPetEntity e, com.example.animalfolklore.client.renderer.BulgasariRenderState s, float partial) {
            super.extractRenderState(e, s, partial);
            s.eating = 0;
            s.attackProgress = e.getAttackAnim(partial);
        }

        @Override
        public Identifier getTextureLocation(com.example.animalfolklore.client.renderer.BulgasariRenderState s) {
            return TEX;
        }
    }

    public static class Raiju extends MobRenderer<SpiritPetEntity, com.example.animalfolklore.client.renderer.RaijuRenderState, com.example.animalfolklore.client.model.RaijuModel> {
        private static final Identifier TEX = AnimalFolklore.id("textures/entity/raiju.png");

        public Raiju(EntityRendererProvider.Context ctx) {
            super(ctx, new com.example.animalfolklore.client.model.RaijuModel(ctx.bakeLayer(com.example.animalfolklore.client.model.RaijuModel.LAYER)), 0.3f);
        }

        @Override
        public com.example.animalfolklore.client.renderer.RaijuRenderState createRenderState() {
            return new com.example.animalfolklore.client.renderer.RaijuRenderState();
        }

        @Override
        public Identifier getTextureLocation(com.example.animalfolklore.client.renderer.RaijuRenderState s) {
            return TEX;
        }
    }

    public static class Kappa extends MobRenderer<SpiritPetEntity, com.example.animalfolklore.client.renderer.KappaRenderState, com.example.animalfolklore.client.model.KappaModel> {
        private static final Identifier TEX = AnimalFolklore.id("textures/entity/kappa.png");

        public Kappa(EntityRendererProvider.Context ctx) {
            super(ctx, new com.example.animalfolklore.client.model.KappaModel(ctx.bakeLayer(com.example.animalfolklore.client.model.KappaModel.LAYER)), 0.35f);
        }

        @Override
        public com.example.animalfolklore.client.renderer.KappaRenderState createRenderState() {
            return new com.example.animalfolklore.client.renderer.KappaRenderState();
        }

        @Override
        public void extractRenderState(SpiritPetEntity e, com.example.animalfolklore.client.renderer.KappaRenderState s, float partial) {
            super.extractRenderState(e, s, partial);
            s.attackProgress = e.getAttackAnim(partial);
        }

        @Override
        public Identifier getTextureLocation(com.example.animalfolklore.client.renderer.KappaRenderState s) {
            return TEX;
        }
    }
}
