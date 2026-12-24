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
            this.addLayer(new com.example.animalfolklore.norse.client.GlowLayer<>(this, "vermilion_bird"));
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
            this.addLayer(new com.example.animalfolklore.norse.client.GlowLayer<>(this, "black_tortoise"));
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
            this.addLayer(new com.example.animalfolklore.norse.client.GlowLayer<>(this, "white_tiger"));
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
            this.addLayer(new com.example.animalfolklore.norse.client.GlowLayer<>(this, s -> s.storm ? "azure_dragon_storm" : "azure_dragon"));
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
            this.addLayer(new com.example.animalfolklore.norse.client.GlowLayer<>(this, "qilin"));
        }

        @Override
        public QilinRenderState createRenderState() {
            return new QilinRenderState();
        }

        @Override
        public void extractRenderState(SpiritPetEntity e, QilinRenderState s, float partial) {
            super.extractRenderState(e, s, partial);
            s.cast = e.isCasting() ? com.example.animalfolklore.qilin.QilinEntity.KICK : 0;
            s.castAge = com.example.animalfolklore.client.geo.BossPose.age(e, s.cast, partial);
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

    /** 수호 영물: 중간보스 모델을 줄여서 (성년기 크기는 아래 배율). 단계 크기는 엔티티 배율이 맡는다. */
    public static class Bifang extends MobRenderer<SpiritPetEntity, com.example.animalfolklore.midboss.client.BifangRenderState, com.example.animalfolklore.midboss.client.BifangModel> {
        private static final Identifier TEX = AnimalFolklore.id("textures/entity/bifang.png");

        public Bifang(EntityRendererProvider.Context ctx) {
            super(ctx, new com.example.animalfolklore.midboss.client.BifangModel(ctx.bakeLayer(com.example.animalfolklore.midboss.client.BifangModel.LAYER)), 0.35f);
            this.addLayer(new com.example.animalfolklore.norse.client.GlowLayer<>(this, "bifang"));
        }

        @Override
        public com.example.animalfolklore.midboss.client.BifangRenderState createRenderState() {
            return new com.example.animalfolklore.midboss.client.BifangRenderState();
        }

        @Override
        public void extractRenderState(SpiritPetEntity e, com.example.animalfolklore.midboss.client.BifangRenderState s, float partial) {
            super.extractRenderState(e, s, partial);
            s.flying = !e.onGround();
            s.state = s.flying ? com.example.animalfolklore.midboss.BifangEntity.CIRCLE : com.example.animalfolklore.midboss.BifangEntity.PERCH;
            s.stateAge = 100;
        }

        @Override
        protected void scale(com.example.animalfolklore.midboss.client.BifangRenderState s, PoseStack pose) {
            pose.scale(1.0f, 1.0f, 1.0f);
        }

        @Override
        public Identifier getTextureLocation(com.example.animalfolklore.midboss.client.BifangRenderState s) {
            return TEX;
        }
    }

    public static class Luwu extends MobRenderer<SpiritPetEntity, com.example.animalfolklore.midboss.client.LuwuRenderState, com.example.animalfolklore.midboss.client.LuwuModel> {
        private static final Identifier TEX = AnimalFolklore.id("textures/entity/luwu.png");

        public Luwu(EntityRendererProvider.Context ctx) {
            super(ctx, new com.example.animalfolklore.midboss.client.LuwuModel(ctx.bakeLayer(com.example.animalfolklore.midboss.client.LuwuModel.LAYER)), 0.5f);
            this.addLayer(new com.example.animalfolklore.norse.client.GlowLayer<>(this, "luwu"));
        }

        @Override
        public com.example.animalfolklore.midboss.client.LuwuRenderState createRenderState() {
            return new com.example.animalfolklore.midboss.client.LuwuRenderState();
        }

        @Override
        public void extractRenderState(SpiritPetEntity e, com.example.animalfolklore.midboss.client.LuwuRenderState s, float partial) {
            super.extractRenderState(e, s, partial);
            s.state = com.example.animalfolklore.midboss.LuwuEntity.PROWL;
            s.stateAge = 100;
        }

        @Override
        protected void scale(com.example.animalfolklore.midboss.client.LuwuRenderState s, PoseStack pose) {
            pose.scale(0.8f, 0.8f, 0.8f);
        }

        @Override
        public Identifier getTextureLocation(com.example.animalfolklore.midboss.client.LuwuRenderState s) {
            return TEX;
        }
    }

    public static class EarthTurtle extends MobRenderer<SpiritPetEntity, com.example.animalfolklore.aspido.client.AspidoRenderState, com.example.animalfolklore.aspido.client.AspidoModel> {
        private static final Identifier TEX = AnimalFolklore.id("textures/entity/aspidochelone.png");

        public EarthTurtle(EntityRendererProvider.Context ctx) {
            super(ctx, new com.example.animalfolklore.aspido.client.AspidoModel(ctx.bakeLayer(com.example.animalfolklore.aspido.client.AspidoModel.LAYER)), 0.6f);
            this.addLayer(new com.example.animalfolklore.norse.client.GlowLayer<>(this, "aspidochelone"));
        }

        @Override
        public com.example.animalfolklore.aspido.client.AspidoRenderState createRenderState() {
            return new com.example.animalfolklore.aspido.client.AspidoRenderState();
        }

        @Override
        protected void scale(com.example.animalfolklore.aspido.client.AspidoRenderState s, PoseStack pose) {
            pose.scale(0.35f, 0.35f, 0.35f);   // 보스는 4배 (등에 섬), 영물은 섬 없이 작게
        }

        @Override
        protected float getFlipDegrees() {
            return 0.0f;
        }

        @Override
        public Identifier getTextureLocation(com.example.animalfolklore.aspido.client.AspidoRenderState s) {
            return TEX;
        }
    }

    public static class Raiju extends MobRenderer<SpiritPetEntity, com.example.animalfolklore.client.renderer.RaijuRenderState, com.example.animalfolklore.client.model.RaijuModel> {
        private static final Identifier TEX = AnimalFolklore.id("textures/entity/raiju.png");

        public Raiju(EntityRendererProvider.Context ctx) {
            super(ctx, new com.example.animalfolklore.client.model.RaijuModel(ctx.bakeLayer(com.example.animalfolklore.client.model.RaijuModel.LAYER)), 0.3f);
            this.addLayer(new com.example.animalfolklore.norse.client.GlowLayer<>(this, "raiju"));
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

    /** 해태: 마을의 해태와 같은 모델 (성년기가 원래 크기, 돌 석상 모습은 없음). */
    public static class Haetae extends MobRenderer<SpiritPetEntity, com.example.animalfolklore.client.renderer.HaetaeRenderState, com.example.animalfolklore.client.model.HaetaeModel> {
        private static final Identifier TEX = AnimalFolklore.id("textures/entity/haetae.png");

        public Haetae(EntityRendererProvider.Context ctx) {
            super(ctx, new com.example.animalfolklore.client.model.HaetaeModel(ctx.bakeLayer(com.example.animalfolklore.client.model.HaetaeModel.LAYER)), 0.6f);
            this.addLayer(new com.example.animalfolklore.norse.client.GlowLayer<>(this, "haetae"));
        }

        @Override
        public com.example.animalfolklore.client.renderer.HaetaeRenderState createRenderState() {
            return new com.example.animalfolklore.client.renderer.HaetaeRenderState();
        }

        @Override
        public void extractRenderState(SpiritPetEntity e, com.example.animalfolklore.client.renderer.HaetaeRenderState s, float partial) {
            super.extractRenderState(e, s, partial);
            s.statue = e.isPassenger();   // 어깨 위에서는 앉은 자세 (텍스처는 그대로)
            s.biteProgress = e.getAttackAnim(partial);
        }

        @Override
        public Identifier getTextureLocation(com.example.animalfolklore.client.renderer.HaetaeRenderState s) {
            return TEX;
        }
    }
}
