package com.example.animalfolklore.norse;

import com.example.animalfolklore.kfolk.Kfolk;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * 오딘의 왕좌 — 오딘을 이긴 사람의 권역.
 * <ul>
 *   <li>주인이 맨손으로 우클릭하면 6블록 안에서 가장 가까운 다른 플레이어를 등록하거나 등록을 푼다(곁에 아무도 없으면 등록된 사람 목록).</li>
 *   <li>주인과 등록된 사람은 맨손 우클릭으로 귀환의 룬을 받는다(가방에 없을 때). 룬을 쓰면 어디서든 5초 뒤 왕좌 앞으로 온다(5분에 한 번).</li>
 *   <li>권역(왕좌에서 {@value #RADIUS}블록): 몹이 새로 나오지 않고, 주인·등록된 사람이 아니면 밖으로 밀려나며 블록을 부수거나 놓을 수 없다.</li>
 * </ul>
 */
public class ThroneBlockEntity extends BlockEntity {
    public static final int RADIUS = 32;
    /** 불러온 왕좌들 (몹 스폰 막기·블록 보호 검사용). */
    private static final Set<ThroneBlockEntity> LOADED = java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());
    private @Nullable UUID owner;
    private final Set<UUID> allowed = new HashSet<>();

    public ThroneBlockEntity(BlockPos pos, BlockState state) {
        super(NorseRegistry.THRONE_BE.get(), pos, state);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (this.level != null && !this.level.isClientSide()) LOADED.add(this);
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        LOADED.remove(this);
    }

    public boolean claimed() {
        return this.owner != null;
    }

    public boolean admits(Player p) {
        return p.getUUID().equals(this.owner) || this.allowed.contains(p.getUUID()) || p.isCreative() || p.isSpectator();
    }

    public void claim(Player p) {
        this.owner = p.getUUID();
        this.allowed.clear();
        this.setChanged();
    }

    /** 이 자리가 주인 있는 왕좌의 권역 안인가. */
    public static @Nullable ThroneBlockEntity domainAt(Level level, BlockPos pos) {
        for (ThroneBlockEntity t : LOADED) {
            if (t.level == level && t.claimed() && !t.isRemoved() && t.worldPosition.distSqr(pos) <= RADIUS * RADIUS) return t;
        }
        return null;
    }

    public static @Nullable ThroneBlockEntity nearest(ServerLevel level, BlockPos pos, int r) {
        ThroneBlockEntity best = null;
        double bd = Double.MAX_VALUE;
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-r, -16, -r), pos.offset(r, 16, r))) {
            if (level.getBlockState(p).is(NorseRegistry.ODIN_THRONE.get()) && level.getBlockEntity(p) instanceof ThroneBlockEntity t) {
                double d = p.distSqr(pos);
                if (d < bd) { bd = d; best = t; }
            }
        }
        return best;
    }

    void use(Player player) {
        if (this.owner == null) {
            Kfolk.tell(player, "throne.empty", ChatFormatting.GRAY);
            return;
        }
        if (!this.admits(player)) {
            Kfolk.tell(player, "throne.denied", ChatFormatting.RED);
            return;
        }
        boolean isOwner = player.getUUID().equals(this.owner);
        if (isOwner && player.getMainHandItem().isEmpty()) {
            Player other = null;
            double bd = 36;
            for (Player p : this.level.players()) {
                double d = p.distanceToSqr(Vec3.atCenterOf(this.worldPosition));
                if (p != player && d <= bd) { bd = d; other = p; }
            }
            if (other != null) {
                boolean add = this.allowed.add(other.getUUID());
                if (!add) this.allowed.remove(other.getUUID());
                this.setChanged();
                player.displayClientMessage(Component.translatable(add ? "message.animalfolklore.throne.added" : "message.animalfolklore.throne.removed", other.getDisplayName()).withStyle(ChatFormatting.GOLD), true);
                return;
            }
        }
        if (player.getMainHandItem().isEmpty()) {
            boolean has = false;
            for (int i = 0; i < player.getInventory().getContainerSize() && !has; i++) has = player.getInventory().getItem(i).is(NorseRegistry.RETURN_RUNE.get());
            if (!has) {
                ItemStack rune = NorseRegistry.RETURN_RUNE.get().getDefaultInstance();
                CompoundTag tag = new CompoundTag();
                tag.putInt("X", this.worldPosition.getX());
                tag.putInt("Y", this.worldPosition.getY());
                tag.putInt("Z", this.worldPosition.getZ());
                rune.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
                if (!player.getInventory().add(rune)) player.drop(rune, false);
                Kfolk.tell(player, "throne.rune", ChatFormatting.GOLD);
                return;
            }
        }
        player.displayClientMessage(Component.translatable("message.animalfolklore.throne.list", this.allowed.size()).withStyle(ChatFormatting.GOLD), true);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ThroneBlockEntity t) {
        if (t.owner == null || level.getGameTime() % 20 != 0) return;
        Vec3 c = Vec3.atCenterOf(pos);
        for (Player p : level.players()) {
            if (t.admits(p) || p.distanceToSqr(c) > RADIUS * RADIUS) continue;
            Vec3 out = p.position().subtract(c).multiply(1, 0, 1).normalize().scale(1.2);
            p.setDeltaMovement(out.x, 0.4, out.z);
            p.hurtMarked = true;
            Kfolk.tell(p, "throne.pushed", ChatFormatting.RED);
        }
    }

    @Override
    protected void saveAdditional(ValueOutput out) {
        super.saveAdditional(out);
        out.putString("Owner", this.owner == null ? "" : this.owner.toString());
        out.putString("Allowed", String.join(",", this.allowed.stream().map(UUID::toString).toList()));
    }

    @Override
    protected void loadAdditional(ValueInput in) {
        super.loadAdditional(in);
        String o = in.getStringOr("Owner", "");
        this.owner = o.isEmpty() ? null : UUID.fromString(o);
        this.allowed.clear();
        for (String s : in.getStringOr("Allowed", "").split(",")) if (!s.isEmpty()) this.allowed.add(UUID.fromString(s));
    }
}
