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

## 다음에 할 일 (요청 받아 둔 것)
- **갑옷 + 겉날개 합치기**: 흉갑과 겉날개(불사조 날개 포함)를 조합해, 방어력과 활공을 한 칸에서 같이 쓰는 아이템.
  - 구현 메모: 아이템에 `DataComponents.GLIDER` + 가슴 칸 `Equippable`(겉날개 에셋) + 흉갑 방어 수치(`ATTRIBUTE_MODIFIERS`)를 함께 단다.
    재료 흉갑 등급(철·다이아·네더라이트)별로 따로 만들지, 스미싱 테이블에서 흉갑의 마법부여·내구도를 이어받을지 정해야 함.
    불사조 날개를 재료로 쓰면 불꽃 자취·화염 저항·날갯짓 가속도 이어받게 할 것 (RelicEvents가 PHOENIX_WINGS만 보고 있음 → 태그로 바꾸기).
- **사방신 갑옷 (네더라이트 상위, 4부위)**: 청룡·백호·주작·현무를 갑옷 네 부위에 하나씩. 각 신수(보스급)를 잡아 얻은 재료로 네더라이트 갑옷을 강화.
  - 안: 투구 = 현무(북·물, 거북 등딱지 투구 — 바닐라 거북 등딱지처럼), 흉갑 = 주작(남·불, 날개 → **겉날개·불사조 날개를 붙일 수 있는 부위**), 레깅스 = 청룡(동·나무, 비늘 몸통), 부츠 = 백호(서·쇠, 날랜 발).
  - 부위 효과 아이디어: 주작(흉갑) 화염 면역·불 피해 반사·불사조 날개와 합치면 활공, 현무(투구) 물속 호흡·넉백 저항·피해 감소, 청룡 재생·물/비에서 강화, 백호 이동 속도·점프·근접 강화.
  - 각 신수를 잡으면 "진기"(먹으면 최대 체력 +3칸): LifeBonus.Source.SPIRIT_* 에 아이템만 붙이면 된다 (28칸 → 40칸).
  - 세트 효과: 네 부위를 다 입으면 "사신의 가호" (사방에서 오는 공격 일부 막기 등).
  - 출현 바이옴 아이디어: 주작 = 악지/네더, 현무 = 깊은 바다/얼어붙은 바다, 청룡 = 정글/대나무 숲, 백호 = 눈 덮인 산봉우리.
  - 총기 모드가 강해진 뒤(후반 콘텐츠)에 넣을 것. 불사조(서양)와 주작(동양)은 다른 존재로 구분.
- **구미호 (적대)**: 밤에 간을 빼먹는 구미호는 중립이 아니라 적대로. 낮엔 여우, 밤엔 한복 여인으로 둔갑, 들키면 꼬리 9개 본모습 + 여우불. 드롭: 여우 구슬.
- **불로장생 영약 재료 추가 예정**: 지금은 산삼 + 천도복숭아 + 꿀병 + 황금 사과 + 불사조 깃털. 남은 칸(4칸)에 강한 몹 재료를 더 넣을 것.
- **주작 다음 단계**: 주작의 깃으로 네더라이트 흉갑 강화 → 주작 흉갑 (화염 면역·불 피해 반사), 불사조 날개와 합치면 활공. 그다음 현무(투구)·청룡(레깅스)·백호(부츠).
- **방한 장비 (다음 차례)**: 현무 2단계의 혹한을 막는 장신구 두 부위. 빅풋(눈 덮인 타이가·숲의 중립 거인, 바위 던지기) → 털모자(머리 칸),
  웬디고(눈 오는 밤의 적대 괴물, 사슴 두개골, 허기·냉기) → 얼음심장 허리띠(허리 칸). 한 부위면 혹한 절반, 두 부위면 완전 차단.
  `ElementWard.cold()`가 지금은 0을 돌려준다 — 두 아이템이 생기면 여기서 센다. curios 엔티티 칸에 head·belt 추가.
- **현무 다음 단계**: 현무의 등딱지 조각으로 네더라이트 투구 강화 → 현무 투구 (물속 호흡·넉백 저항·피해 감소).
  현무·주작은 BossPart(PartEntity) 부위 히트박스가 있다. 모델을 바꾸면 tickParts()의 좌표도 같이 고칠 것 (tools/boss_hitbox_preview.py로 확인).
- **칼바람 막이**: 쇠바늘 팔찌(불가살이) + 흰 털 망토(장산범) — 완료. 출혈 효과 피해도 같이 줄인다.
- **백호 다음 단계**: 백호의 발톱으로 네더라이트 부츠 강화 → 백호 부츠 (이동 속도·점프·근접 강화). 백호 울음은 바닐라(북극곰·라바저) — 원하면 호랑이 포효 합성.
- **청룡 완료**. 번개 막이 장비(2단계 번개 두르기·마비)는 나중에 정하기로 함 — `ElementWard.storm()`이 지금은 0. 이무기 같은 몹 후보.
- **사방신 갑옷**: 현무 투구(등딱지 조각)·주작 흉갑(주작의 깃)·청룡 각반(비늘)·백호 부츠(발톱) — 네더라이트 강화 방식.
