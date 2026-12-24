package com.example.animalfolklore.norse.ygg;

import com.example.animalfolklore.midboss.Den;
import com.example.animalfolklore.midboss.MidbossLair;
import com.example.animalfolklore.norse.NidhoggEntity;
import com.example.animalfolklore.norse.NorseRegistry;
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
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;

/**
 * 세계수의 제단: 서쪽 홀의 수르트와 동쪽 홀의 요르문간드를 둘 다 쓰러뜨린 뒤(두 보금자리 돌이 쉬는 중) <b>갉힌 세계수 뿌리</b>를 바치면
 * 제단 앞 봉인이 열려 지하 뿌리 방으로 계단이 드러나고, 뿌리 방에 니드호그가 깨어난다.
 * 같은 두 번의 승리로는 한 번만 바칠 수 있다 (OFFERED에 그때 두 돌의 쉬기 시작한 날을 적어 둔다; 64 = 아직 없음).
 */
public class YggdrasilAltarBlock extends Block {
    public static final IntegerProperty OFFERED = IntegerProperty.create("offered", 0, 64);

    public YggdrasilAltarBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(OFFERED, 64));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(OFFERED);
    }

    /** 제단 위치 → 구조물 바닥 가운데. */
    private static BlockPos center(BlockPos altar) {
        return altar.offset(0, -1, -YggdrasilPiece.ALTAR_Z);
    }

    private static int stage(Level level, BlockPos p) {
        BlockState s = level.getBlockState(p);
        return s.hasProperty(MidbossLair.LAIR) && s.hasProperty(Den.KIND) ? s.getValue(MidbossLair.LAIR) : -1;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(NorseRegistry.GNAWED_ROOT.get())) {
            if (player instanceof ServerPlayer sp) sp.displayClientMessage(Component.translatable("message.animalfolklore.ygg_altar.needs").withStyle(ChatFormatting.GRAY), true);
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
        BlockPos c = center(pos);
        BlockPos surtr = YggdrasilPiece.surtrDen(c), jorm = YggdrasilPiece.jormDen(c);
        if (stage(server, surtr) != MidbossLair.RESTING || stage(server, jorm) != MidbossLair.RESTING) {
            player.displayClientMessage(Component.translatable("message.animalfolklore.ygg_altar.guarded").withStyle(ChatFormatting.RED), true);
            return InteractionResult.FAIL;
        }
        int key = (server.getBlockState(surtr).getValue(MidbossLair.LAIR_DAY) * 7 + server.getBlockState(jorm).getValue(MidbossLair.LAIR_DAY)) % 64;
        if (state.getValue(OFFERED) == key) {
            player.displayClientMessage(Component.translatable("message.animalfolklore.ygg_altar.spent").withStyle(ChatFormatting.GRAY), true);
            return InteractionResult.FAIL;
        }
        if (!server.getEntitiesOfClass(NidhoggEntity.class, new AABB(c).inflate(120.0)).isEmpty()) {
            player.displayClientMessage(Component.translatable("message.animalfolklore.ygg_altar.already").withStyle(ChatFormatting.GRAY), true);
            return InteractionResult.FAIL;
        }
        stack.consume(1, player);
        server.setBlock(pos, state.setValue(OFFERED, key), Block.UPDATE_ALL);
        // 봉인이 열린다
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = YggdrasilPiece.SEAL_Z0; dz <= YggdrasilPiece.SEAL_Z1; dz++) {
                BlockPos s = c.offset(dx, 0, dz);
                if (server.getBlockState(s).is(Blocks.REINFORCED_DEEPSLATE)) server.setBlock(s, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                server.sendParticles(ParticleTypes.LARGE_SMOKE, s.getX() + 0.5, s.getY() + 0.5, s.getZ() + 0.5, 3, 0.3, 0.3, 0.3, 0.02);
            }
        }
        server.playSound(null, pos, SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 4.0f, 0.6f);
        server.playSound(null, pos, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.5f, 0.6f);
        // 뿌리 방에 니드호그가 깨어난다
        Mob mob = NorseRegistry.NIDHOGG.get().create(server, EntitySpawnReason.TRIGGERED);
        if (mob != null) {
            BlockPos at = c.offset(0, YggdrasilPiece.CH_CY - 6, -26);   // 뿌리목을 피해 방 앞쪽 허공
            mob.snapTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 180.0f, 0.0f);
            mob.setPersistenceRequired();
            if (mob instanceof com.example.animalfolklore.norse.NidhoggEntity nid) nid.setArena(c.offset(0, YggdrasilPiece.CH_FLOOR + 1, 0));
            server.addFreshEntity(mob);
        }
        for (ServerPlayer p : server.getEntitiesOfClass(ServerPlayer.class, new AABB(c).inflate(96))) {
            p.sendSystemMessage(Component.translatable("message.animalfolklore.ygg_altar.opened").withStyle(ChatFormatting.DARK_GREEN));
        }
        return InteractionResult.SUCCESS;
    }
}
