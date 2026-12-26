package com.example.animalfolklore.norse;

import com.example.animalfolklore.gear.DamageRules;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * 던진 궁니르: 곧게 날아가 맞은 것에 고정 피해({@link #DAMAGE} + 마법부여)를 주고, 맞히거나 벽에 박히거나 멀어지면 주인 손으로 돌아온다.
 * 주인이 죽거나 떠났으면 그 자리에 사라지지 않는 아이템으로 떨어진다. 움직임은 서버가 정하고 클라이언트는 받은 자리만 그린다.
 */
public class GungnirProjectile extends ThrowableItemProjectile {
    public static final float DAMAGE = 15.0f;
    private static final double SPEED = 2.8, RANGE = 64.0;
    private static final int STUCK_TICKS = 5;
    private boolean returning;
    private int stuck, back;
    /** 던질 때 들고 있던 칸. */
    private int slot = -1;
    private Vec3 origin;

    public GungnirProjectile(EntityType<? extends GungnirProjectile> type, Level level) {
        super(type, level);
        this.returning = true;   // 저장했다 불러온 창은 곧바로 돌아간다
    }

    public GungnirProjectile(Level level, LivingEntity owner, ItemStack stack, int slot) {
        super(NorseRegistry.GUNGNIR_THROWN.get(), owner, level, stack);
        this.slot = slot;
        this.origin = this.position();
        Vec3 look = owner.getLookAngle();
        this.setDeltaMovement(look.scale(SPEED));
        this.face(look);
    }

    private void face(Vec3 d) {
        this.setYRot((float) Math.toDegrees(Math.atan2(d.x, d.z)));
        this.setXRot((float) Math.toDegrees(Math.atan2(d.y, Math.sqrt(d.x * d.x + d.z * d.z))));
        this.yRotO = this.getYRot();
        this.xRotO = this.getXRot();
    }

    /** 던진·쏜 사람이 타고 있는 동물은 지나간다. */
    @Override
    protected boolean canHitEntity(net.minecraft.world.entity.Entity target) {
        return super.canHitEntity(target) && !com.example.animalfolklore.entity.Allies.sharesMount(this.getOwner(), target);
    }

    @Override
    protected Item getDefaultItem() {
        return NorseRegistry.GUNGNIR.get();
    }

    @Override
    protected double getDefaultGravity() {
        return 0.0;
    }

    @Override
    public void tick() {
        this.baseTick();
        if (!(this.level() instanceof ServerLevel level)) {
            this.level().addParticle(ParticleTypes.END_ROD, this.getX(), this.getY(), this.getZ(), 0.0, 0.0, 0.0);
            return;
        }
        if (this.returning) {
            this.comeBack(level);
            return;
        }
        if (this.stuck > 0) {
            if (--this.stuck == 0) this.turnBack(level);
            return;
        }
        HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (hit.getType() == HitResult.Type.MISS) {
            this.setPos(this.position().add(this.getDeltaMovement()));
            if (this.origin == null || this.position().distanceToSqr(this.origin) > RANGE * RANGE || this.tickCount > 60) this.turnBack(level);
            return;
        }
        this.setPos(hit.getLocation());
        if (hit instanceof EntityHitResult e) {
            this.strike(level, e.getEntity());
            this.turnBack(level);
        } else {
            this.setDeltaMovement(Vec3.ZERO);
            this.stuck = STUCK_TICKS;
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.TRIDENT_HIT_GROUND, SoundSource.PLAYERS, 1.0f, 1.0f);
        }
    }

    private void strike(ServerLevel level, Entity target) {
        Entity owner = this.getOwner();
        float amount = DAMAGE + (target instanceof LivingEntity l ? DamageRules.enchantBonus(level, this.getItem(), l) : 0.0f);
        target.hurtServer(level, DamageRules.source(level, DamageRules.GUNGNIR_THROW, this, owner == null ? this : owner), amount);
        level.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY(), this.getZ(), 16, 0.2, 0.2, 0.2, 0.12);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), com.example.animalfolklore.registry.ModSounds.GUNGNIR_HIT.get(), SoundSource.PLAYERS, 1.2f, 1.1f);
    }

    private void turnBack(ServerLevel level) {
        this.returning = true;
        this.noPhysics = true;
        this.setDeltaMovement(Vec3.ZERO);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), com.example.animalfolklore.registry.ModSounds.GUNGNIR_RETURN.get(), SoundSource.PLAYERS, 1.5f, 1.0f);
    }

    private void comeBack(ServerLevel level) {
        if (!(this.getOwner() instanceof Player p) || !p.isAlive() || p.isSpectator() || p.level() != level) {
            this.drop(level);
            return;
        }
        this.back++;
        Vec3 to = p.getEyePosition().subtract(0.0, 0.4, 0.0).subtract(this.position());
        double speed = Math.min(3.5, 0.8 + this.back * 0.12);   // 갈수록 빨라져 달아나는 주인도 따라잡는다
        if (to.length() > speed + 1.0) {
            this.setPos(this.position().add(to.normalize().scale(speed)));
            return;
        }
        ItemStack stack = this.getItem().copy();
        this.discard();
        if (this.slot >= 0 && this.slot < 36 && p.getInventory().getItem(this.slot).isEmpty()) p.getInventory().setItem(this.slot, stack);
        else if (!p.getInventory().add(stack) && !stack.isEmpty()) p.drop(stack, false);
        level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.6f, 0.8f);
    }

    private void drop(ServerLevel level) {
        ItemEntity item = new ItemEntity(level, this.getX(), Math.max(this.getY(), level.getMinY() + 1), this.getZ(), this.getItem().copy());
        item.setUnlimitedLifetime();
        item.setGlowingTag(true);
        level.addFreshEntity(item);
        this.discard();
    }
}
