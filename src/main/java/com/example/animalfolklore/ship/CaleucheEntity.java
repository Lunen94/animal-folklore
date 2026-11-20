package com.example.animalfolklore.ship;

import com.example.animalfolklore.caleuche.CaleucheRegistry;
import com.example.animalfolklore.caleuche.GhostSailorEntity;
import com.example.animalfolklore.item.ElementWard;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 칼레우체 (칠레 칠로에 섬 설화): 밤바다를 떠도는 불 밝힌 유령선. 상급 엘리트.
 * <ul>
 *   <li>밤바다에서 배를 몰면 나타나 사람이 탄 배를 쫓는다. 바람과 상관없이 간다.</li>
 *   <li><b>대포</b>: 20~40블록이면 상대 쪽 뱃전 대포 셋이 2.5초마다 쏜다 (선체 피해).</li>
 *   <li><b>배 붙이기</b>: 가까워지면 상대 배 옆에 나란히 붙어 갈고리로 묶는다 (두 배 모두 멈춤, 최대 90초).
 *       붙으면 선장과 선원들이 넘어와 싸운다.</li>
 *   <li><b>냉기</b>: 배 둘레(반지름 + 8)의 산 것에게 1초마다 냉기 2 + 느림 (흐르는 물의 냉기 방어구로 줄어든다).</li>
 *   <li>선체 600. 포탄·근접 공격으로 깎인다. 0이 되면 가라앉으며 광물·귀금속·배 재료·해산물을 쏟는다.</li>
 *   <li>날이 밝으면 (싸우는 중이 아니면) 안개 속으로 사라진다.</li>
 * </ul>
 */
public class CaleucheEntity extends ShipEntity {
    public static final String DESIGN = "caleuche";
    static final ResourceKey<LootTable> LOOT = ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE,
            Identifier.fromNamespaceAndPath("animalfolklore", "ships/caleuche"));
    private static final float SPEED = 0.26f;
    private static final int GRAPPLE_MAX = 1800, GRAPPLE_COOLDOWN = 600, RELOAD = 50;

    private @Nullable UUID prey;          // 노리는 배
    private int grappleTicks, grappleCooldown, fadeTicks, aloneTicks, side = 1;
    private boolean crewSpawned, boarded;
    private final List<UUID> crew = new ArrayList<>();
    private final net.minecraft.server.level.ServerBossEvent bar = new net.minecraft.server.level.ServerBossEvent(
            Component.translatable("entity.animalfolklore.caleuche"), net.minecraft.world.BossEvent.BossBarColor.WHITE,
            net.minecraft.world.BossEvent.BossBarOverlay.NOTCHED_6);

    public CaleucheEntity(EntityType<? extends ShipEntity> type, Level level) {
        super(type, level);
    }

    /** 설계를 읽어 바다 위 이 자리에 유령선을 띄운다. */
    public static @Nullable CaleucheEntity spawn(ServerLevel level, Vec3 origin, float yaw) {
        return spawn(level, origin, yaw, false);
    }

    /** force: 뭍에 걸려도 띄운다 (/summon 용). */
    public static @Nullable CaleucheEntity spawn(ServerLevel level, Vec3 origin, float yaw, boolean force) {
        CompoundTag tag = ShipCapsuleItem.loadDesign(level, DESIGN);
        if (tag == null) return null;
        CaleucheEntity ship = CaleucheRegistry.CALEUCHE.get().create(level, EntitySpawnReason.EVENT);
        if (ship == null) return null;
        ship.loadShip(tag, level.registryAccess());
        ship.setDesign(DESIGN);
        ship.setCannons(6);
        int draft = tag.getIntOr("Draft", 2);
        Vec3 at = new Vec3(origin.x, origin.y + 1 - draft, origin.z);
        if (!force && ship.collidesWithWorld(level, at, yaw)) return null;
        ship.snapTo(at.x, at.y, at.z, 0, 0);
        ship.setShipYaw(yaw);
        level.addFreshEntity(ship);
        level.sendParticles(ParticleTypes.CLOUD, at.x, at.y + 4, at.z, 300, ship.radius * 0.5, 3, ship.radius * 0.5, 0.02);
        return ship;
    }

    // ------------------------------------------------------------------ 상호작용 · 피해

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        return InteractionResult.PASS;   // 보관함·조타·수리 없음
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(DamageTypeTags.IS_FIRE)) return false;
        // 포탄 폭발은 포탄이 맞힐 때 이미 선체를 깎았다 (두 번 세지 않음). 다른 폭발(로켓·수류탄 등)은 깎인다
        if (source.is(DamageTypeTags.IS_EXPLOSION) && (source.getDirectEntity() instanceof CannonballProjectile || source.getDirectEntity() == null)) return false;
        Entity by = source.getEntity();
        if (by instanceof GhostSailorEntity) return false;
        if (!(by instanceof LivingEntity)) return false;
        this.damageHull(level, Math.max(1, Math.round(amount)));
        return true;
    }

    @Override
    public void breakApart(ServerLevel level) {
        // 가라앉는다: 보물을 쏟고, 남은 망자들은 안개로 흩어진다
        LootTable table = level.getServer().reloadableRegistries().getLootTable(LOOT);
        LootParams params = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, this.position()).create(LootContextParamSets.CHEST);
        for (ItemStack stack : table.getRandomItems(params)) {
            ItemEntity item = new ItemEntity(level, this.getX() + (this.random.nextDouble() - 0.5) * this.radius,
                    this.getY() + 4, this.getZ() + (this.random.nextDouble() - 0.5) * this.radius, stack);
            item.setDeltaMovement((this.random.nextDouble() - 0.5) * 0.3, 0.3, (this.random.nextDouble() - 0.5) * 0.3);
            level.addFreshEntity(item);
        }
        ExperienceOrb.award(level, this.position().add(0, 4, 0), 300);
        this.vanishCrew(level);
        this.release(level);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ELDER_GUARDIAN_DEATH, SoundSource.HOSTILE, 4.0f, 0.5f);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 3.0f, 0.5f);
        level.sendParticles(ParticleTypes.SOUL, this.getX(), this.getY() + 4, this.getZ(), 200, this.radius * 0.5, 3, this.radius * 0.5, 0.05);
        level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 2, this.getZ(), 300, this.radius * 0.5, 2, this.radius * 0.5, 0.05);
        for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(64))) {
            p.displayClientMessage(Component.translatable("message.animalfolklore.caleuche.sunk").withStyle(ChatFormatting.GOLD), false);
        }
        this.discard();
    }

    // ------------------------------------------------------------------ 움직임

    @Override
    protected void serverMove(ServerLevel level) {
        if (this.blocks().isEmpty()) {   // /summon 으로 빈 껍데기가 나왔다: 설계를 채운 유령선으로 바꾼다
            spawn(level, this.position(), this.getYRot(), true);
            this.discard();
            return;
        }
        this.bar.setProgress(Math.max(0, this.hull() / (float) this.maxHull()));
        if (this.tickCount % 20 == 0) {
            for (ServerPlayer p : level.players()) {
                boolean near = p.distanceToSqr(this) < 80 * 80;
                if (near && !this.bar.getPlayers().contains(p)) this.bar.addPlayer(p);
                else if (!near && this.bar.getPlayers().contains(p)) this.bar.removePlayer(p);
            }
        }
        if (this.fireCooldownLeft() > 0) this.startFireCooldown(this.fireCooldownLeft() - 1);
        if (!this.crewSpawned) {
            this.crewSpawned = true;
            this.spawnCrew(level);
        }
        if (this.grappleCooldown > 0) this.grappleCooldown--;
        this.tickAura(level);
        ShipEntity target = this.pickPrey(level);
        if (this.tickCount % 60 == 0) level.playSound(null, this.getX(), this.getY() + 6, this.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME,
                SoundSource.HOSTILE, 3.0f, 0.5f + this.random.nextFloat() * 0.3f);
        if (this.tickCount % 4 == 0) {
            Vec3 c = this.toWorld(0, 6, 0);
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, c.x, c.y, c.z, 2, this.radius * 0.4, 3, this.radius * 0.4, 0.01);
            level.sendParticles(ParticleTypes.WHITE_ASH, c.x, c.y - 3, c.z, 6, this.radius * 0.6, 1, this.radius * 0.6, 0.0);
        }
        if (this.grappleTicks > 0) {
            this.tickGrapple(level, target);
            return;
        }
        // 날이 밝으면 사라진다
        boolean day = (level.getDayTime() % 24000L) < 12500L;
        if (day && (this.fadeTicks += 1) > 200) {
            this.fade(level, "message.animalfolklore.caleuche.fades");
            return;
        }
        if (target == null) {
            if (++this.aloneTicks > 2400) {
                this.fade(level, null);
                return;
            }
            this.steer(level, this.forward(), SPEED * 0.5f);
            return;
        }
        this.aloneTicks = 0;
        Vec3 to = target.position().subtract(this.position());
        double dist = Math.sqrt(to.x * to.x + to.z * to.z);
        double reach = this.halfBeam() + target.halfBeam() + 4;
        if (dist > 20 && dist < 44) this.broadside(level, target.position().add(0, 2, 0));
        if (dist <= reach + 2 && this.grappleCooldown <= 0 && target.isAlive()) {
            this.startGrapple(level, target);
            return;
        }
        this.steer(level, new Vec3(to.x, 0, to.z).normalize(), dist < reach + 6 ? SPEED * 0.6f : SPEED);
    }

    /** 이 방향으로 돌며 나아간다. */
    private void steer(ServerLevel level, Vec3 dir, float speed) {
        Vec3 f = this.forward();
        float want = (float) Math.toDegrees(Math.atan2(dir.z, dir.x)), have = (float) Math.toDegrees(Math.atan2(f.z, f.x));
        float diff = Mth.wrapDegrees(want - have);
        float yaw = Mth.clamp(diff, -1.2f, 1.2f);
        float s = this.applyMotion(level, speed * (Math.abs(diff) > 60 ? 0.5f : 1.0f), yaw);
        if (s == 0 && speed > 0) this.applyMotion(level, 0, this.side * 1.5f);   // 막히면 돌아 나간다
    }

    private @Nullable ShipEntity pickPrey(ServerLevel level) {
        if (this.prey != null && level.getEntity(this.prey) instanceof ShipEntity s && s.isAlive() && s.distanceToSqr(this) < 120 * 120) return s;
        this.prey = null;
        if (this.tickCount % 20 != 0) return null;
        ShipEntity best = null;
        double d = 96 * 96;
        for (ShipEntity s : level.getEntitiesOfClass(ShipEntity.class, this.getBoundingBox().inflate(96), s -> !(s instanceof CaleucheEntity))) {
            boolean manned = s.getFirstPassenger() instanceof Player || !level.getEntitiesOfClass(Player.class,
                    s.getBoundingBox().inflate(1, 3, 1), p -> !p.isCreative() && !p.isSpectator()).isEmpty();
            if (manned && s.distanceToSqr(this) < d) {
                d = s.distanceToSqr(this);
                best = s;
            }
        }
        if (best != null) this.prey = best.getUUID();
        return best;
    }

    /** 상대 쪽 뱃전 대포 셋이 쏜다. */
    private void broadside(ServerLevel level, Vec3 aim) {
        if (this.fireCooldownLeft() > 0) return;
        this.startFireCooldown(RELOAD);
        Vec3 o = this.toWorld(0, 0, 0);
        Vec3 star = this.toWorld(1, 0, 0).subtract(o);
        Vec3 to = aim.subtract(this.position());
        boolean starboard = star.x * to.x + star.z * to.z > 0;
        for (ShipCannons.Mount m : ShipCannons.mounts("galleon")) {
            if (m.starboard() != starboard) continue;
            Vec3 muzzle = this.toWorld(m.x() + (starboard ? 1.0 : -1.0) * 0.9, m.y() + 0.5, m.z());
            Vec3 d = aim.subtract(muzzle);
            double flat = Math.sqrt(d.x * d.x + d.z * d.z);
            double v = 1.8, t = flat / v, g = 0.04;
            Vec3 vel = new Vec3(d.x / flat * v, (d.y + 0.5 * g * t * t) / t, d.z / flat * v)
                    .add(level.random.nextGaussian() * 0.06, level.random.nextGaussian() * 0.03, level.random.nextGaussian() * 0.06);
            CannonballProjectile ball = new CannonballProjectile(ShipRegistry.CANNONBALL_ENTITY.get(), level);
            ball.setHomeShip(this);
            ball.setPos(muzzle.x, muzzle.y, muzzle.z);
            ball.setDeltaMovement(vel);
            level.addFreshEntity(ball);
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, muzzle.x, muzzle.y, muzzle.z, 10, 0.2, 0.2, 0.2, 0.05);
            level.sendParticles(ParticleTypes.LARGE_SMOKE, muzzle.x, muzzle.y, muzzle.z, 10, 0.2, 0.2, 0.2, 0.05);
            level.playSound(null, muzzle.x, muzzle.y, muzzle.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 2.0f, 0.5f);
        }
    }

    // ------------------------------------------------------------------ 배 붙이기

    private void startGrapple(ServerLevel level, ShipEntity target) {
        this.grappleTicks = GRAPPLE_MAX;
        this.boarded = false;
        Vec3 f = target.forward();
        Vec3 right = new Vec3(-f.z, 0, f.x);
        Vec3 to = this.position().subtract(target.position());
        this.side = right.dot(to) >= 0 ? 1 : -1;
        level.playSound(null, this.getX(), this.getY() + 3, this.getZ(), SoundEvents.ANVIL_PLACE, SoundSource.HOSTILE, 2.0f, 0.5f);
        for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, target.getBoundingBox().inflate(48))) {
            p.displayClientMessage(Component.translatable("message.animalfolklore.caleuche.grapple").withStyle(ChatFormatting.DARK_AQUA), false);
        }
    }

    private void tickGrapple(ServerLevel level, @Nullable ShipEntity target) {
        if (target == null || !target.isAlive() || --this.grappleTicks <= 0) {
            this.release(level);
            return;
        }
        target.hold(10);
        // 상대 배 옆에 나란히 붙는다
        Vec3 f = target.forward();
        Vec3 right = new Vec3(-f.z, 0, f.x);
        Vec3 spot = target.position().add(right.scale(this.side * (target.halfBeam() + this.halfBeam() + 1.0)));
        spot = new Vec3(spot.x, this.getY(), spot.z);
        Vec3 myF = this.forward();
        float want = (float) Math.toDegrees(Math.atan2(f.z, f.x)), have = (float) Math.toDegrees(Math.atan2(myF.z, myF.x));
        float turn = Mth.clamp(Mth.wrapDegrees(want - have), -2f, 2f);
        Vec3 next = this.position().add(spot.subtract(this.position()).scale(0.12));
        this.moveShipTo(level, next, this.shipYaw() + turn, 0);
        boolean alongside = spot.distanceTo(this.position()) < 1.0 && Math.abs(Mth.wrapDegrees(want - have)) < 6;
        if (this.tickCount % 8 == 0) {   // 갈고리 사슬
            Vec3 a = this.toWorld(-this.side * this.halfBeam(), 4.5, 0), b = target.position().add(0, 3.5, 0);
            for (int i = 0; i <= 8; i++) {
                Vec3 v = a.lerp(b, i / 8.0);
                level.sendParticles(ParticleTypes.ENCHANTED_HIT, v.x, v.y, v.z, 1, 0, 0, 0, 0);
            }
        }
        if (alongside && !this.boarded) {
            this.boarded = true;
            this.board(level, target);
        }
        // 넘어간 망자들이 모두 쓰러지면 갈고리를 푼다
        if (this.boarded && this.tickCount % 20 == 0 && this.liveCrew(level).isEmpty()) {
            this.release(level);
            this.grappleCooldown = GRAPPLE_COOLDOWN * 3;
        }
    }

    private void release(ServerLevel level) {
        if (this.grappleTicks > 0) level.playSound(null, this.getX(), this.getY() + 3, this.getZ(), SoundEvents.ANVIL_BREAK, SoundSource.HOSTILE, 2.0f, 0.6f);
        this.grappleTicks = 0;
        this.grappleCooldown = Math.max(this.grappleCooldown, GRAPPLE_COOLDOWN);
        for (GhostSailorEntity g : this.liveCrew(level)) g.returnHome(level);
    }

    private void board(ServerLevel level, ShipEntity target) {
        List<BlockPos> spots = target.deckSpots();
        if (spots.isEmpty()) return;
        for (GhostSailorEntity g : this.liveCrew(level)) {
            BlockPos l = spots.get(this.random.nextInt(spots.size()));
            g.boardTo(level, target, target.toWorld(l.getX(), l.getY() + 0.05, l.getZ()));
        }
        level.playSound(null, target.getX(), target.getY() + 3, target.getZ(), SoundEvents.WITHER_SKELETON_AMBIENT, SoundSource.HOSTILE, 3.0f, 0.6f);
    }

    // ------------------------------------------------------------------ 망자들

    private void spawnCrew(ServerLevel level) {
        List<BlockPos> spots = this.deckSpots();
        if (spots.isEmpty()) return;
        int sailors = 4 + this.random.nextInt(3);
        for (int i = 0; i <= sailors; i++) {
            boolean captain = i == 0;
            GhostSailorEntity g = (captain ? CaleucheRegistry.DEAD_CAPTAIN.get() : CaleucheRegistry.GHOST_SAILOR.get()).create(level, EntitySpawnReason.EVENT);
            if (g == null) continue;
            BlockPos l = captain ? this.helm.above() : spots.get(this.random.nextInt(spots.size()));
            Vec3 w = this.toWorld(l.getX(), l.getY() + 0.05, l.getZ());
            g.snapTo(w.x, w.y, w.z, this.random.nextFloat() * 360, 0);
            g.setHomeShip(this);
            g.equipGhost(captain);
            level.addFreshEntity(g);
            this.crew.add(g.getUUID());
        }
    }

    List<GhostSailorEntity> liveCrew(ServerLevel level) {
        List<GhostSailorEntity> l = new ArrayList<>();
        for (UUID id : this.crew) {
            if (level.getEntity(id) instanceof GhostSailorEntity g && g.isAlive()) l.add(g);
        }
        return l;
    }

    private void vanishCrew(ServerLevel level) {
        for (GhostSailorEntity g : this.liveCrew(level)) {
            level.sendParticles(ParticleTypes.SOUL, g.getX(), g.getY() + 1, g.getZ(), 15, 0.3, 0.6, 0.3, 0.03);
            g.discard();
        }
    }

    private void fade(ServerLevel level, @Nullable String message) {
        this.vanishCrew(level);
        level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 4, this.getZ(), 400, this.radius * 0.6, 4, this.radius * 0.6, 0.02);
        if (message != null) {
            for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(96))) {
                p.displayClientMessage(Component.translatable(message).withStyle(ChatFormatting.GRAY), false);
            }
        }
        this.discard();
    }

    /** 배 둘레 냉기: 1초마다 2 + 느림 + 얼어붙는 화면. */
    private void tickAura(ServerLevel level) {
        if (this.tickCount % 20 != 0) return;
        double r = this.radius + 8;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(8, 6, 8),
                e -> e.isAlive() && !(e instanceof GhostSailorEntity) && !(e instanceof Player p && (p.isCreative() || p.isSpectator())))) {
            if (e.distanceToSqr(this.getX(), e.getY(), this.getZ()) > r * r) continue;
            int ward = ElementWard.cold(e);
            if (ward >= 2) continue;
            float dmg = 2.0f * (1.0f - 0.5f * ward);
            e.hurtServer(level, this.damageSources().freeze(), dmg);
            e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 0), null);
            e.setTicksFrozen(Math.min(e.getTicksRequiredToFreeze() + 40, e.getTicksFrozen() + 30));
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
        this.bar.removeAllPlayers();
    }

    // ------------------------------------------------------------------ 저장

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putBoolean("CrewSpawned", this.crewSpawned);
        int[] ids = new int[this.crew.size() * 4];
        for (int i = 0; i < this.crew.size(); i++) {
            int[] u = net.minecraft.core.UUIDUtil.uuidToIntArray(this.crew.get(i));
            System.arraycopy(u, 0, ids, i * 4, 4);
        }
        out.putIntArray("Crew", ids);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        this.crewSpawned = in.getBooleanOr("CrewSpawned", false);
        int[] ids = in.getIntArray("Crew").orElse(new int[0]);
        this.crew.clear();
        for (int i = 0; i + 3 < ids.length; i += 4) {
            this.crew.add(net.minecraft.core.UUIDUtil.uuidFromIntArray(new int[]{ids[i], ids[i + 1], ids[i + 2], ids[i + 3]}));
        }
    }
}
