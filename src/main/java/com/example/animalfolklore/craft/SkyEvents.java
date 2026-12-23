package com.example.animalfolklore.craft;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.compat.Accessories;
import com.example.animalfolklore.entity.Allies;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** {@link SkyRegistry} 장비의 효과. */
public final class SkyEvents {
    private static final Identifier NECKLACE_KB = AnimalFolklore.id("thunder_orb_necklace_kb");
    public static final double SWING_RANGE = 16.0, NOVA_RANGE = 10.0;
    public static final float SWING_DAMAGE = 6.0f, NOVA_DAMAGE = 4.0f;

    private SkyEvents() {}

    public static boolean wearsNecklace(LivingEntity e) {
        return e instanceof Player p && Accessories.isWearing(p, "necklace", SkyRegistry.THUNDER_ORB_NECKLACE.get());
    }

    /** 번개구슬 목걸이: 마비가 걸리려 할 때 60% 확률로 버틴다. */
    public static boolean resistsParalysis(LivingEntity e) {
        return wearsNecklace(e) && e.getRandom().nextFloat() < 0.60f;
    }

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        if (p.level().isClientSide() || p.tickCount % 10 != 0) return;
        AttributeInstance kb = p.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
        if (kb == null) return;
        if (wearsNecklace(p)) kb.addOrUpdateTransientModifier(new AttributeModifier(NECKLACE_KB, 0.1, AttributeModifier.Operation.ADD_VALUE));
        else kb.removeModifier(NECKLACE_KB);
    }

    /** 번개구슬 목걸이: 번개 피해 -60%. */
    public static void onDamage(LivingDamageEvent.Pre event) {
        if (event.getSource().is(DamageTypeTags.IS_LIGHTNING) && wearsNecklace(event.getEntity())) {
            event.setNewDamage(event.getNewDamage() * 0.4f);
        }
    }

    // ---- 뇌수의 번개구슬 완드 ----
    public static boolean holdsWand(Player p) {
        return p.getMainHandItem().is(SkyRegistry.THUNDER_WAND.get());
    }

    static boolean foe(Entity e, Player p) {
        return e instanceof LivingEntity && e.isAlive() && e != p && !e.isSpectator()
                && !(e instanceof TamableAnimal t && t.getOwner() == p) && !Allies.tamedMonster(e);
    }

    static DamageSource thunder(ServerLevel level, Player p) {
        return new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(SkyRegistry.THUNDER_ORB_DAMAGE), p);
    }

    static void bolt(ServerLevel level, Vec3 at) {
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);
        if (bolt == null) return;
        bolt.snapTo(at.x, at.y, at.z);
        bolt.setVisualOnly(true);
        level.addFreshEntity(bolt);
    }

    /** 좌클릭 (허공·적): 바라보는 쪽 16칸 안 첫 적에게 번개. 공격 쿨다운이 덜 찼으면 약하게, 너무 덜 찼으면 치지 않는다. */
    public static void swing(ServerPlayer p, Entity aimed) {
        if (!holdsWand(p)) return;
        float power = p.getAttackStrengthScale(0.5f);
        if (power < 0.3f) return;
        p.resetAttackStrengthTicker();
        ServerLevel level = (ServerLevel) p.level();
        Vec3 eye = p.getEyePosition();
        Vec3 end = eye.add(p.getLookAngle().scale(SWING_RANGE));
        var block = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        if (block.getType() != HitResult.Type.MISS) end = block.getLocation();
        Entity target = aimed;
        if (target == null) {
            double best = Double.MAX_VALUE;
            for (Entity e : level.getEntities(p, new AABB(eye, end).inflate(1.0), e -> foe(e, p))) {
                var hit = e.getBoundingBox().inflate(0.4).clip(eye, end);
                if (hit.isPresent() && eye.distanceToSqr(hit.get()) < best) {
                    best = eye.distanceToSqr(hit.get());
                    target = e;
                }
            }
        }
        if (target != null && target.distanceTo(p) <= SWING_RANGE + 1.0) {
            target.hurtServer(level, thunder(level, p), SWING_DAMAGE * (0.2f + 0.8f * power * power));
            bolt(level, target.position());
        } else {
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, end.x, end.y, end.z, 16, 0.3, 0.3, 0.3, 0.25);
            level.playSound(null, end.x, end.y, end.z, SoundEvents.TRIDENT_THUNDER.value(), SoundSource.PLAYERS, 0.4f, 1.6f);
        }
        Vec3 tip = eye.add(p.getLookAngle().scale(0.9)).add(0, -0.2, 0);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, tip.x, tip.y, tip.z, 8, 0.1, 0.1, 0.1, 0.15);
        p.getMainHandItem().hurtAndBreak(1, p, EquipmentSlot.MAINHAND);
    }

    /** 우클릭: 둘레 10칸 안의 적(적대 몹, 나를 노리는 몹) 모두에게 번개. */
    public static void nova(ServerLevel level, ServerPlayer p, ItemStack stack, InteractionHand hand) {
        List<Entity> foes = level.getEntities(p, p.getBoundingBox().inflate(NOVA_RANGE), e -> foe(e, p)
                && (e instanceof Enemy || (e instanceof Mob m && m.getTarget() == p)) && e.distanceTo(p) <= NOVA_RANGE);
        int bolts = 0;
        for (Entity e : foes) {
            e.hurtServer(level, thunder(level, p), NOVA_DAMAGE);
            if (bolts++ < 6) bolt(level, e.position());
        }
        for (int i = 0; i < 24; i++) {
            double a = i * Math.PI * 2 / 24;
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX() + Math.cos(a) * 2.0, p.getY() + 1.0, p.getZ() + Math.sin(a) * 2.0, 2, 0.1, 0.3, 0.1, 0.3);
        }
        level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.TRIDENT_THUNDER.value(), SoundSource.PLAYERS, 0.8f, 1.3f);
        stack.hurtAndBreak(2, p, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
    }

    /** 완드로 적을 직접 때리면: 근접 대신 그 적에게 번개. */
    public static void onAttack(AttackEntityEvent event) {
        Player p = event.getEntity();
        if (!holdsWand(p)) return;
        event.setCanceled(true);
        if (p instanceof ServerPlayer sp) {
            sp.swing(InteractionHand.MAIN_HAND, true);
            swing(sp, event.getTarget());
        }
    }
}
