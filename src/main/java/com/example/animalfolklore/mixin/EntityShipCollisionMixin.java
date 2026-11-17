package com.example.animalfolklore.mixin;

import com.example.animalfolklore.ship.ShipCollision;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

/** 움직이는 배의 블록 충돌 상자를 엔티티 충돌 목록에 더한다 (갑판 위를 걷고, 배 벽에 막힌다). */
@Mixin(Entity.class)
public abstract class EntityShipCollisionMixin {
    @ModifyExpressionValue(method = "collide", require = 1, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;getEntityCollisions(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;)Ljava/util/List;"))
    private List<VoxelShape> animalfolklore$shipShapes(List<VoxelShape> original) {
        Entity self = (Entity) (Object) this;
        AABB area = self.getBoundingBox().expandTowards(self.getDeltaMovement()).inflate(1.0);
        return ShipCollision.add(original, self, area, self.level());
    }
}
