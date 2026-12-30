package com.example.animalfolklore.gear;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.effect.BleedingEffect;
import com.example.animalfolklore.entity.Allies;
import com.example.animalfolklore.registry.ModEffects;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** 상급 엘리트(하늘 깃털·내열 비늘·쇠바늘 흰털·먹빛 물비단)와 중간보스(라이주·필방·육오·대지거북) 재료 갑옷, 사방신·기린 갑주의 부위별 능력 (사용자 결정 2026-12-28). 먹빛 물비단은 네 벌이면 비·물에서 1.5배. */
public final class PieceBonus {
    private static final String SKY = "sky_feather", HEAT = "heat_scale", BRISTLE = "bristle_white_fur", INK = "ink_silk",
            RAIJU = "raiju_hide", BIFANG = "bifang_flame", LUWU = "luwu_pelt", TURTLE = "earth_turtle",
            AZURE = "azure_dragon_guard", VERMILION = "vermilion_guard", TIGER = "white_tiger_guard", TORTOISE = "black_tortoise_guard", QILIN = "qilin_guard", IMUGI = "imugi";
    private static final List<String> SETS = List.of(SKY, HEAT, BRISTLE, INK, RAIJU, BIFANG, LUWU, TURTLE, AZURE, VERMILION, TIGER, TORTOISE, QILIN, IMUGI);
    private static final float MORE = 1.10f, LESS = 0.90f, GUST = 0.15f, BLEED = 0.15f, RESIST = 0.20f, FLAME = 0.05f, SCORCH = 0.25f, RETURN = 0.20f, DODGE = 0.10f;
    private static final float BOLT = 0.20f, BOLT_DAMAGE = 5.0f, AURA_DAMAGE = 2.0f, FLEET = 0.35f, HUNT = 1.15f, WOUND = 0.20f, EXPOSED = 1.05f, WHOLE = 0.70f;
    private static final double AURA_RADIUS = 4.0, GUST_RADIUS = 3.0, SLOW_RADIUS = 3.0;

    private PieceBonus() {}

    private static boolean wears(LivingEntity e, EquipmentSlot slot, String set) {
        ItemStack s = e.getItemBySlot(slot);
        if (s.isEmpty()) return false;
        Identifier id = BuiltInRegistries.ITEM.getKey(s.getItem());
        String part = switch (slot) {
            case HEAD -> "_helmet";
            case CHEST -> "_chestplate";
            case LEGS -> "_leggings";
            default -> "_boots";
        };
        return id.getNamespace().equals(AnimalFolklore.MODID) && id.getPath().equals(set + part);
    }

    /** 먹빛 물비단 네 벌: 비를 맞거나 물에 있으면 부위 능력 1.5배. */
    private static float wet(Player p) {
        return p.isInWaterOrRain() && SetBonus.of(p) == SetBonus.INK_SILK ? 1.5f : 1.0f;
    }

    /** 내열 비늘 각반: 몸에 불이 붙어 있으면 주는 불 피해 +5%. 필방 각반: 늘 +10%, 주작 각반: +15%. */
    static float power(Player p, ElementCycle.Element e) {
        if (e != ElementCycle.Element.FIRE) return ImugiSet.power(p, e);
        return wears(p, EquipmentSlot.LEGS, VERMILION) ? 0.15f : wears(p, EquipmentSlot.LEGS, BIFANG) ? 0.10f : p.isOnFire() && wears(p, EquipmentSlot.LEGS, HEAT) ? FLAME : 0.0f;
    }

    private static boolean unbleeding(LivingEntity e) {
        return wears(e, EquipmentSlot.CHEST, LUWU) || wears(e, EquipmentSlot.CHEST, TIGER);
    }

    static boolean fireBoots(LivingEntity e) {
        return wears(e, EquipmentSlot.FEET, BIFANG);
    }

    static boolean turtleBoots(LivingEntity e) {
        return wears(e, EquipmentSlot.FEET, TURTLE);
    }

    static boolean turtleLegs(LivingEntity e) {
        return wears(e, EquipmentSlot.LEGS, TURTLE);
    }

    static boolean tortoiseBoots(LivingEntity e) {
        return wears(e, EquipmentSlot.FEET, TORTOISE);
    }

    static boolean tortoiseLegs(LivingEntity e) {
        return wears(e, EquipmentSlot.LEGS, TORTOISE);
    }

    public static boolean tortoiseHelmet(LivingEntity e) {
        return wears(e, EquipmentSlot.HEAD, TORTOISE);
    }

    static boolean qilinHelmet(LivingEntity e) {
        return wears(e, EquipmentSlot.HEAD, QILIN);
    }

    static boolean qilinChest(LivingEntity e) {
        return wears(e, EquipmentSlot.CHEST, QILIN);
    }

    static boolean qilinLegs(LivingEntity e) {
        return wears(e, EquipmentSlot.LEGS, QILIN);
    }

    static boolean qilinBoots(LivingEntity e) {
        return wears(e, EquipmentSlot.FEET, QILIN);
    }

    static boolean azureLegs(LivingEntity e) {
        return wears(e, EquipmentSlot.LEGS, AZURE);
    }

    /** 주는 마법 피해: 라이주 투구 1.1배, 청룡 투구 1.15배, 기린 투구 1.2배. */
    static float magic(LivingEntity e) {
        return ImugiSet.magic(e) * (wears(e, EquipmentSlot.HEAD, RAIJU) ? MORE : wears(e, EquipmentSlot.HEAD, AZURE) ? HUNT : qilinHelmet(e) ? 1.20f : 1.0f);
    }

    /** 무적 시간에 막히지 않고, 칼의 피해를 막지도 않는 덧피해. */
    static boolean strike(ServerLevel level, LivingEntity to, DamageSource src, float damage) {
        int inv = to.invulnerableTime;
        to.invulnerableTime = 0;
        boolean hit = to.hurtServer(level, src, damage);
        to.invulnerableTime = inv;
        return hit;
    }

    /** 쇠바늘 흰털 장화: 출혈을 20%로 버틴다. 육오·백호 흉갑: 출혈하지 않는다. */
    public static boolean resistsBleeding(LivingEntity e) {
        return unbleeding(e) || wears(e, EquipmentSlot.FEET, BRISTLE) && e.getRandom().nextFloat() < RESIST;
    }

    static void tooltip(ItemStack stack, Consumer<Component> out) {
        Identifier id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (!id.getNamespace().equals(AnimalFolklore.MODID)) return;
        for (String s : SETS)
            for (String part : new String[]{"_helmet", "_chestplate", "_leggings", "_boots"})
                if (id.getPath().equals(s + part)) out.accept(Component.translatable("piece_bonus.animalfolklore." + s + part).withStyle(ChatFormatting.AQUA));
    }

    public static void init() {
        ImugiSet.init();
        NeoForge.EVENT_BUS.addListener(PieceBonus::onTick);
        NeoForge.EVENT_BUS.addListener(PieceBonus::onIncoming);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, PieceBonus::onDamage);   // 무기에 덧붙은 속성 피해까지 더한 뒤
        NeoForge.EVENT_BUS.addListener(PieceBonus::onHeal);
        NeoForge.EVENT_BUS.addListener(PieceBonus::onDamaged);
    }

    /** 바로 곁에서 몸으로 한 공격 (보스의 속성 공격도 붙어서 때리면 친다). 가시·폭발·고정 피해는 아니다. */
    public static boolean melee(DamageSource src, LivingEntity victim) {
        return src.getEntity() instanceof LivingEntity by && by != victim && src.getDirectEntity() == by && !src.is(DamageTypes.THORNS) && !src.is(DamageTypeTags.IS_EXPLOSION)
                && !src.is(DamageRules.TRUE_DAMAGE) && !src.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && by.getBoundingBox().inflate(3.0).intersects(victim.getBoundingBox());
    }

    private static void onTick(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        // 청룡 신: 공중에서 웅크리면 천천히 내려온다
        if (p.tickCount % 4 == 0 && p.isShiftKeyDown() && !p.level().isClientSide() && !p.onGround() && !p.isInWater() && !p.getAbilities().flying && !p.isFallFlying() && wears(p, EquipmentSlot.FEET, AZURE))
            p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 10, 0, true, false, false));
        if (p.tickCount % 10 != 0 || !(p.level() instanceof ServerLevel level)) return;
        SetBonus.set(p, "sky_legs", Attributes.MOVEMENT_SPEED, qilinLegs(p) ? 0.20 : azureLegs(p) || wears(p, EquipmentSlot.LEGS, TIGER) ? 0.15 : wears(p, EquipmentSlot.LEGS, SKY) ? 0.08 : wears(p, EquipmentSlot.LEGS, RAIJU) ? 0.12 : wears(p, EquipmentSlot.LEGS, LUWU) ? 0.10 : turtleLegs(p) || tortoiseLegs(p) ? -0.05 : 0.0, Operation.ADD_MULTIPLIED_TOTAL);
        SetBonus.set(p, "luwu_legs", Attributes.ATTACK_DAMAGE, qilinLegs(p) ? 3.0 : wears(p, EquipmentSlot.LEGS, TIGER) ? 2.0 : wears(p, EquipmentSlot.LEGS, LUWU) ? 1.0 : 0.0, Operation.ADD_VALUE);
        SetBonus.set(p, "turtle_legs", NeoForgeMod.SWIM_SPEED, tortoiseLegs(p) ? 0.20 : turtleLegs(p) ? 0.15 : 0.0, Operation.ADD_MULTIPLIED_TOTAL);
        SetBonus.set(p, "azure_boots", Attributes.FALL_DAMAGE_MULTIPLIER, wears(p, EquipmentSlot.FEET, AZURE) || qilinBoots(p) ? -1.0 : 0.0, Operation.ADD_MULTIPLIED_TOTAL);
        SetBonus.set(p, "sky_boots", Attributes.JUMP_STRENGTH, wears(p, EquipmentSlot.FEET, SKY) ? 0.08 : wears(p, EquipmentSlot.FEET, RAIJU) || wears(p, EquipmentSlot.FEET, LUWU) || wears(p, EquipmentSlot.FEET, AZURE) || wears(p, EquipmentSlot.FEET, VERMILION) || wears(p, EquipmentSlot.FEET, TIGER) || qilinBoots(p) ? SetBonus.JUMP_ONE : 0.0, Operation.ADD_VALUE);
        SetBonus.set(p, "heat_boots", Attributes.MOVEMENT_SPEED, (wears(p, EquipmentSlot.FEET, HEAT) || fireBoots(p)) && level.dimension() == Level.NETHER ? 0.10 : 0.0, Operation.ADD_MULTIPLIED_TOTAL);
        float wet = wet(p);
        // 숨이 줄 확률은 1/(1+보너스): 0.5 면 2/3, 1 이면 1/2 (줄이는 몫 1/3 의 1.5배)
        SetBonus.set(p, "ink_head", Attributes.OXYGEN_BONUS, tortoiseHelmet(p) ? 1000.0 : wears(p, EquipmentSlot.HEAD, INK) ? wet > 1.0f ? 1.0 : 0.5 : wears(p, EquipmentSlot.HEAD, TURTLE) ? SetBonus.of(p) == SetBonus.TURTLE ? 3.0 : 2.0 : 0.0, Operation.ADD_VALUE);
        if (p.tickCount % 60 == 0 && p.isInWaterOrRain() && wears(p, EquipmentSlot.CHEST, INK)) p.heal(wet);
        if (p.tickCount % 40 == 0 && p.isOnFire() && wears(p, EquipmentSlot.LEGS, VERMILION)) p.heal(1.0f);
        if (p.hasEffect(ModEffects.BLEEDING) && unbleeding(p)) p.removeEffect(ModEffects.BLEEDING);
        if (p.tickCount % 20 != 0 || p.isSpectator()) return;
        if (wears(p, EquipmentSlot.FEET, INK)) slow(level, p, SLOW_RADIUS * wet, 0);
        else if (turtleBoots(p)) slow(level, p, AURA_RADIUS, 0);
        else if (tortoiseBoots(p)) slow(level, p, 5.0, 1);
        else if (wears(p, EquipmentSlot.FEET, RAIJU)) crackle(level, p, AURA_RADIUS, DamageTypes.LIGHTNING_BOLT, AURA_DAMAGE, ParticleTypes.ELECTRIC_SPARK);
        else if (wears(p, EquipmentSlot.FEET, VERMILION)) crackle(level, p, AURA_RADIUS, DamageTypes.IN_FIRE, 3.0f, ParticleTypes.FLAME);
    }

    /** 둘레의 보이는 적에게 1초마다: 라이주 장화 번개 2, 주작 장화 불 3, 기린 장화 냉기 3. */
    static void crackle(ServerLevel level, Player p, double radius, net.minecraft.resources.ResourceKey<net.minecraft.world.damagesource.DamageType> type, float damage, net.minecraft.core.particles.SimpleParticleType spark) {
        for (Mob m : level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(radius), x -> hostile(x, p) && x.hasLineOfSight(p)))
            if (strike(level, m, DamageRules.source(level, type, p, p), damage))
                level.sendParticles(spark, m.getX(), m.getY() + m.getBbHeight() * 0.5, m.getZ(), 6, m.getBbWidth() * 0.3, m.getBbHeight() * 0.25, m.getBbWidth() * 0.3, 0.05);
    }

    /** 대지거북 상의: 체력 40% 이하에서 받는 회복 +10%. */
    private static void onHeal(LivingHealEvent event) {
        if (event.getEntity() instanceof Player p && p.getHealth() <= p.getMaxHealth() * 0.4f && wears(p, EquipmentSlot.CHEST, TURTLE)) event.setAmount(event.getAmount() * MORE);
    }

    /** 육오 신발을 신은 사람 둘레 4블록의 적인가: 누구에게든 5% 더 다친다. */
    private static boolean exposed(LivingEntity victim) {
        if (!(victim instanceof Mob m) || !(victim.level() instanceof ServerLevel level)) return false;
        for (Player q : level.players()) if (nearLuwu(q, m)) return true;
        return false;
    }

    private static boolean nearLuwu(Player q, Mob m) {
        return !q.isSpectator() && q.getBoundingBox().inflate(AURA_RADIUS).intersects(m.getBoundingBox()) && wears(q, EquipmentSlot.FEET, LUWU) && hostile(m, q);
    }

    /** 둘레의 적을 느리게 (길들인 몹 제외, 중립 몹은 이쪽을 노릴 때만). */
    static int slow(ServerLevel level, Player p, double radius, int amplifier) {
        int n = 0;
        for (Mob m : level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(radius), x -> hostile(x, p)))
            if (m.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, amplifier, true, true), p)) n++;
        return n;
    }

    static boolean hostile(Mob m, LivingEntity to) {
        return m.isAlive() && m instanceof Enemy && !Allies.tamedMonster(m) && !(m instanceof NeutralMob && m.getTarget() != to);
    }

    static void onIncoming(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof Player p) || !(p.level() instanceof ServerLevel level)) return;
        DamageSource src = event.getSource();
        if (src.is(DamageTypes.HOT_FLOOR) && wears(p, EquipmentSlot.FEET, HEAT) || src.is(DamageTypes.ON_FIRE) && wears(p, EquipmentSlot.LEGS, BIFANG)
                || src.is(DamageTypeTags.IS_FIRE) && wears(p, EquipmentSlot.CHEST, VERMILION) || src.is(DamageTypeTags.IS_LIGHTNING) && wears(p, EquipmentSlot.CHEST, AZURE)) {
            event.setCanceled(true);
            return;
        }
        float evo = EvoBonus.dodge(p);
        boolean flame = evo > 0.0f || wears(p, EquipmentSlot.CHEST, BIFANG);
        float dodge = com.example.animalfolklore.craft.FolkGear2.dodge(p) + evo + (wears(p, EquipmentSlot.CHEST, BIFANG) ? FLEET : 0.0f) + (wears(p, EquipmentSlot.LEGS, INK) ? DODGE * wet(p) : 0.0f);
        if (dodge > 0.0f && p.invulnerableTime <= 10 && melee(src, p) && p.getRandom().nextFloat() < dodge) {
            event.setCanceled(true);
            level.sendParticles(flame ? ParticleTypes.FLAME : ParticleTypes.SQUID_INK, p.getX(), p.getY() + 1.0, p.getZ(), 14, 0.35, 0.6, 0.35, 0.02);
            level.playSound(null, p.blockPosition(), SoundEvents.PLAYER_ATTACK_NODAMAGE, SoundSource.PLAYERS, 0.8f, 1.4f);
        }
    }

    private static void onDamage(LivingDamageEvent.Pre event) {
        DamageSource src = event.getSource();
        LivingEntity victim = event.getEntity();
        if (src.is(DamageRules.TRUE_DAMAGE)) return;
        if (wears(victim, EquipmentSlot.HEAD, BRISTLE) && victim instanceof Player && src.getEntity() instanceof LivingEntity by && by != victim && by.hasEffect(ModEffects.BLEEDING))
            event.setNewDamage(event.getNewDamage() * LESS);
        if (victim instanceof Player && victim.getHealth() >= victim.getMaxHealth() && !src.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && wears(victim, EquipmentSlot.CHEST, TURTLE)) event.setNewDamage(event.getNewDamage() * WHOLE);
        if (victim instanceof Player && victim.isShiftKeyDown() && !src.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && wears(victim, EquipmentSlot.CHEST, TORTOISE)) event.setNewDamage(event.getNewDamage() * 0.70f);
        if (exposed(victim)) event.setNewDamage(event.getNewDamage() * EXPOSED);
        if (!(src.getEntity() instanceof Player p) || p == victim) return;
        if (src.is(DamageRules.MAGIC)) event.setNewDamage((event.getNewDamage() + (event.getNewDamage() > 0.0f ? ImugiSet.magicFlat(p) : 0.0f)) * magic(p));
        else if (src.is(DamageTypeTags.IS_LIGHTNING) && wears(p, EquipmentSlot.HEAD, AZURE)) event.setNewDamage(event.getNewDamage() * HUNT);
        if (victim.isOnFire() && wears(p, EquipmentSlot.HEAD, VERMILION) || victim.hasEffect(ModEffects.BLEEDING) && wears(p, EquipmentSlot.HEAD, TIGER)) event.setNewDamage(event.getNewDamage() * 1.20f);
        event.setNewDamage(event.getNewDamage() * ImugiSet.venom(p, victim));
        // 백호 신: 뛰어내리며 덮치기
        if (src.is(DamageTypes.PLAYER_ATTACK) && !p.onGround() && p.fallDistance > 0.0 && !p.isInWater() && !p.isFallFlying() && wears(p, EquipmentSlot.FEET, TIGER)) event.setNewDamage(event.getNewDamage() * 1.20f);
        if (victim.isOnFire() && wears(p, EquipmentSlot.HEAD, BIFANG) || victim.hasEffect(ModEffects.BLEEDING) && wears(p, EquipmentSlot.HEAD, LUWU)) event.setNewDamage(event.getNewDamage() * HUNT);
        if (src.is(DamageTypeTags.IS_PROJECTILE) && wears(p, EquipmentSlot.HEAD, SKY) || victim.isOnFire() && wears(p, EquipmentSlot.HEAD, HEAT)) event.setNewDamage(event.getNewDamage() * MORE);
    }

    private static void onDamaged(LivingDamageEvent.Post event) {
        if (!(event.getEntity() instanceof Player p) || event.getNewDamage() <= 0.0f || !(p.level() instanceof ServerLevel level) || !(event.getSource().getEntity() instanceof LivingEntity by) || by == p) return;
        if (event.getSource().is(DamageRules.TRUE_DAMAGE)) return;
        boolean azure = wears(p, EquipmentSlot.CHEST, AZURE);
        if (azure || wears(p, EquipmentSlot.CHEST, RAIJU)) {
            if (p.getRandom().nextFloat() < (azure ? 0.25f : BOLT)) {
                com.example.animalfolklore.craft.SkyEvents.arc(level, p.getBoundingBox().getCenter(), by.getBoundingBox().getCenter());
                strike(level, by, DamageRules.source(level, DamageTypes.LIGHTNING_BOLT, p, p), azure ? 8.0f : BOLT_DAMAGE);
                if (azure && by.isAlive()) com.example.animalfolklore.effect.ParalysisEffect.addStack(level, by);
            }
        } else if (wears(p, EquipmentSlot.CHEST, LUWU)) {
            if (p.getRandom().nextFloat() < WOUND) BleedingEffect.apply(by, 100, p);
        }
        if (wears(p, EquipmentSlot.CHEST, SKY)) {
            if (p.getRandom().nextFloat() < GUST) gust(level, p);
        } else if (melee(event.getSource(), p)) {
            if (wears(p, EquipmentSlot.CHEST, HEAT) && p.getRandom().nextFloat() < SCORCH) by.igniteForSeconds(4.0f);
            float back = wears(p, EquipmentSlot.CHEST, BRISTLE) ? RETURN : wears(p, EquipmentSlot.CHEST, TIGER) ? 0.30f : p.isShiftKeyDown() && wears(p, EquipmentSlot.CHEST, TORTOISE) ? 0.50f : 0.0f;
            if (back > 0.0f) strike(level, by, level.damageSources().thorns(p), event.getNewDamage() * back);
            if (wears(p, EquipmentSlot.LEGS, BRISTLE) && p.getRandom().nextFloat() < BLEED) BleedingEffect.apply(by, 100, p);
        }
    }

    /** 하늘 깃털 갑옷: 둘레의 적을 바람으로 날린다 (밀치기 저항은 그대로 듣는다). */
    private static void gust(ServerLevel level, Player p) {
        for (Mob m : level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(GUST_RADIUS), x -> hostile(x, p))) {
            m.knockback(1.3, p.getX() - m.getX(), p.getZ() - m.getZ());
            m.hurtMarked = true;
        }
        level.sendParticles(ParticleTypes.GUST, p.getX(), p.getY() + 0.8, p.getZ(), 3, 1.0, 0.3, 1.0, 0.0);
        level.playSound(null, p.blockPosition(), SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), SoundSource.PLAYERS, 0.7f, 1.1f);
    }

    // ------------------------------------------------------------------ 자동 시험

    static Mob husk(ServerLevel level, double x, double z) {
        Mob m = EntityType.HUSK.create(level, EntitySpawnReason.COMMAND);
        m.setPos(x, 210, z);
        level.addFreshEntity(m);
        return m;
    }

    private static float dealt(ServerLevel level, Player p, DamageSource src, Consumer<Mob> ready) {
        Mob m = husk(level, 40.5, 42.5);
        ready.accept(m);
        var c = new DamageContainer(src, 10.0f);
        var e = new LivingDamageEvent.Pre(m, c);
        onDamage(e);
        m.discard();
        return e.getNewDamage();
    }

    private static boolean stops(ServerLevel level, Player p, DamageSource src) {
        var in = new LivingIncomingDamageEvent(p, new DamageContainer(src, 1.0f));
        onIncoming(in);
        return in.isCanceled();
    }

    public static void selfTest(ServerLevel level) {
        var p = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
        int age = p.tickCount;
        p.setPos(40.5, 210, 40.5);
        p.tickCount = 60;
        p.invulnerableTime = 0;
        StringBuilder out = new StringBuilder("SMOKE piecebonus");
        for (String set : SETS) {
            SetBonus.dress(p, set);
            p.setHealth(5.0f);
            Mob near = husk(level, 42.0, 40.5), far = husk(level, 46.5, 40.5);
            onTick(new PlayerTickEvent.Post(p));
            out.append(String.format(" | %s armor %.0f/%.0f speed %.4f jump %.2f kb %.2f air %.1f slow %s/%s aura %.2f/%.2f hit %.1f swim %.2f", set, p.getAttributeValue(Attributes.ARMOR), p.getAttributeValue(Attributes.ARMOR_TOUGHNESS),
                    p.getAttributeValue(Attributes.MOVEMENT_SPEED), p.getAttributeValue(Attributes.JUMP_STRENGTH), p.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE), p.getAttributeValue(Attributes.OXYGEN_BONUS),
                    near.hasEffect(MobEffects.SLOWNESS), far.hasEffect(MobEffects.SLOWNESS),
                    near.getMaxHealth() - near.getHealth(), far.getMaxHealth() - far.getHealth(), p.getAttributeValue(Attributes.ATTACK_DAMAGE), p.getAttributeValue(NeoForgeMod.SWIM_SPEED)));
            p.setHealth(5.0f);
            p.heal(1.0f);
            out.append(String.format(" heal@5 %.2f", p.getHealth() - 5.0f));
            p.setHealth(p.getMaxHealth());
            var whole = new LivingDamageEvent.Pre(p, new DamageContainer(level.damageSources().mobAttack(near), 10.0f));
            onDamage(whole);
            out.append(String.format(" full %.1f magic %.2f", whole.getNewDamage(), dealt(level, p, level.damageSources().indirectMagic(p, p), m -> {})));
            p.setHealth(5.0f);
            var hit = level.damageSources().playerAttack(p);
            var arrow = EntityType.ARROW.create(level, EntitySpawnReason.COMMAND);
            out.append(String.format(" deal plain %.2f arrow %.2f burning %.2f bleeding %.2f", dealt(level, p, hit, m -> {}), dealt(level, p, level.damageSources().arrow((net.minecraft.world.entity.projectile.arrow.AbstractArrow) arrow, p), m -> {}),
                    dealt(level, p, hit, m -> m.igniteForSeconds(5)), dealt(level, p, hit, m -> BleedingEffect.apply(m, 60, p))));
            var bite = level.damageSources().mobAttack(near);
            int dodged = 0, burned = 0, blown = 0, bled = 0, trued = 0, resisted = 0, struck = 0;
            float back = 0;
            for (int i = 0; i < 1000; i++) {
                var in = new LivingIncomingDamageEvent(p, new DamageContainer(bite, 10.0f));
                onIncoming(in);
                if (in.isCanceled()) dodged++;
                near.clearFire();
                near.removeEffect(ModEffects.BLEEDING);
                near.setDeltaMovement(0, 0, 0);
                near.setHealth(near.getMaxHealth());
                onDamaged(new LivingDamageEvent.Post(p, new DamageContainer(bite, 10.0f)));
                if (near.isOnFire()) burned++;
                if (near.getDeltaMovement().horizontalDistanceSqr() > 0.2) blown++;
                if (near.hasEffect(ModEffects.BLEEDING)) bled++;
                back = near.getMaxHealth() - near.getHealth();
                if (back > 0) struck++;
                near.invulnerableTime = 0;
                near.setHealth(near.getMaxHealth());
                SetBonus.onDamaged(new LivingDamageEvent.Post(p, new DamageContainer(bite, 10.0f)));
                if (near.getHealth() == near.getMaxHealth() - 10.0f) trued++;
                if (resistsBleeding(p)) resisted++;
            }
            var magma = new LivingIncomingDamageEvent(p, new DamageContainer(level.damageSources().hotFloor(), 1.0f));
            onIncoming(magma);
            var lava = new LivingIncomingDamageEvent(p, new DamageContainer(level.damageSources().lava(), 4.0f));
            onIncoming(lava);
            BleedingEffect.apply(near, 60, p);
            var taken = new LivingDamageEvent.Pre(p, new DamageContainer(bite, 10.0f));
            onDamage(taken);
            float cool = DamageRules.accessoryPower(p, ElementCycle.Element.FIRE);
            p.igniteForSeconds(3);
            out.append(String.format(" fromBleeding %.0f fire+%.2f burningfire+%.2f bled %d true10 %d resist %d struck %d", taken.getNewDamage(), cool, DamageRules.accessoryPower(p, ElementCycle.Element.FIRE), bled, trued, resisted, struck));
            p.clearFire();
            out.append(String.format(" dodge %d scorch %d gust %d /1000 back %.2f nomagma %s nolava %s noburn %s nobolt %s exposed %s/%s stun %s", dodged, burned, blown, back, magma.isCanceled(), lava.isCanceled(), stops(level, p, level.damageSources().onFire()), stops(level, p, level.damageSources().lightningBolt()),
                    nearLuwu(p, near), nearLuwu(p, far), near.hasEffect(ModEffects.STUN)));
            near.discard();
            far.discard();
        }
        // 물속: 먹빛 저고리의 회복와 회피 (네 벌이라 1.5배)
        SetBonus.dress(p, INK);
        var pos = net.minecraft.core.BlockPos.containing(40.5, 210, 40.5);
        var was = level.getBlockState(pos);
        level.setBlockAndUpdate(pos, net.minecraft.world.level.block.Blocks.WATER.defaultBlockState());
        p.baseTick();
        p.tickCount = 60;
        p.setHealth(5.0f);
        onTick(new PlayerTickEvent.Post(p));
        int dodged = 0;
        Mob biter = husk(level, 41.5, 40.5);
        for (int i = 0; i < 1000; i++) {
            var in = new LivingIncomingDamageEvent(p, new DamageContainer(level.damageSources().mobAttack(biter), 10.0f));
            onIncoming(in);
            if (in.isCanceled()) dodged++;
        }
        biter.discard();
        out.append(" | wet heal ").append(p.getHealth() - 5.0f).append(" dodge ").append(dodged).append(String.format(" air %.1f", p.getAttributeValue(Attributes.OXYGEN_BONUS)));
        for (String set : List.of(TURTLE, TORTOISE)) {
            SetBonus.dress(p, set);
            p.setHealth(5.0f);
            SetBonus.onTick(new PlayerTickEvent.Post(p));
            out.append(' ').append(set).append(" water heal ").append(p.getHealth() - 5.0f);
        }
        level.setBlockAndUpdate(pos, was);
        p.baseTick();
        // 웅크린 현무, 덮치는 백호, 불붙은 주작
        p.setShiftKeyDown(true);
        var crouch = new LivingDamageEvent.Pre(p, new DamageContainer(level.damageSources().generic(), 10.0f));
        onDamage(crouch);
        out.append(String.format(" crouch %.1f cold %.2f", crouch.getNewDamage(), com.example.animalfolklore.craft.CraftEvents.coldReduction(p)));
        p.setShiftKeyDown(false);
        SetBonus.dress(p, TIGER);
        p.setOnGround(false);
        p.fallDistance = 1.0;
        out.append(String.format(" pounce %.1f", dealt(level, p, level.damageSources().playerAttack(p), m -> {})));
        p.fallDistance = 0.0;
        p.setOnGround(true);
        SetBonus.dress(p, VERMILION);
        p.setHealth(5.0f);
        p.igniteForSeconds(3);
        p.tickCount = 40;
        onTick(new PlayerTickEvent.Post(p));
        out.append(" burning heal ").append(p.getHealth() - 5.0f);
        p.clearFire();
        SetBonus.dress(p, null);
        p.tickCount = 60;
        onTick(new PlayerTickEvent.Post(p));
        out.append(String.format(" | off speed %.4f jump %.2f kb %.2f air %.0f", p.getAttributeValue(Attributes.MOVEMENT_SPEED), p.getAttributeValue(Attributes.JUMP_STRENGTH), p.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE), p.getAttributeValue(Attributes.OXYGEN_BONUS)));
        p.setHealth(p.getMaxHealth());
        p.tickCount = age;
        System.out.println(out);
    }
}
