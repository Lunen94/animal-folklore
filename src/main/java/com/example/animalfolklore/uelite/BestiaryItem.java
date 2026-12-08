package com.example.animalfolklore.uelite;

import com.example.animalfolklore.AnimalFolklore;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 백택의 도감 — 이 모드의 모든 몹이 실린 책. 처음에는 모두 그림자(???)이고, 가방에 넣고 다니며 16블록 안에서 그 몹을 보면 이름이 드러난다.
 * 쓰면 채팅 창에 12줄씩 넘겨 본다 (웅크려 쓰면 첫 장으로). 그림 화면은 아직 없다 — 지금은 글로만 보인다.
 * 못 본 몹도 사는 곳 힌트는 보인다 (bestiary.animalfolklore.hint.*, tools/bestiary_hints.py 로 만든다). 뒤쪽엔 약재·사방신·중간보스 둥지 장이 있다.
 */
public class BestiaryItem extends Item {
    private static final String SEEN = "Seen", PAGE = "Page";
    private static final int PER_PAGE = 12;

    public BestiaryItem(Properties properties) {
        super(properties);
    }

    /** 도감에 실릴 몹 (이 모드의 생물, 분신·부위 같은 것은 빼기 어려워 MISC 분류만 뺀다). */
    static List<EntityType<?>> entries() {
        List<EntityType<?>> out = new ArrayList<>();
        for (EntityType<?> t : BuiltInRegistries.ENTITY_TYPE) {
            var key = BuiltInRegistries.ENTITY_TYPE.getKey(t);
            if (key.getNamespace().equals(AnimalFolklore.MODID) && t.getCategory() != MobCategory.MISC) out.add(t);
        }
        return out;
    }

    private static CompoundTag data(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(level instanceof ServerLevel server) || !(player instanceof net.minecraft.server.level.ServerPlayer sp)) return InteractionResult.SUCCESS;
        CompoundTag tag = data(stack);
        CompoundTag seen = tag.getCompoundOrEmpty(SEEN);
        List<EntityType<?>> all = entries();
        List<Component> lines = lines(all, seen);
        int pages = Math.max(1, (lines.size() + PER_PAGE - 1) / PER_PAGE);
        int page = player.isShiftKeyDown() ? 0 : tag.getIntOr(PAGE, 0) % pages;
        sp.sendSystemMessage(Component.translatable("message.animalfolklore.bestiary.head", seen.size(), all.size(), page + 1, pages).withStyle(ChatFormatting.GOLD));
        for (int i = page * PER_PAGE; i < Math.min(lines.size(), (page + 1) * PER_PAGE); i++) sp.sendSystemMessage(lines.get(i));
        tag.putInt(PAGE, (page + 1) % pages);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        server.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1.0f, 1.0f);
        return InteractionResult.SUCCESS;
    }

    /** 도감 줄: 몹(본 몹은 이름, 못 본 몹은 ???, 둘 다 사는 곳 힌트), 이어서 약재·사방신·중간보스 둥지 장. */
    private static List<Component> lines(List<EntityType<?>> all, CompoundTag seen) {
        List<Component> out = new ArrayList<>();
        out.add(Component.literal("[").append(Component.translatable("bestiary.animalfolklore.section.0")).append("]").withStyle(ChatFormatting.YELLOW));
        for (EntityType<?> t : all) {
            var key = BuiltInRegistries.ENTITY_TYPE.getKey(t);
            String hintKey = "bestiary.animalfolklore.hint." + key.getPath();
            Component hint = Component.literal(" — ").append(Component.translatableWithFallback(hintKey, "?")).withStyle(ChatFormatting.DARK_AQUA);
            if (seen.contains(key.toString())) {
                out.add(Component.literal(" ■ ").append(t.getDescription()).withStyle(ChatFormatting.WHITE).append(hint));
            } else {
                out.add(Component.literal(" □ ???").withStyle(ChatFormatting.DARK_GRAY).append(hint));
            }
        }
        int[][] sections = {{1, 1, 2}, {2, 3, 7}, {3, 8, 11}};   // 장 번호, 첫 줄, 끝 줄
        for (int[] sec : sections) {
            out.add(Component.literal("[").append(Component.translatable("bestiary.animalfolklore.section." + sec[0])).append("]").withStyle(ChatFormatting.YELLOW));
            for (int i = sec[1]; i <= sec[2]; i++) {
                out.add(Component.literal(" ◆ ").append(Component.translatable("bestiary.animalfolklore.place." + i)).withStyle(ChatFormatting.GRAY));
            }
        }
        return out;
    }

    /** 가방에 도감이 있으면 2초마다 16블록 안에 보이는 이 모드 몹을 적어 넣는다. */
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        if (!(p.level() instanceof ServerLevel level) || p.tickCount % 40 != 0) return;
        Inventory inv = p.getInventory();
        ItemStack book = ItemStack.EMPTY;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (inv.getItem(i).getItem() instanceof BestiaryItem) { book = inv.getItem(i); break; }
        }
        if (book.isEmpty()) return;
        CompoundTag tag = data(book);
        CompoundTag seen = tag.getCompoundOrEmpty(SEEN);
        boolean changed = false;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(16.0), e -> e != p && p.hasLineOfSight(e))) {
            var key = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType());
            if (!key.getNamespace().equals(AnimalFolklore.MODID) || seen.contains(key.toString())) continue;
            seen.putBoolean(key.toString(), true);
            changed = true;
            p.displayClientMessage(Component.translatable("message.animalfolklore.bestiary.new", e.getType().getDescription()).withStyle(ChatFormatting.AQUA), true);
        }
        if (changed) {
            tag.put(SEEN, seen);
            book.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
            level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 0.6f, 1.4f);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("tooltip.animalfolklore.baekdaek_bestiary.0", data(stack).getCompoundOrEmpty(SEEN).size()).withStyle(ChatFormatting.GOLD));
        tooltip.accept(Component.translatable("tooltip.animalfolklore.baekdaek_bestiary.1").withStyle(ChatFormatting.GRAY));
    }
}
