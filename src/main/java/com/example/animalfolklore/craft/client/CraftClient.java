package com.example.animalfolklore.craft.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.compat.Accessories;
import com.example.animalfolklore.craft.CraftRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;

@EventBusSubscriber(modid = AnimalFolklore.MODID, value = Dist.CLIENT)
public final class CraftClient {
    private static final DustParticleOptions GOLD = new DustParticleOptions(0xFFD86A, 0.7f);
    private static final DustParticleOptions SILVER = new DustParticleOptions(0xE4ECF4, 0.6f);

    private CraftClient() {}

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(WornTopModel.LAYER, WornTopModel::createLayer);
        event.registerLayerDefinition(HaloModel.LAYER, HaloModel::createLayer);
        event.registerLayerDefinition(GloveModel.LAYER, GloveModel::createLayer);
        event.registerLayerDefinition(CapeModel.LAYER, CapeModel::createLayer);
        event.registerLayerDefinition(BeltModel.LAYER, BeltModel::createLayer);
    }

    @SubscribeEvent
    static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (PlayerModelType skin : event.getSkins()) {
            var player = event.getPlayerRenderer(skin);
            if (player != null) player.addLayer(new CraftWearLayer<>(player,
                    new HumanoidModel<>(event.getEntityModels().bakeLayer(WornTopModel.LAYER)),
                    new HaloModel(event.getEntityModels().bakeLayer(HaloModel.LAYER)),
                    new HumanoidModel<>(event.getEntityModels().bakeLayer(GloveModel.LAYER)),
                    new CapeModel(event.getEntityModels().bakeLayer(CapeModel.LAYER)),
                    new BeltModel(event.getEntityModels().bakeLayer(BeltModel.LAYER))));
        }
    }

    @SubscribeEvent
    @SuppressWarnings({"unchecked", "rawtypes"})
    static void renderState(RegisterRenderStateModifiersEvent event) {
        event.registerEntityModifier((Class) LivingEntityRenderer.class, (java.util.function.BiConsumer<LivingEntity, LivingEntityRenderState>) CraftClient::modify);
    }

    static void modify(LivingEntity e, LivingEntityRenderState s) {
        if (!(e instanceof Player p) || !(s instanceof HumanoidRenderState)) return;
        int top = Accessories.isWearing(p, "body", CraftRegistry.FUR_COAT.get()) ? 1
                : Accessories.isWearing(p, "body", CraftRegistry.MAMMOTH_BONE_ARMOR.get()) ? 2 : 0;
        s.setRenderData(CraftRenderData.TOP, top);
        s.setRenderData(CraftRenderData.HALO, Accessories.isWearing(p, "curio", CraftRegistry.HALO.get()));
        s.setRenderData(CraftRenderData.GLOVES, p.getMainHandItem().is(com.example.animalfolklore.craft.GuardianLineRegistry.AMAROK_CLAW_GLOVES.get()));
        s.setRenderData(CraftRenderData.CAPE, Accessories.isWearing(p, "back", com.example.animalfolklore.craft.GuardianLineRegistry.BLACK_WAVE_CAPE.get()));
        s.setRenderData(CraftRenderData.BELT, Accessories.isWearing(p, "belt", com.example.animalfolklore.craft.GuardianLineRegistry.WHITE_TIGER_BELT.get()));
    }

    /** 광배를 쓴 플레이어 둘레에 금빛·은빛 알갱이가 천천히 맴돈다. */
    @SubscribeEvent
    static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.isPaused() || mc.player == null) return;
        long t = mc.level.getGameTime();
        if (t % 2 != 0) return;
        for (Player p : mc.level.players()) {
            if (p.isInvisible() || p.distanceToSqr(mc.player) > 48 * 48 || !Accessories.isWearing(p, "curio", CraftRegistry.HALO.get())) continue;
            for (int i = 0; i < 2; i++) {
                float a = t * 0.09f + i * Mth.PI + p.getId();
                double r = 0.75 + 0.1 * Mth.sin(t * 0.05f + i);
                double y = p.getY() + 0.9 + 0.7 * Mth.sin(t * 0.04f + i * 1.7f);
                mc.level.addParticle(i == 0 ? GOLD : SILVER, p.getX() + Mth.cos(a) * r, y, p.getZ() + Mth.sin(a) * r, 0.0, 0.01, 0.0);
            }
        }
    }
}
