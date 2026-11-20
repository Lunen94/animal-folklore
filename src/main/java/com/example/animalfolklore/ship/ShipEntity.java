package com.example.animalfolklore.ship;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.IEntityWithComplexSpawn;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 움직이는 배 (CREATE 모드의 움직이는 장치처럼, 블록 묶음 하나가 엔티티로 떠 다닌다).
 * <ul>
 *   <li>블록은 배 기준 좌표(조립할 때 축 그대로)로 들고 있고, 엔티티 위치 = 기준 칸의 바닥 가운데, {@link #shipYaw()} 만큼 돌아 있다.</li>
 *   <li>조타륜 뒤 자리에 탄 사람이 앞/뒤(W/S)로 속도, 좌/우(A/D)로 방향을 바꾼다. 서버가 움직이고 손님은 보간해서 본다.</li>
 *   <li>갑판 위를 걸을 수 있다: {@link ShipCollision}이 블록마다 충돌 상자를 만든다 (돌아 있을 땐 블록을 감싸는 상자로 어림).</li>
 *   <li>배 위(안)에 있는 생물·아이템은 배와 함께 움직인다 (플레이어는 자기 화면에서, 나머지는 서버에서).</li>
 *   <li>배는 고정 설계 셋(돛단배·범선·거북선)뿐이고 {@link ShipCapsuleItem}으로 꺼낸다. 멈춘 배를 웅크리고 우클릭하면 다시 캡슐로 접힌다.</li>
 * </ul>
 */
public class ShipEntity extends Entity implements IEntityWithComplexSpawn {
    private static final EntityDataAccessor<Float> DATA_YAW = SynchedEntityData.defineId(ShipEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_SPEED = SynchedEntityData.defineId(ShipEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_SAIL = SynchedEntityData.defineId(ShipEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_CANNONS = SynchedEntityData.defineId(ShipEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<String> DATA_DESIGN = SynchedEntityData.defineId(ShipEntity.class, EntityDataSerializers.STRING);
    /** 선체 내구 (크라켄 등에게 부서진다). 돛단배 100, 범선 300, 거북선 500. */
    private static final EntityDataAccessor<Integer> DATA_HULL = SynchedEntityData.defineId(ShipEntity.class, EntityDataSerializers.INT);
    private int heldTicks;
    public static final int SAIL_STEPS = 4;
    private boolean lastForward, lastBackward, lastSprint, lastJump;
    private int fireCooldown;
    public static final float MAX_SPEED = 0.35f, MAX_BACK = 0.12f;

    /** 배 기준 좌표 → 블록. */
    final Map<BlockPos, BlockState> blocks = new HashMap<>();
    /** 배 기준 좌표 → 블록 엔티티 저장값 (내려놓을 때 되살린다). */
    final Map<BlockPos, CompoundTag> blockEntities = new HashMap<>();
    BlockPos helm = BlockPos.ZERO;
    /** 어느 설계 캡슐에서 나왔나 (접으면 이 캡슐로 돌아간다). */
    String design = "sailboat";
    /** 보관함 (돛단배 3줄, 거북선 4줄, 범선 6줄). 회수하면 캡슐에 담겨 다음에 꺼낼 때 그대로 있다. */
    final net.minecraft.world.SimpleContainer storage = new net.minecraft.world.SimpleContainer(54) {
        @Override
        public boolean stillValid(Player player) {
            return !ShipEntity.this.isRemoved() && player.distanceToSqr(ShipEntity.this) < (ShipEntity.this.radius + 8) * (ShipEntity.this.radius + 8);
        }
    };

    public int storageRows() {
        return switch (this.design) { case "galleon" -> 6; case "turtle_ship" -> 4; default -> 3; };
    }
    Direction helmFacing = Direction.NORTH;
    int minX, minY, minZ, maxX, maxY, maxZ;
    /** 세로줄마다 {x, z, 가장 낮은 y, 가장 높은 y}: 배가 차지하는 부피 (속이 빈 선창·선실 포함). */
    private final List<int[]> columns = new ArrayList<>();
    double radius = 1;
    private float yawVel;
    private final net.minecraft.world.entity.InterpolationHandler interpolation = new net.minecraft.world.entity.InterpolationHandler(this, 3);
    // 손님 쪽: 지난 틱의 자리 (배 위 사람을 함께 옮기는 데 쓴다)
    public Vec3 prevPos = Vec3.ZERO;
    public float prevYaw;

    public ShipEntity(EntityType<? extends ShipEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_YAW, 0.0f);
        builder.define(DATA_SPEED, 0.0f);
        builder.define(DATA_SAIL, 0);
        builder.define(DATA_CANNONS, 0);
        builder.define(DATA_DESIGN, "sailboat");
        builder.define(DATA_HULL, -1);
    }

    /** 배가 돈 각도 (도, 조립할 때 0). */
    public float shipYaw() {
        return this.entityData.get(DATA_YAW);
    }

    public float speed() {
        return this.entityData.get(DATA_SPEED);
    }

    /** 펼친 돛 (0 = 다 접음 … 4 = 다 폄). */
    public int sail() {
        return this.entityData.get(DATA_SAIL);
    }

    /** 단 대포 수. */
    public int cannons() {
        return this.entityData.get(DATA_CANNONS);
    }

    public String designName() {
        return this.entityData.get(DATA_DESIGN);
    }

    public static int maxHull(String design) {
        return switch (design) {
            case "galleon" -> 300;
            case "turtle_ship" -> 500;
            case "caleuche" -> 600;
            default -> 100;
        };
    }

    /** 배 크기 (가운데에서 가장 먼 블록까지). */
    public double radius() {
        return this.radius;
    }

    public int maxHull() {
        return maxHull(this.designName());
    }

    /** 남은 선체 내구 (처음엔 가득). */
    public int hull() {
        int h = this.entityData.get(DATA_HULL);
        return h < 0 ? this.maxHull() : h;
    }

    void setHull(int h) {
        this.entityData.set(DATA_HULL, Mth.clamp(h, 0, this.maxHull()));
    }

    /** 무언가(크라켄)가 배를 붙잡고 있다: 그동안 배가 움직이지 못한다. */
    public void hold(int ticks) {
        this.heldTicks = Math.max(this.heldTicks, ticks);
    }

    public boolean isHeld() {
        return this.heldTicks > 0;
    }

    /** 선체에 피해. 0이 되면 배가 부서진다: 탄 사람은 물에 빠지고, 보관함과 대포는 물 위에 흩어진다. */
    public void damageHull(ServerLevel level, int amount) {
        int h = this.hull() - amount;
        this.setHull(h);
        level.playSound(null, this.getX(), this.getY() + 2, this.getZ(), SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.NEUTRAL, 1.5f, 0.7f);
        level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK,
                net.minecraft.world.level.block.Blocks.OAK_PLANKS.defaultBlockState()), this.getX(), this.getY() + 2, this.getZ(), 30, this.radius * 0.4, 1, this.radius * 0.4, 0.1);
        if (h <= 0) this.breakApart(level);
    }

    public void breakApart(ServerLevel level) {
        this.ejectPassengers();
        for (int i = 0; i < this.storage.getContainerSize(); i++) {
            ItemStack stack = this.storage.getItem(i);
            if (!stack.isEmpty()) {
                net.minecraft.world.entity.item.ItemEntity item = new net.minecraft.world.entity.item.ItemEntity(level,
                        this.getX() + (this.random.nextDouble() - 0.5) * this.radius, this.getY() + 3, this.getZ() + (this.random.nextDouble() - 0.5) * this.radius, stack.copy());
                level.addFreshEntity(item);
            }
        }
        this.storage.clearContent();
        if (this.cannons() > 0) {
            level.addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(level, this.getX(), this.getY() + 3, this.getZ(),
                    new ItemStack(ShipRegistry.SHIP_CANNON_ITEM.get(), this.cannons())));
        }
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.NEUTRAL, 3.0f, 0.5f);
        level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK,
                net.minecraft.world.level.block.Blocks.OAK_PLANKS.defaultBlockState()), this.getX(), this.getY() + 2, this.getZ(), 300, this.radius * 0.5, 2, this.radius * 0.5, 0.2);
        for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, this.getBoundingBox().inflate(this.radius + 32))) {
            p.displayClientMessage(Component.translatable("message.animalfolklore.ship.broken").withStyle(ChatFormatting.RED), false);
        }
        this.discard();
    }

    public void setDesign(String design) {
        this.design = design;
        this.entityData.set(DATA_DESIGN, design);
    }

    public Map<BlockPos, BlockState> blocks() {
        return this.blocks;
    }

    void setBlocks(Map<BlockPos, BlockState> b, Map<BlockPos, CompoundTag> be, BlockPos helm, Direction facing) {
        this.blocks.clear();
        this.blocks.putAll(b);
        this.blockEntities.clear();
        this.blockEntities.putAll(be);
        this.helm = helm;
        this.helmFacing = facing;
        this.recomputeBounds();
    }

    private void recomputeBounds() {
        this.minX = this.minY = this.minZ = Integer.MAX_VALUE;
        this.maxX = this.maxY = this.maxZ = Integer.MIN_VALUE;
        double r = 1;
        for (BlockPos p : this.blocks.keySet()) {
            this.minX = Math.min(this.minX, p.getX()); this.maxX = Math.max(this.maxX, p.getX());
            this.minY = Math.min(this.minY, p.getY()); this.maxY = Math.max(this.maxY, p.getY());
            this.minZ = Math.min(this.minZ, p.getZ()); this.maxZ = Math.max(this.maxZ, p.getZ());
            r = Math.max(r, Math.hypot(Math.abs(p.getX()) + 1, Math.abs(p.getZ()) + 1));
        }
        if (this.blocks.isEmpty()) { this.minX = this.minY = this.minZ = this.maxX = this.maxY = this.maxZ = 0; }
        Map<Long, int[]> cols = new HashMap<>();
        for (BlockPos p : this.blocks.keySet()) {
            int[] c = cols.computeIfAbsent(((long) p.getX() << 32) ^ (p.getZ() & 0xffffffffL), k -> new int[]{p.getX(), p.getZ(), p.getY(), p.getY()});
            c[2] = Math.min(c[2], p.getY());
            c[3] = Math.max(c[3], p.getY());
        }
        this.columns.clear();
        this.columns.addAll(cols.values());
        this.radius = r;
        this.deck = null;
        this.setBoundingBox(this.makeBoundingBox(this.position()));
    }

    @Override
    protected AABB makeBoundingBox(Vec3 pos) {
        double r = this.radius;
        return new AABB(pos.x - r, pos.y + this.minY, pos.z - r, pos.x + r, pos.y + this.maxY + 1, pos.z + r);
    }

    // ------------------------------------------------------------------ 좌표 변환

    /** 배 기준(블록 좌표 공간, 기준 칸 바닥 가운데가 원점) → 세계. */
    public Vec3 toWorld(double lx, double ly, double lz) {
        return toWorld(this.position(), this.shipYaw(), lx, ly, lz);
    }

    public static Vec3 toWorld(Vec3 origin, float yawDeg, double lx, double ly, double lz) {
        double a = Math.toRadians(yawDeg), c = Math.cos(a), s = Math.sin(a);
        return new Vec3(origin.x + lx * c - lz * s, origin.y + ly, origin.z + lx * s + lz * c);
    }

    /** 세계 → 배 기준. */
    public Vec3 toLocal(Vec3 w) {
        return toLocal(this.position(), this.shipYaw(), w);
    }

    public static Vec3 toLocal(Vec3 origin, float yawDeg, Vec3 w) {
        double a = Math.toRadians(yawDeg), c = Math.cos(a), s = Math.sin(a);
        double dx = w.x - origin.x, dz = w.z - origin.z;
        return new Vec3(dx * c + dz * s, w.y - origin.y, -dx * s + dz * c);
    }

    /** 블록 좌표 (lx, ly, lz) 의 칸 가운데 = (lx + 0.5 - 0.5, ...) : 원점이 기준 칸 바닥 가운데이므로 칸 가운데 = (lx, ly + 0.5, lz). */
    public Vec3 cellCenter(BlockPos local) {
        return this.toWorld(local.getX(), local.getY() + 0.5, local.getZ());
    }

    /** 조타륜 뒤 자리 (배 기준). */
    public Vec3 seatLocal() {
        Direction back = this.helmFacing.getOpposite();
        return new Vec3(this.helm.getX() + back.getStepX() * 0.9, this.helm.getY(), this.helm.getZ() + back.getStepZ() * 0.9);
    }

    /** 앞쪽 방향 (세계, 수평 단위 벡터). */
    public Vec3 forward() {
        Vec3 o = this.toWorld(0, 0, 0);
        return this.toWorld(this.helmFacing.getStepX(), 0, this.helmFacing.getStepZ()).subtract(o);
    }

    // ------------------------------------------------------------------ 타기 · 내려놓기

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (this.level().isClientSide()) return InteractionResult.SUCCESS;
        if (player.getItemInHand(hand).is(ShipRegistry.SHIP_CANNON_ITEM.get())) {
            ShipCannons.mount((ServerLevel) this.level(), this, player, hand);
            return InteractionResult.SUCCESS;
        }
        // 판자(+10)·철 주괴(+25)를 들고 우클릭: 선체 고치기
        ItemStack held = player.getItemInHand(hand);
        int fix = held.is(net.minecraft.tags.ItemTags.PLANKS) ? 10 : held.is(net.minecraft.world.item.Items.IRON_INGOT) ? 25 : 0;
        if (fix > 0 && this.hull() < this.maxHull()) {
            this.setHull(this.hull() + fix);
            if (!player.getAbilities().instabuild) held.shrink(1);
            this.level().playSound(null, this.getX(), this.getY() + 2, this.getZ(), SoundEvents.ANVIL_USE, SoundSource.NEUTRAL, 0.6f, 1.4f);
            player.displayClientMessage(Component.translatable("message.animalfolklore.ship.repaired", this.hull(), this.maxHull()).withStyle(ChatFormatting.GREEN), true);
            return InteractionResult.SUCCESS;
        }
        // 우클릭: 보관함 (아래 단추로 조타륜 잡기 / 배 회수하기)
        if (player instanceof ServerPlayer sp) this.openStorage(sp);   // 보관함은 54칸이고 화면은 앞의 rows*9 칸만 쓴다
        return InteractionResult.SUCCESS;
    }

    /** 조타륜을 잡는다 (보관함 단추). */
    void takeHelm(Player player) {
        if (!this.getPassengers().isEmpty()) {
            player.displayClientMessage(Component.translatable("message.animalfolklore.ship.helm_taken").withStyle(ChatFormatting.YELLOW), true);
            return;
        }
        player.startRiding(this);
        player.displayClientMessage(Component.translatable("message.animalfolklore.ship.helm"), true);
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengers().isEmpty() && passenger instanceof Player;
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction move) {
        Vec3 seat = this.seatLocal();
        Vec3 w = this.toWorld(seat.x, seat.y, seat.z);
        move.accept(passenger, w.x, w.y, w.z);
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        Vec3 seat = this.seatLocal();
        return this.toWorld(seat.x, seat.y + 0.05, seat.z);
    }

    @Override
    public net.minecraft.world.entity.InterpolationHandler getInterpolation() {
        return this.interpolation;
    }

    @Override
    public boolean isPickable() {
        return !this.isRemoved();
    }

    @Override
    public boolean canBeCollidedWith(Entity other) {
        return false;   // 충돌은 블록마다 ShipCollision 이 맡는다
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double dist) {
        double r = Math.max(64.0, this.radius * 4.0) * getViewScale();
        return dist < r * r * 4;
    }

    // ------------------------------------------------------------------ 움직임

    @Override
    public void tick() {
        this.prevPos = this.position();
        this.prevYaw = this.shipYaw();
        super.tick();
        if (this.level() instanceof ServerLevel level) {
            this.serverMove(level);
        } else {
            this.getInterpolation().interpolate();
            ShipCarry.carryLocalPlayer(this);
        }
    }

    protected void serverMove(ServerLevel level) {
        if (this.fireCooldown > 0) this.fireCooldown--;
        if (this.heldTicks > 0) this.heldTicks--;
        if (this.getFirstPassenger() instanceof ServerPlayer pilot0 && this.tickCount % 600 == 0) {
            com.example.animalfolklore.kraken.KrakenEncounter.check(level, this);
            com.example.animalfolklore.caleuche.CaleucheEncounter.check(level, this, pilot0);
        }
        float speed = this.speed();
        float turn = 0;
        float target = 0;
        if (this.getFirstPassenger() instanceof ServerPlayer pilot) {
            Input in = pilot.getLastClientInput();
            // W/S 를 누를 때마다 돛 한 단 펴기/접기, 달리기 키(Ctrl)는 돛 전부 펴기/접기 (Small Ships 의 J/K/R)
            int sail = this.sail();
            if (in.forward() && !this.lastForward) sail = Math.min(SAIL_STEPS, sail + 1);
            if (in.backward() && !this.lastBackward && sail > 0) sail--;
            if (in.sprint() && !this.lastSprint) sail = sail > 0 ? 0 : SAIL_STEPS;
            if (sail != this.sail()) {
                this.entityData.set(DATA_SAIL, sail);
                level.playSound(null, this.getX(), this.getY() + 4, this.getZ(), SoundEvents.WOOL_PLACE, SoundSource.NEUTRAL, 1.2f, 0.7f + sail * 0.1f);
            }
            // 스페이스: 보는 쪽 뱃전 대포 발사
            if (in.jump() && !this.lastJump) ShipCannons.fire(level, this, pilot);
            this.lastForward = in.forward(); this.lastBackward = in.backward(); this.lastSprint = in.sprint(); this.lastJump = in.jump();
            ShipStats st = ShipStats.of(this.design);
            target = (float) (sail / (float) SAIL_STEPS * st.maxSpeed() * Wind.factor(level, this.forward(), st.windFloor()));
            // 돛을 다 접고 S 를 누르고 있으면 노를 저어 천천히 뒤로
            if (sail == 0 && in.backward()) target = -st.maxBack();
            if (in.left()) turn -= 1;
            if (in.right()) turn += 1;
            if (this.tickCount % 10 == 0) ShipCannons.hud(level, this, pilot);
        } else {
            this.lastForward = this.lastBackward = this.lastSprint = this.lastJump = false;
        }
        speed += Mth.clamp(target - speed, -0.006f, 0.004f);
        if (Math.abs(speed) < 0.001f) speed = 0;
        float agility = Mth.clamp(Math.abs(speed) / 0.12f, 0.25f, 1.0f);
        this.yawVel = this.yawVel * 0.8f + turn * 0.3f * agility * ShipStats.of(this.design).turnRate();
        if (Math.abs(this.yawVel) < 0.01f) this.yawVel = 0;
        this.applyMotion(level, speed, this.yawVel);
    }

    /** 이번 틱 속도·회전으로 배를 옮긴다 (뭍에 닿으면 멈춤, 붙잡혀 있으면 멈춤). 실제로 낸 속도를 돌려준다. */
    protected float applyMotion(ServerLevel level, float speed, float yawDelta) {
        this.yawVel = yawDelta;
        Vec3 fwd = this.forward();
        Vec3 next = this.position().add(fwd.x * speed, 0, fwd.z * speed);
        float nextYaw = this.shipYaw() + yawDelta;
        if ((speed != 0 || yawDelta != 0) && this.collidesWithWorld(level, next, nextYaw)) {
            // 뭍이나 다른 블록에 부딪힘: 멈춘다
            if (Math.abs(speed) > 0.12f) level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.WOOD_BREAK, SoundSource.NEUTRAL, 1.5f, 0.6f);
            speed = 0;
            this.yawVel = 0;
            next = this.position();
            nextYaw = this.shipYaw();
        }
        if (this.heldTicks > 0) {   // 붙잡혀 있다
            speed = 0;
            this.yawVel = 0;
            next = this.position();
            nextYaw = this.shipYaw();
        }
        this.moveShipTo(level, next, nextYaw, speed);
        return speed;
    }

    /** 배를 이 자리·방향으로 옮기고 배 위의 것들을 함께 옮긴다. */
    protected void moveShipTo(ServerLevel level, Vec3 next, float nextYaw, float speed) {
        this.entityData.set(DATA_SPEED, speed);
        if (TurtleShip.is(this)) TurtleShip.tick(level, this, speed);
        Vec3 before = this.position();
        float beforeYaw = this.shipYaw();
        if (!next.equals(before) || nextYaw != beforeYaw) {
            this.setPos(next);
            this.entityData.set(DATA_YAW, Mth.wrapDegrees(nextYaw));
            ShipCarry.carryOthers(level, this, before, beforeYaw);
            if (Math.abs(speed) > 0.08f && this.tickCount % 2 == 0) {
                Vec3 bow = this.toWorld(this.helmFacing.getStepX() * (this.radius - 1), 0, this.helmFacing.getStepZ() * (this.radius - 1));
                level.sendParticles(ParticleTypes.SPLASH, bow.x, this.getY() + this.minY + 0.5, bow.z, 6, 1.0, 0.1, 1.0, 0.1);
            }
        }
    }

    /** 배 반폭 (가운데에서 뱃전까지, 블록). */
    public double halfBeam() {
        return this.helmFacing.getAxis() == Direction.Axis.Z ? Math.max(Math.abs(this.minX), Math.abs(this.maxX)) + 0.5
                : Math.max(Math.abs(this.minZ), Math.abs(this.maxZ)) + 0.5;
    }

    private @org.jetbrains.annotations.Nullable List<BlockPos> deck;

    /** 설 수 있는 자리 (배 기준: 단단한 블록 위, 위로 두 칸이 빈 곳). */
    public List<BlockPos> deckSpots() {
        if (this.deck == null) {
            List<BlockPos> l = new ArrayList<>();
            for (Map.Entry<BlockPos, BlockState> e : this.blocks.entrySet()) {
                BlockPos p = e.getKey();
                if (e.getValue().isAir() || !e.getValue().isSolidRender()) continue;
                if (this.blocks.containsKey(p.above()) || this.blocks.containsKey(p.above(2)) || p.getY() > this.minY + 8) continue;
                l.add(p.above());
            }
            this.deck = l;
        }
        return this.deck;
    }

    /**
     * 이 자리·방향이면 배가 세계의 단단한 블록과 겹치는가 (물·공기·풀은 괜찮다).
     * 배 블록만이 아니라 세로줄마다 용골부터 꼭대기까지 전부 본다: 속이 빈 선창·선실 안으로 부두 같은 블록이 뚫고 들어오지 않게.
     */
    boolean collidesWithWorld(ServerLevel level, Vec3 origin, float yaw) {
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        double a = Math.toRadians(yaw), c = Math.cos(a), s = Math.sin(a);
        for (int[] col : this.columns) {
            double wx = origin.x + col[0] * c - col[1] * s, wz = origin.z + col[0] * s + col[1] * c;
            int bx = Mth.floor(wx), bz = Mth.floor(wz);
            for (int y = col[2]; y <= col[3]; y++) {
                m.set(bx, Mth.floor(origin.y + y + 0.5), bz);
                BlockState st = level.getBlockState(m);
                if (!st.isAir() && !st.canBeReplaced() && !st.getCollisionShape(level, m).isEmpty()) return true;
            }
        }
        return false;
    }

    // ------------------------------------------------------------------ 저장 · 전송

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        this.writeShip(out);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        this.readShip(in);
    }

    /** 배 모양 전체를 태그로 (캡슐에 담을 때). */
    public CompoundTag saveShip(net.minecraft.core.HolderLookup.Provider registries) {
        net.minecraft.world.level.storage.TagValueOutput out = net.minecraft.world.level.storage.TagValueOutput.createWithContext(
                net.minecraft.util.ProblemReporter.DISCARDING, registries);
        this.writeShip(out);
        return out.buildResult();
    }

    /** 태그에서 배 모양을 읽는다 (캡슐에서 꺼낼 때). */
    public void loadShip(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        this.readShip(net.minecraft.world.level.storage.TagValueInput.create(net.minecraft.util.ProblemReporter.DISCARDING, registries, tag));
    }

    int fireCooldownLeft() {
        return this.fireCooldown;
    }

    void startFireCooldown(int ticks) {
        this.fireCooldown = ticks;
    }

    public void setCannons(int n) {
        this.entityData.set(DATA_CANNONS, n);
    }

    /** 배를 탄 채 보관함 열기 (I 키). */
    public void openStorage(ServerPlayer sp) {
        int rows = this.storageRows();
        sp.openMenu(new net.minecraft.world.SimpleMenuProvider(
                (id, inv, p) -> new ShipMenu(id, inv, this.storage, rows, this),
                Component.translatable("item.animalfolklore." + this.design + "_capsule")), buf -> {
            buf.writeVarInt(rows);
            buf.writeVarInt(this.getId());
        });
    }

    public void setShipYaw(float yaw) {
        this.entityData.set(DATA_YAW, Mth.wrapDegrees(yaw));
        this.prevYaw = this.shipYaw();
    }

    private void writeShip(ValueOutput out) {
        out.putInt("Hull", this.hull());
        List<BlockState> palette = new ArrayList<>();
        Map<BlockState, Integer> index = new HashMap<>();
        int[] pos = new int[this.blocks.size()], st = new int[this.blocks.size()];
        int i = 0;
        for (Map.Entry<BlockPos, BlockState> e : this.blocks.entrySet()) {
            pos[i] = pack(e.getKey());
            st[i] = index.computeIfAbsent(e.getValue(), s -> { palette.add(s); return palette.size() - 1; });
            i++;
        }
        out.store("Palette", BlockState.CODEC.listOf(), palette);
        out.putIntArray("Pos", pos);
        out.putIntArray("State", st);
        List<CompoundTag> bes = new ArrayList<>();
        for (Map.Entry<BlockPos, CompoundTag> e : this.blockEntities.entrySet()) {
            CompoundTag t = e.getValue().copy();
            t.putInt("afLocal", pack(e.getKey()));
            bes.add(t);
        }
        out.store("BlockEntities", CompoundTag.CODEC.listOf(), bes);
        out.putInt("Helm", pack(this.helm));
        out.putInt("Facing", this.helmFacing.get3DDataValue());
        out.putFloat("ShipYaw", this.shipYaw());
        out.putString("Design", this.design);
        out.putInt("Sail", this.sail());
        out.putInt("Cannons", this.cannons());
        out.store("Storage", net.minecraft.world.item.ItemStack.OPTIONAL_CODEC.listOf(), this.storage.getItems());
    }

    private void readShip(ValueInput in) {
        this.entityData.set(DATA_HULL, in.getIntOr("Hull", -1));
        List<BlockState> palette = in.read("Palette", BlockState.CODEC.listOf()).orElse(List.of());
        int[] pos = in.getIntArray("Pos").orElse(new int[0]);
        int[] st = in.getIntArray("State").orElse(new int[0]);
        Map<BlockPos, BlockState> b = new HashMap<>();
        for (int i = 0; i < Math.min(pos.length, st.length); i++) {
            if (st[i] < palette.size()) b.put(unpack(pos[i]), palette.get(st[i]));
        }
        Map<BlockPos, CompoundTag> be = new HashMap<>();
        for (CompoundTag t : in.read("BlockEntities", CompoundTag.CODEC.listOf()).orElse(List.of())) {
            be.put(unpack(t.getIntOr("afLocal", 0)), t);
        }
        this.setBlocks(b, be, unpack(in.getIntOr("Helm", 0)), Direction.from3DDataValue(in.getIntOr("Facing", 2)));
        this.entityData.set(DATA_YAW, in.getFloatOr("ShipYaw", 0.0f));
        this.setDesign(in.getStringOr("Design", "sailboat"));
        this.entityData.set(DATA_SAIL, in.getIntOr("Sail", 0));
        this.entityData.set(DATA_CANNONS, in.getIntOr("Cannons", 0));
        List<net.minecraft.world.item.ItemStack> items = in.read("Storage", net.minecraft.world.item.ItemStack.OPTIONAL_CODEC.listOf()).orElse(List.of());
        for (int i = 0; i < this.storage.getContainerSize(); i++) this.storage.setItem(i, i < items.size() ? items.get(i) : net.minecraft.world.item.ItemStack.EMPTY);
    }

    @Override
    public void writeSpawnData(RegistryFriendlyByteBuf buf) {
        buf.writeVarInt(this.blocks.size());
        for (Map.Entry<BlockPos, BlockState> e : this.blocks.entrySet()) {
            buf.writeInt(pack(e.getKey()));
            buf.writeVarInt(Block.getId(e.getValue()));
        }
        buf.writeInt(pack(this.helm));
        buf.writeByte(this.helmFacing.get3DDataValue());
    }

    @Override
    public void readSpawnData(RegistryFriendlyByteBuf buf) {
        int n = buf.readVarInt();
        Map<BlockPos, BlockState> b = new HashMap<>();
        for (int i = 0; i < n; i++) {
            BlockPos p = unpack(buf.readInt());
            b.put(p, Block.stateById(buf.readVarInt()));
        }
        BlockPos h = unpack(buf.readInt());
        this.setBlocks(b, Map.of(), h, Direction.from3DDataValue(buf.readByte()));
        this.prevPos = this.position();
        this.prevYaw = this.shipYaw();
    }

    static int pack(BlockPos p) {
        return ((p.getX() + 512) & 1023) << 20 | ((p.getY() + 512) & 1023) << 10 | ((p.getZ() + 512) & 1023);
    }

    static BlockPos unpack(int v) {
        return new BlockPos(((v >> 20) & 1023) - 512, ((v >> 10) & 1023) - 512, (v & 1023) - 512);
    }
}
