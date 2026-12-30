package com.example.animalfolklore.caleuche;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** 망자 선장의 장화: 용암 위를 걷는다, 웅크리면 가라앉는다 (2026-12-30 사용자 결정: 요르문간드의 맹독신발에서 옮김). */
public final class LavaBoots {
    private LavaBoots() {}

    /** 움직임은 클라이언트가 정하므로 양쪽에서 똑같이 한다. */
    public static void onPreTick(PlayerTickEvent.Pre event) {
        Player p = event.getEntity();
        if (p.isSpectator() || p.isPassenger() || p.isShiftKeyDown() || p.getAbilities().flying || !p.getItemBySlot(EquipmentSlot.FEET).is(CaleucheRegistry.DEAD_CAPTAIN_BOOTS.get())) return;
        Vec3 v = p.getDeltaMovement();
        if (v.y > 0.05) return;
        BlockPos feet = BlockPos.containing(p.getX(), p.getY() + 0.01, p.getZ());
        if (p.level().getFluidState(feet).is(FluidTags.LAVA)) {   // 잠겨 있으면 떠오른다
            p.setDeltaMovement(v.x, 0.2, v.z);
            p.resetFallDistance();
            return;
        }
        double top = Math.floor(p.getY() - 0.05) + 1.0;
        BlockPos under = BlockPos.containing(p.getX(), p.getY() - 0.05, p.getZ());
        if (!p.level().getFluidState(under).is(FluidTags.LAVA) || p.getY() - top > 0.05) return;
        p.setPos(p.getX(), top, p.getZ());
        p.setDeltaMovement(v.x, 0.0, v.z);
        p.setOnGround(true);
        p.resetFallDistance();
        if (p.level() instanceof ServerLevel level && p.tickCount % 5 == 0 && v.x * v.x + v.z * v.z > 0.001) {
            level.sendParticles(ParticleTypes.LAVA, p.getX(), p.getY() + 0.1, p.getZ(), 1, 0.2, 0.0, 0.2, 0.0);
        }
    }

    /** 자동 시험: 용암 위에 서는가, 웅크리면 그대로 두는가, 벗으면 아무 일 없는가. */
    public static void selfTest(ServerLevel level) {
        Player p = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
        BlockPos at = new BlockPos(40, 160, 40);
        var was = level.getBlockState(at);
        level.setBlock(at, Blocks.LAVA.defaultBlockState(), 2 | 16);
        StringBuilder out = new StringBuilder("SMOKE lavaboots");
        for (int i = 0; i < 3; i++) {
            p.setItemSlot(EquipmentSlot.FEET, i == 2 ? ItemStack.EMPTY : new ItemStack(CaleucheRegistry.DEAD_CAPTAIN_BOOTS.get()));
            p.setShiftKeyDown(i == 1);
            p.setPos(40.5, 161.0, 40.5);
            p.setDeltaMovement(0.1, -0.08, 0);
            onPreTick(new PlayerTickEvent.Pre(p));
            out.append(new String[]{" walk ", " sneak ", " bare "}[i]).append(String.format("%.2f", p.getDeltaMovement().y));
        }
        p.setShiftKeyDown(false);
        level.setBlock(at, was, 2 | 16);
        System.out.println(out);
    }
}
