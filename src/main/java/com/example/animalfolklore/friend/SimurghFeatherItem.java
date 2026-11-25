package com.example.animalfolklore.friend;

import com.example.animalfolklore.item.TooltipItem;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** 시무르그의 깃털: 땅에 쓰면 그 자리에, 허공에 쓰면 발밑에 30초 동안 치유의 토템을 세운다. */
public class SimurghFeatherItem extends TooltipItem {
    public SimurghFeatherItem(Properties properties) {
        super(properties, "simurgh_feather", 2);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Vec3 at = Vec3.atBottomCenterOf(context.getClickedPos().relative(context.getClickedFace()));
        return plant(context.getLevel(), context.getPlayer(), context.getItemInHand(), at);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        return plant(level, player, player.getItemInHand(hand), player.position());
    }

    private static InteractionResult plant(Level level, Player player, ItemStack stack, Vec3 at) {
        if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
        SimurghTotem totem = FriendRegistry.SIMURGH_TOTEM.get().create(server, EntitySpawnReason.TRIGGERED);
        if (totem == null) return InteractionResult.FAIL;
        totem.snapTo(at.x, at.y, at.z, player != null ? player.getYRot() : 0.0f, 0.0f);
        server.addFreshEntity(totem);
        server.sendParticles(ParticleTypes.END_ROD, at.x, at.y + 1.0, at.z, 40, 0.4, 0.8, 0.4, 0.06);
        server.playSound(null, at.x, at.y, at.z, FriendRegistry.TOTEM_CHIME.get(), SoundSource.PLAYERS, 1.5f, 1.2f);
        if (player != null) stack.consume(1, player);
        else stack.shrink(1);
        return InteractionResult.SUCCESS;
    }
}
