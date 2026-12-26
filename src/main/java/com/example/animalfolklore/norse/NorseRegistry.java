package com.example.animalfolklore.norse;

import com.example.animalfolklore.item.TooltipItem;
import com.example.animalfolklore.registry.ModEntities;
import com.example.animalfolklore.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * 네더 북유럽 라인 (신규 구상 4장). 지금은 일반급 3종: 드베르그(중립) · 무스펠의 불꽃 졸개 · 헬의 망자.
 * 엘리트·상급 엘리트·보스는 나중 묶음에서 여기에 더한다. 스폰·드롭·텍스처는 tools/norse_gen.py.
 */
public final class NorseRegistry {
    private NorseRegistry() {}

    private static <T extends Mob> DeferredHolder<EntityType<?>, EntityType<T>> mob(String id, EntityType.EntityFactory<T> f, MobCategory c, float w, float h, float eye, boolean fireImmune) {
        return ModEntities.ENTITY_TYPES.registerEntityType(id, f, c, b -> {
            b.sized(w, h).eyeHeight(eye).clientTrackingRange(10);
            if (fireImmune) b.fireImmune();
            return b;
        });
    }

    public static final DeferredHolder<EntityType<?>, EntityType<DvergrEntity>> DVERGR = mob("dvergr", DvergrEntity::new, MobCategory.CREATURE, 0.6f, 1.2f, 1.0f, true);
    public static final DeferredHolder<EntityType<?>, EntityType<MuspelMinionEntity>> MUSPEL_MINION = mob("muspel_minion", MuspelMinionEntity::new, MobCategory.MONSTER, 0.7f, 2.0f, 1.75f, true);
    public static final DeferredHolder<EntityType<?>, EntityType<HelDeadEntity>> HEL_DEAD = mob("hel_dead", HelDeadEntity::new, MobCategory.MONSTER, 0.6f, 1.95f, 1.7f, true);
    // ---- 헬의 일행: 하녀·하인(엘리트), 망자 전사(엘리트), 방패 거인 흐림·수문장 모드구드(상급 엘리트), 작은 악마(일반) ----
    public static final DeferredHolder<EntityType<?>, EntityType<HelServantEntity>> GANGLOT = mob("ganglot", HelServantEntity::new, MobCategory.MONSTER, 0.6f, 1.8f, 1.5f, true);
    public static final DeferredHolder<EntityType<?>, EntityType<HelServantEntity>> GANGLATI = mob("ganglati", HelServantEntity::new, MobCategory.MONSTER, 0.6f, 1.8f, 1.5f, true);
    public static final DeferredHolder<EntityType<?>, EntityType<HelWarriorEntity>> HEL_WARRIOR = mob("hel_warrior", HelWarriorEntity::new, MobCategory.MONSTER, 0.75f, 2.3f, 2.0f, true);
    public static final DeferredHolder<EntityType<?>, EntityType<HrymrEntity>> HRYMR = mob("hrymr", HrymrEntity::new, MobCategory.MONSTER, 1.6f, 5.6f, 4.9f, true);
    public static final DeferredHolder<EntityType<?>, EntityType<ModgudrEntity>> MODGUDR = mob("modgudr", ModgudrEntity::new, MobCategory.MONSTER, 1.5f, 5.2f, 4.6f, true);
    public static final DeferredHolder<EntityType<?>, EntityType<HelDemonEntity>> HEL_DEMON = mob("hel_demon", HelDemonEntity::new, MobCategory.MONSTER, 0.6f, 1.2f, 1.0f, true);

    // ---- 보스 (자연 스폰 없음: 부르는 물건으로만) ----
    public static final DeferredHolder<EntityType<?>, EntityType<JormungandrEntity>> JORMUNGANDR = mob("jormungandr", JormungandrEntity::new, MobCategory.MONSTER, 2.0f, 2.0f, 1.6f, true);
    public static final DeferredHolder<EntityType<?>, EntityType<SurtrEntity>> SURTR = mob("surtr", SurtrEntity::new, MobCategory.MONSTER, 1.6f, 5.0f, 4.5f, true);
    public static final DeferredHolder<EntityType<?>, EntityType<FenrirEntity>> FENRIR = mob("fenrir", FenrirEntity::new, MobCategory.MONSTER, 2.2f, 2.6f, 2.2f, true);
    public static final DeferredHolder<EntityType<?>, EntityType<HelEntity>> HEL = mob("hel", HelEntity::new, MobCategory.MONSTER, 0.9f, 3.0f, 2.7f, true);
    public static final DeferredHolder<EntityType<?>, EntityType<NidhoggEntity>> NIDHOGG = mob("nidhogg", NidhoggEntity::new, MobCategory.MONSTER, 3.0f, 2.4f, 1.8f, true);
    public static final DeferredHolder<EntityType<?>, EntityType<SvadilfariEntity>> SVADILFARI = mob("svadilfari", SvadilfariEntity::new, MobCategory.MONSTER, 1.4f, 1.9f, 1.7f, true);
    // 니드호그의 일곱 뱀 (니드호그가 불러냄)
    public static final DeferredHolder<EntityType<?>, EntityType<NidSerpentEntity>> GOINN = mob("goinn", NidSerpentEntity::new, MobCategory.MONSTER, 1.6f, 1.1f, 0.8f, true);
    public static final DeferredHolder<EntityType<?>, EntityType<NidSerpentEntity>> MOINN = mob("moinn", NidSerpentEntity::new, MobCategory.MONSTER, 1.6f, 1.1f, 0.8f, true);
    public static final DeferredHolder<EntityType<?>, EntityType<NidSerpentEntity>> GRAFVITNIR = mob("grafvitnir", NidSerpentEntity::new, MobCategory.MONSTER, 1.6f, 1.1f, 0.8f, true);
    public static final DeferredHolder<EntityType<?>, EntityType<NidSerpentEntity>> GRABAKR = mob("grabakr", NidSerpentEntity::new, MobCategory.MONSTER, 1.6f, 1.1f, 0.8f, true);
    public static final DeferredHolder<EntityType<?>, EntityType<NidSerpentEntity>> GRAFVOLLUDR = mob("grafvolludr", NidSerpentEntity::new, MobCategory.MONSTER, 2.0f, 1.4f, 1.0f, true);
    public static final DeferredHolder<EntityType<?>, EntityType<NidSerpentEntity>> OFNIR = mob("ofnir", NidSerpentEntity::new, MobCategory.MONSTER, 2.0f, 1.4f, 1.0f, true);
    public static final DeferredHolder<EntityType<?>, EntityType<NidSerpentEntity>> SVAFNIR = mob("svafnir", NidSerpentEntity::new, MobCategory.MONSTER, 2.0f, 1.4f, 1.0f, true);
    public static final DeferredHolder<EntityType<?>, EntityType<LokiEntity>> LOKI = mob("loki", LokiEntity::new, MobCategory.MONSTER, 1.6f, 5.8f, 5.2f, true);

    public static final DeferredHolder<EntityType<?>, EntityType<ThorEntity>> THOR = mob("thor", ThorEntity::new, MobCategory.MONSTER, 1.8f, 5.8f, 5.2f, true);
    public static final DeferredHolder<EntityType<?>, EntityType<OdinEntity>> ODIN = mob("odin", OdinEntity::new, MobCategory.MONSTER, 1.6f, 5.8f, 5.2f, true);
    /** 탄 사람 자리: 2배로 그린 안장 위 (높이 2.36, 뒤로 0.6). 용마와 같은 몸 모양. */
    public static final DeferredHolder<EntityType<?>, EntityType<SleipnirEntity>> SLEIPNIR = ModEntities.ENTITY_TYPES.registerEntityType("sleipnir", SleipnirEntity::new, MobCategory.CREATURE,
            b -> b.sized(2.6f, 3.1f).eyeHeight(2.8f).passengerAttachments(new net.minecraft.world.phys.Vec3(0.0, 2.36, -0.6)).clientTrackingRange(10).fireImmune());

    // ---- 왕좌 (블록 + 블록 엔티티) ----
    public static final net.neoforged.neoforge.registries.DeferredRegister<net.minecraft.world.level.block.entity.BlockEntityType<?>> BLOCK_ENTITIES =
            net.neoforged.neoforge.registries.DeferredRegister.create(net.minecraft.core.registries.Registries.BLOCK_ENTITY_TYPE, com.example.animalfolklore.AnimalFolklore.MODID);
    public static final net.neoforged.neoforge.registries.DeferredBlock<ThroneBlock> ODIN_THRONE = com.example.animalfolklore.registry.ModBlocks.BLOCKS.registerBlock("odin_throne", ThroneBlock::new,
            p -> p.mapColor(net.minecraft.world.level.material.MapColor.GOLD).strength(-1.0f, 3600000.0f).noLootTable().noOcclusion()
                    .sound(net.minecraft.world.level.block.SoundType.GILDED_BLACKSTONE).lightLevel(st -> 10));
    public static final DeferredItem<net.minecraft.world.item.BlockItem> ODIN_THRONE_ITEM = ModItems.ITEMS.registerSimpleBlockItem("odin_throne", ODIN_THRONE);
    public static final java.util.function.Supplier<net.minecraft.world.level.block.entity.BlockEntityType<ThroneBlockEntity>> THRONE_BE =
            BLOCK_ENTITIES.register("odin_throne", () -> new net.minecraft.world.level.block.entity.BlockEntityType<>(ThroneBlockEntity::new, java.util.Set.of(ODIN_THRONE.get())));

    // ---- 구조물 ----
    public static final DeferredHolder<net.minecraft.world.level.levelgen.structure.StructureType<?>, net.minecraft.world.level.levelgen.structure.StructureType<NorseSiteStructure.Colosseum>> COLOSSEUM =
            com.example.animalfolklore.registry.ModStructures.STRUCTURE_TYPES.register("colosseum", () -> () -> NorseSiteStructure.Colosseum.CODEC);
    public static final DeferredHolder<net.minecraft.world.level.levelgen.structure.StructureType<?>, net.minecraft.world.level.levelgen.structure.StructureType<NorseSiteStructure.Temple>> ODIN_TEMPLE =
            com.example.animalfolklore.registry.ModStructures.STRUCTURE_TYPES.register("odin_temple", () -> () -> NorseSiteStructure.Temple.CODEC);
    public static final DeferredHolder<net.minecraft.world.level.levelgen.structure.StructureType<?>, net.minecraft.world.level.levelgen.structure.StructureType<NorseSiteStructure.Naglfar>> NAGLFAR =
            com.example.animalfolklore.registry.ModStructures.STRUCTURE_TYPES.register("naglfar", () -> () -> NorseSiteStructure.Naglfar.CODEC);
    public static final DeferredHolder<net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType, net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType> SITE_PIECE =
            com.example.animalfolklore.registry.ModStructures.PIECE_TYPES.register("norse_site", () -> (net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType.ContextlessType) NorseSitePiece::new);

    // ---- 위그드라실 (니드호그 던전) ----
    public static final DeferredHolder<net.minecraft.world.level.levelgen.structure.StructureType<?>, net.minecraft.world.level.levelgen.structure.StructureType<com.example.animalfolklore.norse.ygg.YggdrasilStructure>> YGGDRASIL =
            com.example.animalfolklore.registry.ModStructures.STRUCTURE_TYPES.register("yggdrasil", () -> () -> com.example.animalfolklore.norse.ygg.YggdrasilStructure.CODEC);
    public static final DeferredHolder<net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType, net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType> YGG_PIECE =
            com.example.animalfolklore.registry.ModStructures.PIECE_TYPES.register("yggdrasil", () -> (net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType.ContextlessType) com.example.animalfolklore.norse.ygg.YggdrasilPiece::new);
    public static final net.neoforged.neoforge.registries.DeferredBlock<com.example.animalfolklore.norse.ygg.YggdrasilAltarBlock> YGG_ALTAR =
            com.example.animalfolklore.registry.ModBlocks.BLOCKS.registerBlock("yggdrasil_altar", com.example.animalfolklore.norse.ygg.YggdrasilAltarBlock::new,
                    p -> p.mapColor(net.minecraft.world.level.material.MapColor.COLOR_BLACK).strength(-1.0f, 3600000.0f).noLootTable()
                            .lightLevel(st -> 10).sound(net.minecraft.world.level.block.SoundType.GILDED_BLACKSTONE));

    // ---- 신들의 물건 ----
    private static net.minecraft.world.item.component.ItemAttributeModifiers weapon(String id, double dmg, double speed) {
        return net.minecraft.world.item.component.ItemAttributeModifiers.builder()
                .add(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE, new net.minecraft.world.entity.ai.attributes.AttributeModifier(com.example.animalfolklore.AnimalFolklore.id(id + "_damage"), dmg, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE), net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED, new net.minecraft.world.entity.ai.attributes.AttributeModifier(com.example.animalfolklore.AnimalFolklore.id(id + "_speed"), speed, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE), net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND)
                .build();
    }
    private static net.minecraft.world.item.component.ItemAttributeModifiers armor(String id, net.minecraft.world.entity.EquipmentSlotGroup g, double a, double t) {
        return net.minecraft.world.item.component.ItemAttributeModifiers.builder()
                .add(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR, new net.minecraft.world.entity.ai.attributes.AttributeModifier(com.example.animalfolklore.AnimalFolklore.id(id), a, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE), g)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS, new net.minecraft.world.entity.ai.attributes.AttributeModifier(com.example.animalfolklore.AnimalFolklore.id(id + "_t"), t, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE), g)
                .build();
    }
    public static final DeferredItem<NorseItems.Mjolnir> MJOLNIR = ModItems.ITEMS.registerItem("mjolnir", p -> new NorseItems.Mjolnir(p.stacksTo(1).durability(2500).repairable(com.example.animalfolklore.gear.GearRegistry.repairs("norse_divine_weapon")).fireResistant()
            .rarity(net.minecraft.world.item.Rarity.EPIC).attributes(weapon("mjolnir", 11, -3.0))));
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.entity.EntityType<?>, net.minecraft.world.entity.EntityType<GungnirProjectile>> GUNGNIR_THROWN =
            com.example.animalfolklore.registry.ModEntities.ENTITY_TYPES.register("gungnir_thrown", () -> net.minecraft.world.entity.EntityType.Builder.<GungnirProjectile>of(GungnirProjectile::new, net.minecraft.world.entity.MobCategory.MISC)
                    .sized(0.4f, 0.4f).clientTrackingRange(8).updateInterval(1)
                    .build(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, com.example.animalfolklore.AnimalFolklore.id("gungnir_thrown"))));
    public static final DeferredItem<NorseItems.Gungnir> GUNGNIR = ModItems.ITEMS.registerItem("gungnir", p -> new NorseItems.Gungnir(p.stacksTo(1).durability(3000).repairable(com.example.animalfolklore.gear.GearRegistry.repairs("norse_divine_weapon")).fireResistant()
            .rarity(net.minecraft.world.item.Rarity.EPIC).enchantable(18).attributes(weapon("gungnir", 9, -2.6))));
    public static final DeferredItem<TooltipItem> ODIN_HELM = ModItems.ITEMS.registerItem("odin_helm", p -> new TooltipItem(p.stacksTo(1).fireResistant().rarity(net.minecraft.world.item.Rarity.EPIC)
            .component(net.minecraft.core.component.DataComponents.EQUIPPABLE, net.minecraft.world.item.equipment.Equippable.builder(net.minecraft.world.entity.EquipmentSlot.HEAD).setEquipSound(net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_NETHERITE).build())
            .attributes(armor("odin_helm", net.minecraft.world.entity.EquipmentSlotGroup.HEAD, 6, 4)), "odin_helm", 2));
    public static final DeferredItem<TooltipItem> ODIN_CLOAK = ModItems.ITEMS.registerItem("odin_cloak", p -> new TooltipItem(p.stacksTo(1).fireResistant().rarity(net.minecraft.world.item.Rarity.EPIC)
            .component(net.minecraft.core.component.DataComponents.EQUIPPABLE, net.minecraft.world.item.equipment.Equippable.builder(net.minecraft.world.entity.EquipmentSlot.CHEST).setEquipSound(net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_NETHERITE).build())
            .attributes(armor("odin_cloak", net.minecraft.world.entity.EquipmentSlotGroup.CHEST, 10, 4)), "odin_cloak", 2));
    public static final DeferredItem<NorseItems.ReturnRune> RETURN_RUNE = ModItems.ITEMS.registerItem("return_rune", p -> new NorseItems.ReturnRune(p.stacksTo(1).rarity(net.minecraft.world.item.Rarity.RARE)));

    public static final net.neoforged.neoforge.registries.DeferredBlock<net.minecraft.world.level.block.Block> NAGLFAR_HELM =
            com.example.animalfolklore.registry.ModBlocks.BLOCKS.registerSimpleBlock("naglfar_helm",
                    p -> p.mapColor(net.minecraft.world.level.material.MapColor.COLOR_LIGHT_GRAY).strength(-1.0f, 3600000.0f).noLootTable()
                            .sound(net.minecraft.world.level.block.SoundType.BONE_BLOCK).lightLevel(st -> 7));
    public static final net.neoforged.neoforge.registries.DeferredBlock<NaglfarGateBlock> NAGLFAR_GATE =
            com.example.animalfolklore.registry.ModBlocks.BLOCKS.registerBlock("naglfar_gate", NaglfarGateBlock::new,
                    p -> p.mapColor(net.minecraft.world.level.material.MapColor.COLOR_BLACK).strength(-1.0f, 3600000.0f).noLootTable());
    public static final DeferredItem<net.minecraft.world.item.BlockItem> NAGLFAR_HELM_ITEM = ModItems.ITEMS.registerSimpleBlockItem("naglfar_helm", NAGLFAR_HELM);

    private static DeferredItem<NorseSummonItem> summon(String id, java.util.function.Supplier<? extends EntityType<? extends Mob>> boss, NorseSummonItem.Where where) {
        return ModItems.ITEMS.registerItem(id, p -> new NorseSummonItem(p.stacksTo(1).rarity(net.minecraft.world.item.Rarity.EPIC), id, boss, where));
    }
    public static final DeferredItem<NorseSummonItem> GLEIPNIR = summon("gleipnir_fragment", FENRIR, NorseSummonItem.Where.GROUND);
    /** 갉힌 세계수 뿌리: 위그드라실 제단에 바치는 제물 (니드호그는 던전에서만 나온다). */
    public static final DeferredItem<TooltipItem> GNAWED_ROOT = ModItems.ITEMS.registerItem("gnawed_root", p -> new TooltipItem(p.rarity(net.minecraft.world.item.Rarity.EPIC), "gnawed_root", 2));
    public static final DeferredItem<NorseSummonItem> LOKI_BOND = summon("loki_bond", LOKI, NorseSummonItem.Where.NAGLFAR);

    private static DeferredItem<TooltipItem> material(String id) {
        return ModItems.ITEMS.registerItem(id, p -> new TooltipItem(p, id, 1));
    }
    public static final DeferredItem<TooltipItem> MUSPEL_EMBER = ModItems.ITEMS.registerItem("muspel_ember", p -> new TooltipItem(p, "muspel_ember", 2));
    public static final DeferredItem<TooltipItem> HEL_BONE = ModItems.ITEMS.registerItem("hel_bone", p -> new TooltipItem(p, "hel_bone", 2));
    public static final DeferredItem<TooltipItem> JORMUNGANDR_SCALE = material("jormungandr_scale");
    public static final DeferredItem<TooltipItem> SURTR_SHARD = material("surtr_shard");
    public static final DeferredItem<TooltipItem> FENRIR_FANG = material("fenrir_fang");
    public static final DeferredItem<TooltipItem> HEL_CROWN = material("hel_crown");
    public static final DeferredItem<TooltipItem> NIDHOGG_SCALE = material("nidhogg_scale");
    public static final DeferredItem<TooltipItem> LOKI_MASK = material("loki_mask");

    private static DeferredItem<SpawnEggItem> egg(String id, java.util.function.Supplier<? extends EntityType<? extends Mob>> type) {
        return ModItems.ITEMS.registerItem(id + "_spawn_egg", p -> new SpawnEggItem(p.spawnEgg(type.get())));
    }
    public static final DeferredItem<SpawnEggItem> DVERGR_EGG = egg("dvergr", DVERGR);
    public static final DeferredItem<SpawnEggItem> MUSPEL_EGG = egg("muspel_minion", MUSPEL_MINION);
    public static final DeferredItem<SpawnEggItem> HEL_DEAD_EGG = egg("hel_dead", HEL_DEAD);
    public static final DeferredItem<SpawnEggItem> GANGLOT_EGG = egg("ganglot", GANGLOT);
    public static final DeferredItem<SpawnEggItem> GANGLATI_EGG = egg("ganglati", GANGLATI);
    public static final DeferredItem<SpawnEggItem> HEL_WARRIOR_EGG = egg("hel_warrior", HEL_WARRIOR);
    public static final DeferredItem<SpawnEggItem> HRYMR_EGG = egg("hrymr", HRYMR);
    public static final DeferredItem<SpawnEggItem> MODGUDR_EGG = egg("modgudr", MODGUDR);
    public static final DeferredItem<SpawnEggItem> HEL_DEMON_EGG = egg("hel_demon", HEL_DEMON);
    public static final DeferredItem<SpawnEggItem> JORMUNGANDR_EGG = egg("jormungandr", JORMUNGANDR);
    public static final DeferredItem<SpawnEggItem> SURTR_EGG = egg("surtr", SURTR);
    public static final DeferredItem<SpawnEggItem> FENRIR_EGG = egg("fenrir", FENRIR);
    public static final DeferredItem<SpawnEggItem> HEL_EGG = egg("hel", HEL);
    public static final DeferredItem<SpawnEggItem> NIDHOGG_EGG = egg("nidhogg", NIDHOGG);
    public static final DeferredItem<SpawnEggItem> SVADILFARI_EGG = egg("svadilfari", SVADILFARI);
    public static final DeferredItem<SpawnEggItem> GOINN_EGG = egg("goinn", GOINN);
    public static final DeferredItem<SpawnEggItem> MOINN_EGG = egg("moinn", MOINN);
    public static final DeferredItem<SpawnEggItem> GRAFVITNIR_EGG = egg("grafvitnir", GRAFVITNIR);
    public static final DeferredItem<SpawnEggItem> GRABAKR_EGG = egg("grabakr", GRABAKR);
    public static final DeferredItem<SpawnEggItem> GRAFVOLLUDR_EGG = egg("grafvolludr", GRAFVOLLUDR);
    public static final DeferredItem<SpawnEggItem> OFNIR_EGG = egg("ofnir", OFNIR);
    public static final DeferredItem<SpawnEggItem> SVAFNIR_EGG = egg("svafnir", SVAFNIR);
    public static final DeferredItem<SpawnEggItem> LOKI_EGG = egg("loki", LOKI);
    public static final DeferredItem<SpawnEggItem> THOR_EGG = egg("thor", THOR);
    public static final DeferredItem<SpawnEggItem> ODIN_EGG = egg("odin", ODIN);
    public static final DeferredItem<SpawnEggItem> SLEIPNIR_EGG = egg("sleipnir", SLEIPNIR);

    public static List<DeferredItem<? extends Item>> tabItems() {
        return new ArrayList<>(List.of(DVERGR_EGG, MUSPEL_EGG, HEL_DEAD_EGG, GANGLOT_EGG, GANGLATI_EGG, HEL_WARRIOR_EGG, HRYMR_EGG, MODGUDR_EGG, HEL_DEMON_EGG, MUSPEL_EMBER, HEL_BONE,
                GLEIPNIR, GNAWED_ROOT, LOKI_BOND,
                JORMUNGANDR_SCALE, SURTR_SHARD, FENRIR_FANG, HEL_CROWN, NIDHOGG_SCALE, LOKI_MASK, NAGLFAR_HELM_ITEM,
                MJOLNIR, GUNGNIR, ODIN_HELM, ODIN_CLOAK, RETURN_RUNE, ODIN_THRONE_ITEM));
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(NorseRegistry::attributes);
        modBus.addListener(NorseRegistry::spawnPlacements);
        modBus.addListener((net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent e) ->
                e.registrar("1").playToServer(SleipnirWarpPayload.TYPE, SleipnirWarpPayload.CODEC, SleipnirWarpPayload::handle));
        BLOCK_ENTITIES.register(modBus);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(NorseItems::onAttack);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(NorseItems::onPlayerTick);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(NorseEvents::onCommands);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(NorseEvents::onSpawn);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(NorseEvents::onBreak);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(NorseEvents::onPlace);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(DVERGR.get(), DvergrEntity.createAttributes().build());
        event.put(MUSPEL_MINION.get(), MuspelMinionEntity.createAttributes().build());
        event.put(HEL_DEAD.get(), HelDeadEntity.createAttributes().build());
        event.put(GANGLOT.get(), HelServantEntity.createAttributes().build());
        event.put(GANGLATI.get(), HelServantEntity.createAttributes().build());
        event.put(HEL_WARRIOR.get(), HelWarriorEntity.createAttributes().build());
        event.put(HRYMR.get(), HrymrEntity.createAttributes().build());
        event.put(MODGUDR.get(), ModgudrEntity.createAttributes().build());
        event.put(HEL_DEMON.get(), HelDemonEntity.createAttributes().build());
        event.put(JORMUNGANDR.get(), JormungandrEntity.createAttributes().build());
        event.put(SURTR.get(), SurtrEntity.createAttributes().build());
        event.put(FENRIR.get(), FenrirEntity.createAttributes().build());
        event.put(HEL.get(), HelEntity.createAttributes().build());
        event.put(NIDHOGG.get(), NidhoggEntity.createAttributes().build());
        event.put(SVADILFARI.get(), SvadilfariEntity.createAttributes().build());
        event.put(GOINN.get(), NidSerpentEntity.createAttributes(NidSerpentEntity.Kind.GOINN).build());
        event.put(MOINN.get(), NidSerpentEntity.createAttributes(NidSerpentEntity.Kind.MOINN).build());
        event.put(GRAFVITNIR.get(), NidSerpentEntity.createAttributes(NidSerpentEntity.Kind.GRAFVITNIR).build());
        event.put(GRABAKR.get(), NidSerpentEntity.createAttributes(NidSerpentEntity.Kind.GRABAKR).build());
        event.put(GRAFVOLLUDR.get(), NidSerpentEntity.createAttributes(NidSerpentEntity.Kind.GRAFVOLLUDR).build());
        event.put(OFNIR.get(), NidSerpentEntity.createAttributes(NidSerpentEntity.Kind.OFNIR).build());
        event.put(SVAFNIR.get(), NidSerpentEntity.createAttributes(NidSerpentEntity.Kind.SVAFNIR).build());
        event.put(LOKI.get(), LokiEntity.createAttributes().build());
        event.put(THOR.get(), ThorEntity.createAttributes().build());
        event.put(ODIN.get(), OdinEntity.createAttributes().build());
        event.put(SLEIPNIR.get(), SleipnirEntity.createAttributes().build());
    }

    private static void spawnPlacements(RegisterSpawnPlacementsEvent event) {
        var R = RegisterSpawnPlacementsEvent.Operation.REPLACE;
        event.register(DVERGR.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules, R);
        event.register(MUSPEL_MINION.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkAnyLightMonsterSpawnRules, R);
        event.register(HEL_DEAD.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkAnyLightMonsterSpawnRules, R);
    }

    private static void vanillaTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            for (var e : List.of(DVERGR_EGG, MUSPEL_EGG, HEL_DEAD_EGG, JORMUNGANDR_EGG, SURTR_EGG, FENRIR_EGG, HEL_EGG, NIDHOGG_EGG, SVADILFARI_EGG, GOINN_EGG, MOINN_EGG, GRAFVITNIR_EGG, GRABAKR_EGG, GRAFVOLLUDR_EGG, OFNIR_EGG, SVAFNIR_EGG, LOKI_EGG, THOR_EGG, ODIN_EGG, SLEIPNIR_EGG)) event.accept(e);
        } else if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            for (var e : List.of(MUSPEL_EMBER, HEL_BONE)) event.accept(e);
        }
    }
}
