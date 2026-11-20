package com.example.animalfolklore.aspido;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

/** 잠든 섬 템플릿 (structure/sleeping_island.nbt). */
public class SleepingIslandPiece extends TemplateStructurePiece {
    public static final Identifier TEMPLATE = AnimalFolklore.id("sleeping_island");

    public SleepingIslandPiece(StructureTemplateManager manager, BlockPos position) {
        super(AspidoRegistry.SLEEPING_ISLAND_PIECE.get(), 0, manager, TEMPLATE, TEMPLATE.toString(), settings(), position);
    }

    public SleepingIslandPiece(StructureTemplateManager manager, CompoundTag tag) {
        super(AspidoRegistry.SLEEPING_ISLAND_PIECE.get(), tag, manager, id -> settings());
    }

    static StructurePlaceSettings settings() {
        return new StructurePlaceSettings().setRotation(Rotation.NONE).setMirror(Mirror.NONE)
                .setLiquidSettings(LiquidSettings.IGNORE_WATERLOGGING);
    }

    @Override
    protected void handleDataMarker(String name, BlockPos pos, ServerLevelAccessor level, RandomSource random, BoundingBox box) {
    }
}
