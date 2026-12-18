package com.example.animalfolklore.entity;

import com.example.animalfolklore.registry.ModEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 장산범 - 산에 산다는 긴 흰 털의 괴물. 사람 소리를 흉내 내 사람을 꾀어낸다.
 * <ul>
 *   <li>적대. 체력 40, 방어 4. 산(초원·숲 고지·눈 비탈·봉우리·바람 부는 언덕)의 밤에 드물게 혼자 나온다.</li>
 *   <li>네 발로 아주 빠르게 달리고, 덮쳐 오며 할퀸다 (피해 6 + 출혈 3초).</li>
 *   <li><b>눈을 마주치면 멈칫한다</b>: 노리는 플레이어가 똑바로 보고 있으면 느려지고, 눈을 돌리면 다시 내달린다.</li>
 *   <li><b>숨어서 꾀기</b>: 덮치기 전엔 블록 뒤·등 뒤처럼 플레이어 눈에 안 띄는 곳을 골라 따라다니며 사람 소리를 낸다.
 *       소리를 낼 때마다 3블록씩 다가오고, 7블록 안이면 튀어 올라 덮친다. 들키면 다른 숨을 곳으로 옮긴다.</li>
 *   <li>드롭: 장산범의 흰 털 1~2 → 흰 털 망토 (칼바람 막이).</li>
 * </ul>
 */
public class JangsanbeomEntity extends Monster {
    private static final net.minecraft.resources.Identifier STARE_SLOW = com.example.animalfolklore.AnimalFolklore.id("jangsanbeom_stare");
    private int mimicCooldown = 40;
    /** 점프 덮치기 (약패턴 5초) / 목소리 홀림 (큰 패턴 1.3배): 숨소리 3초 — 그동안 눈을 1초 맞추면 취소, 아니면 눈가림·멀미 6초 뒤 일격 */
    private int pounceCd = 100, pounceLand, charmWind, charmLooked, charmStrike;
    private final com.example.animalfolklore.combat.Patterns.BigGate charmGate = new com.example.animalfolklore.combat.Patterns.BigGate(20, 5);
    /** 이 거리 안으로 들어와야 덮친다. 그 밖에서는 숨어서 소리만 낸다. */
    private static final double POUNCE_RANGE = 7.0;
    /** 숨어서 따라붙는 거리. 소리를 낼 때마다 조금씩 다가온다. */
    private double stalkDistance = 26.0;

    public JangsanbeomEntity(EntityType<? extends JangsanbeomEntity> type, Level level) {
        super(type, level);
        this.xpReward = 50;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 200.0)
                .add(Attributes.ARMOR, 8.0)
                .add(Attributes.ARMOR_TOUGHNESS, 2.0)
                .add(Attributes.MOVEMENT_SPEED, 0.38)
                .add(Attributes.ATTACK_DAMAGE, 14.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.5)
                .add(Attributes.FOLLOW_RANGE, 40.0)
                .add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new LeapAtTargetGoal(this, 0.45f));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.2, true));
        this.goalSelector.addGoal(5, new StalkGoal());
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));

    }

    /** 플레이어 눈에 내가 보이는가: 시야 60도 안이고, 블록에 가리지 않았다. */
    private boolean isSeenBy(Player player) {
        return this.isSeenFrom(player, this.getEyePosition()) || this.isSeenFrom(player, this.position().add(0.0, 0.3, 0.0));
    }

    private boolean isSeenFrom(Player player, Vec3 point) {
        Vec3 eye = player.getEyePosition();
        Vec3 to = point.subtract(eye);
        if (to.lengthSqr() > 64.0 * 64.0 || player.getViewVector(1.0f).dot(to.normalize()) < 0.5) {
            return false;   // 시야 밖(옆·뒤)
        }
        return !this.isBlocked(player, eye, point);
    }

    /** 두 점 사이를 블록이 가리는가. */
    private boolean isBlocked(Player player, Vec3 from, Vec3 to) {
        return this.level().clip(new net.minecraft.world.level.ClipContext(from, to, net.minecraft.world.level.ClipContext.Block.VISUAL,
                net.minecraft.world.level.ClipContext.Fluid.NONE, player)).getType() != net.minecraft.world.phys.HitResult.Type.MISS;
    }

    /** 7블록 안: 몸을 낮췄다가 튀어 올라 덮친다. */
    private void pounce(Player prey) {
        this.setTarget(prey);
        this.getNavigation().stop();
        Vec3 dir = prey.position().subtract(this.position());
        Vec3 flat = new Vec3(dir.x, 0.0, dir.z);
        double len = Math.max(0.1, flat.length());
        Vec3 leap = flat.scale(Math.min(1.6, 0.35 + len * 0.17) / len).add(0.0, 0.42 + Math.max(0.0, dir.y) * 0.08, 0.0);
        this.setDeltaMovement(leap);
        this.lookAt(prey, 180.0f, 180.0f);
        this.level().playSound(null, this.blockPosition(), com.example.animalfolklore.registry.ModSounds.JANGSANBEOM_SCREAM.get(),
                SoundSource.HOSTILE, 1.4f, 1.15f);
    }

    private void combatSkills(ServerLevel level, LivingEntity t, boolean watched) {
        if (this.pounceLand > 0 && --this.pounceLand < 15 && this.onGround() && this.distanceToSqr(t) < 2.5 * 2.5) {
            this.pounceLand = 0;
            if (com.example.animalfolklore.combat.Patterns.hitWeak(level, this, t)) com.example.animalfolklore.effect.BleedingEffect.apply(t, 60, this);
        }
        if (this.charmStrike > 0) {   // 홀린 상대에게 다가가 일격
            if (--this.charmStrike == 0 && this.distanceToSqr(t) < 10 * 10) {
                if (t instanceof Player pl) this.pounce(pl);
                com.example.animalfolklore.combat.Patterns.hitBig(level, this, t, 1.3f);
                com.example.animalfolklore.effect.BleedingEffect.apply(t, 60, this);
            }
            return;
        }
        if (this.charmWind > 0) {
            this.getNavigation().stop();
            if (this.charmWind % 20 == 0) level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 2.0f, 0.6f);
            if (watched && ++this.charmLooked >= 20) {   // 눈을 맞추면 취소
                this.charmWind = 0;
                this.playSound(SoundEvents.FOX_SCREECH, 1.2f, 0.6f);
                return;
            }
            if (--this.charmWind == 0) {
                level.playSound(null, t.getX(), t.getY(), t.getZ(), com.example.animalfolklore.registry.ModSounds.JANGSANBEOM_CRY.get(), SoundSource.HOSTILE, 2.0f, 1.0f);
                t.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.BLINDNESS, 120, 0), this);
                t.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.NAUSEA, 120, 0), this);
                this.charmStrike = 120;
            }
            return;
        }
        if (this.charmGate.ready(this.tickCount) && this.distanceToSqr(t) < 16 * 16) {
            this.charmGate.bigUsed(this.tickCount);
            this.charmWind = 60;
            this.charmLooked = 0;
            return;
        }
        double d = this.distanceToSqr(t);
        if (--this.pounceCd <= 0 && this.onGround() && d > 3 * 3 && d < POUNCE_RANGE * POUNCE_RANGE && t instanceof Player pl) {
            this.pounceCd = 100;
            this.pounce(pl);
            this.pounceLand = 25;
            this.charmGate.weakUsed();
        }
    }

    /** 노리는 플레이어가 나를 똑바로 보고 있는가. */
    private boolean isWatchedBy(@Nullable LivingEntity target) {
        if (!(target instanceof Player player) || !player.hasLineOfSight(this)) {
            return false;
        }
        Vec3 look = player.getViewVector(1.0f).normalize();
        Vec3 to = this.getEyePosition().subtract(player.getEyePosition());
        double dist = to.length();
        return dist < 40.0 && look.dot(to.normalize()) > 1.0 - 0.025 / Math.max(0.3, dist / 16.0);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        LivingEntity target = this.getTarget();
        boolean watched = this.isWatchedBy(target);
        AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            if (watched && !speed.hasModifier(STARE_SLOW)) {
                speed.addTransientModifier(new AttributeModifier(STARE_SLOW, -0.7, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            } else if (!watched && speed.hasModifier(STARE_SLOW)) {
                speed.removeModifier(STARE_SLOW);
            }
        }
        if (target != null) {
            this.stalkDistance = 26.0;
            this.combatSkills(level, target, watched);
        } else if (this.onGround()) {
            Player near = level.getNearestPlayer(this, POUNCE_RANGE);
            if (near != null && !near.isCreative() && !near.isSpectator()) {
                this.pounce(near);
                target = near;
            }
        }
        // 소리 흉내: 노리는 상대, 없으면 가장 가까운 플레이어(40블록 안)가 나를 못 볼 때
        Player listener = target instanceof Player p ? p : level.getNearestPlayer(this, 40.0);
        if (listener != null && (listener.isCreative() || listener.isSpectator())) {
            listener = null;
        }
        if (this.mimicCooldown > 0) {
            this.mimicCooldown--;
        } else if (listener != null && !this.isSeenBy(listener) && this.distanceTo(listener) < 40.0) {
            Player player = listener;
            // 대부분은 사람 울음·신음, 가까우면 등 뒤의 숨소리, 가끔 멀리서 비명·다친 소리·문소리·발소리
            float roll = this.random.nextFloat();
            boolean close = this.distanceTo(player) < 10.0;
            boolean hunting = target != null;
            SoundEvent voice;
            float volume = 1.2f, pitch = 1.0f;
            if (close && roll < 0.35f) {
                voice = com.example.animalfolklore.registry.ModSounds.JANGSANBEOM_BREATH.get();
                volume = 0.9f;
                pitch = 0.95f + this.random.nextFloat() * 0.1f;
            } else if (roll < (hunting ? 0.55f : 0.7f)) {
                voice = com.example.animalfolklore.registry.ModSounds.JANGSANBEOM_CRY.get();
                volume = 1.6f;
                pitch = 0.95f + this.random.nextFloat() * 0.1f;
            } else if (roll < (hunting ? 0.67f : 0.85f) && !close) {
                voice = com.example.animalfolklore.registry.ModSounds.JANGSANBEOM_SCREAM.get();
                volume = 2.0f;
                pitch = 0.95f + this.random.nextFloat() * 0.1f;
            } else if (roll < 0.76f) {
                voice = SoundEvents.PLAYER_HURT;
            } else if (roll < 0.86f) {
                voice = SoundEvents.WOODEN_DOOR_OPEN;
            } else {
                voice = this.random.nextBoolean() ? SoundEvents.STONE_STEP : SoundEvents.GRASS_STEP;
            }
            level.playSound(null, BlockPos.containing(this.position()), voice, SoundSource.HOSTILE, volume, pitch);
            // 숨어서 꾈 때는 자주, 덮친 뒤에는 가끔
            if (target == null) {
                this.stalkDistance = Math.max(POUNCE_RANGE - 1.0, this.stalkDistance - 3.0);
            }
            this.mimicCooldown = target == null ? 80 + this.random.nextInt(80) : 160 + this.random.nextInt(140);
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity living) {
            com.example.animalfolklore.effect.BleedingEffect.apply(living, 60, this);
        }
        return hit;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return null; // 평소엔 숨소리도 없이 조용하다
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.FOX_SCREECH;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.FOX_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.6f;
    }

    /** 덮치기 전: 플레이어 눈에 띄지 않게 일정 거리를 두고 따라다닌다. */
    private class StalkGoal extends net.minecraft.world.entity.ai.goal.Goal {
        private @Nullable Player prey;
        private int repath;

        StalkGoal() {
            this.setFlags(java.util.EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (JangsanbeomEntity.this.getTarget() != null || !(JangsanbeomEntity.this.level() instanceof ServerLevel level)) {
                return false;
            }
            Player p = level.getNearestPlayer(JangsanbeomEntity.this, 48.0);
            if (p == null || p.isCreative() || p.isSpectator()) {
                return false;
            }
            this.prey = p;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return this.prey != null && this.prey.isAlive() && JangsanbeomEntity.this.getTarget() == null
                    && JangsanbeomEntity.this.distanceTo(this.prey) < 56.0;
        }

        @Override
        public void stop() {
            this.prey = null;
            JangsanbeomEntity.this.getNavigation().stop();
        }

        @Override
        public void tick() {
            JangsanbeomEntity self = JangsanbeomEntity.this;
            if (this.prey == null) {
                return;
            }
            boolean seen = self.isSeenBy(this.prey);
            if (seen && this.repath > 4) {
                this.repath = 4;   // 들켰으면 바로 숨을 곳을 찾는다
            }
            if (--this.repath > 0) {
                return;
            }
            this.repath = 30;
            Vec3 spot = this.findHidingSpot();
            if (spot != null) {
                self.getNavigation().moveTo(spot.x, spot.y, spot.z, seen ? 1.25 : 0.85);
            } else if (seen) {
                self.getNavigation().stop();
            }
        }

        /**
         * 플레이어 둘레(지금 따라붙는 거리 근처)에서 숨을 자리를 고른다.
         * 블록에 가려 안 보이는 곳이 가장 좋고, 그다음은 플레이어 등 뒤(시야 밖).
         */
        private @Nullable Vec3 findHidingSpot() {
            JangsanbeomEntity self = JangsanbeomEntity.this;
            Player p = this.prey;
            Vec3 eye = p.getEyePosition();
            Vec3 look = p.getViewVector(1.0f);
            double myAngle = Math.atan2(self.getZ() - p.getZ(), self.getX() - p.getX());
            Vec3 best = null;
            double bestScore = -1e9;
            for (int k = 0; k < 16; k++) {
                double ang = myAngle + (k - 8) * (Math.PI / 8.0) + (self.random.nextDouble() - 0.5) * 0.3;
                double r = self.stalkDistance + (self.random.nextDouble() - 0.5) * 4.0;
                int x = net.minecraft.util.Mth.floor(p.getX() + Math.cos(ang) * r);
                int z = net.minecraft.util.Mth.floor(p.getZ() + Math.sin(ang) * r);
                int y = self.level().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                if (Math.abs(y - p.getY()) > 10.0) {
                    continue;
                }
                Vec3 at = new Vec3(x + 0.5, y, z + 0.5);
                Vec3 head = at.add(0.0, self.getBbHeight() * 0.9, 0.0);
                Vec3 to = head.subtract(eye);
                boolean behind = look.dot(to.normalize()) < 0.5;
                boolean covered = self.isBlocked(p, eye, head) && self.isBlocked(p, eye, at.add(0.0, 0.3, 0.0));
                double score = (covered ? 3.0 : 0.0) + (behind ? 2.0 : 0.0)
                        - Math.abs(Math.sqrt(to.x * to.x + to.z * to.z) - self.stalkDistance) * 0.1
                        - at.distanceTo(self.position()) * 0.03;
                if (score > bestScore) {
                    bestScore = score;
                    best = at;
                }
            }
            return best;
        }
    }
}
