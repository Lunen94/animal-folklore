package com.example.animalfolklore.kfolk;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.palace.PalaceRegistry;
import com.example.animalfolklore.palace.YonggungPiece;
import com.example.animalfolklore.ship.ShipRegistry;
import com.example.animalfolklore.talk.Talk;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * 별주부 심부름 (별주부전): 토끼발 셋 (한 번마다 용궁의 영약 1) → 토끼 간 → 용궁 초대 (예/아니오 창)
 * → 예: 가까운 용궁 용궁전 안으로 옮겨지고 용왕이 영약 3 + 거북선 캡슐을 내린다. 단계는 플레이어마다 (죽어도 유지).
 */
public final class ByeoljubuQuest {
    private ByeoljubuQuest() {}

    public static final String KEY = "animalfolklore_byeoljubu_quest";   // 0..2 토끼발 낸 수, 3 토끼 간 차례, 4 끝
    public static final int FEET = 3;
    public static final TagKey<Structure> YONGGUNG = TagKey.create(Registries.STRUCTURE, AnimalFolklore.id("yonggung"));
    private static final ResourceKey<Structure> YONGGUNG_KEY = ResourceKey.create(Registries.STRUCTURE, AnimalFolklore.id("yonggung"));

    public static int stage(Player p) {
        return p.getPersistentData().getIntOr(KEY, 0);
    }

    private static void setStage(Player p, int s) {
        p.getPersistentData().putInt(KEY, s);
    }

    private static Component line(String key, Object... args) {
        return Component.translatable("message.animalfolklore.byeoljubu." + key, args);
    }

    private static void say(Player p, ByeoljubuEntity turtle, Component... lines) {
        Talk.say(p, turtle, Talk.SEA, lines);
    }

    public static InteractionResult interact(ByeoljubuEntity turtle, Player player, InteractionHand hand) {
        if (!(player instanceof ServerPlayer)) return InteractionResult.SUCCESS;
        if (turtle.getTarget() == player) return InteractionResult.PASS;   // 화가 나 있으면 말을 듣지 않는다
        ServerLevel level = (ServerLevel) turtle.level();
        turtle.setPersistenceRequired();   // 한 번 말을 건 별주부는 멀어져도 사라지지 않는다 (사용자 결정 2027-01-01)
        ItemStack stack = player.getItemInHand(hand);
        turtle.getLookControl().setLookAt(player);
        int s = stage(player);
        if (s < FEET) {
            if (!stack.is(Items.RABBIT_FOOT)) {
                say(player, turtle, line(s == 0 ? "ask_foot" : "ask_foot_more", s, FEET));
                return InteractionResult.SUCCESS;
            }
            stack.consume(1, player);
            ItemStack elixir = new ItemStack(PalaceRegistry.YONGGUNG_ELIXIR.get());
            if (!player.getInventory().add(elixir)) player.drop(elixir, false);
            setStage(player, ++s);
            if (s < FEET) say(player, turtle, line("got_foot", s, FEET));
            else say(player, turtle, line("got_foot_last", s, FEET), line("ask_liver"));
            level.sendParticles(ParticleTypes.BUBBLE, turtle.getX(), turtle.getY() + 0.6, turtle.getZ(), 16, 0.3, 0.2, 0.3, 0.05);
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, turtle.getX(), turtle.getY() + 0.8, turtle.getZ(), 6, 0.3, 0.2, 0.3, 0.0);
            level.playSound(null, turtle.getX(), turtle.getY(), turtle.getZ(), SoundEvents.TURTLE_AMBIENT_LAND, SoundSource.NEUTRAL, 1.0f, 1.2f);
            return InteractionResult.SUCCESS;
        }
        if (s == FEET) {
            if (!stack.is(KfolkRegistry.RABBIT_LIVER.get())) {
                say(player, turtle, line("ask_liver"));
                return InteractionResult.SUCCESS;
            }
            Talk.ask(player, turtle, Talk.SEA, Talk.PALACE, line("liver_thanks"), line("invite"));
            return InteractionResult.SUCCESS;
        }
        say(player, turtle, line("done"));
        return InteractionResult.SUCCESS;
    }

    /** 초대 창에서 예/아니오를 눌렀을 때 (서버). */
    public static void answer(ServerPlayer player, boolean accept) {
        if (stage(player) != FEET) return;
        ServerLevel here = (ServerLevel) player.level();
        var near = here.getEntitiesOfClass(ByeoljubuEntity.class, player.getBoundingBox().inflate(10.0));
        if (near.isEmpty()) return;
        ByeoljubuEntity turtle = near.stream().min(java.util.Comparator.comparingDouble(player::distanceToSqr)).get();
        if (!accept) {
            say(player, turtle, line("declined"));
            return;
        }
        int slot = -1;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (player.getInventory().getItem(i).is(KfolkRegistry.RABBIT_LIVER.get())) { slot = i; break; }
        }
        if (slot < 0) {
            say(player, turtle, line("ask_liver"));
            return;
        }
        ServerLevel world = player.level().getServer().overworld();
        Target t = findPalace(world, player.blockPosition());
        if (t == null) {
            say(player, turtle, line("no_palace"));
            return;
        }
        player.getInventory().getItem(slot).shrink(1);
        here.sendParticles(ParticleTypes.BUBBLE_POP, player.getX(), player.getY() + 1.0, player.getZ(), 40, 0.5, 0.8, 0.5, 0.1);
        float yaw = (float) (Mth.atan2(t.look.z - t.stand.z, t.look.x - t.stand.x) * Mth.RAD_TO_DEG) - 90.0f;
        player.teleportTo(world, t.stand.x, t.stand.y, t.stand.z, java.util.Set.of(), yaw, 0.0f, true);
        world.playSound(null, BlockPos.containing(t.stand), SoundEvents.CONDUIT_ACTIVATE, SoundSource.PLAYERS, 1.0f, 1.0f);
        world.sendParticles(ParticleTypes.BUBBLE, t.stand.x, t.stand.y + 1.0, t.stand.z, 40, 0.6, 1.0, 0.6, 0.05);
        setStage(player, FEET + 1);
        give(player, new ItemStack(PalaceRegistry.YONGGUNG_ELIXIR.get(), 3));
        give(player, new ItemStack(PalaceRegistry.DRAGON_PEARL.get()));   // 용왕은 떨구지 않고 여기서만 준다
        give(player, new ItemStack(ShipRegistry.TURTLE_SHIP_CAPSULE.get()));
        Talk.sayNear(player, PalaceRegistry.DRAGON_KING.get(), Talk.GOLD, line("king_thanks"), line("king_reward"));
    }

    private static void give(Player p, ItemStack stack) {
        if (!p.getInventory().add(stack)) p.drop(stack, false);
    }

    private record Target(Vec3 stand, Vec3 look) {}

    /** 가장 가까운 용궁의 용궁전 안 (옥좌 계단 앞 융단 위). */
    private static Target findPalace(ServerLevel world, BlockPos from) {
        BlockPos found = world.findNearestMapStructure(YONGGUNG, from, 100, false);
        if (found == null) return null;
        Structure structure = world.registryAccess().lookupOrThrow(Registries.STRUCTURE).getValue(YONGGUNG_KEY);
        if (structure == null) return null;
        ChunkAccess chunk = world.getChunk(found.getX() >> 4, found.getZ() >> 4, ChunkStatus.STRUCTURE_STARTS);
        StructureStart start = chunk.getStartForStructure(structure);
        if (start == null || !start.isValid()) return null;
        for (StructurePiece piece : start.getPieces()) {
            if (piece instanceof YonggungPiece palace) {
                BlockPos stand = palace.worldPos(39, 6, 25);
                BlockPos king = palace.worldPos(39, 11, 12);
                world.getChunk(stand);   // 다 지어지게
                return new Target(Vec3.atBottomCenterOf(stand).add(0.0, 0.1, 0.0), Vec3.atBottomCenterOf(king));
            }
        }
        return null;
    }

    public static void onClone(PlayerEvent.Clone event) {
        int s = event.getOriginal().getPersistentData().getIntOr(KEY, 0);
        if (s > 0) event.getEntity().getPersistentData().putInt(KEY, s);
    }
}
