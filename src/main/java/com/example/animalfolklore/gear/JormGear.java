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
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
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
    /** 레바테인: 물리 10 + 불(마법) 2, 공격 속도 1.6. 중간보스 단계라 사방신 검보다 조금 약하다. */
    public static final DeferredItem<LaevateinnItem> LAEVATEINN = ModItems.ITEMS.registerItem("laevateinn", LaevateinnItem::new,
            p -> p.sword(SURTR_TOOL, 5.0f, -2.4f).fireResistant().rarity(Rarity.EPIC));

    private static final ResourceKey<DamageType> LAEVATEINN_FIRE = ResourceKey.create(Registries.DAMAGE_TYPE, AnimalFolklore.id("laevateinn_fire"));
    private static final float FIRE = 2.0f, BLAZE_FIRE = 5.0f, VENOM_CHANCE = 0.8f;
    private static final int VENOM_TICKS = 200;
    /** 이번에 휘두른 힘이 얼마나 찼는지. */
    private static final Map<UUID, Float> CHARGE = new HashMap<>();

    static boolean wears(LivingEntity e, EquipmentSlot slot, DeferredItem<TooltipItem> item) {
        return e.getItemBySlot(slot).is(item.get());
    }

    static boolean full(LivingEntity e) {
        return wears(e, EquipmentSlot.HEAD, HELMET) && wears(e, EquipmentSlot.CHEST, CHESTPLATE) && wears(e, EquipmentSlot.LEGS, LEGGINGS) && wears(e, EquipmentSlot.FEET, BOOTS);
    }

    /** 신발: 용암 위를 걷는다 (웅크리면 가라앉는다). 움직임은 클라이언트가 정하므로 양쪽에서 똑같이 한다. */
    public static void onPreTick(PlayerTickEvent.Pre event) {
        Player p = event.getEntity();
        if (p.isSpectator() || p.isPassenger() || p.isShiftKeyDown() || p.getAbilities().flying || !wears(p, EquipmentSlot.FEET, BOOTS)) return;
        Vec3 v = p.getDeltaMovement();
        if (v.y > 0.05) return;
        BlockPos feet = BlockPos.containing(p.getX(), p.getY() + 0.01, p.getZ());
        if (p.level().getFluidState(feet).is(FluidTags.LAVA)) {   // 잠겨 있으면 떠오른다
            p.setDeltaMovement(v.x, 0.2, v.z);
            p.resetFallDistance();
            return;
        }
        double top = Math.floor(p.getY() - 0.05) + 1.0;
        BlockPos under = BlockPos.containing(p.getX(), p.getY() - 0.05, p.getZ());
        if (!p.level().getFluidState(under).is(FluidTags.LAVA) || p.getY() - top > 0.05) return;
        p.setPos(p.getX(), top, p.getZ());
        p.setDeltaMovement(v.x, 0.0, v.z);
        p.setOnGround(true);
        p.resetFallDistance();
        if (p.level() instanceof ServerLevel level && p.tickCount % 5 == 0 && v.x * v.x + v.z * v.z > 0.001) {
            level.sendParticles(ParticleTypes.LAVA, p.getX(), p.getY() + 0.1, p.getZ(), 1, 0.2, 0.0, 0.2, 0.0);
        }
    }

    /** 각반: 신속 I. */
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        if (p.level().isClientSide() || p.tickCount % 20 != 0 || !wears(p, EquipmentSlot.LEGS, LEGGINGS)) return;
        p.addEffect(new MobEffectInstance(MobEffects.SPEED, 60, 0, true, false, true));
    }

    /** 투구: 시듦에 걸리지 않는다. */
    public static void onEffect(MobEffectEvent.Applicable event) {
        MobEffectInstance in = event.getEffectInstance();
        if (in == null || event.getEntity().level().isClientSide()) return;
        if (in.getEffect().is(MobEffects.WITHER) && wears(event.getEntity(), EquipmentSlot.HEAD, HELMET)) event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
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
        // 갑옷: 공격받으면 80% 확률로 상대에게 독 II 10초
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
