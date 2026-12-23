package com.example.animalfolklore.combat;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.Level;

/** 보이기만 하는 번개: 바닐라 번개 줄기와 똑같이 그리지만 온 세상에 울리는 천둥, 하늘 번쩍임, 불, 피해가 없다. 가까이서만 들리는 작은 소리를 낸다. */
public class QuietBolt extends LightningBolt {
    public QuietBolt(EntityType<? extends QuietBolt> type, Level level) {
        super(type, level);
        this.setVisualOnly(true);
    }

    @Override
    public void tick() {
        // 바닐라 tick 을 부르지 않는다: 천둥(음량 10000)과 하늘 번쩍임이 거기서 나온다
        if (this.level().isClientSide()) {
            if (this.tickCount % 3 == 0) this.seed = this.random.nextLong();
            if (this.tickCount == 1) {
                this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 0.7f, 1.3f + this.random.nextFloat() * 0.3f, false);
                for (int i = 0; i < 12; i++) {
                    this.level().addParticle(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY() + 0.2, this.getZ(),
                            (this.random.nextDouble() - 0.5) * 1.2, this.random.nextDouble() * 0.8, (this.random.nextDouble() - 0.5) * 1.2);
                }
            }
        } else if (this.tickCount > 7) {
            this.discard();
        }
    }
}
