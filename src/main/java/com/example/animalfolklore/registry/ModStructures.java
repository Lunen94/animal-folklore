package com.example.animalfolklore.registry;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.worldgen.BlackTortoiseTemplePiece;
import com.example.animalfolklore.worldgen.WhiteTigerShrinePiece;
import com.example.animalfolklore.worldgen.AzureDragonIslandPiece;
import com.example.animalfolklore.worldgen.AzureDragonIslandStructure;
import com.example.animalfolklore.worldgen.WhiteTigerShrineStructure;
import com.example.animalfolklore.worldgen.BlackTortoiseTempleStructure;
import com.example.animalfolklore.worldgen.HanokVillagePiece;
import com.example.animalfolklore.worldgen.HanokVillageStructure;
import com.example.animalfolklore.worldgen.VermilionVolcanoPiece;
import com.example.animalfolklore.worldgen.VermilionVolcanoStructure;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** 구조물 종류와 구조물 조각 종류. */
public final class ModStructures {
    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_TYPE, AnimalFolklore.MODID);
    public static final DeferredRegister<StructurePieceType> PIECE_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_PIECE, AnimalFolklore.MODID);

    public static final DeferredHolder<StructureType<?>, StructureType<HanokVillageStructure>> HANOK_VILLAGE =
            STRUCTURE_TYPES.register("hanok_village", () -> () -> HanokVillageStructure.CODEC);

    public static final DeferredHolder<StructurePieceType, StructurePieceType> HANOK_VILLAGE_PIECE =
            PIECE_TYPES.register("hanok_village", () -> (StructurePieceType.StructureTemplateType) HanokVillagePiece::new);

    /** 주작의 화산 둥지 (악지·사막). */
    public static final DeferredHolder<StructureType<?>, StructureType<VermilionVolcanoStructure>> VERMILION_VOLCANO =
            STRUCTURE_TYPES.register("vermilion_volcano", () -> () -> VermilionVolcanoStructure.CODEC);

    public static final DeferredHolder<StructurePieceType, StructurePieceType> VERMILION_VOLCANO_PIECE =
            PIECE_TYPES.register("vermilion_volcano", () -> (StructurePieceType.ContextlessType) VermilionVolcanoPiece::new);

    /** 필방의 화산 둥지 (사방신 신전 밖 필방 전용 자리). */
    public static final DeferredHolder<StructureType<?>, StructureType<com.example.animalfolklore.worldgen.BifangNestStructure>> BIFANG_NEST =
            STRUCTURE_TYPES.register("bifang_nest", () -> () -> com.example.animalfolklore.worldgen.BifangNestStructure.CODEC);

    public static final DeferredHolder<StructurePieceType, StructurePieceType> BIFANG_NEST_PIECE =
            PIECE_TYPES.register("bifang_nest", () -> (StructurePieceType.ContextlessType) com.example.animalfolklore.worldgen.BifangNestPiece::new);

    /** 현무의 해저 신전 (깊은 바다). */
    public static final DeferredHolder<StructureType<?>, StructureType<BlackTortoiseTempleStructure>> BLACK_TORTOISE_TEMPLE =
            STRUCTURE_TYPES.register("black_tortoise_temple", () -> () -> BlackTortoiseTempleStructure.CODEC);

    public static final DeferredHolder<StructurePieceType, StructurePieceType> BLACK_TORTOISE_TEMPLE_PIECE =
            PIECE_TYPES.register("black_tortoise_temple", () -> (StructurePieceType.ContextlessType) BlackTortoiseTemplePiece::new);

    /** 백호의 산신각 (높은 산봉우리). */
    /** 육오의 산신각 마당 (사방신 신전 밖 육오 전용 자리). */
    public static final DeferredHolder<StructureType<?>, StructureType<com.example.animalfolklore.worldgen.LuwuNestStructure>> LUWU_NEST =
            STRUCTURE_TYPES.register("luwu_nest", () -> () -> com.example.animalfolklore.worldgen.LuwuNestStructure.CODEC);

    public static final DeferredHolder<StructurePieceType, StructurePieceType> LUWU_NEST_PIECE =
            PIECE_TYPES.register("luwu_nest", () -> (StructurePieceType.ContextlessType) com.example.animalfolklore.worldgen.LuwuNestPiece::new);

    public static final DeferredHolder<StructureType<?>, StructureType<WhiteTigerShrineStructure>> WHITE_TIGER_SHRINE =
            STRUCTURE_TYPES.register("white_tiger_shrine", () -> () -> WhiteTigerShrineStructure.CODEC);

    public static final DeferredHolder<StructurePieceType, StructurePieceType> WHITE_TIGER_SHRINE_PIECE =
            PIECE_TYPES.register("white_tiger_shrine", () -> (StructurePieceType.ContextlessType) WhiteTigerShrinePiece::new);

    /** 청룡의 하늘섬 (강·늪 위). */
    /** 라이주의 하늘섬 (사방신 신전 밖 라이주 전용 자리). */
    public static final DeferredHolder<StructureType<?>, StructureType<com.example.animalfolklore.worldgen.RaijuNestStructure>> RAIJU_NEST =
            STRUCTURE_TYPES.register("raiju_nest", () -> () -> com.example.animalfolklore.worldgen.RaijuNestStructure.CODEC);

    public static final DeferredHolder<StructurePieceType, StructurePieceType> RAIJU_NEST_PIECE =
            PIECE_TYPES.register("raiju_nest", () -> (StructurePieceType.ContextlessType) com.example.animalfolklore.worldgen.RaijuNestPiece::new);

    public static final DeferredHolder<StructureType<?>, StructureType<AzureDragonIslandStructure>> AZURE_DRAGON_ISLAND =
            STRUCTURE_TYPES.register("azure_dragon_island", () -> () -> AzureDragonIslandStructure.CODEC);

    public static final DeferredHolder<StructurePieceType, StructurePieceType> AZURE_DRAGON_ISLAND_PIECE =
            PIECE_TYPES.register("azure_dragon_island", () -> (StructurePieceType.ContextlessType) AzureDragonIslandPiece::new);

    private ModStructures() {}

    public static void register(IEventBus modEventBus) {
        STRUCTURE_TYPES.register(modEventBus);
        PIECE_TYPES.register(modEventBus);
    }
}
