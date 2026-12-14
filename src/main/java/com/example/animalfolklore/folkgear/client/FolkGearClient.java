package com.example.animalfolklore.folkgear.client;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.compat.Accessories;
import com.example.animalfolklore.folkgear.FolkGearRegistry;
import com.example.animalfolklore.gear.BeastGear;
import com.example.animalfolklore.gear.GearRegistry;
import com.example.animalfolklore.registry.ModItems;
import com.example.animalfolklore.vermin.VerminRegistry;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;

import java.util.Map;
import java.util.WeakHashMap;

@EventBusSubscriber(modid = AnimalFolklore.MODID, value = Dist.CLIENT)
public final class FolkGearClient {
    /** 플레이어마다 날개가 펼쳐진 정도 (0..1) 와 마지막으로 잰 시각. 이 클라이언트가 보는 모든 플레이어에 같은 규칙. */
    private static final Map<LivingEntity, Open> OPEN = new WeakHashMap<>();

    private static final class Open {
        float value;
        long last;
    }

    private FolkGearClient() {}

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(BoneWingsModel.DEMON, BoneWingsGeometry::demon);
        event.registerLayerDefinition(BoneWingsModel.DRAGON, BoneWingsGeometry::dragon);
    }

    @SubscribeEvent
    @SuppressWarnings({"unchecked", "rawtypes"})
    static void renderState(RegisterRenderStateModifiersEvent event) {
        event.registerEntityModifier((Class) LivingEntityRenderer.class, (java.util.function.BiConsumer<LivingEntity, LivingEntityRenderState>) FolkGearClient::modify);
    }

    /** 날개 종류: 포포바와 날개 장식 → 악마 날개. (드래곤 날개 아이템은 아직 없음 — 모델만 준비) */
    static int kindOf(Player p) {
        return Accessories.isWearing(p, "curio", FolkGearRegistry.WING_ORNAMENT.get()) ? 1 : 0;
    }

    /** 가슴 장비가 제 날개를 그리면(겉날개·날개 달린 갑옷) 장식 날개는 숨긴다. */
    static boolean ownWings(ItemStack chest) {
        return chest.has(DataComponents.GLIDER) || chest.is(ModItems.PHOENIX_WINGS.get()) || chest.is(VerminRegistry.SLOUGH_WINGS.get())
                || chest.is(GearRegistry.VERMILION_WINGED_CHESTPLATE.get()) || chest.is(GearRegistry.QILIN_WINGED_CHESTPLATE.get());
    }

    /** 가슴 갑옷 등판 두께 (모델 픽셀). 바닐라식 갑옷은 1, 신수 갑주는 등 장식 두께대로. */
    static float backPush(ItemStack chest) {
        if (chest.isEmpty()) return 0.0F;
        if (chest.is(GearRegistry.VERMILION_CHESTPLATE.get())) return 1.7F;
        return switch (BeastGear.setOf(chest, 1)) {
            case 0, 3 -> 1.1F;        // 기린·주작
            case 1 -> 1.5F;           // 청룡
            case 2 -> 4.5F;           // 현무 등딱지
            case 4 -> 1.8F;           // 백호
            default -> 1.0F;
        };
    }

    static void modify(LivingEntity e, LivingEntityRenderState s) {
        if (!(e instanceof Player p) || !(s instanceof HumanoidRenderState h)) return;
        int kind = kindOf(p);
        if (kind != 0 && ownWings(h.chestEquipment)) kind = 0;
        s.setRenderData(WingRenderData.KIND, kind);
        if (kind == 0) return;
        if (s instanceof AvatarRenderState a) a.showCape = false;   // 망토는 날개 뿌리·날개막을 뚫으므로 숨긴다
        s.setRenderData(WingRenderData.BACK, backPush(h.chestEquipment));
        // 떨어지는 중(점프 뒤 내려올 때·낙하)에는 펼치고, 땅·물·탈것 위에서는 접는다. 창작 비행 중에는 반쯤 편다.
        boolean falling = !p.onGround() && !p.isInWater() && !p.isPassenger() && !p.isFallFlying() && (p.getY() - p.yo) < -0.08;
        float target = falling ? 1.0F : p.getAbilities().flying ? 0.6F : 0.0F;
        long now = System.nanoTime();
        Open st = OPEN.computeIfAbsent(p, k -> new Open());
        float dt = st.last == 0L ? 0.0F : Math.min(0.25F, Math.max(0.0F, (now - st.last) / 1.0e9F));
        float rate = target > st.value ? 2.4F : 1.6F;
        st.value = target > st.value ? Math.min(target, st.value + rate * dt) : Math.max(target, st.value - rate * dt);
        st.last = now;
        s.setRenderData(WingRenderData.OPEN, st.value);
    }

    @SubscribeEvent
    static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (PlayerModelType skin : event.getSkins()) {
            var player = event.getPlayerRenderer(skin);
            if (player != null) player.addLayer(new BoneWingsLayer<>(player,
                    BoneWingsModel.demon(event.getEntityModels().bakeLayer(BoneWingsModel.DEMON)),
                    BoneWingsModel.dragon(event.getEntityModels().bakeLayer(BoneWingsModel.DRAGON))));
        }
    }
}
