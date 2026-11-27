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
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;

/**
 * 토르·오딘 공통: 중립 결투 보스. 말을 걸면 싸울지 묻고 [예]/[아니오]를 누른다(명령 /afduel 이 처리).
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

    /** 이 사람이 결투를 신청할 자격이 있는가 (없으면 이유 메시지 키를 돌려줌). */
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
        String why = this.unworthy(player);
        if (why != null) {
            sp.sendSystemMessage(Component.translatable(why).withStyle(ChatFormatting.GRAY));
            return InteractionResult.SUCCESS;
        }
        String id = this.getUUID().toString();
        Component yes = Component.translatable("message.animalfolklore.duel.yes").withStyle(Style.EMPTY.withColor(ChatFormatting.GREEN).withBold(true)
                .withClickEvent(new ClickEvent.RunCommand("/afduel yes " + id)));
        Component no = Component.translatable("message.animalfolklore.duel.no").withStyle(Style.EMPTY.withColor(ChatFormatting.RED).withBold(true)
                .withClickEvent(new ClickEvent.RunCommand("/afduel no " + id)));
        sp.sendSystemMessage(Component.translatable("message.animalfolklore." + this.key() + ".ask").withStyle(ChatFormatting.GOLD));
        sp.sendSystemMessage(Component.literal("   ").append(yes).append(Component.literal("    ")).append(no));
        return InteractionResult.SUCCESS;
    }

    /** /afduel yes|no 가 부른다. */
    public void answer(ServerPlayer p, boolean yes) {
        if (this.dueling() || p.distanceToSqr(this) > 24 * 24) return;
        if (!yes) {
            p.sendSystemMessage(Component.translatable("message.animalfolklore." + this.key() + ".no").withStyle(ChatFormatting.GRAY));
            return;
        }
        if (this.unworthy(p) != null) return;
        this.challenger = p.getUUID();
        this.entityData.set(DATA_DUEL, true);
        this.setTarget(p);
        p.sendSystemMessage(Component.translatable("message.animalfolklore." + this.key() + ".yes").withStyle(ChatFormatting.RED));
        this.playSound(SoundEvents.LIGHTNING_BOLT_THUNDER, 2.0f, 0.8f);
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
