package com.example.animalfolklore.qilin;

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

/** 기린의 신전 템플릿 (structure/qilin_temple.nbt). */
public class QilinTemplePiece extends TemplateStructurePiece {
    public static final Identifier TEMPLATE = AnimalFolklore.id("qilin_temple");

    public QilinTemplePiece(StructureTemplateManager manager, BlockPos position) {
        super(QilinRegistry.QILIN_TEMPLE_PIECE.get(), 0, manager, TEMPLATE, TEMPLATE.toString(), settings(), position);
    }

    public QilinTemplePiece(StructureTemplateManager manager, CompoundTag tag) {
        super(QilinRegistry.QILIN_TEMPLE_PIECE.get(), tag, manager, id -> settings());
    }

    static StructurePlaceSettings settings() {
        return new StructurePlaceSettings().setRotation(Rotation.NONE).setMirror(Mirror.NONE)
                .setLiquidSettings(LiquidSettings.IGNORE_WATERLOGGING);
    }

    @Override
    protected void handleDataMarker(String name, BlockPos pos, ServerLevelAccessor level, RandomSource random, BoundingBox box) {
    }
}
