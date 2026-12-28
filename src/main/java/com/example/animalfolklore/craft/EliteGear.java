package com.example.animalfolklore.craft;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.gear.DamageRules;
import com.example.animalfolklore.gear.GearRegistry;
import com.example.animalfolklore.item.TooltipItem;
import com.example.animalfolklore.legend.LegendRegistry;
import com.example.animalfolklore.registry.ModItems;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwingAnimationType;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * 엘리트급 몹 재료로 만드는 장비 (사용자 결정 2026-12-28).
 * <ul>
 *   <li>켄타우로스의 활: 탈것을 타고 있거나 달린 지 2초 안에 쏘면 화살 피해 +25%</li>
 *   <li>블랙 샥의 그림자 단검: 공격 6 · 속도 2.0, 등 뒤에서 치면 1.5배</li>
 *   <li>쿠루피라의 붉은 갈기 창: 공격 7 · 속도 1.3, 숲과 정글에서 공격력 +2</li>
 *   <li>늑대인간 털가죽 갑옷: 방어 3·6·5·3 · 강도 1씩. 두건은 밤눈, 웃옷은 밤에 공격력 +1, 바지는 밤에 이동 속도 +10%(둘 다 보름달엔 두 배), 신발은 낙하 피해 -30%.
 *       부위 효과가 좋아 세트 효과는 두지 않는다 (사용자 결정 2026-12-28).</li>
 * </ul>
 */
public final class EliteGear {
    private static final int DURABILITY = 600, RUN_TICKS = 40;
    private static final float RIDE_SHOT = 1.25f, BACKSTAB = 1.5f;
    private static final Identifier SPEAR_WOODS = AnimalFolklore.id("curupira_spear_woods"), WOLF_ATTACK = AnimalFolklore.id("werewolf_coat_night"),
            WOLF_SPEED = AnimalFolklore.id("werewolf_trousers_night"), WOLF_FALL = AnimalFolklore.id("werewolf_boots_fall");

    private EliteGear() {}

    /** 철(250)과 다이아몬드(1561) 사이. */
    private static ToolMaterial tool(String name) {
        return new ToolMaterial(BlockTags.INCORRECT_FOR_IRON_TOOL, DURABILITY, 6.0f, 2.0f, 14, TagKey.create(Registries.ITEM, AnimalFolklore.id("repairs_" + name)));
    }

    public static final DeferredItem<CentaurBow> CENTAUR_BOW = ModItems.ITEMS.registerItem("centaur_bow", CentaurBow::new,
            p -> p.durability(DURABILITY).enchantable(14).repairable(GearRegistry.repairs("centaur_bow")).rarity(Rarity.RARE));
    /** 1 + 2 + 3 = 공격 6, 4 - 2 = 속도 2.0. */
    public static final DeferredItem<TooltipItem> SHUCK_DAGGER = ModItems.ITEMS.registerItem("black_shuck_dagger", p -> new TooltipItem(p, "black_shuck_dagger", 1),
            p -> p.sword(tool("black_shuck_dagger"), 3.0f, -2.0f).rarity(Rarity.RARE));
    /** 1 + 2 + 4 = 공격 7, 4 - 2.7 = 속도 1.3. */
    public static final DeferredItem<TooltipItem> CURUPIRA_SPEAR = ModItems.ITEMS.registerItem("curupira_mane_spear", p -> new TooltipItem(p, "curupira_mane_spear", 1),
            p -> p.sword(tool("curupira_mane_spear"), 4.0f, -2.7f).rarity(Rarity.RARE).component(DataComponents.SWING_ANIMATION, new SwingAnimation(SwingAnimationType.STAB, 10)));

    private static final ArmorMaterial WOLF = wolf();

    private static ArmorMaterial wolf() {
        var def = new EnumMap<ArmorType, Integer>(ArmorType.class);
        def.putAll(ArmorMaterials.IRON.defense());
        def.put(ArmorType.HELMET, 3);
        def.put(ArmorType.CHESTPLATE, 6);
        def.put(ArmorType.LEGGINGS, 5);
        def.put(ArmorType.BOOTS, 3);
        return new ArmorMaterial(22, def, 12, ArmorMaterials.LEATHER.equipSound(), 1.0f, 0.0f, TagKey.create(Registries.ITEM, AnimalFolklore.id("repairs_werewolf_pelt_armor")),
                ResourceKey.create(EquipmentAssets.ROOT_ID, AnimalFolklore.id("werewolf_pelt")));
    }

    private static DeferredItem<TooltipItem> piece(ArmorType type) {
        String name = "werewolf_pelt_" + type.getName();
        return ModItems.ITEMS.registerItem(name, p -> new TooltipItem(p, name, 1), p -> p.humanoidArmor(WOLF, type).rarity(Rarity.RARE));
    }

    public static final DeferredItem<TooltipItem> WOLF_HELMET = piece(ArmorType.HELMET), WOLF_CHESTPLATE = piece(ArmorType.CHESTPLATE),
            WOLF_LEGGINGS = piece(ArmorType.LEGGINGS), WOLF_BOOTS = piece(ArmorType.BOOTS);

    static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(CENTAUR_BOW, SHUCK_DAGGER, CURUPIRA_SPEAR, WOLF_HELMET, WOLF_CHESTPLATE, WOLF_LEGGINGS, WOLF_BOOTS);
    }

    static void init() {
        NeoForge.EVENT_BUS.addListener(EliteGear::onTick);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, EliteGear::onIncoming);
    }

    // ---- 활 ----
    /** 마지막으로 달린 때 (활을 당기면 달리기가 풀리므로 조금 뒤까지 친다). */
    private static final Map<LivingEntity, Long> RAN = new WeakHashMap<>();

    static boolean moving(LivingEntity e) {
        return e.getVehicle() instanceof LivingEntity || e.isSprinting() || e.level().getGameTime() - RAN.getOrDefault(e, -1000L) <= RUN_TICKS;
    }

    public static class CentaurBow extends BowItem {
        public CentaurBow(Properties p) {
            super(p);
        }

        @Override
        protected Projectile createProjectile(Level level, LivingEntity shooter, ItemStack weapon, ItemStack ammo, boolean crit) {
            Projectile proj = super.createProjectile(level, shooter, weapon, ammo, crit);
            if (proj instanceof AbstractArrow arrow && moving(shooter)) {
                arrow.setBaseDamage(2.0 * RIDE_SHOT);   // 바닐라 화살 2.0
                if (level instanceof ServerLevel s) s.sendParticles(ParticleTypes.CRIT, shooter.getX(), shooter.getEyeY() - 0.2, shooter.getZ(), 6, 0.3, 0.2, 0.3, 0.1);
            }
            return proj;
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
            for (int i = 0; i < 2; i++) tooltip.accept(Component.translatable("tooltip.animalfolklore.centaur_bow." + i).withStyle(i == 0 ? ChatFormatting.GOLD : ChatFormatting.GRAY));
            DamageRules.tooltip(stack, tooltip);
        }
    }

    // ---- 단검 ----
    /** 맞는 쪽이 보는 방향의 뒤쪽 반원 남짓(뒤 140°)에 서 있는가. */
    static boolean behind(LivingEntity victim, LivingEntity by) {
        Vec3 to = by.position().subtract(victim.position()).multiply(1, 0, 1);
        return to.lengthSqr() > 1.0e-4 && Vec3.directionFromRotation(0, victim.yBodyRot).dot(to.normalize()) < -0.34;
    }

    private static void onIncoming(LivingIncomingDamageEvent event) {
        if (!event.getSource().is(DamageTypes.PLAYER_ATTACK) || !(event.getSource().getEntity() instanceof Player p) || event.getSource().getDirectEntity() != p
                || !p.getMainHandItem().is(SHUCK_DAGGER.get()) || !behind(event.getEntity(), p)) return;
        event.setAmount(event.getAmount() * BACKSTAB);
        LivingEntity v = event.getEntity();
        if (v.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.SQUID_INK, v.getX(), v.getY(0.6), v.getZ(), 8, 0.25, 0.3, 0.25, 0.03);
            level.playSound(null, v.getX(), v.getY(), v.getZ(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 0.8f, 0.6f);
        }
    }

    // ---- 매 틱 ----
    private static void set(Player p, Holder<Attribute> attr, Identifier id, double amount, Operation op) {
        var inst = p.getAttribute(attr);
        if (inst == null) return;
        if (amount != 0.0) inst.addOrUpdateTransientModifier(new AttributeModifier(id, amount, op));
        else inst.removeModifier(id);
    }

    public static void onTick(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        if (p.level().isClientSide()) return;
        if (p.isSprinting()) RAN.put(p, p.level().getGameTime());
        if (p.tickCount % 10 != 0) return;
        var biome = p.level().getBiome(p.blockPosition());
        set(p, Attributes.ATTACK_DAMAGE, SPEAR_WOODS, p.getMainHandItem().is(CURUPIRA_SPEAR.get()) && (biome.is(BiomeTags.IS_FOREST) || biome.is(BiomeTags.IS_JUNGLE)) ? 2.0 : 0.0, Operation.ADD_VALUE);
        boolean night = CommonGear.night(p.level());
        double moon = !night ? 0.0 : LegendRegistry.fullMoon(p.level()) ? 2.0 : 1.0;
        set(p, Attributes.ATTACK_DAMAGE, WOLF_ATTACK, p.getItemBySlot(EquipmentSlot.CHEST).is(WOLF_CHESTPLATE.get()) ? moon : 0.0, Operation.ADD_VALUE);
        set(p, Attributes.MOVEMENT_SPEED, WOLF_SPEED, p.getItemBySlot(EquipmentSlot.LEGS).is(WOLF_LEGGINGS.get()) ? 0.10 * moon : 0.0, Operation.ADD_MULTIPLIED_TOTAL);
        set(p, Attributes.FALL_DAMAGE_MULTIPLIER, WOLF_FALL, p.getItemBySlot(EquipmentSlot.FEET).is(WOLF_BOOTS.get()) ? -0.3 : 0.0, Operation.ADD_MULTIPLIED_BASE);
        // 밤눈: 깜빡이지 않게 11초로 계속 새로 건다
        if (night && p.tickCount % 20 == 0 && p.getItemBySlot(EquipmentSlot.HEAD).is(WOLF_HELMET.get()))
            p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 220, 0, true, false, true));
    }

    /** 자동 시험. */
    public static void selfTest(ServerLevel level) {
        var p = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
        ItemStack held = p.getMainHandItem();
        int age = p.tickCount;
        long time = level.getDayTime();
        StringBuilder out = new StringBuilder("SMOKE elite");
        for (var it : tabItems()) out.append(' ').append(it.getId().getPath()).append(':').append(it.get().getDefaultInstance().getMaxDamage());
        p.setPos(40.5, 210, 40.5);
        p.setSprinting(false);
        RAN.remove(p);
        var bow = CENTAUR_BOW.get();
        for (boolean run : new boolean[]{false, true}) {
            if (run) RAN.put(p, level.getGameTime());
            var a = (AbstractArrow) bow.createProjectile(level, p, new ItemStack(bow), new ItemStack(net.minecraft.world.item.Items.ARROW), false);
            var g = net.minecraft.world.entity.EntityType.IRON_GOLEM.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            g.setPos(40.5, 210, 44.5);
            g.setNoAi(true);
            g.setNoGravity(true);
            level.addFreshEntity(g);
            a.setPos(40.5, 211.2, 42.0);
            a.setDeltaMovement(0, 0, 3.0);
            level.addFreshEntity(a);
            for (int i = 0; i < 10 && a.isAlive(); i++) a.tick();
            out.append(run ? " run=" : " still=").append(String.format("%.2f", g.getMaxHealth() - g.getHealth()));
            g.discard();
            a.discard();
        }
        RAN.remove(p);
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(SHUCK_DAGGER.get()));
        for (float yaw : new float[]{180, 90, 0}) {   // 0 = +z 를 본다: 시험자(z 40.5)는 등 뒤
            var g = net.minecraft.world.entity.EntityType.IRON_GOLEM.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            g.setPos(40.5, 210, 42.5);
            g.yBodyRot = yaw;
            g.hurtServer(level, level.damageSources().playerAttack(p), 6.0f);
            out.append(yaw == 180 ? " face=" : yaw == 90 ? " side=" : " back=").append(String.format("%.2f", g.getMaxHealth() - g.getHealth()));
            g.discard();
        }
        // 창: 숲과 들판
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(CURUPIRA_SPEAR.get()));
        var forest = level.findClosestBiome3d(b -> b.is(BiomeTags.IS_FOREST), new net.minecraft.core.BlockPos(0, 70, 0), 6400, 64, 64);
        var plains = level.findClosestBiome3d(b -> b.is(net.minecraft.world.level.biome.Biomes.PLAINS) || b.is(BiomeTags.IS_OCEAN), new net.minecraft.core.BlockPos(0, 70, 0), 6400, 64, 64);
        p.tickCount = 20;
        for (var at : new com.mojang.datafixers.util.Pair[]{forest, plains}) {
            if (at == null) continue;
            var pos = (net.minecraft.core.BlockPos) at.getFirst();
            p.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
            onTick(new PlayerTickEvent.Post(p));
            var m = p.getAttribute(Attributes.ATTACK_DAMAGE).getModifier(SPEAR_WOODS);
            out.append(" spear@").append(level.getBiome(pos).getRegisteredName().substring(10)).append('+').append(m == null ? 0 : m.amount());
        }
        p.setItemSlot(EquipmentSlot.HEAD, new ItemStack(WOLF_HELMET.get()));
        p.setItemSlot(EquipmentSlot.CHEST, new ItemStack(WOLF_CHESTPLATE.get()));
        p.setItemSlot(EquipmentSlot.LEGS, new ItemStack(WOLF_LEGGINGS.get()));
        p.setItemSlot(EquipmentSlot.FEET, new ItemStack(WOLF_BOOTS.get()));
        for (long t : new long[]{6000, 24000L * 3 + 18000, 18000}) {   // 낮, 넷째 날 밤, 첫날 밤(보름달)
            level.setDayTime(t);
            p.removeAllEffects();
            onTick(new PlayerTickEvent.Post(p));
            var a = p.getAttribute(Attributes.ATTACK_DAMAGE).getModifier(WOLF_ATTACK);
            var s = p.getAttribute(Attributes.MOVEMENT_SPEED).getModifier(WOLF_SPEED);
            out.append(String.format(" wolf@%d moon=%s attack+%.0f speed+%.2f sight=%s", t, LegendRegistry.fullMoon(level), a == null ? 0 : a.amount(), s == null ? 0 : s.amount(), p.hasEffect(MobEffects.NIGHT_VISION)));
        }
        out.append(String.format(" fall=%.2f", p.getAttributeValue(Attributes.FALL_DAMAGE_MULTIPLIER)));
        level.setDayTime(time);
        for (EquipmentSlot s : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) p.setItemSlot(s, ItemStack.EMPTY);
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, held);
        p.removeAllEffects();
        onTick(new PlayerTickEvent.Post(p));
        p.tickCount = age;
        System.out.println(out);
    }
}
