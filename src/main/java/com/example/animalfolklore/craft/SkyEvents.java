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
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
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

    /** 마비가 걸리려 할 때: 번개구슬 목걸이 60%, 붉은 벌레 가죽 팔찌 30% 확률로 버틴다 (따로 굴린다). */
    public static boolean resistsParalysis(LivingEntity e) {
        return wearsNecklace(e) && e.getRandom().nextFloat() < 0.60f || FolkGear2.shrugsParalysis(e);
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

    public static boolean foe(Entity e, Player p) {
        return e instanceof LivingEntity && e.isAlive() && e != p && !e.isSpectator()
                && !com.example.animalfolklore.entity.Allies.ownedBy(e, p) && !com.example.animalfolklore.entity.Allies.sharesMount(p, e) && !Allies.tamedMonster(e);
    }

    static DamageSource thunder(ServerLevel level, Player p) {
        return new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(SkyRegistry.THUNDER_ORB_DAMAGE), p);
    }

    /** 완드 구슬이 있는 곳. */
    private static Vec3 tip(Player p) {
        return p.getEyePosition().add(p.getLookAngle().scale(0.9)).add(0, -0.2, 0);
    }

    /**
     * 완드에서 적까지 꺾이며 뻗는 전기 줄기와 맞은 자리의 불꽃. 마크 낙뢰(LightningBolt)와 천둥소리는 쓰지 않는다
     * (사용자 요청 2026-12-25: 피해를 줄 때마다 낙뢰가 떨어져 너무 시끄럽다).
     */
    public static void arc(ServerLevel level, Vec3 from, Vec3 to) {
        var rnd = level.getRandom();
        int joints = Math.max(2, (int) Math.ceil(from.distanceTo(to) / 1.2));
        Vec3 a = from;
        for (int j = 1; j <= joints; j++) {
            Vec3 b = from.lerp(to, j / (double) joints);
            if (j < joints) b = b.add((rnd.nextDouble() - 0.5) * 0.8, (rnd.nextDouble() - 0.5) * 0.8, (rnd.nextDouble() - 0.5) * 0.8);
            for (int k = 1; k <= 4; k++) {
                Vec3 q = a.lerp(b, k / 4.0);
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, q.x, q.y, q.z, 1, 0.01, 0.01, 0.01, 0.0);
            }
            a = b;
        }
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, to.x, to.y, to.z, 14, 0.25, 0.35, 0.25, 0.3);
    }

    /** 짧고 작은 전기 소리. */
    private static void zap(ServerLevel level, Vec3 at, float volume) {
        level.playSound(null, at.x, at.y, at.z, com.example.animalfolklore.registry.ModSounds.AZURE_STAFF_ZAP.get(), SoundSource.PLAYERS, volume, 1.25f + level.getRandom().nextFloat() * 0.15f);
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
        Entity target = aimed != null && com.example.animalfolklore.entity.Allies.sharesMount(p, aimed) ? null : aimed;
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
            Vec3 at = target.getBoundingBox().getCenter();
            arc(level, tip(p), at);
            zap(level, at, 0.35f);
        } else {
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, end.x, end.y, end.z, 16, 0.3, 0.3, 0.3, 0.25);
            zap(level, end, 0.2f);
        }
        Vec3 tip = tip(p);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, tip.x, tip.y, tip.z, 8, 0.1, 0.1, 0.1, 0.15);
        p.getMainHandItem().hurtAndBreak(1, p, EquipmentSlot.MAINHAND);
    }

    /** 우클릭: 둘레 10칸 안의 적(적대 몹, 나를 노리는 몹) 모두에게 번개. */
    public static void nova(ServerLevel level, ServerPlayer p, ItemStack stack, InteractionHand hand) {
        List<Entity> foes = level.getEntities(p, p.getBoundingBox().inflate(NOVA_RANGE), e -> foe(e, p)
                && (e instanceof Enemy || (e instanceof Mob m && m.getTarget() == p)) && e.distanceTo(p) <= NOVA_RANGE);
        int arcs = 0;
        for (Entity e : foes) {
            e.hurtServer(level, thunder(level, p), NOVA_DAMAGE);
            if (arcs++ < 12) arc(level, tip(p), e.getBoundingBox().getCenter());
        }
        for (int i = 0; i < 24; i++) {
            double a = i * Math.PI * 2 / 24;
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX() + Math.cos(a) * 2.0, p.getY() + 1.0, p.getZ() + Math.sin(a) * 2.0, 2, 0.1, 0.3, 0.1, 0.3);
        }
        zap(level, p.position(), 0.45f);   // 몇이 맞든 소리는 한 번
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

    // ---- 개발용 (CI 서버 시험) ----
    private static void mountTest(ServerLevel level, ServerPlayer p) {
        var reason = net.minecraft.world.entity.EntitySpawnReason.COMMAND;
        var horse = net.minecraft.world.entity.EntityType.HORSE.create(level, reason);
        horse.setNoAi(true);
        horse.setNoGravity(true);
        horse.setPos(40.5, 215, 40.5);
        level.addFreshEntity(horse);
        java.lang.reflect.Field seat;
        try {   // 가짜 플레이어는 startRiding 이 막혀 있어 탄 것으로 바로 적는다
            seat = Entity.class.getDeclaredField("vehicle");
            seat.setAccessible(true);
            seat.set(p, horse);
        } catch (ReflectiveOperationException e) {
            System.out.println("SMOKE mount FAILED " + e);
            return;
        }
        System.out.println("SMOKE mount riding " + p.isPassenger() + " same root " + (p.getRootVehicle() == horse));
        p.setPos(40.5, 216.0, 40.5);
        ItemStack[] weapons = {SkyRegistry.THUNDER_WAND.get().getDefaultInstance(), com.example.animalfolklore.gear.BeastGear.AZURE_DRAGON_STAFF.get().getDefaultInstance(),
                GuardianLineRegistry.BIFANG_FAN.get().getDefaultInstance(), com.example.animalfolklore.gear.BeastGear.QILIN_STAFF.get().getDefaultInstance(), new ItemStack(net.minecraft.world.item.Items.BOW)};
        for (ItemStack w : weapons) {
            var foe = net.minecraft.world.entity.EntityType.IRON_GOLEM.create(level, reason);
            foe.setNoAi(true);
            foe.setNoGravity(true);
            foe.setPos(40.5, 212.5, 46.5);
            level.addFreshEntity(foe);
            foe.tick();
            horse.setHealth(horse.getMaxHealth());
            horse.invulnerableTime = 0;
            p.setItemInHand(InteractionHand.MAIN_HAND, w);
            p.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, foe.getBoundingBox().getCenter());
            Vec3 eye = p.getEyePosition(), dir = p.getLookAngle();
            boolean through = horse.getBoundingBox().inflate(0.4).clip(eye, eye.add(dir.scale(12))).isPresent();
            if (w.is(SkyRegistry.THUNDER_WAND.get())) {
                Entity best = level.getEntities(p, new AABB(eye, eye.add(dir.scale(SWING_RANGE))).inflate(1.0), e -> foe(e, p) && e.getBoundingBox().inflate(0.4).clip(eye, eye.add(dir.scale(SWING_RANGE))).isPresent())
                        .stream().min(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(p))).orElse(null);
                if (best != null) best.hurtServer(level, thunder(level, p), SWING_DAMAGE);
            } else if (w.is(com.example.animalfolklore.gear.BeastGear.AZURE_DRAGON_STAFF.get())) {
                com.example.animalfolklore.gear.AzureStaff.testBreath(p);
            } else {
                net.minecraft.world.entity.projectile.Projectile shot = w.is(GuardianLineRegistry.BIFANG_FAN.get()) ? new FanFireball(level, p, dir, eye.add(dir.scale(0.8)).add(0, -0.15, 0))
                        : w.is(net.minecraft.world.item.Items.BOW) ? new net.minecraft.world.entity.projectile.arrow.Arrow(level, p, new ItemStack(net.minecraft.world.item.Items.ARROW), w) : null;
                if (shot == null) {
                    boolean hits = com.example.animalfolklore.entity.Allies.sharesMount(p, horse) && !com.example.animalfolklore.entity.Allies.sharesMount(p, foe);
                    System.out.println("SMOKE mount qilin_staff shares mount only with horse " + hits);
                    foe.discard();
                    continue;
                }
                if (w.is(net.minecraft.world.item.Items.BOW)) shot.shoot(dir.x, dir.y, dir.z, 2.0f, 0.0f);
                level.addFreshEntity(shot);
                for (int t = 0; t < 40 && shot.isAlive(); t++) shot.tick();
                shot.discard();
            }
            System.out.println("SMOKE mount " + w.getItem() + " line crosses horse " + through + String.format(" horse lost %.1f foe lost %.1f", horse.getMaxHealth() - horse.getHealth(), foe.getMaxHealth() - foe.getHealth()));
            foe.discard();
        }
        try {
            seat.set(p, null);
        } catch (ReflectiveOperationException e) {
            System.out.println("SMOKE mount FAILED " + e);
        }
        horse.discard();
    }

    public static void selfTest(ServerLevel level) {
        for (var item : List.of(SkyRegistry.THUNDER_WAND, SkyRegistry.CELESTIAL_BOW)) {
            StringBuilder out = new StringBuilder("SMOKE enchants " + item.getId().getPath());
            level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).listElements().filter(h -> h.value().canEnchant(item.get().getDefaultInstance()))
                    .forEach(h -> out.append(' ').append(h.key().identifier()));
            System.out.println(out);
        }
        var p = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
        var c = new net.minecraft.core.BlockPos(40, 210, 40);
        p.setPos(Vec3.atBottomCenterOf(c));
        ItemStack held = p.getMainHandItem();
        ItemStack wand = SkyRegistry.THUNDER_WAND.get().getDefaultInstance();
        p.setItemInHand(InteractionHand.MAIN_HAND, wand);
        List<LivingEntity> foes = new java.util.ArrayList<>();
        for (int i = 0; i < 3; i++) {
            var z = net.minecraft.world.entity.EntityType.HUSK.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            z.setNoAi(true);
            z.setNoGravity(true);
            z.setPos(c.getX() + 0.5 + 3 * (i - 1), c.getY(), c.getZ() + 4.5);
            level.addFreshEntity(z);
            foes.add(z);
        }
        nova(level, p, wand, InteractionHand.MAIN_HAND);
        StringBuilder out = new StringBuilder("SMOKE wand foes hp after nova");
        for (LivingEntity z : foes) out.append(String.format(" %.1f/%.0f", z.getHealth(), z.getMaxHealth()));
        int bolts = level.getEntitiesOfClass(net.minecraft.world.entity.LightningBolt.class, new AABB(c).inflate(40)).size();
        System.out.println(out + " lightning bolts " + bolts);
        foes.forEach(Entity::discard);
        mountTest(level, p);
        p.setItemInHand(InteractionHand.MAIN_HAND, held);
    }
}
