package com.example.animalfolklore.dev;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.gear.client.BookLayout;
import com.example.animalfolklore.gear.client.StatPanel;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** 개발용: CI 의 가상 화면에서 인벤토리 화면을 차례로 띄우고 찍는다 (tools/clientshots/run.sh). 시스템 속성이 없으면 아무것도 하지 않는다. */
@EventBusSubscriber(modid = AnimalFolklore.MODID, value = Dist.CLIENT)
public final class ClientShots {
    private static final boolean ON = Boolean.getBoolean("animalfolklore.shots");
    private static final List<Runnable> STEPS = new ArrayList<>();
    private static int tick;
    /** 인벤토리 배치도 찍을지 (배치를 고쳤을 때만 켠다). */
    private static final boolean INVENTORY = false;

    private ClientShots() {}

    @SubscribeEvent
    static void tick(ClientTickEvent.Post event) {
        if (!ON) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (STEPS.isEmpty()) plan(mc);
        tick++;
        if (tick < 160 || tick % 12 != 0) return;
        int i = (tick - 160) / 12;
        if (i >= STEPS.size()) return;
        try {
            STEPS.get(i).run();
        } catch (Throwable t) {
            System.out.println("SHOTS step " + i + " failed " + t);
            t.printStackTrace(System.out);
        }
    }

    private static void plan(Minecraft mc) {
        for (int scale : INVENTORY ? new int[]{2, 3, 4} : new int[0]) {
            STEPS.add(() -> {
                mc.setScreen(null);
                mc.options.guiScale().set(scale);
                for (String name : new String[]{"resizeDisplay", "resizeGui"}) {
                    try {
                        Minecraft.class.getMethod(name).invoke(mc);
                    } catch (ReflectiveOperationException ignored) {
                    }
                }
                mc.player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SPEED, 9999));
                mc.setScreen(new InventoryScreen(mc.player));
            });
            String s = "s" + scale + "_";
            click("Toggle");
            shot(s + "1_stats");
            click("book");
            shot(s + "2_stats_book");
            click("CuriosButton");
            STEPS.add(() -> {});
            shot(s + "3_curios");
            click("Toggle");
            shot(s + "4_curios_toggle");
            click("book");
            shot(s + "5_curios_book_toggle");
            click("Toggle");
            shot(s + "6_curios_toggle");
            // 다음 배율을 위해 둘 다 닫는다
            STEPS.add(() -> { if (BookLayout.bookOpen(mc.screen)) press("book"); });
            STEPS.add(() -> { if (StatPanel.bounds(mc.screen) != null) press("Toggle"); });
            shot(s + "7_curios_only");
        }
        // 장비: 1인칭, 3인칭 앞·뒤
        talk(mc, "odin", "odin", com.example.animalfolklore.talk.Talk.GOLD, "duel", "talk.animalfolklore.odin.ask");
        talk(mc, "thor", "thor", com.example.animalfolklore.talk.Talk.SKY, "duel", "talk.animalfolklore.thor.ask");
        talk(mc, "byeoljubu", "byeoljubu", com.example.animalfolklore.talk.Talk.SEA, "", "message.animalfolklore.byeoljubu.ask_foot");
        talk(mc, "invite", "byeoljubu", com.example.animalfolklore.talk.Talk.SEA, "palace", "message.animalfolklore.byeoljubu.invite");
        talk(mc, "king", "dragon_king", com.example.animalfolklore.talk.Talk.GOLD, "", "message.animalfolklore.byeoljubu.king_thanks", "message.animalfolklore.byeoljubu.king_reward");
        talk(mc, "catfish", "catfish_minister", com.example.animalfolklore.talk.Talk.SEA, "", "message.animalfolklore.catfish_minister.hint");
        talk(mc, "shun", "shun", com.example.animalfolklore.talk.Talk.GOLD, "", "message.animalfolklore.shun.need");
        STEPS.add(() -> System.out.println("SHOTS done"));
    }

    /** 대화 창: 말하는 몹을 이 화면에만 만들어 초상을 본다. */
    private static void talk(Minecraft mc, String name, String mob, int accent, String ask, String... lines) {
        STEPS.add(() -> {
            var id = AnimalFolklore.id(mob);
            var e = (net.minecraft.world.entity.LivingEntity) net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getValue(id).create(mc.level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            e.snapTo(mc.player.getX(), mc.player.getY(), mc.player.getZ() + 6, 180.0f, 0.0f);
            var said = java.util.Arrays.stream(lines).map(k -> (net.minecraft.network.chat.Component) net.minecraft.network.chat.Component.translatable(k, "혼돈의 심장, 궁기의 날개깃, 도올의 엄니, 도철의 뿔", 3)).toList();
            mc.setScreen(new com.example.animalfolklore.talk.client.TalkScreen(new com.example.animalfolklore.talk.Talk.Open(-1, id.toString(), accent, said, ask), e));
        });
        for (int k = 0; k < 5; k++) STEPS.add(() -> {});
        STEPS.add(() -> save("talk_" + name));
    }

    private static void gear(Minecraft mc, String name, net.minecraft.world.item.Item main, net.minecraft.world.item.Item off, boolean armor) {
        for (var cam : net.minecraft.client.CameraType.values()) {
            for (int again = 0; again < 2; again++) STEPS.add(() -> {
                var p = mc.player;
                mc.setScreen(null);
                mc.options.hideGui = !cam.isFirstPerson();
                mc.options.setCameraType(cam);
                p.setXRot(cam.isFirstPerson() ? 0 : 8);
                p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(main));
                p.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND, off == null ? net.minecraft.world.item.ItemStack.EMPTY : new net.minecraft.world.item.ItemStack(off));
                var wear = java.util.Map.of(net.minecraft.world.entity.EquipmentSlot.HEAD, com.example.animalfolklore.craft.SpoilsGear.HEL_HELMET);
                wear.forEach((slot, item) -> p.setItemSlot(slot, armor ? new net.minecraft.world.item.ItemStack(item.get()) : net.minecraft.world.item.ItemStack.EMPTY));
            });
            STEPS.add(() -> save("gear_" + name + "_" + cam.name().toLowerCase()));
        }
    }

    private static void save(String name) {
        java.io.File dir = new java.io.File("shots");
        dir.mkdirs();
        Screenshot.takeScreenshot(Minecraft.getInstance().getMainRenderTarget(), image -> {
            try (image) {
                image.writeToFile(new java.io.File(dir, name + ".png"));
            } catch (java.io.IOException e) {
                System.out.println("SHOTS " + e);
            }
        });
    }

    private static void click(String what) {
        STEPS.add(() -> press(what));
    }

    private static void press(String what) {
        Screen s = Minecraft.getInstance().screen;
        for (var c : s.children()) {
            if (!(c instanceof AbstractWidget w)) continue;
            String name = c.getClass().getSimpleName();
            if (!(what.equals("book") ? name.equals("ImageButton") : name.equals(what))) continue;
            var e = new MouseButtonEvent(w.getX() + w.getWidth() / 2.0, w.getY() + w.getHeight() / 2.0, new MouseButtonInfo(0, 0));
            s.mouseClicked(e, false);
            s.mouseReleased(e);
            return;
        }
        System.out.println("SHOTS no button " + what + " in " + s.getClass().getSimpleName());
    }

    private static void shot(String name) {
        STEPS.add(() -> {
            Minecraft mc = Minecraft.getInstance();
            Screen s = mc.screen;
            int[] b = StatPanel.bounds(s);
            System.out.println("SHOTS " + name + " " + s.getClass().getSimpleName() + " width " + s.width + " left " + ((AbstractContainerScreen<?>) s).getGuiLeft()
                    + " book " + BookLayout.bookOpen(s) + " layout " + BookLayout.current(s.width) + " stats " + (b == null ? "none" : b[0] + "+" + b[2]));
            java.io.File dir = new java.io.File("shots");
            dir.mkdirs();
            Screenshot.takeScreenshot(mc.getMainRenderTarget(), image -> {
                try (image) {
                    image.writeToFile(new java.io.File(dir, name + ".png"));
                } catch (java.io.IOException e) {
                    System.out.println("SHOTS " + e);
                }
            });
        });
    }
}
