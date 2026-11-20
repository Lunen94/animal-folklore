package com.example.animalfolklore.ship;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * 배 대포 (Small Ships 처럼): 대포를 들고 배를 우클릭하면 정해진 자리에 하나씩 단다 (돛단배 0, 거북선 4, 범선 6).
 * 거북선은 14문에 용머리 화포(앞을 보고 쏘면)까지. 조타 중 스페이스를 누르면 <b>보는 쪽 뱃전</b>의 대포가 한꺼번에 쏜다. 한 문에 포탄 1 + 화약 1 (배 보관함에서), 2.5초에 한 번.
 */
public final class ShipCannons {
    private ShipCannons() {}

    /** 대포 자리 (배 기준 칸 좌표, 오른쪽(+x) 뱃전이면 true). 왼쪽·오른쪽 번갈아. */
    public record Mount(int x, int y, int z, boolean starboard, double out) {}

    public static List<Mount> mounts(String design) {
        return switch (design) {
            case "galleon" -> List.of(new Mount(-3, 4, 0, false, 0), new Mount(3, 4, 0, true, 0), new Mount(-3, 4, -4, false, 0),
                    new Mount(3, 4, -4, true, 0), new Mount(-3, 4, 4, false, 0), new Mount(3, 4, 4, true, 0));
            // 거북선: 양 뱃전 포구 7개씩 = 14문 (+ 용머리 화포는 따로, 늘 달려 있다)
            case "turtle_ship" -> {
                List<Mount> l = new java.util.ArrayList<>();
                for (int z : new int[]{0, -3, 3, -6, 6, -9, 9}) {
                    l.add(new Mount(-4, 4, z, false, 0.6));
                    l.add(new Mount(4, 4, z, true, 0.6));
                }
                yield List.copyOf(l);
            }
            case "caleuche" -> mounts("galleon");
            default -> List.of();
        };
    }

    static void mount(ServerLevel level, ShipEntity ship, Player player, InteractionHand hand) {
        List<Mount> slots = mounts(ship.designName());
        if (ship.cannons() >= slots.size()) {
            player.displayClientMessage(Component.translatable(slots.isEmpty() ? "message.animalfolklore.ship.no_cannon_slot" : "message.animalfolklore.ship.cannons_full",
                    slots.size()).withStyle(ChatFormatting.YELLOW), true);
            return;
        }
        ship.setCannons(ship.cannons() + 1);
        if (!player.getAbilities().instabuild) player.getItemInHand(hand).shrink(1);
        level.playSound(null, ship.getX(), ship.getY(), ship.getZ(), SoundEvents.ANVIL_PLACE, SoundSource.NEUTRAL, 0.8f, 1.2f);
        player.displayClientMessage(Component.translatable("message.animalfolklore.ship.cannon_mounted", ship.cannons(), slots.size()).withStyle(ChatFormatting.AQUA), true);
    }

    private static int count(ShipEntity ship, net.minecraft.world.item.Item item) {
        int n = 0;
        for (int i = 0; i < ship.storage.getContainerSize(); i++) {
            ItemStack s = ship.storage.getItem(i);
            if (s.is(item)) n += s.getCount();
        }
        return n;
    }

    private static boolean take(ShipEntity ship, net.minecraft.world.item.Item item) {
        for (int i = 0; i < ship.storage.getContainerSize(); i++) {
            ItemStack s = ship.storage.getItem(i);
            if (s.is(item)) {
                s.shrink(1);
                ship.storage.setChanged();
                return true;
            }
        }
        return false;
    }

    /** 포탄 1 + 화약 1 을 배 보관함에서 꺼낸다. 없으면 알리고 false. */
    static boolean takeAmmo(ShipEntity ship, ServerPlayer pilot) {
        if (count(ship, ShipRegistry.CANNONBALL.get()) < 1 || count(ship, Items.GUNPOWDER) < 1) {
            pilot.displayClientMessage(Component.translatable("message.animalfolklore.ship.no_ammo").withStyle(ChatFormatting.RED), true);
            return false;
        }
        take(ship, ShipRegistry.CANNONBALL.get());
        take(ship, Items.GUNPOWDER);
        return true;
    }

    static void fire(ServerLevel level, ShipEntity ship, ServerPlayer pilot) {
        if (ship.fireCooldownLeft() > 0) return;
        int reload = ShipStats.of(ship.designName()).reload();
        // 거북선: 앞을 보고 쏘면 용머리 화포
        if (TurtleShip.is(ship) && TurtleShip.dragonFire(level, ship, pilot)) {
            ship.startFireCooldown(reload);
            return;
        }
        if (ship.cannons() == 0) return;
        Vec3 o = ship.toWorld(0, 0, 0);
        Vec3 starboardDir = ship.toWorld(1, 0, 0).subtract(o);            // 배 기준 +x = 오른쪽 뱃전
        Vec3 look = pilot.getLookAngle();
        boolean starboard = look.x * starboardDir.x + look.z * starboardDir.z > 0;
        List<Mount> slots = mounts(ship.designName());
        int fired = 0;
        for (int i = 0; i < Math.min(ship.cannons(), slots.size()); i++) {
            Mount m = slots.get(i);
            if (m.starboard() != starboard) continue;
            if (!takeAmmo(ship, pilot)) break;
            Vec3 side = starboard ? starboardDir : starboardDir.scale(-1);
            Vec3 muzzle = ship.toWorld(m.x() + (starboard ? 1.0 : -1.0) * (0.9 + m.out()), m.y() + 0.5, m.z());
            CannonballProjectile ball = new CannonballProjectile(level, pilot);
            ball.setHomeShip(ship);
            ball.setPos(muzzle.x, muzzle.y, muzzle.z);
            Vec3 shipVel = ship.forward().scale(ship.speed());
            ball.setDeltaMovement(side.scale(2.0).add(0, 0.12 + level.random.nextGaussian() * 0.02, 0).add(shipVel)
                    .add(level.random.nextGaussian() * 0.03, 0, level.random.nextGaussian() * 0.03));
            level.addFreshEntity(ball);
            level.sendParticles(ParticleTypes.LARGE_SMOKE, muzzle.x, muzzle.y, muzzle.z, 12, 0.2, 0.2, 0.2, 0.05);
            level.sendParticles(ParticleTypes.FLAME, muzzle.x, muzzle.y, muzzle.z, 6, 0.1, 0.1, 0.1, 0.05);
            level.playSound(null, muzzle.x, muzzle.y, muzzle.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 2.0f, 0.6f + level.random.nextFloat() * 0.2f);
            fired++;
        }
        if (fired > 0) ship.startFireCooldown(reload);
    }

    /** 조타하는 사람 화면 아래: 돛 · 바람 · 속도 · 대포 · 탄. */
    static void hud(ServerLevel level, ShipEntity ship, ServerPlayer pilot) {
        String bars = "■".repeat(ship.sail()) + "□".repeat(ShipEntity.SAIL_STEPS - ship.sail());
        Component wind = Component.translatable("hud.animalfolklore.ship.wind." + Wind.kind(level, ship.forward()));
        String speed = String.format(java.util.Locale.ROOT, "%.1f", Math.abs(ship.speed()) * 20);
        Component line = ship.cannons() > 0
                ? Component.translatable("hud.animalfolklore.ship.cannons", bars, wind, speed, ship.cannons(),
                        count(ship, ShipRegistry.CANNONBALL.get()), count(ship, Items.GUNPOWDER))
                : Component.translatable("hud.animalfolklore.ship", bars, wind, speed);
        Component hull = Component.translatable("hud.animalfolklore.ship.hull", ship.hull(), ship.maxHull())
                .withStyle(ship.hull() < ship.maxHull() / 3 ? ChatFormatting.RED : ChatFormatting.WHITE);
        pilot.displayClientMessage(line.copy().append("  ").append(hull), true);
    }
}
