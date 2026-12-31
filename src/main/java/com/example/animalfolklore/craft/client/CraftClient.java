package com.example.animalfolklore.craft.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.gear.client.BeastGearClient;
import com.example.animalfolklore.compat.Accessories;
import com.example.animalfolklore.craft.CraftRegistry;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;

@EventBusSubscriber(modid = AnimalFolklore.MODID, value = Dist.CLIENT)
public final class CraftClient {

    private CraftClient() {}

    @SubscribeEvent
    static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (PlayerModelType skin : event.getSkins()) {
            var player = event.getPlayerRenderer(skin);
            if (player != null) player.addLayer(new CraftWearLayer<>(player,
                    BeastGearClient.bake(event, "crimson_white_fur_coat"), BeastGearClient.bake(event, "mammoth_bone_armor"),
                    BeastGearClient.bake(event, "amarok_claw_gloves"), BeastGearClient.bake(event, "black_wave_silk_cape"),
                    BeastGearClient.bake(event, "light_white_tiger_belt"), BeastGearClient.bake(event, "garuda_golden_wings"), BeastGearClient.bake(event, "humbaba_radiant_mantle"), BeastGearClient.bake(event, "wyvern_scale_cape")));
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
                : Accessories.isWearing(p, "body", CraftRegistry.MAMMOTH_BONE_ARMOR.get()) ? 2 : com.example.animalfolklore.craft.HumbabaGear.wearsMantle(p) ? 3 : 0;
        s.setRenderData(CraftRenderData.TOP, top);
        s.setRenderData(CraftRenderData.HALO, Accessories.isWearing(p, "curio", CraftRegistry.HALO.get()));
        s.setRenderData(CraftRenderData.GLOVES, p.getMainHandItem().is(com.example.animalfolklore.craft.GuardianLineRegistry.AMAROK_CLAW_GLOVES.get()));
        s.setRenderData(CraftRenderData.CAPE, Accessories.isWearing(p, "back", com.example.animalfolklore.craft.GuardianLineRegistry.BLACK_WAVE_CAPE.get()));
        s.setRenderData(CraftRenderData.WYVERN, com.example.animalfolklore.craft.SpoilsGear.wearsCape(p));
        // 궁기의 돌풍 쌍검: 빈손에 나머지 한 자루
        if (p.getMainHandItem().is(com.example.animalfolklore.craft.SpoilsGear.BLADES.get()) && p.getOffhandItem().isEmpty() && s instanceof net.minecraft.client.renderer.entity.state.ArmedEntityRenderState a) {
            boolean right = p.getMainArm() == net.minecraft.world.entity.HumanoidArm.RIGHT;
            net.minecraft.client.Minecraft.getInstance().getItemModelResolver().updateForLiving(right ? a.leftHandItemState : a.rightHandItemState, p.getMainHandItem(),
                    right ? net.minecraft.world.item.ItemDisplayContext.THIRD_PERSON_LEFT_HAND : net.minecraft.world.item.ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, p);
            if (right) a.leftArmPose = net.minecraft.client.model.HumanoidModel.ArmPose.ITEM;
            else a.rightArmPose = net.minecraft.client.model.HumanoidModel.ArmPose.ITEM;
        }
        s.setRenderData(CraftRenderData.WINGS, com.example.animalfolklore.craft.FolkGear2.wearsWings(p));
        s.setRenderData(CraftRenderData.BELT, Accessories.isWearing(p, "belt", com.example.animalfolklore.craft.GuardianLineRegistry.WHITE_TIGER_BELT.get()));
    }

}
