package com.example.animalfolklore.fiend;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.portal.TeleportTransition;

/**
 * 혼돈의 구멍 (들고 다니는 간이 포탈, 사용자 결정 2026-12-21): 얼굴도 구멍도 없던 혼돈에게 뚫은 구멍 하나.
 * 웅크려 우클릭 = 지금 자리를 '새긴 곳'으로 기억. 우클릭을 2초 누르고 있으면 구멍이 열려 이동한다 (도중에 떼면 취소).
 * 처음엔 새긴 곳으로 가면서 떠난 자리를 '돌아갈 곳'으로 기억하고, 다음에 쓰면 그 자리로 돌아온다 (왕복). 차원도 넘는다.
 * 둘레 10블록의 내 펫(앉아 있지 않은 길들인 동물)은 함께 간다. 쓴 뒤 30초 쉰다.
 */
public class HundunHoleItem extends Item {
    public static final int CAST = 40, COOLDOWN = 600, PET_RANGE = 10;

    public HundunHoleItem(Properties p) {
        super(p);
    }

    private static CompoundTag tag(ItemStack s) {
        CustomData d = s.get(DataComponents.CUSTOM_DATA);
        return d == null ? new CompoundTag() : d.copyTag();
    }

    private static CompoundTag spot(Player p) {
        CompoundTag t = new CompoundTag();
        t.putString("Dim", p.level().dimension().toString());   // ResourceKey 문자열 그대로 (불러올 때 같은 문자열의 차원을 찾는다)
        t.putDouble("X", p.getX());
        t.putDouble("Y", p.getY());
        t.putDouble("Z", p.getZ());
        t.putFloat("Yaw", p.getYRot());
        return t;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide()) {
                CompoundTag t = tag(stack);
                t.put("Home", spot(player));
                t.remove("Back");
                stack.set(DataComponents.CUSTOM_DATA, CustomData.of(t));
                player.displayClientMessage(Component.translatable("message.animalfolklore.hundun_hole.marked").withStyle(ChatFormatting.LIGHT_PURPLE), true);
                level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.RESPAWN_ANCHOR_SET_SPAWN, SoundSource.PLAYERS, 0.7f, 1.3f);
            }
            return InteractionResult.SUCCESS;
        }
        CompoundTag t = tag(stack);
        if (t.getCompound("Back").isEmpty() && t.getCompound("Home").isEmpty()) {
            if (!level.isClientSide()) player.displayClientMessage(Component.translatable("message.animalfolklore.hundun_hole.unmarked").withStyle(ChatFormatting.GRAY), true);
            return InteractionResult.FAIL;
        }
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.BOW;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remaining) {
        if (!(level instanceof ServerLevel sl) || !(entity instanceof ServerPlayer p)) return;
        int used = 72000 - remaining;
        // 앞쪽에 소용돌이 구멍이 점점 커진다
        Vec3 look = p.getLookAngle().multiply(1, 0, 1).normalize();
        Vec3 c = p.position().add(look.scale(1.6)).add(0, 1.0, 0);
        double r = 0.2 + 0.9 * used / CAST;
        for (int k = 0; k < 6; k++) {
            double a = used * 0.4 + k * Math.PI / 3;
            Vec3 side = new Vec3(-look.z, 0, look.x);
            Vec3 at = c.add(side.scale(Math.cos(a) * r)).add(0, Math.sin(a) * r, 0);
            sl.sendParticles(ParticleTypes.PORTAL, at.x, at.y, at.z, 1, 0, 0, 0, 0.05);
            sl.sendParticles(ParticleTypes.REVERSE_PORTAL, at.x, at.y, at.z, 1, 0, 0, 0, 0.0);
        }
        if (used == 1) sl.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.PORTAL_TRIGGER, SoundSource.PLAYERS, 0.4f, 1.6f);
        if (used < CAST) return;
        p.stopUsingItem();
        go(sl, p, stack);
    }

    private static void go(ServerLevel from, ServerPlayer p, ItemStack stack) {
        CompoundTag t = tag(stack);
        boolean returning = !t.getCompound("Back").isEmpty();
        CompoundTag dest = returning ? t.getCompound("Back").get() : t.getCompound("Home").orElse(null);
        if (dest == null) return;
        String dim = dest.getStringOr("Dim", "");
        ServerLevel to = null;
        for (ServerLevel l : from.getServer().getAllLevels()) if (l.dimension().toString().equals(dim)) to = l;
        if (to == null) {
            p.displayClientMessage(Component.translatable("message.animalfolklore.hundun_hole.lost").withStyle(ChatFormatting.RED), true);
            return;
        }
        Vec3 pos = new Vec3(dest.getDoubleOr("X", 0), dest.getDoubleOr("Y", 64), dest.getDoubleOr("Z", 0));
        float yaw = dest.getFloatOr("Yaw", p.getYRot());
        if (returning) t.remove("Back");
        else t.put("Back", spot(p));
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(t));
        // 둘레의 내 펫부터 데려간다
        for (TamableAnimal pet : from.getEntitiesOfClass(TamableAnimal.class, p.getBoundingBox().inflate(PET_RANGE),
                a -> a.isAlive() && a.isTame() && a.isOwnedBy(p) && !a.isOrderedToSit() && !a.isLeashed() && !a.isPassenger())) {
            pet.teleport(new TeleportTransition(to, pos, Vec3.ZERO, yaw, 0.0f, TeleportTransition.DO_NOTHING));
        }
        from.sendParticles(ParticleTypes.REVERSE_PORTAL, p.getX(), p.getY() + 1, p.getZ(), 60, 0.5, 1.0, 0.5, 0.2);
        from.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0f, 0.7f);
        p.teleport(new TeleportTransition(to, pos, Vec3.ZERO, yaw, p.getXRot(), TeleportTransition.DO_NOTHING));
        p.resetFallDistance();
        to.sendParticles(ParticleTypes.PORTAL, pos.x, pos.y + 1, pos.z, 60, 0.5, 1.0, 0.5, 0.5);
        to.playSound(null, pos.x, pos.y, pos.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0f, 0.7f);
        p.getCooldowns().addCooldown(stack, COOLDOWN);
        p.displayClientMessage(Component.translatable(returning ? "message.animalfolklore.hundun_hole.returned" : "message.animalfolklore.hundun_hole.went")
                .withStyle(ChatFormatting.LIGHT_PURPLE), true);
    }

    /** "ResourceKey[minecraft:dimension / minecraft:the_nether]" → "the_nether". */
    private static String dimName(String key) {
        int i = key.lastIndexOf(':');
        return (i >= 0 ? key.substring(i + 1) : key).replace("]", "").trim();
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        for (int i = 0; i < 3; i++) tooltip.accept(Component.translatable("tooltip.animalfolklore.hundun_hole." + i).withStyle(ChatFormatting.GRAY));
        CompoundTag t = tag(stack);
        t.getCompound("Home").ifPresent(h -> tooltip.accept(Component.translatable("tooltip.animalfolklore.hundun_hole.home",
                dimName(h.getStringOr("Dim", "?")), (int) Math.floor(h.getDoubleOr("X", 0)), (int) Math.floor(h.getDoubleOr("Y", 0)), (int) Math.floor(h.getDoubleOr("Z", 0))).withStyle(ChatFormatting.LIGHT_PURPLE)));
        if (!t.getCompound("Back").isEmpty()) tooltip.accept(Component.translatable("tooltip.animalfolklore.hundun_hole.back").withStyle(ChatFormatting.GOLD));
    }
}
