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
        // 중간보스 자리
        String mid = block instanceof BlackTortoiseAltarBlock ? "aspidochelone" : block instanceof WhiteTigerAltarBlock ? "bulgasari"
                : block instanceof AzureDragonAltarBlock ? "raiju" : "bifang";
        Component name = Component.translatable("entity.animalfolklore." + mid);
        var state = accessor.getBlockState();
        if (state.hasProperty(com.example.animalfolklore.midboss.MidbossLair.LAIR)) {
            int stage = state.getValue(com.example.animalfolklore.midboss.MidbossLair.LAIR);
            if (stage == com.example.animalfolklore.midboss.MidbossLair.RESTING) {
                int today = (int) ((accessor.getLevel().getGameTime() / 24000L) % 64L);
                int passed = (today - state.getValue(com.example.animalfolklore.midboss.MidbossLair.LAIR_DAY) + 64) % 64;
                int left = Math.max(1, com.example.animalfolklore.midboss.MidbossLair.REST_DAYS - passed);
                tooltip.add(Component.translatable("jade.animalfolklore.midboss.resting", name, left).withStyle(ChatFormatting.DARK_GRAY));
            } else {
                tooltip.add(Component.translatable(stage == com.example.animalfolklore.midboss.MidbossLair.AWAKE
                        ? "jade.animalfolklore.midboss.awake" : "jade.animalfolklore.midboss.ready", name).withStyle(ChatFormatting.GOLD));
            }
        }
    }

    @Override
    public Identifier getUid() {
        return UID;
    }
}
