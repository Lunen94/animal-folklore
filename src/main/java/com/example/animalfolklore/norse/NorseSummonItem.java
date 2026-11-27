package com.example.animalfolklore.norse;

import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/**
 * 네더 북유럽 보스를 부르는 물건. 네더에서만 쓴다.
 * LAVA: 12블록 안 용암에서 솟는다 · GROUND: 앞쪽 6블록 땅에 나타난다 · NAGLFAR: 나글파르의 키 12블록 안에서만.
 */
public class NorseSummonItem extends Item {
    public enum Where { LAVA, GROUND, NAGLFAR }

    private final Supplier<? extends EntityType<? extends Mob>> boss;
    private final Where where;
    private final String name;

    public NorseSummonItem(Properties properties, String name, Supplier<? extends EntityType<? extends Mob>> boss, Where where) {
        super(properties);
        this.name = name;
        this.boss = boss;
        this.where = where;
    }

    private static @Nullable BlockPos find(ServerLevel level, BlockPos from, int r, java.util.function.Predicate<BlockPos> test) {
        for (BlockPos p : BlockPos.withinManhattan(from, r, 6, r)) if (test.test(p)) return p.immutable();
        return null;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
        if (level.dimension() != Level.NETHER) {
            player.displayClientMessage(Component.translatable("message.animalfolklore.norse.nether_only").withStyle(ChatFormatting.GRAY), true);
            return InteractionResult.FAIL;
        }
        BlockPos at = switch (this.where) {
            case LAVA -> {
                BlockPos lava = find(server, player.blockPosition(), 12, p -> server.getFluidState(p).is(FluidTags.LAVA) && server.getBlockState(p.above()).isAir());
                yield lava == null ? null : lava.above();
            }
            case NAGLFAR -> find(server, player.blockPosition(), 12, p -> server.getBlockState(p).is(NorseRegistry.NAGLFAR_HELM.get())) != null
                    ? player.blockPosition().relative(player.getDirection(), 5) : null;
            default -> player.blockPosition().relative(player.getDirection(), 6);
        };
        if (at == null) {
            player.displayClientMessage(Component.translatable("message.animalfolklore.norse.where." + this.where.name().toLowerCase()).withStyle(ChatFormatting.GRAY), true);
            return InteractionResult.FAIL;
        }
        Mob mob = this.boss.get().create(server, EntitySpawnReason.TRIGGERED);
        if (mob == null) return InteractionResult.FAIL;
        mob.snapTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, player.getYRot() + 180.0f, 0);
        mob.setTarget(player);
        server.addFreshEntity(mob);
        server.sendParticles(this.where == Where.LAVA ? ParticleTypes.LAVA : ParticleTypes.SOUL_FIRE_FLAME, at.getX() + 0.5, at.getY() + 1.0, at.getZ() + 0.5, 60, 1.5, 2.0, 1.5, 0.05);
        server.playSound(null, at, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 2.0f, 0.6f);
        player.getItemInHand(hand).consume(1, player);
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("tooltip.animalfolklore." + this.name + ".0").withStyle(ChatFormatting.GOLD));
        tooltip.accept(Component.translatable("tooltip.animalfolklore." + this.name + ".1").withStyle(ChatFormatting.GRAY));
    }
}
