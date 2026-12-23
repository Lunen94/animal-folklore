EXTRA.update({
"net/minecraft/core/Holder":"T value(); boolean is(Holder<T> h); boolean is(ResourceKey<T> k); boolean is(net.minecraft.tags.TagKey<T> k);".replace("ResourceKey<","net.minecraft.resources.ResourceKey<"),
"net/minecraft/core/Holder$Reference":"public T value(){return null;} public boolean is(Holder<T> h){return false;} public boolean is(net.minecraft.resources.ResourceKey<T> k){return false;} public boolean is(net.minecraft.tags.TagKey<T> k){return false;}",
"net/minecraft/core/HolderLookup$RegistryLookup":"",
"net/minecraft/core/Registry":"java.util.Optional<Holder.Reference<T>> get(net.minecraft.resources.ResourceKey<T> k); Holder.Reference<T> getOrThrow(net.minecraft.resources.ResourceKey<T> k); T getValue(net.minecraft.resources.Identifier i); net.minecraft.resources.Identifier getKey(T t);",
"net/minecraft/core/DefaultedRegistry":"T getValue(net.minecraft.resources.Identifier i); net.minecraft.resources.Identifier getKey(T t);",
"net/minecraft/core/RegistryAccess":"<T> Registry<T> lookupOrThrow(net.minecraft.resources.ResourceKey<? extends Registry<? extends T>> k);",
"net/minecraft/resources/ResourceKey":"public static <T> ResourceKey<T> create(ResourceKey<? extends net.minecraft.core.Registry<T>> r,Identifier i){return null;}",
"net/minecraft/tags/TagKey":"public static <T> TagKey<T> create(net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<T>> r,net.minecraft.resources.Identifier i){return null;}",
"net/neoforged/neoforge/registries/DeferredHolder":"public T get(){return null;} public T value(){return null;} public boolean is(net.minecraft.core.Holder<R> h){return false;} public boolean is(net.minecraft.resources.ResourceKey<R> k){return false;} public boolean is(net.minecraft.tags.TagKey<R> k){return false;}",
"net/neoforged/neoforge/registries/DeferredRegister":"public <I extends T> DeferredHolder<T,I> register(String s,java.util.function.Supplier<? extends I> f){return null;}",
"net/neoforged/neoforge/registries/DeferredRegister$Items":"public <I extends net.minecraft.world.item.Item> DeferredItem<I> registerItem(String s,java.util.function.Function<net.minecraft.world.item.Item.Properties,? extends I> f,java.util.function.UnaryOperator<net.minecraft.world.item.Item.Properties> p){return null;}",
"net/neoforged/bus/api/IEventBus":"<T extends Event> void addListener(java.util.function.Consumer<T> c); <T extends Event> void addListener(EventPriority p, java.util.function.Consumer<T> c);",
"net/neoforged/neoforge/common/damagesource/IReductionFunction":"float modify(DamageContainer c,float r);",
"net/minecraft/world/damagesource/DamageTypes":"",
})
R="net.minecraft.resources.ResourceKey"
def st(t,*n): return " ".join(f"public static final {t} {x}=null;" for x in n)
H="net.minecraft.core.Holder"
EXTRA["net/minecraft/world/damagesource/DamageTypes"]=st(R+"<net.minecraft.world.damagesource.DamageType>","LAVA","ON_FIRE","HOT_FLOOR","PLAYER_ATTACK","MOB_ATTACK","MOB_ATTACK_NO_AGGRO","FALL")
def regs(cl,typ):
    n=list(cls[cl]["f"]); EXTRA[cl]=st(typ,*n)
regs("net/minecraft/world/effect/MobEffects",H+"<net.minecraft.world.effect.MobEffect>"); regs("net/minecraft/world/entity/ai/attributes/Attributes",H+"<net.minecraft.world.entity.ai.attributes.Attribute>")
K=lambda t:f"{R}<net.minecraft.core.Registry<{t}>>"
EXTRA["net/minecraft/core/registries/Registries"]=" ".join(f"public static final {K(t)} {n}=null;" for n,t in dict(DAMAGE_TYPE="net.minecraft.world.damagesource.DamageType",ITEM="net.minecraft.world.item.Item",ENTITY_TYPE="net.minecraft.world.entity.EntityType<?>",ENCHANTMENT="net.minecraft.world.item.enchantment.Enchantment",MOB_EFFECT="net.minecraft.world.effect.MobEffect",ATTRIBUTE="net.minecraft.world.entity.ai.attributes.Attribute").items())
B="net.minecraft.core.DefaultedRegistry"
EXTRA["net/minecraft/core/registries/BuiltInRegistries"]=f"public static final {B}<net.minecraft.world.item.Item> ITEM=null; public static final {B}<net.minecraft.world.entity.EntityType<?>> ENTITY_TYPE=null;"
IFACE|={"net/neoforged/neoforge/common/damagesource/IReductionFunction"}
ENUM.update({"net/minecraft/world/entity/EquipmentSlot":["MAINHAND","OFFHAND","FEET","LEGS","CHEST","HEAD","BODY","SADDLE"],"net/minecraft/world/item/equipment/ArmorType":["HELMET","CHESTPLATE","LEGGINGS","BOOTS","BODY"],"net/neoforged/bus/api/EventPriority":["HIGHEST","HIGH","NORMAL","LOW","LOWEST"],
"net/minecraft/world/effect/MobEffectCategory":["BENEFICIAL","HARMFUL","NEUTRAL"],"net/minecraft/world/entity/ai/attributes/AttributeModifier$Operation":["ADD_VALUE","ADD_MULTIPLIED_BASE","ADD_MULTIPLIED_TOTAL"],"net/minecraft/world/InteractionHand":["MAIN_HAND","OFF_HAND"],"net/minecraft/ChatFormatting":["BLACK","DARK_BLUE","DARK_GREEN","DARK_AQUA","DARK_RED","DARK_PURPLE","GOLD","GRAY","DARK_GRAY","BLUE","GREEN","AQUA","RED","LIGHT_PURPLE","YELLOW","WHITE","OBFUSCATED","BOLD","STRIKETHROUGH","UNDERLINE","ITALIC","RESET"]})
for x in list(cls):
    if x.startswith("net/neoforged/neoforge/event/"): SUP.setdefault(x,["net/neoforged/bus/api/Event"])
SUP.setdefault("net/neoforged/neoforge/event/entity/living/LivingDamageEvent$Pre",["net/neoforged/bus/api/Event"])
SUP["net/neoforged/bus/api/Event"]=[]
for x in ("net/minecraft/world/item/component/TooltipDisplay","net/minecraft/world/item/TooltipFlag","net/minecraft/world/item/Item$TooltipContext"): allnames.add(x)

IFACE.add("net/minecraft/core/RegistryAccess$Frozen")
for x in ("net/minecraft/world/entity/monster/Enemy","net/minecraft/world/entity/NeutralMob","net/minecraft/world/entity/ai/attributes/Attribute","net/neoforged/bus/api/EventPriority","net/minecraft/world/damagesource/DamageType","net/minecraft/world/effect/MobEffect","net/minecraft/world/item/enchantment/Enchantment"): allnames.add(x)

A="net.minecraft.world.entity.ai.attributes."
C="net.minecraft.core.component.DataComponentType"
ADD={
"net/minecraft/world/entity/LivingEntity":f"public double getAttributeValue({H}<{A}Attribute> h){{return 0;}}",
"net/minecraft/world/entity/Entity":"public void setOnGround(boolean b){}",
"net/minecraft/world/effect/MobEffect":f"public MobEffect addAttributeModifier({H}<{A}Attribute> h, net.minecraft.resources.Identifier i,double d,{A}AttributeModifier.Operation o){{return null;}} ",
"net/minecraft/world/item/Item":"public void appendHoverText(ItemStack s,TooltipContext c,net.minecraft.world.item.component.TooltipDisplay d,java.util.function.Consumer<net.minecraft.network.chat.Component> t,TooltipFlag f){} public net.minecraft.world.InteractionResult use(net.minecraft.world.level.Level l,net.minecraft.world.entity.player.Player p,net.minecraft.world.InteractionHand h){return null;}",
"net/neoforged/neoforge/event/entity/living/LivingIncomingDamageEvent":"public boolean isCanceled(){return false;}",
"net/neoforged/neoforge/event/tick/PlayerTickEvent$Pre":"public net.minecraft.world.entity.player.Player getEntity(){return null;}",
"net/minecraft/world/entity/projectile/throwableitemprojectile/ThrowableItemProjectile":"protected net.minecraft.world.item.Item getDefaultItem(){return null;}",
}
allnames.add("net/neoforged/neoforge/event/tick/PlayerTickEvent$Pre"); SUP["net/neoforged/neoforge/event/tick/PlayerTickEvent$Pre"]=["net/neoforged/bus/api/Event"]
SUP["net/minecraft/world/item/Item"]=["net/minecraft/world/level/ItemLike"]; IFACE.add("net/minecraft/world/level/ItemLike")
for k in ("Fail","Success","Consume","Pass"): SUP["net/minecraft/world/InteractionResult$"+k]=["net/minecraft/world/InteractionResult"]
IFACE.add("net/minecraft/world/InteractionResult")
EXTRA["net/minecraft/world/effect/MobEffectInstance"]=f"public MobEffectInstance({H}<MobEffect> h,int a,int b){{}} public MobEffectInstance({H}<MobEffect> h,int a,int b,boolean c,boolean d,boolean e){{}} public {H}<MobEffect> getEffect(){{return null;}} public int getAmplifier(){{return 0;}} public int getDuration(){{return 0;}}"
GEN["net/minecraft/core/component/DataComponentType"]="<T>"
IE="net.minecraft.world.item.enchantment.ItemEnchantments"
regs("net/minecraft/core/component/DataComponents",C)
EXTRA["net/minecraft/core/component/DataComponents"]=EXTRA["net/minecraft/core/component/DataComponents"].replace(C+" ENCHANTMENTS",f"{C}<{IE}> ENCHANTMENTS").replace(C+" STORED_ENCHANTMENTS",f"{C}<{IE}> STORED_ENCHANTMENTS")
ADD["net/minecraft/world/item/ItemStack"]=f"public <T> T get({C}<? extends T> t){{return null;}} public <T> T set({C}<T> t,T v){{return null;}}"
for k in [k for k in cls["net/minecraft/world/item/ItemStack"]["m"] if k[0] in("get","set")]: del cls["net/minecraft/world/item/ItemStack"]["m"][k]
ADD["net/minecraft/world/item/enchantment/ItemEnchantments"]=f"public java.util.Set<it.unimi.dsi.fastutil.objects.Object2IntMap.Entry<{H}<Enchantment>>> entrySet(){{return null;}}"
cls["net/minecraft/world/item/enchantment/ItemEnchantments"]["m"]={k:v for k,v in cls["net/minecraft/world/item/enchantment/ItemEnchantments"]["m"].items() if k[0]!="entrySet"}
for c in ("net/minecraft/world/level/Level","net/minecraft/server/level/ServerLevel","net/minecraft/world/level/LevelAccessor","net/minecraft/world/level/ServerLevelAccessor","net/minecraft/world/level/WorldGenLevel"):
    ms=cls[c]["m"]; b=[k for k in ms if k[0]=="getEntitiesOfClass"]
    for k in b: del ms[k]
    if c.endswith("/Level"): ADD[c]="public <T extends net.minecraft.world.entity.Entity> java.util.List<T> getEntitiesOfClass(Class<T> k,net.minecraft.world.phys.AABB a,java.util.function.Predicate<? super T> p){return null;} public <T extends net.minecraft.world.entity.Entity> java.util.List<T> getEntitiesOfClass(Class<T> k,net.minecraft.world.phys.AABB a){return null;}"
def kill(o,*ns):
    for k in [k for k in cls[o]["m"] if k[0] in ns]: del cls[o]["m"][k]
def addm(o,s): ADD[o]=ADD.get(o,"")+" "+s
for o in list(cls):
    if o.startswith("net/minecraft/world/entity/") or o.endswith("ServerPlayer"): kill(o,"getActiveEffects")
    if o.endswith(("Level","LevelAccessor")): kill(o,"getEntities")
    if "projectile" in o: kill(o,"onHit","onHitEntity","onHitBlock","getDefaultGravity")
addm("net/minecraft/world/entity/LivingEntity","public java.util.Collection<net.minecraft.world.effect.MobEffectInstance> getActiveEffects(){return null;} public final net.minecraft.world.entity.WalkAnimationState walkAnimation=null;")
allnames.add("net/minecraft/world/entity/WalkAnimationState"); allnames.add("net/minecraft/world/entity/EntityReference")
EV="net.minecraft.world.entity.Entity"
addm("net/minecraft/world/level/Level",f"public java.util.List<{EV}> getEntities({EV} e,net.minecraft.world.phys.AABB a,java.util.function.Predicate<? super {EV}> p){{return null;}}")
PR="net/minecraft/world/entity/projectile/Projectile"
addm(PR,"protected void onHit(net.minecraft.world.phys.HitResult h){} protected void onHitEntity(net.minecraft.world.phys.EntityHitResult h){} protected void onHitBlock(net.minecraft.world.phys.BlockHitResult h){} protected double getDefaultGravity(){return 0;}")
for f in ("tickCount",):
    cls["net/minecraft/world/entity/Entity"]["f"].pop(f,None); addm("net/minecraft/world/entity/Entity","public int tickCount;")
for m in ("setNoGravity","setInvulnerable","setSilent"): kill("net/minecraft/world/entity/Entity",m); addm("net/minecraft/world/entity/Entity",f"public void {m}(boolean b){{}}")
kill("net/minecraft/world/entity/Mob","setNoAi"); addm("net/minecraft/world/entity/Mob","public void setNoAi(boolean b){}")
for x in ("Position",): IFACE.add("net/minecraft/core/Position"); SUP["net/minecraft/world/phys/Vec3"]=["net/minecraft/core/Position"]
kill("net/minecraft/world/phys/AABB","clip"); addm("net/minecraft/world/phys/AABB","public java.util.Optional<Vec3> clip(Vec3 a,Vec3 b){return null;}")
kill("net/minecraft/world/item/ItemStack","getOrDefault"); addm("net/minecraft/world/item/ItemStack",f"public <T> T getOrDefault({C}<? extends T> t,T v){{return null;}}")
EXTRA["net/minecraft/core/component/DataComponents"]=EXTRA["net/minecraft/core/component/DataComponents"].replace(C+" CUSTOM_DATA",f"{C}<net.minecraft.world.item.component.CustomData> CUSTOM_DATA")
GEN["net/minecraft/world/entity/EntityType"]="<T extends net.minecraft.world.entity.Entity>"
kill("net/minecraft/world/entity/EntityType","create"); addm("net/minecraft/world/entity/EntityType","public T create(net.minecraft.world.level.Level l,net.minecraft.world.entity.EntitySpawnReason r){return null;}")
c=cls["net/minecraft/world/entity/EntityType"]["f"]; c.pop("LIGHTNING_BOLT"); addm("net/minecraft/world/entity/EntityType","public static final EntityType<LightningBolt> LIGHTNING_BOLT=null;")
addm("net/minecraft/world/item/BowItem","public static float getPowerForTime(int i){return 0;} public int getUseDuration(ItemStack s,net.minecraft.world.entity.LivingEntity e){return 0;} public boolean releaseUsing(ItemStack s,net.minecraft.world.level.Level l,net.minecraft.world.entity.LivingEntity e,int t){return false;}")
kill("net/minecraft/world/item/BowItem","releaseUsing")
kill("net/minecraft/world/entity/Mob","removeWhenFarAway","shouldBeSaved"); addm("net/minecraft/world/entity/Mob","public boolean removeWhenFarAway(double d){return false;}")
addm("net/minecraft/world/entity/Entity","public boolean isPushable(){return false;} public boolean isPickable(){return false;} public boolean shouldBeSaved(){return false;}")
kill("net/minecraft/world/entity/Entity","isPushable","isPickable","shouldBeSaved")
kill("net/neoforged/neoforge/registries/DeferredItem","get")
