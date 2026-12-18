package com.example.animalfolklore.legend;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** 트롤이 던지는 바윗덩이: 맞으면 피해 9 + 밀쳐냄. 블록은 부수지 않는다. */
public class TrollBoulder extends ThrowableItemProjectile {
    /** 약패턴 피해에 곱하는 값 (로크의 바위 셋은 0.5) */
    public float damageScale = 1.0f;

    public TrollBoulder(EntityType<? extends TrollBoulder> type, Level level) {
        super(type, level);
    }

    public TrollBoulder(Level level, LivingEntity owner) {
        super(LegendRegistry.TROLL_BOULDER.get(), owner, level, new ItemStack(Items.MOSSY_COBBLESTONE));
    }

    @Override
    protected Item getDefaultItem() {
        return Items.MOSSY_COBBLESTONE;
    }

    @Override
    protected double getDefaultGravity() {
        return 0.05;
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        if (!(this.level() instanceof ServerLevel level) || hit.getEntity() == this.getOwner()) return;
        float dmg = (this.getOwner() instanceof net.minecraft.world.entity.Mob m ? com.example.animalfolklore.combat.Patterns.weak(m) : 5.0f) * this.damageScale;
        if (hit.getEntity().hurtServer(level, this.damageSources().thrown(this, this.getOwner()), dmg) && hit.getEntity() instanceof LivingEntity l) {
            Vec3 push = this.getDeltaMovement().multiply(1, 0, 1).normalize();
            double k = 0.35 + this.random.nextDouble() * 0.6;   // 2~6블록 밀침
            l.push(push.x * k, 0.3, push.z * k);
            l.hurtMarked = true;
        }
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (this.level() instanceof ServerLevel level) {
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MOSSY_COBBLESTONE.defaultBlockState()),
                    this.getX(), this.getY(), this.getZ(), 25, 0.3, 0.3, 0.3, 0.1);
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.STONE_BREAK, SoundSource.HOSTILE, 1.5f, 0.6f);
            this.discard();
        }
    }
}
