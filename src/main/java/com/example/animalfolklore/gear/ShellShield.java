package com.example.animalfolklore.gear;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.aspido.AspidoRegistry;
import io.netty.buffer.ByteBuf;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 보호막 (사용자 결정 2026-12-28): 체력 위에 덮인다. 모든 피해를 방어력·저항 없이 그대로(고정 피해로) 받고, 체력보다 먼저 깎이며,
 * 막아 낸 공격은 맞은 것으로 치지 않는다 (밀려나거나 "다친 시각"이 바뀌지 않는다). 넘치는 피해는 넘친 몫만 평소대로 맞는다.
 * 화면에는 그만큼 하트가 하늘색으로 덮인다 (client/ShellShieldHud). 바닐라의 노란 체력(흡수)과는 따로다. 겹마다 따로 차고, 이지러진 겹은 처음 깎인 때나 마지막으로 다친 때부터 정한 시간이 지나야 다시 찬다.
 */
public final class ShellShield {
    /** 겹: 크기와 다시 차는 데 걸리는 틱. 0 = 대지거북 네 벌, 1 = 대지거북 각반, 2 = 현무 네 벌, 3 = 현무 각반, 4 = 대지거북의 방패(어느 손이든), 5 = 기린 네 벌, 6·7·8 = 진화 투구 2·3·4단계, 9 = 이무기 하의. */
    private static final float[] SIZE = {8.0f, 5.0f, 12.0f, 8.0f, 8.0f, 20.0f, 4.0f, 9.0f, 12.0f, 10.0f};
    private static final int[] CALM = {160, 300, 160, 240, 200, 200, 200, 200, 180, 200};

    /** 서버 → 클라: 남은 보호막과 가득 찼을 때의 크기. */
    public record Show(float left, float max) implements CustomPacketPayload {
        public static final Type<Show> TYPE = new Type<>(AnimalFolklore.id("shell_shield"));
        public static final StreamCodec<ByteBuf, Show> CODEC = StreamCodec.composite(ByteBufCodecs.FLOAT, Show::left, ByteBufCodecs.FLOAT, Show::max, Show::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    private static final class State {
        final float[] left = new float[SIZE.length];
        final long[] since = new long[SIZE.length];
        long struck = -100;
        float blow;
        float max;
        Show told = new Show(0.0f, 0.0f);

        float total() {
            float n = 0;
            for (float f : this.left) n += f;
            return n;
        }

        /** 앞 겹부터 깎는다. 가득 찼던 겹은 지금부터 다시 센다. */
        void take(float n, long now) {
            for (int i = 0; i < this.left.length && n > 0; i++) {
                float t = Math.min(n, this.left[i]);
                if (t <= 0) continue;
                if (this.left[i] >= SIZE[i]) this.since[i] = now;
                this.left[i] -= t;
                n -= t;
            }
        }
    }

    private static final Map<Player, State> STATES = new WeakHashMap<>();

    private ShellShield() {}

    public static void init() {
        NeoForge.EVENT_BUS.addListener(ShellShield::onTick);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, ShellShield::onIncoming);
        NeoForge.EVENT_BUS.addListener(ShellShield::onDamaged);
    }

    private static boolean has(Player p, int layer) {
        return switch (layer) {
            case 0 -> SetBonus.of(p) == SetBonus.TURTLE;
            case 1 -> PieceBonus.turtleLegs(p);
            case 2 -> SetBonus.of(p) == SetBonus.BLACK_TORTOISE;
            case 3 -> PieceBonus.tortoiseLegs(p);
            case 5 -> SetBonus.of(p) == SetBonus.QILIN;
            case 9 -> ImugiSet.legs(p);
            case 6, 7, 8 -> GuardianArmor.level(p, GuardianArmor.Line.WATER) == layer - 5;
            default -> p.getOffhandItem().is(AspidoRegistry.EARTH_TURTLE_SHIELD.get()) || p.getMainHandItem().is(AspidoRegistry.EARTH_TURTLE_SHIELD.get());
        };
    }

    /** 지금 차림으로 가득 찼을 때의 보호막. */
    static float room(Player p) {
        float n = 0;
        for (int i = 0; i < SIZE.length; i++) if (has(p, i)) n += SIZE[i];
        return n;
    }

    private static void tell(Player p, State s) {
        Show now = new Show(s.total(), s.max);
        if (now.equals(s.told)) return;
        s.told = now;
        if (p instanceof ServerPlayer sp && !(sp instanceof net.neoforged.neoforge.common.util.FakePlayer)) PacketDistributor.sendToPlayer(sp, now);
    }

    static void onTick(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        if (p.tickCount % 10 != 0 || !(p.level() instanceof ServerLevel level)) return;
        State s = STATES.get(p);
        boolean any = false;
        for (int i = 0; i < SIZE.length; i++) any |= has(p, i);
        if (s == null && !any) return;
        long now = level.getGameTime();
        if (s == null) {
            STATES.put(p, s = new State());
            java.util.Arrays.fill(s.since, now);
        }
        s.max = 0.0f;
        for (int i = 0; i < SIZE.length; i++) {
            if (!has(p, i)) {
                s.left[i] = 0.0f;
                s.since[i] = now;
                continue;
            }
            s.max += SIZE[i];
            if (s.left[i] < SIZE[i] && now - s.since[i] >= CALM[i]) s.left[i] = SIZE[i];
        }
        tell(p, s);
        if (!any) STATES.remove(p);
    }

    /** 들고 막는 방패가 막아 줄 공격은 보호막이 받지 않는다. */
    private static boolean blocked(Player p, DamageSource src) {
        Vec3 from = src.getSourcePosition();
        return p.isBlocking() && from != null && !src.is(DamageTypeTags.BYPASSES_SHIELD) && p.getViewVector(1.0f).multiply(1, 0, 1).dot(from.subtract(p.position()).multiply(1, 0, 1)) > 0.0;
    }

    static void onIncoming(LivingIncomingDamageEvent event) {
        if (event.isCanceled() || !(event.getEntity() instanceof Player p) || !(p.level() instanceof ServerLevel level) || p.isCreative() || p.isSpectator()) return;
        State s = STATES.get(p);
        DamageSource src = event.getSource();
        if (s == null || src.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || blocked(p, src)) return;
        long now = level.getGameTime();
        boolean quick = src.is(DamageTypeTags.BYPASSES_COOLDOWN);
        float raw = event.getContainer().getOriginalDamage(), hit = raw;
        // 바닐라의 무적 시간 0.5초와 같게: 방금 막은 것보다 센 만큼만 더 깎인다 (불·가시덤불이 매 틱 깎지 않게)
        if (!quick && now - s.struck < 10) {
            if (hit <= s.blow) {
                event.setCanceled(true);
                return;
            }
            hit -= s.blow;
        } else if (!quick && p.invulnerableTime > 10) return;
        float have = s.total();
        if (have <= 0.0f || raw <= 0.0f) return;
        float take = Math.min(hit, have);
        s.take(take, now);
        tell(p, s);
        s.struck = now;
        s.blow = raw;
        level.playSound(null, p.blockPosition(), SoundEvents.SHIELD_BLOCK.value(), SoundSource.PLAYERS, 0.5f, 1.3f);
        if (take >= hit) event.setCanceled(true);
        else event.setAmount(event.getAmount() * (hit - take) / raw);
    }

    private static void onDamaged(LivingDamageEvent.Post event) {
        if (event.getNewDamage() <= 0.0f || !(event.getEntity() instanceof Player p)) return;
        State s = STATES.get(p);
        if (s != null) java.util.Arrays.fill(s.since, p.level().getGameTime());
    }

    // ------------------------------------------------------------------ 자동 시험

    /** 보호막이 있는 세트를 입은 채 부른다. 방패까지 들고 잰다. */
    static void selfTest(ServerLevel level, Player p, StringBuilder out) {
        var off = p.getOffhandItem();
        p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new net.minecraft.world.item.ItemStack(AspidoRegistry.EARTH_TURTLE_SHIELD.get()));
        STATES.remove(p);
        p.setHealth(20.0f);
        onTick(new PlayerTickEvent.Post(p));
        State s = STATES.get(p);
        long now = level.getGameTime();
        out.append(" shield start ").append(s.total());
        for (int t : new int[]{159, 160, 200, 240, 300}) {
            for (int i = 0; i < SIZE.length; i++) if (s.left[i] <= 0) s.since[i] = now - t;
            onTick(new PlayerTickEvent.Post(p));
            out.append(' ').append(t / 20.0).append("s ").append(s.total());
        }
        out.append(" max ").append(s.max);
        float all = s.total();
        for (float f : new float[]{5.0f, 5.0f, 7.0f, all}) {   // 같은 순간의 5 는 무시, 7 은 2 만 더
            if (f == all) s.struck = now - 20;
            var in = new LivingIncomingDamageEvent(p, new DamageContainer(level.damageSources().generic(), f));
            onIncoming(in);
            out.append(String.format(" hit%.0f left %.0f through %.1f;", f, s.total(), in.isCanceled() ? 0.0f : in.getAmount()));
        }
        onTick(new PlayerTickEvent.Post(p));
        out.append(" soon ").append(s.total()).append(" absorption ").append(p.getAbsorptionAmount());
        STATES.remove(p);
        p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, off);
    }
}
