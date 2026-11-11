# 빌드 안내 (다른 개발자/AI에게 넘길 때)

## 환경
- Minecraft **1.21.11**, NeoForge **21.11.48** (ModDevGradle MDK 기반), **JDK 21**
- 빌드: `./gradlew build` → `build/libs/animalfolklore-1.0.0.jar`
- 모드 ID: `animalfolklore`, 패키지: `com.example.animalfolklore` (배포 전 변경 예정)

## 꼭 알아야 할 점
- **이 소스는 아직 한 번도 컴파일된 적이 없습니다.** 작성 환경에서 Maven/Gradle 서버 접속이 막혀 있었기 때문입니다.
  자바 문법 검사는 모두 통과했고, 사용한 API는 1.21.11 Mojang 매핑(mappings.dev)과 NeoForge 1.21.11 소스로 하나씩 대조했습니다.
- 컴파일 오류가 나면 **설계는 그대로 두고 API 이름·시그니처만 맞춰 고쳐 주세요.**
  (예: 메서드 이름 변경, 접근 제한자, 생성자 인자 등)
- `src/main/resources/data/animalfolklore/structure/hanok_village/village.nbt`는 스크립트로 생성한 구조물 템플릿입니다(DataVersion 4671).

## 1.21.11에서 특히 확인할 API (오류가 난다면 이쪽일 가능성이 큼)
- `net.minecraft.resources.Identifier` (구 ResourceLocation)
- 엔티티 저장: `addAdditionalSaveData(ValueOutput)` / `readAdditionalSaveData(ValueInput)`, `getBooleanOr`, `getIntOr`, `getFloatOr`, `getInt(String)` → Optional
- 렌더링: `MobRenderer<T, S extends LivingEntityRenderState, M>`, `createRenderState`, `extractRenderState`, `getTextureLocation(S)`
- 모델: `EntityModel<S>`, `setupAnim(S)`, `ModelPart`의 `x/y/z`, `xScale/yScale/zScale`
- `Mob.isImmobile()`, `hurtServer(ServerLevel, DamageSource, float)`, `doHurtTarget(ServerLevel, Entity)`
- 주민 유형: `net.minecraft.world.entity.npc.villager.VillagerType` (공개 기본 생성자), `Registries.VILLAGER_TYPE`
- 바이옴→주민 유형: NeoForge 데이터 맵 `data/neoforge/data_maps/worldgen/biome/villager_types.json`
- `SpawnEggItem(Item.Properties)` + `Item.Properties#spawnEgg(EntityType)`
- `WallClimberNavigation`, `NearestAttackableTargetGoal(..., TargetingConditions.Selector)`

## 내용 요약
- 몹: 추파카브라(적대), 해태(중립·석상/각성·돌진·뿔 꿰기·할퀴기·4칸 도약)
- 구조물: 한옥 마을(숲·꽃 숲·자작나무 숲·해바라기 평원)
- 블록: 기와/초가 (블록·계단·반 블록), 아이템: 짚, 추파카브라 송곳니
- 주민 유형: 한옥(한복)
- 연동: Scrapfire(총기 모드)가 `animalfolklore:chupacabra_fang`을 송곳니 단검·목걸이 재료로 사용

자세한 기능은 README.md를 보세요.
