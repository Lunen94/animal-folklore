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
            default -> null;
        };
        return id == null ? ItemStack.EMPTY : new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse(id)));
    }

    public static void run(ServerLevel level) {
        try {
            String[][] want = {{"imugi_metalhide", "HA"}, {"imugi_helmet", "MMM", "MOM"}, {"imugi_chestplate", "O.O", "MOM", "MMM"}, {"imugi_leggings", "MMM", "M.M", "O.O"},
                    {"imugi_boots", "M.M", "O.O"}, {"imugi_spear", ".FF", "MOF", "AM."}, {"frozen_orichalcum_helmet", "SSS", "O.O"}, {"frozen_orichalcum_chestplate", "S.O", "SOS", "OSS"},
                    {"frozen_orichalcum_leggings", "SOS", "S.S", "O.O"}, {"frozen_orichalcum_boots", "S.S", "O.O"}, {"frozen_war_mace", ".BB", "OBO", "|B."}};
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
            p.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            z.discard();
        } catch (Throwable t) {
            System.out.println("SMOKE mythic FAILED " + t);
            t.printStackTrace(System.out);
        }
    }
}
