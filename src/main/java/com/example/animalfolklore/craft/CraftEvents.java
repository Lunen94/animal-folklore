package com.example.animalfolklore.craft;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.compat.Accessories;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** {@link CraftRegistry} 장비의 효과. */
public final class CraftEvents {
    private static final Identifier MAMMOTH_ARMOR = AnimalFolklore.id("mammoth_bone_armor"), MAMMOTH_TOUGH = AnimalFolklore.id("mammoth_bone_toughness"),
            COAT_ARMOR = AnimalFolklore.id("fur_coat_armor"), COAT_TOUGH = AnimalFolklore.id("fur_coat_toughness");

    private CraftEvents() {}

    public static boolean wearsCoat(LivingEntity e) {
        return e instanceof Player p && Accessories.isWearing(p, "body", CraftRegistry.FUR_COAT.get());
    }

    public static boolean wearsMammoth(LivingEntity e) {
        return e instanceof Player p && Accessories.isWearing(p, "body", CraftRegistry.MAMMOTH_BONE_ARMOR.get());
    }

    /** 냉기 피해를 줄이는 비율 (0..1): 털옷 30%, 매머드 뼈 갑옷 60%, 얼어붙은 오리할콘 방어구 부위마다 15%, 냉기 저항 단계마다 10%. 더해서 최대 100%. */
    public static float coldReduction(LivingEntity e) {
        float r = 0.0f;
        if (wearsCoat(e)) r += 0.30f;
        if (wearsMammoth(e)) r += 0.60f;
        if (GuardianLineEvents.wearsCape(e)) r += 0.60f;   // 검은 물결비단 망토
        r += com.example.animalfolklore.gear.MythicEvents.COLD_RESIST * com.example.animalfolklore.gear.MythicEvents.pieces(e);
        MobEffectInstance cold = e.getEffect(CraftRegistry.COLD_RESISTANCE);
        if (cold != null) r += 0.10f * (cold.getAmplifier() + 1);
        return Math.min(1.0f, r);
    }

    /** 검붉은 흰 털옷: 출혈이 걸리려 할 때 30% 확률로 버틴다 ({@link com.example.animalfolklore.effect.BleedingEffect#apply}). */
    public static boolean resistsBleeding(LivingEntity e) {
        return wearsCoat(e) && e.getRandom().nextFloat() < 0.30f;
    }

    private static void set(Player p, Holder<Attribute> attr, Identifier id, double amount, boolean on) {
        AttributeInstance inst = p.getAttribute(attr);
        if (inst == null) return;
        if (on) inst.addOrUpdateTransientModifier(new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_VALUE));
        else inst.removeModifier(id);
    }

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        if (p.level().isClientSide() || p.tickCount % 10 != 0) return;
        boolean mammoth = wearsMammoth(p);
        set(p, Attributes.ARMOR, MAMMOTH_ARMOR, 2.0, mammoth);
        set(p, Attributes.ARMOR_TOUGHNESS, MAMMOTH_TOUGH, 1.0, mammoth);
        boolean coat = wearsCoat(p);
        set(p, Attributes.ARMOR, COAT_ARMOR, 1.0, coat);
        set(p, Attributes.ARMOR_TOUGHNESS, COAT_TOUGH, 1.0, coat);
    }

    public static void onDamage(LivingDamageEvent.Pre event) {
        if (!event.getSource().is(DamageTypeTags.IS_FREEZING)) return;
        float r = coldReduction(event.getEntity());
        if (r > 0.0f) event.setNewDamage(event.getNewDamage() * (1.0f - r));
    }

    /** 트롤의 엄니검: 직접 때려 피해를 주면 15% 확률로 재생 I 5초. */
    public static void onDamaged(LivingDamageEvent.Post event) {
        DamageSource src = event.getSource();
        if (event.getNewDamage() <= 0.0f || !(src.getEntity() instanceof Player p) || src.getDirectEntity() != p) return;
        if (!p.getMainHandItem().is(CraftRegistry.TROLL_TUSK_SWORD.get()) || p.getRandom().nextFloat() >= 0.15f) return;
        p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0));
    }

    /**
     * 비늘 방패: 막으면 가시 I(15% 확률로 1~4 피해), 상대에게 약화 I 10초.
     * 거대 독 비늘 방패: 가시 II(30%), 상대에게 독 II · 약화 I · 방어 강도 감소 II 5초.
     */
    public static void onShieldBlock(LivingShieldBlockEvent event) {
        if (!event.getBlocked()) return;
        LivingEntity defender = event.getEntity();
        if (!(defender.level() instanceof ServerLevel level)) return;
        ItemStack shield = defender.getUseItem();
        boolean scale = shield.is(CraftRegistry.SCALE_SHIELD.get()), venom = shield.is(CraftRegistry.VENOM_SCALE_SHIELD.get());
        if (!scale && !venom) return;
        DamageSource src = event.getDamageSource();
        if (!(src.getEntity() instanceof LivingEntity attacker) || attacker == defender) return;
        if (venom) {
            attacker.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1), defender);
            attacker.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0), defender);
            attacker.addEffect(new MobEffectInstance(CraftRegistry.TOUGHNESS_DOWN, 100, 1), defender);
        } else {
            attacker.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 0), defender);
        }
        // 가시: 맞붙어 때린 상대에게만 (화살 등 멀리서 쏜 것은 반사하지 않는다)
        int thorns = venom ? 2 : 1;
        if (src.getDirectEntity() == attacker && defender.getRandom().nextFloat() < 0.15f * thorns) {
            attacker.hurtServer(level, defender.damageSources().thorns(defender), 1 + defender.getRandom().nextInt(4));
        }
    }
}
