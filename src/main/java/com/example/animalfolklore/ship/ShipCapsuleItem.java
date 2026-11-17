package com.example.animalfolklore.ship;

import com.example.animalfolklore.AnimalFolklore;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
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
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.io.InputStream;
import java.util.function.Consumer;

/**
 * 배 캡슐 (호이포이 캡슐처럼).
 * <ul>
 *   <li><b>빈 캡슐</b>로 멈춰 있는 배를 우클릭하면 배가 "펑" 하고 캡슐 안에 들어간다.</li>
 *   <li><b>배가 든 캡슐</b>을 물가에서 쓰면 바라보는 쪽 물 위에 그 배가 한 번에 나타나고, 손에는 빈 캡슐이 남는다.</li>
 *   <li><b>설계 캡슐</b>(돛단배·범선·거북선)은 미리 지어 둔 배가 들어 있다 (data/animalfolklore/ships/*.nbt).</li>
 * </ul>
 */
public class ShipCapsuleItem extends Item {
    private final @Nullable String design;

    public ShipCapsuleItem(Properties properties, @Nullable String design) {
        super(properties);
        this.design = design;
    }

    public boolean isEmpty(ItemStack stack) {
        return this.design == null && !stack.has(DataComponents.CUSTOM_DATA);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return !this.isEmpty(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        String key = this.design != null ? "tooltip.animalfolklore." + this.design + "_capsule"
                : this.isEmpty(stack) ? "tooltip.animalfolklore.ship_capsule.empty" : "tooltip.animalfolklore.ship_capsule.full";
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        int n = data == null ? 0 : data.copyTag().getIntOr("Count", 0);
        tooltip.accept(Component.translatable(key, n).withStyle(ChatFormatting.GRAY));
        tooltip.accept(Component.translatable(this.isEmpty(stack) ? "tooltip.animalfolklore.ship_capsule.how_empty" : "tooltip.animalfolklore.ship_capsule.how_full")
                .withStyle(ChatFormatting.DARK_AQUA));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (this.isEmpty(stack)) {
            if (!level.isClientSide()) player.displayClientMessage(Component.translatable("message.animalfolklore.ship.capsule_empty"), true);
            return InteractionResult.PASS;
        }
        if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
        CompoundTag tag = this.design != null ? loadDesign(server, this.design) : stack.get(DataComponents.CUSTOM_DATA).copyTag();
        if (tag == null) return InteractionResult.FAIL;
        if (deploy(server, player, tag)) {
            ItemStack empty = new ItemStack(ShipRegistry.SHIP_CAPSULE.get());
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
                if (stack.isEmpty()) player.setItemInHand(hand, empty);
                else if (!player.getInventory().add(empty)) player.drop(empty, false);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.FAIL;
    }

    private static @Nullable CompoundTag loadDesign(ServerLevel level, String design) {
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
    static boolean deploy(ServerLevel level, Player player, CompoundTag tag) {
        ShipEntity ship = ShipRegistry.SHIP.get().create(level, EntitySpawnReason.TRIGGERED);
        if (ship == null) return false;
        ship.loadShip(tag, level.registryAccess());
        if (ship.blocks.isEmpty()) return false;
        int draft = tag.getIntOr("Draft", 1);
        Direction look = player.getDirection();
        // 배 앞(조타륜 방향)이 플레이어가 보는 쪽을 향하게 돌린다
        double want = Math.atan2(look.getStepZ(), look.getStepX());
        double have = Math.atan2(ship.helmFacing.getStepZ(), ship.helmFacing.getStepX());
        float yaw = Math.round((float) Math.toDegrees(want - have) / 90.0f) * 90.0f;
        double dist = ship.radius + 2.0;
        int cx = Mth.floor(player.getX() + look.getStepX() * dist), cz = Mth.floor(player.getZ() + look.getStepZ() * dist);
        Integer surface = null;
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        for (int y = Mth.floor(player.getY()) + 4; y >= Mth.floor(player.getY()) - 16; y--) {
            m.set(cx, y, cz);
            if (level.getFluidState(m).is(FluidTags.WATER) && !level.getFluidState(m.above()).is(FluidTags.WATER)) {
                surface = y;
                break;
            }
        }
        if (surface == null) {
            player.displayClientMessage(Component.translatable("message.animalfolklore.ship.capsule_no_water").withStyle(ChatFormatting.RED), true);
            return false;
        }
        Vec3 origin = new Vec3(cx + 0.5, surface + 1 - draft, cz + 0.5);
        if (ship.collidesWithWorld(level, origin, yaw)) {
            player.displayClientMessage(Component.translatable("message.animalfolklore.ship.capsule_blocked").withStyle(ChatFormatting.RED), true);
            return false;
        }
        ship.snapTo(origin.x, origin.y, origin.z, 0, 0);
        ship.setShipYaw(yaw);
        level.addFreshEntity(ship);
        poof(level, ship);
        return true;
    }

    /** 빈 캡슐로 배를 담는다. */
    static void capture(ServerLevel level, ShipEntity ship, Player player, InteractionHand hand) {
        if (Math.abs(ship.speed()) > 0.02f || !ship.getPassengers().isEmpty()) {
            player.displayClientMessage(Component.translatable("message.animalfolklore.ship.moving").withStyle(ChatFormatting.YELLOW), true);
            return;
        }
        CompoundTag tag = ship.saveShip(level.registryAccess());
        // 물에 잠긴 깊이를 기억해 두었다가 꺼낼 때 그대로 띄운다
        int draft = 1;
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        for (int y = Mth.floor(ship.getY()) + ship.maxY + 1; y >= Mth.floor(ship.getY()) + ship.minY; y--) {
            m.set(Mth.floor(ship.getX()), y, Mth.floor(ship.getZ()));
            if (level.getFluidState(m).is(FluidTags.WATER)) {
                draft = Math.max(0, y + 1 - Mth.floor(ship.getY() + 0.5));
                break;
            }
        }
        tag.putInt("Draft", draft);
        tag.putInt("Count", ship.blocks.size());
        tag.putFloat("ShipYaw", 0.0f);
        ItemStack full = new ItemStack(ShipRegistry.SHIP_CAPSULE.get());
        full.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        ItemStack held = player.getItemInHand(hand);
        held.shrink(1);
        if (held.isEmpty()) player.setItemInHand(hand, full);
        else if (!player.getInventory().add(full)) player.drop(full, false);
        poof(level, ship);
        ship.discard();
        player.displayClientMessage(Component.translatable("message.animalfolklore.ship.captured", ship.blocks.size()).withStyle(ChatFormatting.AQUA), true);
    }

    private static void poof(ServerLevel level, ShipEntity ship) {
        double r = Math.min(ship.radius, 12);
        level.sendParticles(ParticleTypes.POOF, ship.getX(), ship.getY() + 2, ship.getZ(), (int) (40 + r * 10), r * 0.6, 2.0, r * 0.6, 0.05);
        level.sendParticles(ParticleTypes.CLOUD, ship.getX(), ship.getY() + 2, ship.getZ(), (int) (20 + r * 6), r * 0.5, 1.5, r * 0.5, 0.02);
        level.playSound(null, ship.getX(), ship.getY(), ship.getZ(), SoundEvents.ENDER_EYE_DEATH, SoundSource.PLAYERS, 1.5f, 1.4f);
        level.playSound(null, ship.getX(), ship.getY(), ship.getZ(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.4f, 1.8f);
    }
}
