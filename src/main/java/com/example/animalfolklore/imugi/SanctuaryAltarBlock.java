package com.example.animalfolklore.imugi;

import com.example.animalfolklore.aspido.AspidochelonEntity;
import com.example.animalfolklore.kraken.KrakenEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * 신역의 제단: 놓은 자리 둘레 반지름 48블록이 신역이 된다. 신급(용왕·기린·신룡)이 아닌 적대 몹은
 * 모두 신역 밖으로 밀려나고, 신역 안에서는 새로 생겨나지 않는다. 사방신급 보스도 밀려난다.
 */
public class SanctuaryAltarBlock extends Block {
    public static final MapCodec<SanctuaryAltarBlock> CODEC = simpleCodec(SanctuaryAltarBlock::new);
    public static final int RADIUS = 48;
    private static final int PERIOD = 5;
    /** 신급 (밀려나지 않는다). */
    private static final Set<String> GODS = Set.of("dragon_king", "qilin", "divine_dragon");
    private static final Map<ResourceKey<Level>, Set<BlockPos>> ACTIVE = new HashMap<>();

    public SanctuaryAltarBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (level instanceof ServerLevel sl && !oldState.is(this)) {
            ACTIVE.computeIfAbsent(sl.dimension(), k -> new HashSet<>()).add(pos.immutable());
            sl.scheduleTick(pos, this, PERIOD);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        ACTIVE.computeIfAbsent(level.dimension(), k -> new HashSet<>()).add(pos.immutable());
        level.scheduleTick(pos, this, PERIOD);
        Vec3 c = Vec3.atBottomCenterOf(pos);
        AABB area = new AABB(pos).inflate(RADIUS);
        for (Mob m : level.getEntitiesOfClass(Mob.class, area, SanctuaryAltarBlock::isHostile)) {
            Vec3 off = new Vec3(m.getX() - c.x, 0, m.getZ() - c.z);
            if (off.length() > RADIUS) continue;
            Vec3 dir = off.lengthSqr() < 1.0e-3 ? new Vec3(1, 0, 0) : off.normalize();
            m.setPos(m.getX() + dir.x * 2.5, m.getY(), m.getZ() + dir.z * 2.5);
            m.setDeltaMovement(dir.x * 0.6, 0.25, dir.z * 0.6);
            m.hurtMarked = true;
            m.setTarget(null);
            m.getNavigation().stop();
            if (random.nextInt(3) == 0) level.sendParticles(ParticleTypes.END_ROD, m.getX(), m.getY() + m.getBbHeight() * 0.5, m.getZ(), 2, 0.3, 0.3, 0.3, 0.02);
        }
        if (level.getGameTime() % 40 == 0) {   // 신역의 가장자리
            for (int i = 0; i < 24; i++) {
                double a = (level.getGameTime() / 40 * 7 + i) * Math.PI * 2 / 24;
                double x = c.x + Math.cos(a) * RADIUS, z = c.z + Math.sin(a) * RADIUS;
                int y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), (int) Math.floor(z));
                level.sendParticles(ParticleTypes.END_ROD, x, y + 0.5, z, 2, 0.1, 0.4, 0.1, 0.0);
            }
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        level.addParticle(ParticleTypes.END_ROD, pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.6, pos.getY() + 1.1,
                pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.6, 0, 0.06 + random.nextDouble() * 0.04, 0);
    }

    /** 신역에서 밀려나는가: 신급이 아닌 적대 몹. */
    public static boolean isHostile(Mob m) {
        if (!m.isAlive() || GODS.contains(BuiltInRegistries.ENTITY_TYPE.getKey(m.getType()).getPath())) return false;
        if (m instanceof TamableAnimal t && t.isTame() || com.example.animalfolklore.entity.Allies.tamedMonster(m)) return false;
        if (m instanceof ImugiEntity i) return !i.isFriendly() && !i.isAscending();
        if (m instanceof Enemy || m.getType().getCategory() == MobCategory.MONSTER) return true;
        if (m instanceof KrakenEntity || m instanceof AspidochelonEntity) return true;
        return m.getTarget() instanceof Player;
    }

    public static boolean inSanctuary(Level level, Vec3 pos) {
        Set<BlockPos> set = ACTIVE.get(level.dimension());
        if (set == null || set.isEmpty()) return false;
        var it = set.iterator();
        while (it.hasNext()) {
            BlockPos p = it.next();
            double dx = pos.x - (p.getX() + 0.5), dz = pos.z - (p.getZ() + 0.5);
            if (dx * dx + dz * dz > RADIUS * RADIUS || Math.abs(pos.y - p.getY()) > RADIUS) continue;
            if (!level.isLoaded(p)) continue;
            if (!(level.getBlockState(p).getBlock() instanceof SanctuaryAltarBlock)) {
                it.remove();
                continue;
            }
            return true;
        }
        return false;
    }

    /** 신역 안에서는 적대 몹이 생겨나지 않는다. */
    public static void onJoin(EntityJoinLevelEvent event) {
        Entity e = event.getEntity();
        if (event.loadedFromDisk() || event.getLevel().isClientSide() || !(e instanceof Mob m)) return;
        if (isHostile(m) && inSanctuary(event.getLevel(), e.position())) event.setCanceled(true);
    }
}
