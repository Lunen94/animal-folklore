package com.example.animalfolklore.compat.jade;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.effect.BleedingEffect;
import com.example.animalfolklore.effect.ParalysisEffect;
import com.example.animalfolklore.entity.AzureDragonEntity;
import com.example.animalfolklore.entity.BlackTortoiseEntity;
import com.example.animalfolklore.entity.BossEffects;
import com.example.animalfolklore.entity.VermilionBirdEntity;
import com.example.animalfolklore.entity.WhiteTigerEntity;
import com.example.animalfolklore.registry.ModEffects;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/** 출혈·마비 겹, 기절, 기절 면역, 약화(보스). 서버에서 값을 받아 보여 준다. */
public enum StatusProvider implements IEntityComponentProvider, IServerDataProvider<EntityAccessor> {
    INSTANCE;

    private static final Identifier UID = AnimalFolklore.id("status");
    private static final String KEY = "afStatus";

    static boolean isBoss(Entity e) {
        return e instanceof VermilionBirdEntity || e instanceof AzureDragonEntity || e instanceof WhiteTigerEntity
                || e instanceof BlackTortoiseEntity || e instanceof com.example.animalfolklore.qilin.QilinEntity;
    }

    @Override
    public void appendServerData(CompoundTag data, EntityAccessor accessor) {
        if (!(accessor.getEntity() instanceof LivingEntity living)) {
            return;
        }
        CompoundTag tag = new CompoundTag();
        MobEffectInstance bleed = living.getEffect(ModEffects.BLEEDING);
        if (bleed != null) {
            tag.putInt("bleed", bleed.getAmplifier() + 1);
            tag.putInt("bleedT", bleed.getDuration());
        }
        MobEffectInstance para = living.getEffect(ModEffects.PARALYSIS);
        if (para != null) {
            tag.putInt("para", para.getAmplifier() + 1);
        }
        MobEffectInstance stun = living.getEffect(ModEffects.STUN);
        if (stun != null) {
            tag.putInt("stun", stun.getDuration());
        }
        MobEffectInstance blind = living.getEffect(ModEffects.BLINDFOLD);
        if (blind != null) {
            tag.putInt("blind", blind.getDuration());
        }
        if (isBoss(living)) {
            int immune = BossEffects.ccImmuneTicks(living);
            if (immune > 0 && stun == null) {
                tag.putInt("immune", immune);
            }
            MobEffectInstance weak = living.getEffect(MobEffects.WEAKNESS);
            if (weak != null) {
                tag.putInt("weak", Math.min(21, 7 * (weak.getAmplifier() + 1)));
            }
        }
        if (!tag.isEmpty()) {
            data.put(KEY, tag);
        }
    }

    @Override
    public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
        CompoundTag tag = accessor.getServerData().getCompoundOrEmpty(KEY);
        if (tag.isEmpty()) {
            return;
        }
        int bleed = tag.getIntOr("bleed", 0);
        if (bleed > 0) {
            tooltip.add(Component.translatable("jade.animalfolklore.bleeding", bleed, BleedingEffect.MAX_STACKS,
                    seconds(tag.getIntOr("bleedT", 0))).withStyle(ChatFormatting.RED));
        }
        int para = tag.getIntOr("para", 0);
        if (para > 0) {
            tooltip.add(Component.translatable("jade.animalfolklore.paralysis", para, ParalysisEffect.MAX_STACKS)
                    .withStyle(ChatFormatting.YELLOW));
        }
        int stun = tag.getIntOr("stun", 0);
        if (stun > 0) {
            tooltip.add(Component.translatable("jade.animalfolklore.stun", seconds(stun)).withStyle(ChatFormatting.GOLD));
        }
        int blind = tag.getIntOr("blind", 0);
        if (blind > 0) {
            tooltip.add(Component.translatable("jade.animalfolklore.blindfold", seconds(blind)).withStyle(ChatFormatting.DARK_PURPLE));
        }
        int immune = tag.getIntOr("immune", 0);
        if (immune > 0) {
            tooltip.add(Component.translatable("jade.animalfolklore.cc_immune", seconds(immune)).withStyle(ChatFormatting.GRAY));
        }
        int weak = tag.getIntOr("weak", 0);
        if (weak > 0) {
            tooltip.add(Component.translatable("jade.animalfolklore.weakened", weak).withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    static String seconds(int ticks) {
        return Integer.toString((ticks + 19) / 20);
    }

    @Override
    public Identifier getUid() {
        return UID;
    }
}
