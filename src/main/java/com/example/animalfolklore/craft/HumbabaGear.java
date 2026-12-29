package com.example.animalfolklore.craft;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.compat.Accessories;
import com.example.animalfolklore.gear.DamageRules;
import com.example.animalfolklore.gear.GearRegistry;
import com.example.animalfolklore.item.TooltipItem;
import com.example.animalfolklore.registry.ModEffects;
import com.example.animalfolklore.registry.ModItems;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * 훔바바의 광휘로 만드는 셋 (사용자 결정 2026-12-29).
 * <ul>
 *   <li>일곱 광휘의 겉옷(몸): 광휘 7겹, 겹마다 받는 피해 -3%. 6 이상의 피해에 한 겹 벗겨지고, 5초 동안 안 맞으면 1초마다 한 겹 되찾는다. 독 저항 60%, 황금 속성 +5</li>
 *   <li>훔바바의 얼굴 부적(부적): 근접으로 맞으면 15% 상대 기절 1초, 16블록 안의 적이 벽 너머로 보인다(mixin/HearingMixin). 독 저항 60%, 황금 속성 +3</li>
 *   <li>삼나무 숲의 장궁: 화살 피해 +25%, 황금 피해 +5, 20% 속박 2초. 들고 숲·타이가에 있으면 이동 속도 +5%, 주는 피해 +5%</li>
 * </ul>
 */
public final class HumbabaGear {
    public static final int LAYERS = 7;
    private static final int CALM = 100;
    private static final float LESS = 0.03f, STRIP = 6.0f, POISON = 0.60f, GLARE = 0.15f, ARROW = 1.25f, ROOT = 0.20f, WOODS = 1.05f;
    public static final double HEAR = 16.0;
    private static final Identifier SPEED = AnimalFolklore.id("cedar_bow_woods");

    private HumbabaGear() {}

    public static final DeferredItem<TooltipItem> MANTLE = ModItems.ITEMS.registerItem("humbaba_radiant_mantle", p -> new TooltipItem(p, "humbaba_radiant_mantle", 5), p -> p.stacksTo(1).rarity(Rarity.EPIC)),
            CHARM = ModItems.ITEMS.registerItem("humbaba_face_charm", p -> new TooltipItem(p, "humbaba_face_charm", 5), p -> p.stacksTo(1).rarity(Rarity.EPIC));
    public static final DeferredItem<CedarBow> BOW = ModItems.ITEMS.registerItem("cedar_forest_longbow", CedarBow::new,
            p -> p.durability(1200).enchantable(15).repairable(GearRegistry.repairs("cedar_forest_longbow")).rarity(Rarity.EPIC));

    static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(MANTLE, CHARM, BOW);
    }

    static void init() {
        NeoForge.EVENT_BUS.addListener(HumbabaGear::onTick);
        NeoForge.EVENT_BUS.addListener(HumbabaGear::onApplicable);
        NeoForge.EVENT_BUS.addListener(HumbabaGear::onDamage);
        NeoForge.EVENT_BUS.addListener(HumbabaGear::onDamaged);
    }

    public static boolean wearsMantle(LivingEntity e) {
        return e instanceof Player p && Accessories.isWearing(p, "body", MANTLE.get());
    }

    public static boolean wearsCharm(LivingEntity e) {
        return e instanceof Player p && Accessories.isWearing(p, "charm", CHARM.get());
    }

    /** 황금 속성: 겉옷 5, 부적 3 (DamageRules.elementDefense). */
    public static int gold(LivingEntity e) {
        return (wearsMantle(e) ? 5 : 0) + (wearsCharm(e) ? 3 : 0);
    }

    /** 듣는 귀 (클라이언트): 이 사람에게 벽 너머로 보이는 적인가. */
    public static boolean hears(Player p, Entity e) {
        return e instanceof Enemy && e.isAlive() && e.distanceToSqr(p) <= HEAR * HEAR && wearsCharm(p);
    }

    // ------------------------------------------------------------------ 활

    public static class CedarBow extends BowItem {
        public CedarBow(Properties p) {
            super(p);
        }

        @Override
        protected Projectile createProjectile(Level level, LivingEntity shooter, ItemStack weapon, ItemStack ammo, boolean crit) {
            Projectile proj = super.createProjectile(level, shooter, weapon, ammo, crit);
            if (proj instanceof AbstractArrow arrow) arrow.setBaseDamage(2.0 * ARROW);   // 바닐라 화살 2.0
            return proj;
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
            for (int i = 0; i < 3; i++) tooltip.accept(Component.translatable("tooltip.animalfolklore.cedar_forest_longbow." + i).withStyle(ChatFormatting.GRAY));
            DamageRules.tooltip(stack, tooltip);
        }
    }

    private static boolean woods(Player p) {
        if (!p.getMainHandItem().is(BOW.get()) && !p.getOffhandItem().is(BOW.get())) return false;
        var b = p.level().getBiome(p.blockPosition());
        return b.is(BiomeTags.IS_FOREST) || b.is(BiomeTags.IS_TAIGA);
    }

    // ------------------------------------------------------------------ 광휘

    private static final class Aura {
        int layers;
        long hurt;
    }

    private static final Map<Player, Aura> AURAS = new WeakHashMap<>();
    private static final DustParticleOptions GLOW = new DustParticleOptions(0xFFD65A, 0.8f);

    static void onTick(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        if (!(p.level() instanceof ServerLevel level)) return;
        if (p.tickCount % 10 == 0) {
            var speed = p.getAttribute(Attributes.MOVEMENT_SPEED);
            if (woods(p)) speed.addOrUpdateTransientModifier(new AttributeModifier(SPEED, 0.05, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            else speed.removeModifier(SPEED);
            if (!wearsMantle(p)) AURAS.remove(p);
            else {
                Aura a = AURAS.computeIfAbsent(p, k -> {
                    Aura n = new Aura();
                    n.hurt = level.getGameTime() - CALM;
                    return n;
                });
                if (p.tickCount % 20 == 0 && a.layers < LAYERS && level.getGameTime() - a.hurt >= CALM) {
                    a.layers++;
                    level.playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.4f, 0.9f + a.layers * 0.1f);
                }
            }
        }
        Aura a = AURAS.get(p);
        if (a == null || p.tickCount % 4 != 0 || p.isSpectator() || p.isInvisible()) return;
        for (int i = 0; i < a.layers; i++) {   // 남은 겹만큼 허리 둘레를 도는 빛
            double t = Math.PI * 2 * i / LAYERS + p.tickCount * 0.08;
            level.sendParticles(GLOW, p.getX() + Math.cos(t) * 0.85, p.getY() + 0.75 + Math.sin(t * 2) * 0.15, p.getZ() + Math.sin(t) * 0.85, 1, 0, 0, 0, 0);
        }
    }

    private static void onApplicable(MobEffectEvent.Applicable event) {
        var in = event.getEffectInstance();
        LivingEntity e = event.getEntity();
        if (in == null || e.level().isClientSide() || !in.getEffect().is(MobEffects.POISON) || event.getResult() == MobEffectEvent.Applicable.Result.DO_NOT_APPLY) return;
        if (wearsMantle(e) && e.getRandom().nextFloat() < POISON || wearsCharm(e) && e.getRandom().nextFloat() < POISON) event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
    }

    static void onDamage(LivingDamageEvent.Pre event) {
        var src = event.getSource();
        if (src.is(DamageRules.TRUE_DAMAGE)) return;
        if (event.getEntity() instanceof Player p && !src.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            Aura a = AURAS.get(p);
            if (a != null) event.setNewDamage(event.getNewDamage() * (1.0f - LESS * a.layers));
        }
        if (src.getEntity() instanceof Player by && by != event.getEntity() && woods(by)) event.setNewDamage(event.getNewDamage() * WOODS);
    }

    static void onDamaged(LivingDamageEvent.Post event) {
        var src = event.getSource();
        LivingEntity victim = event.getEntity();
        if (event.getNewDamage() <= 0.0f || !(victim.level() instanceof ServerLevel level)) return;
        if (victim instanceof Player p) {
            Aura a = AURAS.get(p);
            if (a != null) {
                a.hurt = level.getGameTime();
                if (event.getNewDamage() >= STRIP && a.layers > 0) {
                    a.layers--;
                    level.playSound(null, p.blockPosition(), SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.PLAYERS, 0.8f, 0.8f);
                    level.sendParticles(GLOW, p.getX(), p.getY() + 1.0, p.getZ(), 24, 0.5, 0.6, 0.5, 0.0);
                }
            }
            if (com.example.animalfolklore.gear.PieceBonus.melee(src, p) && wearsCharm(p) && p.getRandom().nextFloat() < GLARE) {
                ((LivingEntity) src.getEntity()).addEffect(new MobEffectInstance(ModEffects.STUN, 20, 0), p);
                level.playSound(null, p.blockPosition(), SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.PLAYERS, 0.3f, 1.6f);
            }
        }
        if (src.getDirectEntity() instanceof AbstractArrow arrow && src.getEntity() instanceof Player by && by != victim && victim.isAlive()
                && arrow.getWeaponItem() != null && arrow.getWeaponItem().is(BOW.get()) && by.getRandom().nextFloat() < ROOT) {
            victim.addEffect(new MobEffectInstance(ModEffects.BINDING, 40, 0), by);
            level.sendParticles(ParticleTypes.COMPOSTER, victim.getX(), victim.getY() + 0.3, victim.getZ(), 14, victim.getBbWidth() * 0.5, 0.2, victim.getBbWidth() * 0.5, 0.0);
        }
    }

    // ------------------------------------------------------------------ 자동 시험

    public static void selfTest(ServerLevel level) {
        var p = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
        int age = p.tickCount;
        ItemStack held = p.getMainHandItem();
        p.setPos(40.5, 210, 40.5);
        StringBuilder out = new StringBuilder("SMOKE humbaba");
        Accessories.wearForTest(p, "body", new ItemStack(MANTLE.get()));
        var hit = level.damageSources().generic();
        for (int s = 0; s <= 8; s++) {
            p.tickCount = 20;
            onTick(new PlayerTickEvent.Post(p));
        }
        for (float f : new float[]{0, 5, 6, 10}) {
            if (f > 0) onDamaged(new LivingDamageEvent.Post(p, new DamageContainer(hit, f)));
            var e = new LivingDamageEvent.Pre(p, new DamageContainer(hit, 100.0f));
            onDamage(e);
            out.append(String.format(" after%.0f layers %d taken %.0f", f, AURAS.get(p).layers, e.getNewDamage()));
        }
        onTick(new PlayerTickEvent.Post(p));
        out.append(" soon ").append(AURAS.get(p).layers);
        AURAS.get(p).hurt -= CALM;
        onTick(new PlayerTickEvent.Post(p));
        out.append(" calm ").append(AURAS.get(p).layers);
        for (int k = 0; k < 3; k++) {   // 겉옷만, 부적만, 맨몸
            Accessories.wearForTest(p, "body", k == 0 ? new ItemStack(MANTLE.get()) : ItemStack.EMPTY);
            Accessories.wearForTest(p, "charm", k == 1 ? new ItemStack(CHARM.get()) : ItemStack.EMPTY);
            int stuck = 0, stun = 0;
            for (int i = 0; i < 1000; i++) {
                p.removeAllEffects();
                p.addEffect(new MobEffectInstance(MobEffects.POISON, 40, 0));
                if (p.hasEffect(MobEffects.POISON)) stuck++;
                var m = EntityType.HUSK.create(level, EntitySpawnReason.COMMAND);
                m.setPos(41.5, 210, 40.5);
                onDamaged(new LivingDamageEvent.Post(p, new DamageContainer(level.damageSources().mobAttack(m), 3.0f)));
                if (m.hasEffect(ModEffects.STUN)) stun++;
                m.discard();
            }
            out.append(" | ").append(k == 0 ? "mantle" : k == 1 ? "charm" : "bare").append(" poison ").append(stuck).append(" glare ").append(stun).append("/1000")
                    .append(String.format(" vsFire %.3f", DamageRules.elementDefense(p, com.example.animalfolklore.gear.ElementCycle.Element.FIRE)));
        }
        p.removeAllEffects();
        p.tickCount = 20;
        onTick(new PlayerTickEvent.Post(p));
        out.append(" off ").append(AURAS.containsKey(p));
        // 활: 바닐라 활과 견줌
        for (BowItem bow : new BowItem[]{(BowItem) Items.BOW, BOW.get()}) {
            ItemStack stack = new ItemStack(bow);
            float sum = 0;
            int bound = 0;
            for (int i = 0; i < 400; i++) {
                var g = EntityType.IRON_GOLEM.create(level, EntitySpawnReason.COMMAND);
                g.setPos(40.5, 210, 44.5);
                AbstractArrow a = bow == Items.BOW ? ((net.minecraft.world.item.ArrowItem) Items.ARROW).createArrow(level, new ItemStack(Items.ARROW), p, stack) : (AbstractArrow) BOW.get().createProjectile(level, p, stack, new ItemStack(Items.ARROW), false);
                float before = g.getHealth();
                g.hurtServer(level, level.damageSources().arrow(a, p), bow == Items.BOW ? 6.0f : 7.5f);
                sum += before - g.getHealth();
                if (g.hasEffect(ModEffects.BINDING)) bound++;
                a.discard();
                g.discard();
            }
            out.append(String.format(" | %s arrow %.2f bind %d/400", bow == Items.BOW ? "bow" : "cedar", sum / 400, bound));
        }
        // 숲과 숲 밖
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(BOW.get()));
        var forest = level.findClosestBiome3d(b -> b.is(BiomeTags.IS_FOREST) || b.is(BiomeTags.IS_TAIGA), new BlockPos(0, 70, 0), 6400, 64, 64);
        var ocean = level.findClosestBiome3d(b -> !b.is(BiomeTags.IS_FOREST) && !b.is(BiomeTags.IS_TAIGA), new BlockPos(0, 70, 0), 6400, 64, 64);
        for (var at : java.util.Arrays.asList(forest, ocean)) {
            if (at == null) continue;
            p.setPos(at.getFirst().getX() + 0.5, at.getFirst().getY(), at.getFirst().getZ() + 0.5);
            onTick(new PlayerTickEvent.Post(p));
            var g = EntityType.IRON_GOLEM.create(level, EntitySpawnReason.COMMAND);
            var e = new LivingDamageEvent.Pre(g, new DamageContainer(level.damageSources().playerAttack(p), 100.0f));
            onDamage(e);
            out.append(String.format(" | %s speed %.4f deals %.0f", at == forest ? "woods" : "open", p.getAttributeValue(Attributes.MOVEMENT_SPEED), e.getNewDamage()));
            g.discard();
        }
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, held);
        p.setPos(40.5, 210, 40.5);
        onTick(new PlayerTickEvent.Post(p));
        var boss = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getValue(AnimalFolklore.id("humbaba")).create(level, EntitySpawnReason.COMMAND);
        if (boss instanceof LivingEntity b) {
            out.append(" | boss ").append(com.example.animalfolklore.gear.ElementCycle.kind(b));
            for (var x : com.example.animalfolklore.gear.ElementCycle.Element.values()) out.append(String.format(" %s %.2f", x, DamageRules.elementDefense(b, x)));
            boss.discard();
        }
        p.tickCount = age;
        System.out.println(out);
    }
}
