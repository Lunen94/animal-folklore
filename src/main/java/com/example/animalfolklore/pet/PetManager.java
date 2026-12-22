package com.example.animalfolklore.pet;

import com.example.animalfolklore.compat.Accessories;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** 영물 소환·거둠·자람·버프. 지금 나와 있는 영물은 주인마다 하나. */
public final class PetManager {
    private PetManager() {}

    private static final Map<UUID, UUID> ACTIVE = new HashMap<>();   // 주인 → 영물 몸
    private static final String GUARD_UNTIL = "animalfolklore_pet_guard_until";
    public static final int REST_TICKS = 3600;

    public static ItemStack norigae(Player player) {
        return Accessories.findWorn(player, "charm", PetRegistry.SPIRIT_NORIGAE.get());   // Curios 부적 칸에 걸어야 한다
    }

    public static @Nullable SpiritPetEntity active(ServerPlayer player) {
        UUID id = ACTIVE.get(player.getUUID());
        if (id == null) return null;
        Entity e = player.level().getEntity(id);
        if (e instanceof SpiritPetEntity pet && pet.isAlive()) return pet;
        ACTIVE.remove(player.getUUID());
        return null;
    }

    /** 목록에서 고름: 나와 있는 영물이면 거두고, 아니면 (나와 있던 것을 거두고) 부른다. */
    public static void select(ServerPlayer player, SpiritKind kind) {
        SpiritPetEntity cur = active(player);
        if (cur != null) {
            recall(player);
            if (cur.kind == kind) return;
        }
        ItemStack norigae = norigae(player);
        if (norigae.isEmpty()) {
            player.displayClientMessage(Component.translatable("message.animalfolklore.norigae.none").withStyle(ChatFormatting.GRAY), true);
            return;
        }
        Norigae.Spirit spirit = Norigae.get(norigae, kind);
        if (spirit == null) return;
        ServerLevel level = player.level();
        long rest = spirit.restUntil() - level.getGameTime();
        if (rest > 0) {
            player.displayClientMessage(Component.translatable("message.animalfolklore.norigae.resting",
                    Component.translatable("spirit.animalfolklore." + kind.id), (rest + 19) / 20).withStyle(ChatFormatting.GRAY), true);
            return;
        }
        SpiritPetEntity pet = PetRegistry.type(kind).create(level, EntitySpawnReason.MOB_SUMMONED);
        if (pet == null) return;
        pet.snapTo(player.getX() + player.getLookAngle().x * -1.5, player.getY() + (kind.mount == SpiritKind.Mount.FLY ? 1.0 : 0), player.getZ() + player.getLookAngle().z * -1.5, player.getYRot(), 0);
        pet.setup(player.getUUID(), spirit.stage());
        level.addFreshEntity(pet);
        if (spirit.stage() == 0) pet.startRiding(player, true, true);
        ACTIVE.put(player.getUUID(), pet.getUUID());
        level.sendParticles(new DustParticleOptions(kind.color, 2.0f), pet.getX(), pet.getY() + 0.5, pet.getZ(), 30, 0.5, 0.5, 0.5, 0);
        level.playSound(null, pet.getX(), pet.getY(), pet.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0f, 1.0f);
    }

    public static void recall(ServerPlayer player) {
        SpiritPetEntity pet = active(player);
        ACTIVE.remove(player.getUUID());
        if (pet == null) return;
        pet.ejectPassengers();
        pet.stopRiding();
        player.level().sendParticles(new DustParticleOptions(pet.kind.color, 1.5f), pet.getX(), pet.getY() + 0.5, pet.getZ(), 20, 0.4, 0.4, 0.4, 0);
        pet.discard();
    }

    static void onPetDied(ServerLevel level, SpiritPetEntity pet) {
        Player owner = pet.ownerPlayer();
        if (owner == null) return;
        ACTIVE.remove(owner.getUUID());
        ItemStack norigae = norigae(owner);
        Norigae.Spirit s = norigae.isEmpty() ? null : Norigae.get(norigae, pet.kind);
        if (s != null) Norigae.put(norigae, new Norigae.Spirit(s.kind(), s.growth(), level.getGameTime() + REST_TICKS));
        owner.displayClientMessage(Component.translatable("message.animalfolklore.norigae.fainted",
                Component.translatable("spirit.animalfolklore." + pet.kind.id), REST_TICKS / 1200).withStyle(ChatFormatting.RED), false);
    }

    static void onStageUp(ServerLevel level, Player player, SpiritKind kind, int stage) {
        player.displayClientMessage(Component.translatable("message.animalfolklore.norigae.grew", Component.translatable("spirit.animalfolklore." + kind.id),
                Component.translatable("spirit.animalfolklore.stage." + SpiritKind.STAGE_KEYS[stage])).withStyle(ChatFormatting.GOLD), false);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.8f, 1.4f);
        if (player instanceof ServerPlayer sp) {
            SpiritPetEntity pet = active(sp);
            if (pet != null && pet.kind == kind) {
                if (pet.isPassenger()) pet.stopRiding();
                pet.setup(sp.getUUID(), stage);
            }
        }
    }

    static void addGrowth(ServerPlayer player, SpiritKind kind, int amount) {
        ItemStack norigae = norigae(player);
        Norigae.Spirit s = norigae.isEmpty() ? null : Norigae.get(norigae, kind);
        if (s == null) return;
        int before = s.stage();
        Norigae.Spirit now = new Norigae.Spirit(kind, s.growth() + amount, s.restUntil());
        Norigae.put(norigae, now);
        if (now.stage() > before) onStageUp(player.level(), player, kind, now.stage());
    }

    public static void guard(Player owner, int ticks) {
        owner.getPersistentData().putLong(GUARD_UNTIL, owner.level().getGameTime() + ticks);
    }

    // ------------------------------------------------------------------ 이벤트

    /**
     * 노리개를 건 채 잡은 몹:
     * <ul>
     *   <li>영물이 될 몹(사방신·기린·화서·불가사리·라이주·갓파)이면 그 혼이 노리개에 쌓인다. 다 차면 그 영물이 노리개에서 되살아난다
     *       (보스 1마리, 상급 엘리트 3마리, 갓파 5마리). 이미 깃든 영물이면 그 영물의 혼 기운이 오른다.</li>
     *   <li>영물이 나와 있으면 그 영물의 혼 기운 (최대 체력의 1/5, 1~50).</li>
     * </ul>
     */
    public static void onDeath(LivingDeathEvent event) {
        LivingEntity dead = event.getEntity();
        if (!(dead.level() instanceof ServerLevel level) || dead instanceof Player || dead instanceof SpiritPetEntity) return;
        Entity killer = event.getSource().getEntity();
        ServerPlayer owner = null;
        if (killer instanceof ServerPlayer p) owner = p;
        else if (killer instanceof SpiritPetEntity pet && pet.ownerPlayer() instanceof ServerPlayer p) owner = p;
        if (owner == null) return;
        ItemStack norigae = norigae(owner);
        if (norigae.isEmpty()) return;
        SpiritKind from = SpiritKind.byEntity(dead.getType());
        if (from != null) {
            Norigae.Spirit had = Norigae.get(norigae, from);
            if (had == null) {
                int souls = Norigae.addSoul(norigae, from);
                Component name = Component.translatable("spirit.animalfolklore." + from.id);
                if (souls >= from.soulsNeeded()) {
                    Norigae.put(norigae, new Norigae.Spirit(from, 0, 0L));
                    level.sendParticles(new DustParticleOptions(from.color, 2.0f), owner.getX(), owner.getY() + 1.2, owner.getZ(), 40, 0.5, 0.7, 0.5, 0);
                    level.playSound(null, owner.getX(), owner.getY(), owner.getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.2f, 1.0f);
                    owner.displayClientMessage(Component.translatable("message.animalfolklore.norigae.reborn", name).withStyle(ChatFormatting.GOLD), false);
                } else {
                    owner.displayClientMessage(Component.translatable("message.animalfolklore.norigae.soul", name, souls, from.soulsNeeded())
                            .withStyle(ChatFormatting.AQUA), true);
                }
            } else {
                addGrowth(owner, from, from.soul() != null ? 200 : 40);
            }
        }
        SpiritPetEntity pet = active(owner);
        if (pet == null) return;
        int gain = Math.max(1, Math.min(50, (int) (dead.getMaxHealth() / 5)));
        addGrowth(owner, pet.kind, gain);
    }

    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof Player p && p.level().getGameTime() < p.getPersistentData().getLongOr(GUARD_UNTIL, 0L)) {
            event.setAmount(event.getAmount() * 0.5f);
        }
    }

    /** 2초마다 영물의 버프 (주인이 32블록 안이면). 새끼가 어깨에서 떨어졌으면 다시 올린다. */
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 40 != 0) return;
        SpiritPetEntity pet = active(player);
        if (pet == null) return;
        if (pet.stage() == 0 && !pet.isPassenger() && pet.distanceToSqr(player) < 16 * 16) pet.startRiding(player, true, true);
        if (pet.distanceToSqr(player) > 32 * 32) return;
        int amp = pet.stage() >= 3 ? 1 : 0;
        switch (pet.kind) {
            case VERMILION -> {
                buff(player, MobEffects.FIRE_RESISTANCE, 0);
                if (player.getHealth() < player.getMaxHealth() * 0.5f) buff(player, MobEffects.REGENERATION, amp);
            }
            case BLACK_TORTOISE -> {
                buff(player, MobEffects.RESISTANCE, amp);
                buff(player, MobEffects.WATER_BREATHING, 0);
            }
            case WHITE_TIGER -> {
                buff(player, MobEffects.STRENGTH, amp);
                buff(player, MobEffects.SPEED, amp);
            }
            case AZURE_DRAGON -> {
                buff(player, MobEffects.HASTE, amp);
                if (!player.onGround() && !player.isShiftKeyDown() && player.getDeltaMovement().y < -0.5 && !player.isFallFlying()) {
                    buff(player, MobEffects.SLOW_FALLING, 0);
                }
            }
            case QILIN -> {
                buff(player, MobEffects.REGENERATION, 0);
                buff(player, MobEffects.RESISTANCE, amp);
            }
            case BIFANG -> buff(player, MobEffects.FIRE_RESISTANCE, 0);
            case LUWU -> buff(player, MobEffects.RESISTANCE, 0);
            case HAETAE -> {   // 불을 막는 수호수
                buff(player, MobEffects.FIRE_RESISTANCE, 0);
                player.clearFire();
            }
            case RAIJU -> buff(player, MobEffects.SPEED, 0);
            case EARTH_TURTLE -> {
                buff(player, MobEffects.WATER_BREATHING, 0);
                if (player.isInWater()) buff(player, MobEffects.DOLPHINS_GRACE, 0);
            }
        }
    }

    private static void buff(Player p, net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect, int amp) {
        p.addEffect(new MobEffectInstance(effect, 80, amp, true, false, true));
    }

    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) recall(p);
    }

    public static void onChangeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) recall(p);
    }
}
