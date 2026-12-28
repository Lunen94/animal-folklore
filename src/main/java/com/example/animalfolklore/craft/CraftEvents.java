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
        if (CommonGear.wearsHorns(e)) r += CommonGear.HELMET_COLD;   // 웬디고의 뿔투구
        if (com.example.animalfolklore.gear.PieceBonus.tortoiseHelmet(e)) r += 0.30f;   // 현무 투구
        if (FolkTrinkets.wearsChain(e)) r += 0.20f;   // 크람푸스의 사슬 팔찌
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

    /** 친수성이 함께 있을 때 땅 위보다 더 빨라지는 배율. */
    private static final float GLOVE_AFFINITY = 1.5f;

    /** 모켈레음벰베 가죽 장갑: 물속에서도 땅 위와 같은 속도로 캔다(친수성이 있으면 1.5배). 발이 닿지 않아 느려지는 것(1/5)도 물속에서는 없앤다. */
    public static void onBreakSpeed(net.neoforged.neoforge.event.entity.player.PlayerEvent.BreakSpeed event) {
        Player p = event.getEntity();
        if (!p.isEyeInFluid(net.minecraft.tags.FluidTags.WATER) || !Accessories.isWearing(p, "hands", CraftRegistry.MOKELE_GLOVES.get())) return;
        float water = (float) p.getAttributeValue(Attributes.SUBMERGED_MINING_SPEED);   // 맨몸 0.2, 친수성 1.0
        if (water <= 0.0f) return;
        float factor = water < 0.99f ? 1.0f / water : GLOVE_AFFINITY;
        if (!p.onGround()) factor *= 5.0f;
        event.setNewSpeed(event.getNewSpeed() * factor);
    }

    /** 자동 시험: 물속에서 돌을 캐는 속도 (맨손·장갑·친수성·둘 다, 떠 있을 때와 디뎠을 때). */
    public static void gloveTest(ServerLevel level) {
        var p = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
        var at = new net.minecraft.core.BlockPos(40, 210, 40);
        var stone = net.minecraft.world.level.block.Blocks.STONE.defaultBlockState();
        p.setPos(40.5, 210, 40.5);
        p.getInventory().clearContent();
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(net.minecraft.world.item.Items.DIAMOND_PICKAXE));
        StringBuilder out = new StringBuilder("SMOKE gloves");
        var affinity = p.getAttribute(Attributes.SUBMERGED_MINING_SPEED);
        for (boolean wet : new boolean[]{false, true}) {
            for (int y = 0; y < 3; y++) level.setBlockAndUpdate(at.above(y), (wet ? net.minecraft.world.level.block.Blocks.WATER : net.minecraft.world.level.block.Blocks.AIR).defaultBlockState());
            p.baseTick();
            for (int kit = 0; kit < 4; kit++) {
                Accessories.wearForTest(p, "hands", kit % 2 == 1 ? new ItemStack(CraftRegistry.MOKELE_GLOVES.get()) : ItemStack.EMPTY);
                if (wet && kit < 2) out.append(" worn ").append(Accessories.isWearing(p, "hands", CraftRegistry.MOKELE_GLOVES.get())).append(" eyes ").append(p.isEyeInFluid(net.minecraft.tags.FluidTags.WATER));
                affinity.removeModifier(MAMMOTH_ARMOR);
                if (kit > 1) affinity.addOrUpdateTransientModifier(new AttributeModifier(MAMMOTH_ARMOR, 4.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
                for (boolean ground : new boolean[]{true, false}) {
                    p.setOnGround(ground);
                    out.append(String.format(" %s%s%s%s=%.2f", wet ? "wet" : "dry", kit % 2 == 1 ? "+glove" : "", kit > 1 ? "+affinity" : "", ground ? "" : "+float", p.getDestroySpeed(stone, at)));
                }
            }
        }
        affinity.removeModifier(MAMMOTH_ARMOR);
        Accessories.wearForTest(p, "hands", ItemStack.EMPTY);
        p.getInventory().clearContent();
        for (int y = 0; y < 3; y++) level.setBlockAndUpdate(at.above(y), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
        System.out.println(out);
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
        boolean post = shield.is(CommonGear.JANGSEUNG_SHIELD.get());
        if (!scale && !venom && !post) return;
        DamageSource src = event.getDamageSource();
        if (!(src.getEntity() instanceof LivingEntity attacker) || attacker == defender) return;
        if (post) {   // 장승 방패: 상대에게 느려짐 3초
            attacker.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 0), defender);
            return;
        }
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
