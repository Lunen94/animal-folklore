# 동물설화 (Animal Folklore) — NeoForge 1.21.11

세계의 전설과 구전 속 생물들을 마인크래프트에 추가하는 모드입니다.

## 수록 생물 · 구조물

### 해태 (Haetae) — 중립 · 한국 설화
시비와 선악을 가려 마을을 지키고 불을 막는다는 수호수. 사자를 닮은 몸에 이마에 외뿔, 머리를 감싼 곱슬 갈기.

- **한옥 마을에만** 있습니다. 대문마다 2마리씩, 석단 위에 **석상**으로 앉아 있어요.
- **석상일 때**: 움직이지 않고 어떤 공격도 통하지 않습니다(총알 포함).
- **각성**: 마을 안(석단 반경 32블록)의 **주민·철 골렘·가축·반려동물**이 공격당하거나, 누가 석상을 때리면 포효와 함께 깨어나 공격자를 쫓습니다.
  지키는 대상 목록: `data/animalfolklore/tags/entity_type/haetae_protects.json`. 플레이어가 마을 가축을 잡아도 깨어납니다.
- **몬스터 사냥**: 철 골렘처럼, 마을(석단 반경 28블록)에 보이는 몬스터는 먼저 공격합니다.
  크리퍼·엔더맨·좀비 피글린은 건드리지 않습니다(`haetae_ignores.json`).
- 목표가 죽거나 석단에서 48블록 넘게 멀어지면 포기하고 돌아갑니다.
- **복귀**: 위협이 사라지고 10초가 지나면 석단으로 돌아가 다시 석상이 되고, 상처도 아뭅니다.
- **불막이**: 불에 타지 않고, 5초마다 주변 12블록의 불을 꺼 줍니다.
- **돌진**: 처음 마주치면 바로, 그 뒤로는 **8초마다** 고개를 숙이고 돌진합니다(약 12칸/초, 평소 추격 7.5칸/초).
  옆으로 피하면 빗나가고, **나무 줄기나 벽에 박으면 2초 기절**합니다.
  돌진하며 **나뭇잎·덤불·풀·꽃·거미줄은 부수고** 지나가고(파괴수처럼, `mobGriefing` 규칙을 따름), 1칸 턱은 그냥 넘어갑니다.
  부수는 블록 목록: `data/animalfolklore/tags/block/haetae_charge_breaks.json`
- **뿔 꿰기 + 할퀴기**: 돌진에 맞으면(피해 20) 외뿔에 꿰여 **머리 앞에 붙잡히고**,
  3초 동안 0.5초마다 앞발 할퀴기(피해 6)를 당합니다.
  붙잡힌 동안 해태에게 **피해 25 이상**을 주면 해태가 움찔하며 놓칩니다(총으로 반격!).
- **평소 공격**: 앞발 후려치기(피해 16).
- **도약**: **4칸 높이**까지의 벽은 뛰어넘습니다.

| 항목 | 해태 | 참고: 철 골렘 |
|---|---|---|
| 체력 | 150 | 100 |
| 방어 / 방어 강도 | 10 / 4 | 0 / 0 |
| 공격력 (보통) | 앞발 16 / 돌진 20 + 붙잡고 할퀴기 6x6 | 7.5~21.5 |
| 추격 속도 | 약 7.5블록/초 (플레이어 달리며 점프 약 7.1보다 빠름) | 약 2.7블록/초 |
| 넉백 저항 | 100% | 100% |
| 샷건(10) 몇 발? | 약 21발 | 10발 |

### 한옥 마을 — 구조물 (무작위)
- 마을마다 **크기·건물 구성·배치·장식이 다릅니다.** 11가지 마을 중 하나가 무작위로 골라지고, 방향도 무작위로 돌아갑니다.
  - 작은 마을(약 43x43, 36%): 초가집 3~4채, 기와집은 가끔
  - 중간 마을(약 53x53, 40%): 기와집 1채 + 초가집 5채, 대장간이나 외양간
  - 큰 마을(약 65x65, 24%): 기와집 1~2채 + 초가집 6~7채, 연못 정자, 대장간, 외양간
- 놓일 때마다 조약돌·석재 벽돌 일부가 **이끼 끼거나 금 간 돌**로 바뀌어 같은 마을도 조금씩 달라 보입니다.
- 공통: 2칸 높이 **돌담**, **남·북 대문 2개**, 대문마다 **해태 석상 2개**, 가운데 우물과 종.
- 모든 집은 남향(배산임수). 집마다 침대·직업 블록·등롱이 있고, 침대 수만큼 주민(최대 12명)이 삽니다.
- 텃밭 작물, 나무 종류(참나무·자작나무·벚나무), 장독대, 툇마루 화분, 이끼 무늬도 무작위.
- 마을 다시 만들기: `tools/hanok_gen.py` (Python) → `src/main/resources/data/animalfolklore/structure/hanok_village/*.nbt`
- 생성 바이옴: 숲, 꽃 숲, 자작나무 숲, 해바라기 평원 (모두 바닐라 마을이 생기지 않는 곳).
  `data/animalfolklore/tags/worldgen/biome/has_structure/hanok_village.json`에서 바꿀 수 있어요.
- 찾기: `/locate structure animalfolklore:hanok_village`

### 추파카브라 (Chupacabra) — 적대 · 중남미 설화
가축의 피를 빨아먹는다는 작은 괴물. 앞으로 구부정하게 선 두 발 짐승으로, 등에 가시가 나 있고 눈이 크고 붉습니다.

- **약한 몹**: 체력 12, 공격력 3. 샷건 두 방이면 쓰러집니다.
- **가축을 먼저 노림**: 근처에 양·염소·소·돼지·닭·토끼가 있으면 그쪽부터 덮칩니다. 농장을 지켜야 해요.
- **지그재그 돌진**: 3~20블록 거리에서는 좌우로 번갈아 껑충 뛰면서 다가와 리볼버로는 맞히기 어렵습니다. 가까이 오면 샷건이 유리해요.
- **흡혈**: 물 때마다 체력을 2 회복합니다.
- **담 넘기**: 2칸 이하 장애물(한옥 마을 돌담)은 뛰어넘습니다. (해태는 4칸) 외양간 소를 노리고 들어올 수 있어요.
- **사냥 중엔** 등 가시를 곤두세우고 앞발을 치켜듭니다.
- **출현**: 밤(어두운 곳)에 사막, 사바나, 악지, 평원, 초원, 숲에서 1~2마리.
- **드롭**: 추파카브라 송곳니 0~1개(약탈 적용), 가죽 0~1개, 경험치 5.

| 항목 | 값 |
|---|---|
| 체력 | 12 (하트 6개) |
| 공격력 | 3 |
| 이동 속도 | 0.32 (좀비 0.23보다 빠름) |
| 히트박스 | 0.7 x 1.4 블록 |

### 한복 주민 — 주민 유형 "한옥"
- 한옥 마을 주민은 **한복**을 입고 있어요: 흰 저고리에 남색 깃과 끝동, 붉은 고름, 쪽빛 치마·바지, 흰 버선, 이마에 망건과 상투.
- 직업을 가지면 바닐라처럼 직업 옷(앞치마, 모자 등)이 한복 위에 겹쳐 보여요.
- 한옥 마을이 생기는 바이옴(숲, 꽃 숲, 자작나무 숲, 해바라기 평원)에서 **태어나거나 치료된 주민**도 한복을 입어요.
  좀비가 되면 해진 한복을 입은 좀비 주민이 됩니다.
- 텍스처: `textures/entity/villager/type/hanok.png`, `textures/entity/zombie_villager/type/hanok.png`
- 바이옴 연결: `data/neoforge/data_maps/worldgen/biome/villager_types.json`
- 확인: `/summon minecraft:villager ~ ~ ~ {VillagerData:{type:"animalfolklore:hanok",profession:"minecraft:none",level:1}}`

## 한옥 건축 블록

| 블록 | 만드는 법 | 특징 |
|---|---|---|
| **짚** (아이템) | 밀 1개 → 짚 2개 | 초가 재료 |
| **초가** | 짚 2x2 → 초가 2개 | 괭이로 빨리 캠. 건초 더미처럼 **불이 잘 붙음** |
| **기와** | 벽돌 8개로 석탄(또는 숯)을 둘러싸기 → 기와 8개 | 곡괭이 필요. 심층암 타일처럼 단단함 |
| 초가/기와 **계단** | 블록 6개 계단 모양 → 4개 | 기와는 석재 절단기로도 가능 |
| 초가/기와 **반 블록** | 블록 3개 가로 → 6개 | 기와는 석재 절단기로도 가능 |

한옥 마을의 지붕도 이 블록들로 지어져 있습니다. 초가 지붕은 불에 타기 쉽지만, 해태가 불을 꺼 줘요.

## 실행 방법

JDK 21이 필요합니다.

```bash
./gradlew runClient     # 개발용 클라이언트 실행 (Windows: gradlew.bat runClient)
./gradlew build         # 배포용 jar -> build/libs/animalfolklore-1.0.0.jar
```

게임 안에서 확인:
- `/summon animalfolklore:chupacabra`
- `/summon animalfolklore:haetae ~ ~ ~ {Statue:1b}` (석상으로 소환, 그 자리가 석단이 됨)
- `/locate structure animalfolklore:hanok_village` 또는 `/place structure animalfolklore:hanok_village`
크리에이티브 인벤토리에 **동물설화** 탭이 있습니다.

## 파일 구조

```
src/main/java/com/example/animalfolklore/
├── AnimalFolklore.java          모드 시작점
├── registry/
│   ├── ModEntities.java         엔티티 타입, 능력치, 스폰 규칙  ← 새 몹 등록
│   └── ModItems.java            아이템, 생성 알, 크리에이티브 탭
├── entity/
│   ├── ChupacabraEntity.java    AI(가축 우선, 지그재그, 흡혈, 담 넘기)
│   ├── HaetaeEntity.java        석상/각성/복귀, 마을 감시, 불 끄기
│   └── ai/WallLeaper.java       "N칸 담 넘기" 능력 (높이를 정해 다른 몹에도 붙일 수 있음)
└── client/
    ├── AnimalFolkloreClient.java   렌더러·모델 등록              ← 새 몹 렌더러 등록
    ├── model/       ChupacabraModel, HaetaeModel (앉은 석상 자세 / 서 있는 자세)
    └── renderer/    렌더러와 렌더 스테이트 (해태는 석상일 때 돌 텍스처)
src/main/resources/data/animalfolklore/
├── tags/entity_type/chupacabra_prey.json            노리는 가축 목록
├── loot_table/entities/chupacabra.json              드롭
├── neoforge/biome_modifier/add_chupacabra_spawns.json  출현 바이옴·빈도
├── structure/hanok_village/*.nbt                    한옥 마을 템플릿 11종 (small/medium/large)
├── worldgen/processor_list/hanok_weathering.json    이끼·금 간 돌 무작위 변환
├── worldgen/structure, structure_set, template_pool  마을 생성 규칙 (간격 40청크 격자)
└── tags/worldgen/biome/has_structure/hanok_village.json  마을이 생기는 바이옴
```

## 밸런스 조절

- 능력치: `ChupacabraEntity.createAttributes()`
- 지그재그 세기·간격: `ChupacabraEntity.zigzagTowardsTarget()` 안의 `0.45`(옆으로 뛰는 힘), `10 + random(10)`(틱 간격)
- 흡혈량: `BITE_HEAL`
- 출현 빈도: `add_chupacabra_spawns.json`의 `weight` (좀비는 평원에서 95)

## 한옥 마을 고치기

`village.nbt`는 바닐라 구조물 블록으로 열고 저장할 수 있어요.
1. 크리에이티브에서 `/place template animalfolklore:hanok_village/village` 로 마을을 통째로 놓습니다.
2. 마음대로 고친 뒤, 구조물 블록(저장 모드)으로 같은 이름 `animalfolklore:hanok_village/village`, 크기 51x15x51로 저장합니다.
   (구조물 블록 최대 크기는 48이라 두 번 나눠 저장하거나, 저장된 파일을 저에게 주시면 합쳐 드려요.)
3. 저장된 파일(`world/generated/animalfolklore/structure/...`)을 `src/main/resources/data/animalfolklore/structure/hanok_village/`에 덮어씁니다.
해태 석상은 엔티티라 함께 저장되도록 "엔티티 포함"을 켜 주세요.
