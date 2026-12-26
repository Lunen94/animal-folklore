package com.example.animalfolklore.craft.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.craft.GuardianLineRegistry;
import com.example.animalfolklore.gear.client.BeastArmorModel;
import com.example.animalfolklore.gear.client.BeastGearClient;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderHandEvent;

/**
 * 아마로크 발톱 장갑의 1인칭 (사용자 지적 2026-12-26: 3인칭은 예쁜데 1인칭은 아이콘 그림을 들고 있다).
 * 아이템 그림 대신 장갑을 낀 내 두 팔을 그린다. 휘두르면 주 손이 먼저, 반대 손이 0.2초 뒤에 벤다 (두 번째 벰과 같은 때).
 * 반대 손에 다른 것(방패 등)을 들었으면 그쪽은 바닐라 그대로다.
 */
@EventBusSubscriber(modid = AnimalFolklore.MODID, value = Dist.CLIENT)
final class ClawGloveHands {
    private static final Identifier TEXTURE = AnimalFolklore.id("textures/entity/beast_armor/amarok_claw_gloves.png");
    private static final float LIFT = 0.07f, SECOND_DELAY = 4.0f, SECOND_LENGTH = 6.0f;
    private static BeastArmorModel gloves;
    private static float lastSwing;
    private static double secondFrom = -100.0;

    private ClawGloveHands() {}

    @SubscribeEvent
    static void onHand(RenderHandEvent event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || !p.getMainHandItem().is(GuardianLineRegistry.AMAROK_CLAW_GLOVES.get())) return;
        boolean main = event.getHand() == InteractionHand.MAIN_HAND;
        // 바꿔 드는 동안에는 아직 전 물건이 내려가는 중이다
        if (main ? !event.getItemStack().is(GuardianLineRegistry.AMAROK_CLAW_GLOVES.get()) : !event.getItemStack().isEmpty()) return;
        event.setCanceled(true);
        if (p.isInvisible() || p.isScoping()) return;
        double now = p.tickCount + event.getPartialTick();
        float swing;
        if (main) {
            swing = event.getSwingProgress();
            if (swing > 0.0f && isNewSwing(swing)) secondFrom = now + SECOND_DELAY;
            lastSwing = swing;
        } else {
            swing = (float) ((now - secondFrom) / SECOND_LENGTH);
            if (swing < 0.0f || swing > 1.0f) swing = 0.0f;
        }
        HumanoidArm arm = main ? p.getMainArm() : p.getMainArm().getOpposite();
        draw(mc, p, event.getPoseStack(), event.getSubmitNodeCollector(), event.getPackedLight(), arm, swing, main ? event.getEquipProgress() : 0.0f);
    }

    /** 새로 휘두르기 시작했나 (진행이 0 이었거나 되돌아갔다). */
    private static boolean isNewSwing(float swing) {
        return lastSwing <= 0.0f || swing < lastSwing - 0.2f;
    }

    private static void draw(Minecraft mc, LocalPlayer p, PoseStack pose, SubmitNodeCollector collector, int light, HumanoidArm arm, float swing, float equip) {
        boolean right = arm == HumanoidArm.RIGHT;
        pose.pushPose();
        handPose(pose, right ? 1.0f : -1.0f, swing, equip);
        var renderer = mc.getEntityRenderDispatcher().getPlayerRenderer(p);
        Identifier skin = p.getSkin().body().texturePath();
        if (right) renderer.renderRightHand(pose, collector, light, skin, p.isModelPartShown(PlayerModelPart.RIGHT_SLEEVE), p);
        else renderer.renderLeftHand(pose, collector, light, skin, p.isModelPartShown(PlayerModelPart.LEFT_SLEEVE), p);
        if (gloves == null) gloves = BeastGearClient.bake("amarok_claw_gloves");
        ModelPart glove = right ? gloves.rightArm : gloves.leftArm;
        glove.resetPose();
        glove.visible = true;
        glove.zRot = right ? 0.1f : -0.1f;   // 바닐라 1인칭 팔과 같은 기울기
        collector.submitModelPart(glove, pose, RenderTypes.entityCutoutNoCull(TEXTURE), light, OverlayTexture.NO_OVERLAY, null);
        pose.popPose();
    }

    /** 바닐라의 맨손 자세(ItemInHandRenderer.renderPlayerArm)를 조금 올린 것. */
    private static void handPose(PoseStack pose, float side, float swing, float equip) {
        float root = Mth.sqrt(swing);
        pose.translate(side * (-0.3f * Mth.sin(root * Mth.PI) + 0.64f), 0.4f * Mth.sin(root * Mth.TWO_PI) - 0.6f + LIFT - equip * 0.6f, -0.4f * Mth.sin(swing * Mth.PI) - 0.72f);
        pose.mulPose(Axis.YP.rotationDegrees(side * 45.0f));
        pose.mulPose(Axis.YP.rotationDegrees(side * Mth.sin(root * Mth.PI) * 70.0f));
        pose.mulPose(Axis.ZP.rotationDegrees(side * Mth.sin(swing * swing * Mth.PI) * -20.0f));
        pose.translate(-side, 3.6f, 3.5f);
        pose.mulPose(Axis.ZP.rotationDegrees(side * 120.0f));
        pose.mulPose(Axis.XP.rotationDegrees(200.0f));
        pose.mulPose(Axis.YP.rotationDegrees(side * -135.0f));
        pose.translate(side * 5.6f, 0.0f, 0.0f);
    }
}
