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
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;

/**
 * 토르·오딘 공통: 중립 결투 보스. 말을 걸면 대화 창(talk/Talk)이 열려 싸울지 묻는다.
 * 예 → 그 사람과 결투가 시작된다. 아니오 → 그대로 중립. 다시 말을 걸면 또 묻는다.
 * 결투 중이 아닐 때는 다치지 않는다. 결투 상대가 죽거나 48블록 넘게 떠나면 결투가 끝나고 체력을 모두 되찾는다.
 */
public abstract class DuelBoss extends NorseBoss {
    private static final EntityDataAccessor<Boolean> DATA_DUEL = SynchedEntityData.defineId(DuelBoss.class, EntityDataSerializers.BOOLEAN);
    private @Nullable UUID challenger;

    protected DuelBoss(EntityType<? extends Monster> type, Level level, BossEvent.BossBarColor color) {
        super(type, level, color);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_DUEL, false);
    }

    public boolean dueling() {
        return this.entityData.get(DATA_DUEL);
    }

    /** 이 사람이 결투를 신청할 자격이 있는가 (없으면 null 이 아닌 이유). */
    protected @Nullable String unworthy(Player p) {
        return null;
    }

    protected abstract String key();

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, true) {
            @Override
            public boolean canUse() {
                return DuelBoss.this.dueling() && super.canUse();
            }
        });
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    @Override
    protected boolean showBar() {
        return this.dueling();
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!(player instanceof ServerPlayer sp) || this.dueling()) return InteractionResult.SUCCESS;
        boolean worthy = this.unworthy(player) == null;
        com.example.animalfolklore.talk.Talk.ask(sp, this, this.accent(), worthy ? com.example.animalfolklore.talk.Talk.DUEL : com.example.animalfolklore.talk.Talk.NONE, this.line(worthy ? "ask" : "unworthy"));
        return InteractionResult.SUCCESS;
    }

    private int accent() {
        return this.key().equals("thor") ? com.example.animalfolklore.talk.Talk.SKY : com.example.animalfolklore.talk.Talk.GOLD;
    }

    private net.minecraft.network.chat.Component line(String what) {
        return net.minecraft.network.chat.Component.translatable("talk.animalfolklore." + this.key() + "." + what);
    }

    /** 대화 창에서 결투를 미뤘다. */
    public void declined(ServerPlayer p) {
        if (!this.dueling()) com.example.animalfolklore.talk.Talk.say(p, this, this.accent(), this.line("no"));
    }

    /** 대화 창에서 결투를 받아들였다. */
    public void accept(ServerPlayer p) {
        if (this.dueling() || !this.isAlive() || p.isSpectator() || p.distanceToSqr(this) > 24 * 24 || this.unworthy(p) != null) return;
        this.challenger = p.getUUID();
        this.entityData.set(DATA_DUEL, true);
        this.setTarget(p);
        Kfolk.tell(p, this.key() + ".yes", ChatFormatting.RED);
        this.playSound(SoundEvents.LIGHTNING_BOLT_THUNDER, 2.0f, 0.8f);
    }

    /** 자동 시험: 멀면·자격이 없으면 안 되고, 갖추면 결투가 시작되는지. */
    public static void selfTest(ServerLevel level) {
        ServerPlayer p = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
        StringBuilder out = new StringBuilder();
        for (EntityType<? extends DuelBoss> t : java.util.List.of(NorseRegistry.THOR.get(), NorseRegistry.ODIN.get())) {
            DuelBoss b = t.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            b.setPos(40.5, 210, 40.5);
            p.setPos(100.5, 210, 40.5);
            b.accept(p);
            boolean far = b.dueling();
            p.setPos(43.5, 210, 40.5);
            boolean worthy = b.unworthy(p) == null;
            b.accept(p);
            boolean bare = b.dueling();
            p.getInventory().add(new net.minecraft.world.item.ItemStack(NorseRegistry.MJOLNIR.get()));
            b.accept(p);
            out.append(' ').append(b.key()).append(" far ").append(far).append(" worthy ").append(worthy).append(" bare ").append(bare).append(" mjolnir ").append(b.dueling());
            p.getInventory().clearContent();
            b.discard();
        }
        System.out.println("SMOKE dueltalk" + out);
    }

    protected void endDuel() {
        this.entityData.set(DATA_DUEL, false);
        this.challenger = null;
        this.setTarget(null);
        this.setHealth(this.getMaxHealth());
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level) || !this.dueling()) return;
        Player p = this.challenger == null ? null : level.getPlayerByUUID(this.challenger);
        if (p == null || !p.isAlive() || p.distanceToSqr(this) > 48 * 48 || p.isSpectator()) {
            this.endDuel();
            return;
        }
        if (this.getTarget() != p) this.setTarget(p);
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (target != null && (!this.dueling() || this.challenger == null || !target.getUUID().equals(this.challenger))) return;
        super.setTarget(target);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (!this.dueling() && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            if (source.getEntity() instanceof Player p) Kfolk.tell(p, this.key() + ".refuse", ChatFormatting.GOLD);
            return false;
        }
        return super.hurtServer(level, source, amount);
    }

    protected @Nullable ServerPlayer challengerPlayer(ServerLevel level) {
        return this.challenger == null ? null : (ServerPlayer) level.getPlayerByUUID(this.challenger);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putBoolean("Duel", false);
    }
}
