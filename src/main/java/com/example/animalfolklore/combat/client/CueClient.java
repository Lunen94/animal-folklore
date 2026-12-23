package com.example.animalfolklore.combat.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.combat.AttackMark;
import com.example.animalfolklore.combat.Cue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.LightningBoltRenderer;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/** 공격 예고 그리기와 화면 흔들림. */
@EventBusSubscriber(modid = AnimalFolklore.MODID, value = Dist.CLIENT)
public final class CueClient {
    private CueClient() {}

    private static float shake;
    private static double lastTime;

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Cue.MARK.get(), AttackMarkRenderer::new);
        event.registerEntityRenderer(Cue.QUIET_BOLT.get(), LightningBoltRenderer::new);
    }

    /** 충격파가 생긴 순간, 가까울수록 세게 흔든다. */
    @SubscribeEvent
    static void onTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof AttackMark m) || !m.level().isClientSide() || m.tickCount != 1 || m.shake() <= 0.0f) return;
        var p = Minecraft.getInstance().player;
        if (p == null) return;
        float near = 1.0f - Mth.clamp((float) p.distanceTo(m) / (16.0f + 12.0f * m.shake()), 0.0f, 1.0f);
        shake = Math.max(shake, Math.min(2.5f, m.shake()) * near);
    }

    /** 설정의 "화면 왜곡 효과" 배율을 따른다 (0 이면 흔들리지 않는다). */
    @SubscribeEvent
    static void onCamera(ViewportEvent.ComputeCameraAngles event) {
        var mc = Minecraft.getInstance();
        if (shake <= 0.01f || mc.player == null) return;
        double now = mc.player.tickCount + event.getPartialTick();
        double dt = now < lastTime ? 1.0 : Mth.clamp(now - lastTime, 0.0, 1.0);   // 되살아나면 시간이 처음부터 다시 흐른다
        lastTime = now;
        float k = shake * mc.options.screenEffectScale().get().floatValue();
        event.setPitch(event.getPitch() + k * 0.9f * Mth.sin((float) (now * 2.9)));
        event.setYaw(event.getYaw() + k * 0.5f * Mth.sin((float) (now * 3.7 + 1.0)));
        event.setRoll(event.getRoll() + k * 0.7f * Mth.sin((float) (now * 3.3 + 2.0)));
        shake *= (float) Math.pow(0.84, dt);
    }
}
