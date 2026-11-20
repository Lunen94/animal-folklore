package com.example.animalfolklore.effect;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** 속박: 덩굴·촉수·뱀 몸에 감겨 걷지도 뛰지도 못한다 (공격·아이템 사용은 된다). */
public class BindingEffect extends MobEffect {
    public BindingEffect() {
        super(MobEffectCategory.HARMFUL, 0x4E7A2A);
        this.addAttributeModifier(Attributes.MOVEMENT_SPEED, AnimalFolklore.id("binding_speed"), -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        this.addAttributeModifier(Attributes.JUMP_STRENGTH, AnimalFolklore.id("binding_jump"), -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        this.addAttributeModifier(Attributes.WATER_MOVEMENT_EFFICIENCY, AnimalFolklore.id("binding_swim"), -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % 5 == 0;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        level.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, entity.getX(), entity.getY() + entity.getBbHeight() * 0.5, entity.getZ(), 3, 0.3, 0.4, 0.3, 0);
        // 물속에서도 떠밀려 가지 않게
        entity.setDeltaMovement(entity.getDeltaMovement().multiply(0.2, entity.isInWater() ? 0.2 : 1.0, 0.2));
        return true;
    }
}
