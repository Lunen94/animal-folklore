package com.example.animalfolklore.craft;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.compat.Accessories;
import com.example.animalfolklore.effect.BleedingEffect;
import com.example.animalfolklore.entity.Allies;
import com.example.animalfolklore.gear.DamageRules;
import com.example.animalfolklore.gear.ElementCycle.Element;
import com.example.animalfolklore.gear.GearRegistry;
import com.example.animalfolklore.item.TooltipItem;
import com.example.animalfolklore.registry.ModEffects;
import com.example.animalfolklore.registry.ModItems;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwingAnimationType;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * 한 재료로 여러 가지를 만들게 (사용자 결정 2026-12-31): 보스 재료 아홉, 엘리트 재료 일곱.
 * 능력은 사용자가 확인한 표 그대로이고, 내구도·느려짐 시간·출혈 확률처럼 표에 없던 수치는 우리가 정했다.
 */
public final class SpoilsGear {
    static final float STEAL = 0.15f, RAGE = 0.30f, BLEED = 0.25f, HEAL_BLOCK = 0.10f, HEAL_MAX = 3.0f, WITHER_RESIST = 0.50f, KILL_HEAL = 2.0f, TRICK = 0.10f, HORN_RANGE = 8.0f;
    public static final float HUNDUN_DAMAGE = 6.0f, FOXFIRE_DAMAGE = 4.0f, CHAOS = 9.0f, GOLD_ARROW = 4.0f, CAPE_POISON = 0.20f;
    static final int TRICK_REST = 600, HORN_REST = 1200, HORN_TICKS = 300, NECKLACE_TICKS = 100;
    private static final double WAND_RANGE = 16.0;

    private SpoilsGear() {}

    public static final ResourceKey<DamageType> HUNDUN = ResourceKey.create(Registries.DAMAGE_TYPE, AnimalFolklore.id("hundun_wand")),
            FOXFIRE = ResourceKey.create(Registries.DAMAGE_TYPE, AnimalFolklore.id("foxfire"));

    /** 미노타우로스의 뿔나팔: 공격력 +10%. */
    public static final class RallyEffect extends MobEffect {
        RallyEffect() {
            super(MobEffectCategory.BENEFICIAL, 0xE0A040);
            this.addAttributeModifier(Attributes.ATTACK_DAMAGE, AnimalFolklore.id("horn_rally"), 0.10, Operation.ADD_MULTIPLIED_TOTAL);
        }
    }

    public static final DeferredHolder<MobEffect, RallyEffect> RALLY = ModEffects.EFFECTS.register("horn_rally", RallyEffect::new);

    // ------------------------------------------------------------------ 무기

    private static ToolMaterial metal(String name, int durability) {
        return new ToolMaterial(BlockTags.INCORRECT_FOR_DIAMOND_TOOL, durability, 8.0f, 0.0f, 15, GearRegistry.repairs(name));
    }

    /** 공격력(맨손 1 포함)·공격 속도(초당)·사거리. */
    private static ItemAttributeModifiers stats(double damage, double speed, double reach) {
        var b = ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, damage - 1.0, Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, speed - 4.0, Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
        if (reach > 0) b.add(Attributes.ENTITY_INTERACTION_RANGE, new AttributeModifier(AnimalFolklore.id("spear_reach"), reach, Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
        return b.build();
    }

    private static DeferredItem<TooltipItem> blade(String name, int lines, int durability, double damage, double speed, double reach) {
        return ModItems.ITEMS.registerItem(name, p -> new TooltipItem(p, name, lines), p -> {
            var q = p.sword(metal(name, durability), 0.0f, 0.0f).rarity(Rarity.EPIC).attributes(stats(damage, speed, reach));
            return reach > 0 ? q.component(DataComponents.SWING_ANIMATION, new SwingAnimation(SwingAnimationType.STAB, 11)) : q;
        });
    }

    public static final DeferredItem<TooltipItem> BLADES = blade("qiongqi_gale_blades", 2, 1800, 6, 2.0, 0), GREATSWORD = blade("taowu_tusk_greatsword", 2, 1800, 13, 0.9, 0),
            SPEAR = blade("fenrir_fang_spear", 2, 1800, 10, 1.2, 1);

    /** 완드: 좌클릭 16칸 마법. 청룡 스테프·번개구슬 완드와 같은 1초에 한 번. */
    private static DeferredItem<TooltipItem> wand(String name, int durability, Rarity rarity) {
        return ModItems.ITEMS.registerItem(name, p -> new TooltipItem(p, name, 2), p -> p.durability(durability).repairable(GearRegistry.repairs(name)).rarity(rarity)
                .attributes(ItemAttributeModifiers.builder().add(Attributes.ATTACK_SPEED, new AttributeModifier(AnimalFolklore.id(name + "_speed"), -3.0, Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND).build()));
    }

    public static final DeferredItem<TooltipItem> HUNDUN_WAND = wand("hundun_wand", 700, Rarity.EPIC), FOXFIRE_WAND = wand("foxfire_wand", 400, Rarity.RARE);

    private static void lines(String name, int n, ItemStack stack, Consumer<Component> out) {
        for (int i = 0; i < n; i++) out.accept(Component.translatable("tooltip.animalfolklore." + name + "." + i).withStyle(i == 0 ? ChatFormatting.GOLD : ChatFormatting.GRAY));
        DamageRules.tooltip(stack, out);
    }

    public static final class AntlerBow extends BowItem {
        AntlerBow(Properties p) {
            super(p);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
            lines("wendigo_antler_bow", 2, stack, tooltip);
        }
    }

    public static final class FangCrossbow extends CrossbowItem {
        FangCrossbow(Properties p) {
            super(p);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
            super.appendHoverText(stack, context, display, tooltip, flag);
            lines("imugi_fang_crossbow", 2, stack, tooltip);
        }
    }

    public static final DeferredItem<AntlerBow> ANTLER_BOW = ModItems.ITEMS.registerItem("wendigo_antler_bow", AntlerBow::new,
            p -> p.durability(700).enchantable(12).repairable(GearRegistry.repairs("wendigo_antler_bow")).rarity(Rarity.RARE));
    public static final DeferredItem<FangCrossbow> CROSSBOW = ModItems.ITEMS.registerItem("imugi_fang_crossbow", FangCrossbow::new,
            p -> p.durability(1600).component(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY).enchantable(15).repairable(GearRegistry.repairs("imugi_fang_crossbow")).rarity(Rarity.EPIC));

    /** 특별한 화살: 날아가는 모습은 바닐라 화살, 맞힌 뒤의 일은 주울 때 나오는 아이템으로 안다. */
    public static final class SpoilArrow extends ArrowItem {
        private final String name;

        SpoilArrow(Properties p, String name) {
            super(p);
            this.name = name;
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
            tooltip.accept(Component.translatable("tooltip.animalfolklore." + this.name + ".0").withStyle(ChatFormatting.GRAY));
        }
    }

    public static final DeferredItem<SpoilArrow> VENOM_ARROW = ModItems.ITEMS.registerItem("venom_arrow", p -> new SpoilArrow(p, "venom_arrow"), p -> p),
            GOLD_PLUME_ARROW = ModItems.ITEMS.registerItem("golden_plume_arrow", p -> new SpoilArrow(p, "golden_plume_arrow"), p -> p.rarity(Rarity.UNCOMMON));

    private static boolean shot(Entity direct, Item arrow) {
        return direct instanceof AbstractArrow a && a.getPickupItemStackOrigin().is(arrow);
    }

    /** 금빛 깃 화살인가 (DamageRules: 황금 피해 4 를 덧붙인다). */
    public static boolean golden(Entity direct) {
        return shot(direct, GOLD_PLUME_ARROW.get());
    }

    /** 혼돈의 완드: 맞힐 때마다 네 속성 가운데 하나. */
    public static Element chaos(LivingEntity by) {
        return new Element[]{Element.FIRE, Element.WATER, Element.WIND, Element.METAL}[by.getRandom().nextInt(4)];
    }

    // ------------------------------------------------------------------ 방패·투구·장신구

    private static DeferredItem<FolkShieldItem> shield(String name, int durability) {
        return ModItems.ITEMS.registerItem(name, p -> new FolkShieldItem(p, name, 2), p -> CraftRegistry.shield(p, durability, "repairs_" + name).rarity(Rarity.EPIC));
    }

    public static final DeferredItem<FolkShieldItem> TAOTIE_SHIELD = shield("taotie_horn_shield", 1200), NIDHOGG_SHIELD = shield("nidhogg_scale_shield", 1800);

    private static final ArmorMaterial HEL = hel();

    private static ArmorMaterial hel() {
        var def = new EnumMap<ArmorType, Integer>(ArmorType.class);
        def.putAll(ArmorMaterials.DIAMOND.defense());
        def.put(ArmorType.HELMET, 4);
        return new ArmorMaterial(48, def, 15, ArmorMaterials.NETHERITE.equipSound(), 3.0f, 0.1f, GearRegistry.repairs("hel_half_helmet"), ResourceKey.create(EquipmentAssets.ROOT_ID, AnimalFolklore.id("hel_half")));
    }

    public static final DeferredItem<TooltipItem> HEL_HELMET = ModItems.ITEMS.registerItem("hel_half_helmet", p -> new TooltipItem(p, "hel_half_helmet", 2), p -> p.humanoidArmor(HEL, ArmorType.HELMET).rarity(Rarity.EPIC));

    private static DeferredItem<TooltipItem> trinket(String name, int lines, Rarity rarity) {
        return ModItems.ITEMS.registerItem(name, p -> new TooltipItem(p, name, lines), p -> p.stacksTo(1).rarity(rarity));
    }

    public static final DeferredItem<TooltipItem> LOKI_CHARM = trinket("loki_trick_charm", 2, Rarity.EPIC), TROLL_NECKLACE = trinket("troll_tusk_necklace", 2, Rarity.RARE), WYVERN_CAPE = trinket("wyvern_scale_cape", 3, Rarity.RARE);

    public static final class WarHorn extends TooltipItem {
        WarHorn(Properties p) {
            super(p, "minotaur_war_horn", 2);
        }

        @Override
        public InteractionResult use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (player.getCooldowns().isOnCooldown(stack)) return InteractionResult.FAIL;
            if (level instanceof ServerLevel server) blow(server, player);
            player.getCooldowns().addCooldown(stack, HORN_REST);
            return InteractionResult.SUCCESS;
        }
    }

    public static final DeferredItem<WarHorn> WAR_HORN = ModItems.ITEMS.registerItem("minotaur_war_horn", WarHorn::new, p -> p.stacksTo(1).rarity(Rarity.RARE));

    static int blow(ServerLevel level, Player p) {
        int n = 0;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(HORN_RANGE), e -> e.isAlive() && !e.isSpectator() && e.distanceTo(p) <= HORN_RANGE && (e instanceof Player || Allies.ownedBy(e, p)))) {
            e.addEffect(new MobEffectInstance(RALLY, HORN_TICKS, 0), p);
            level.sendParticles(ParticleTypes.ANGRY_VILLAGER, e.getX(), e.getY() + e.getBbHeight() + 0.3, e.getZ(), 2, 0.2, 0.1, 0.2, 0.0);
            n++;
        }
        level.playSound(null, p.blockPosition(), SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(2).value(), SoundSource.PLAYERS, 3.0f, 0.8f);
        return n;
    }

    static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(BLADES, GREATSWORD, SPEAR, HUNDUN_WAND, CROSSBOW, TAOTIE_SHIELD, NIDHOGG_SHIELD, HEL_HELMET, LOKI_CHARM, FOXFIRE_WAND, ANTLER_BOW, VENOM_ARROW, GOLD_PLUME_ARROW, TROLL_NECKLACE, WYVERN_CAPE, WAR_HORN);
    }

    static void init() {
        NeoForge.EVENT_BUS.addListener(SpoilsGear::onTick);
        NeoForge.EVENT_BUS.addListener(SpoilsGear::onAttack);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, SpoilsGear::onIncoming);
        NeoForge.EVENT_BUS.addListener(SpoilsGear::onDamage);
        NeoForge.EVENT_BUS.addListener(SpoilsGear::onDamaged);
        NeoForge.EVENT_BUS.addListener(SpoilsGear::onBlock);
        NeoForge.EVENT_BUS.addListener(SpoilsGear::onApplicable);
        NeoForge.EVENT_BUS.addListener(SpoilsGear::onDeath);
    }

    private static boolean wears(LivingEntity e, String slot, DeferredItem<TooltipItem> item) {
        return e instanceof Player p && Accessories.isWearing(p, slot, item.get());
    }

    public static boolean wearsCape(LivingEntity e) {
        return wears(e, "back", WYVERN_CAPE);
    }

    private static boolean helm(LivingEntity e) {
        return e.getItemBySlot(EquipmentSlot.HEAD).is(HEL_HELMET.get());
    }

    // ------------------------------------------------------------------ 완드

    public static boolean holdsWand(Player p) {
        return isWand(p.getMainHandItem());
    }

    public static boolean isWand(ItemStack s) {
        return s.is(HUNDUN_WAND.get()) || s.is(FOXFIRE_WAND.get());
    }

    private static final ParticleOptions[] MIX = {ParticleTypes.FLAME, ParticleTypes.SPLASH, ParticleTypes.CLOUD, ParticleTypes.CRIT, new DustParticleOptions(0x1A141E, 1.1f)};

    /** 바라보는 쪽 16칸 안 첫 적 (벽 앞까지). */
    public static void swing(ServerPlayer p, Entity aimed) {
        if (!holdsWand(p)) return;
        float power = p.getAttackStrengthScale(0.5f);
        if (power < 0.3f) return;
        p.resetAttackStrengthTicker();
        boolean fox = p.getMainHandItem().is(FOXFIRE_WAND.get());
        ServerLevel level = (ServerLevel) p.level();
        Vec3 eye = p.getEyePosition(), end = eye.add(p.getLookAngle().scale(WAND_RANGE));
        var block = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        if (block.getType() != HitResult.Type.MISS) end = block.getLocation();
        Entity target = aimed != null && Allies.sharesMount(p, aimed) ? null : aimed;
        if (target == null) {
            double best = Double.MAX_VALUE;
            for (Entity e : level.getEntities(p, new AABB(eye, end).inflate(1.0), e -> SkyEvents.foe(e, p))) {
                var hit = e.getBoundingBox().inflate(0.4).clip(eye, end);
                if (hit.isPresent() && eye.distanceToSqr(hit.get()) < best) {
                    best = eye.distanceToSqr(hit.get());
                    target = e;
                }
            }
        }
        if (target != null) end = target.getBoundingBox().getCenter();
        Vec3 from = eye.add(p.getLookAngle().scale(0.9)).add(0, -0.2, 0);
        int steps = Math.max(4, (int) (from.distanceTo(end) * 3));
        for (int i = 0; i <= steps; i++) {
            Vec3 q = from.lerp(end, i / (double) steps);
            double w = Math.sin(i * 0.9) * 0.18, u = Math.cos(i * 0.9) * 0.18;
            level.sendParticles(fox ? ParticleTypes.SOUL_FIRE_FLAME : MIX[i % MIX.length], q.x + u, q.y + w, q.z - u, 1, 0.02, 0.02, 0.02, 0.0);
        }
        level.sendParticles(fox ? ParticleTypes.SOUL_FIRE_FLAME : MIX[4], end.x, end.y, end.z, 14, 0.25, 0.3, 0.25, 0.04);
        level.playSound(null, p.blockPosition(), fox ? SoundEvents.FIRECHARGE_USE : SoundEvents.EVOKER_CAST_SPELL, SoundSource.PLAYERS, 0.4f, fox ? 1.5f : 0.7f + level.getRandom().nextFloat() * 0.6f);
        if (target != null) target.hurtServer(level, source(level, fox ? FOXFIRE : HUNDUN, p), (fox ? FOXFIRE_DAMAGE : HUNDUN_DAMAGE) * (0.2f + 0.8f * power * power));
        p.getMainHandItem().hurtAndBreak(1, p, EquipmentSlot.MAINHAND);
    }

    private static DamageSource source(ServerLevel level, ResourceKey<DamageType> type, Player p) {
        return new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(type), p);
    }

    private static void onAttack(AttackEntityEvent event) {
        Player p = event.getEntity();
        if (!holdsWand(p)) return;
        event.setCanceled(true);
        if (p instanceof ServerPlayer sp) {
            sp.swing(InteractionHand.MAIN_HAND, true);
            swing(sp, event.getTarget());
        }
    }

    // ------------------------------------------------------------------ 능력

    static void onTick(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        if (p.level().isClientSide()) return;
        if (p.tickCount % NECKLACE_TICKS == 0 && p.isAlive() && p.getHealth() < p.getMaxHealth() && wears(p, "necklace", TROLL_NECKLACE)) p.heal(1.0f);
        if (p.tickCount % 10 != 0) return;
        var fall = p.getAttribute(Attributes.FALL_DAMAGE_MULTIPLIER);
        Identifier id = AnimalFolklore.id("wyvern_cape_fall");
        if (wearsCape(p)) fall.addOrUpdateTransientModifier(new AttributeModifier(id, -0.30, Operation.ADD_MULTIPLIED_BASE));
        else fall.removeModifier(id);
    }

    private static final Map<Player, Long> TRICKED = new WeakHashMap<>();

    /** 로키의 속임수 부적: 고정 피해(보스 즉사기)와 이미 무적인 동안은 셈하지 않는다. */
    static void onIncoming(LivingIncomingDamageEvent event) {
        DamageSource src = event.getSource();
        if (event.isCanceled() || !(event.getEntity() instanceof Player p) || !(p.level() instanceof ServerLevel level) || event.getAmount() <= 0.0f || !(src.getEntity() instanceof LivingEntity by) || by == p || p.invulnerableTime > 10
                || src.is(DamageRules.TRUE_DAMAGE) || src.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || !wears(p, "charm", LOKI_CHARM)) return;
        long now = level.getGameTime();
        if (now - TRICKED.getOrDefault(p, -100000L) < TRICK_REST || p.getRandom().nextFloat() >= TRICK) return;
        TRICKED.put(p, now);
        event.setCanceled(true);
        p.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 40, 0, false, false, true));
        level.sendParticles(ParticleTypes.POOF, p.getX(), p.getY() + 1.0, p.getZ(), 24, 0.4, 0.7, 0.4, 0.04);
        level.playSound(null, p.blockPosition(), SoundEvents.ILLUSIONER_MIRROR_MOVE, SoundSource.PLAYERS, 0.8f, 1.2f);
    }

    /** 도올의 엄니 대검: 잃은 체력만큼 주는 피해가 는다 (최대 +30%). */
    public static float rage(Player p) {
        return 1.0f + RAGE * (1.0f - Math.max(0.0f, Math.min(1.0f, p.getHealth() / p.getMaxHealth())));
    }

    static void onDamage(LivingDamageEvent.Pre event) {
        var src = event.getSource();
        if (!src.is(DamageRules.TRUE_DAMAGE) && src.getEntity() instanceof Player p && src.getDirectEntity() == p && p != event.getEntity() && p.getMainHandItem().is(GREATSWORD.get())) event.setNewDamage(event.getNewDamage() * rage(p));
    }

    static void onDamaged(LivingDamageEvent.Post event) {
        var src = event.getSource();
        LivingEntity v = event.getEntity();
        if (event.getNewDamage() <= 0.0f || !(v.level() instanceof ServerLevel level) || !(src.getEntity() instanceof LivingEntity by) || by == v || !v.isAlive()) return;
        if (src.getDirectEntity() instanceof AbstractArrow arrow) {
            ItemStack bow = arrow.getWeaponItem();
            if (shot(arrow, VENOM_ARROW.get())) v.addEffect(new MobEffectInstance(MobEffects.POISON, 160, 1), by);
            if (bow != null && bow.is(CROSSBOW.get())) v.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1), by);
            if (bow != null && bow.is(ANTLER_BOW.get())) {
                v.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1), by);
                level.sendParticles(ParticleTypes.SNOWFLAKE, v.getX(), v.getY() + v.getBbHeight() * 0.5, v.getZ(), 10, 0.3, 0.4, 0.3, 0.02);
            }
            return;
        }
        if (!src.is(DamageTypes.PLAYER_ATTACK) || !(by instanceof Player p) || src.getDirectEntity() != p) return;
        ItemStack held = p.getMainHandItem();
        if (held.is(SPEAR.get()) && p.getRandom().nextFloat() < BLEED) BleedingEffect.apply(v, 100, p);
        if (held.is(BLADES.get()) && p.getRandom().nextFloat() < STEAL) steal(level, v, p);
    }

    /** 이로운 효과 하나를 빼앗는다: 남은 시간 그대로, 길어도 30초. */
    static boolean steal(ServerLevel level, LivingEntity v, Player p) {
        var good = v.getActiveEffects().stream().filter(e -> e.getEffect().value().getCategory() == MobEffectCategory.BENEFICIAL).toList();
        if (good.isEmpty()) return false;
        MobEffectInstance e = good.get(p.getRandom().nextInt(good.size()));
        int ticks = e.isInfiniteDuration() ? 600 : Math.min(600, e.getDuration());
        if (!v.removeEffect(e.getEffect())) return false;
        p.addEffect(new MobEffectInstance(e.getEffect(), ticks, e.getAmplifier()), p);
        level.sendParticles(ParticleTypes.SWEEP_ATTACK, v.getX(), v.getY() + v.getBbHeight() * 0.6, v.getZ(), 3, 0.4, 0.3, 0.4, 0.0);
        level.playSound(null, v.blockPosition(), SoundEvents.PHANTOM_FLAP, SoundSource.PLAYERS, 0.7f, 1.4f);
        return true;
    }

    static float repay(float blocked) {
        return Math.min(HEAL_MAX, blocked * HEAL_BLOCK);
    }

    private static void onBlock(LivingShieldBlockEvent event) {
        LivingEntity e = event.getEntity();
        if (!event.getBlocked() || !(e.level() instanceof ServerLevel level)) return;
        ItemStack shield = e.getUseItem();
        if (shield.is(TAOTIE_SHIELD.get())) {
            e.heal(repay(event.getBlockedDamage()));
            level.sendParticles(ParticleTypes.HEART, e.getX(), e.getY() + e.getBbHeight() + 0.2, e.getZ(), 2, 0.3, 0.1, 0.3, 0.0);
        } else if (shield.is(NIDHOGG_SHIELD.get()) && event.getDamageSource().getEntity() instanceof LivingEntity by && by != e) {
            by.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1), e);
            by.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 0), e);
        }
    }

    static void onApplicable(MobEffectEvent.Applicable event) {
        var in = event.getEffectInstance();
        LivingEntity e = event.getEntity();
        if (in == null || e.level().isClientSide() || event.getResult() == MobEffectEvent.Applicable.Result.DO_NOT_APPLY || !in.getEffect().is(MobEffects.WITHER)) return;
        if (helm(e) && e.getRandom().nextFloat() < WITHER_RESIST) event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
    }

    static void onDeath(LivingDeathEvent event) {
        if (event.getSource().getEntity() instanceof Player p && p != event.getEntity() && !p.level().isClientSide() && helm(p)) p.heal(KILL_HEAL);
    }

    // ------------------------------------------------------------------ 자동 시험

    private static float strike(ServerLevel level, DamageSource src, float amount, EntityType<? extends LivingEntity> type) {
        var g = type.create(level, EntitySpawnReason.COMMAND);
        g.setPos(40.5, 210, 44.5);
        float before = g.getHealth();
        g.hurtServer(level, src, amount);
        float lost = before - g.getHealth();
        g.discard();
        return lost;
    }

    public static void selfTest(ServerLevel level) {
        var p = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
        ItemStack held = p.getMainHandItem();
        int age = p.tickCount;
        p.setPos(40.5, 210, 40.5);
        p.removeAllEffects();
        StringBuilder out = new StringBuilder("SMOKE spoils");
        for (var w : List.of(BLADES, GREATSWORD, SPEAR)) {
            ItemStack s = new ItemStack(w.get());
            p.setItemInHand(InteractionHand.MAIN_HAND, s);
            double[] v = {1, 4};
            s.forEachModifier(EquipmentSlot.MAINHAND, (a, m) -> {
                if (a.is(Attributes.ATTACK_DAMAGE)) v[0] += m.amount();
                if (a.is(Attributes.ATTACK_SPEED)) v[1] += m.amount();
            });
            var base = p.getAttribute(Attributes.ATTACK_DAMAGE);
            double was = base.getBaseValue();
            base.setBaseValue(v[0]);
            p.setHealth(p.getMaxHealth());
            float full = strike(level, level.damageSources().playerAttack(p), (float) v[0], EntityType.IRON_GOLEM);
            p.setHealth(p.getMaxHealth() * 0.5f);
            float half = strike(level, level.damageSources().playerAttack(p), (float) v[0], EntityType.IRON_GOLEM);
            base.setBaseValue(was);
            out.append(String.format(" | %s %.0f/%.1f hits %.2f halfHp %.2f", w.getId().getPath(), v[0], v[1], full, half));
        }
        p.setHealth(p.getMaxHealth());
        // 효과 빼앗기·출혈
        int stolen = 0, bled = 0;
        for (int i = 0; i < 1000; i++) {
            var g = EntityType.IRON_GOLEM.create(level, EntitySpawnReason.COMMAND);
            g.setPos(41.5, 210, 40.5);
            g.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 1200, 0));
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(BLADES.get()));
            onDamaged(new LivingDamageEvent.Post(g, new DamageContainer(level.damageSources().playerAttack(p), 5.0f)));
            if (!g.hasEffect(MobEffects.STRENGTH) && p.hasEffect(MobEffects.STRENGTH)) stolen++;
            p.removeAllEffects();
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(SPEAR.get()));
            onDamaged(new LivingDamageEvent.Post(g, new DamageContainer(level.damageSources().playerAttack(p), 5.0f)));
            if (g.hasEffect(ModEffects.BLEEDING)) bled++;
            g.discard();
        }
        out.append(" | steal ").append(stolen).append(" bleed ").append(bled).append("/1000");
        // 완드: 실제로 휘둘러 4칸 앞의 허스크를 맞힌다
        for (var w : List.of(HUNDUN_WAND, FOXFIRE_WAND)) {
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(w.get()));
            out.append(String.format(" | %s golem %.2f", w.getId().getPath(), strike(level, source(level, w == FOXFIRE_WAND ? FOXFIRE : HUNDUN, p), w == FOXFIRE_WAND ? FOXFIRE_DAMAGE : HUNDUN_DAMAGE, EntityType.IRON_GOLEM)));
        }
        // 활·석궁·화살
        ItemStack bow = new ItemStack(net.minecraft.world.item.Items.BOW), plain = new ItemStack(net.minecraft.world.item.Items.ARROW);
        Object[][] shots = {{"plain", bow, plain, 6.0f}, {"antler", new ItemStack(ANTLER_BOW.get()), plain, 6.0f}, {"crossbow", new ItemStack(CROSSBOW.get()), plain, 7.0f},
                {"venom", bow, new ItemStack(VENOM_ARROW.get()), 6.0f}, {"golden", bow, new ItemStack(GOLD_PLUME_ARROW.get()), 6.0f}};
        for (Object[] s : shots) {
            ItemStack w = (ItemStack) s[1], a = (ItemStack) s[2];
            p.setItemInHand(InteractionHand.MAIN_HAND, w);
            AbstractArrow arrow = ((ArrowItem) a.getItem()).createArrow(level, a, p, w);
            var g = EntityType.COW.create(level, EntitySpawnReason.COMMAND);
            g.setPos(40.5, 210, 44.5);
            g.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100);
            g.setHealth(100);
            g.hurtServer(level, level.damageSources().arrow(arrow, p), (float) s[3]);
            out.append(String.format(" | %s %.2f", s[0], 100 - g.getHealth())).append(g.hasEffect(MobEffects.POISON) ? " poison" : "").append(g.hasEffect(MobEffects.SLOWNESS) ? " slow" : "").append(a.is(net.minecraft.tags.ItemTags.ARROWS) ? "" : " NOTARROW");
            arrow.discard();
            g.discard();
        }
        System.out.println(out);
        out = new StringBuilder("SMOKE spoils2 repay10 ").append(repay(10)).append(" repay60 ").append(repay(60));
        // 투구
        p.setItemSlot(EquipmentSlot.HEAD, new ItemStack(HEL_HELMET.get()));
        int wither = 0;
        for (int i = 0; i < 1000; i++) {
            var e = new MobEffectEvent.Applicable(p, new MobEffectInstance(MobEffects.WITHER, 40, 0), null);
            onApplicable(e);
            if (e.getResult() != MobEffectEvent.Applicable.Result.DO_NOT_APPLY) wither++;
        }
        p.setHealth(10);
        var dead = EntityType.HUSK.create(level, EntitySpawnReason.COMMAND);
        onDeath(new LivingDeathEvent(dead, level.damageSources().playerAttack(p)));
        out.append(" | helm wither ").append(wither).append("/1000 killheal ").append(p.getHealth() - 10).append(String.format(" vsFire %.2f magic %.2f", DamageRules.elementDefense(p, Element.FIRE), DamageRules.magicDefense(p)));
        p.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
        // 부적
        Accessories.wearForTest(p, "charm", new ItemStack(LOKI_CHARM.get()));
        dead.setPos(41.5, 210, 40.5);
        int dodged = 0, again = 0;
        for (int i = 0; i < 2000; i++) {
            if (i < 1000) TRICKED.remove(p);
            p.invulnerableTime = 0;
            var e = new LivingIncomingDamageEvent(p, new DamageContainer(level.damageSources().mobAttack(dead), 5.0f));
            onIncoming(e);
            if (e.isCanceled()) { if (i < 1000) dodged++; else again++; }
        }
        out.append(" | trick ").append(dodged).append("/1000 rest ").append(again).append("/1000");
        p.removeAllEffects();
        Accessories.wearForTest(p, "charm", ItemStack.EMPTY);
        // 목걸이·망토
        Accessories.wearForTest(p, "necklace", new ItemStack(TROLL_NECKLACE.get()));
        Accessories.wearForTest(p, "back", new ItemStack(WYVERN_CAPE.get()));
        p.setHealth(10);
        p.tickCount = NECKLACE_TICKS;
        onTick(new PlayerTickEvent.Post(p));
        out.append(String.format(" | necklace +%.0f cape fall x%.2f poison %.2f", p.getHealth() - 10, p.getAttributeValue(Attributes.FALL_DAMAGE_MULTIPLIER), DamageRules.poisonResistance(p)));
        Accessories.wearForTest(p, "necklace", ItemStack.EMPTY);
        Accessories.wearForTest(p, "back", ItemStack.EMPTY);
        onTick(new PlayerTickEvent.Post(p));
        // 나팔
        double calm = p.getAttributeValue(Attributes.ATTACK_DAMAGE);
        p.addEffect(new MobEffectInstance(RALLY, 100, 0));
        out.append(String.format(" | horn attack x%.2f", p.getAttributeValue(Attributes.ATTACK_DAMAGE) / calm));
        dead.discard();
        p.removeAllEffects();
        p.setHealth(p.getMaxHealth());
        p.setItemInHand(InteractionHand.MAIN_HAND, held);
        p.tickCount = age;
        System.out.println(out);
    }
}
