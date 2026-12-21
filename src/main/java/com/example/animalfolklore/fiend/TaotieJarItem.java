package com.example.animalfolklore.fiend;

import java.lang.reflect.Field;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 도철 항아리 (饕餮 — 무엇이든 삼키는 탐욕): 왼손이나 오른손에 들고 있으면 둘레 16블록의 바닥 아이템과 경험치 구슬을
 * 빨아들인다 (0.5초마다). 아이템은 항아리 안 54칸에, 경험치는 7마다 경험치 병 하나가 되어 들어간다 (병 하나 = 평균 7).
 * 들고 우클릭하면 배낭처럼 열린다. 연 동안에는 빨아들이지 않는다. 방금 플레이어가 버린 아이템과 다른 도철 항아리는 삼키지 않는다.
 */
public class TaotieJarItem extends Item {
    public static final int SIZE = 54, RANGE = 16, PERIOD = 10, XP_PER_BOTTLE = 7;
    private static Field orbCount;

    public TaotieJarItem(Properties p) {
        super(p);
    }

    // ---------------------------------------------------------------- 안에 든 것
    static NonNullList<ItemStack> contents(ItemStack jar) {
        NonNullList<ItemStack> list = NonNullList.withSize(SIZE, ItemStack.EMPTY);
        jar.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(list);
        return list;
    }

    static void store(ItemStack jar, List<ItemStack> list) {
        jar.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(list));
    }

    private static int xp(ItemStack jar) {
        CustomData d = jar.get(DataComponents.CUSTOM_DATA);
        return d == null ? 0 : d.copyTag().getIntOr("TaotieXp", 0);
    }

    private static void setXp(ItemStack jar, int v) {
        CompoundTag t = jar.has(DataComponents.CUSTOM_DATA) ? jar.get(DataComponents.CUSTOM_DATA).copyTag() : new CompoundTag();
        t.putInt("TaotieXp", v);
        jar.set(DataComponents.CUSTOM_DATA, CustomData.of(t));
    }

    /** 목록에 넣고 남은 것을 돌려준다. */
    static ItemStack insert(NonNullList<ItemStack> list, ItemStack in) {
        ItemStack rest = in.copy();
        for (int i = 0; i < list.size() && !rest.isEmpty(); i++) {
            ItemStack s = list.get(i);
            if (!s.isEmpty() && ItemStack.isSameItemSameComponents(s, rest)) {
                int move = Math.min(rest.getCount(), s.getMaxStackSize() - s.getCount());
                if (move > 0) {
                    s.grow(move);
                    rest.shrink(move);
                }
            }
        }
        for (int i = 0; i < list.size() && !rest.isEmpty(); i++) {
            if (list.get(i).isEmpty()) {
                list.set(i, rest.copy());
                rest = ItemStack.EMPTY;
            }
        }
        return rest;
    }

    // ---------------------------------------------------------------- 빨아들이기
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        if (!(p.level() instanceof ServerLevel level) || p.isSpectator() || p.tickCount % PERIOD != 0 || p.containerMenu instanceof JarMenu) return;
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack jar = p.getItemInHand(hand);
            if (jar.getItem() instanceof TaotieJarItem) {
                vacuum(level, p, jar);
                return;   // 두 손에 들어도 한 번만
            }
        }
    }

    private static void vacuum(ServerLevel level, Player p, ItemStack jar) {
        AABB box = p.getBoundingBox().inflate(RANGE);
        NonNullList<ItemStack> list = contents(jar);
        boolean changed = false, ate = false;
        for (ItemEntity e : level.getEntitiesOfClass(ItemEntity.class, box, ie -> ie.isAlive() && ie.distanceToSqr(p) <= RANGE * RANGE)) {
            ItemStack st = e.getItem();
            if (st.isEmpty() || st.getItem() instanceof TaotieJarItem) continue;
            if (e.hasPickUpDelay() && e.getOwner() == p) continue;   // 방금 내가 버린 것
            ItemStack rest = insert(list, st);
            if (rest.getCount() == st.getCount()) continue;   // 꽉 참
            level.sendParticles(ParticleTypes.PORTAL, e.getX(), e.getY() + 0.2, e.getZ(), 6, 0.15, 0.15, 0.15, 0.3);
            if (rest.isEmpty()) e.discard();
            else e.setItem(rest);
            changed = ate = true;
        }
        int xp = xp(jar);
        int before = xp;
        for (ExperienceOrb orb : level.getEntitiesOfClass(ExperienceOrb.class, box, o -> o.isAlive() && o.distanceToSqr(p) <= RANGE * RANGE)) {
            xp += orb.getValue() * count(orb);
            level.sendParticles(ParticleTypes.PORTAL, orb.getX(), orb.getY() + 0.1, orb.getZ(), 4, 0.1, 0.1, 0.1, 0.3);
            orb.discard();
        }
        while (xp >= XP_PER_BOTTLE) {   // 경험치 병으로 바꿔 넣는다 (꽉 차면 경험치로 남겨 둔다)
            ItemStack rest = insert(list, new ItemStack(Items.EXPERIENCE_BOTTLE));
            if (!rest.isEmpty()) break;
            xp -= XP_PER_BOTTLE;
            changed = true;
        }
        if (xp != before) {
            setXp(jar, xp);
            ate = true;
        }
        if (changed) store(jar, list);
        if (ate) level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.GENERIC_EAT.value(), SoundSource.PLAYERS, 0.35f, 0.7f);
    }

    /** 합쳐진 경험치 구슬의 개수 (1.21 구슬은 같은 값끼리 하나로 합친다). */
    private static int count(ExperienceOrb orb) {
        try {
            if (orbCount == null) {
                orbCount = ExperienceOrb.class.getDeclaredField("count");
                orbCount.setAccessible(true);
            }
            return Math.max(1, orbCount.getInt(orb));
        } catch (ReflectiveOperationException | RuntimeException ex) {
            return 1;
        }
    }

    // ---------------------------------------------------------------- 열기
    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        ItemStack jar = player.getItemInHand(hand);
        player.openMenu(new SimpleMenuProvider((id, inv, pl) -> new JarMenu(id, inv, new JarContainer(jar), jar, hand),
                jar.getHoverName()));
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.DECORATED_POT_INSERT, SoundSource.PLAYERS, 0.8f, 0.8f);
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("tooltip.animalfolklore.taotie_jar.0").withStyle(ChatFormatting.GRAY));
        tooltip.accept(Component.translatable("tooltip.animalfolklore.taotie_jar.1").withStyle(ChatFormatting.GRAY));
        long used = contents(stack).stream().filter(s -> !s.isEmpty()).count();
        tooltip.accept(Component.translatable("tooltip.animalfolklore.taotie_jar.fill", used, SIZE, xp(stack)).withStyle(ChatFormatting.GOLD));
    }

    /** 항아리 안: 바뀔 때마다 항아리 아이템에 바로 적는다. 도철 항아리는 넣을 수 없다. */
    static class JarContainer extends SimpleContainer {
        private final ItemStack jar;

        JarContainer(ItemStack jar) {
            super(SIZE);
            this.jar = jar;
            NonNullList<ItemStack> list = contents(jar);
            for (int i = 0; i < SIZE; i++) this.setItem(i, list.get(i));
        }

        @Override
        public boolean canPlaceItem(int slot, ItemStack stack) {
            return !(stack.getItem() instanceof TaotieJarItem);
        }

        @Override
        public void setChanged() {
            super.setChanged();
            store(this.jar, this.getItems());
        }
    }

    /** 상자 화면 (6줄). 든 손에서 항아리가 바뀌면 닫히고, 항아리 자체는 집을 수 없다. */
    static class JarMenu extends ChestMenu {
        private final ItemStack jar;
        private final InteractionHand hand;
        private final Player player;

        JarMenu(int id, Inventory inv, JarContainer c, ItemStack jar, InteractionHand hand) {
            super(MenuType.GENERIC_9x6, id, inv, c, 6);
            this.jar = jar;
            this.hand = hand;
            this.player = inv.player;
        }

        @Override
        public boolean stillValid(Player p) {
            return p.getItemInHand(this.hand) == this.jar && !this.jar.isEmpty();
        }

        @Override
        public void clicked(int slot, int button, ClickType type, Player p) {
            if (slot >= 0 && slot < this.slots.size() && this.slots.get(slot).getItem() == this.jar) return;
            if (type == ClickType.SWAP && this.hand == InteractionHand.MAIN_HAND && button == p.getInventory().getSelectedSlot()) return;
            if (type == ClickType.SWAP && this.hand == InteractionHand.OFF_HAND && button == 40) return;
            super.clicked(slot, button, type, p);
        }
    }
}
