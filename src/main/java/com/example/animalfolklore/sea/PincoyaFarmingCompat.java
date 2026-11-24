package com.example.animalfolklore.sea;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.entity.player.ItemFishedEvent;

import java.util.Optional;

/**
 * 간단한 농작물 모드(simplefarming)와의 연동: 핀코야가 바다를 보고 춤추면 그 모드의 바다 먹거리(생멸치·생새우)도 풍족해진다.
 * 그 모드가 없으면 아무것도 하지 않는다 (레지스트리 ID로만 찾고 import 하지 않는다).
 * <ul>
 *   <li>풍어 춤 15초마다: 생멸치·생새우 떼가 물 위로 튀어 올라 핀코야 곁 물가로 떨어진다.</li>
 *   <li>춤이 끝난 뒤 10분 (핀코야의 풍어): 곁에 있던 사람이 바다·바닷가에서 낚으면 한 번에 생멸치·생새우가 1~2마리 더 올라온다.</li>
 * </ul>
 */
public final class PincoyaFarmingCompat {
    private PincoyaFarmingCompat() {}

    public static final String BOUNTY_UNTIL = "AnimalFolkloreFarmBountyUntil";
    public static final int BOUNTY_TICKS = 12000;

    private static Optional<Item> seafood(RandomSource random) {
        if (!ModList.get().isLoaded("simplefarming")) return Optional.empty();
        String id = random.nextBoolean() ? "anchovy" : "shrimp";
        return BuiltInRegistries.ITEM.getOptional(Identifier.fromNamespaceAndPath("simplefarming", id));
    }

    /** 풍어 춤 한 번: 바다 쪽 물 위에서 생멸치·생새우가 핀코야 쪽으로 튀어 오른다. */
    static void leap(PincoyaEntity pincoya, ServerLevel level, BlockPos sea) {
        if (sea == null || seafood(level.getRandom()).isEmpty()) return;
        RandomSource r = level.getRandom();
        Vec3 from = new Vec3(sea.getX() + 0.5, level.getSeaLevel() + 0.2, sea.getZ() + 0.5);
        Vec3 to = pincoya.position();
        int n = 3 + r.nextInt(3);
        for (int i = 0; i < n; i++) {
            Optional<Item> item = seafood(r);
            if (item.isEmpty()) return;
            ItemEntity e = new ItemEntity(level, from.x + r.nextGaussian() * 0.8, from.y, from.z + r.nextGaussian() * 0.8, new ItemStack(item.get()));
            Vec3 d = to.subtract(e.position());
            double flat = Math.max(1.0, Math.sqrt(d.x * d.x + d.z * d.z));
            // 물가까지 닿도록 수평 거리에 맞춰 던진다 (대략 1초 남짓 날아감)
            e.setDeltaMovement(d.x / flat * Math.min(0.9, flat * 0.045), 0.55 + r.nextDouble() * 0.15, d.z / flat * Math.min(0.9, flat * 0.045));
            e.setPickUpDelay(10);
            level.addFreshEntity(e);
        }
        level.sendParticles(ParticleTypes.SPLASH, from.x, from.y + 0.3, from.z, 40, 1.0, 0.2, 1.0, 0.2);
        level.playSound(null, from.x, from.y, from.z, SoundEvents.FISH_SWIM, SoundSource.NEUTRAL, 1.0f, 1.2f);
    }

    /** 풍어 춤이 끝날 때 곁의 사람에게 10분 동안 바다 먹거리 풍어를 준다. */
    static void bless(Player player, ServerLevel level) {
        if (!ModList.get().isLoaded("simplefarming")) return;
        player.getPersistentData().putLong(BOUNTY_UNTIL, level.getGameTime() + BOUNTY_TICKS);
    }

    /** 핀코야의 풍어 동안 바다 낚시에 생멸치·생새우가 더 올라온다. */
    public static void onFished(ItemFishedEvent event) {
        Player player = event.getEntity();
        var hook = event.getHookEntity();
        if (!(hook.level() instanceof ServerLevel level)) return;
        long until = player.getPersistentData().getLongOr(BOUNTY_UNTIL, 0L);
        if (until <= level.getGameTime()) return;
        var biome = level.getBiome(hook.blockPosition());
        if (!biome.is(BiomeTags.IS_OCEAN) && !biome.is(BiomeTags.IS_BEACH)) return;
        int n = 1 + level.getRandom().nextInt(2);
        for (int i = 0; i < n; i++) seafood(level.getRandom()).ifPresent(it -> event.getDrops().add(new ItemStack(it)));
    }
}
