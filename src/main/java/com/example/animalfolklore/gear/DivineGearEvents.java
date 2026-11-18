package com.example.animalfolklore.gear;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.effect.BleedingEffect;
import com.example.animalfolklore.effect.BleedingEvents;
import com.example.animalfolklore.qilin.QilinEntity;
import com.example.animalfolklore.registry.ModEffects;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * 신수 장비의 능력.
 * <ul>
 *   <li>현무(기린) 투구: 숨이 줄지 않는다.</li>
 *   <li>주작(기린) 갑옷: 쓰러지면 체력 40%로 불꽃 속에서 다시 일어난다 (5분에 한 번). 날개 돋친 것은 겉날개처럼 난다.</li>
 *   <li>청룡(기린) 각반: 공중에서 스페이스로 한 번 더 뛴다(구름 밟기), 비·뇌우를 맞으면 이동 +25%·공격 속도 +20%, 번개 피해·마비·기절 면역
 *       (기린의 번개는 30% 들어온다).</li>
 *   <li>백호(기린) 신발: 달리면 +30%, 한 칸 반 오르기, 낙하 피해 없음, 출혈 면역(기린의 칼바람은 30% 확률로 뚫는다), 근접 공격에 25% 출혈 3초.</li>
 *   <li>기린 네 벌 (오행 조화): 주작의 열기·백호의 칼바람·현무의 혹한·청룡의 번개 두르기를 모두 막는다 ({@link com.example.animalfolklore.item.ElementWard}).</li>
 * </ul>
 * 그리고 무기 쪽: 갑옷 꿰뚫기 마법부여, 오행 상극 ({@link ElementCycle}).
 */
public final class DivineGearEvents {
    private DivineGearEvents() {}

    private static final Identifier STORM_SPEED = AnimalFolklore.id("azure_storm_speed");
    private static final Identifier STORM_ATTACK = AnimalFolklore.id("azure_storm_attack");
    private static final Identifier TIGER_SPRINT = AnimalFolklore.id("white_tiger_sprint");
    private static final String REBIRTH_READY = "animalfolklore_rebirth_ready";
    /** 기린의 번개가 이 틱에 마비를 걸려 한다 (청룡 각반의 면역을 30% 확률로 뚫는다). */
    public static final String PARALYSIS_PIERCE_TICK = "animalfolklore_paralysis_pierce_tick";
    public static final int REBIRTH_COOLDOWN = 6000;

    private static final Set<UUID> JUMP_HELD = new HashSet<>();
    private static final Set<UUID> AIR_JUMPED = new HashSet<>();

    // ------------------------------------------------------------------ 매 틱

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (!(player.level() instanceof ServerLevel level) || !(player instanceof ServerPlayer sp)) return;
        // 현무: 숨
        if (GearRegistry.tortoiseHelmet(player) && player.getAirSupply() < player.getMaxAirSupply()) {
            player.setAirSupply(player.getMaxAirSupply());
        }
        // 청룡: 구름 밟기 · 폭풍 질주
        boolean legs = GearRegistry.dragonLegs(player);
        boolean jump = sp.getLastClientInput().jump();
        boolean rising = jump && !JUMP_HELD.contains(player.getUUID());
        if (jump) JUMP_HELD.add(player.getUUID()); else JUMP_HELD.remove(player.getUUID());
        if (player.onGround() || player.isInWater() || player.onClimbable()) AIR_JUMPED.remove(player.getUUID());
        if (legs && rising && !player.onGround() && !player.isInWater() && !player.onClimbable() && !player.isFallFlying()
                && !player.getAbilities().flying && !player.isPassenger() && AIR_JUMPED.add(player.getUUID())) {
            Vec3 v = player.getDeltaMovement();
            player.setDeltaMovement(v.x * 1.15, 0.62, v.z * 1.15);
            player.hurtMarked = true;
            player.resetFallDistance();
            level.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY(), player.getZ(), 14, 0.4, 0.05, 0.4, 0.02);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BREEZE_JUMP, SoundSource.PLAYERS, 0.8f, 1.3f);
        }
        if (player.tickCount % 10 == 0) {
            boolean storm = legs && level.isRainingAt(player.blockPosition().above());
            toggle(player.getAttribute(Attributes.MOVEMENT_SPEED), STORM_SPEED, storm, 0.25, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
            toggle(player.getAttribute(Attributes.ATTACK_SPEED), STORM_ATTACK, storm, 0.2, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
            if (storm && player.isSprinting()) {
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY() + 0.3, player.getZ(), 3, 0.3, 0.1, 0.3, 0.05);
            }
        }
        // 백호: 질주
        toggle(player.getAttribute(Attributes.MOVEMENT_SPEED), TIGER_SPRINT, GearRegistry.tigerBoots(player) && player.isSprinting(), 0.3,
                AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        // 날개 돋친 갑옷: 불사조 날개처럼 (RelicEvents 가 날갯짓 가속까지 맡는다)
    }

    private static void toggle(AttributeInstance attr, Identifier id, boolean on, double amount, AttributeModifier.Operation op) {
        if (attr == null) return;
        if (on && !attr.hasModifier(id)) attr.addTransientModifier(new AttributeModifier(id, amount, op));
        else if (!on && attr.hasModifier(id)) attr.removeModifier(id);
    }

    public static void forget(UUID id) {
        JUMP_HELD.remove(id);
        AIR_JUMPED.remove(id);
    }

    // ------------------------------------------------------------------ 피해

    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity victim = event.getEntity();
        if (!(victim.level() instanceof ServerLevel level)) return;
        var source = event.getSource();
        // 청룡 각반: 번개 면역 (기린의 번개는 30%)
        if (source.is(DamageTypeTags.IS_LIGHTNING) && GearRegistry.dragonLegs(victim)) {
            if (source.is(QilinEntity.THUNDER_DAMAGE)) {
                event.setAmount(event.getAmount() * QilinEntity.PIERCE);
            } else {
                event.setCanceled(true);
                return;
            }
        }
        Entity attacker = source.getEntity();
        ItemStack weapon = source.getWeaponItem();
        // 갑옷 꿰뚫기 (검·활): 상대 방어가 줄여 주는 피해를 단계마다 3% 무시 (X = 30%)
        if (weapon != null && !weapon.isEmpty() && attacker != null) {
            var holder = level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).get(GearRegistry.ARMOR_PIERCE);
            int lvl = holder.map(h -> EnchantmentHelper.getItemEnchantmentLevel(h, weapon)).orElse(0);
            if (lvl > 0) {
                float keep = Math.max(0.7f, 1.0f - 0.03f * lvl);
                event.getContainer().addModifier(DamageContainer.Reduction.ARMOR, (container, reduction) -> reduction * keep);
            }
        }
        // 오행 상극
        if (attacker instanceof LivingEntity living) {
            float mul = ElementCycle.multiplier(living, weapon, victim);
            if (mul != 1.0f) {
                event.setAmount(event.getAmount() * mul);
                level.sendParticles(ElementCycle.particle(living, weapon), victim.getX(), victim.getY() + victim.getBbHeight() * 0.6, victim.getZ(),
                        10, victim.getBbWidth() * 0.3, victim.getBbHeight() * 0.3, victim.getBbWidth() * 0.3, 0.1);
            }
        }
        // 검의 기운 (근접): 화염 비늘 검 불, 쇠바늘 검 출혈, 사신검 30% 하나, 기린검 40% 둘
        if (attacker instanceof LivingEntity living && source.getDirectEntity() == living && weapon != null && !victim.isDeadOrDying()) {
            SwordProcs.onHit(level, living, weapon, victim);
        }
        // 백호 신발: 근접 공격에 25% 출혈 3초
        if (attacker instanceof Player p && source.getDirectEntity() == p && GearRegistry.tigerBoots(p) && p.getRandom().nextFloat() < 0.25f) {
            BleedingEffect.apply(victim, 60, p);
        }
    }

    // ------------------------------------------------------------------ 상태 효과 면역

    public static void onApplicable(MobEffectEvent.Applicable event) {
        LivingEntity e = event.getEntity();
        MobEffectInstance in = event.getEffectInstance();
        if (in == null || e.level().isClientSide()) return;
        var effect = in.getEffect();
        boolean bleeding = effect.is(ModEffects.BLEEDING.getKey()) || effect.is(BleedingEvents.SCRAPFIRE_BLEEDING) || effect.is(BleedingEvents.SIMPLEGUNMOD_BLEEDING);
        boolean paralysis = effect.is(ModEffects.PARALYSIS.getKey());
        boolean stun = effect.is(ModEffects.STUN.getKey());
        boolean deny = false;
        if ((paralysis || stun) && GearRegistry.dragonLegs(e)) {
            if (!BleedingEvents.isDirect() && paralysis) return;      // 출혈 이벤트가 다시 거는 길에서 판단한다
            long now = e.level().getGameTime();
            boolean pierce = e.getPersistentData().getLongOr(PARALYSIS_PIERCE_TICK, -1L) == now && e.getRandom().nextFloat() < QilinEntity.PIERCE;
            deny = !pierce;
        } else if (bleeding && GearRegistry.tigerBoots(e)) {
            if (!BleedingEvents.isDirect()) return;
            boolean pierce = e.getPersistentData().getLongOr(BleedingEffect.PIERCE_UNTIL, 0L) >= e.level().getGameTime()
                    && e.getRandom().nextFloat() < QilinEntity.PIERCE;
            deny = !pierce;
        }
        if (deny) event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
    }

    // ------------------------------------------------------------------ 주작: 다시 일어나기

    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !GearRegistry.vermilionChest(player)) return;
        ServerLevel level = player.level();
        long now = level.getGameTime();
        if (now < player.getPersistentData().getLongOr(REBIRTH_READY, 0L)) return;
        event.setCanceled(true);
        player.getPersistentData().putLong(REBIRTH_READY, now + REBIRTH_COOLDOWN);
        player.setHealth(player.getMaxHealth() * 0.4f);
        for (var eff : java.util.List.copyOf(player.getActiveEffects())) {
            if (eff.getEffect().value().getCategory() == net.minecraft.world.effect.MobEffectCategory.HARMFUL) player.removeEffect(eff.getEffect());
        }
        player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 400, 0));
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1));
        player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 400, 1));
        player.invulnerableTime = 60;
        level.sendParticles(ParticleTypes.FLAME, player.getX(), player.getY() + 1, player.getZ(), 120, 0.8, 1.2, 0.8, 0.15);
        level.sendParticles(ParticleTypes.LAVA, player.getX(), player.getY() + 1, player.getZ(), 20, 0.6, 0.6, 0.6, 0.1);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0f, 0.8f);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 1.2f, 0.6f);
        player.displayClientMessage(Component.translatable("message.animalfolklore.vermilion_rebirth", REBIRTH_COOLDOWN / 1200)
                .withStyle(ChatFormatting.GOLD), false);
    }
}
