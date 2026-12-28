package com.example.animalfolklore.craft;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.compat.Accessories;
import com.example.animalfolklore.gear.DamageRules;
import com.example.animalfolklore.gear.ElementCycle.Element;
import com.example.animalfolklore.registry.ModEffects;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 쓸 곳이 없던 재료로 만든 장신구 셋 (사용자 결정 2026-12-28).
 * <ul>
 *   <li>크람푸스의 사슬 팔찌: 근접으로 때리면 20% 속박 1.5초, 추운 지역에서 공격 속도 +8%, 받는 냉기 피해 -20% ({@link CraftEvents#coldReduction})</li>
 *   <li>지옥 파수꾼의 허리띠: 방어 +1, 밀치기 저항 +20%, 불 속성 +10, 주는 불 피해 +5% ({@link DamageRules})</li>
 *   <li>푸카의 말발굽 박차: 타고 있는 동물의 이동 속도 +15%, 5초마다 체력 1, 낙하 피해 -30%</li>
 * </ul>
 */
public final class FolkTrinkets {
    public static final int BELT_FIRE = 10;
    public static final float BELT_POWER = 0.05f;
    private static final float BIND_CHANCE = 0.20f;
    private static final int BIND_TICKS = 30;
    private static final Identifier CHAIN_SPEED = AnimalFolklore.id("krampus_chain_speed"), BELT_ARMOR = AnimalFolklore.id("hell_warden_belt_armor"),
            BELT_HOLD = AnimalFolklore.id("hell_warden_belt_hold"), SPUR = AnimalFolklore.id("pooka_hoof_spurs");
    private static final TagKey<Biome> SNOWY = TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("c", "is_snowy")),
            ICY = TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("c", "is_icy"));
    /** 지금 박차가 듣고 있는 탈것 (내리거나 박차를 빼면 되돌린다). */
    private static final Map<Player, LivingEntity> MOUNTS = new WeakHashMap<>();

    private FolkTrinkets() {}

    private static boolean wears(LivingEntity e, String slot, Item item) {
        return e instanceof Player p && Accessories.isWearing(p, slot, item);
    }

    public static boolean wearsChain(LivingEntity e) {
        return wears(e, "bracelet", CraftRegistry.KRAMPUS_BRACELET.get());
    }

    public static boolean wearsBelt(LivingEntity e) {
        return wears(e, "belt", CraftRegistry.HELL_WARDEN_BELT.get());
    }

    /** 추운 지역: 눈 덮인 바이옴, 빙하(언 바다·언 강·역고드름)이거나 눈이 내릴 만큼 추운 곳(높은 산 위 포함). */
    public static boolean cold(Level level, BlockPos pos) {
        Holder<Biome> b = level.getBiome(pos);
        return b.is(SNOWY) || b.is(ICY) || b.is(Biomes.FROZEN_OCEAN) || b.is(Biomes.DEEP_FROZEN_OCEAN) || b.is(Biomes.FROZEN_RIVER) || b.is(Biomes.ICE_SPIKES) || level.dimension() == Level.OVERWORLD && b.value().coldEnoughToSnow(pos, level.getSeaLevel());
    }

    private static void set(LivingEntity e, Holder<Attribute> attr, Identifier id, double amount, Operation op, boolean on) {
        AttributeInstance inst = e.getAttribute(attr);
        if (inst == null) return;
        if (on) inst.addOrUpdateTransientModifier(new AttributeModifier(id, amount, op));
        else inst.removeModifier(id);
    }

    private static void spur(LivingEntity mount, boolean on) {
        set(mount, Attributes.MOVEMENT_SPEED, SPUR, 0.15, Operation.ADD_MULTIPLIED_TOTAL, on);
        set(mount, Attributes.FLYING_SPEED, SPUR, 0.15, Operation.ADD_MULTIPLIED_TOTAL, on);   // 불사조·청룡처럼 나는 탈것
        set(mount, Attributes.FALL_DAMAGE_MULTIPLIER, SPUR, -0.3, Operation.ADD_MULTIPLIED_BASE, on);
    }

    public static void onTick(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        if (p.level().isClientSide() || p.tickCount % 10 != 0) return;
        set(p, Attributes.ATTACK_SPEED, CHAIN_SPEED, 0.08, Operation.ADD_MULTIPLIED_TOTAL, wearsChain(p) && cold(p.level(), p.blockPosition()));
        boolean belt = wearsBelt(p);
        set(p, Attributes.ARMOR, BELT_ARMOR, 1.0, Operation.ADD_VALUE, belt);
        set(p, Attributes.KNOCKBACK_RESISTANCE, BELT_HOLD, 0.2, Operation.ADD_VALUE, belt);
        LivingEntity mount = p.getVehicle() instanceof LivingEntity v && !(v instanceof Player) && v.isAlive()
                && wears(p, "feet", CraftRegistry.POOKA_SPURS.get()) ? v : null;
        ride(p, mount);
        if (mount != null && p.tickCount % 100 == 0 && mount.getHealth() < mount.getMaxHealth()) mount.heal(1.0f);
    }

    private static void ride(Player p, LivingEntity mount) {
        LivingEntity last = mount == null ? MOUNTS.remove(p) : MOUNTS.put(p, mount);
        if (last != null && last != mount) spur(last, false);
        if (mount != null) spur(mount, true);
    }

    public static void onDamaged(LivingDamageEvent.Post event) {
        var src = event.getSource();
        if (event.getNewDamage() <= 0.0f || !src.is(DamageTypes.PLAYER_ATTACK) || !(src.getEntity() instanceof Player p) || src.getDirectEntity() != p
                || event.getEntity() == p || !wearsChain(p) || p.getRandom().nextFloat() >= BIND_CHANCE) return;
        event.getEntity().addEffect(new MobEffectInstance(ModEffects.BINDING, BIND_TICKS, 0), p);
    }

    /** 자동 시험. */
    public static void selfTest(ServerLevel level) {
        var p = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
        int age = p.tickCount;
        ItemStack held = p.getMainHandItem();
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        p.setPos(40.5, 210, 40.5);
        StringBuilder out = new StringBuilder("SMOKE trinkets");
        for (boolean on : new boolean[]{false, true}) {
            Accessories.wearForTest(p, "bracelet", on ? new ItemStack(CraftRegistry.KRAMPUS_BRACELET.get()) : ItemStack.EMPTY);
            Accessories.wearForTest(p, "belt", on ? new ItemStack(CraftRegistry.HELL_WARDEN_BELT.get()) : ItemStack.EMPTY);
            p.tickCount = 10;
            onTick(new PlayerTickEvent.Post(p));
            int bound = 0;
            for (int i = 0; i < 1000; i++) {
                var g = net.minecraft.world.entity.EntityType.IRON_GOLEM.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
                g.setPos(40.5, 210, 42.5);
                g.hurtServer(level, level.damageSources().playerAttack(p), 1.0f);
                if (g.hasEffect(ModEffects.BINDING)) bound++;
                g.discard();
            }
            out.append(String.format(" | %s bind %d/1000 cold %.2f armor %.0f hold %.1f vsMetal %.2f vsFire %.3f fire+%.2f", on ? "worn" : "bare", bound, CraftEvents.coldReduction(p),
                    p.getAttributeValue(Attributes.ARMOR), p.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE), DamageRules.elementDefense(p, Element.METAL),
                    DamageRules.elementDefense(p, Element.FIRE), DamageRules.accessoryPower(p, Element.FIRE)));
        }
        // 추운 지역: 가까운 눈 바이옴을 찾아 공격 속도를 잰다
        var snow = level.findClosestBiome3d(b -> b.is(SNOWY), new BlockPos(0, 80, 0), 6400, 64, 64);
        var ice = level.findClosestBiome3d(b -> b.is(Biomes.DEEP_FROZEN_OCEAN) || b.is(Biomes.FROZEN_OCEAN), new BlockPos(0, 62, 0), 6400, 64, 64);
        var warm = level.findClosestBiome3d(b -> b.is(Biomes.PLAINS) || b.is(Biomes.FOREST), new BlockPos(0, 70, 0), 6400, 64, 64);
        for (BlockPos at : new BlockPos[]{warm == null ? null : warm.getFirst(), snow == null ? null : snow.getFirst(), ice == null ? null : ice.getFirst()}) {
            if (at == null) continue;
            p.setPos(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
            onTick(new PlayerTickEvent.Post(p));
            out.append(" | ").append(level.getBiome(at).getRegisteredName()).append(" cold=").append(cold(level, at)).append(String.format(" swing %.2f", p.getAttributeValue(Attributes.ATTACK_SPEED)));
        }
        var horse = net.minecraft.world.entity.EntityType.HORSE.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        double before = horse.getAttributeValue(Attributes.MOVEMENT_SPEED);
        ride(p, horse);
        out.append(String.format(" | horse x%.3f fall %.2f", horse.getAttributeValue(Attributes.MOVEMENT_SPEED) / before, horse.getAttributeValue(Attributes.FALL_DAMAGE_MULTIPLIER)));
        ride(p, null);
        out.append(String.format(" off x%.3f fall %.2f", horse.getAttributeValue(Attributes.MOVEMENT_SPEED) / before, horse.getAttributeValue(Attributes.FALL_DAMAGE_MULTIPLIER)));
        horse.discard();
        Accessories.wearForTest(p, "bracelet", ItemStack.EMPTY);
        Accessories.wearForTest(p, "belt", ItemStack.EMPTY);
        onTick(new PlayerTickEvent.Post(p));
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, held);
        p.tickCount = age;
        System.out.println(out);
    }
}
