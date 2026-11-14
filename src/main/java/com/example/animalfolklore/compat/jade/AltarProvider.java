package com.example.animalfolklore.compat.jade;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.block.AzureDragonAltarBlock;
import com.example.animalfolklore.block.BlackTortoiseAltarBlock;
import com.example.animalfolklore.block.WhiteTigerAltarBlock;
import com.example.animalfolklore.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/** 사방신 제단: 무엇을 바쳐야 하는지. */
public enum AltarProvider implements IBlockComponentProvider {
    INSTANCE;

    private static final Identifier UID = AnimalFolklore.id("altar");

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        Block block = accessor.getBlock();
        Item offering;
        if (block instanceof BlackTortoiseAltarBlock) {
            offering = ModItems.BLACK_TORTOISE_OFFERING.get();
        } else if (block instanceof WhiteTigerAltarBlock) {
            offering = ModItems.WHITE_TIGER_OFFERING.get();
        } else if (block instanceof AzureDragonAltarBlock) {
            offering = ModItems.AZURE_DRAGON_OFFERING.get();
        } else {
            offering = ModItems.VERMILION_OFFERING.get();
        }
        tooltip.add(Component.translatable("jade.animalfolklore.altar", new net.minecraft.world.item.ItemStack(offering).getHoverName())
                .withStyle(ChatFormatting.GRAY));
    }

    @Override
    public Identifier getUid() {
        return UID;
    }
}
