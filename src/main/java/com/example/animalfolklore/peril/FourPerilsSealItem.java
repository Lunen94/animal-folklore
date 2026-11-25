package com.example.animalfolklore.peril;

import com.example.animalfolklore.item.TooltipItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.UseOnContext;

/** 사흉의 봉인: 하늘이 트인 땅에 쓰면 봉인이 깨지며 순임금이 내려온다. */
public class FourPerilsSealItem extends TooltipItem {
    public FourPerilsSealItem(Properties properties) {
        super(properties, "four_perils_seal", 2);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!(context.getLevel() instanceof ServerLevel level)) return InteractionResult.SUCCESS;
        Player player = context.getPlayer();
        BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
        if (!level.canSeeSky(pos)) {
            if (player != null) player.displayClientMessage(Component.translatable("message.animalfolklore.shun.sky").withStyle(ChatFormatting.GRAY), true);
            return InteractionResult.FAIL;
        }
        ShunEntity shun = PerilRegistry.SHUN.get().create(level, EntitySpawnReason.TRIGGERED);
        if (shun == null) return InteractionResult.FAIL;
        float yaw = player != null ? player.getYRot() + 180.0f : 0.0f;
        shun.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, yaw, 0.0f);
        shun.setPersistenceRequired();
        if (player != null && !player.isCreative()) shun.setTarget(player);
        level.addFreshEntity(shun);
        level.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 2.0, pos.getZ() + 0.5, 120, 1.5, 3.0, 1.5, 0.08);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 40, 1.5, 0.3, 1.5, 0.02);
        level.playSound(null, pos, PerilRegistry.SHUN_GONG.get(), net.minecraft.sounds.SoundSource.HOSTILE, 4.0f, 0.7f);
        for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, shun.getBoundingBox().inflate(64))) {
            p.displayClientMessage(Component.translatable("message.animalfolklore.shun.arrive").withStyle(ChatFormatting.GOLD), false);
        }
        context.getItemInHand().shrink(player != null && player.getAbilities().instabuild ? 0 : 1);
        return InteractionResult.SUCCESS;
    }
}
