package com.example.animalfolklore.palace;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

/**
 * 용궁 템플릿 (tools/yonggung_gen.py 가 만든 structure/yonggung.nbt).
 * 물에 잠기는 블록은 템플릿 안에 이미 waterlogged 로 들어 있으므로 물 채움은 하지 않는다 (용궁전 안으로 물이 새지 않게).
 */
public class YonggungPiece extends TemplateStructurePiece {
    public static final Identifier TEMPLATE = AnimalFolklore.id("yonggung");

    public YonggungPiece(StructureTemplateManager manager, BlockPos position, Rotation rotation) {
        super(PalaceRegistry.YONGGUNG_PIECE.get(), 0, manager, TEMPLATE, TEMPLATE.toString(),
                makeSettings(manager.getOrCreate(TEMPLATE), rotation), position);
    }

    public YonggungPiece(StructureTemplateManager manager, CompoundTag tag) {
        super(PalaceRegistry.YONGGUNG_PIECE.get(), tag, manager,
                id -> makeSettings(manager.getOrCreate(id), Rotation.valueOf(tag.getStringOr("Rot", "NONE"))));
    }

    public static StructurePlaceSettings makeSettings(StructureTemplate template, Rotation rotation) {
        Vec3i size = template.getSize();
        return new StructurePlaceSettings()
                .setRotation(rotation)
                .setMirror(Mirror.NONE)
                .setRotationPivot(new BlockPos(size.getX() / 2, 0, size.getZ() / 2))
                .setFinalizeEntities(true)
                .setLiquidSettings(LiquidSettings.IGNORE_WATERLOGGING);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        super.addAdditionalSaveData(context, tag);
        tag.putString("Rot", this.placeSettings.getRotation().name());
    }

    /** 템플릿 안 좌표 → 월드 좌표 (회전 반영). */
    public BlockPos worldPos(int x, int y, int z) {
        return StructureTemplate.calculateRelativePosition(this.placeSettings, new BlockPos(x, y, z)).offset(this.templatePosition);
    }

    @Override
    protected void handleDataMarker(String name, BlockPos pos, ServerLevelAccessor level, RandomSource random, BoundingBox box) {
    }
}
