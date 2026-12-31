package com.example.animalfolklore.gear.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.gear.BeastGear;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.ArmorStandRenderer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.PlayerModelType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** 신수 갑주 입체 모델 등록 + 플레이어·마네킹·갑옷 거치대에 그리기 층을 붙인다. */
@EventBusSubscriber(modid = AnimalFolklore.MODID, value = Dist.CLIENT)
public final class BeastGearClient {
    private BeastGearClient() {}

    private static final ModelLayerLocation[] LAYERS = new ModelLayerLocation[WornGear.SETS.length];
    static {
        for (int i = 0; i < LAYERS.length; i++) LAYERS[i] = new ModelLayerLocation(AnimalFolklore.id("worn_" + WornGear.SETS[i]), "main");
    }

    /** 이름으로 모델 하나 굽기 (장신구 겉옷: CraftClient). */
    public static BeastArmorModel bake(EntityRenderersEvent.AddLayers event, String name) {
        for (int i = 0; i < LAYERS.length; i++) if (WornGear.SETS[i].equals(name)) return new BeastArmorModel(event.getEntityModels().bakeLayer(LAYERS[i]), i);
        throw new IllegalArgumentException(name);
    }

    /** 이름으로 모델 하나 굽기 (1인칭 장갑: ClawGloveHands). */
    public static BeastArmorModel bake(String name) {
        for (int i = 0; i < LAYERS.length; i++) if (WornGear.SETS[i].equals(name)) return new BeastArmorModel(net.minecraft.client.Minecraft.getInstance().getEntityModels().bakeLayer(LAYERS[i]), i);
        throw new IllegalArgumentException(name);
    }

    /** 기린·청룡 지팡이, 현무 망치 1인칭 휘두르기 (WeaponMotion.firstPerson). */
    @SubscribeEvent
    static void extensions(net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent event) {
        event.registerItem(new net.neoforged.neoforge.client.extensions.common.IClientItemExtensions() {
            @Override
            public boolean applyForgeHandTransform(com.mojang.blaze3d.vertex.PoseStack pose, net.minecraft.client.player.LocalPlayer player,
                                                   net.minecraft.world.entity.HumanoidArm arm, net.minecraft.world.item.ItemStack stack,
                                                   float partialTick, float equipProcess, float swingProcess) {
                return WeaponMotion.firstPerson(pose, arm, stack, equipProcess, swingProcess);
            }
        }, BeastGear.QILIN_STAFF.get(), BeastGear.AZURE_DRAGON_STAFF.get(), BeastGear.BLACK_TORTOISE_HAMMER.get(), BeastGear.WHITE_TIGER_CLAWS.get(),
                com.example.animalfolklore.gear.MythicGear.FROZEN_WAR_MACE.get());
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(BeastGear.QILIN_BOLT.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(BeastGear.QILIN_SPIRIT.get(), QilinSpiritRenderer::new);
    }

    /** 기린 지팡이로 허공을 휘두르면 서버에 알려 기운을 쏜다 (적을 때리면 서버의 공격 이벤트가 쏜다). */
    @SubscribeEvent
    static void leftClickEmpty(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickEmpty event) {
        if ((event.getItemStack().is(BeastGear.QILIN_STAFF.get()) || event.getItemStack().is(BeastGear.AZURE_DRAGON_STAFF.get()) || event.getItemStack().is(com.example.animalfolklore.craft.SkyRegistry.THUNDER_WAND.get())
                || event.getItemStack().is(com.example.animalfolklore.craft.CommonGear.SICKLE.get()) || com.example.animalfolklore.craft.SpoilsGear.isWand(event.getItemStack())
                || event.getItemStack().is(com.example.animalfolklore.craft.GuardianLineRegistry.BIFANG_FAN.get())
                || event.getItemStack().is(com.example.animalfolklore.craft.GuardianLineRegistry.HELLFIRE_SPEAR.get())) && event.getHand() == net.minecraft.world.InteractionHand.MAIN_HAND) {
            net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(com.example.animalfolklore.gear.QilinSwingPayload.INSTANCE);
        }
    }

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        for (int i = 0; i < LAYERS.length; i++) {
            LayerDefinition d = WornGear.MODELS[i].get();
            event.registerLayerDefinition(LAYERS[i], () -> d);
        }
    }

    private static BeastArmorModel[] bake(EntityRenderersEvent.AddLayers event) {
        BeastArmorModel[] m = new BeastArmorModel[LAYERS.length];
        for (int i = 0; i < LAYERS.length; i++) m[i] = new BeastArmorModel(event.getEntityModels().bakeLayer(LAYERS[i]), i);
        return m;
    }

    @SubscribeEvent
    static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (PlayerModelType skin : event.getSkins()) {
            var player = event.getPlayerRenderer(skin);
            if (player != null) player.addLayer(new BeastArmorLayer<>(player, bake(event)));
            var mannequin = event.getMannequinRenderer(skin);
            if (mannequin != null) mannequin.addLayer(new BeastArmorLayer<>(mannequin, bake(event)));
        }
        ArmorStandRenderer stand = event.getRenderer(EntityType.ARMOR_STAND);
        if (stand != null) stand.addLayer(new BeastArmorLayer<>(stand, bake(event)));
    }
}
