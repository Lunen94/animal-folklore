# README의 '신규 몹' 구간을 mobs_new.py·data.json·등급표에서 만들어 README.md에 끼워 넣는다 (표식 사이를 통째로 교체).
# 실행: python3 extract.py && python3 readme_new.py
import json, os, re, sys
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(os.path.join(HERE, "..", ".."))
sys.path.insert(0, HERE)
import mobs_new as mn
D = json.load(open(HERE + "/data.json", encoding="utf-8"))
ents = {e["id"]: e for e in D["entities"]}; loot = D["loot"]
g = mn.grades(ROOT)
EN = mn.EN2
START, END = "<!-- 신규 몹 자동 생성 시작 (tools/sheet/readme_new.py) -->", "<!-- 신규 몹 자동 생성 끝 -->"


def nm(s):
    return mn.VAN2.get(s.replace("minecraft:", ""), s.replace("minecraft:", "")) if s.startswith("minecraft:") else s


def num(v):
    return str(int(v)) if float(v).is_integer() else str(v)


def entry(mid):
    e = ents[mid]; a = e["attrs"]; t = mn.M2[mid]
    stats = [f"체력 {num(a['MAX_HEALTH'])}"]
    if a.get("ARMOR"): stats.append(f"방어 {num(a['ARMOR'])}")
    if a.get("ATTACK_DAMAGE"): stats.append(f"공격 {num(a['ATTACK_DAMAGE'])}")
    out = [f"- **{e['name']}** ({EN[mid]}) — {t[0]} · {t[1]}. {', '.join(stats)}."]
    sp = mn.spawn_text(ROOT, mid, t[2])
    if sp != "-": out.append(f"  - **나오는 곳**: {sp}")
    if t[3] or e["fire"]:
        out.append(f"  - **면역·특징**: {t[3] or '불에 타지 않음'}" if t[3] or e["fire"] else "")
    for part in t[4].split(" / "):
        out.append(f"  - {part}")
    if t[6] and t[6] != "-": out.append(f"  - **공략**: {t[6]}")
    drops = []
    for r in loot.get(mid, []):
        q = f"{r['lo']}~{r['hi']}" if r["lo"] != r["hi"] else f"{r['lo']}"
        drops.append(f"{nm(r['name'])} {q}" + (" (확률)" if r["chance"] else "") + (f" (묶음 {r['pick']}중 1)" if r.get("pick") else ""))
    if drops: out.append(f"  - **드롭**: {', '.join(drops)}")
    return "\n".join(out)


def group(title, intro, ids):
    return f"### {title}\n{intro}\n" + "\n".join(entry(i) for i in ids) + "\n"


ids = list(mn.M2)
K = ids[ids.index("sapsal"):ids.index("hati") + 1]
F = ids[ids.index("son_gaksi"):ids.index("giant_toad") + 1]
U = ids[ids.index("utturi"):ids.index("garm") + 1]
W = ids[ids.index("karakasa"):ids.index("qalupalik") + 1]
N = ids[ids.index("dvergr"):ids.index("sleipnir") + 1]
AN = ids[ids.index("baekrok"):ids.index("trilobite") + 1]

NORSE = """### 북유럽 (네더) — 일반급 3 · 중간보스급 5 · 사방신급 3 · 신급 1 (+ 상급 엘리트 가름, 엘리트 스콜·하티, 니드호그의 일곱 뱀, 헬의 일행: 강글로트·강글라티·망자 전사·흐림·모드구드·악마)
네더에 신화의 인물들이 삽니다. 보스는 **직접 만든 물건**으로 불러내거나 구조물에서 만나며, 재료는 서로 이어져 있어요.

- **구조물 (네더)**: **콜로세움** (토르), **오딘의 신전** (오딘·왕좌), **나글파르** (로키가 이끌고 오는 배, 키 블록이 있음). 사방신처럼 부술 수 없는 보스 구조물은 아닙니다.
- **위그드라실** (니드호그 던전, 네더): 둘레 땅높이에 맞춰 크게 파낸 굴 한가운데 네더 천장까지 닿는 세계수가 서 있습니다 (`/locate structure animalfolklore:yggdrasil`).
  - 줄기를 두른 높이 26의 고리 벽 안이 반으로 나뉘어, **서쪽은 수르트의 무스펠 홀**(용암 틈이 갈라진 흑암 바닥, 현무암 기둥), **동쪽은 요르문간드의 독의 바다**(용암 호수에 현무암 섬)입니다. 남쪽 문에서 줄기까지 복도가 두 홀을 가르고, 복도 양옆 문으로 들어갑니다. 홀 주인은 홀 안 22블록에 들어오면 깨어나고, 쓰러지면 마크 7일 뒤 다시 나옵니다.
  - 복도 끝 줄기 앞의 **세계수의 제단**에 두 주인을 다 쓰러뜨린 뒤 **갉힌 세계수 뿌리**를 바치면 앞의 봉인이 열려 계단이 드러나고, 지하 **뿌리 방**(지름 80, 뿌리 열 갈래가 천장에서 바닥으로 뻗은 큰 굴)에서 **니드호그**가 깨어납니다. 같은 승리로는 한 번만 바칠 수 있어요.
  - 요르문간드·수르트·니드호그는 이제 이 던전에서만 나옵니다 (예전의 황소 머리 미끼·무스펠의 불씨 지팡이와 들판 보금자리는 없앴습니다).
- **재료 사슬**
  | 보스 | 부르는 법 | 재료 |
  |---|---|---|
  | 요르문간드 | **위그드라실** 동쪽 홀(독의 바다)에서 기다림 | 쓰러뜨리면 요르문간드의 비늘 |
  | 수르트 | **위그드라실** 서쪽 홀(무스펠 홀)에서 기다림 | 쓰러뜨리면 수르트의 불꽃 검 조각 |
  | 펜리르 | **글레이프니르 조각**을 네더에서 씀 | 스콜의 불꽃 털 + 하티의 푸른 털 + 그을린 검은 털 + 실 + 깃털 + 대구 + 돌 |
  | 헬 | **헬의 부름**을 네더에서 씀 | 가름의 핏빛 목줄 + 망자의 푸른 뼛조각 4 + 영혼 횃불 |
  | 니드호그 | 두 홀의 주인을 다 쓰러뜨린 뒤 **세계수의 제단**에 **갉힌 세계수 뿌리**를 바치면 봉인이 열려 지하 뿌리 방에서 깨어남 | 갉힌 세계수 뿌리 = 요르문간드의 비늘 + 수르트의 불꽃 검 조각 + 진홍빛 자루 + 뒤틀린 자루 + 뼈 블록 |
  | 로키 | **로키의 결박**을 나글파르의 키 12블록 안에서 씀 | 펜리르의 송곳니 + 헬의 반쪽 왕관 + 철 주괴 + 에메랄드 |
  | 토르 | 콜로세움에 서 있음. 말을 걸어 결투를 받아들임 | 쓰러뜨리면 **묠니르** |
  | 오딘 | 신전에 있음. 묠니르를 지니고 말을 걸면 결투. 체력 절반 아래에서 곁의 슬레이프니르를 타고 돌진·뒷발차기 | 이기면 궁니르·오딘의 투구·오딘의 망토 중 하나, 슬레이프니르(탄 채 R: 왕좌로 차원 도약), 64블록 안 왕좌의 권역 |
- **오딘을 이긴 뒤**: 64블록 안 **왕좌**가 이긴 사람의 권역이 되어 몹이 나오지 않고, **귀환의 룬**(5초 서 있다가 왕좌 앞으로, 5분에 한 번)을 쓸 수 있습니다. 오딘의 투구·망토의 특별한 능력은 아직 정하지 않았습니다.
- 강한 순서: 중간보스급(요르문간드 520·수르트 600·펜리르 560·헬 540·슬레이프니르 400) → 사방신급(니드호그 1200·토르 1300·로키 1400) → 신급(오딘 2600). 슬레이프니르는 오딘의 탈것이지만 형제인 펜리르·요르문간드·헬처럼 중간보스급입니다.
"""

block = "\n".join([START, "", group("켈리트 — 엘리트급 18종", "엘리트급: 바이옴마다 자연 스폰합니다 (가중치와 바이옴은 정리표 '바이옴별 출현' 시트). 드롭은 엘리트 재료예요.", K),
                   group("한국 민속 — 일반급 11종", "귀신·도깨비·구렁이처럼 한국 설화에서 온 흔한 몹입니다.", F),
                   group("새 상급 엘리트 — 7종", "체력 200~280. 드롭은 상급 엘리트 재료입니다.", U),
                   group("세계 요정 — 일반급 15종", "세계 곳곳의 작은 요정·요괴입니다. 우호·중립인 몹도 섞여 있어요.", W),
                   NORSE + "\n".join(entry(i) for i in N) + "\n",
                   group("멸종·설화 동물 — 12종", "가축처럼 먹이로 꾀어 번식시키고 고기·재료를 얻거나(글립토돈·스텔러바다소·매머드·오록스·엔텔로돈·큰뿔사슴·모아·도도), 길들여 같이 다니는(백록·불개) 동물, 그리고 따뜻한 바다의 옛 생물(암모나이트·삼엽충)입니다. 새끼는 절반 크기로 태어납니다. 삽살개도 길들인 둘에게 고기를 주면 새끼를 낳습니다.", AN),
                   END, ""])

p = ROOT + "/README.md"
s = open(p, encoding="utf-8").read()
if START in s:
    s = s[:s.index(START)] + block + s[s.index(END) + len(END) + 1:]
else:
    anchor = "### 순임금 (Emperor Shun)"
    assert anchor in s
    s = s.replace(anchor, block + anchor, 1)
open(p, "w", encoding="utf-8").write(s)
print("ok", len(block))
