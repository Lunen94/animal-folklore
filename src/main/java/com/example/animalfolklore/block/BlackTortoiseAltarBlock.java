package com.example.animalfolklore.block;

import com.example.animalfolklore.entity.BlackTortoiseEntity;
import com.example.animalfolklore.registry.ModEntities;
import com.example.animalfolklore.registry.ModItems;
import com.example.animalfolklore.worldgen.BlackTortoiseTemplePiece;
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
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.BlockHitResult;

/**
 * 현무의 제단: 해저 신전 한가운데. 현무의 공물을 들고 우클릭하면 북쪽 연못에서 현무가 솟아오른다.
 */
public class BlackTortoiseAltarBlock extends Block {
    /** 새 물 돔의 가운데 방 제단인가. 옛 해저 신전의 제단은 false 로 예전처럼(공물) 동작한다. */
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty DOME = net.minecraft.world.level.block.state.properties.BooleanProperty.create("dome");
    /** 가운데 방의 물 높이 (단, 한 단 = 2층). */
    public static final net.minecraft.world.level.block.state.properties.IntegerProperty WATER = net.minecraft.world.level.block.state.properties.IntegerProperty.create("water", 0, BlackTortoiseTemplePiece.WATER_STEPS);
    /** 이번 아스피도켈론의 쉼 동안 현무가 이미 솟아올랐는가. */
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty RISEN = net.minecraft.world.level.block.state.properties.BooleanProperty.create("risen");
    private static final int WATER_STEP_TICKS = 10;

    public BlackTortoiseAltarBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(com.example.animalfolklore.midboss.MidbossLair.defaults(this.stateDefinition.any()).setValue(DOME, false).setValue(WATER, 0).setValue(RISEN, false));
    }

    // ---- 중간보스 자리 (MidbossLair) ----

    /** 사방신 던전 제단은 지키는 중간보스를 쓰러뜨리기 전엔 보이지도 만져지지도 않는다 (현무는 물이 다 빠져야). */
    public static boolean hidden(BlockState state) {
        return state.getValue(DOME) && (state.getValue(com.example.animalfolklore.midboss.MidbossLair.LAIR) != com.example.animalfolklore.midboss.MidbossLair.RESTING || state.getValue(WATER) > 0);
    }

    @Override
    protected net.minecraft.world.phys.shapes.VoxelShape getShape(BlockState state, net.minecraft.world.level.BlockGetter level, BlockPos pos, net.minecraft.world.phys.shapes.CollisionContext context) {
        return hidden(state) ? net.minecraft.world.phys.shapes.Shapes.empty() : net.minecraft.world.phys.shapes.Shapes.block();
    }

    @Override
    protected net.minecraft.world.level.block.RenderShape getRenderShape(BlockState state) {
        return hidden(state) ? net.minecraft.world.level.block.RenderShape.INVISIBLE : net.minecraft.world.level.block.RenderShape.MODEL;
    }

    @Override
    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(com.example.animalfolklore.midboss.MidbossLair.LAIR, com.example.animalfolklore.midboss.MidbossLair.LAIR_DAY, DOME, WATER, RISEN);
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
        if (state.getValue(DOME) && this.dome(state, level, pos)) return;
        com.example.animalfolklore.midboss.MidbossLair.tick(com.example.animalfolklore.midboss.MidbossLair.Kind.ASPIDOCHELONE, state, level, pos);
    }

    /**
     * 물 돔: 아스피도켈론이 쓰러져 쉬는 동안 가운데 방의 물을 한 단씩 빼고, 다 빠진 방에 플레이어가 들어서면 북쪽 연못에서 현무가 솟아오른다.
     * 쉼이 끝나면(READY) 물을 다시 채운 뒤에야 잠든 섬이 다시 뜬다. 물을 빼거나 채우는 중이면 true (자리 살피기는 그다음).
     */
    private boolean dome(BlockState s, ServerLevel level, BlockPos pos) {
        int lair = s.getValue(com.example.animalfolklore.midboss.MidbossLair.LAIR), water = s.getValue(WATER);
        boolean resting = lair == com.example.animalfolklore.midboss.MidbossLair.RESTING;
        boolean tortoise = !level.getEntitiesOfClass(BlackTortoiseEntity.class, new AABB(pos).inflate(96.0)).isEmpty();
        if (resting && water > 0 && !tortoise) {
            if (water == BlackTortoiseTemplePiece.WATER_STEPS) {
                level.playSound(null, pos, SoundEvents.CONDUIT_DEACTIVATE, SoundSource.BLOCKS, 6.0f, 0.5f);
                for (ServerPlayer nearby : level.getEntitiesOfClass(ServerPlayer.class, new AABB(pos).inflate(80.0))) {
                    nearby.sendSystemMessage(Component.translatable("message.animalfolklore.black_tortoise_drain").withStyle(ChatFormatting.DARK_AQUA));
                }
            }
            this.layers(level, pos, water * 2 - 1, false);
            level.setBlock(pos, s.setValue(WATER, water - 1), Block.UPDATE_CLIENTS);
            if (water == 1) com.example.animalfolklore.midboss.MidbossLair.revealed(level, pos, "black_tortoise");   // 물이 다 빠지면 제단이 드러난다
            level.scheduleTick(pos, this, WATER_STEP_TICKS);
            return true;
        }
        if (lair == com.example.animalfolklore.midboss.MidbossLair.READY && water < BlackTortoiseTemplePiece.WATER_STEPS && !tortoise) {
            this.layers(level, pos, water * 2 + 1, true);
            level.setBlock(pos, s.setValue(WATER, water + 1).setValue(RISEN, false), Block.UPDATE_CLIENTS);
            level.scheduleTick(pos, this, WATER_STEP_TICKS);
            return true;
        }
        if (!resting && s.getValue(RISEN)) level.setBlock(pos, s = s.setValue(RISEN, false), Block.UPDATE_CLIENTS);
        return false;
    }

    /** 가운데 방의 두 층(바닥 위 from, from+1)을 물로 채우거나 비운다. 제단은 바닥 위 1층. */
    private void layers(ServerLevel level, BlockPos pos, int from, boolean fill) {
        int r = BlackTortoiseTemplePiece.R;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int dy = from; dy <= from + 1; dy++) {
            for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) {
                if (!BlackTortoiseTemplePiece.insideDome(dx, dy, dz)) continue;
                p.set(pos.getX() + dx, pos.getY() - 1 + dy, pos.getZ() + dz);
                BlockState b = level.getBlockState(p);
                if (fill ? b.isAir() : (b.is(net.minecraft.world.level.block.Blocks.WATER) || b.is(net.minecraft.world.level.block.Blocks.KELP)
                        || b.is(net.minecraft.world.level.block.Blocks.KELP_PLANT) || b.is(net.minecraft.world.level.block.Blocks.SEAGRASS))) {
                    level.setBlock(p, fill ? net.minecraft.world.level.block.Blocks.WATER.defaultBlockState() : net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                }
            }
            for (int i = 0; i < 12; i++) {
                double a = level.getRandom().nextDouble() * Math.PI * 2, rr = level.getRandom().nextDouble() * (r - 4);
                level.sendParticles(fill ? ParticleTypes.SPLASH : ParticleTypes.BUBBLE_COLUMN_UP, pos.getX() + 0.5 + Math.cos(a) * rr, pos.getY() + dy, pos.getZ() + 0.5 + Math.sin(a) * rr, 8, 0.5, 0.2, 0.5, 0.1);
            }
        }
    }

    /** 물이 빠진 가운데 방에 서바이벌 플레이어가 들어서면 현무가 북쪽 연못에서 솟아오른다 (한 번의 쉼에 한 번). */
    private void rise(BlockState s, ServerLevel level, BlockPos pos, net.minecraft.world.entity.LivingEntity force) {
        net.minecraft.world.entity.LivingEntity who = force;
        if (who == null || !level.getEntitiesOfClass(BlackTortoiseEntity.class, new AABB(pos).inflate(96.0)).isEmpty()) return;
        BlackTortoiseEntity tortoise = ModEntities.BLACK_TORTOISE.get().create(level, EntitySpawnReason.TRIGGERED);
        if (tortoise == null) return;
        tortoise.snapTo(pos.getX() + 0.5, pos.getY() - 11.0, pos.getZ() + 0.5 + BlackTortoiseTemplePiece.POOL_DZ, 0.0f, 0.0f);
        tortoise.setHome(pos);
        level.addFreshEntity(tortoise);
        level.setBlock(pos, s.setValue(RISEN, true), Block.UPDATE_CLIENTS);
        level.sendParticles(ParticleTypes.NAUTILUS, pos.getX() + 0.5, pos.getY() + 1.5, pos.getZ() + 0.5 + BlackTortoiseTemplePiece.POOL_DZ, 120, 4, 2, 4, 0.5);
        level.playSound(null, pos, SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.HOSTILE, 6.0f, 0.5f);
        for (ServerPlayer nearby : level.getEntitiesOfClass(ServerPlayer.class, new AABB(pos).inflate(96.0))) {
            nearby.sendSystemMessage(Component.translatable("message.animalfolklore.black_tortoise_summoned").withStyle(ChatFormatting.DARK_AQUA));
        }
    }

    /** 공물 없이 빈손·아무 손으로 우클릭해도 깨운다 (2026-12-16 사용자: 사방신 제물 삭제). */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return this.useItemOn(ItemStack.EMPTY, state, level, pos, player, InteractionHand.MAIN_HAND, hit);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        if (state.getValue(DOME)) {   // 사방신 던전 제단: 중간보스를 쓰러뜨린 뒤(쉬는 동안)에만 우클릭을 받는다
            if (!(level instanceof ServerLevel serverLevel)) return InteractionResult.SUCCESS;
            if (state.getValue(com.example.animalfolklore.midboss.MidbossLair.LAIR) != com.example.animalfolklore.midboss.MidbossLair.RESTING || state.getValue(WATER) > 0) {
                return InteractionResult.FAIL;
            }
            BlockState before = state.setValue(RISEN, false);
            serverLevel.setBlock(pos, before, Block.UPDATE_CLIENTS);
            this.rise(before, serverLevel, pos, player);
            if (!serverLevel.getBlockState(pos).getValue(RISEN)) {   // 이미 나와 있음
                if (player instanceof ServerPlayer sp) sp.sendSystemMessage(Component.translatable("message.animalfolklore.altar_busy").withStyle(ChatFormatting.GRAY), true);
                return InteractionResult.FAIL;
            }
            return InteractionResult.SUCCESS;
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }
        if (!serverLevel.getEntitiesOfClass(BlackTortoiseEntity.class, new AABB(pos).inflate(96.0)).isEmpty()) {
            if (player instanceof ServerPlayer sp) {
                sp.sendSystemMessage(Component.translatable("message.animalfolklore.black_tortoise_already").withStyle(ChatFormatting.GRAY), true);
            }
            return InteractionResult.FAIL;
        }
        BlackTortoiseEntity tortoise = ModEntities.BLACK_TORTOISE.get().create(serverLevel, EntitySpawnReason.TRIGGERED);
        if (tortoise == null) {
            return InteractionResult.FAIL;
        }
        // 북쪽 연못 깊은 곳에서 남쪽(제단 쪽)을 보며 솟아오른다
        tortoise.snapTo(pos.getX() + 0.5, pos.getY() - 11.0, pos.getZ() + 0.5 + BlackTortoiseTemplePiece.POOL_DZ, 0.0f, 0.0f);
        tortoise.setHome(pos);
        serverLevel.addFreshEntity(tortoise);

        serverLevel.sendParticles(ParticleTypes.SNOWFLAKE, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 80, 0.4, 1.5, 0.4, 0.05);
        serverLevel.sendParticles(ParticleTypes.NAUTILUS, pos.getX() + 0.5, pos.getY() + 1.5, pos.getZ() + 0.5, 40, 0.6, 0.6, 0.6, 0.5);
        serverLevel.playSound(null, pos, SoundEvents.CONDUIT_ACTIVATE, SoundSource.BLOCKS, 3.0f, 0.5f);
        serverLevel.playSound(null, pos, SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.HOSTILE, 6.0f, 0.5f);
        for (ServerPlayer nearby : serverLevel.getEntitiesOfClass(ServerPlayer.class, new AABB(pos).inflate(96.0))) {
            nearby.sendSystemMessage(Component.translatable("message.animalfolklore.black_tortoise_summoned").withStyle(ChatFormatting.DARK_AQUA));
        }
        return InteractionResult.SUCCESS;
    }
}
