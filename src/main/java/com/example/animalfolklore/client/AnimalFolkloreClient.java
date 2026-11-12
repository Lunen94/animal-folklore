package com.example.animalfolklore.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.client.model.ChupacabraModel;
import com.example.animalfolklore.client.model.HaetaeModel;
import com.example.animalfolklore.client.model.JiangshiModel;
import com.example.animalfolklore.client.model.PhoenixModel;
import com.example.animalfolklore.client.model.RedcapModel;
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
        event.registerLayerDefinition(PhoenixModel.LAYER, PhoenixModel::createBodyLayer);
        event.registerLayerDefinition(JiangshiModel.LAYER, JiangshiModel::createBodyLayer);
        event.registerLayerDefinition(RedcapModel.LAYER, RedcapModel::createBodyLayer);
    }

    @SubscribeEvent
    static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.CHUPACABRA.get(), ChupacabraRenderer::new);
        event.registerEntityRenderer(ModEntities.HAETAE.get(), HaetaeRenderer::new);
        event.registerEntityRenderer(ModEntities.PHOENIX.get(), PhoenixRenderer::new);
        event.registerEntityRenderer(ModEntities.JIANGSHI.get(), JiangshiRenderer::new);
        event.registerEntityRenderer(ModEntities.REDCAP.get(), RedcapRenderer::new);
    }
}
