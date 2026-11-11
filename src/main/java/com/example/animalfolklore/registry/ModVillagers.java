package com.example.animalfolklore.registry;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.npc.villager.VillagerType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 주민 유형. 유형마다 옷차림(텍스처)이 다르다.
 * <ul>
 *   <li>한옥(hanok): 한복을 입은 주민. 한옥 마을 주민이 이 유형이다.
 *       텍스처는 assets/animalfolklore/textures/entity/villager/type/hanok.png
 *       (좀비가 되면 zombie_villager/type/hanok.png).</li>
 * </ul>
 * 어떤 바이옴에서 태어난 주민이 이 유형이 될지는
 * data/neoforge/data_maps/worldgen/biome/villager_types.json 이 정한다.
 */
public final class ModVillagers {
    public static final DeferredRegister<VillagerType> VILLAGER_TYPES =
            DeferredRegister.create(Registries.VILLAGER_TYPE, AnimalFolklore.MODID);

    public static final DeferredHolder<VillagerType, VillagerType> HANOK = VILLAGER_TYPES.register("hanok", VillagerType::new);

    private ModVillagers() {}

    public static void register(IEventBus modEventBus) {
        VILLAGER_TYPES.register(modEventBus);
    }
}
