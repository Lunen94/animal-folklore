package com.example.animalfolklore.gear;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.imugi.ImugiRegistry;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.common.util.FakePlayerFactory;

/** 개발용 (CI 서버 시험): 사용자가 정한 조합법 그대로 격자에 놓아 결과를 확인하고, 능력치와 창의 독을 본다. */
public final class MythicSelfTest {
    private MythicSelfTest() {}

    private static ItemStack of(char c) {
        String id = switch (c) {
            case 'M' -> "animalfolklore:imugi_metalhide";
            case 'O' -> "animalfolklore:orichalcum_ingot";
            case 'A' -> "animalfolklore:adamantite_ingot";
            case 'F' -> "animalfolklore:imugi_fang";
            case 'H' -> "animalfolklore:imugi_hide";
            case 'S' -> "animalfolklore:frozen_armor_shard";
            case 'B' -> "animalfolklore:frost_bone";
            case '|' -> "minecraft:stick";
            case 'j' -> "animalfolklore:jormungandr_scale";
            case 's' -> "animalfolklore:surtr_shard";
            case 'c' -> "minecraft:crimson_stem";
            case 'w' -> "minecraft:warped_stem";
            case 'b' -> "minecraft:bone_block";
            default -> null;
        };
        return id == null ? ItemStack.EMPTY : new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse(id)));
    }

    public static void run(ServerLevel level) {
        GuardianArmor.selfTest(level);
        try {
            String[][] want = {{"imugi_metalhide", "HA"}, {"imugi_helmet", "MMM", "MOM"}, {"imugi_chestplate", "O.O", "MOM", "MMM"}, {"imugi_leggings", "MMM", "M.M", "O.O"},
                    {"imugi_boots", "M.M", "O.O"}, {"imugi_spear", ".FF", "MOF", "AM."}, {"frozen_orichalcum_helmet", "SSS", "O.O"}, {"frozen_orichalcum_chestplate", "S.O", "SOS", "OSS"},
                    {"frozen_orichalcum_leggings", "SOS", "S.S", "O.O"}, {"frozen_orichalcum_boots", "S.S", "O.O"}, {"frozen_war_mace", ".BB", "OBO", "|B."}, {"gnawed_root", "jsc", "wb."}};
            int ok = 0;
            StringBuilder bad = new StringBuilder();
            for (String[] w : want) {
                List<ItemStack> grid = new ArrayList<>();
                for (int r = 1; r < w.length; r++) for (char c : w[r].toCharArray()) grid.add(of(c));
                CraftingInput in = CraftingInput.of(w[1].length(), w.length - 1, grid);
                ItemStack out = level.recipeAccess().getRecipeFor(RecipeType.CRAFTING, in, level).map(h -> h.value().assemble(in, level.registryAccess())).orElse(ItemStack.EMPTY);
                if (out.is(BuiltInRegistries.ITEM.getValue(AnimalFolklore.id(w[0]))) && out.getCount() == 1) ok++;
                else bad.append(w[0]).append("->").append(out).append(' ');
            }
            System.out.println("SMOKE mythic recipes " + ok + "/" + want.length + " bad " + bad);
            var z = EntityType.ZOMBIE.create(level, EntitySpawnReason.COMMAND);
            z.setItemSlot(EquipmentSlot.HEAD, new ItemStack(MythicGear.FROZEN_HELMET.get()));
            z.setItemSlot(EquipmentSlot.CHEST, new ItemStack(MythicGear.FROZEN_CHESTPLATE.get()));
            z.setItemSlot(EquipmentSlot.LEGS, new ItemStack(MythicGear.FROZEN_LEGGINGS.get()));
            z.setItemSlot(EquipmentSlot.FEET, new ItemStack(MythicGear.FROZEN_BOOTS.get()));
            z.setPos(0, 200, 0);
            level.addFreshEntity(z);
            z.tick();
            System.out.println("SMOKE mythic frozen armor " + z.getAttributeValue(Attributes.ARMOR) + " toughness " + z.getAttributeValue(Attributes.ARMOR_TOUGHNESS) + " kb " + z.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE)
                    + " sets " + MythicGear.setOf(z.getItemBySlot(EquipmentSlot.HEAD)) + MythicGear.setOf(new ItemStack(ImugiRegistry.IMUGI_BOOTS.get())));
            // 광폭화 확률·배율, 냉기 감소
            var foe = EntityType.HUSK.create(level, EntitySpawnReason.COMMAND);
            foe.setPos(2, 200, 0);
            level.addFreshEntity(foe);
            int rage = 0;
            for (int i = 0; i < 2000; i++) {
                z.invulnerableTime = 0;
                z.setHealth(z.getMaxHealth());
                z.hurtServer(level, level.damageSources().mobAttack(foe), 1.0f);
                if (z.hasEffect(MythicGear.FROST_BERSERK)) { rage++; z.removeEffect(MythicGear.FROST_BERSERK); }
            }
            float[] took = new float[2];
            for (int i = 0; i < 2; i++) {
                if (i == 1) z.addEffect(new net.minecraft.world.effect.MobEffectInstance(MythicGear.FROST_BERSERK, 100, 0));
                foe.invulnerableTime = 0;
                foe.setHealth(foe.getMaxHealth());
                foe.hurtServer(level, level.damageSources().indirectMagic(z, z), 10.0f);
                took[i] = foe.getMaxHealth() - foe.getHealth();
            }
            z.removeEffect(MythicGear.FROST_BERSERK);
            foe.setHealth(foe.getMaxHealth());
            int hit = MythicEvents.aura(level, z);
            System.out.println("SMOKE mythic berserk " + rage + "/2000 dealt " + took[0] + " -> " + took[1] + " cold reduction " + com.example.animalfolklore.craft.CraftEvents.coldReduction(z)
                    + " aura hit " + hit + " for " + (foe.getMaxHealth() - foe.getHealth()) + " speed " + z.getAttributeValue(Attributes.MOVEMENT_SPEED) / z.getAttributeBaseValue(Attributes.MOVEMENT_SPEED));
            // 영물 해태: 노리개가 알아보는지, 성년기 능력치, 외뿔 심판
            var kind = com.example.animalfolklore.pet.SpiritKind.byEntity(com.example.animalfolklore.registry.ModEntities.HAETAE.get());
            var pet = com.example.animalfolklore.pet.PetRegistry.type(kind).create(level, EntitySpawnReason.MOB_SUMMONED);
            var fp = FakePlayerFactory.getMinecraft(level);
            pet.setPos(6, 200, 0);
            pet.setup(fp.getUUID(), 3);
            level.addFreshEntity(pet);
            foe.setHealth(foe.getMaxHealth());
            foe.invulnerableTime = 0;
            var special = com.example.animalfolklore.pet.SpiritPetEntity.class.getDeclaredMethod("special", ServerLevel.class, net.minecraft.world.entity.player.Player.class, net.minecraft.world.entity.LivingEntity.class);
            special.setAccessible(true);
            special.invoke(pet, level, fp, foe);
            System.out.println("SMOKE haetae spirit " + kind + " ride " + kind.mount + " hp " + pet.getMaxHealth() + " special " + (foe.getMaxHealth() - foe.getHealth()) + " stun " + foe.hasEffect(com.example.animalfolklore.registry.ModEffects.STUN));
            pet.discard();
            var statue = com.example.animalfolklore.registry.ModEntities.HAETAE.get().create(level, EntitySpawnReason.COMMAND);
            System.out.println("SMOKE haetae village statue " + statue.isStatue() + " leftover items " + List.of("haetae_mane", "haetae_necklace", "flame_scale_sword", "iron_bristle_sword", "frost_diamond_sword", "storm_wind_sword", "imugi_fang_sword").stream().filter(n -> BuiltInRegistries.ITEM.containsKey(AnimalFolklore.id(n))).toList());
            foe.discard();
            var p = FakePlayerFactory.getMinecraft(level);
            for (var it : List.of(MythicGear.IMUGI_SPEAR, MythicGear.FROZEN_WAR_MACE)) {
                var pig = EntityType.COW.create(level, EntitySpawnReason.COMMAND);
                pig.setPos(3, 200, 0);
                level.addFreshEntity(pig);
                ItemStack s = new ItemStack(it.get());
                p.setItemSlot(EquipmentSlot.MAINHAND, s);
                pig.hurtServer(level, level.damageSources().playerAttack(p), 1.0f);
                System.out.println("SMOKE mythic " + s + " poison " + pig.hasEffect(MobEffects.POISON) + " enchantable sharp " + s.is(net.minecraft.tags.ItemTags.SWORDS) + " durability " + s.getMaxDamage());
                pig.discard();
            }
            p.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(MythicGear.FROZEN_WAR_MACE.get()));
            var cow = EntityType.COW.create(level, EntitySpawnReason.COMMAND);
            cow.setPos(3, 200, 0);
            level.addFreshEntity(cow);
            int stun = 0, ice = 0;
            float dealt = 0;
            for (int i = 0; i < 2000; i++) {
                cow.invulnerableTime = 0;
                cow.setHealth(cow.getMaxHealth());
                cow.setTicksFrozen(0);
                cow.hurtServer(level, level.damageSources().playerAttack(p), 1.0f);
                dealt = cow.getMaxHealth() - cow.getHealth();
                if (cow.hasEffect(com.example.animalfolklore.registry.ModEffects.STUN)) stun++;
                if (cow.isFullyFrozen()) ice++;
                cow.removeAllEffects();
            }
            cow.discard();
            System.out.println("SMOKE mythic mace 1 + cold = " + dealt + " stun " + stun + " frozen " + ice + " /2000 sword tag " + p.getMainHandItem().is(net.minecraft.tags.ItemTags.SWORDS)
                    + " sweep ability " + p.getMainHandItem().canPerformAction(net.neoforged.neoforge.common.ItemAbilities.SWORD_SWEEP)
                    + " enchants " + level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).listElements().filter(h -> h.value().canEnchant(p.getMainHandItem())).map(h -> h.key().identifier().getPath()).toList());
            p.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            z.discard();
        } catch (Throwable t) {
            System.out.println("SMOKE mythic FAILED " + t);
            t.printStackTrace(System.out);
        }
    }
}
