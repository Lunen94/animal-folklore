package com.example.animalfolklore.peril;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.jspecify.annotations.Nullable;

/**
 * 순임금 (중국 『서경』 「순전」·『사기』) — 요임금에게 천하를 물려받은 성군. 혼돈·궁기·도올·도철 사흉을 사방 끝으로 유배하여
 * 천하를 바로잡았다. 이 모드에서는 <b>신급 우호 NPC</b>.
 * <ul>
 *   <li>사흉의 증표 넷(혼돈의 심장·궁기의 날개깃·도올의 엄니·도철의 뿔)을 모두 지닌 플레이어가 하늘 아래에 있으면
 *       곁에 내려온다 ({@link #onPlayerTick}, 플레이어마다 10분에 한 번까지). 5분 동안 머물다 하늘로 돌아간다.</li>
 *   <li>우클릭하면 증표를 하나씩 받고, 사흉을 다시 봉인해 준 것에 고마워하며 보상을 준다.
 *       그리고 사흉은 언젠가 또 빠져나올 테니 그때 다시 부탁한다는 말을 남기고 하늘로 올라간다.</li>
 *   <li>증표가 모자라면 무엇이 모자란지 알려 준다. 다치지 않고, 밀리지 않는다.</li>
 * </ul>
 */
public class ShunEntity extends PathfinderMob {
    /** 0 평소 · 1 오현금을 탐 · 2 두 팔을 벌려 축복함. */
    private static final EntityDataAccessor<Integer> DATA_MODE = SynchedEntityData.defineId(ShunEntity.class, EntityDataSerializers.INT);
    private static final int STAY = 6000;                // 5분 머무름
    private static final int VISIT_COOLDOWN = 12000;     // 같은 플레이어에게 10분에 한 번까지 내려옴
    private static final int LINE_TICKS = 70;            // 대사 사이 3.5초
    private static final String NEXT_VISIT = "animalfolklore_shun_next_visit";
    private static final String[] TALK = {"thanks", "reward", "warning", "farewell"};

    private int stay = STAY;
    /** 대화 단계 (-1 = 대화 없음). */
    private int talkStage = -1;
    private int talkTicks;
    private @Nullable UUID talkTo;

    public ShunEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 200.0)
                .add(Attributes.MOVEMENT_SPEED, 0.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_MODE, 0);
    }

    public int mode() {
        return this.entityData.get(DATA_MODE);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 12.0f, 1.0f));
        this.goalSelector.addGoal(2, new RandomLookAroundGoal(this));
    }

    // ------------------------------------------------------------------ 내려옴 · 올라감

    /** 사흉의 증표 넷을 모두 지닌 플레이어가 하늘 아래 있으면 곁에 내려온다. */
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 100 != 0 || player.isSpectator()) return;
        ServerLevel level = (ServerLevel) player.level();
        if (level.dimension() != Level.OVERWORLD || !missing(player.getInventory()).isEmpty()) return;
        long now = level.getGameTime();
        if (now < player.getPersistentData().getLongOr(NEXT_VISIT, 0L) || !level.canSeeSky(player.blockPosition())) return;
        if (!level.getEntitiesOfClass(ShunEntity.class, player.getBoundingBox().inflate(64)).isEmpty()) return;
        double a = Math.toRadians(player.getYRot() + 90.0);
        int x = Mth.floor(player.getX() + Math.cos(a) * 5), z = Mth.floor(player.getZ() + Math.sin(a) * 5);
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        if (Math.abs(y - player.getY()) > 6) {
            x = player.getBlockX();
            z = player.getBlockZ();
            y = player.getBlockY();
        }
        ShunEntity shun = PerilRegistry.SHUN.get().create(level, EntitySpawnReason.EVENT);
        if (shun == null) return;
        shun.snapTo(x + 0.5, y, z + 0.5, player.getYRot() + 180.0f, 0.0f);
        level.addFreshEntity(shun);
        shun.descend(level);
        player.getPersistentData().putLong(NEXT_VISIT, now + VISIT_COOLDOWN);
        player.displayClientMessage(Component.translatable("message.animalfolklore.shun.arrive").withStyle(ChatFormatting.GOLD), false);
    }

    private void descend(ServerLevel level) {
        level.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 2.0, this.getZ(), 120, 1.2, 3.0, 1.2, 0.06);
        level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.3, this.getZ(), 40, 1.5, 0.2, 1.5, 0.02);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), PerilRegistry.SHUN_GONG.get(), SoundSource.NEUTRAL, 3.0f, 1.0f);
    }

    private void ascend(ServerLevel level) {
        level.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 2.0, this.getZ(), 120, 1.0, 3.0, 1.0, 0.1);
        level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.3, this.getZ(), 40, 1.5, 0.2, 1.5, 0.02);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), PerilRegistry.SHUN_GONG.get(), SoundSource.NEUTRAL, 2.0f, 1.3f);
        this.discard();
    }

    // ------------------------------------------------------------------ 증표 받기 · 대화

    private static List<Item> tokens() {
        return List.of(PerilRegistry.HUNDUN_HEART.get(), PerilRegistry.QIONGQI_WING.get(), PerilRegistry.TAOWU_TUSK.get(), PerilRegistry.TAOTIE_HORN.get());
    }

    private static List<Item> missing(Inventory inv) {
        List<Item> out = new ArrayList<>();
        for (Item it : tokens()) {
            boolean found = false;
            for (int i = 0; i < inv.getContainerSize() && !found; i++) found = inv.getItem(i).is(it);
            if (!found) out.add(it);
        }
        return out;
    }

    private static void takeOne(Inventory inv, Item item) {
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (s.is(item)) {
                s.shrink(1);
                return;
            }
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!(this.level() instanceof ServerLevel level) || hand != InteractionHand.MAIN_HAND) return InteractionResult.SUCCESS;
        if (this.talkStage >= 0) return InteractionResult.SUCCESS;
        List<Item> lack = missing(player.getInventory());
        if (!lack.isEmpty()) {
            MutableComponent names = Component.empty();
            for (int i = 0; i < lack.size(); i++) {
                if (i > 0) names.append(", ");
                names.append(lack.get(i).getName());
            }
            this.say(player, "message.animalfolklore.shun.need", names);
            return InteractionResult.SUCCESS;
        }
        for (Item it : tokens()) takeOne(player.getInventory(), it);
        this.talkTo = player.getUUID();
        this.talkStage = 0;
        this.talkTicks = 0;
        this.stay = Math.max(this.stay, LINE_TICKS * TALK.length + 20);
        this.entityData.set(DATA_MODE, 1);
        level.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 3.0, this.getZ(), 40, 0.8, 0.6, 0.8, 0.03);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), PerilRegistry.SHUN_SONG.get(), SoundSource.NEUTRAL, 2.0f, 1.0f);
        this.say(player, "message.animalfolklore.shun.thanks");
        return InteractionResult.SUCCESS;
    }

    private void say(Player player, String key, Object... args) {
        player.displayClientMessage(Component.translatable("message.animalfolklore.shun.name").withStyle(ChatFormatting.GOLD)
                .append(Component.translatable(key, args).withStyle(ChatFormatting.YELLOW)), false);
    }

    /** 보상: 순임금의 진기 1 · 마법이 부여된 황금 사과 3 · 다이아몬드 24 · 에메랄드 48 + 마을의 영웅 II (마크 하루) · 행운 (마크 사흘). */
    private static void reward(ServerLevel level, Player player) {
        for (ItemStack s : List.of(new ItemStack(PerilRegistry.SHUN_ESSENCE.get()), new ItemStack(Items.ENCHANTED_GOLDEN_APPLE, 3),
                new ItemStack(Items.DIAMOND, 24), new ItemStack(Items.EMERALD, 48))) {
            if (!player.getInventory().add(s)) player.drop(s, false);
        }
        player.addEffect(new MobEffectInstance(MobEffects.HERO_OF_THE_VILLAGE, 24000, 1));
        player.addEffect(new MobEffectInstance(MobEffects.LUCK, 72000, 0));   // 마크 사흘
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY() + 1.0, player.getZ(), 30, 0.6, 0.8, 0.6, 0.02);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.level() instanceof ServerLevel level)) return;
        if (this.tickCount % 10 == 0) {
            level.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 2.5, this.getZ(), 1, 0.6, 1.2, 0.6, 0.01);
        }
        if (this.talkStage >= 0) {
            if (++this.talkTicks < LINE_TICKS) return;
            this.talkTicks = 0;
            this.talkStage++;
            if (this.talkStage >= TALK.length) {
                this.ascend(level);
                return;
            }
            Player p = this.talkTo == null ? null : level.getPlayerByUUID(this.talkTo);
            this.entityData.set(DATA_MODE, this.talkStage == 1 ? 2 : 0);
            if (p != null) {
                if (this.talkStage == 1) reward(level, p);
                this.say(p, "message.animalfolklore.shun." + TALK[this.talkStage]);
            }
            return;
        }
        if (--this.stay <= 0) this.ascend(level);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurtServer(level, source, amount);
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(Entity entity) {
    }

    @Override
    public boolean removeWhenFarAway(double dist) {
        return false;
    }

    @Override
    public boolean isAffectedByPotions() {
        return false;
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("Stay", this.stay);
        output.putInt("TalkStage", this.talkStage);
        output.putInt("TalkTicks", this.talkTicks);
        if (this.talkTo != null) output.putString("TalkTo", this.talkTo.toString());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.stay = input.getIntOr("Stay", STAY);
        this.talkStage = input.getIntOr("TalkStage", -1);
        this.talkTicks = input.getIntOr("TalkTicks", 0);
        String who = input.getStringOr("TalkTo", "");
        this.talkTo = who.isEmpty() ? null : UUID.fromString(who);
    }
}
