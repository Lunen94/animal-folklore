package com.example.animalfolklore.item;

import com.example.animalfolklore.entity.PhoenixEntity;
import com.example.animalfolklore.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;

/**
 * 불사조의 재. 땅에 쓰면 불사조가 다시 태어난다.
 * 원래 주인이 쓰면 길들여진 채로, 다른 사람이 쓰면 야생으로 태어난다.
 */
public class PhoenixAshesItem extends Item {
    public PhoenixAshesItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!(context.getLevel() instanceof ServerLevel level)) {
            return InteractionResult.SUCCESS;
        }
        BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
        PhoenixEntity phoenix = ModEntities.PHOENIX.get().create(level, EntitySpawnReason.TRIGGERED);
        if (phoenix == null) {
            return InteractionResult.FAIL;
        }
        phoenix.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);

        ItemStack stack = context.getItemInHand();
        Player player = context.getPlayer();
        String owner = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag()
                .getStringOr(PhoenixEntity.ASHES_OWNER_KEY, "");
        if (player != null && owner.equals(player.getUUID().toString())) {
            phoenix.tame(player);
            phoenix.setOrderedToSit(true);
        }
        level.addFreshEntity(phoenix);
        phoenix.rebirth(level);

        level.sendParticles(ParticleTypes.LARGE_SMOKE, pos.getX() + 0.5, pos.getY() + 0.2, pos.getZ() + 0.5, 20, 0.3, 0.1, 0.3, 0.02);
        level.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.NEUTRAL, 1.0f, 0.8f);
        if (player == null || !player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return InteractionResult.SUCCESS;
    }
}
