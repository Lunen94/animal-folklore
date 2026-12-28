package com.example.animalfolklore.gear;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.craft.FolkTrinkets;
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
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** 상급 엘리트 재료 갑옷 네 벌(하늘 깃털·내열 비늘·쇠바늘 흰털·먹빛 물비단)의 부위별 능력 (사용자 요청 2026-12-28, 수치는 우리가 정함). */
public final class PieceBonus {
    private static final String SKY = "sky_feather", HEAT = "heat_scale", BRISTLE = "bristle_white_fur", INK = "ink_silk";
    private static final List<String> SETS = List.of(SKY, HEAT, BRISTLE, INK);
    private static final float MORE = 1.10f, GUST = 0.20f, SCORCH = 0.25f, RETURN = 0.20f, DODGE = 0.10f;
    private static final double GUST_RADIUS = 4.0, SLOW_RADIUS = 3.0;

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

    static void tooltip(ItemStack stack, Consumer<Component> out) {
        Identifier id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (!id.getNamespace().equals(AnimalFolklore.MODID)) return;
        for (String s : SETS)
            for (String part : new String[]{"_helmet", "_chestplate", "_leggings", "_boots"})
                if (id.getPath().equals(s + part)) out.accept(Component.translatable("piece_bonus.animalfolklore." + s + part).withStyle(ChatFormatting.AQUA));
    }

    public static void init() {
        NeoForge.EVENT_BUS.addListener(PieceBonus::onTick);
        NeoForge.EVENT_BUS.addListener(PieceBonus::onIncoming);
        NeoForge.EVENT_BUS.addListener(PieceBonus::onDamage);
        NeoForge.EVENT_BUS.addListener(PieceBonus::onDamaged);
    }

    /** 바로 곁에서 몸으로 한 공격 (보스의 속성 공격도 붙어서 때리면 친다). 가시·폭발·고정 피해는 아니다. */
    private static boolean melee(DamageSource src, LivingEntity victim) {
        return src.getEntity() instanceof LivingEntity by && by != victim && src.getDirectEntity() == by && !src.is(DamageTypes.THORNS) && !src.is(DamageTypeTags.IS_EXPLOSION)
                && !src.is(DamageRules.TRUE_DAMAGE) && !src.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && by.getBoundingBox().inflate(3.0).intersects(victim.getBoundingBox());
    }

    private static void onTick(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        if (p.tickCount % 10 != 0 || !(p.level() instanceof ServerLevel level)) return;
        SetBonus.set(p, "sky_legs", Attributes.MOVEMENT_SPEED, wears(p, EquipmentSlot.LEGS, SKY) ? 0.08 : 0.0, Operation.ADD_MULTIPLIED_TOTAL);
        SetBonus.set(p, "sky_boots", Attributes.JUMP_STRENGTH, wears(p, EquipmentSlot.FEET, SKY) ? 0.08 : 0.0, Operation.ADD_VALUE);
        SetBonus.set(p, "heat_boots", Attributes.MOVEMENT_SPEED, wears(p, EquipmentSlot.FEET, HEAT) && level.dimension() == Level.NETHER ? 0.10 : 0.0, Operation.ADD_MULTIPLIED_TOTAL);
        SetBonus.set(p, "bristle_legs", Attributes.KNOCKBACK_RESISTANCE, wears(p, EquipmentSlot.LEGS, BRISTLE) ? 0.30 : 0.0, Operation.ADD_VALUE);
        SetBonus.set(p, "bristle_boots", Attributes.MOVEMENT_SPEED, wears(p, EquipmentSlot.FEET, BRISTLE) && FolkTrinkets.cold(level, p.blockPosition()) ? 0.10 : 0.0, Operation.ADD_MULTIPLIED_TOTAL);
        SetBonus.set(p, "ink_head", Attributes.OXYGEN_BONUS, wears(p, EquipmentSlot.HEAD, INK) ? 1.0 : 0.0, Operation.ADD_VALUE);
        if (p.tickCount % 60 == 0 && p.isInWaterOrRain() && wears(p, EquipmentSlot.CHEST, INK)) p.heal(1.0f);
        if (p.tickCount % 20 == 0 && !p.isSpectator() && wears(p, EquipmentSlot.FEET, INK)) slow(level, p);
    }

    /** 먹빛 신: 둘레 3블록의 적을 느리게 (길들인 몹 제외, 중립 몹은 이쪽을 노릴 때만). */
    private static int slow(ServerLevel level, Player p) {
        int n = 0;
        for (Mob m : level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(SLOW_RADIUS), x -> hostile(x, p)))
            if (m.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 0, true, true), p)) n++;
        return n;
    }

    private static boolean hostile(Mob m, LivingEntity to) {
        return m.isAlive() && m instanceof Enemy && !Allies.tamedMonster(m) && !(m instanceof NeutralMob && m.getTarget() != to);
    }

    private static void onIncoming(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof Player p) || !(p.level() instanceof ServerLevel level)) return;
        DamageSource src = event.getSource();
        if (src.is(DamageTypes.ON_FIRE) && wears(p, EquipmentSlot.LEGS, HEAT) || src.is(DamageTypes.HOT_FLOOR) && wears(p, EquipmentSlot.FEET, HEAT)) {
            event.setCanceled(true);
            return;
        }
        if (p.invulnerableTime <= 10 && wears(p, EquipmentSlot.LEGS, INK) && melee(src, p) && p.getRandom().nextFloat() < DODGE) {
            event.setCanceled(true);
            level.sendParticles(ParticleTypes.SQUID_INK, p.getX(), p.getY() + 1.0, p.getZ(), 14, 0.35, 0.6, 0.35, 0.02);
            level.playSound(null, p.blockPosition(), SoundEvents.PLAYER_ATTACK_NODAMAGE, SoundSource.PLAYERS, 0.8f, 1.4f);
        }
    }

    private static void onDamage(LivingDamageEvent.Pre event) {
        DamageSource src = event.getSource();
        LivingEntity victim = event.getEntity();
        if (!(src.getEntity() instanceof Player p) || p == victim || src.is(DamageRules.TRUE_DAMAGE)) return;
        if (src.is(DamageTypeTags.IS_PROJECTILE) && wears(p, EquipmentSlot.HEAD, SKY) || victim.isOnFire() && wears(p, EquipmentSlot.HEAD, HEAT)
                || victim.hasEffect(ModEffects.BLEEDING) && wears(p, EquipmentSlot.HEAD, BRISTLE)) event.setNewDamage(event.getNewDamage() * MORE);
    }

    private static void onDamaged(LivingDamageEvent.Post event) {
        if (!(event.getEntity() instanceof Player p) || event.getNewDamage() <= 0.0f || !(p.level() instanceof ServerLevel level) || !(event.getSource().getEntity() instanceof LivingEntity by) || by == p) return;
        if (wears(p, EquipmentSlot.CHEST, SKY)) {
            if (p.getRandom().nextFloat() < GUST) gust(level, p);
        } else if (melee(event.getSource(), p)) {
            if (wears(p, EquipmentSlot.CHEST, HEAT) && p.getRandom().nextFloat() < SCORCH) by.igniteForSeconds(4.0f);
            else if (wears(p, EquipmentSlot.CHEST, BRISTLE)) {
                int inv = by.invulnerableTime;
                by.invulnerableTime = 0;
                by.hurtServer(level, level.damageSources().thorns(p), event.getNewDamage() * RETURN);
                by.invulnerableTime = inv;   // 되돌린 피해가 칼의 피해를 막지 않게
            }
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

    private static Mob husk(ServerLevel level, double x, double z) {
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
            out.append(String.format(" | %s armor %.0f/%.0f speed %.4f jump %.2f kb %.2f air %.0f slow %s/%s", set, p.getAttributeValue(Attributes.ARMOR), p.getAttributeValue(Attributes.ARMOR_TOUGHNESS),
                    p.getAttributeValue(Attributes.MOVEMENT_SPEED), p.getAttributeValue(Attributes.JUMP_STRENGTH), p.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE), p.getAttributeValue(Attributes.OXYGEN_BONUS),
                    near.hasEffect(MobEffects.SLOWNESS), far.hasEffect(MobEffects.SLOWNESS)));
            var hit = level.damageSources().playerAttack(p);
            var arrow = EntityType.ARROW.create(level, EntitySpawnReason.COMMAND);
            out.append(String.format(" deal plain %.0f arrow %.0f burning %.0f bleeding %.0f", dealt(level, p, hit, m -> {}), dealt(level, p, level.damageSources().arrow((net.minecraft.world.entity.projectile.arrow.AbstractArrow) arrow, p), m -> {}),
                    dealt(level, p, hit, m -> m.igniteForSeconds(5)), dealt(level, p, hit, m -> BleedingEffect.apply(m, 60, p))));
            var bite = level.damageSources().mobAttack(near);
            int dodged = 0, burned = 0, blown = 0;
            float back = 0;
            for (int i = 0; i < 1000; i++) {
                var in = new LivingIncomingDamageEvent(p, new DamageContainer(bite, 10.0f));
                onIncoming(in);
                if (in.isCanceled()) dodged++;
                near.clearFire();
                near.setDeltaMovement(0, 0, 0);
                near.setHealth(near.getMaxHealth());
                onDamaged(new LivingDamageEvent.Post(p, new DamageContainer(bite, 10.0f)));
                if (near.isOnFire()) burned++;
                if (near.getDeltaMovement().horizontalDistanceSqr() > 0.2) blown++;
                back = near.getMaxHealth() - near.getHealth();
            }
            var burn = new LivingIncomingDamageEvent(p, new DamageContainer(level.damageSources().onFire(), 1.0f));
            onIncoming(burn);
            var magma = new LivingIncomingDamageEvent(p, new DamageContainer(level.damageSources().hotFloor(), 1.0f));
            onIncoming(magma);
            var lava = new LivingIncomingDamageEvent(p, new DamageContainer(level.damageSources().lava(), 4.0f));
            onIncoming(lava);
            out.append(String.format(" dodge %d scorch %d gust %d /1000 back %.2f noburn %s nomagma %s nolava %s", dodged, burned, blown, back, burn.isCanceled(), magma.isCanceled(), lava.isCanceled()));
            near.discard();
            far.discard();
        }
        // 물속: 먹빛 저고리의 회복 / 추운 곳: 쇠바늘 장화
        SetBonus.dress(p, INK);
        var pos = net.minecraft.core.BlockPos.containing(40.5, 210, 40.5);
        var was = level.getBlockState(pos);
        level.setBlockAndUpdate(pos, net.minecraft.world.level.block.Blocks.WATER.defaultBlockState());
        p.baseTick();
        p.tickCount = 60;
        p.setHealth(5.0f);
        onTick(new PlayerTickEvent.Post(p));
        out.append(" | water heal ").append(p.getHealth());
        level.setBlockAndUpdate(pos, was);
        p.baseTick();
        SetBonus.dress(p, null);
        p.tickCount = 60;
        onTick(new PlayerTickEvent.Post(p));
        out.append(String.format(" | off speed %.4f jump %.2f kb %.2f air %.0f", p.getAttributeValue(Attributes.MOVEMENT_SPEED), p.getAttributeValue(Attributes.JUMP_STRENGTH), p.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE), p.getAttributeValue(Attributes.OXYGEN_BONUS)));
        p.setHealth(p.getMaxHealth());
        p.tickCount = age;
        System.out.println(out);
    }
}
