package com.example.animalfolklore.norse.dvergr;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.norse.DvergrEntity;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.jspecify.annotations.Nullable;

/**
 * 드베르그 마을마다의 기억 (사용자 결정 2026-12-22): 누가 얼마나 훔쳤나, 누구에게 적대인가, 파프니르가 쓰러졌나.
 * <ul>
 *   <li>마을 상자에서 꺼낸 양과 마을에 쌓인 금속 블록을 캔 양을 사람마다 더한다. 도로 넣으면 그만큼 줄어든다.</li>
 *   <li>철 16 · 구리 16 · 금 8 이상, 그 밖의 물건은 1개라도 가져가면 그 사람에게 마을 전체가 적대로 돌아선다 (조각은 세지 않는다).</li>
 *   <li>그 마을의 파프니르가 쓰러지면 적대가 풀리고, 그 뒤로는 무엇을 가져가도 훔친 것으로 치지 않는다.</li>
 * </ul>
 */
public final class DvergrVillages extends SavedData {
    public static final TagKey<Structure> TAG = TagKey.create(Registries.STRUCTURE, AnimalFolklore.id("dvergr_village"));
    public static final long NONE = Long.MIN_VALUE;
    private static final int[] LIMIT = {16, 16, 8, 1, 1};                      // 철, 구리, 금, 신화 금속, 그 밖

    private static final class Memory {
        boolean freed;
        final Set<UUID> foes = new HashSet<>();
        final Map<UUID, int[]> taken = new HashMap<>();
    }

    private record Tally(UUID who, List<Integer> n) {
        static final Codec<Tally> CODEC = RecordCodecBuilder.create(i -> i.group(UUIDUtil.CODEC.fieldOf("who").forGetter(Tally::who),
                Codec.INT.listOf().fieldOf("n").forGetter(Tally::n)).apply(i, Tally::new));
    }

    private record Entry(long id, boolean freed, List<UUID> foes, List<Tally> taken) {
        static final Codec<Entry> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.LONG.fieldOf("id").forGetter(Entry::id), Codec.BOOL.fieldOf("freed").forGetter(Entry::freed),
                UUIDUtil.CODEC.listOf().fieldOf("foes").forGetter(Entry::foes), Tally.CODEC.listOf().fieldOf("taken").forGetter(Entry::taken)).apply(i, Entry::new));
    }

    public static final Codec<DvergrVillages> CODEC = Entry.CODEC.listOf().xmap(DvergrVillages::new, DvergrVillages::entries);
    public static final SavedDataType<DvergrVillages> TYPE = new SavedDataType<>("animalfolklore_dvergr_villages", DvergrVillages::new, CODEC, null);

    private final Map<Long, Memory> villages = new HashMap<>();

    public DvergrVillages() {}

    private DvergrVillages(List<Entry> list) {
        for (Entry e : list) {
            Memory m = new Memory();
            m.freed = e.freed;
            m.foes.addAll(e.foes);
            for (Tally t : e.taken) {
                int[] n = new int[LIMIT.length];
                for (int k = 0; k < Math.min(n.length, t.n.size()); k++) n[k] = t.n.get(k);
                m.taken.put(t.who, n);
            }
            this.villages.put(e.id, m);
        }
    }

    private List<Entry> entries() {
        List<Entry> out = new ArrayList<>();
        this.villages.forEach((id, m) -> out.add(new Entry(id, m.freed, List.copyOf(m.foes),
                m.taken.entrySet().stream().map(t -> new Tally(t.getKey(), Arrays.stream(t.getValue()).boxed().toList())).toList())));
        return out;
    }

    public static DvergrVillages get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(TYPE);
    }

    private Memory memory(long id) {
        return this.villages.computeIfAbsent(id, k -> new Memory());
    }

    // ---------------------------------------------------------------- 어느 마을인가
    public record Place(long id, DvergrVillagePiece piece) {}

    public static @Nullable Place at(ServerLevel level, BlockPos pos) {
        var start = level.structureManager().getStructureWithPieceAt(pos, TAG);
        if (!start.isValid()) return null;
        for (var p : start.getPieces()) if (p instanceof DvergrVillagePiece v && v.getBoundingBox().isInside(pos)) return new Place(v.key(), v);
        return null;
    }

    // ---------------------------------------------------------------- 적대
    public static boolean hostile(ServerLevel level, long village, Player p) {
        if (village == NONE) return false;
        Memory m = get(level).villages.get(village);
        return m != null && !m.freed && m.foes.contains(p.getUUID());
    }

    /** 파프니르가 쓰러졌다: 적대를 풀고 절도 판정을 끝낸다. */
    public static void free(ServerLevel level, long village) {
        if (village == NONE) return;
        DvergrVillages data = get(level);
        Memory m = data.memory(village);
        if (m.freed) return;
        m.freed = true;
        m.foes.clear();
        m.taken.clear();
        data.setDirty();
        for (DvergrEntity d : level.getEntities(com.example.animalfolklore.norse.NorseRegistry.DVERGR.get(), d -> d.village() == village)) d.calm();
    }

    public static boolean freed(ServerLevel level, long village) {
        Memory m = get(level).villages.get(village);
        return m != null && m.freed;
    }

    /** 지금까지 가져간 양에 이번 것을 더해 본다. store = 기록에 남긴다. 한계를 넘으면 마을이 돌아선다. */
    private static void judge(ServerLevel level, long village, ServerPlayer p, int[] delta, boolean store) {
        DvergrVillages data = get(level);
        Memory m = data.memory(village);
        if (m.freed) return;
        int[] have = m.taken.computeIfAbsent(p.getUUID(), k -> new int[LIMIT.length]);
        boolean theft = false;
        for (int k = 0; k < LIMIT.length; k++) {
            theft |= have[k] + delta[k] >= LIMIT[k];
            if (store) have[k] += delta[k];
        }
        if (store) data.setDirty();
        if (!theft || !m.foes.add(p.getUUID())) return;
        data.setDirty();
        p.displayClientMessage(Component.translatable("message.animalfolklore.dvergr.theft").withStyle(ChatFormatting.RED), true);
        level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ANVIL_LAND, SoundSource.NEUTRAL, 2.0f, 0.5f);
        for (DvergrEntity d : level.getEntities(com.example.animalfolklore.norse.NorseRegistry.DVERGR.get(), d -> d.village() == village)) d.setTarget(p);
    }

    // ---------------------------------------------------------------- 세기
    private static void count(int[] n, ItemStack s, int sign) {
        if (s.isEmpty()) return;
        Item i = s.getItem();
        int c = s.getCount() * sign;
        if (i == Items.IRON_NUGGET || i == Items.GOLD_NUGGET || i == Items.COPPER_NUGGET) return;
        if (i == Items.IRON_INGOT || i == Items.RAW_IRON) n[0] += c;
        else if (i == Items.IRON_BLOCK || i == Items.RAW_IRON_BLOCK) n[0] += 9 * c;
        else if (i == Items.COPPER_INGOT || i == Items.RAW_COPPER) n[1] += c;
        else if (i == Items.COPPER_BLOCK || i == Items.RAW_COPPER_BLOCK) n[1] += 9 * c;
        else if (i == Items.GOLD_INGOT || i == Items.RAW_GOLD) n[2] += c;
        else if (i == Items.GOLD_BLOCK || i == Items.RAW_GOLD_BLOCK) n[2] += 9 * c;
        else if (i == DvergrRegistry.ORICHALCUM.get() || i == DvergrRegistry.ADAMANTITE.get()) n[3] += c;
        else n[4] += c;
    }

    private static int[] count(Container c) {
        int[] n = new int[LIMIT.length];
        for (int i = 0; i < c.getContainerSize(); i++) count(n, c.getItem(i), 1);
        return n;
    }

    // ---------------------------------------------------------------- 상자 지켜보기
    private record Watch(AbstractContainerMenu menu, Container box, long village, int[] before) {
        int[] taken() {
            int[] now = count(this.box), out = new int[now.length];
            for (int k = 0; k < now.length; k++) out[k] = this.before[k] - now[k];
            return out;
        }
    }

    private static final Map<UUID, BlockPos> CLICKED = new HashMap<>();
    private static final Map<UUID, Watch> WATCH = new HashMap<>();

    public static void onClick(PlayerInteractEvent.RightClickBlock e) {
        if (e.getEntity() instanceof ServerPlayer p) CLICKED.put(p.getUUID(), e.getPos().immutable());
    }

    public static void onOpen(PlayerContainerEvent.Open e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !(e.getContainer() instanceof ChestMenu menu) || p.isCreative() || p.isSpectator()) return;
        BlockPos pos = CLICKED.remove(p.getUUID());
        if (pos == null) return;
        watch((ServerLevel) p.level(), p, menu, pos);
    }

    static void watch(ServerLevel level, ServerPlayer p, ChestMenu menu, BlockPos pos) {
        Place v = at(level, pos);
        if (v == null || !v.piece.isVillageChest(pos) || freed(level, v.id)) return;
        WATCH.put(p.getUUID(), new Watch(menu, menu.getContainer(), v.id, count(menu.getContainer())));
    }

    public static void onTick(PlayerTickEvent.Post e) {
        if (WATCH.isEmpty() || !(e.getEntity() instanceof ServerPlayer p)) return;
        look(p);
    }

    static void look(ServerPlayer p) {
        Watch w = WATCH.get(p.getUUID());
        if (w == null) return;
        boolean open = p.containerMenu == w.menu;
        judge((ServerLevel) p.level(), w.village, p, w.taken(), !open);
        if (!open) WATCH.remove(p.getUUID());
    }

    /** 마을 상자를 부수거나 쌓인 금속 블록을 캐면 그것도 가져간 것이다. */
    public static void onBreak(BlockEvent.BreakEvent e) {
        if (e.isCanceled() || !(e.getPlayer() instanceof ServerPlayer p) || p.isCreative() || !(e.getLevel() instanceof ServerLevel level)) return;
        BlockPos pos = e.getPos();
        var be = level.getBlockEntity(pos);
        boolean metal = e.getState().is(net.minecraft.world.level.block.Blocks.IRON_BLOCK) || e.getState().is(net.minecraft.world.level.block.Blocks.GOLD_BLOCK)
                || e.getState().is(net.minecraft.world.level.block.Blocks.COPPER_BLOCK);
        if (!metal && !(be instanceof RandomizableContainerBlockEntity)) return;
        Place v = at(level, pos);
        if (v == null || freed(level, v.id)) return;
        int[] n = new int[LIMIT.length];
        if (metal) {
            if (v.piece.storedMetal(pos) == null) return;
            count(n, new ItemStack(e.getState().getBlock()), 1);
        } else {
            if (!v.piece.isVillageChest(pos)) return;
            RandomizableContainerBlockEntity box = (RandomizableContainerBlockEntity) be;
            box.unpackLootTable(p);
            n = count(box);
        }
        judge(level, v.id, p, n, true);
    }
}
