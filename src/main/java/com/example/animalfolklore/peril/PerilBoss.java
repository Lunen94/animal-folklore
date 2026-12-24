package com.example.animalfolklore.peril;

import com.example.animalfolklore.midboss.MidbossBar;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** 독립 중간보스 공통: 체력바(48블록, 싸우는 동안), 멀어져도 사라지지 않음, 낙하·끼임 피해 없음. */
public abstract class PerilBoss extends Monster implements com.example.animalfolklore.entity.BossPart.Host, com.example.animalfolklore.midboss.MidbossLair.Bound {
    protected final MidbossBar bossBar;
    /** 배만 한 거인이면 모델 모양대로 부위 판정 (SCALE 속성 > 1이고 부위 파일이 있을 때). */
    protected final com.example.animalfolklore.entity.@org.jspecify.annotations.Nullable GiantBody giant;

    protected PerilBoss(EntityType<? extends Monster> type, Level level, BossEvent.BossBarColor color) {
        super(type, level);
        this.bossBar = new MidbossBar(this, color);
        this.xpReward = 150;
        this.giant = com.example.animalfolklore.entity.GiantBody.create(this, net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath());
        if (this.giant != null) {
            this.setId(ENTITY_COUNTER.getAndAdd(this.giant.parts.length + 1) + 1);
            this.refreshDimensions();
        }
    }

    @Override
    public boolean isMultipartEntity() {
        return this.giant != null;
    }

    @Override
    public net.neoforged.neoforge.entity.PartEntity<?> @org.jspecify.annotations.Nullable [] getParts() {
        return this.giant != null ? this.giant.parts : null;
    }

    @Override
    public void setId(int id) {
        super.setId(id);
        if (this.giant != null) this.giant.setIds(id);
    }

    @Override
    public boolean hurtFromPart(ServerLevel level, com.example.animalfolklore.entity.BossPart part, DamageSource source, float amount) {
        return this.hurtServer(level, source, amount);
    }

    @Override
    protected net.minecraft.world.entity.EntityDimensions getDefaultDimensions(net.minecraft.world.entity.Pose pose) {
        return com.example.animalfolklore.entity.GiantBody.bodyDimensions(super.getDefaultDimensions(pose), this.getScale());
    }

    @Override
    protected net.minecraft.world.phys.AABB getAttackBoundingBox(double reach) {
        return com.example.animalfolklore.entity.GiantBody.attackBox(super.getAttackBoundingBox(reach), this.getScale(), this.getType().getWidth());
    }

    /** 몸이 커진 만큼 기술 거리를 늘리는 배수 (1 = 그대로). */
    protected double reach() {
        return Math.max(1.0, this.getScale() * this.reachFactor());
    }

    protected double reachFactor() {
        return 0.6;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.giant != null) this.giant.tick();
        if (this.sealed && this.level() instanceof ServerLevel level) {
            this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
            if (this.getHealth() <= this.getMaxHealth() * 0.8f) this.unseal(level);
            else if (this.tickCount % 40 == 0) level.sendParticles(net.minecraft.core.particles.ParticleTypes.ENCHANT, this.getX(), this.getY() + this.getBbHeight() * 0.5, this.getZ(), 12, this.getBbWidth() * 0.4, this.getBbHeight() * 0.3, this.getBbWidth() * 0.4, 0.2);
        }
    }

    // ---- 봉인 (사흉의 산속 동굴): 사슬에 묶여 거의 못 움직이고 기술도 못 쓴다. 체력 80% 아래면 사슬을 끊고 풀려난다 ----
    private static final net.minecraft.resources.Identifier SEAL_SPEED = com.example.animalfolklore.AnimalFolklore.id("seal_speed");
    private static final net.minecraft.resources.Identifier SEAL_ATTACK = com.example.animalfolklore.AnimalFolklore.id("seal_attack");
    private boolean sealed;

    /** 봉인된 동안엔 기술을 쓰지 않는다 (각 사흉의 aiStep 이 확인). */
    public boolean isSealed() {
        return this.sealed;
    }

    public void seal() {
        this.sealed = true;
        var sp = this.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
        if (sp != null && !sp.hasModifier(SEAL_SPEED)) sp.addPermanentModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(SEAL_SPEED, -1.0, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        var at = this.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
        if (at != null && !at.hasModifier(SEAL_ATTACK)) at.addPermanentModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(SEAL_ATTACK, -0.7, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }

    private void unseal(ServerLevel level) {
        this.sealed = false;
        var sp = this.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
        if (sp != null) sp.removeModifier(SEAL_SPEED);
        var at = this.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
        if (at != null) at.removeModifier(SEAL_ATTACK);
        // 보금자리 둘레의 사슬을 끊는다
        net.minecraft.core.BlockPos c = this.lair != null ? this.lair : this.blockPosition();
        for (net.minecraft.core.BlockPos p : net.minecraft.core.BlockPos.betweenClosed(c.offset(-20, -2, -20), c.offset(20, 40, 20))) {
            if (level.getBlockState(p).is(net.minecraft.world.level.block.Blocks.IRON_CHAIN)) level.destroyBlock(p, false);
        }
        level.playSound(null, this.getX(), this.getY(), this.getZ(), net.minecraft.sounds.SoundEvents.ANVIL_DESTROY, net.minecraft.sounds.SoundSource.HOSTILE, 4.0f, 0.5f);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), net.minecraft.sounds.SoundEvents.ENDER_DRAGON_GROWL, net.minecraft.sounds.SoundSource.HOSTILE, 4.0f, 0.7f);
        for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(64))) {
            p.sendSystemMessage(net.minecraft.network.chat.Component.translatable("message.animalfolklore.unsealed", this.getDisplayName()).withStyle(net.minecraft.ChatFormatting.RED));
        }
    }

    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || this.sealed;
    }

    /** 체력바를 보일지 (기본: 노리는 상대가 있을 때). */
    protected boolean showBar() {
        return this.getTarget() != null;
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        this.bossBar.tick(level, this, this.showBar());
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double dist) {
        return dist > 128 * 128 && this.getTarget() == null;   // 아주 멀어지고 싸우는 중이 아니면 사라진다 (다음 날 또 나온다)
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(net.minecraft.world.damagesource.DamageTypes.IN_WALL)) return false;
        return super.hurtServer(level, source, amount);
    }

    // ---- 보금자리 (midboss/Den): 쓰러지면 보금자리 돌이 7일 쉰다 ----
    private net.minecraft.core.@org.jspecify.annotations.Nullable BlockPos lair;

    @Override
    public net.minecraft.core.@org.jspecify.annotations.Nullable BlockPos lair() {
        return this.lair;
    }

    @Override
    public void setLair(net.minecraft.core.@org.jspecify.annotations.Nullable BlockPos lair) {
        this.lair = lair;
    }

    @Override
    protected void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput out) {
        super.addAdditionalSaveData(out);
        if (this.lair != null) out.putLong("DenPos", this.lair.asLong());
        out.putBoolean("Sealed", this.sealed);
    }

    @Override
    protected void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput in) {
        super.readAdditionalSaveData(in);
        long l = in.getLongOr("DenPos", Long.MIN_VALUE);
        this.lair = l == Long.MIN_VALUE ? null : net.minecraft.core.BlockPos.of(l);
        if (in.getBooleanOr("Sealed", false)) this.seal();
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        this.bossBar.clear();
        if (this.level() instanceof ServerLevel sl) com.example.animalfolklore.midboss.MidbossLair.report(sl, this.lair);
    }

    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
        this.bossBar.clear();
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossBar.remove(player);
    }
}
