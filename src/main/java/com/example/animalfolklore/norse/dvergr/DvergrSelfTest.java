package com.example.animalfolklore.norse.dvergr;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.dev.DevSection;
import com.example.animalfolklore.norse.DvergrEntity;
import com.example.animalfolklore.norse.NorseRegistry;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;

/** 개발용 (CI 서버 시험, DevSection /afnaglfar 끝에 부른다): 자리 찾기 성공률, 실제 짓기, 상자·주민·파프니르, 교환·제작·절도·해제를 확인해 SMOKE 줄로 남긴다. */
public final class DvergrSelfTest {
    private DvergrSelfTest() {}

    private static void say(String s) {
        System.out.println("SMOKE dvergr " + s);
    }

    public static void run(ServerLevel level) {
        try {
            var holder = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).getOrThrow(net.minecraft.resources.ResourceKey.create(Registries.STRUCTURE, AnimalFolklore.id("dvergr_village")));
            var structure = holder.value();
            var chunks = level.getChunkSource();
            int found = 0, n = 200;
            ChunkPos spot = null;
            DvergrVillagePiece sample = null;
            for (int i = 0; i < n; i++) {
                ChunkPos cp = new ChunkPos(400 + (i % 20) * 24, 400 + (i / 20) * 24);
                var start = structure.generate(holder, level.dimension(), level.registryAccess(), chunks.getGenerator(), chunks.getGenerator().getBiomeSource(), chunks.randomState(),
                        level.getStructureManager(), level.getSeed(), cp, 0, level, b -> true);
                if (!start.isValid()) continue;
                found++;
                var p = (DvergrVillagePiece) start.getPieces().getFirst();
                if (p.plan().size == VillagePlan.MEDIUM && sample == null) { spot = cp; sample = p; }
            }
            say("sites " + found + "/" + n);
            if (sample == null) { say("no medium sample"); return; }
            // 진짜 명령으로 짓는다 (구조물 기록이 청크에 남아야 절도 판정이 된다)
            BoundingBox bb = sample.getBoundingBox();
            for (int cx = bb.minX() >> 4; cx <= bb.maxX() >> 4; cx++) for (int cz = bb.minZ() >> 4; cz <= bb.maxZ() >> 4; cz++) { level.setChunkForced(cx, cz, true); level.getChunk(cx, cz); }
            var start = structure.generate(holder, level.dimension(), level.registryAccess(), chunks.getGenerator(), chunks.getGenerator().getBiomeSource(), chunks.randomState(),
                    level.getStructureManager(), level.getSeed(), spot, 0, level, b -> true);
            level.getChunk(spot.x, spot.z).setStartForStructure(structure, start);
            for (int cx = bb.minX() >> 4; cx <= bb.maxX() >> 4; cx++) for (int cz = bb.minZ() >> 4; cz <= bb.maxZ() >> 4; cz++) {
                level.getChunk(cx, cz).addReferenceForStructure(structure, spot.toLong());
                start.placeInChunk(level, level.structureManager(), chunks.getGenerator(), level.getRandom(), new BoundingBox(cx << 4, level.getMinY(), cz << 4, (cx << 4) + 15, level.getMaxY(), (cz << 4) + 15), new ChunkPos(cx, cz));
            }
            DvergrVillagePiece v = (DvergrVillagePiece) start.getPieces().getFirst();
            VillagePlan plan = v.plan();
            say("placed size " + plan.size + " box " + bb + " folk " + plan.folk.size() + " chests " + plan.chests.size());
            Map<String, Integer> wrong = new TreeMap<>();
            for (int x = plan.minX; x <= plan.maxX; x++) for (int y = plan.minY; y <= plan.maxY; y++) for (int d = plan.minV; d <= plan.maxV; d++) {
                String want = plan.get(x, y, d);
                if (want.isEmpty() || want.equals(VillagePlan.SHELL)) continue;
                BlockState got = level.getBlockState(v.world(x, y, d));
                String id = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(got.getBlock()).getPath();
                if (!id.equals(want.split("\\[")[0])) wrong.merge(want.split("\\[")[0] + "->" + id, 1, Integer::sum);
            }
            say("block mismatches " + wrong);
            DevSection.dumpBlocks(level, new BlockPos(bb.minX(), bb.minY(), bb.minZ()), new BlockPos(bb.maxX(), bb.maxY(), bb.maxZ()), "dvergr_village");
            var folk = level.getEntities(NorseRegistry.DVERGR.get(), e -> e.village() == v.key());
            var dragons = level.getEntities(DvergrRegistry.FAFNIR.get(), Entity::isAlive);
            say("folk alive " + folk.size() + " fafnir " + dragons.size() + (dragons.isEmpty() ? "" : " hp " + dragons.getFirst().getMaxHealth() + " parts " + (dragons.getFirst().getParts() == null ? 0 : dragons.getFirst().getParts().length)));

            FakePlayer p = FakePlayerFactory.getMinecraft(level);
            p.getInventory().clearContent();
            // 교환
            say("exchange empty " + DvergrShop.exchange(p, DvergrRegistry.ORICHALCUM.get(), DvergrShop.orichalcumCost()));
            for (var c : DvergrShop.adamantiteCost()) for (int k = c.n(); k > 0; k -= 64) p.getInventory().add(new ItemStack(c.item(), Math.min(64, k)));
            for (var c : DvergrShop.orichalcumCost()) for (int k = c.n(); k > 0; k -= 64) p.getInventory().add(new ItemStack(c.item(), Math.min(64, k)));
            boolean a = DvergrShop.exchange(p, DvergrRegistry.ADAMANTITE.get(), DvergrShop.adamantiteCost()), o = DvergrShop.exchange(p, DvergrRegistry.ORICHALCUM.get(), DvergrShop.orichalcumCost());
            StringBuilder left = new StringBuilder();
            for (int i = 0; i < 36; i++) if (!p.getInventory().getItem(i).isEmpty()) left.append(p.getInventory().getItem(i)).append(' ');
            say("exchange adamantite " + a + " orichalcum " + o + " left " + left);
            // 제작 목록과 의뢰
            var all = DvergrShop.catalogue(level);
            Map<String, Integer> tabs = new TreeMap<>();
            int plain = 0;
            StringBuilder names = new StringBuilder(), bare = new StringBuilder();
            for (var ord : all) {
                tabs.merge(ord.tab().name(), 1, Integer::sum);
                ItemStack made = DvergrShop.enchant(level, ord.result().copy(), level.getRandom());
                if (!made.isEnchanted()) { plain++; bare.append(made.getItem()).append(' '); }
                if (ord.tab() == DvergrShop.Tab.FOLKLORE) names.append(made.getItem().toString().replace("animalfolklore:", "")).append('(').append(ord.needs().size()).append(") ");
            }
            say("catalogue " + tabs + " unenchanted " + plain + " " + bare);
            say("folklore gear " + names);
            p.getInventory().clearContent();
            var sword = all.stream().filter(x -> x.result().is(Items.IRON_SWORD)).findFirst().orElseThrow();
            boolean none = DvergrShop.forge(p, sword);
            p.getInventory().add(new ItemStack(Items.IRON_INGOT, 2));
            p.getInventory().add(new ItemStack(Items.STICK, 1));
            boolean made = DvergrShop.forge(p, sword);
            say("forge without materials " + none + " with " + made + " got " + p.getInventory().getItem(0) + " " + p.getInventory().getItem(0).getEnchantments().size() + " enchants");
            // 절도
            VillagePlan.Spot c = plan.chests.stream().filter(s -> s.what().equals("dvergr_village")).findFirst().orElseThrow();
            BlockPos cp = v.world(c.x(), c.y(), c.v());
            DvergrVillages.Place at = DvergrVillages.at(level, cp);
            if (at == null || !(level.getBlockEntity(cp) instanceof ChestBlockEntity chest)) { say("theft setup BAD place " + at); return; }
            chest.unpackLootTable(p);
            StringBuilder loot = new StringBuilder();
            for (int i = 0; i < 27; i++) if (!chest.getItem(i).isEmpty()) loot.append(chest.getItem(i)).append(' ');
            say("chest " + loot);
            chest.clearContent();
            chest.setItem(0, new ItemStack(Items.IRON_INGOT, 40));
            var menu = (net.minecraft.world.inventory.ChestMenu) chest.createMenu(1, p.getInventory(), p);
            p.containerMenu = menu;
            DvergrVillages.watch(level, p, menu, cp);
            chest.removeItem(0, 15);
            DvergrVillages.look(p);
            boolean before = DvergrVillages.hostile(level, v.key(), p);
            chest.removeItem(0, 1);
            DvergrVillages.look(p);
            boolean after = DvergrVillages.hostile(level, v.key(), p);
            say("theft 15 iron " + before + " 16 iron " + after + " chasing " + folk.stream().filter(e -> e.getTarget() == p).count());
            p.containerMenu = p.inventoryMenu;
            DvergrVillages.look(p);
            // 갓 불러온 청크의 몹은 같은 틱에 목록에 안 잡힌다: 5초 뒤에 파프니르를 세고 쓰러뜨려 본다
            int[] wait = {100};
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.tick.ServerTickEvent.Post e) -> {
                if (--wait[0] != 0) return;
                try {
                    var later = level.getEntities(DvergrRegistry.FAFNIR.get(), Entity::isAlive);
                    BlockPos lair = v.world(plan.fafnir.x(), plan.fafnir.y(), plan.fafnir.v());
                    say("later fafnir " + later.size() + (later.isEmpty() ? " difficulty " + level.getDifficulty() : " at " + later.getFirst().blockPosition() + " lair " + lair + " hp " + later.getFirst().getMaxHealth()
                            + " parts " + (later.getFirst().getParts() == null ? 0 : later.getFirst().getParts().length)) + " folk " + level.getEntities(NorseRegistry.DVERGR.get(), d -> d.village() == v.key() && d.isAlive()).size());
                    boolean hostile = DvergrVillages.hostile(level, v.key(), p);
                    if (!later.isEmpty()) later.getFirst().hurtServer(level, level.damageSources().genericKill(), 100000f);
                    say("after fafnir: hostile " + hostile + " -> " + DvergrVillages.hostile(level, v.key(), p) + " freed " + DvergrVillages.freed(level, v.key())
                            + " chasing " + folk.stream().filter(d -> d.getTarget() == p).count() + " drops " + level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(lair).inflate(24)).stream().map(d -> d.getItem().toString()).toList());
                    say("done");
                } catch (Throwable t) {
                    say("FAILED later " + t);
                }
            });
        } catch (Throwable t) {
            say("FAILED " + t);
            t.printStackTrace(System.out);
        }
    }
}
