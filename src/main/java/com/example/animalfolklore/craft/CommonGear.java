package com.example.animalfolklore.craft;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.gear.DamageRules;
import com.example.animalfolklore.gear.GearRegistry;
import com.example.animalfolklore.item.TooltipItem;
import com.example.animalfolklore.kfolk.KfolkRegistry;
import com.example.animalfolklore.registry.ModItems;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * 일반급 몹 재료로 만드는 장비 (사용자 결정 2026-12-28).
 * <ul>
 *   <li>카마이타치의 낫: 공격 3 · 속도 2.2. 휘두를 때마다 바람 칼날이 8칸 날아가 바람 피해 2</li>
 *   <li>웬디고의 뿔투구: 방어 2 · 냉기 피해 -10% ({@link CraftEvents#coldReduction}) · 빙결 면역 10%</li>
 *   <li>장승 방패: 내구도 260 · 막으면 상대에게 느려짐 3초 ({@link CraftEvents#onShieldBlock})</li>
 *   <li>암팽이의 짝짝이 신: 방어 1 · 밤에 이동 속도 +10%</li>
 *   <li>가라카사 우산: 들고 있으면 천천히 떨어지고 비·눈·더위로 느려지지 않는다. 내구도 100</li>
 *   <li>독충 여섯 종의 독 재료: 독화살(조합법), 독 물약(양조)의 재료</li>
 * </ul>
 */
public final class CommonGear {
    public static final ResourceKey<DamageType> WIND_BLADE = ResourceKey.create(Registries.DAMAGE_TYPE, AnimalFolklore.id("kamaitachi_blade"));
    public static final float BLADE_DAMAGE = 2.0f, HELMET_COLD = 0.10f, HELMET_FREEZE = 0.10f;
    private static final double BLADE_RANGE = 8.0, BLADE_STEP = 2.0;
    private static final TagKey<Item> VENOMS = TagKey.create(Registries.ITEM, AnimalFolklore.id("gu_venoms"));
    private static final Identifier NIGHT_STEP = AnimalFolklore.id("ampaengi_shoes_night");

    private CommonGear() {}

    private static ArmorMaterial material(ArmorMaterial base, int durability, ArmorType type, int armor, String asset) {
        var def = new EnumMap<ArmorType, Integer>(ArmorType.class);
        def.putAll(base.defense());
        def.put(type, armor);
        return new ArmorMaterial(durability, def, base.enchantmentValue(), base.equipSound(), 0.0f, 0.0f, base.repairIngredient(),
                ResourceKey.create(EquipmentAssets.ROOT_ID, AnimalFolklore.id(asset)));
    }

    /** 철급 (내구도 250). 1 + 철 2 + 0 = 공격 3, 4 - 1.8 = 속도 2.2. */
    public static final DeferredItem<TooltipItem> SICKLE = ModItems.ITEMS.registerItem("kamaitachi_sickle",
            p -> new TooltipItem(p, "kamaitachi_sickle", 2), p -> p.sword(ToolMaterial.IRON, 0.0f, -1.8f).repairable(GearRegistry.repairs("kamaitachi_sickle")).rarity(Rarity.UNCOMMON));
    public static final DeferredItem<TooltipItem> WENDIGO_HELMET = ModItems.ITEMS.registerItem("wendigo_antler_helmet",
            p -> new TooltipItem(p.humanoidArmor(material(ArmorMaterials.IRON, 15, ArmorType.HELMET, 2, "wendigo_antler"), ArmorType.HELMET)
                    .repairable(GearRegistry.repairs("wendigo_antler_helmet")).rarity(Rarity.UNCOMMON), "wendigo_antler_helmet", 2));
    /** 짝이 맞지 않는 헌 신: 내구도 13 × 10 = 130. */
    public static final DeferredItem<TooltipItem> AMPAENGI_SHOES = ModItems.ITEMS.registerItem("ampaengi_odd_shoes",
            p -> new TooltipItem(p.humanoidArmor(material(ArmorMaterials.LEATHER, 10, ArmorType.BOOTS, 1, "ampaengi_shoes"), ArmorType.BOOTS)
                    .repairable(GearRegistry.repairs("ampaengi_odd_shoes")).rarity(Rarity.UNCOMMON), "ampaengi_odd_shoes", 1));
    public static final DeferredItem<FolkShieldItem> JANGSEUNG_SHIELD = ModItems.ITEMS.registerItem("jangseung_shield",
            p -> new FolkShieldItem(p, "jangseung_shield", 2), p -> CraftRegistry.shield(p, 260, "repairs_jangseung_shield").rarity(Rarity.UNCOMMON));
    public static final DeferredItem<TooltipItem> UMBRELLA = ModItems.ITEMS.registerItem("karakasa_umbrella",
            p -> new TooltipItem(p, "karakasa_umbrella", 3), p -> p.durability(100).repairable(GearRegistry.repairs("karakasa_umbrella")).rarity(Rarity.UNCOMMON));

    static List<DeferredItem<? extends Item>> tabItems() {
        return List.of(SICKLE, WENDIGO_HELMET, AMPAENGI_SHOES, JANGSEUNG_SHIELD, UMBRELLA);
    }

    static void init(IEventBus modBus) {
        NeoForge.EVENT_BUS.addListener(CommonGear::onTick);
        NeoForge.EVENT_BUS.addListener(CommonGear::onAttack);
        NeoForge.EVENT_BUS.addListener(CommonGear::onServerTick);
        NeoForge.EVENT_BUS.addListener(CommonGear::onBrewing);
    }

    // ---- 독 재료 ----
    private static List<DeferredItem<TooltipItem>> venoms() {
        return List.of(com.example.animalfolklore.vermin.VerminRegistry.WASP_STINGER, com.example.animalfolklore.vermin.VerminRegistry.SCORPION_STINGER,
                com.example.animalfolklore.vermin.VerminRegistry.MOTH_WING, com.example.animalfolklore.vermin.VerminRegistry.SPIDER_FANG,
                KfolkRegistry.CENTIPEDE_FANG, KfolkRegistry.TOAD_VENOM);
    }

    /** 어색한 물약 + 독 재료 = 독 물약 (바닐라의 거미 눈 대신). 태그는 이때 아직 없어서 아이템을 하나씩 적는다. */
    private static void onBrewing(RegisterBrewingRecipesEvent event) {
        for (var v : venoms()) event.getBuilder().addMix(Potions.AWKWARD, v.get(), Potions.POISON);
    }

    // ---- 입는 것 ----
    public static boolean wearsHorns(LivingEntity e) {
        return e.getItemBySlot(EquipmentSlot.HEAD).is(WENDIGO_HELMET.get());
    }

    /** 웬디고의 뿔투구: 새로 얼어붙으려 할 때 10% 확률로 흘려보낸다 (GuardianArmor.tick). */
    public static boolean resistsFreezing(LivingEntity e) {
        return wearsHorns(e) && e.getRandom().nextFloat() < HELMET_FREEZE;
    }

    /** 우산을 든 손, 없으면 null. */
    private static InteractionHand umbrella(Player p) {
        for (InteractionHand h : InteractionHand.values()) if (p.getItemInHand(h).is(UMBRELLA.get())) return h;
        return null;
    }

    public static boolean holdsUmbrella(Player p) {
        return umbrella(p) != null;
    }

    public static void wearUmbrella(Player p) {
        InteractionHand h = umbrella(p);
        if (h != null) p.getItemInHand(h).hurtAndBreak(1, p, h == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
    }

    private static boolean night(Level level) {
        long t = level.getDayTime() % 24000L;
        return level.dimensionType().hasSkyLight() && t >= 13000 && t < 23000;
    }

    public static void onTick(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        if (p.level().isClientSide()) return;
        if (p.tickCount % 10 == 0) {
            var speed = p.getAttribute(Attributes.MOVEMENT_SPEED);
            if (night(p.level()) && p.getItemBySlot(EquipmentSlot.FEET).is(AMPAENGI_SHOES.get()))
                speed.addOrUpdateTransientModifier(new AttributeModifier(NIGHT_STEP, 0.10, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            else speed.removeModifier(NIGHT_STEP);
        }
        // 우산: 떨어지는 동안만 느린 낙하, 1초마다 내구도 1
        if (!p.onGround() && !p.isInWater() && !p.getAbilities().flying && !p.isFallFlying() && !p.isPassenger() && !p.onClimbable() && p.fallDistance > 1.0 && holdsUmbrella(p)) {
            p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 10, 0, true, false, true));
            if (p.tickCount % 20 == 0) wearUmbrella(p);
        }
    }

    // ---- 카마이타치의 낫: 바람 칼날 ----
    private static final class Blade {
        final ServerLevel level;
        final Player owner;
        final Vec3 dir;
        Vec3 pos;
        double gone;
        final Set<Integer> hit = new HashSet<>();

        Blade(ServerLevel level, Player owner, Vec3 pos, Vec3 dir) {
            this.level = level;
            this.owner = owner;
            this.pos = pos;
            this.dir = dir;
        }

        /** 한 틱에 2칸. 벽이나 8칸에서 사라진다. */
        boolean step() {
            Vec3 next = this.pos.add(this.dir.scale(BLADE_STEP));
            var wall = this.level.clip(new ClipContext(this.pos, next, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this.owner));
            boolean stop = wall.getType() != HitResult.Type.MISS;
            if (stop) next = wall.getLocation();
            for (LivingEntity e : this.level.getEntitiesOfClass(LivingEntity.class, new AABB(this.pos, next).inflate(1.0), e -> foe(this.owner, e))) {
                AABB box = e.getBoundingBox().inflate(0.45);
                if (this.hit.contains(e.getId()) || !box.contains(this.pos) && box.clip(this.pos, next).isEmpty()) continue;
                this.hit.add(e.getId());
                cut(this.level, this.owner, e);
            }
            Vec3 mid = this.pos.lerp(next, 0.5);
            this.level.sendParticles(ParticleTypes.SWEEP_ATTACK, next.x, next.y, next.z, 1, 0, 0, 0, 0);
            this.level.sendParticles(ParticleTypes.CLOUD, mid.x, mid.y, mid.z, 2, 0.15, 0.05, 0.15, 0.01);
            this.pos = next;
            this.gone += BLADE_STEP;
            return !stop && this.gone < BLADE_RANGE && !this.owner.isRemoved();
        }
    }

    private static final List<Blade> BLADES = new ArrayList<>();

    private static boolean foe(Player p, LivingEntity e) {
        return e != p && e.isAlive() && !e.isSpectator() && e.isPickable() && !(e instanceof OwnableEntity o && o.getOwner() == p)
                && !(e instanceof Player other && !p.canHarmPlayer(other)) && !com.example.animalfolklore.entity.Allies.sharesMount(p, e);
    }

    /** 칼날은 무적 시간을 뚫고(피해 종류 태그), 빠른 다음 낫질을 막지 않게 무적 시간을 되돌려 놓는다. */
    private static void cut(ServerLevel level, Player p, LivingEntity e) {
        int before = e.invulnerableTime;
        e.hurtServer(level, DamageRules.source(level, WIND_BLADE, p, p), BLADE_DAMAGE);
        e.invulnerableTime = Math.min(before, 17);
    }

    public static boolean holdsSickle(Player p) {
        return p.getMainHandItem().is(SICKLE.get());
    }

    /** 힘이 다 찬 낫질이면 칼날을 날린다. */
    private static boolean launch(Player p) {
        if (!holdsSickle(p) || !(p.level() instanceof ServerLevel level) || p.getAttackStrengthScale(0.5f) < 0.9f) return false;
        Vec3 dir = p.getLookAngle();
        BLADES.add(new Blade(level, p, p.getEyePosition().add(0, -0.25, 0), dir));
        level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.5f, 1.7f);
        return true;
    }

    /** 허공을 벨 때 (클라이언트가 알려 준다). */
    public static void swing(ServerPlayer p) {
        if (!launch(p)) return;
        p.resetAttackStrengthTicker();
        p.getMainHandItem().hurtAndBreak(1, p, EquipmentSlot.MAINHAND);
    }

    public static void onAttack(AttackEntityEvent event) {
        launch(event.getEntity());
    }

    public static void onServerTick(ServerTickEvent.Post event) {
        for (Iterator<Blade> it = BLADES.iterator(); it.hasNext(); ) if (!it.next().step()) it.remove();
    }

    /** 자동 시험. */
    public static void selfTest(ServerLevel level) {
        var p = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
        ItemStack held = p.getMainHandItem();
        int age = p.tickCount;
        StringBuilder out = new StringBuilder("SMOKE common");
        for (var it : tabItems()) out.append(' ').append(it.getId().getPath()).append(':').append(it.get().getDefaultInstance().getMaxDamage());
        // 칼날: 3·7·9칸 앞의 허수아비, 붙어서 때린 상대
        p.setPos(40.5, 210, 30.5);
        p.setYRot(0);
        p.setXRot(0);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(SICKLE.get()));
        List<LivingEntity> row = new ArrayList<>();
        for (double z : new double[]{33.5, 37.0, 40.5}) {
            var g = net.minecraft.world.entity.EntityType.IRON_GOLEM.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            g.setNoAi(true);
            g.setNoGravity(true);
            g.setPos(40.5, 210, z);
            level.addFreshEntity(g);
            row.add(g);
        }
        Blade b = new Blade(level, p, p.getEyePosition().add(0, -0.25, 0), new Vec3(0, 0, 1));
        while (b.step()) ;
        for (LivingEntity g : row) out.append(String.format(" blade@%.1f=%.2f", g.getZ() - 30.5, g.getMaxHealth() - g.getHealth()));
        LivingEntity near = row.getFirst();
        near.setHealth(near.getMaxHealth());
        near.invulnerableTime = 0;
        near.hurtServer(level, level.damageSources().playerAttack(p), 3.0f);
        near.invulnerableTime--;
        cut(level, p, near);
        near.invulnerableTime -= 8;
        near.hurtServer(level, level.damageSources().playerAttack(p), 3.0f);
        out.append(String.format(" melee+blade+melee=%.2f", near.getMaxHealth() - near.getHealth()));
        row.forEach(net.minecraft.world.entity.Entity::discard);
        // 투구·신발·우산
        p.setItemSlot(EquipmentSlot.HEAD, new ItemStack(WENDIGO_HELMET.get()));
        p.setItemSlot(EquipmentSlot.FEET, new ItemStack(AMPAENGI_SHOES.get()));
        int free = 0;
        for (int i = 0; i < 2000; i++) if (resistsFreezing(p)) free++;
        out.append(String.format(" cold=%.2f freeze=%d/2000", CraftEvents.coldReduction(p), free));
        double base = p.getAttributeBaseValue(Attributes.MOVEMENT_SPEED);
        long time = level.getDayTime();
        for (long t : new long[]{6000, 18000}) {
            level.setDayTime(t);
            p.tickCount = 10;
            onTick(new PlayerTickEvent.Post(p));
            out.append(String.format(" shoes@%d x%.2f", t, p.getAttributeValue(Attributes.MOVEMENT_SPEED) / base));
        }
        level.setDayTime(time);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(UMBRELLA.get()));
        p.baseTick();   // 앞 시험의 물이 몸에 남아 있지 않게
        p.setOnGround(false);
        p.fallDistance = 3.0;
        for (int i = 1; i <= 60; i++) {
            p.tickCount = i;
            onTick(new PlayerTickEvent.Post(p));
        }
        out.append(" umbrella slow=").append(p.hasEffect(MobEffects.SLOW_FALLING)).append(" worn=").append(p.getMainHandItem().getDamageValue());
        out.append(" storm=").append(com.example.animalfolklore.gear.Climate.umbrellaShield(p));
        // 독 물약
        var brew = level.potionBrewing();
        int ok = 0;
        for (var v : venoms()) {
            var made = brew.mix(new ItemStack(v.get()), net.minecraft.world.item.alchemy.PotionContents.createItemStack(net.minecraft.world.item.Items.POTION, Potions.AWKWARD));
            if (made.getOrDefault(net.minecraft.core.component.DataComponents.POTION_CONTENTS, net.minecraft.world.item.alchemy.PotionContents.EMPTY).is(Potions.POISON)) ok++;
        }
        out.append(" venom potion ").append(ok).append("/6 tag ").append(BuiltInRegistries.ITEM.getTagOrEmpty(VENOMS).spliterator().getExactSizeIfKnown());
        p.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
        p.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
        p.setItemInHand(InteractionHand.MAIN_HAND, held);
        p.removeAllEffects();
        p.fallDistance = 0;
        p.tickCount = 10;
        onTick(new PlayerTickEvent.Post(p));
        p.tickCount = age;
        System.out.println(out);
    }
}
