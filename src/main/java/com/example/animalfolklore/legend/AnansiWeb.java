package com.example.animalfolklore.legend;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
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

/** 아난시가 쏘는 거미줄 뭉치: 맞은 자리 발밑에 잠깐 거미줄을 치고(8초 뒤 걷힘), 맞으면 구속 III 3초. */
public class AnansiWeb extends ThrowableItemProjectile {
    public AnansiWeb(EntityType<? extends AnansiWeb> type, Level level) {
        super(type, level);
    }

    public AnansiWeb(Level level, LivingEntity owner) {
        super(LegendRegistry.ANANSI_WEB.get(), owner, level, new ItemStack(Items.COBWEB));
    }

    @Override
    protected Item getDefaultItem() {
        return Items.COBWEB;
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        if (hit.getEntity() instanceof LivingEntity l && hit.getEntity() != this.getOwner()) {
            l.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 2), this.getOwner() instanceof LivingEntity o ? o : null);
        }
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (!(this.level() instanceof ServerLevel level)) return;
        BlockPos at = BlockPos.containing(hit.getLocation());
        if (!level.getBlockState(at).isAir()) at = at.above();
        if (level.getBlockState(at).isAir() && this.getOwner() instanceof AnansiEntity a) {
            level.setBlockAndUpdate(at, Blocks.COBWEB.defaultBlockState());
            a.rememberWeb(at);
        }
        level.sendParticles(ParticleTypes.ITEM_COBWEB, this.getX(), this.getY(), this.getZ(), 10, 0.3, 0.3, 0.3, 0.05);
        this.discard();
    }
}
