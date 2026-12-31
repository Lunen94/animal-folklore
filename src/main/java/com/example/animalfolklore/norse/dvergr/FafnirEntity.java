package com.example.animalfolklore.norse.dvergr;

import com.example.animalfolklore.combat.Cue;
import com.example.animalfolklore.combat.Desperation;
import com.example.animalfolklore.combat.Patterns;
import com.example.animalfolklore.kfolk.Kfolk;
import com.example.animalfolklore.norse.DvergrEntity;
import com.example.animalfolklore.norse.NorseBoss;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 파프니르 (북유럽) — 난쟁이 안드바리의 저주받은 황금을 차지하고 그 위에 누워 용이 된 자. 중간보스, 날지 못하고 땅을 긴다.
 * 드베르그 마을 뒤 보물 굴의 금더미 위에 있고, 굴에서 멀리(40블록) 떠나지 않는다. 쓰러뜨리면 그 마을 드베르그의 적대와 절도 판정이 끝난다.
 * <ul>
 *   <li>약: 독 숨결 (6초) — 앞쪽 9블록 부채꼴 + 독 Ⅱ 5초.</li>
 *   <li>약: 꼬리 휩쓸기 (8초) — 둘레 5블록 + 밀침.</li>
 *   <li>약: 안드바리의 저주 (12초) — 24블록 안에서 금을 지닌 사람: 금 16개마다 한 겹(4겹까지), 겹마다 피해 2 + 나약함·구속 5초.</li>
 *   <li>큰: 몸통 돌진 (18초 + 약패턴 5번) — 1.2초 웅크렸다가 일직선으로 들이받음, 공격 1.5배 + 밀침.</li>
 *   <li>발악: 저주받은 황금 (체력 30%, 10초, 전멸형) — 금을 하나도 지니지 않으면 무사 (바닥에 버려라).</li>
 * </ul>
 * 드롭: 오리할콘, 아다만타이트, 금 주괴.
 */
public class FafnirEntity extends NorseBoss {
    private static final double LEASH = 40.0;
    private int breath = 80, sweep = 120, curse = 160, wind, charge;
    private Vec3 dir = Vec3.ZERO;
    private long village = DvergrVillages.NONE;
    private @Nullable BlockPos hoard;
    private final Patterns.BigGate bigGate = new Patterns.BigGate(18, 5);
    private final Desperation desperation = new Desperation("desperation.animalfolklore.fafnir.0", 0.3f, 10, Desperation.Kind.WIPE, 32)
            .safe((l, b, e) -> !(e instanceof Player p) || gold(p) == 0)
            .onTick((l, b, left, total) -> {
                if (left % 3 == 0) l.sendParticles(new DustParticleOptions(0xF0C040, 2.0f), b.getX(), b.getY() + 1.5, b.getZ(), 40, 8, 1.5, 8, 0);
                if (left % 10 == 0) for (Player p : l.getEntitiesOfClass(Player.class, b.getBoundingBox().inflate(32)))
                    if (gold(p) > 0) l.sendParticles(ParticleTypes.FLAME, p.getX(), p.getY() + 1, p.getZ(), 12, 0.3, 0.6, 0.3, 0.02);   // 금을 지닌 사람은 타오른다
            });

    public FafnirEntity(EntityType<? extends FafnirEntity> type, Level level) {
        super(type, level, BossEvent.BossBarColor.YELLOW);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return base(850, 16, 24, 0.24).add(Attributes.ARMOR_TOUGHNESS, 6.0).add(Attributes.SCALE, 2.4);   // 코끝에서 꼬리까지 약 18블록
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2, true));
        this.goalSelector.addGoal(5, new MoveTowardsRestrictionGoal(this, 1.0));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16.0f));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
                (e, level) -> this.hoard == null || e.distanceToSqr(Vec3.atCenterOf(this.hoard)) < 24 * 24));
    }

    public void settle(long village, BlockPos hoard) {
        this.village = village;
        this.hoard = hoard;
        this.setHomeTo(hoard, 8);
        this.setPersistenceRequired();
    }

    /** 지닌 금 (주괴로 쳐서, 조각은 하나라도 있으면 1). */
    public static int gold(Player p) {
        int n = 0, nuggets = 0;
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
            ItemStack s = p.getInventory().getItem(i);
            Item it = s.getItem();
            if (it == Items.GOLD_INGOT || it == Items.RAW_GOLD) n += s.getCount();
            else if (it == Items.GOLD_BLOCK || it == Items.RAW_GOLD_BLOCK) n += 9 * s.getCount();
            else if (it == Items.GOLD_NUGGET) nuggets += s.getCount();
        }
        return n + (nuggets + 8) / 9;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level)) return;
        LivingEntity t = this.getTarget();
        if (this.hoard != null && t != null && t.distanceToSqr(Vec3.atCenterOf(this.hoard)) > LEASH * LEASH) {   // 황금을 두고 멀리 가지 않는다
            this.setTarget(null);
            t = null;
        }
        if (t == null) {
            this.wind = this.charge = 0;
            return;
        }
        if (this.wind == 0 && this.charge == 0 && this.desperation.tick(level, this)) return;
        if (this.wind > 0) {
            this.getNavigation().stop();
            this.getLookControl().setLookAt(t, 30, 30);
            if (this.wind > 6) this.dir = t.position().subtract(this.position()).multiply(1, 0, 1).normalize();   // 마지막 0.3초는 방향이 굳는다
            this.setYRot((float) (Math.atan2(this.dir.z, this.dir.x) * (180 / Math.PI)) - 90.0f);
            this.yBodyRot = this.getYRot();
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.GOLD_BLOCK.defaultBlockState()), this.getX(), this.getY() + 0.2, this.getZ(), 6, 1.5, 0.1, 1.5, 0.1);
            if (--this.wind == 0) {
                this.charge = 16;
                this.playSound(SoundEvents.RAVAGER_ROAR, 3.0f, 0.6f);
            }
            return;
        }
        if (this.charge > 0) {
            this.charge--;
            this.getNavigation().stop();
            this.setDeltaMovement(this.dir.x * 1.1, this.getDeltaMovement().y, this.dir.z * 1.1);
            this.setYRot((float) (Math.atan2(this.dir.z, this.dir.x) * (180 / Math.PI)) - 90.0f);
            this.yBodyRot = this.getYRot();
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(1.6, 0.5, 1.6), this::prey)) {
                if (e.invulnerableTime <= 10) com.example.animalfolklore.combat.BossElement.extra(level, e, com.example.animalfolklore.combat.BossElement.METAL.by(level, this), 12.0f);
                if (e.isAlive() && Patterns.hitBig(level, this, e, 1.5f)) {
                    e.knockback(2.2, -this.dir.x, -this.dir.z);
                    e.hurtMarked = true;
                }
            }
            if (this.horizontalCollision) this.charge = 0;
            return;
        }
        if (Cue.busy(this)) return;   // 숨결·꼬리를 준비하는 중
        if (this.bigGate.ready(this.tickCount) && this.inRange(t, 4, 22)) {
            this.bigGate.bigUsed(this.tickCount);
            this.wind = 24;
            Cue.line(level, this, this.getY(), 1.1 * 16 + this.getBbWidth() * 0.5 + 1.0, this.getBbWidth() + 3.2, 24, 0, Cue.GOLD);
            Cue.warn(level, this, true);
            this.playSound(SoundEvents.ENDER_DRAGON_GROWL, 2.0f, 0.8f);
            return;
        }
        if (--this.breath <= 0 && this.inRange(t, 0, 11)) {
            this.breath = 120;
            this.bigGate.weakUsed();
            Vec3 face = t.getEyePosition().subtract(this.getEyePosition()).normalize();
            Cue.cone(level, this, this.position(), face, 9.0 + this.getBbWidth() * 0.5, 53.0, 16, Cue.POISON);
            Cue.after(level, this, 16, true, () -> {
                        for (int i = 2; i <= 9; i++) level.sendParticles(ParticleTypes.SNEEZE, this.getX() + face.x * i, this.getEyeY() + face.y * i, this.getZ() + face.z * i, 5 + i * 2, 0.15 * i, 0.15 * i, 0.15 * i, 0.01);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(9.0), this::prey)) {
                if (e.position().subtract(this.position()).normalize().dot(face) <= 0.6) continue;
                com.example.animalfolklore.combat.BossElement.extra(level, e, com.example.animalfolklore.combat.BossElement.FIRE.by(level, this), 6.0f);
                if (e.isAlive() && Patterns.hitWeak(level, this, e)) e.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1), this);
            }
            this.playSound(SoundEvents.ENDER_DRAGON_SHOOT, 2.0f, 0.7f);
            });
        }
        if (--this.sweep <= 0 && this.inRange(t, 0, 7)) {
            this.sweep = 160;
            this.bigGate.weakUsed();
            Cue.circle(level, this, 5.0 + this.getBbWidth() * 0.5, 16, Cue.DANGER);
            Cue.pose(this, com.example.animalfolklore.combat.BossPosePayload.SPIN, 16);
            Cue.after(level, this, 16, true, () -> {
                        this.swing(InteractionHand.MAIN_HAND);
            for (int i = 0; i < 24; i++) level.sendParticles(ParticleTypes.CLOUD, this.getX() + Math.cos(i * Math.PI / 12) * 6, this.getY() + 0.4, this.getZ() + Math.sin(i * Math.PI / 12) * 6, 1, 0.1, 0.1, 0.1, 0.02);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(5.0, 1.0, 5.0), this::prey)) {
                if (Patterns.hitWeak(level, this, e)) {
                    e.knockback(1.6, this.getX() - e.getX(), this.getZ() - e.getZ());
                    e.hurtMarked = true;
                }
            }
            this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.0f, 0.5f);
            });
        }
        if (--this.curse <= 0) {
            this.curse = 240;
            this.bigGate.weakUsed();
            for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(24.0), p -> !p.isCreative() && !p.isSpectator())) {
                int g = gold(p);
                if (g <= 0) continue;
                int stack = Math.min(4, 1 + g / 16);
                p.hurtServer(level, this.damageSources().indirectMagic(this, this), 2.0f * stack);
                p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0), this);
                p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 100, stack / 2), this);
                level.sendParticles(new DustParticleOptions(0xF0C040, 1.5f), p.getX(), p.getY() + 1, p.getZ(), 30, 0.4, 0.8, 0.4, 0);
                Kfolk.tell(p, "fafnir.curse", ChatFormatting.GOLD);
            }
            this.playSound(SoundEvents.BELL_RESONATE, 2.0f, 0.6f);
        }
    }

    private boolean prey(LivingEntity e) {
        return e != this && e.isAlive() && !(e instanceof DvergrEntity);
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!(this.level() instanceof ServerLevel level)) return;
        long id = this.village;
        if (id == DvergrVillages.NONE) {                                      // 알로 부른 파프니르라도 마을 굴 안에서 쓰러지면 그 마을을 풀어 준다
            DvergrVillages.Place at = DvergrVillages.at(level, this.blockPosition());
            if (at != null) id = at.id();
        }
        if (id == DvergrVillages.NONE) return;
        DvergrVillages.free(level, id);
        for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(64.0))) Kfolk.tell(p, "fafnir.freed", ChatFormatting.GOLD);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        if (this.village != DvergrVillages.NONE) out.putLong("Village", this.village);
        if (this.hoard != null) out.putLong("Hoard", this.hoard.asLong());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        this.village = in.getLongOr("Village", DvergrVillages.NONE);
        long h = in.getLongOr("Hoard", Long.MIN_VALUE);
        if (h != Long.MIN_VALUE) {
            this.hoard = BlockPos.of(h);
            this.setHomeTo(this.hoard, 8);
        }
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.ENDER_DRAGON_AMBIENT;
    }

    @Override
    public float getVoicePitch() {
        return 0.6f;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.RAVAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENDER_DRAGON_GROWL;
    }
}
