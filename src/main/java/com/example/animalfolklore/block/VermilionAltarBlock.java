package com.example.animalfolklore.block;

import com.example.animalfolklore.entity.VermilionBirdEntity;
import com.example.animalfolklore.registry.ModEntities;
import com.example.animalfolklore.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;

/**
 * 주작의 제단: 화산 둥지 한가운데 섬 위에 있다.
 * 주작의 공물을 들고 우클릭하면 남쪽 하늘에서 주작이 날아온다 (이미 날고 있으면 안 된다).
 */
public class VermilionAltarBlock extends Block {
    /** 주작이 나타나는 곳: 제단에서 남쪽(+Z)으로 120블록, 위로 45블록. */
    private static final int ARRIVE_SOUTH = 120;
    private static final int ARRIVE_UP = 45;

    public VermilionAltarBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(com.example.animalfolklore.midboss.MidbossLair.defaults(this.stateDefinition.any()));
    }

    // ---- 중간보스 자리 (MidbossLair) ----

    @Override
    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(com.example.animalfolklore.midboss.MidbossLair.LAIR, com.example.animalfolklore.midboss.MidbossLair.LAIR_DAY);
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, net.minecraft.util.RandomSource random) {
        com.example.animalfolklore.midboss.MidbossLair.randomTick(state, level, pos);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, net.minecraft.util.RandomSource random) {
        com.example.animalfolklore.midboss.MidbossLair.tick(com.example.animalfolklore.midboss.MidbossLair.Kind.BIFANG, state, level, pos);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(ModItems.VERMILION_OFFERING.get())) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }
        if (!serverLevel.getEntitiesOfClass(VermilionBirdEntity.class, new AABB(pos).inflate(256.0)).isEmpty()) {
            if (player instanceof ServerPlayer sp) {
                sp.sendSystemMessage(Component.translatable("message.animalfolklore.vermilion_already").withStyle(ChatFormatting.GRAY), true);
            }
            return InteractionResult.FAIL;
        }
        VermilionBirdEntity bird = ModEntities.VERMILION_BIRD.get().create(serverLevel, EntitySpawnReason.TRIGGERED);
        if (bird == null) {
            return InteractionResult.FAIL;
        }
        stack.consume(1, player);
        bird.snapTo(pos.getX() + 0.5, pos.getY() + ARRIVE_UP, pos.getZ() + 0.5 + ARRIVE_SOUTH, 180.0f, 0.0f);
        bird.setHome(pos);
        serverLevel.addFreshEntity(bird);

        // 공물이 불타오르며 남쪽 하늘이 붉어진다
        serverLevel.sendParticles(ParticleTypes.FLAME, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 80, 0.4, 1.5, 0.4, 0.08);
        serverLevel.sendParticles(ParticleTypes.LAVA, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 20, 0.4, 0.4, 0.4, 0.0);
        serverLevel.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 2.0f, 0.5f);
        serverLevel.playSound(null, pos, SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 8.0f, 0.6f);
        for (ServerPlayer nearby : serverLevel.getEntitiesOfClass(ServerPlayer.class, new AABB(pos).inflate(160.0))) {
            nearby.sendSystemMessage(Component.translatable("message.animalfolklore.vermilion_summoned").withStyle(ChatFormatting.RED));
        }
        return InteractionResult.SUCCESS;
    }
}
