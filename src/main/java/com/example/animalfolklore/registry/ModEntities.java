package com.example.animalfolklore.registry;

import com.example.animalfolklore.AnimalFolklore;
import com.example.animalfolklore.entity.ChupacabraEntity;
import com.example.animalfolklore.entity.HaetaeEntity;
import com.example.animalfolklore.entity.JiangshiEntity;
import com.example.animalfolklore.entity.PhoenixEntity;
import com.example.animalfolklore.entity.RedcapEntity;
import com.example.animalfolklore.entity.DokkaebiFireEntity;
import com.example.animalfolklore.entity.EodukshiniEntity;
import com.example.animalfolklore.entity.JackalopeEntity;
import com.example.animalfolklore.entity.FireRatEntity;
import com.example.animalfolklore.entity.BlackTortoiseEntity;
import com.example.animalfolklore.entity.WhiteTigerEntity;
import com.example.animalfolklore.entity.AzureDragonEntity;
import com.example.animalfolklore.entity.JangsanbeomEntity;
import com.example.animalfolklore.entity.DraugrEntity;
import com.example.animalfolklore.entity.RaijuEntity;
import com.example.animalfolklore.entity.HarpyEntity;
import com.example.animalfolklore.entity.PoludnitsaEntity;
import com.example.animalfolklore.entity.WaterGhostEntity;
import com.example.animalfolklore.entity.SalamanderEntity;
import com.example.animalfolklore.entity.KappaEntity;
import com.example.animalfolklore.entity.BulgasariEntity;
import com.example.animalfolklore.entity.VermilionBirdEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** 모든 몹의 엔티티 타입, 능력치, 자연 스폰 규칙. */
public final class ModEntities {
    public static final DeferredRegister.Entities ENTITY_TYPES = DeferredRegister.createEntities(AnimalFolklore.MODID);

    // ---- 적대 ----

    /** 추파카브라: 작고 빠른 흡혈 짐승. 히트박스 0.7 x 1.4 블록. */
    public static final DeferredHolder<EntityType<?>, EntityType<ChupacabraEntity>> CHUPACABRA =
            ENTITY_TYPES.registerEntityType("chupacabra", ChupacabraEntity::new, MobCategory.MONSTER,
                    builder -> builder.sized(0.7f, 1.4f).eyeHeight(1.2f).clientTrackingRange(8));

    /** 강시: 콩콩 뛰는 청나라 관복 차림의 시체. 히트박스 0.6 x 1.95 (관모 포함). */
    public static final DeferredHolder<EntityType<?>, EntityType<JiangshiEntity>> JIANGSHI =
            ENTITY_TYPES.registerEntityType("jiangshi", JiangshiEntity::new, MobCategory.MONSTER,
                    builder -> builder.sized(0.6f, 1.95f).eyeHeight(1.6f).clientTrackingRange(8));

    /** 레드캡: 핏빛 모자를 쓴 작은 노인 요괴. 히트박스 0.5 x 1.15 블록. */
    public static final DeferredHolder<EntityType<?>, EntityType<RedcapEntity>> REDCAP =
            ENTITY_TYPES.registerEntityType("redcap", RedcapEntity::new, MobCategory.MONSTER,
                    builder -> builder.sized(0.5f, 1.15f).eyeHeight(0.95f).clientTrackingRange(8));

    /** 도깨비불: 떠다니는 푸른 불덩이. 0.5 x 0.5 블록. */
    public static final DeferredHolder<EntityType<?>, EntityType<DokkaebiFireEntity>> DOKKAEBI_FIRE =
            ENTITY_TYPES.registerEntityType("dokkaebi_fire", DokkaebiFireEntity::new, MobCategory.MONSTER,
                    builder -> builder.sized(0.5f, 0.5f).eyeHeight(0.25f).fireImmune().clientTrackingRange(8));

    /** 갓파: 강가의 작은 물요괴. 0.6 x 1.2 블록. */
    public static final DeferredHolder<EntityType<?>, EntityType<KappaEntity>> KAPPA =
            ENTITY_TYPES.registerEntityType("kappa", KappaEntity::new, MobCategory.MONSTER,
                    builder -> builder.sized(0.6f, 1.2f).eyeHeight(1.0f).clientTrackingRange(8));

    /** 어둑시니: 그림자 요괴. 0.6 x 1.9 블록(크기 1 기준, SCALE 속성으로 0.5~3배). */
    public static final DeferredHolder<EntityType<?>, EntityType<EodukshiniEntity>> EODUKSHINI =
            ENTITY_TYPES.registerEntityType("eodukshini", EodukshiniEntity::new, MobCategory.MONSTER,
                    builder -> builder.sized(0.6f, 1.9f).eyeHeight(1.7f).clientTrackingRange(10));

    /** 잭알로프: 뿔 달린 산토끼. 0.5 x 0.6 블록. */
    public static final DeferredHolder<EntityType<?>, EntityType<JackalopeEntity>> JACKALOPE =
            ENTITY_TYPES.registerEntityType("jackalope", JackalopeEntity::new, MobCategory.MONSTER,
                    builder -> builder.sized(0.5f, 0.6f).eyeHeight(0.45f).clientTrackingRange(8));

    /** 살라만더: 불 속에 사는 도마뱀. 0.8 x 0.5 블록. */
    public static final DeferredHolder<EntityType<?>, EntityType<SalamanderEntity>> SALAMANDER =
            ENTITY_TYPES.registerEntityType("salamander", SalamanderEntity::new, MobCategory.MONSTER,
                    builder -> builder.sized(0.8f, 0.5f).eyeHeight(0.35f).fireImmune().clientTrackingRange(8));

    /** 장산범: 사람 소리를 흉내 내는 긴 흰 털의 산 괴물. 1.0 x 1.5 블록. */
    public static final DeferredHolder<EntityType<?>, EntityType<JangsanbeomEntity>> JANGSANBEOM =
            ENTITY_TYPES.registerEntityType("jangsanbeom", JangsanbeomEntity::new, MobCategory.MONSTER,
                    builder -> builder.sized(1.0f, 1.5f).eyeHeight(1.1f).clientTrackingRange(10));

    /** 드라우그: 현무 쪽 상급 엘리트 (렌더러 1.25배, 분노하면 1.2배 더). */
    public static final DeferredHolder<EntityType<?>, EntityType<DraugrEntity>> DRAUGR =
            ENTITY_TYPES.registerEntityType("draugr", DraugrEntity::new, MobCategory.MONSTER,
                    builder -> builder.sized(1.1f, 2.5f).eyeHeight(2.15f).clientTrackingRange(10));
    /** 물귀신: 현무 쪽 상급 엘리트 (물속에서 생긴다). */
    public static final DeferredHolder<EntityType<?>, EntityType<WaterGhostEntity>> WATER_GHOST =
            ENTITY_TYPES.registerEntityType("water_ghost", WaterGhostEntity::new, MobCategory.MONSTER,
                    builder -> builder.sized(0.6f, 1.95f).eyeHeight(1.7f).clientTrackingRange(10));
    /** 라이주: 청룡 쪽 상급 엘리트 (족제비 모습, 늑대로 진화하면 커진다). */
    public static final DeferredHolder<EntityType<?>, EntityType<RaijuEntity>> RAIJU =
            ENTITY_TYPES.registerEntityType("raiju", RaijuEntity::new, MobCategory.MONSTER,
                    builder -> builder.sized(0.6f, 0.5f).eyeHeight(0.4f).clientTrackingRange(10));
    /** 하피: 청룡 쪽 상급 엘리트 (늘 날아다닌다). */
    public static final DeferredHolder<EntityType<?>, EntityType<HarpyEntity>> HARPY =
            ENTITY_TYPES.registerEntityType("harpy", HarpyEntity::new, MobCategory.MONSTER,
                    builder -> builder.sized(0.9f, 1.8f).eyeHeight(1.55f).clientTrackingRange(10));
    /** 폴루드니차: 정오의 밭에 나타나는 약한 몹 (PoludnitsaEntity.onPlayerTick이 불러낸다). */
    public static final DeferredHolder<EntityType<?>, EntityType<PoludnitsaEntity>> POLUDNITSA =
            ENTITY_TYPES.registerEntityType("poludnitsa", PoludnitsaEntity::new, MobCategory.MONSTER,
                    builder -> builder.sized(0.6f, 1.95f).eyeHeight(1.7f).clientTrackingRange(8));

    // ---- 중립 ----

    /** 화서(불쥐): 털로 화완포를 짜는 불의 쥐 (중립). 0.5 x 0.4 블록. */
    public static final DeferredHolder<EntityType<?>, EntityType<FireRatEntity>> FIRE_RAT =
            ENTITY_TYPES.registerEntityType("fire_rat", FireRatEntity::new, MobCategory.MONSTER,
                    builder -> builder.sized(0.5f, 0.4f).eyeHeight(0.3f).fireImmune().clientTrackingRange(8));

    /** 해태: 한옥 마을 대문을 지키는 수호수. 자연 스폰 없이 한옥 마을 구조물에만 석상으로 배치된다. */
    public static final DeferredHolder<EntityType<?>, EntityType<HaetaeEntity>> HAETAE =
            ENTITY_TYPES.registerEntityType("haetae", HaetaeEntity::new, MobCategory.MISC,
                    builder -> builder.sized(1.2f, 1.6f).eyeHeight(1.35f).passengerAttachments(1.3f).fireImmune().clientTrackingRange(10));

    /** 불가사리: 쇠를 먹고 자라는 괴물 (중립). 1.2 x 1.4 블록 (크기 1 기준, 먹을수록 최대 2배). */
    public static final DeferredHolder<EntityType<?>, EntityType<BulgasariEntity>> BULGASARI =
            ENTITY_TYPES.registerEntityType("bulgasari", BulgasariEntity::new, MobCategory.MONSTER,
                    builder -> builder.sized(1.2f, 1.4f).eyeHeight(1.1f).clientTrackingRange(10));

    // ---- 사방신 (거대 보스) ----

    /** 주작: 남쪽·불의 신수. 몸통 히트박스 4 x 3, 날개 폭 약 26블록(모델을 8배로 키워 그린다). */
    public static final DeferredHolder<EntityType<?>, EntityType<VermilionBirdEntity>> VERMILION_BIRD =
            ENTITY_TYPES.registerEntityType("vermilion_bird", VermilionBirdEntity::new, MobCategory.MONSTER,
                    builder -> builder.sized(4.0f * com.example.animalfolklore.entity.BossScale.VERMILION, 3.0f * com.example.animalfolklore.entity.BossScale.VERMILION).eyeHeight(2.2f * com.example.animalfolklore.entity.BossScale.VERMILION).fireImmune().clientTrackingRange(16).updateInterval(1));

    /** 청룡: 동쪽·하늘·날씨의 신수. 본체 히트박스 3 x 3 (몸은 부위 히트박스), 몸길이 약 37블록. */
    public static final DeferredHolder<EntityType<?>, EntityType<AzureDragonEntity>> AZURE_DRAGON =
            ENTITY_TYPES.registerEntityType("azure_dragon", AzureDragonEntity::new, MobCategory.MONSTER,
                    builder -> builder.sized(3.0f * com.example.animalfolklore.entity.BossScale.AZURE, 3.0f * com.example.animalfolklore.entity.BossScale.AZURE).eyeHeight(2.0f * com.example.animalfolklore.entity.BossScale.AZURE).fireImmune().clientTrackingRange(20).updateInterval(1));

    /** 백호: 서쪽·쇠의 신수. 히트박스 4.5 x 7, 몸길이 약 20블록 (모델을 6배로 키워 그린다). */
    public static final DeferredHolder<EntityType<?>, EntityType<WhiteTigerEntity>> WHITE_TIGER =
            ENTITY_TYPES.registerEntityType("white_tiger", WhiteTigerEntity::new, MobCategory.MONSTER,
                    builder -> builder.sized(4.5f * com.example.animalfolklore.entity.BossScale.TIGER, 7.0f * com.example.animalfolklore.entity.BossScale.TIGER).eyeHeight(6.0f * com.example.animalfolklore.entity.BossScale.TIGER).clientTrackingRange(16).updateInterval(1));

    /** 현무: 북쪽·물의 신수. 히트박스 9 x 7, 몸길이 약 20블록 (모델을 10배로 키워 그린다). */
    public static final DeferredHolder<EntityType<?>, EntityType<BlackTortoiseEntity>> BLACK_TORTOISE =
            ENTITY_TYPES.registerEntityType("black_tortoise", BlackTortoiseEntity::new, MobCategory.MONSTER,
                    builder -> builder.sized(9.0f * com.example.animalfolklore.entity.BossScale.TORTOISE, 7.0f * com.example.animalfolklore.entity.BossScale.TORTOISE).eyeHeight(3.0f * com.example.animalfolklore.entity.BossScale.TORTOISE).clientTrackingRange(16).updateInterval(1));

    // ---- 우호 ----

    /**
     * 불사조: 사바나 고원·악지에 드물게 사는 불새. 길들일 수 있다.
     * 아래 크기는 SCALE 1 기준이고, 실제로는 SCALE 속성으로 0.7배(앵무새 크기) → 각성 후 2배(탈것)가 된다.
     */
    public static final DeferredHolder<EntityType<?>, EntityType<PhoenixEntity>> PHOENIX =
            ENTITY_TYPES.registerEntityType("phoenix", PhoenixEntity::new, MobCategory.CREATURE,
                    builder -> builder.sized(0.7f, 0.9f).eyeHeight(0.75f).passengerAttachments(0.62f)
                            .fireImmune().clientTrackingRange(10));

    private ModEntities() {}

    public static void register(IEventBus modEventBus) {
        ENTITY_TYPES.register(modEventBus);
        modEventBus.addListener(ModEntities::registerAttributes);
        modEventBus.addListener(ModEntities::registerSpawnPlacements);
    }

    private static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(CHUPACABRA.get(), ChupacabraEntity.createAttributes().build());
        event.put(JIANGSHI.get(), JiangshiEntity.createAttributes().build());
        event.put(REDCAP.get(), RedcapEntity.createAttributes().build());
        event.put(DOKKAEBI_FIRE.get(), DokkaebiFireEntity.createAttributes().build());
        event.put(KAPPA.get(), KappaEntity.createAttributes().build());
        event.put(EODUKSHINI.get(), EodukshiniEntity.createAttributes().build());
        event.put(JACKALOPE.get(), JackalopeEntity.createAttributes().build());
        event.put(BULGASARI.get(), BulgasariEntity.createAttributes().build());
        event.put(FIRE_RAT.get(), FireRatEntity.createAttributes().build());
        event.put(SALAMANDER.get(), SalamanderEntity.createAttributes().build());
        event.put(VERMILION_BIRD.get(), VermilionBirdEntity.createAttributes().build());
        event.put(BLACK_TORTOISE.get(), BlackTortoiseEntity.createAttributes().build());
        event.put(WHITE_TIGER.get(), WhiteTigerEntity.createAttributes().build());
        event.put(AZURE_DRAGON.get(), AzureDragonEntity.createAttributes().build());
        event.put(JANGSANBEOM.get(), JangsanbeomEntity.createAttributes().build());
        event.put(DRAUGR.get(), DraugrEntity.createAttributes().build());
        event.put(WATER_GHOST.get(), WaterGhostEntity.createAttributes().build());
        event.put(RAIJU.get(), RaijuEntity.createAttributes().build());
        event.put(HARPY.get(), HarpyEntity.createAttributes().build());
        event.put(POLUDNITSA.get(), PoludnitsaEntity.createAttributes().build());
        event.put(HAETAE.get(), HaetaeEntity.createAttributes().build());
        event.put(PHOENIX.get(), PhoenixEntity.createAttributes().build());
    }

    /** pos 둘레(가로 r칸, 위아래 2칸)에 물이 있는지. */
    public static boolean nearWater(net.minecraft.world.level.LevelReader level, net.minecraft.core.BlockPos pos, int r) {
        for (net.minecraft.core.BlockPos p : net.minecraft.core.BlockPos.betweenClosed(pos.offset(-r, -2, -r), pos.offset(r, 1, r))) {
            if (level.getFluidState(p).is(net.minecraft.tags.FluidTags.WATER)) return true;
        }
        return false;
    }

    private static void registerSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        // 일반 몬스터와 같은 규칙: 땅 위, 충분히 어두운 곳(=밤 또는 동굴).
        // 어떤 바이옴에 나올지는 data/animalfolklore/neoforge/biome_modifier/ 의 JSON이 정한다.
        event.register(CHUPACABRA.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(JIANGSHI.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(REDCAP.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        // 도깨비불은 공중에 떠 있어도 땅 위 어두운 곳에서 생긴다
        event.register(DOKKAEBI_FIRE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        // 갓파: 물 없이는 못 산다 — 가로 4칸·위아래 2칸 안에 물이 있을 때만
        event.register(KAPPA.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> nearWater(level, pos, 4) && Monster.checkMonsterSpawnRules(type, level, reason, pos, random),
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(EODUKSHINI.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(JACKALOPE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        // 불가사리: 동굴 깊은 곳(높이 40 아래)의 어두운 곳에서만
        event.register(BULGASARI.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> pos.getY() < 40 && Monster.checkMonsterSpawnRules(type, level, reason, pos, random),
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        // 장산범: 산의 밤 (보통 몬스터 규칙: 어두울 때)
        event.register(JANGSANBEOM.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        // 드라우그: 눈 덮인 바닷가·얼어붙은 강가의 밤
        event.register(DRAUGR.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        // 라이주: 뇌우가 칠 때만
        event.register(RAIJU.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                RaijuEntity::checkSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        // 하피: 바람 부는 산의 밤 (땅에서 생겨 날아오른다)
        event.register(HARPY.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        // 물귀신: 물속, 어두울 때
        event.register(WATER_GHOST.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.OCEAN_FLOOR,
                WaterGhostEntity::checkSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        // 화서·살라만더: 네더와 화산 둥지, 밝기와 상관없이 (평화로움이 아닐 때)
        event.register(FIRE_RAT.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> level.getDifficulty() != net.minecraft.world.Difficulty.PEACEFUL
                        && Mob.checkMobSpawnRules(type, level, reason, pos, random),
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(SALAMANDER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> level.getDifficulty() != net.minecraft.world.Difficulty.PEACEFUL
                        && Mob.checkMobSpawnRules(type, level, reason, pos, random),
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        // 불사조: 낮밤 상관없이 땅 위 아무 데나 (희귀함은 바이옴 수정자의 가중치로 조절).
        event.register(PHOENIX.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Mob::checkMobSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }
}
