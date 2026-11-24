package com.example.animalfolklore.sea;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 핀코야 (칠레 칠로에 설화): 바다의 여성 정령. 바닷가에서 춤을 추는데, <b>바다를 보고 추면 풍어</b>, <b>뭍을 보고 추면 흉어</b>.
 * <ul>
 *   <li>해변·돌 해안에서 <b>새벽이나 해 질 녘</b>에 가끔 물가에 나타나 1분 동안 춤춘다 (우호, 다치지 않는다).</li>
 *   <li>바다를 보고 추면(4번 중 3번): 15초마다 앞바다에 물고기 떼(고등어·삼치·대하·가리비·대구·연어)가 몰려오고
 *       바다 바닥에 키조개·전복이 생긴다. 춤이 끝나면 곁의 사람에게 행운 10분 (낚시가 잘 된다).
 *       간단한 농작물 모드가 있으면 생멸치·생새우도 풍족해진다 ({@link PincoyaFarmingCompat}).</li>
 *   <li>뭍을 보고 추면: 곁의 물고기가 달아나고, 곁의 사람에게 불운 5분.</li>
 *   <li>때리면 춤을 멈추고 물거품이 되어 사라진다 (축복도 없다).</li>
 * </ul>
 */
public class PincoyaEntity extends PathfinderMob {
    private static final EntityDataAccessor<Boolean> DATA_SEAWARD = SynchedEntityData.defineId(PincoyaEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_DANCE = SynchedEntityData.defineId(PincoyaEntity.class, EntityDataSerializers.INT);
    public static final int DANCE_TICKS = 1200;
    private static final int PULSE = 300;
    private float seaYaw;

    public PincoyaEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setInvulnerable(false);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 20.0).add(Attributes.MOVEMENT_SPEED, 0.2);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_SEAWARD, true);
        builder.define(DATA_DANCE, 0);
    }

    public boolean isSeaward() {
        return this.entityData.get(DATA_SEAWARD);
    }

    public int getDance() {
        return this.entityData.get(DATA_DANCE);
    }

    @Override
    public boolean removeWhenFarAway(double dist) {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.getEntity() instanceof Player || source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            this.vanish(level);
        }
        return false;
    }

    private void vanish(ServerLevel level) {
        level.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + 1.0, this.getZ(), 60, 0.5, 0.8, 0.5, 0.2);
        level.sendParticles(ParticleTypes.BUBBLE_POP, this.getX(), this.getY() + 1.0, this.getZ(), 40, 0.4, 0.8, 0.4, 0.05);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_SPLASH, SoundSource.NEUTRAL, 1.0f, 1.4f);
        this.discard();
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        int t = this.getDance() + 1;
        this.entityData.set(DATA_DANCE, t);
        if (t == 1) this.seaYaw = this.findSeaYaw(level);
        float face = this.isSeaward() ? this.seaYaw : this.seaYaw + 180.0f;
        float yaw = face + Mth.sin(t * 0.07f) * 35.0f;
        this.setYRot(yaw);
        this.setYBodyRot(yaw);
        this.setYHeadRot(yaw);
        this.setDeltaMovement(this.getDeltaMovement().multiply(0, 1, 0));
        if (t % 20 == 0) {
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 1.2f, 0.8f + this.random.nextFloat() * 0.6f);
        }
        if (t < DANCE_TICKS && t % PULSE == 0) {
            if (this.isSeaward()) this.bounty(level); else this.dearth(level);
        }
        if (t == DANCE_TICKS) {
            for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(32.0))) {
                p.addEffect(new MobEffectInstance(this.isSeaward() ? MobEffects.LUCK : MobEffects.UNLUCK, this.isSeaward() ? 12000 : 6000, 0));
                if (this.isSeaward()) PincoyaFarmingCompat.bless(p, level);
                if (p instanceof ServerPlayer sp) {
                    sp.displayClientMessage(Component.translatable(this.isSeaward() ? "message.animalfolklore.pincoya.bounty" : "message.animalfolklore.pincoya.dearth"), true);
                }
            }
        }
        if (t > DANCE_TICKS + 60) this.vanish(level);
    }

    /** 바다 쪽 방향 (가장 물이 많은 쪽). */
    private float findSeaYaw(ServerLevel level) {
        double sx = 0, sz = 0;
        for (int dx = -10; dx <= 10; dx += 2) {
            for (int dz = -10; dz <= 10; dz += 2) {
                BlockPos p = BlockPos.containing(this.getX() + dx, level.getSeaLevel() - 1, this.getZ() + dz);
                if (level.getFluidState(p).is(FluidTags.WATER)) { sx += dx; sz += dz; }
            }
        }
        if (sx == 0 && sz == 0) return this.getYRot();
        return (float) (Mth.atan2(sz, sx) * Mth.RAD_TO_DEG) - 90.0f;
    }

    private BlockPos seaSpot(ServerLevel level, double minR, double maxR) {
        for (int i = 0; i < 16; i++) {
            float a = (this.seaYaw + 90.0f + (this.random.nextFloat() - 0.5f) * 90.0f) * Mth.DEG_TO_RAD;
            double r = minR + this.random.nextDouble() * (maxR - minR);
            int x = Mth.floor(this.getX() + Math.cos(a) * r), z = Mth.floor(this.getZ() + Math.sin(a) * r);
            int floor = level.getHeight(Heightmap.Types.OCEAN_FLOOR, x, z);
            BlockPos at = new BlockPos(x, floor, z);
            if (level.getFluidState(at).is(FluidTags.WATER)) return at;
        }
        return null;
    }

    /** 풍어: 물고기 떼가 몰려오고 바닥에 조개가 생긴다. */
    private void bounty(ServerLevel level) {
        List<EntityType<? extends Mob>> fish = List.of(SeaRegistry.MACKEREL.get(), SeaRegistry.SPANISH_MACKEREL.get(), SeaRegistry.PRAWN.get(),
                SeaRegistry.SCALLOP.get(), EntityType.COD, EntityType.SALMON);
        for (int school = 0; school < 2; school++) {
            BlockPos at = this.seaSpot(level, 6, 18);
            if (at == null) continue;
            EntityType<? extends Mob> type = fish.get(this.random.nextInt(fish.size()));
            int n = 3 + this.random.nextInt(4);
            for (int i = 0; i < n; i++) {
                BlockPos p = at.offset(this.random.nextInt(3) - 1, 1 + this.random.nextInt(2), this.random.nextInt(3) - 1);
                if (level.getFluidState(p).is(FluidTags.WATER)) type.spawn(level, p, EntitySpawnReason.MOB_SUMMONED);
            }
            level.sendParticles(ParticleTypes.BUBBLE_COLUMN_UP, at.getX() + 0.5, at.getY() + 2, at.getZ() + 0.5, 30, 1.0, 1.0, 1.0, 0.1);
        }
        for (int i = 0; i < 3; i++) {
            BlockPos at = this.seaSpot(level, 4, 14);
            if (at == null) continue;
            var block = this.random.nextBoolean() ? SeaRegistry.PEN_SHELL.get() : SeaRegistry.ABALONE.get();
            var state = block.defaultBlockState().setValue(ShellfishBlock.FACING, Direction.Plane.HORIZONTAL.getRandomDirection(this.random));
            if (level.getBlockState(at).is(Blocks.WATER) && state.canSurvive(level, at)) level.setBlockAndUpdate(at, state);
        }
        PincoyaFarmingCompat.leap(this, level, this.seaSpot(level, 5, 10));   // 간단한 농작물 모드가 있으면 생멸치·생새우도 튀어 오른다
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, this.getX(), this.getY() + 1.2, this.getZ(), 12, 0.6, 0.6, 0.6, 0.0);
    }

    /** 흉어: 곁의 물고기가 달아나 사라진다. */
    private void dearth(ServerLevel level) {
        for (AbstractFish f : level.getEntitiesOfClass(AbstractFish.class, this.getBoundingBox().inflate(24.0))) {
            if (f.fromBucket() || f.isPersistenceRequired()) continue;
            level.sendParticles(ParticleTypes.BUBBLE, f.getX(), f.getY(), f.getZ(), 6, 0.2, 0.2, 0.2, 0.05);
            f.discard();
        }
        level.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + 1.2, this.getZ(), 12, 0.6, 0.6, 0.6, 0.0);
    }

    // ------------------------------------------------------------------ 나타나기

    private static final int CHECK = 200;

    /** 해변에서 새벽(23000~1000)·해 질 녘(12000~13500)에 플레이어 곁 물가에 나타난다. 그 시간에 바닷가에 있으면 하루에 약 35%. */
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % CHECK != 0 || player.isSpectator()) return;
        ServerLevel level = (ServerLevel) player.level();
        if (level.dimension() != Level.OVERWORLD) return;
        long time = Math.floorMod(level.getDayTime(), 24000L);
        boolean dawn = time >= 23000 || time < 1000, dusk = time >= 12000 && time < 13500;
        if (!dawn && !dusk) return;
        BlockPos at = player.blockPosition();
        if (!level.getBiome(at).is(BiomeTags.IS_BEACH) && !level.getBiome(at).is(net.minecraft.world.level.biome.Biomes.STONY_SHORE)) return;
        if (player.getRandom().nextFloat() >= 0.02f) return;
        if (!level.getEntitiesOfClass(PincoyaEntity.class, player.getBoundingBox().inflate(128.0)).isEmpty()) return;
        for (int attempt = 0; attempt < 20; attempt++) {
            double a = player.getRandom().nextDouble() * Math.PI * 2, r = 8 + player.getRandom().nextDouble() * 12;
            int x = Mth.floor(player.getX() + Math.cos(a) * r), z = Mth.floor(player.getZ() + Math.sin(a) * r);
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos p = new BlockPos(x, y, z);
            if (!level.getFluidState(p.below()).isEmpty() || !level.getBlockState(p).isAir()) continue;
            boolean shore = false;
            for (Direction d : Direction.Plane.HORIZONTAL) {
                if (level.getFluidState(p.below().relative(d, 2)).is(FluidTags.WATER)) { shore = true; break; }
            }
            if (!shore) continue;
            PincoyaEntity e = SeaMobs.PINCOYA.get().create(level, EntitySpawnReason.EVENT);
            if (e == null) return;
            e.setPos(x + 0.5, y, z + 0.5);
            e.entityData.set(DATA_SEAWARD, player.getRandom().nextFloat() < 0.75f);
            level.addFreshEntity(e);
            level.sendParticles(ParticleTypes.SPLASH, x + 0.5, y + 1, z + 0.5, 50, 0.5, 0.8, 0.5, 0.2);
            return;
        }
    }
}
