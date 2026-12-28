package com.example.animalfolklore.gear;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.gear.ElementCycle.Element;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.jspecify.annotations.Nullable;

/**
 * 날씨와 고장 (사용자 요청 2026-12-26: "날씨에 따른 디버프, 환경에 따른 추가 스탯". 하드하지 않게).
 * <ul>
 *   <li><b>날씨</b>: 하늘 아래에서 비·뇌우·눈·한낮 더위를 맞으면 조금 느려진다. 피해는 없다. 지붕 밑이면 사라지고,
 *       그 날씨에 맞는 방어구 한 부위면 절반, 두 부위면 막는다. 눈은 불 피운 모닥불 곁(4블록)에서도 막힌다.</li>
 *   <li><b>고장</b>: 있는 곳마다 능력치 하나가 오른다. 그 고장과 맞는 속성의 방어구를 두 부위 넘게 입으면 두 배.</li>
 * </ul>
 * 수치는 작업자 안. 여기 두 표만 고치면 된다.
 */
public final class Climate {
    private Climate() {}

    private static final AttributeModifier.Operation MUL = AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, ADD = AttributeModifier.Operation.ADD_VALUE;

    private static TagKey<Biome> c(String name) {
        return TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("c", name));
    }

    /** 오르는 능력치 하나. percent 면 화면에 % 로 보인다. */
    record Change(Holder<Attribute> attribute, String key, double amount, AttributeModifier.Operation op, boolean percent) {
        Component text(double times) {
            double v = this.amount * times * (this.percent ? 100 : 1);
            return Component.translatable("stat.animalfolklore." + this.key).append(" " + (v > 0 ? "+" : "−") + StatSheet.number(Math.abs(v)) + (this.percent ? "%" : ""));
        }
    }

    private static final Change MOVE_UP = new Change(Attributes.MOVEMENT_SPEED, "move_speed", 0.05, MUL, true);

    public enum Region {
        NONE(null, null), END(Element.GOLD, new Change(Attributes.JUMP_STRENGTH, "jump", 0.10, MUL, true)),
        NETHER(Element.FIRE, new Change(Attributes.ATTACK_DAMAGE, "attack", 0.05, MUL, true)),
        CAVE(Element.METAL, new Change(Attributes.BLOCK_BREAK_SPEED, "mining", 0.10, MUL, true)),
        SNOW(Element.METAL, new Change(Attributes.ARMOR, "armor", 2.0, ADD, false)),
        DESERT(Element.FIRE, new Change(Attributes.ATTACK_DAMAGE, "attack", 0.05, MUL, true)),
        JUNGLE(Element.WIND, new Change(Attributes.JUMP_STRENGTH, "jump", 0.10, MUL, true)),
        SWAMP(Element.WATER, new Change(Attributes.LUCK, "luck", 1.0, ADD, false)),
        SEA(Element.WATER, new Change(NeoForgeMod.SWIM_SPEED, "swim_speed", 0.15, MUL, true)),
        MOUNTAIN(Element.WIND, new Change(Attributes.KNOCKBACK_RESISTANCE, "knockback", 0.10, ADD, true)),
        FOREST(Element.METAL, MOVE_UP),
        PLAINS(Element.WIND, new Change(Attributes.ATTACK_SPEED, "attack_speed", 0.05, MUL, true));

        final @Nullable Element element;
        final @Nullable Change change;

        Region(@Nullable Element element, @Nullable Change change) {
            this.element = element;
            this.change = change;
        }

        String key() {
            return this.name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    public enum Weather {
        CLEAR(List.of()),
        RAIN(List.of(slow(0.05), swing(0.05)), Element.WATER),
        STORM(List.of(slow(0.08), swing(0.08)), Element.WIND, Element.WATER),
        COLD(List.of(slow(0.08), dig(0.10)), Element.METAL, Element.FIRE),
        HEAT(List.of(swing(0.05), dig(0.10)), Element.FIRE, Element.WATER);

        final List<Change> changes;
        final List<Element> wards;

        Weather(List<Change> changes, Element... wards) {
            this.changes = changes;
            this.wards = List.of(wards);
        }

        String key() {
            return this.name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    private static Change slow(double n) {
        return new Change(Attributes.MOVEMENT_SPEED, "move_speed", -n, MUL, true);
    }

    private static Change swing(double n) {
        return new Change(Attributes.ATTACK_SPEED, "attack_speed", -n, MUL, true);
    }

    private static Change dig(double n) {
        return new Change(Attributes.BLOCK_BREAK_SPEED, "mining", -n, MUL, true);
    }

    /** 지금 상태. shield: 날씨를 막는 부위 수(0·1·2, −1 이면 {@link #fervent} 세트라 1.5배로 받는다), fervent: 고장의 효과도 1.5배, warm: 모닥불 곁, attuned: 고장과 맞는 방어구 두 부위 이상. */
    public record State(Region region, boolean attuned, Weather weather, int shield, boolean warm, boolean fervent) {
        double weatherScale() {
            return this.warm || this.shield >= 2 ? 0.0 : this.shield < 0 ? 1.5 : this.shield == 1 ? 0.5 : 1.0;
        }

        double regionScale() {
            return (this.attuned ? 2.0 : 1.0) * (this.fervent ? 1.5 : 1.0);
        }
    }

    // ------------------------------------------------------------------ 어디에, 어떤 날씨에 있는가

    static Region regionAt(Level level, BlockPos pos) {
        if (level.dimension() == Level.END) return Region.END;
        if (level.dimension() == Level.NETHER) return Region.NETHER;
        Holder<Biome> b = level.getBiome(pos);
        if (level.dimension() == Level.OVERWORLD && (b.is(c("is_cave")) || pos.getY() < 40 && !level.canSeeSky(pos))) return Region.CAVE;
        if (b.is(c("is_snowy"))) return Region.SNOW;
        if (b.is(c("is_desert")) || b.is(BiomeTags.IS_BADLANDS) || b.is(BiomeTags.IS_SAVANNA)) return Region.DESERT;
        if (b.is(BiomeTags.IS_JUNGLE)) return Region.JUNGLE;
        if (b.is(c("is_swamp")) || b.is(c("is_mushroom"))) return Region.SWAMP;
        if (b.is(BiomeTags.IS_OCEAN) || b.is(BiomeTags.IS_RIVER) || b.is(BiomeTags.IS_BEACH)) return Region.SEA;
        if (b.is(BiomeTags.IS_MOUNTAIN) || b.is(BiomeTags.IS_HILL)) return Region.MOUNTAIN;
        if (b.is(BiomeTags.IS_FOREST) || b.is(BiomeTags.IS_TAIGA)) return Region.FOREST;
        return b.is(c("is_plains")) ? Region.PLAINS : Region.NONE;
    }

    private static Weather weatherAt(Player p, Level level) {
        BlockPos pos = p.blockPosition().above();
        if (p.isInWater() || !level.dimensionType().hasSkyLight() || !level.canSeeSky(pos)) return Weather.CLEAR;
        Holder<Biome> b = level.getBiome(pos);
        if (level.isRaining()) {
            return switch (b.value().getPrecipitationAt(pos, level.getSeaLevel())) {
                case RAIN -> level.isThundering() ? Weather.STORM : Weather.RAIN;
                case SNOW -> Weather.COLD;
                case NONE -> Weather.CLEAR;
            };
        }
        long time = level.getDayTime() % 24000L;
        boolean noon = time > 3000 && time < 9000;
        return noon && (b.is(c("is_desert")) || b.is(BiomeTags.IS_BADLANDS)) && !p.hasEffect(MobEffects.FIRE_RESISTANCE) ? Weather.HEAT : Weather.CLEAR;
    }

    private static int pieces(Player p, List<Element> elements, boolean fur) {
        int n = 0;
        for (EquipmentSlot s : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack stack = p.getItemBySlot(s);
            DamageRules.Ward w = DamageRules.ward(stack);
            if (w != null && w.element() != null && (w.element() == Element.GOLD || elements.contains(w.element())) || fur && stack.is(ItemTags.FREEZE_IMMUNE_WEARABLES)) n++;
        }
        return n;
    }

    private static boolean campfire(Player p, Level level) {
        for (BlockPos q : BlockPos.betweenClosed(p.blockPosition().offset(-4, -2, -4), p.blockPosition().offset(4, 2, 4))) {
            BlockState s = level.getBlockState(q);
            if (s.is(BlockTags.CAMPFIRES) && s.getValue(BlockStateProperties.LIT)) return true;
        }
        return false;
    }

    /** 내열 비늘 네 벌은 더위, 쇠바늘 흰털 네 벌은 추위에서 고장의 이로움도 날씨의 해로움도 1.5배 (사용자 결정 2026-12-28). 우산과 모닥불은 그대로 막는다. */
    private static boolean fervent(Player p, boolean hot, boolean cold) {
        if (!hot && !cold) return false;
        SetBonus b = SetBonus.of(p);
        return hot && b == SetBonus.HEAT_SCALE || cold && b == SetBonus.BRISTLE;
    }

    /** 중간보스 세트: 필방은 더위, 육오는 추위의 고장을 1.5배로 누리면서 그 날씨에는 해를 입지 않는다. 먹빛 물비단은 비·뇌우, 라이주는 뇌우를 받지 않는다. */
    private static boolean immune(Player p, Weather w) {
        SetBonus b = w == Weather.CLEAR ? null : SetBonus.of(p);
        return b == SetBonus.QILIN || (b == SetBonus.INK_SILK || b == SetBonus.AZURE_DRAGON) && (w == Weather.RAIN || w == Weather.STORM) || b == SetBonus.RAIJU && w == Weather.STORM || b == SetBonus.BIFANG && w == Weather.HEAT || b == SetBonus.LUWU && w == Weather.COLD;
    }

    private static boolean home(Player p, Region r) {
        SetBonus b = SetBonus.of(p);
        return b == SetBonus.QILIN || (r == Region.NETHER || r == Region.DESERT) && b == SetBonus.BIFANG || r == Region.SNOW && b == SetBonus.LUWU;
    }

    static State look(Player p, Region region, Weather weather) {
        int shield = weather == Weather.CLEAR ? 0 : com.example.animalfolklore.craft.CommonGear.holdsUmbrella(p) || immune(p, weather) ? 2 : fervent(p, weather == Weather.HEAT, weather == Weather.COLD) ? -1 : Math.min(2, pieces(p, weather.wards, weather == Weather.COLD));
        return new State(region, region.element != null && pieces(p, List.of(region.element), false) >= 2, weather, shield,
                weather == Weather.COLD && shield < 2 && campfire(p, p.level()), fervent(p, region == Region.NETHER || region == Region.DESERT, region == Region.SNOW) || home(p, region));
    }

    // ------------------------------------------------------------------ 매 1초

    private static final class Track {
        State state = new State(Region.NONE, false, Weather.CLEAR, 0, false, false);
        Region region = Region.NONE;
        Weather weather = Weather.CLEAR;
        int same;
        final Map<Weather, Long> told = new HashMap<>();
    }

    private static final Map<UUID, Track> TRACKS = new HashMap<>();
    private static final List<Holder<Attribute>> TOUCHED = List.of(Attributes.MOVEMENT_SPEED, Attributes.ATTACK_SPEED, Attributes.ATTACK_DAMAGE, Attributes.ARMOR, Attributes.KNOCKBACK_RESISTANCE,
            Attributes.BLOCK_BREAK_SPEED, NeoForgeMod.SWIM_SPEED, Attributes.JUMP_STRENGTH, Attributes.LUCK);

    public static State of(Player p) {
        Track t = TRACKS.get(p.getUUID());
        return t == null ? new State(Region.NONE, false, Weather.CLEAR, 0, false, false) : t.state;
    }

    public static void onTick(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        if (p.tickCount % 20 != 7 || !(p.level() instanceof ServerLevel level)) return;
        Track t = TRACKS.computeIfAbsent(p.getUUID(), k -> new Track());
        Region region = regionAt(level, p.blockPosition());
        Weather weather = weatherAt(p, level);
        // 나무 그늘이나 고장의 경계를 드나들 때 깜빡이지 않게 2초 이어져야 바꾼다
        if (region == t.region && weather == t.weather) t.same++;
        else {
            t.region = region;
            t.weather = weather;
            t.same = 0;
        }
        if (t.same >= 2 || t.state.region() == Region.NONE && t.state.weather() == Weather.CLEAR) {
            Weather before = t.state.weather();
            t.state = look(p, region, weather);
            if (weather != before && weather != Weather.CLEAR) tell(p, t, level.getGameTime());
        } else t.state = look(p, t.state.region(), t.state.weather());
        apply(p, t.state);
        // 가라카사 우산: 날씨를 막는 동안 10초마다 내구도 1
        if (t.state.weather() != Weather.CLEAR && p.tickCount % 200 == 7) com.example.animalfolklore.craft.CommonGear.wearUmbrella(p);
    }

    /** 자동 시험: 뇌우에서 우산이 막는 부위 수 (2 = 다 막음). */
    public static int umbrellaShield(Player p) {
        return look(p, Region.NONE, Weather.STORM).shield();
    }

    /** 날씨가 몸에 닿기 시작하면 화면 아래에 한 줄. 같은 날씨는 5분에 한 번만. */
    private static void tell(Player p, Track t, long now) {
        if (now - t.told.getOrDefault(t.state.weather(), -6000L) < 6000L) return;
        t.told.put(t.state.weather(), now);
        p.displayClientMessage(Component.translatable("climate.animalfolklore.tell." + t.state.weather().key() + (t.state.weatherScale() == 0.0 ? ".safe" : "")).withStyle(ChatFormatting.GRAY), true);
    }

    static void apply(Player p, State s) {
        for (Holder<Attribute> a : TOUCHED) {
            Change r = s.region().change != null && s.region().change.attribute().equals(a) ? s.region().change : null, w = null;
            for (Change q : s.weather().changes) if (q.attribute().equals(a)) w = q;
            set(p, a, AnimalFolklore.id("climate_region"), r, s.regionScale());
            set(p, a, AnimalFolklore.id("climate_weather"), w, s.weatherScale());
        }
    }

    private static void set(Player p, Holder<Attribute> attribute, Identifier id, @Nullable Change change, double times) {
        var a = p.getAttribute(attribute);
        if (a == null) return;
        AttributeModifier now = a.getModifier(id);
        double amount = change == null ? 0.0 : change.amount() * times;
        if (amount == 0.0) {
            if (now != null) a.removeModifier(id);
        } else if (now == null || now.amount() != amount) a.addOrUpdateTransientModifier(new AttributeModifier(id, amount, change.op()));
    }

    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        TRACKS.remove(event.getEntity().getUUID());
    }

    // ------------------------------------------------------------------ 상태창의 글

    static List<Component> lines(State s) {
        List<Component> out = new ArrayList<>();
        String k = "climate.animalfolklore.";
        out.add(Component.translatable(k + "region." + s.region().key()).withStyle(ChatFormatting.WHITE));
        if (s.region().change != null) {
            out.add(s.region().change.text(s.regionScale()).copy().withStyle(ChatFormatting.GREEN));
            out.add(Component.translatable(k + (s.fervent() && s.attuned() ? "fervent" : s.attuned() ? "attuned" : "attune"), Component.translatable("element.animalfolklore." + s.region().element.key())).withStyle(ChatFormatting.GRAY));
        }
        out.add(Component.translatable(k + "weather." + s.weather().key()).withStyle(ChatFormatting.WHITE));
        if (s.weather() != Weather.CLEAR) {
            if (s.weatherScale() > 0.0) for (Change c : s.weather().changes) out.add(c.text(s.weatherScale()).copy().withStyle(ChatFormatting.RED));
            out.add(Component.translatable(k + (s.warm() ? "warm" : s.shield() >= 2 ? "shielded" : s.shield() == 1 ? "half" : s.shield() < 0 ? "harsh" : "hint." + s.weather().key())).withStyle(ChatFormatting.GRAY));
        }
        return out;
    }
}
