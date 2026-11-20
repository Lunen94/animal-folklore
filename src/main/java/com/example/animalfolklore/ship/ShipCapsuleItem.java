package com.example.animalfolklore.ship;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.io.InputStream;
import java.util.function.Consumer;

/**
 * 배 캡슐 (호이포이 캡슐처럼). 배는 고정 설계 셋뿐이다 (돛단배·범선·거북선, data/animalfolklore/ships/*.nbt).
 * <ul>
 *   <li>캡슐을 물가에서 쓰면 바라보는 쪽 물 위에 배가 한 번에 나타난다 (캡슐은 배가 된다).</li>
 *   <li>멈춘 배를 웅크리고 우클릭하면 "펑" 하고 다시 그 캡슐로 접혀 손에 들어온다.</li>
 * </ul>
 */
public class ShipCapsuleItem extends Item {
    private final String design;

    public ShipCapsuleItem(Properties properties, String design) {
        super(properties);
        this.design = design;
    }

    public String design() {
        return this.design;
    }

    /** 설계 이름 → 캡슐. */
    public static ItemStack capsuleFor(String design) {
        return switch (design) {
            case "galleon" -> new ItemStack(ShipRegistry.GALLEON_CAPSULE.get());
            case "turtle_ship" -> new ItemStack(ShipRegistry.TURTLE_SHIP_CAPSULE.get());
            default -> new ItemStack(ShipRegistry.SAILBOAT_CAPSULE.get());
        };
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("tooltip.animalfolklore." + this.design + "_capsule").withStyle(ChatFormatting.GRAY));
        tooltip.accept(Component.translatable("tooltip.animalfolklore.ship_capsule.how").withStyle(ChatFormatting.DARK_AQUA));
        var cargo = stack.get(net.minecraft.core.component.DataComponents.CONTAINER);
        if (cargo != null) {
            net.minecraft.core.NonNullList<ItemStack> list = net.minecraft.core.NonNullList.withSize(54, ItemStack.EMPTY);
            cargo.copyInto(list);
            int n = (int) list.stream().filter(st -> !st.isEmpty()).count();
            if (n > 0) tooltip.accept(Component.translatable("tooltip.animalfolklore.ship_capsule.cargo", n).withStyle(ChatFormatting.GOLD));
        }
        var extra = stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
        int cannons = extra == null ? 0 : extra.copyTag().getIntOr("Cannons", 0);
        if (cannons > 0) tooltip.accept(Component.translatable("tooltip.animalfolklore.ship_capsule.cannons", cannons).withStyle(ChatFormatting.GOLD));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
        CompoundTag tag = loadDesign(server, this.design);
        if (tag == null) return InteractionResult.FAIL;
        var extra = player.getItemInHand(hand).get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
        if (extra != null) tag.putInt("Cannons", extra.copyTag().getIntOr("Cannons", 0));
        net.minecraft.world.item.component.ItemContainerContents cargo = player.getItemInHand(hand)
                .getOrDefault(net.minecraft.core.component.DataComponents.CONTAINER, net.minecraft.world.item.component.ItemContainerContents.EMPTY);
        if (deploy(server, player, tag, this.design, cargo)) {
            if (!player.getAbilities().instabuild) player.getItemInHand(hand).shrink(1);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.FAIL;
    }

    static @Nullable CompoundTag loadDesign(ServerLevel level, String design) {
        Identifier id = AnimalFolklore.id("ships/" + design + ".nbt");
        try {
            var res = level.getServer().getResourceManager().getResource(id);
            if (res.isEmpty()) return null;
            try (InputStream in = res.get().open()) {
                return NbtIo.readCompressed(in, NbtAccounter.unlimitedHeap());
            }
        } catch (Exception e) {
            AnimalFolklore.LOGGER.error("배 설계를 읽지 못함: {}", id, e);
            return null;
        }
    }

    /** 바라보는 쪽 물 위에 배를 꺼낸다. */
    static boolean deploy(ServerLevel level, Player player, CompoundTag tag, String design, net.minecraft.world.item.component.ItemContainerContents cargo) {
        ShipEntity ship = ShipRegistry.SHIP.get().create(level, EntitySpawnReason.TRIGGERED);
        if (ship == null) return false;
        ship.loadShip(tag, level.registryAccess());
        ship.setDesign(design);
        ship.setCannons(Math.min(tag.getIntOr("Cannons", 0), ShipCannons.mounts(design).size()));
        net.minecraft.core.NonNullList<ItemStack> items = net.minecraft.core.NonNullList.withSize(ship.storage.getContainerSize(), ItemStack.EMPTY);
        cargo.copyInto(items);
        for (int i = 0; i < items.size(); i++) ship.storage.setItem(i, items.get(i));
        if (ship.blocks.isEmpty()) return false;
        int draft = tag.getIntOr("Draft", 1);
        Direction look = player.getDirection();
        // 배 앞(조타륜 방향)이 플레이어가 보는 쪽을 향하게 돌린다
        double want = Math.atan2(look.getStepZ(), look.getStepX());
        double have = Math.atan2(ship.helmFacing.getStepZ(), ship.helmFacing.getStepX());
        float yaw = Math.round((float) Math.toDegrees(want - have) / 90.0f) * 90.0f;
        // 바라보는 쪽으로 조금씩 멀리·옆으로 옮겨 가며, 물 위이고 세계 블록과 겹치지 않는 첫 자리에 놓는다
        Vec3 origin = null;
        boolean water = false;
        int side = -look.getStepZ(), sideZ = look.getStepX();   // 바라보는 쪽의 옆 방향
        search:
        for (int extra = 0; extra <= 12; extra += 2) {
            for (int lat : new int[]{0, 3, -3, 6, -6}) {
                double dist = ship.radius + 2.0 + extra;
                int cx = Mth.floor(player.getX() + look.getStepX() * dist + side * lat);
                int cz = Mth.floor(player.getZ() + look.getStepZ() * dist + sideZ * lat);
                Integer surface = surface(level, cx, cz, Mth.floor(player.getY()));
                if (surface == null) continue;
                water = true;
                Vec3 at = new Vec3(cx + 0.5, surface + 1 - draft, cz + 0.5);
                if (!ship.collidesWithWorld(level, at, yaw)) {
                    origin = at;
                    break search;
                }
            }
        }
        if (origin == null) {
            player.displayClientMessage(Component.translatable(water ? "message.animalfolklore.ship.capsule_blocked" : "message.animalfolklore.ship.capsule_no_water")
                    .withStyle(ChatFormatting.RED), true);
            return false;
        }
        ship.snapTo(origin.x, origin.y, origin.z, 0, 0);
        ship.setShipYaw(yaw);
        level.addFreshEntity(ship);
        poof(level, ship);
        return true;
    }

    /** (cx, cz) 세로줄의 물 표면 높이 (위가 물이 아닌 물 칸). 플레이어 높이 +4 ~ -16 사이에서 찾는다. */
    private static @Nullable Integer surface(ServerLevel level, int cx, int cz, int py) {
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        for (int y = py + 4; y >= py - 16; y--) {
            m.set(cx, y, cz);
            if (level.getFluidState(m).is(FluidTags.WATER) && !level.getFluidState(m.above()).is(FluidTags.WATER)) return y;
        }
        return null;
    }

    /** 멈춘 배를 캡슐로 접어 플레이어에게 준다. */
    static void pack(ServerLevel level, ShipEntity ship, Player player) {
        if (Math.abs(ship.speed()) > 0.02f || !ship.getPassengers().isEmpty()) {
            player.displayClientMessage(Component.translatable("message.animalfolklore.ship.moving").withStyle(ChatFormatting.YELLOW), true);
            return;
        }
        ItemStack capsule = capsuleFor(ship.design);
        // 보관함 짐은 캡슐에 담아 두었다가 다음에 꺼낼 때 그대로 돌려준다
        java.util.List<ItemStack> cargo = new java.util.ArrayList<>();
        for (int i = 0; i < ship.storage.getContainerSize(); i++) cargo.add(ship.storage.getItem(i).copy());
        if (cargo.stream().anyMatch(st -> !st.isEmpty())) {
            capsule.set(net.minecraft.core.component.DataComponents.CONTAINER, net.minecraft.world.item.component.ItemContainerContents.fromItems(cargo));
        }
        ship.storage.clearContent();
        if (ship.cannons() > 0) {
            CompoundTag extra = new CompoundTag();
            extra.putInt("Cannons", ship.cannons());
            capsule.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.of(extra));
        }
        if (!player.getInventory().add(capsule)) player.drop(capsule, false);
        poof(level, ship);
        ship.discard();
        player.displayClientMessage(Component.translatable("message.animalfolklore.ship.packed").withStyle(ChatFormatting.AQUA), true);
    }

    private static void poof(ServerLevel level, ShipEntity ship) {
        double r = Math.min(ship.radius, 12);
        level.sendParticles(ParticleTypes.POOF, ship.getX(), ship.getY() + 2, ship.getZ(), (int) (40 + r * 10), r * 0.6, 2.0, r * 0.6, 0.05);
        level.sendParticles(ParticleTypes.CLOUD, ship.getX(), ship.getY() + 2, ship.getZ(), (int) (20 + r * 6), r * 0.5, 1.5, r * 0.5, 0.02);
        level.playSound(null, ship.getX(), ship.getY(), ship.getZ(), SoundEvents.ENDER_EYE_DEATH, SoundSource.PLAYERS, 1.5f, 1.4f);
        level.playSound(null, ship.getX(), ship.getY(), ship.getZ(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.4f, 1.8f);
    }
}
