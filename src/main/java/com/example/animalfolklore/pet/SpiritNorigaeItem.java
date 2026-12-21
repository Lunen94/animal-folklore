package com.example.animalfolklore.pet;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

/**
 * 영혼 노리개: 영물의 혼이 깃드는 노리개 하나. Curios 부적 칸에 걸고 G 키로 영혼 목록을 연다.
 * 건 채 영물이 될 몹을 잡으면 혼이 쌓여 그 영물이 되살아난다 ({@link PetManager#onDeath}).
 * 영물은 잡아서 혼을 모아야만 깨어난다 (사용자 결정 2026-12-21). 이미 깨어난 영물은 노리개를 들고 다른 손에 그 혼(아이템)을 쥔 채
 * 우클릭하면 혼 기운 +200.
 */
public class SpiritNorigaeItem extends Item {
    public static final int SOUL_FEED = 200;

    public SpiritNorigaeItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack norigae = player.getItemInHand(hand);
        ItemStack other = player.getItemInHand(hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        SpiritKind kind = SpiritKind.bySoul(other);
        if (kind == null) {
            if (!level.isClientSide()) player.displayClientMessage(Component.translatable("message.animalfolklore.norigae.hint").withStyle(ChatFormatting.GRAY), true);
            return InteractionResult.PASS;
        }
        if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
        Norigae.Spirit had = Norigae.get(norigae, kind);
        if (had == null) {   // 혼 아이템으로는 깨울 수 없다: 그 몹을 잡아 혼을 모아야 한다
            player.displayClientMessage(Component.translatable("message.animalfolklore.norigae.hunt_first",
                    Component.translatable("spirit.animalfolklore." + kind.id)).withStyle(ChatFormatting.GRAY), true);
            return InteractionResult.FAIL;
        }
        int before = had == null ? -1 : had.stage();
        Norigae.Spirit now = had == null ? new Norigae.Spirit(kind, 0, 0L) : new Norigae.Spirit(kind, had.growth() + SOUL_FEED, had.restUntil());
        Norigae.put(norigae, now);
        if (!player.getAbilities().instabuild) other.shrink(1);
        server.sendParticles(new DustParticleOptions(kind.color, 1.6f), player.getX(), player.getY() + 1.2, player.getZ(), 30, 0.5, 0.6, 0.5, 0);
        server.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.0f, 1.2f);
        Component name = Component.translatable("spirit.animalfolklore." + kind.id);
        if (had == null) {
            player.displayClientMessage(Component.translatable("message.animalfolklore.norigae.awakened", name).withStyle(ChatFormatting.GOLD), false);
        } else {
            player.displayClientMessage(Component.translatable("message.animalfolklore.norigae.fed", name, SOUL_FEED).withStyle(ChatFormatting.AQUA), true);
            if (now.stage() > before) PetManager.onStageUp(server, player, kind, now.stage());
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        var spirits = Norigae.read(stack);
        tooltip.accept(Component.translatable("tooltip.animalfolklore.spirit_norigae.0").withStyle(ChatFormatting.GOLD));
        tooltip.accept(Component.translatable("tooltip.animalfolklore.spirit_norigae.1").withStyle(ChatFormatting.GRAY));
        for (SpiritKind k : SpiritKind.values()) {
            int n = Norigae.souls(stack, k);
            if (n > 0 && Norigae.get(stack, k) == null) {
                tooltip.accept(Component.literal(" · ").append(Component.translatable("spirit.animalfolklore." + k.id))
                        .append(Component.translatable("tooltip.animalfolklore.spirit_norigae.souls", n, k.soulsNeeded())).withStyle(ChatFormatting.DARK_AQUA));
            }
        }
        for (Norigae.Spirit s : spirits) {
            tooltip.accept(Component.literal(" · ").append(Component.translatable("spirit.animalfolklore." + s.kind().id))
                    .append(" ").append(Component.translatable("spirit.animalfolklore.stage." + SpiritKind.STAGE_KEYS[s.stage()]))
                    .append(" (" + s.growth() + ")").withStyle(ChatFormatting.AQUA));
        }
    }
}
