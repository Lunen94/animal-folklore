package com.example.animalfolklore.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.model.ChupacabraModel;
import com.example.animalfolklore.client.model.HaetaeModel;
import com.example.animalfolklore.client.model.JiangshiModel;
import com.example.animalfolklore.client.model.PhoenixModel;
import com.example.animalfolklore.client.model.RedcapModel;
import com.example.animalfolklore.client.model.BulgasariModel;
import com.example.animalfolklore.client.renderer.BulgasariRenderer;
import com.example.animalfolklore.client.renderer.VermilionBirdRenderer;
import com.example.animalfolklore.client.model.VermilionBirdModel;
import com.example.animalfolklore.client.model.FireRatModel;
import com.example.animalfolklore.client.model.BlackTortoiseModel;
import com.example.animalfolklore.client.model.WhiteTigerModel;
import com.example.animalfolklore.client.model.AzureDragonModel;
import com.example.animalfolklore.client.renderer.AzureDragonRenderer;
import com.example.animalfolklore.client.model.JangsanbeomModel;
import com.example.animalfolklore.client.renderer.JangsanbeomRenderer;
import com.example.animalfolklore.client.renderer.WhiteTigerRenderer;
import com.example.animalfolklore.client.renderer.BlackTortoiseRenderer;
import com.example.animalfolklore.client.model.SalamanderModel;
import com.example.animalfolklore.client.renderer.FireRatRenderer;
import com.example.animalfolklore.client.renderer.SalamanderRenderer;
import com.example.animalfolklore.client.model.DokkaebiFireModel;
import com.example.animalfolklore.client.renderer.DokkaebiFireRenderer;
import com.example.animalfolklore.client.model.KappaModel;
import com.example.animalfolklore.client.renderer.KappaRenderer;
import com.example.animalfolklore.client.model.EodukshiniModel;
import com.example.animalfolklore.client.renderer.EodukshiniRenderer;
import com.example.animalfolklore.client.model.JackalopeModel;
import com.example.animalfolklore.client.renderer.JackalopeRenderer;
import com.example.animalfolklore.client.renderer.ChupacabraRenderer;
import com.example.animalfolklore.client.renderer.HaetaeRenderer;
import com.example.animalfolklore.client.renderer.JiangshiRenderer;
import com.example.animalfolklore.client.renderer.PhoenixRenderer;
import com.example.animalfolklore.client.renderer.RedcapRenderer;
import com.example.animalfolklore.registry.ModEntities;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** 클라이언트 전용: 모델 레이어와 렌더러 등록. 몹을 추가하면 여기에 한 줄씩 추가한다. */
@Mod(value = AnimalFolklore.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = AnimalFolklore.MODID, value = Dist.CLIENT)
public class AnimalFolkloreClient {

    @SubscribeEvent
    static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ChupacabraModel.LAYER, ChupacabraModel::createBodyLayer);
        event.registerLayerDefinition(HaetaeModel.LAYER, HaetaeModel::createBodyLayer);
        event.registerLayerDefinition(com.example.animalfolklore.client.model.DraugrModel.LAYER, com.example.animalfolklore.client.model.DraugrModel::createBodyLayer);
        event.registerLayerDefinition(com.example.animalfolklore.client.model.WaterGhostModel.LAYER, com.example.animalfolklore.client.model.WaterGhostModel::createBodyLayer);
        event.registerLayerDefinition(com.example.animalfolklore.client.model.RaijuModel.LAYER, com.example.animalfolklore.client.model.RaijuModel::createBodyLayer);
        event.registerLayerDefinition(com.example.animalfolklore.client.model.HarpyModel.LAYER, com.example.animalfolklore.client.model.HarpyModel::createBodyLayer);
        event.registerLayerDefinition(com.example.animalfolklore.client.model.PoludnitsaModel.LAYER, com.example.animalfolklore.client.model.PoludnitsaModel::createBodyLayer);
        event.registerLayerDefinition(PhoenixModel.LAYER, PhoenixModel::createBodyLayer);
        event.registerLayerDefinition(JiangshiModel.LAYER, JiangshiModel::createBodyLayer);
        event.registerLayerDefinition(RedcapModel.LAYER, RedcapModel::createBodyLayer);
        event.registerLayerDefinition(BulgasariModel.LAYER, BulgasariModel::createBodyLayer);
        event.registerLayerDefinition(VermilionBirdModel.LAYER, VermilionBirdModel::createBodyLayer);
        event.registerLayerDefinition(FireRatModel.LAYER, FireRatModel::createBodyLayer);
        event.registerLayerDefinition(BlackTortoiseModel.LAYER, BlackTortoiseModel::createBodyLayer);
        event.registerLayerDefinition(WhiteTigerModel.LAYER, WhiteTigerModel::createBodyLayer);
        event.registerLayerDefinition(AzureDragonModel.LAYER, AzureDragonModel::createBodyLayer);
        event.registerLayerDefinition(JangsanbeomModel.LAYER, JangsanbeomModel::createBodyLayer);
        event.registerLayerDefinition(SalamanderModel.LAYER, SalamanderModel::createBodyLayer);
        event.registerLayerDefinition(DokkaebiFireModel.LAYER, DokkaebiFireModel::createBodyLayer);
        event.registerLayerDefinition(KappaModel.LAYER, KappaModel::createBodyLayer);
        event.registerLayerDefinition(EodukshiniModel.LAYER, EodukshiniModel::createBodyLayer);
        event.registerLayerDefinition(JackalopeModel.LAYER, JackalopeModel::createBodyLayer);
    }

    @SubscribeEvent
    static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.CHUPACABRA.get(), ChupacabraRenderer::new);
        event.registerEntityRenderer(ModEntities.HAETAE.get(), HaetaeRenderer::new);
        event.registerEntityRenderer(ModEntities.PHOENIX.get(), PhoenixRenderer::new);
        event.registerEntityRenderer(ModEntities.JIANGSHI.get(), JiangshiRenderer::new);
        event.registerEntityRenderer(ModEntities.REDCAP.get(), RedcapRenderer::new);
        event.registerEntityRenderer(ModEntities.BULGASARI.get(), BulgasariRenderer::new);
        event.registerEntityRenderer(ModEntities.VERMILION_BIRD.get(), VermilionBirdRenderer::new);
        event.registerEntityRenderer(ModEntities.DOKKAEBI_FIRE.get(), DokkaebiFireRenderer::new);
        event.registerEntityRenderer(ModEntities.KAPPA.get(), KappaRenderer::new);
        event.registerEntityRenderer(ModEntities.EODUKSHINI.get(), EodukshiniRenderer::new);
        event.registerEntityRenderer(ModEntities.JACKALOPE.get(), JackalopeRenderer::new);
        event.registerEntityRenderer(ModEntities.FIRE_RAT.get(), FireRatRenderer::new);
        event.registerEntityRenderer(ModEntities.BLACK_TORTOISE.get(), BlackTortoiseRenderer::new);
        event.registerEntityRenderer(ModEntities.WHITE_TIGER.get(), WhiteTigerRenderer::new);
        event.registerEntityRenderer(ModEntities.AZURE_DRAGON.get(), AzureDragonRenderer::new);
        event.registerEntityRenderer(ModEntities.JANGSANBEOM.get(), JangsanbeomRenderer::new);
        event.registerEntityRenderer(ModEntities.DRAUGR.get(), com.example.animalfolklore.client.renderer.DraugrRenderer::new);
        event.registerEntityRenderer(ModEntities.WATER_GHOST.get(), com.example.animalfolklore.client.renderer.WaterGhostRenderer::new);
        event.registerEntityRenderer(ModEntities.RAIJU.get(), com.example.animalfolklore.client.renderer.RaijuRenderer::new);
        event.registerEntityRenderer(ModEntities.HARPY.get(), com.example.animalfolklore.client.renderer.HarpyRenderer::new);
        event.registerEntityRenderer(ModEntities.POLUDNITSA.get(), com.example.animalfolklore.client.renderer.PoludnitsaRenderer::new);
        event.registerEntityRenderer(ModEntities.SALAMANDER.get(), SalamanderRenderer::new);
    }
}
