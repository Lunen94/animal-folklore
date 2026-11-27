package com.example.animalfolklore.norse.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.norse.NorseRegistry;
import com.example.animalfolklore.wfolk.client.WHumanoidModel;
import com.example.animalfolklore.wfolk.client.WHumanoidModel.Kind;
import com.example.animalfolklore.wfolk.client.WfolkRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** 네더 북유럽 라인 렌더러 (모델 층 등록은 WfolkClient가 Kind 전부를 한꺼번에 한다). */
@EventBusSubscriber(modid = AnimalFolklore.MODID, value = Dist.CLIENT)
public final class NorseClient {
    private NorseClient() {}

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(NorseRegistry.DVERGR.get(), ctx -> new WfolkRenderer<>(ctx, new WHumanoidModel(ctx.bakeLayer(WHumanoidModel.layer(Kind.DVERGR)), Kind.DVERGR), "dvergr", 0.5f, 0.62f, false));
        event.registerEntityRenderer(NorseRegistry.MUSPEL_MINION.get(), ctx -> new WfolkRenderer<>(ctx, new WHumanoidModel(ctx.bakeLayer(WHumanoidModel.layer(Kind.MUSPEL)), Kind.MUSPEL), "muspel_minion", 0.5f, 1.05f, true));
        event.registerEntityRenderer(NorseRegistry.HEL_DEAD.get(), ctx -> new WfolkRenderer<>(ctx, new WHumanoidModel(ctx.bakeLayer(WHumanoidModel.layer(Kind.HEL_DEAD)), Kind.HEL_DEAD), "hel_dead", 0.5f, 1.0f, false));
    }
}
