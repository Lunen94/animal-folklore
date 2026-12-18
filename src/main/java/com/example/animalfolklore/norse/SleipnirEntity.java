package com.example.animalfolklore.norse;

import com.example.animalfolklore.kfolk.Kfolk;
import com.example.animalfolklore.registry.ModEffects;
import java.util.EnumSet;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.equine.AbstractHorse;

/**
 * 슬레이프니르 — 오딘이 타는 여덟 다리의 회색 말. 로키의 자식으로 형제 펜리르·요르문간드·헬처럼 중간보스급(체력 400 · 방어 14).
 * 따로 나오지 않고 오딘의 신전에서 오딘 곁에 서 있다. 오딘이 결투 중 체력 절반 아래가 되면 불러 올라탄다(그 전에는 다치지 않고, 아무도 탈 수 없다).
 * 오딘을 이기면 이긴 사람의 말이 된다(안장을 얹어 탄다). 매우 빠르고, 두 칸 높이를 그냥 오르며, 떨어져도 다치지 않는다. 불에 타지 않는다.
 * <b>차원 도약</b>: 주인이 타고 도약 키(기본 R)를 누르면 2초 뒤 어느 차원에서든 네더의 오딘 왕좌 앞으로 함께 건너간다(5분에 한 번).
 * 왕좌 곁에서 다시 쓰면 떠나온 자리로 돌아간다.
 */
public class SleipnirEntity extends AbstractHorse implements com.example.animalfolklore.kelite.EliteVisual {
    private static final int WARP_TICKS = 40, WARP_COOLDOWN = 6000;
    private @Nullable BlockPos throne;
    /** 돌아갈 자리: 차원(0 오버월드 · 1 네더 · 2 엔드), -1이면 없음. */
    private int backDim = -1;
    private BlockPos back = BlockPos.ZERO;
    private int warp;
    private long nextWarp;

    public SleipnirEntity(EntityType<? extends SleipnirEntity> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return AbstractHorse.createBaseHorseAttributes().add(Attributes.MAX_HEALTH, 500.0).add(Attributes.ARMOR, 12.0)
                .add(Attributes.ARMOR_TOUGHNESS, 4.0)
                .add(Attributes.MOVEMENT_SPEED, 0.42).add(Attributes.JUMP_STRENGTH, 1.1).add(Attributes.STEP_HEIGHT, 2.0).add(Attributes.SAFE_FALL_DISTANCE, 64.0);
    }

    public void setThrone(BlockPos pos) {
        this.throne = pos.immutable();
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (!this.isTamed() && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                && !(this.getFirstPassenger() instanceof OdinEntity odin && odin.dueling())) return false;   // 오딘이 결투 중 올라타기 전에는 다치지 않는다
        return super.hurtServer(level, source, amount);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!this.isTamed()) {
            Kfolk.tell(player, "sleipnir.refuse", ChatFormatting.GOLD);
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    private static int dimIndex(Level level) {
        return level.dimension() == Level.NETHER ? 1 : level.dimension() == Level.END ? 2 : 0;
    }

    /** 도약 키 (SleipnirWarpPayload). */
    public static void onWarpKey(ServerPlayer p) {
        if (!(p.getVehicle() instanceof SleipnirEntity s) || !s.isTamed() || s.getOwner() != p) return;
        if (s.throne == null) {
            Kfolk.tell(p, "sleipnir.no_throne", ChatFormatting.GRAY);
            return;
        }
        long now = p.level().getGameTime();
        if (now < s.nextWarp) {
            p.displayClientMessage(Component.translatable("message.animalfolklore.sleipnir.cooldown", (s.nextWarp - now + 19) / 20).withStyle(ChatFormatting.GRAY), true);
            return;
        }
        if (s.warp > 0) return;
        s.warp = s.wearsRunes() ? WARP_TICKS / 2 : WARP_TICKS;   // 룬 마갑: 귀환의 룬이 박혀 있어 절반 만에 뛴다
        s.playSound(SoundEvents.HORSE_ANGRY, 1.5f, 0.6f);
        Kfolk.tell(p, "sleipnir.warp_start", ChatFormatting.AQUA);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        // 룬 마갑: 안장 주머니(15칸)가 생긴다. 마갑을 벗기면 주머니가 닫히며 안에 든 것은 땅에 떨어진다
        if (!this.level().isClientSide() && this.inventory.getContainerSize() != this.getInventorySize()) this.resizeBag();
        // 룬 마갑: 탄 사람에게 저항 I, 슬레이프니르는 떨어져도 다치지 않음 (아래 causeFallDamage)
        if (this.tickCount % 20 == 0 && this.wearsRunes() && this.getFirstPassenger() instanceof net.minecraft.world.entity.LivingEntity r) {
            r.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.RESISTANCE, 60, 0, true, false, true));
        }
        if (this.warp <= 0 || !(this.level() instanceof ServerLevel level)) return;
        if (!(this.getFirstPassenger() instanceof ServerPlayer rider) || this.getOwner() != rider) {
            this.warp = 0;
            return;
        }
        this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, this.getX(), this.getY() + 1.0, this.getZ(), 12, 0.7, 0.8, 0.7, 0.05);
        if (--this.warp > 0) return;
        this.nextWarp = level.getGameTime() + (this.wearsRunes() ? WARP_COOLDOWN / 5 : WARP_COOLDOWN);   // 룬 마갑: 다시 뛰기까지 5분 → 1분
        ServerLevel nether = level.getServer().getLevel(Level.NETHER);
        if (nether == null || this.throne == null) return;
        boolean home = level.dimension() == Level.NETHER && this.blockPosition().closerThan(this.throne, 48.0);
        ServerLevel dest;
        BlockPos to;
        if (home && this.backDim >= 0) {
            dest = level.getServer().getLevel(this.backDim == 1 ? Level.NETHER : this.backDim == 2 ? Level.END : Level.OVERWORLD);
            to = this.back;
            this.backDim = -1;
        } else {
            this.backDim = dimIndex(level);
            this.back = this.blockPosition();
            dest = nether;
            to = this.throne.south(3);
        }
        if (dest == null) return;
        java.util.UUID id = this.getUUID();
        rider.stopRiding();
        rider.teleportTo(dest, to.getX() + 0.5, to.getY(), to.getZ() + 0.5, java.util.Set.of(), 180.0f, 0.0f, true);
        this.teleportTo(dest, to.getX() + 0.5, to.getY(), to.getZ() + 0.5, java.util.Set.of(), 180.0f, 0.0f, true);
        Entity moved = dest.getEntity(id);
        if (moved != null) rider.startRiding(moved);
        dest.sendParticles(ParticleTypes.REVERSE_PORTAL, to.getX() + 0.5, to.getY() + 1.0, to.getZ() + 0.5, 40, 0.8, 1.0, 0.8, 0.1);
        dest.playSound(null, to, SoundEvents.ENDERMAN_TELEPORT, SoundSource.NEUTRAL, 1.0f, 0.6f);
        Kfolk.tell(rider, home ? "sleipnir.back" : "sleipnir.arrive", ChatFormatting.AQUA);
    }

    @Override
    public void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putBoolean("HasThrone", this.throne != null);
        if (this.throne != null) {
            out.putInt("ThroneX", this.throne.getX());
            out.putInt("ThroneY", this.throne.getY());
            out.putInt("ThroneZ", this.throne.getZ());
        }
        out.putInt("BackDim", this.backDim);
        out.putInt("BackX", this.back.getX());
        out.putInt("BackY", this.back.getY());
        out.putInt("BackZ", this.back.getZ());
        var bag = out.list("Bag", net.minecraft.world.ItemStackWithSlot.CODEC);   // 룬 마갑 안장 주머니
        for (int i = 0; i < this.inventory.getContainerSize(); i++) {
            net.minecraft.world.item.ItemStack it = this.inventory.getItem(i);
            if (!it.isEmpty()) bag.add(new net.minecraft.world.ItemStackWithSlot(i, it));
        }
    }

    @Override
    public void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        this.throne = in.getBooleanOr("HasThrone", false) ? new BlockPos(in.getIntOr("ThroneX", 0), in.getIntOr("ThroneY", 64), in.getIntOr("ThroneZ", 0)) : null;
        this.backDim = in.getIntOr("BackDim", -1);
        this.back = new BlockPos(in.getIntOr("BackX", 0), in.getIntOr("BackY", 64), in.getIntOr("BackZ", 0));
        this.createInventory();
        for (net.minecraft.world.ItemStackWithSlot it : in.listOrEmpty("Bag", net.minecraft.world.ItemStackWithSlot.CODEC)) {
            if (it.isValidInContainer(this.inventory.getContainerSize())) this.inventory.setItem(it.slot(), it.stack());
        }
    }

    @Override
    public boolean visualFlag() {
        return this.isSaddled();
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return null;
    }

    @Override
    public boolean removeWhenFarAway(double d) {
        return false;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.HORSE_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.HORSE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.HORSE_DEATH;
    }

    /** 룬 마갑을 걸쳤는가. */
    public boolean wearsRunes() {
        return this.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.BODY).is(com.example.animalfolklore.kelite.KeliteRegistry.SLEIPNIR_RUNE_BARDING.get());
    }

    @Override
    public boolean causeFallDamage(double distance, float mult, net.minecraft.world.damagesource.DamageSource source) {
        return !this.wearsRunes() && super.causeFallDamage(distance, mult, source);
    }

    /** 룬 마갑을 걸치면 노새처럼 5줄 주머니 (15칸). */
    @Override
    public int getInventoryColumns() {
        return this.wearsRunes() ? 5 : 0;
    }

    private void resizeBag() {
        int keep = this.getInventorySize();
        if (this.inventory.getContainerSize() > keep && this.level() instanceof ServerLevel level) {
            for (net.minecraft.server.level.ServerPlayer pl : level.players()) {   // 열린 말 창은 닫는다 (옛 주머니에 넣는 것을 막음)
                if (pl.containerMenu instanceof net.minecraft.world.inventory.HorseInventoryMenu) pl.closeContainer();
            }
            for (int i = keep; i < this.inventory.getContainerSize(); i++) {
                net.minecraft.world.item.ItemStack it = this.inventory.removeItemNoUpdate(i);
                if (!it.isEmpty()) this.spawnAtLocation(level, it);
            }
        }
        this.createInventory();
    }
}
