E="net/minecraft/world/entity/"
SUP={E+"LivingEntity":[E+"Entity"],E+"Mob":[E+"LivingEntity"],E+"PathfinderMob":[E+"Mob"],E+"monster/Monster":[E+"PathfinderMob",E+"monster/Enemy"],E+"AgeableMob":[E+"PathfinderMob"],E+"animal/Animal":[E+"AgeableMob"],E+"TamableAnimal":[E+"animal/Animal"],
E+"player/Player":[E+"LivingEntity"],"net/minecraft/server/level/ServerPlayer":[E+"player/Player"],
E+"projectile/Projectile":[E+"Entity"],E+"projectile/arrow/AbstractArrow":[E+"projectile/Projectile"],E+"projectile/ThrowableProjectile":[E+"projectile/Projectile"],E+"projectile/throwableitemprojectile/ThrowableItemProjectile":[E+"projectile/ThrowableProjectile"],E+"LightningBolt":[E+"Entity"],
"net/minecraft/server/level/ServerLevel":["net/minecraft/world/level/Level","net/minecraft/world/level/WorldGenLevel"],"net/minecraft/world/level/Level":["net/minecraft/world/level/LevelAccessor"],"net/minecraft/world/level/LevelAccessor":["net/minecraft/world/level/LevelReader"],"net/minecraft/world/level/ServerLevelAccessor":["net/minecraft/world/level/LevelAccessor"],"net/minecraft/world/level/WorldGenLevel":["net/minecraft/world/level/ServerLevelAccessor"],"net/minecraft/world/level/LevelReader":["net/minecraft/world/level/BlockGetter"],
"net/minecraft/core/BlockPos":["net/minecraft/core/Vec3i"],"net/minecraft/core/BlockPos$MutableBlockPos":["net/minecraft/core/BlockPos"],
"net/minecraft/core/particles/DustParticleOptions":["net/minecraft/core/particles/ParticleOptions"],"net/minecraft/core/particles/SimpleParticleType":["net/minecraft/core/particles/ParticleOptions"],
"net/minecraft/core/Holder$Reference":["net/minecraft/core/Holder<T>"],"net/neoforged/neoforge/registries/DeferredHolder":["net/minecraft/core/Holder<R>"],"net/neoforged/neoforge/registries/DeferredItem":["net/neoforged/neoforge/registries/DeferredHolder<net.minecraft.world.item.Item,T>"],
"net/minecraft/network/chat/MutableComponent":["net/minecraft/network/chat/Component"],"net/minecraft/world/phys/EntityHitResult":["net/minecraft/world/phys/HitResult"],"net/minecraft/world/phys/BlockHitResult":["net/minecraft/world/phys/HitResult"],
"net/minecraft/world/item/BowItem":["net/minecraft/world/item/Item"],"net/minecraft/world/item/ShieldItem":["net/minecraft/world/item/Item"],"net/minecraft/world/item/SpawnEggItem":["net/minecraft/world/item/Item"],"net/minecraft/world/item/BlockItem":["net/minecraft/world/item/Item"],"net/minecraft/world/item/BundleItem":["net/minecraft/world/item/Item"],
"net/neoforged/neoforge/event/entity/living/LivingIncomingDamageEvent":["net/neoforged/bus/api/Event"],"net/neoforged/neoforge/event/entity/living/LivingDeathEvent":["net/neoforged/bus/api/Event"],
"net/neoforged/neoforge/registries/DeferredRegister$Items":["net/neoforged/neoforge/registries/DeferredRegister<net.minecraft.world.item.Item>"],
"net/minecraft/core/Registry":["net/minecraft/core/HolderLookup$RegistryLookup<T>"],"net/minecraft/core/RegistryAccess$Frozen":["net/minecraft/core/RegistryAccess"],
"net/minecraft/core/DefaultedRegistry":["net/minecraft/core/Registry<T>"],
}
for ev in ("LivingDamageEvent","MobEffectEvent"): pass
GEN={"net/minecraft/core/Holder":"<T>","net/minecraft/core/Holder$Reference":"<T>","net/minecraft/resources/ResourceKey":"<T>","net/minecraft/tags/TagKey":"<T>",E+"EntityType":"<T>","net/minecraft/core/Registry":"<T>","net/minecraft/core/DefaultedRegistry":"<T>","net/minecraft/core/HolderLookup$RegistryLookup":"<T>",
"net/neoforged/neoforge/registries/DeferredHolder":"<R,T extends R>","net/neoforged/neoforge/registries/DeferredItem":"<T extends net.minecraft.world.item.Item>","net/neoforged/neoforge/registries/DeferredRegister":"<T>"}
IFACE={"net/minecraft/core/particles/ParticleOptions","net/minecraft/core/Holder",E+"monster/Enemy",E+"NeutralMob","net/minecraft/core/HolderLookup$RegistryLookup","net/minecraft/core/Registry","net/minecraft/core/DefaultedRegistry","net/minecraft/network/chat/Component","net/neoforged/bus/api/IEventBus","net/minecraft/world/level/BlockGetter","net/minecraft/world/level/LevelReader","net/minecraft/world/level/LevelAccessor"}
ABST=set(); ENUM={}; EXTRA={}; REPLACE={}
ADD={}
exec(open("hier2.py").read())
