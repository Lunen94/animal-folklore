package com.example.animalfolklore.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;

/**
 * 햇빛에 타는 몹 (바닐라 좀비·스켈레톤과 같은 기준): 낮이고, 눈높이 밝기가 0.5보다 밝고, 하늘이 보이고, 물·비·눈 속이 아니면
 * 가끔(밝을수록 자주) 8초 동안 불붙는다. 머리에 쓴 것이 있으면 대신 그것이 닳는다.
 * 불에 타지 않는 몹(도깨비불 등)은 불 대신 같은 때에 1씩 다친다. 이름표를 붙였거나 구조물에 놓인 몹도 똑같이 탄다 (사라지지는 않는다).
 */
public final class SunBurn {
    private SunBurn() {}

    /** 바닐라 Mob#isSunBurnTick 과 같은 판정. */
    public static boolean isSunBurnTick(Mob m) {
        if (!(m.level() instanceof ServerLevel level) || level.dimensionType().hasFixedTime() || level.getSkyDarken() >= 4) return false;
        float br = m.getLightLevelDependentMagicValue();
        BlockPos eye = BlockPos.containing(m.getX(), m.getEyeY(), m.getZ());
        boolean wet = m.isInWaterOrRain() || m.isInPowderSnow || m.wasInPowderSnow;
        return br > 0.5f && m.getRandom().nextFloat() * 30.0f < (br - 0.4f) * 2.0f && !wet && level.canSeeSky(eye);
    }

    /** 몹의 틱마다 부른다. */
    public static void tick(Mob m) {
        if (!m.isAlive() || !(m.level() instanceof ServerLevel level) || !isSunBurnTick(m)) return;
        ItemStack head = m.getItemBySlot(EquipmentSlot.HEAD);
        if (!head.isEmpty()) {
            if (head.isDamageableItem()) {
                head.setDamageValue(head.getDamageValue() + m.getRandom().nextInt(2));
                if (head.getDamageValue() >= head.getMaxDamage()) {
                    m.onEquippedItemBroken(head.getItem(), EquipmentSlot.HEAD);
                    m.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
                }
            }
            return;
        }
        if (m.fireImmune()) {
            m.hurtServer(level, m.damageSources().magic(), 1.0f);
            level.sendParticles(ParticleTypes.SMOKE, m.getX(), m.getY() + m.getBbHeight() * 0.6, m.getZ(), 4, 0.2, 0.2, 0.2, 0.01);
        } else {
            m.igniteForSeconds(8.0f);
        }
    }
}
