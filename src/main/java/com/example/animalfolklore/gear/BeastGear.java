package com.example.animalfolklore.gear;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.item.TooltipItem;
import com.example.animalfolklore.registry.ModItems;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * 신수 갑주 5벌 (기린·청룡·현무·주작·백호, 투구·갑옷·각반·장화) + 신수 무기 5종 (기린 지팡이·청룡 지팡이·현무 전투망치·주작 활·백호 클로).
 * 일반 제작법: 그 신수의 드롭 재료 + 진기 (data/animalfolklore/recipe/*_guard_*.json, tools/beast_gear_data.py).
 * 입은 모습은 바닐라 평면 방어구 대신 입체 모델 (gear/client/BeastArmorLayer): 장비 자산은 빈 층이라 바닐라는 아무것도 그리지 않는다.
 * 세트 효과는 SetBonus. 기존 진화 장비(GearRegistry)와는 따로.
 */
public final class BeastGear {
    private BeastGear() {}

    public static final String[] SETS = {"qilin", "azure_dragon", "black_tortoise", "vermilion", "white_tiger"};

    private static ArmorMaterial mat(String set, boolean qilin) {
        return BeastArmorStats.of(set);
    }

    private static final ArmorMaterial[] MATS = {mat("qilin", true), mat("azure_dragon", false), mat("black_tortoise", false), mat("vermilion", false), mat("white_tiger", false)};

    private static DeferredItem<TooltipItem> piece(int set, ArmorType type) {
        String name = SETS[set] + "_guard_" + type.getName();
        ArmorMaterial m = MATS[set];
        return ModItems.ITEMS.registerItem(name, p -> new TooltipItem(p, name, 1), p -> {
            EquipmentSlotGroup group = EquipmentSlotGroup.bySlot(type.getSlot());
            Identifier id = Identifier.withDefaultNamespace("armor." + type.getName());
            var add = AttributeModifier.Operation.ADD_VALUE;
            ItemAttributeModifiers attrs = ItemAttributeModifiers.builder()
                    .add(Attributes.ARMOR, new AttributeModifier(id, m.defense().get(type), add), group)
                    .add(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(id, m.toughness(), add), group)
                    .add(Attributes.KNOCKBACK_RESISTANCE, new AttributeModifier(id, m.knockbackResistance(), add), group)
                    .build();
            return p.humanoidArmor(m, type).rarity(Rarity.EPIC).fireResistant().attributes(attrs);
        });
    }

    @SuppressWarnings("unchecked")
    public static final DeferredItem<TooltipItem>[][] ARMOR = new DeferredItem[5][4];
    static {
        ArmorType[] types = {ArmorType.HELMET, ArmorType.CHESTPLATE, ArmorType.LEGGINGS, ArmorType.BOOTS};
        for (int s = 0; s < 5; s++) for (int t = 0; t < 4; t++) ARMOR[s][t] = piece(s, types[t]);
    }

    // ---- 무기 ----
    private static ItemAttributeModifiers melee(double damage, double speed, double reach) {
        var b = ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Identifier.withDefaultNamespace("base_attack_damage"), damage - 1.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(Identifier.withDefaultNamespace("base_attack_speed"), speed - 4.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
        if (reach > 0) b.add(Attributes.ENTITY_INTERACTION_RANGE, new AttributeModifier(AnimalFolklore.id("spear_reach"), reach, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
        return b.build();
    }

    private static DeferredItem<TooltipItem> weapon(String name, net.minecraft.world.item.ToolMaterial tm, double damage, double speed, double reach) {
        return ModItems.ITEMS.registerItem(name, p -> new TooltipItem(p, name, 1),
                p -> p.sword(tm, (float) (damage - 1.0 - tm.attackDamageBonus()), (float) (speed - 4.0)).attributes(melee(damage, speed, reach)).fireResistant().rarity(Rarity.EPIC));
    }

    /** 기린 지팡이: 마법 피해 22 (기운) + 황금 18, 공격 속도 1.6. 적힌 공격 피해도 22 으로 맞춘다. */
    public static final DeferredItem<QilinStaffItem> QILIN_STAFF = ModItems.ITEMS.registerItem("qilin_staff", QilinStaffItem::new,
            p -> p.sword(GearRegistry.QILIN_TOOL, (float) (22.0 - 1.0 - GearRegistry.QILIN_TOOL.attackDamageBonus()), (float) (1.6 - 4.0))
                    .attributes(melee(22.0, 1.6, 0.0)).repairable(GearRegistry.repairs("qilin_staff")).fireResistant().rarity(Rarity.EPIC)
                    // 휘두르는 모습을 0.6초(12틱)로: 전용 휩쓸기 모션이 보이도록 (공격 속도는 그대로)
                    .component(DataComponents.SWING_ANIMATION, new net.minecraft.world.item.component.SwingAnimation(net.minecraft.world.item.SwingAnimationType.WHACK, 12)));

    /** 기린 지팡이 좌클릭의 기운 · 우클릭의 기린 영혼. */
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.entity.EntityType<?>, net.minecraft.world.entity.EntityType<QilinBoltEntity>> QILIN_BOLT =
            com.example.animalfolklore.registry.ModEntities.ENTITY_TYPES.registerEntityType("qilin_bolt", QilinBoltEntity::new, net.minecraft.world.entity.MobCategory.MISC,
                    b -> b.sized(0.4f, 0.4f).clientTrackingRange(8).updateInterval(1).noSummon());
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.entity.EntityType<?>, net.minecraft.world.entity.EntityType<QilinSpiritEntity>> QILIN_SPIRIT =
            com.example.animalfolklore.registry.ModEntities.ENTITY_TYPES.registerEntityType("qilin_spirit", QilinSpiritEntity::new, net.minecraft.world.entity.MobCategory.MISC,
                    b -> b.sized(15.0f, 13.5f).clientTrackingRange(10).updateInterval(1).fireImmune().noSummon());

    /** 청룡 지팡이: 좌클릭 낙뢰 (피해 12, 공격 속도 1.0) · 우클릭 브레스 (AzureStaff). */
    public static final DeferredItem<AzureStaffItem> AZURE_DRAGON_STAFF = ModItems.ITEMS.registerItem("azure_dragon_staff", AzureStaffItem::new,
            p -> p.sword(GearRegistry.DIVINE_TOOL, (float) (12.0 - 1.0 - GearRegistry.DIVINE_TOOL.attackDamageBonus()), (float) (1.0 - 4.0))
                    .attributes(melee(9.0, 1.0, 0.0)).repairable(GearRegistry.repairs("azure_dragon_staff")).fireResistant().rarity(Rarity.EPIC)
                    .component(DataComponents.SWING_ANIMATION, new net.minecraft.world.item.component.SwingAnimation(net.minecraft.world.item.SwingAnimationType.WHACK, 12)));
    /** 현무 전투망치: 피해 16, 공격 속도 0.9. 몬헌 해머식 내려찍기 모션 (0.85초). */
    public static final DeferredItem<TooltipItem> BLACK_TORTOISE_HAMMER = ModItems.ITEMS.registerItem("black_tortoise_hammer", p -> new TooltipItem(p, "black_tortoise_hammer", 1),
            p -> p.sword(GearRegistry.DIVINE_TOOL, (float) (16.0 - 1.0 - GearRegistry.DIVINE_TOOL.attackDamageBonus()), (float) (0.9 - 4.0))
                    .attributes(melee(14.0, 0.9, 0.0)).repairable(GearRegistry.repairs("black_tortoise_hammer")).fireResistant().rarity(Rarity.EPIC)
                    .component(DataComponents.SWING_ANIMATION, new net.minecraft.world.item.component.SwingAnimation(net.minecraft.world.item.SwingAnimationType.WHACK, 17)));
    /** 백호 클로: 짧고 빠른 주먹. 피해 9, 공격 속도 2.0, 휘두르기 0.3초. */
    public static final DeferredItem<TooltipItem> WHITE_TIGER_CLAWS = ModItems.ITEMS.registerItem("white_tiger_claws", p -> new TooltipItem(p, "white_tiger_claws", 1),
            p -> p.sword(GearRegistry.DIVINE_TOOL, (float) (9.0 - 1.0 - GearRegistry.DIVINE_TOOL.attackDamageBonus()), (float) (2.0 - 4.0))
                    .attributes(melee(7.0, 2.0, 0.0)).repairable(GearRegistry.repairs("white_tiger_claws")).fireResistant().rarity(Rarity.EPIC)
                    .component(DataComponents.SWING_ANIMATION, new net.minecraft.world.item.component.SwingAnimation(net.minecraft.world.item.SwingAnimationType.WHACK, 6)));
    /** 주작 활: 화살 피해 1.5배, 쏜 화살에 불이 붙는다. 내구 2000. */
    public static final DeferredItem<VermilionBow> VERMILION_BOW = ModItems.ITEMS.registerItem("vermilion_bow",
            VermilionBow::new, p -> p.durability(2000).fireResistant().rarity(Rarity.EPIC)
                    .repairable(TagKey.create(Registries.ITEM, AnimalFolklore.id("repairs_vermilion_bow"))));

    public static class VermilionBow extends BowItem {
        public VermilionBow(Item.Properties p) {
            super(p);
        }

        @Override
        protected Projectile createProjectile(Level level, LivingEntity shooter, ItemStack weapon, ItemStack ammo, boolean crit) {
            Projectile proj = super.createProjectile(level, shooter, weapon, ammo, crit);
            if (proj instanceof AbstractArrow arrow) {
                arrow.setBaseDamage(3.0);   // 바닐라 화살 2.0 의 1.5배
                arrow.igniteForSeconds(5.0f);
            }
            return proj;
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
            tooltip.accept(Component.translatable("tooltip.animalfolklore.vermilion_bow.0").withStyle(net.minecraft.ChatFormatting.GRAY));
            DamageRules.tooltip(stack, tooltip);
        }
    }

    public static List<DeferredItem<? extends Item>> all() {
        var list = new java.util.ArrayList<DeferredItem<? extends Item>>();
        for (int s = 0; s < 5; s++) for (int t = 0; t < 4; t++) list.add(ARMOR[s][t]);
        list.addAll(List.of(QILIN_STAFF, AZURE_DRAGON_STAFF, BLACK_TORTOISE_HAMMER, VERMILION_BOW, WHITE_TIGER_CLAWS));
        return list;
    }

    /** 이 칸 아이템이 몇 번째 세트 갑주인가 (아니면 -1). slot: 0 머리 1 가슴 2 다리 3 발. */
    public static int setOf(ItemStack stack, int slot) {
        if (stack.isEmpty()) return -1;
        for (int s = 0; s < 5; s++) if (stack.is(ARMOR[s][slot].get())) return s;
        return -1;
    }

    public static void init(IEventBus modBus) {
        modBus.addListener((net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent e) -> e.put(QILIN_SPIRIT.get(), QilinSpiritEntity.createAttributes().build()));
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(QilinStaff::onAttack);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(AzureStaff::onAttack);
        modBus.addListener((net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent e) -> e.registrar("1")
                .playToServer(QilinSwingPayload.TYPE, QilinSwingPayload.CODEC, QilinSwingPayload::handle)
                .playToServer(StatSheet.Ask.TYPE, StatSheet.Ask.CODEC, StatSheet.Ask::handle)
                .playToClient(StatSheet.Answer.TYPE, StatSheet.Answer.CODEC)
                .playToClient(ShellShield.Show.TYPE, ShellShield.Show.CODEC)
                .playToServer(com.example.animalfolklore.norse.DuelTalk.Accept.TYPE, com.example.animalfolklore.norse.DuelTalk.Accept.CODEC, com.example.animalfolklore.norse.DuelTalk.Accept::handle)
                .playToClient(com.example.animalfolklore.norse.DuelTalk.Open.TYPE, com.example.animalfolklore.norse.DuelTalk.Open.CODEC));
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(Climate::onTick);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(Climate::onLogout);
    }
}
