package com.example.animalfolklore.kraken;

import com.example.animalfolklore.ship.ShipEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.phys.Vec3;

/** 깊은 바다에서 배를 몰면 30초마다 1% 확률로 (배를 몰고 마크 사흘쯤에 한 번) 크라켄이 나타난다 (둘레 128블록에 이미 있으면 안 나온다). */
public final class KrakenEncounter {
    private KrakenEncounter() {}

    public static final float CHANCE = 0.01f;

    public static void check(ServerLevel level, ShipEntity ship) {
        if (!level.getBiome(ship.blockPosition()).is(BiomeTags.IS_DEEP_OCEAN) || level.getRandom().nextFloat() >= CHANCE) return;
        if (!level.getEntitiesOfClass(KrakenEntity.class, ship.getBoundingBox().inflate(128)).isEmpty()) return;
        KrakenEntity kraken = KrakenRegistry.KRAKEN.get().create(level, EntitySpawnReason.EVENT);
        if (kraken == null) return;
        Vec3 behind = ship.position().subtract(ship.forward().scale(ship.radius() + 14)).add(0, -6, 0);
        kraken.snapTo(behind.x, behind.y, behind.z, 0, 0);
        kraken.targetShip(ship);
        level.addFreshEntity(kraken);
        level.playSound(null, ship.getX(), ship.getY(), ship.getZ(), SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.HOSTILE, 3.0f, 0.4f);
        for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, ship.getBoundingBox().inflate(ship.radius() + 24))) {
            p.displayClientMessage(Component.translatable("message.animalfolklore.kraken.appears").withStyle(ChatFormatting.DARK_PURPLE), false);
        }
    }
}
