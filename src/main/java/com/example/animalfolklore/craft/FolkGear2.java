package com.example.animalfolklore.craft;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.compat.Accessories;
import com.example.animalfolklore.item.TooltipItem;
import com.example.animalfolklore.registry.ModEffects;
import com.example.animalfolklore.registry.ModItems;
import java.util.EnumMap;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwingAnimationType;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerXpEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * 쓸 곳이 없던 재료 일곱으로 만든 것 (사용자 결정 2026-12-28, 말씀이 없던 수치는 우리가 정함).
 * <ul>
 *   <li>바실리스크의 왕관 반지: 독·시듦 60% 버팀, 그 피해 -30%</li>
 *   <li>코카트리스의 볏 부적: 기절·느려짐·속박 60% 버팀, 밀치기 저항 +10%</li>
 *   <li>가루다의 금빛 날개(등): 공중에서 웅크리면 느린 낙하, 낙하 피해 -50%, 바람 속성 +10</li>
 *   <li>구미호의 여우구슬 장식(기타): 이동 속도 +3%, 근접 회피 +5% (gear/PieceBonus), 경험치 +10%</li>
 *   <li>붉은 벌레 가죽 팔찌: 근접으로 때리면 15% 독 II 3초, 10% 마비 1겹, 마비 저항 30%</li>
 *   <li>미노타우로스의 뿔 창: 공격 8 · 속도 1.1 · 사거리 +1, 때리면 15% 기절 1초</li>
 *   <li>누레온나의 젖은 비늘: 투구 물 속성 +5·숨 -30%, 상의 물속 이동 +5%·물속에서 때리면 20% 속박 2초, 두 벌이면 물 속성 +5·물속에서 공격력 +1·받는 피해 -5% (사용자 결정)</li>
 * </ul>
 */
public final class FolkGear2 {
    private static final float RESIST = 0.60f, POISON_LESS = 0.70f, FOX_DODGE = 0.05f, FOX_XP = 0.10f, STUN = 0.15f, BIND = 0.20f;
    public static final int WING_WIND = 10;
    private static final ResourceKey<DamageType> NEO_POISON = ResourceKey.create(Registries.DAMAGE_TYPE, Identifier.fromNamespaceAndPath("neoforge", "poison"));

    private FolkGear2() {}

    private static DeferredItem<TooltipItem> trinket(String name, int lines) {
        return ModItems.ITEMS.registerItem(name, p -> new TooltipItem(p, name, lines), p -> p.stacksTo(1).rarity(Rarity.RARE));
    }

    public static final DeferredItem<TooltipItem> BASILISK_RING = trinket("basilisk_crown_ring", 3), COCKATRICE_CHARM = trinket("cockatrice_comb_charm", 3),
            GARUDA_WINGS = trinket("garuda_golden_wings", 4), FOX_BEAD = trinket("gumiho_bead_charm", 4), WORM_BRACELET = trinket("worm_hide_bracelet", 4);

    private static final ToolMaterial HORN = new ToolMaterial(BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 1561, 8.0f, 3.0f, 14, TagKey.create(Registries.ITEM, AnimalFolklore.id("repairs_minotaur_horn_spear")));

    public static final DeferredItem<TooltipItem> HORN_SPEAR = ModItems.ITEMS.registerItem("minotaur_horn_spear", p -> new TooltipItem(p, "minotaur_horn_spear", 2),
            p -> p.sword(HORN, 4.0f, -2.9f).rarity(Rarity.RARE).component(DataComponents.SWING_ANIMATION, new SwingAnimation(SwingAnimationType.STAB, 11))
                    .attributes(ItemAttributeModifiers.builder()
                            .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, 7.0, Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                            .add(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, -2.9, Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                            .add(Attributes.ENTITY_INTERACTION_RANGE, new AttributeModifier(AnimalFolklore.id("spear_reach"), 1.0, Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND).build()));

    private static final ArmorMaterial NURE = nure();

    private static ArmorMaterial nure() {
        var def = new EnumMap<ArmorType, Integer>(ArmorType.class);
        def.putAll(ArmorMaterials.IRON.defense());
        def.put(ArmorType.HELMET, 3);
        def.put(ArmorType.CHESTPLATE, 6);
        return new ArmorMaterial(22, def, 12, ArmorMaterials.TURTLE_SCUTE.equipSound(), 1.0f, 0.0f, TagKey.create(Registries.ITEM, AnimalFolklore.id("repairs_nure_onna_scale_armor")),
                ResourceKey.create(EquipmentAssets.ROOT_ID, AnimalFolklore.id("nure_onna_scale")));
    }

    private static DeferredItem<TooltipItem> piece(ArmorType type) {
        String name = "nure_onna_scale_" + type.getName();
        return ModItems.ITEMS.registerItem(name, p -> new TooltipItem(p, name, 2), p -> p.humanoidArmor(NURE, type).rarity(Rarity.RARE));
    }

    public static final DeferredItem<TooltipItem> NURE_HELMET = piece(ArmorType.HELMET), NURE_CHESTPLATE = piece(ArmorType.CHESTPLATE);

    static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(BASILISK_RING, COCKATRICE_CHARM, GARUDA_WINGS, FOX_BEAD, WORM_BRACELET, HORN_SPEAR, NURE_HELMET, NURE_CHESTPLATE);
    }

    static void init() {
        NeoForge.EVENT_BUS.addListener(FolkGear2::onTick);
        NeoForge.EVENT_BUS.addListener(FolkGear2::onApplicable);
        NeoForge.EVENT_BUS.addListener(FolkGear2::onDamage);
        NeoForge.EVENT_BUS.addListener(FolkGear2::onDamaged);
        NeoForge.EVENT_BUS.addListener(FolkGear2::onXp);
    }

    private static boolean wears(LivingEntity e, String slot, DeferredItem<TooltipItem> item) {
        return e instanceof Player p && Accessories.isWearing(p, slot, item.get());
    }

    public static boolean wearsWings(LivingEntity e) {
        return wears(e, "back", GARUDA_WINGS);
    }

    /** 여우구슬의 근접 회피 (PieceBonus 의 회피에 더한다). */
    public static float dodge(Player p) {
        return wears(p, "curio", FOX_BEAD) ? FOX_DODGE : 0.0f;
    }

    static boolean shrugsParalysis(LivingEntity e) {
        return wears(e, "bracelet", WORM_BRACELET) && e.getRandom().nextFloat() < 0.30f;
    }

    private static boolean helmet(LivingEntity e) {
        return e.getItemBySlot(EquipmentSlot.HEAD).is(NURE_HELMET.get());
    }

    private static boolean chest(LivingEntity e) {
        return e.getItemBySlot(EquipmentSlot.CHEST).is(NURE_CHESTPLATE.get());
    }

    /** 젖은 비늘의 물 속성: 투구 5, 두 벌이면 5 더. */
    public static int water(LivingEntity e) {
        return !helmet(e) ? 0 : chest(e) ? 10 : 5;
    }

    private static void set(Player p, String name, Holder<Attribute> attr, double amount, Operation op) {
        var inst = p.getAttribute(attr);
        if (inst == null) return;
        Identifier id = AnimalFolklore.id("folk_gear2_" + name);
        if (amount != 0.0) inst.addOrUpdateTransientModifier(new AttributeModifier(id, amount, op));
        else inst.removeModifier(id);
    }

    static void onTick(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        if (p.level().isClientSide()) return;
        if (p.tickCount % 4 == 0 && p.isShiftKeyDown() && !p.onGround() && !p.isInWater() && !p.getAbilities().flying && !p.isFallFlying() && wearsWings(p))
            p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 10, 0, true, false, false));
        if (p.tickCount % 10 != 0) return;
        set(p, "hold", Attributes.KNOCKBACK_RESISTANCE, wears(p, "charm", COCKATRICE_CHARM) ? 0.10 : 0.0, Operation.ADD_VALUE);
        set(p, "fall", Attributes.FALL_DAMAGE_MULTIPLIER, wearsWings(p) ? -0.50 : 0.0, Operation.ADD_MULTIPLIED_BASE);
        set(p, "fox", Attributes.MOVEMENT_SPEED, wears(p, "curio", FOX_BEAD) ? 0.03 : 0.0, Operation.ADD_MULTIPLIED_TOTAL);
        boolean head = helmet(p), body = chest(p);
        set(p, "air", Attributes.OXYGEN_BONUS, head ? 1.0 / 0.7 - 1.0 : 0.0, Operation.ADD_VALUE);   // 숨이 줄 확률 1/(1+보너스) = 0.7
        set(p, "swim", NeoForgeMod.SWIM_SPEED, body ? 0.05 : 0.0, Operation.ADD_MULTIPLIED_TOTAL);
        set(p, "water_attack", Attributes.ATTACK_DAMAGE, head && body && p.isInWater() ? 1.0 : 0.0, Operation.ADD_VALUE);
    }

    private static boolean shrugs(LivingEntity e, Holder<MobEffect> effect) {
        boolean venom = effect.is(MobEffects.POISON) || effect.is(MobEffects.WITHER);
        boolean hold = effect.is(MobEffects.SLOWNESS) || effect.is(ModEffects.STUN.getKey()) || effect.is(ModEffects.BINDING.getKey());
        return (venom && wears(e, "ring", BASILISK_RING) || hold && wears(e, "charm", COCKATRICE_CHARM)) && e.getRandom().nextFloat() < RESIST;
    }

    private static void onApplicable(MobEffectEvent.Applicable event) {
        var in = event.getEffectInstance();
        if (in == null || event.getEntity().level().isClientSide() || event.getResult() == MobEffectEvent.Applicable.Result.DO_NOT_APPLY || !shrugs(event.getEntity(), in.getEffect())) return;
        event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
    }

    private static void onDamage(LivingDamageEvent.Pre event) {
        LivingEntity e = event.getEntity();
        var src = event.getSource();
        if ((src.is(NEO_POISON) || src.is(DamageTypes.WITHER)) && wears(e, "ring", BASILISK_RING)) event.setNewDamage(event.getNewDamage() * POISON_LESS);
        if (e instanceof Player && e.isInWater() && helmet(e) && chest(e) && !src.is(com.example.animalfolklore.gear.DamageRules.TRUE_DAMAGE) && !src.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) event.setNewDamage(event.getNewDamage() * 0.95f);
    }

    private static void onDamaged(LivingDamageEvent.Post event) {
        var src = event.getSource();
        LivingEntity victim = event.getEntity();
        if (event.getNewDamage() <= 0.0f || !src.is(DamageTypes.PLAYER_ATTACK) || !(src.getEntity() instanceof Player p) || src.getDirectEntity() != p || victim == p) return;
        if (wears(p, "bracelet", WORM_BRACELET) && victim.isAlive()) {
            if (p.getRandom().nextFloat() < 0.15f) victim.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 1), p);
            if (p.getRandom().nextFloat() < 0.10f) com.example.animalfolklore.effect.ParalysisEffect.addStack((ServerLevel) p.level(), victim);
        }
        if (p.getMainHandItem().is(HORN_SPEAR.get()) && p.getRandom().nextFloat() < STUN) victim.addEffect(new MobEffectInstance(ModEffects.STUN, 20, 0), p);
        if (p.isInWater() && chest(p) && p.getRandom().nextFloat() < BIND) victim.addEffect(new MobEffectInstance(ModEffects.BINDING, 40, 0), p);
    }

    /** 얻는 경험치 +10%: 1 이 안 되는 몫은 그 확률로 1 을 준다. */
    private static int more(Player p, int amount) {
        float extra = amount * FOX_XP;
        int whole = (int) extra;
        return amount + whole + (p.getRandom().nextFloat() < extra - whole ? 1 : 0);
    }

    private static void onXp(PlayerXpEvent.XpChange event) {
        Player p = event.getEntity();
        if (event.getAmount() > 0 && !p.level().isClientSide() && wears(p, "curio", FOX_BEAD)) event.setAmount(more(p, event.getAmount()));
    }

    // ------------------------------------------------------------------ 자동 시험

    private static int stuck(Player p, Holder<MobEffect> effect) {
        int n = 0;
        for (int i = 0; i < 1000; i++) {
            p.removeAllEffects();
            p.addEffect(new MobEffectInstance(effect, 40, 0));
            if (p.hasEffect(effect)) n++;
        }
        p.removeAllEffects();
        return n;
    }

    private static int stacked(ServerLevel level, Player p) {
        int n = 0;
        for (int i = 0; i < 1000; i++) {
            p.removeAllEffects();
            com.example.animalfolklore.effect.ParalysisEffect.addStack(level, p);
            if (p.hasEffect(ModEffects.PARALYSIS)) n++;
        }
        p.removeAllEffects();
        return n;
    }

    public static void selfTest(ServerLevel level) {
        var p = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
        int age = p.tickCount;
        ItemStack held = p.getMainHandItem();
        p.setPos(40.5, 210, 40.5);
        p.baseTick();
        p.tickCount = 20;
        StringBuilder out = new StringBuilder("SMOKE folkgear2");
        for (boolean on : new boolean[]{false, true}) {
            Accessories.wearForTest(p, "ring", on ? new ItemStack(BASILISK_RING.get()) : ItemStack.EMPTY);
            Accessories.wearForTest(p, "charm", on ? new ItemStack(COCKATRICE_CHARM.get()) : ItemStack.EMPTY);
            Accessories.wearForTest(p, "back", on ? new ItemStack(GARUDA_WINGS.get()) : ItemStack.EMPTY);
            Accessories.wearForTest(p, "curio", on ? new ItemStack(FOX_BEAD.get()) : ItemStack.EMPTY);
            p.setOnGround(false);
            p.setShiftKeyDown(true);
            onTick(new PlayerTickEvent.Post(p));
            boolean slow = p.hasEffect(MobEffects.SLOW_FALLING);
            p.setShiftKeyDown(false);
            out.append(on ? " | worn" : " | bare").append(" slowfall ").append(slow).append(" stuck/1000 poison ").append(stuck(p, MobEffects.POISON)).append(" wither ").append(stuck(p, MobEffects.WITHER))
                    .append(" slow ").append(stuck(p, MobEffects.SLOWNESS)).append(" stun ").append(stuck(p, ModEffects.STUN)).append(" bind ").append(stuck(p, ModEffects.BINDING));
            var w = new LivingDamageEvent.Pre(p, new DamageContainer(level.damageSources().wither(), 10.0f));
            onDamage(w);
            int xp = 0;
            for (int i = 0; i < 1000; i++) {
                var x = new PlayerXpEvent.XpChange(p, 7);
                onXp(x);
                xp += x.getAmount();
            }
            out.append(String.format(" wither10->%.1f hold %.2f fall %.2f speed %.4f dodge %.2f xp7000->%d vsWater %.3f", w.getNewDamage(), p.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE), p.getAttributeValue(Attributes.FALL_DAMAGE_MULTIPLIER),
                    p.getAttributeValue(Attributes.MOVEMENT_SPEED), dodge(p), xp, com.example.animalfolklore.gear.DamageRules.elementDefense(p, com.example.animalfolklore.gear.ElementCycle.Element.WATER)));
        }
        for (String s : new String[]{"ring", "charm", "back", "curio"}) Accessories.wearForTest(p, s, ItemStack.EMPTY);
        // 붉은 벌레 가죽 팔찌: 때리기, 버티기 (번개구슬 목걸이도 함께)
        p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        Accessories.wearForTest(p, "bracelet", new ItemStack(WORM_BRACELET.get()));
        int venom = 0, numb = 0;
        for (int i = 0; i < 1000; i++) {
            var m = EntityType.CREEPER.create(level, EntitySpawnReason.COMMAND);
            m.setPos(40.5, 210, 42.5);
            m.hurtServer(level, level.damageSources().playerAttack(p), 1.0f);
            if (m.hasEffect(MobEffects.POISON)) venom++;
            if (m.hasEffect(ModEffects.PARALYSIS)) numb++;
            m.discard();
        }
        out.append(" | worm poison ").append(venom).append(" paralysis ").append(numb).append("/1000 stack taken bracelet ").append(stacked(level, p));
        Accessories.wearForTest(p, "bracelet", ItemStack.EMPTY);
        out.append(" none ").append(stacked(level, p));
        Accessories.wearForTest(p, "necklace", new ItemStack(SkyRegistry.THUNDER_ORB_NECKLACE.get()));
        out.append(" necklace ").append(stacked(level, p));
        Accessories.wearForTest(p, "necklace", ItemStack.EMPTY);
        // 창
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(HORN_SPEAR.get()));
        int stunned = 0;
        for (int i = 0; i < 1000; i++) {
            var m = EntityType.IRON_GOLEM.create(level, EntitySpawnReason.COMMAND);
            m.setPos(40.5, 210, 42.5);
            m.hurtServer(level, level.damageSources().playerAttack(p), 1.0f);
            if (m.hasEffect(ModEffects.STUN)) stunned++;
            m.discard();
        }
        out.append(" | spear stun ").append(stunned).append("/1000 ");
        HORN_SPEAR.get().getDefaultInstance().get(DataComponents.ATTRIBUTE_MODIFIERS).modifiers().forEach(m -> out.append(m.attribute().getRegisteredName()).append('=').append(m.modifier().amount()).append(' '));
        // 젖은 비늘: 마른 곳과 물속
        p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        p.setItemSlot(EquipmentSlot.HEAD, new ItemStack(NURE_HELMET.get()));
        p.setItemSlot(EquipmentSlot.CHEST, new ItemStack(NURE_CHESTPLATE.get()));
        var pos = net.minecraft.core.BlockPos.containing(40.5, 210, 40.5);
        var was = level.getBlockState(pos);
        var above = level.getBlockState(pos.above());
        for (boolean wet : new boolean[]{false, true}) {
            level.setBlockAndUpdate(pos, wet ? net.minecraft.world.level.block.Blocks.WATER.defaultBlockState() : was);
            level.setBlockAndUpdate(pos.above(), wet ? net.minecraft.world.level.block.Blocks.WATER.defaultBlockState() : above);
            p.baseTick();
            p.tickCount = 20;
            onTick(new PlayerTickEvent.Post(p));
            int bound = 0;
            for (int i = 0; i < 1000; i++) {
                var m = EntityType.IRON_GOLEM.create(level, EntitySpawnReason.COMMAND);
                m.setPos(40.5, 210, 42.5);
                m.hurtServer(level, level.damageSources().playerAttack(p), 1.0f);
                if (m.hasEffect(ModEffects.BINDING)) bound++;
                m.discard();
            }
            var hit = new LivingDamageEvent.Pre(p, new DamageContainer(level.damageSources().generic(), 10.0f));
            onDamage(hit);
            out.append(String.format(" | nure %s vsFire %.3f air %.3f swim %.2f attack %.0f bind %d/1000 taken %.1f", wet ? "wet" : "dry", com.example.animalfolklore.gear.DamageRules.elementDefense(p, com.example.animalfolklore.gear.ElementCycle.Element.FIRE), p.getAttributeValue(Attributes.OXYGEN_BONUS), p.getAttributeValue(NeoForgeMod.SWIM_SPEED),
                    p.getAttributeValue(Attributes.ATTACK_DAMAGE), bound, hit.getNewDamage()));
        }
        level.setBlockAndUpdate(pos, was);
        level.setBlockAndUpdate(pos.above(), above);
        p.baseTick();
        p.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
        p.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
        onTick(new PlayerTickEvent.Post(p));
        p.removeAllEffects();
        p.setItemInHand(InteractionHand.MAIN_HAND, held);
        p.tickCount = age;
        System.out.println(out);
    }
}
