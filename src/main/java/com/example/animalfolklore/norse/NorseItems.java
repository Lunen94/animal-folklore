package com.example.animalfolklore.norse;

import com.example.animalfolklore.kfolk.Kfolk;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** 묠니르 · 궁니르 · 귀환의 룬 (오딘의 투구·망토는 장비 성분만 쓰는 TooltipItem). */
public final class NorseItems {
    private NorseItems() {}

    static void tips(Consumer<Component> tooltip, String key, int n) {
        for (int i = 0; i < n; i++) tooltip.accept(Component.translatable("tooltip.animalfolklore." + key + "." + i).withStyle(i == 0 ? ChatFormatting.GOLD : ChatFormatting.GRAY));
    }

    /** 묠니르: 들고 우클릭하면 보고 있는 곳(32블록 안)에 번개를 내리친다 (3초에 한 번). */
    public static class Mjolnir extends Item {
        public Mjolnir(Properties p) {
            super(p);
        }

        @Override
        public InteractionResult use(Level level, Player player, InteractionHand hand) {
            if (level instanceof ServerLevel server) {
                HitResult hit = player.pick(32.0, 1.0f, false);
                Vec3 at = hit.getLocation();
                LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(server, EntitySpawnReason.EVENT);
                if (bolt != null) {
                    bolt.snapTo(at.x, at.y, at.z);
                    if (player instanceof ServerPlayer sp) bolt.setCause(sp);
                    server.addFreshEntity(bolt);
                }
                player.getCooldowns().addCooldown(player.getItemInHand(hand), 60);
            }
            return InteractionResult.SUCCESS;
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
            tips(tooltip, "mjolnir", 2);
            com.example.animalfolklore.gear.DamageRules.tooltip(stack, tooltip);
        }
    }

    /** 궁니르 (사용자 결정 2026-12-23): 휘둘러 맞히면 물리 10 + 고정 피해 5 (DamageRules). 우클릭으로 던지면 전부 고정 피해이고 늘 손으로 돌아온다 ({@link GungnirProjectile}). */
    public static class Gungnir extends Item {
        private static final int MIN_CHARGE = 10;

        public Gungnir(Properties p) {
            super(p);
        }

        @Override
        public InteractionResult use(Level level, Player player, InteractionHand hand) {
            player.startUsingItem(hand);
            return InteractionResult.CONSUME;
        }

        @Override
        public net.minecraft.world.item.ItemUseAnimation getUseAnimation(ItemStack stack) {
            return net.minecraft.world.item.ItemUseAnimation.TRIDENT;
        }

        @Override
        public int getUseDuration(ItemStack stack, LivingEntity entity) {
            return 72000;
        }

        @Override
        public boolean releaseUsing(ItemStack stack, Level level, LivingEntity entity, int remaining) {
            if (!(entity instanceof Player p) || this.getUseDuration(stack, entity) - remaining < MIN_CHARGE) return false;
            if (!(level instanceof ServerLevel server)) return true;
            boolean main = p.getUsedItemHand() == InteractionHand.MAIN_HAND;
            stack.hurtAndBreak(1, p, main ? net.minecraft.world.entity.EquipmentSlot.MAINHAND : net.minecraft.world.entity.EquipmentSlot.OFFHAND);
            if (stack.isEmpty()) return true;
            ItemStack thrown = stack.copy();
            stack.setCount(0);
            server.addFreshEntity(new GungnirProjectile(server, p, thrown, main ? p.getInventory().getSelectedSlot() : -1));
            server.playSound(null, p.getX(), p.getY(), p.getZ(), com.example.animalfolklore.registry.ModSounds.GUNGNIR_THROW.get(), SoundSource.PLAYERS, 1.0f, 0.9f);
            return true;
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
            tips(tooltip, "gungnir", 3);
            com.example.animalfolklore.gear.DamageRules.tooltip(stack, tooltip);
        }
    }

    public static void onAttack(AttackEntityEvent event) {
        Player p = event.getEntity();
        if (!(p.level() instanceof ServerLevel level) || !p.getMainHandItem().is(NorseRegistry.GUNGNIR.get()) || !(event.getTarget() instanceof LivingEntity target)) return;
        // 피해(물리 10 + 고정 5)는 보통 근접 공격으로 들어간다: 여기서는 빛과 소리, 닳기만
        if (target.isAlive() && p.getAttackStrengthScale(0.5f) > 0.9f) {
            level.sendParticles(ParticleTypes.END_ROD, target.getX(), target.getY() + target.getBbHeight() * 0.6, target.getZ(), 8, 0.2, 0.3, 0.2, 0.05);
            level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.TRIDENT_HIT, SoundSource.PLAYERS, 1.0f, 1.2f);
            p.getMainHandItem().hurtAndBreak(1, p, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
        }
    }

    /** 귀환의 룬: 쓰면 5초 동안 제자리에 서 있다가(움직이거나 맞으면 취소) 왕좌 앞으로 간다. 어느 차원에서든, 5분에 한 번. */
    public static class ReturnRune extends Item {
        public ReturnRune(Properties p) {
            super(p);
        }

        @Override
        public InteractionResult use(Level level, Player player, InteractionHand hand) {
            if (!(player instanceof ServerPlayer sp)) return InteractionResult.SUCCESS;
            CompoundTag tag = player.getItemInHand(hand).getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
            if (!tag.contains("X")) {
                Kfolk.tell(player, "rune.blank", ChatFormatting.GRAY);
                return InteractionResult.FAIL;
            }
            CHANNEL.put(sp.getUUID(), new Channel(sp.position(), level.getGameTime(), new BlockPos(tag.getIntOr("X", 0), tag.getIntOr("Y", 64), tag.getIntOr("Z", 0)), sp.getHealth()));
            player.getCooldowns().addCooldown(player.getItemInHand(hand), 6000);
            Kfolk.tell(player, "rune.start", ChatFormatting.AQUA);
            return InteractionResult.SUCCESS;
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
            tips(tooltip, "return_rune", 2);
        }
    }

    private record Channel(Vec3 from, long start, BlockPos throne, float health) {}
    private static final Map<UUID, Channel> CHANNEL = new HashMap<>();

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        Channel c = CHANNEL.get(p.getUUID());
        if (c == null) return;
        ServerLevel level = (ServerLevel) p.level();
        if (p.position().distanceToSqr(c.from) > 0.5 * 0.5 || p.getHealth() < c.health) {
            CHANNEL.remove(p.getUUID());
            Kfolk.tell(p, "rune.cancel", ChatFormatting.GRAY);
            return;
        }
        long t = level.getGameTime() - c.start;
        if (t % 5 == 0) level.sendParticles(ParticleTypes.ENCHANT, p.getX(), p.getY() + 1.0, p.getZ(), 10, 0.4, 0.6, 0.4, 0.5);
        if (t < 100) return;
        CHANNEL.remove(p.getUUID());
        ServerLevel nether = level.getServer().getLevel(Level.NETHER);
        if (nether == null) return;
        BlockPos dest = c.throne.south(3);
        p.teleportTo(nether, dest.getX() + 0.5, dest.getY(), dest.getZ() + 0.5, Set.of(), 180.0f, 0.0f, true);
        nether.playSound(null, dest, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0f, 0.8f);
    }
}
