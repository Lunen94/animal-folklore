package com.example.animalfolklore.entity;

import com.example.animalfolklore.registry.ModEntities;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.jetbrains.annotations.Nullable;

/**
 * 폴루드니차 (슬라브 설화, 한낮의 여인): 한낮의 들판에 나타나는 밭의 정령. 흰 긴 머리에 꽃 화관,
 * 찢어진 흰 신부 드레스, 손에 낫. 약한 몹으로, 밭을 망치는 것이 주된 해코지.
 * <ul>
 *   <li><b>정오 무렵</b>(마크 시간 5000~7000틱) 작물이 자라는 밭 근처에 나타난다 (플레이어 곁 32블록 안에 한 명).</li>
 *   <li>가까운 플레이어를 낫으로 벤다 (피해 4, 25% 확률로 시듦 1초).
 *       노릴 사람이 없으면 밭을 돌며 자란 작물을 베어 <b>새싹으로 되돌린다</b> (작물만 망치고 밭은 그대로).</li>
 *   <li>정오가 지나거나 1분 30초가 지나면 아지랑이처럼 사라진다 (드랍 없음).</li>
 *   <li>쓰러뜨리면 50% 확률로 피 묻은 낫.</li>
 * </ul>
 */
public class PoludnitsaEntity extends Monster {
    private static final int NOON_FROM = 5000, NOON_TO = 7000;
    private static final int LIFETIME = 1800;

    /** 사라지기까지 남은 틱 (한낮이 지나면 더 일찍 사라진다). */
    public int ticksLeft() {
        return Math.max(0, LIFETIME - this.tickCount);
    }
    private static final float WITHER_CHANCE = 0.25f;

    public PoludnitsaEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 8;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 24.0)
                .add(Attributes.ARMOR, 2.0)
                .add(Attributes.MOVEMENT_SPEED, 0.27)
                .add(Attributes.ATTACK_DAMAGE, 4.0)
                .add(Attributes.FOLLOW_RANGE, 16.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, false));
        this.goalSelector.addGoal(4, new RuinCropsGoal(this));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 10.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    private static boolean isNoon(Level level) {
        long t = level.getDayTime() % 24000L;
        return t >= NOON_FROM && t <= NOON_TO;
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit) {
            this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.8f, 1.2f);
            if (target instanceof LivingEntity living && this.random.nextFloat() < WITHER_CHANCE) {
                living.addEffect(new MobEffectInstance(MobEffects.WITHER, 20, 0), this);
            }
        }
        return hit;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        Level level = this.level();
        if (level.isClientSide()) {
            if (this.random.nextInt(5) == 0) {
                level.addParticle(ParticleTypes.WHITE_ASH, this.getRandomX(0.5), this.getRandomY(), this.getRandomZ(0.5), 0.0, 0.0, 0.0);
            }
            return;
        }
        if (this.tickCount > LIFETIME || (this.tickCount > 100 && !isNoon(level))) {
            this.vanish((ServerLevel) level);
        }
    }

    /** 아지랑이처럼 사라진다. */
    private void vanish(ServerLevel level) {
        level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY(0.5), this.getZ(), 20, 0.3, 0.8, 0.3, 0.02);
        level.sendParticles(ParticleTypes.WHITE_ASH, this.getX(), this.getY(0.5), this.getZ(), 30, 0.4, 0.9, 0.4, 0.02);
        this.playSound(SoundEvents.VEX_DEATH, 0.6f, 0.6f);
        this.discard();
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.VEX_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.VEX_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.VEX_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.75f;
    }

    // ---------------------------------------------------------------- 밭 망치기

    /** 자란 작물을 찾아가 낫으로 베어 새싹으로 되돌린다. */
    static class RuinCropsGoal extends Goal {
        private final PoludnitsaEntity mob;
        private @Nullable BlockPos crop;
        private int cooldown;

        RuinCropsGoal(PoludnitsaEntity mob) {
            this.mob = mob;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (this.mob.getTarget() != null) {
                return false;
            }
            if (--this.cooldown > 0) {
                return false;
            }
            this.cooldown = 20;
            this.crop = this.findCrop();
            return this.crop != null;
        }

        @Override
        public boolean canContinueToUse() {
            return this.crop != null && this.mob.getTarget() == null && isGrown(this.mob.level().getBlockState(this.crop));
        }

        @Override
        public void start() {
            if (this.crop != null) {
                this.mob.getNavigation().moveTo(this.crop.getX() + 0.5, this.crop.getY(), this.crop.getZ() + 0.5, 0.9);
            }
        }

        @Override
        public void stop() {
            this.crop = null;
            this.cooldown = 30;
        }

        @Override
        public void tick() {
            if (this.crop == null) {
                return;
            }
            this.mob.getLookControl().setLookAt(this.crop.getX() + 0.5, this.crop.getY() + 0.3, this.crop.getZ() + 0.5);
            if (this.mob.distanceToSqr(this.crop.getX() + 0.5, this.crop.getY(), this.crop.getZ() + 0.5) < 2.5 * 2.5) {
                Level level = this.mob.level();
                BlockState state = level.getBlockState(this.crop);
                if (state.getBlock() instanceof CropBlock block && isGrown(state)) {
                    this.mob.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
                    level.setBlock(this.crop, block.getStateForAge(0), 3);
                    if (level instanceof ServerLevel server) {
                        server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), this.crop.getX() + 0.5,
                                this.crop.getY() + 0.3, this.crop.getZ() + 0.5, 12, 0.3, 0.2, 0.3, 0.05);
                    }
                    this.mob.playSound(SoundEvents.CROP_BREAK, 1.0f, 0.8f);
                }
                this.crop = null;
            } else if (this.mob.getNavigation().isDone()) {
                this.start();
            }
        }

        private static boolean isGrown(BlockState state) {
            return state.getBlock() instanceof CropBlock block && block.getAge(state) > 0;
        }

        private @Nullable BlockPos findCrop() {
            BlockPos at = this.mob.blockPosition();
            BlockPos best = null;
            double bestDist = Double.MAX_VALUE;
            for (BlockPos p : BlockPos.betweenClosed(at.offset(-10, -3, -10), at.offset(10, 3, 10))) {
                if (isGrown(this.mob.level().getBlockState(p))) {
                    double d = p.distSqr(at);
                    if (d < bestDist) {
                        bestDist = d;
                        best = p.immutable();
                    }
                }
            }
            return best;
        }
    }

    // ---------------------------------------------------------------- 나타나기

    /** 정오에 작물이 자라는 밭 근처에 나타난다: 정오 동안 밭 곁에 있으면 한두 번 만난다. */
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 100 != 50
                || player.isCreative() || player.isSpectator()) {
            return;
        }
        ServerLevel level = (ServerLevel) player.level();
        if (level.dimension() != Level.OVERWORLD || level.getDifficulty() == Difficulty.PEACEFUL || !isNoon(level)) {
            return;
        }
        RandomSource random = player.getRandom();
        if (random.nextFloat() >= 0.05f) {
            return;
        }
        EntityType<PoludnitsaEntity> type = ModEntities.POLUDNITSA.get();
        if (!level.getEntitiesOfClass(PoludnitsaEntity.class, player.getBoundingBox().inflate(48.0), Entity::isAlive).isEmpty()) {
            return;
        }
        for (int attempt = 0; attempt < 24; attempt++) {
            int x = Mth.floor(player.getX()) + random.nextInt(49) - 24;
            int z = Mth.floor(player.getZ()) + random.nextInt(49) - 24;
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos pos = new BlockPos(x, y, z);
            // 작물 위(또는 바로 옆 밭)에 선다
            BlockState here = level.getBlockState(pos);
            BlockState below = level.getBlockState(pos.below());
            boolean field = here.getBlock() instanceof CropBlock || below.getBlock() instanceof CropBlock || below.is(Blocks.FARMLAND);
            if (!field || pos.distSqr(player.blockPosition()) < 8 * 8 || !level.canSeeSky(pos)) {
                continue;
            }
            if (level.noCollision(type.getSpawnAABB(x + 0.5, y, z + 0.5))) {
                PoludnitsaEntity mob = type.spawn(level, pos, EntitySpawnReason.EVENT);
                if (mob != null) {
                    level.sendParticles(ParticleTypes.CLOUD, mob.getX(), mob.getY(0.5), mob.getZ(), 15, 0.3, 0.8, 0.3, 0.02);
                }
                return;
            }
        }
    }
}
