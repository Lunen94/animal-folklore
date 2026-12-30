package com.example.animalfolklore.gear;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.item.TooltipItem;
import com.example.animalfolklore.registry.ModEffects;
import com.example.animalfolklore.registry.ModItems;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * 네더라이트 강화 장비 (사용자 결정 2026-12-23): 요르문간드의 맹독갑옷 네 벌과 레바테인.
 * 독 저항 20·50·30·15% 와 물 속성치·마법 방어는 {@link DamageRules} 의 표에 있다.
 */
public final class JormGear {
    private JormGear() {}

    private static TagKey<Item> tag(String name) {
        return TagKey.create(Registries.ITEM, AnimalFolklore.id(name));
    }

    /** 네더라이트 파편 1 + 요르문간드의 비늘 4. */
    public static final DeferredItem<TooltipItem> VENOM_SCALE = ModItems.ITEMS.registerItem("jormungandr_venom_scale",
            p -> new TooltipItem(p, "jormungandr_venom_scale", 1), p -> p.rarity(Rarity.EPIC).fireResistant());
    /** 네더라이트 파편 1 + 수르트의 불꽃 검 조각 4. */
    public static final DeferredItem<TooltipItem> SURTR_EMBER = ModItems.ITEMS.registerItem("surtr_ember",
            p -> new TooltipItem(p, "surtr_ember", 1), p -> p.rarity(Rarity.EPIC).fireResistant());

    private static final ArmorMaterial MATERIAL = material();

    /** 방어 24 · 강도 14 · 밀치기 저항 40% · 내구 배수 48 (중간보스 단계). */
    private static ArmorMaterial material() {
        Map<ArmorType, Integer> d = new EnumMap<>(ArmorType.class);
        d.put(ArmorType.HELMET, 4);
        d.put(ArmorType.CHESTPLATE, 9);
        d.put(ArmorType.LEGGINGS, 7);
        d.put(ArmorType.BOOTS, 4);
        d.put(ArmorType.BODY, 12);
        return new ArmorMaterial(48, d, 15, SoundEvents.ARMOR_EQUIP_NETHERITE, 3.5f, 0.1f, tag("repairs_jormungandr_armor"),
                ResourceKey.create(EquipmentAssets.ROOT_ID, AnimalFolklore.id("jormungandr")));   // 자산 파일 없음: 입체 모델만 그린다
    }

    private static DeferredItem<TooltipItem> piece(ArmorType type) {
        String name = "jormungandr_" + type.getName();
        return ModItems.ITEMS.registerItem(name, p -> new TooltipItem(p, name, 2), p -> p.humanoidArmor(MATERIAL, type).rarity(Rarity.EPIC).fireResistant());
    }

    public static final DeferredItem<TooltipItem> HELMET = piece(ArmorType.HELMET), CHESTPLATE = piece(ArmorType.CHESTPLATE),
            LEGGINGS = piece(ArmorType.LEGGINGS), BOOTS = piece(ArmorType.BOOTS);

    public static final DeferredHolder<MobEffect, LaevateinnBlazeEffect> LAEVATEINN_BLAZE = ModEffects.EFFECTS.register("laevateinn_blaze", LaevateinnBlazeEffect::new);
    public static final ToolMaterial SURTR_TOOL = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 2640, 9.0f, 4.0f, 15, tag("repairs_laevateinn"));
    /** 레바테인: 물리 10 + 불 4, 공격 속도 1.6. 중간보스 단계라 사방신 검보다 조금 약하다. */
    public static final DeferredItem<LaevateinnItem> LAEVATEINN = ModItems.ITEMS.registerItem("laevateinn", LaevateinnItem::new,
            p -> p.sword(SURTR_TOOL, 5.0f, -2.4f).fireResistant().rarity(Rarity.EPIC));

    private static final ResourceKey<DamageType> LAEVATEINN_FIRE = ResourceKey.create(Registries.DAMAGE_TYPE, AnimalFolklore.id("laevateinn_fire"));
    private static final float FIRE = 4.0f, BLAZE_FIRE = 5.0f, VENOM_CHANCE = 0.3f, WITHER_RESIST = 0.5f;
    /** 바닐라가 용암에서 한 틱에 미는 힘(0.02)과 같다: 합쳐서 두 배. */
    private static final float LAVA_PUSH = 0.02f;
    private static final int VENOM_TICKS = 200;
    /** 이번에 휘두른 힘이 얼마나 찼는지. */
    private static final Map<UUID, Float> CHARGE = new HashMap<>();

    static boolean wears(LivingEntity e, EquipmentSlot slot, DeferredItem<TooltipItem> item) {
        return e.getItemBySlot(slot).is(item.get());
    }

    static boolean full(LivingEntity e) {
        return wears(e, EquipmentSlot.HEAD, HELMET) && wears(e, EquipmentSlot.CHEST, CHESTPLATE) && wears(e, EquipmentSlot.LEGS, LEGGINGS) && wears(e, EquipmentSlot.FEET, BOOTS);
    }

    /** 신발: 용암 속에서 두 배로 빨리 움직인다. 움직임은 클라이언트가 정하므로 양쪽에서 똑같이 한다. */
    public static void onPreTick(PlayerTickEvent.Pre event) {
        Player p = event.getEntity();
        if (p.isSpectator() || p.isPassenger() || p.getAbilities().flying || !p.isInLava() || !wears(p, EquipmentSlot.FEET, BOOTS)) return;
        p.moveRelative(LAVA_PUSH, new Vec3(p.xxa, 0.0, p.zza));
    }

    /** 각반: 이동 속도 +12%. */
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        if (p.tickCount % 10 != 0 || !(p.level() instanceof ServerLevel)) return;
        SetBonus.set(p, "jorm_legs", net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED, wears(p, EquipmentSlot.LEGS, LEGGINGS) ? 0.12 : 0.0, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    /** 투구: 시듦을 50%로 버틴다. */
    public static void onEffect(MobEffectEvent.Applicable event) {
        MobEffectInstance in = event.getEffectInstance();
        if (in == null || event.getEntity().level().isClientSide()) return;
        if (in.getEffect().is(MobEffects.WITHER) && wears(event.getEntity(), EquipmentSlot.HEAD, HELMET) && event.getEntity().getRandom().nextFloat() < WITHER_RESIST) event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
    }

    /** 네 벌: 용암과 그 불에 다치지 않는다. */
    public static void onIncoming(LivingIncomingDamageEvent event) {
        DamageSource s = event.getSource();
        if ((s.is(DamageTypes.LAVA) || s.is(DamageTypes.ON_FIRE) || s.is(DamageTypes.HOT_FLOOR)) && full(event.getEntity())) event.setCanceled(true);
    }

    public static void onAttack(AttackEntityEvent event) {
        Player p = event.getEntity();
        if (!p.level().isClientSide() && p.getMainHandItem().is(LAEVATEINN.get())) CHARGE.put(p.getUUID(), p.getAttackStrengthScale(0.5f));
    }

    public static void onDamaged(LivingDamageEvent.Post event) {
        LivingEntity victim = event.getEntity();
        DamageSource src = event.getSource();
        if (event.getNewDamage() <= 0.0f || !(victim.level() instanceof ServerLevel level) || !(src.getEntity() instanceof LivingEntity by) || by == victim) return;
        // 갑옷: 공격받으면 30% 확률로 상대에게 독 II 10초
        if (victim.isAlive() && wears(victim, EquipmentSlot.CHEST, CHESTPLATE) && victim.getRandom().nextFloat() < VENOM_CHANCE) {
            by.addEffect(new MobEffectInstance(MobEffects.POISON, VENOM_TICKS, 1), victim);
        }
        // 레바테인: 직접 때렸을 때
        if (src.getDirectEntity() != by || !by.getMainHandItem().is(LAEVATEINN.get()) || !(src.is(DamageTypes.PLAYER_ATTACK) || src.is(DamageTypes.MOB_ATTACK) || src.is(DamageTypes.MOB_ATTACK_NO_AGGRO))) return;
        Float c = CHARGE.remove(by.getUUID());
        float charge = c == null ? 1.0f : c;
        victim.igniteForSeconds(2.0f);
        victim.hurtServer(level, DamageRules.source(level, LAEVATEINN_FIRE, by, by), (FIRE + (by.hasEffect(LAEVATEINN_BLAZE) ? BLAZE_FIRE : 0.0f)) * charge);
        level.sendParticles(ParticleTypes.FLAME, victim.getX(), victim.getY(0.6), victim.getZ(), 10, 0.3, 0.3, 0.3, 0.03);
    }

    /** 자동 시험: 시듦 저항, 맞았을 때 독, 각반 속도, 용암 속 신발. */
    public static void selfTest(ServerLevel level) {
        Player p = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
        int age = p.tickCount;
        p.setPos(40.5, 210, 40.5);
        SetBonus.dress(p, null);
        p.tickCount = 10;
        onPlayerTick(new PlayerTickEvent.Post(p));
        double walk = p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
        SetBonus.dress(p, "jormungandr");
        onPlayerTick(new PlayerTickEvent.Post(p));
        double fast = p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
        var husk = net.minecraft.world.entity.EntityType.PIGLIN_BRUTE.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        husk.setPos(41.5, 210, 40.5);
        int withered = 0, venom = 0;
        for (int i = 0; i < 1000; i++) {
            var e = new MobEffectEvent.Applicable(p, new MobEffectInstance(MobEffects.WITHER, 40, 0), null);
            onEffect(e);
            if (e.getResult() != MobEffectEvent.Applicable.Result.DO_NOT_APPLY) withered++;
            husk.removeAllEffects();
            onDamaged(new LivingDamageEvent.Post(p, new net.neoforged.neoforge.common.damagesource.DamageContainer(level.damageSources().mobAttack(husk), 5.0f)));
            if (husk.hasEffect(MobEffects.POISON)) venom++;
        }
        net.minecraft.core.BlockPos at = new net.minecraft.core.BlockPos(40, 160, 40);
        var was = level.getBlockState(at);
        level.setBlock(at, net.minecraft.world.level.block.Blocks.LAVA.defaultBlockState(), 2 | 16);
        p.setPos(40.5, 160.2, 40.5);
        p.baseTick();
        p.setDeltaMovement(Vec3.ZERO);
        p.zza = 1.0f;
        onPreTick(new PlayerTickEvent.Pre(p));
        double push = p.getDeltaMovement().horizontalDistance();
        boolean lava = p.isInLava();
        p.zza = 0.0f;
        p.setDeltaMovement(Vec3.ZERO);
        level.setBlock(at, was, 2 | 16);
        p.setPos(40.5, 210, 40.5);
        p.baseTick();
        p.clearFire();
        p.setHealth(p.getMaxHealth());
        SetBonus.dress(p, null);
        onPlayerTick(new PlayerTickEvent.Post(p));
        p.tickCount = age;
        System.out.println(String.format("SMOKE jorm wither %d/1000 venom %d/1000 speed x%.2f lava %s push %.3f", withered, venom, fast / walk, lava, push));
    }

    public static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(VENOM_SCALE, SURTR_EMBER, HELMET, CHESTPLATE, LEGGINGS, BOOTS, LAEVATEINN);
    }

    public static void init() {
        NeoForge.EVENT_BUS.addListener(JormGear::onPreTick);
        NeoForge.EVENT_BUS.addListener(JormGear::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(JormGear::onEffect);
        NeoForge.EVENT_BUS.addListener(JormGear::onIncoming);
        NeoForge.EVENT_BUS.addListener(JormGear::onAttack);
        NeoForge.EVENT_BUS.addListener(JormGear::onDamaged);
    }
}
