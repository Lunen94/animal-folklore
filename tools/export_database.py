# 모드 정보 데이터베이스 (마크다운) 내보내기: 코드·데이터에서 직접 뽑아 다른 AI/사람과 공유하기 좋게.
import json, os, re, glob, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
J = lambda *p: os.path.join(ROOT, *p)
JAVA = J("src/main/java/com/example/animalfolklore")
RES = J("src/main/resources")
ko = json.load(open(J(RES, "assets/animalfolklore/lang/ko_kr.json")))
en = json.load(open(J(RES, "assets/animalfolklore/lang/en_us.json")))
def name(kind, id_):
    k = f"{kind}.animalfolklore.{id_}"
    return ko.get(k, ""), en.get(k, "")
def item_name(full):
    ns, i = full.split(":")
    if ns == "animalfolklore":
        n = ko.get(f"item.animalfolklore.{i}") or ko.get(f"block.animalfolklore.{i}") or i
        return n
    return full.replace("minecraft:", "")
props = dict(l.split("=", 1) for l in open(J("gradle.properties")) if "=" in l and not l.startswith("#"))
out = []
w = out.append

w("# 동물설화 (Animal Folklore) — 정보 데이터베이스")
w("")
w("> 다른 AI·개발자와 정보 교환용. 코드와 데이터 파일에서 자동으로 뽑았다 (`tools/export_database.py`). 설명 부분은 README에서 가져왔다.")
w("")
w("## 0. 기본 정보")
w("")
w(f"- 모드 ID: `animalfolklore` · 패키지 `com.example.animalfolklore` · 버전 {props.get('mod_version','?').strip()}")
w(f"- Minecraft {props.get('minecraft_version','?').strip()} · NeoForge {props.get('neo_version','?').strip()} · Java 21 · Mojang 매핑")
w("- 선택 연동: **Curios** (장신구 칸, 없으면 왼손에 든 것으로 대신) · **JEI** (아이템 설명 탭) · **JER** (드롭률, 빈 칸 툴팁 크래시는 믹스인으로 우회)")
w("- 함께 쓰는 모드: **Scrapfire** (총기 모드, Curios 14칸). 동물설화는 Scrapfire에 의존하지 않고, Scrapfire도 동물설화에 의존하지 않는다 (각자 독립).")
w("- 사방신(거대 보스) 넷은 **부위 히트박스(NeoForge PartEntity)** 를 쓴다: 투사체·근접이 부위를 맞히면 본체에 피해가 넘어간다. 머리는 약점(1.5배).")
w("")

# ---- 엔티티 ----
w("## 1. 생물 (엔티티)")
w("")
ents = open(J(JAVA, "registry/ModEntities.java")).read()
rows = []
for m in re.finditer(r'registerEntityType\("(\w+)",\s*(\w+)::new,\s*MobCategory\.(\w+),\s*builder -> builder\.sized\(([\d.]+)f,\s*([\d.]+)f\)([^;]*);', ents, re.S):
    id_, cls, cat, wdt, hgt, rest = m.groups()
    src_path = J(JAVA, "entity", cls + ".java")
    attrs = {}
    if os.path.exists(src_path):
        src = open(src_path).read()
        blk = src[src.find("createAttributes"):]
        blk = blk[:blk.find(";") + 1]
        consts = dict(re.findall(r"(\w+)\s*=\s*([\d.]+)f?;", src))
        for a, v in re.findall(r"Attributes\.(\w+),\s*([\w.]+)", blk):
            attrs[a] = consts.get(v, v).rstrip("f")
    k, e = name("entity", id_)
    fire = "불 면역" if "fireImmune" in rest else ""
    hp = attrs.get("MAX_HEALTH", "-").replace(".0", "")
    arm = attrs.get("ARMOR", "0").replace(".0", "")
    atk = attrs.get("ATTACK_DAMAGE", "-").replace(".0", "")
    spd = attrs.get("MOVEMENT_SPEED", attrs.get("FLYING_SPEED", "-"))
    rows.append(f"| {k} | {e} | `animalfolklore:{id_}` | {cat} | {wdt}×{hgt} | {hp} | {arm} | {atk} | {spd} | {fire} |")
w("| 이름 | 영어 | ID | 분류 | 크기(폭×높이) | 체력 | 방어 | 공격 | 속도 | 비고 |")
w("|---|---|---|---|---|---|---|---|---|---|")
out.extend(rows)
w("")
w("공격 수치는 기본 근접 값. 보스의 기술 피해는 아래 설명 참고. ATTACK_DAMAGE 상수명(예: CONTACT_DAMAGE)은 코드 상수.")
w("")

# ---- 자연 스폰 ----
w("### 자연 스폰 (바이옴 수정자)")
w("")
w("| 생물 | 바이옴 | 가중치 | 무리 |")
w("|---|---|---|---|")
for f in sorted(glob.glob(J(RES, "data/animalfolklore/neoforge/biome_modifier/*.json"))):
    d = json.load(open(f))
    if d.get("type") != "neoforge:add_spawns":
        continue
    sp = d["spawners"]; sp = sp if isinstance(sp, list) else [sp]
    b = d["biomes"]; b = ", ".join(x.replace("minecraft:", "") for x in b) if isinstance(b, list) else b
    for s in sp:
        w(f"| {item_name(s['type'].replace('animalfolklore:', 'animalfolklore:')) if False else name('entity', s['type'].split(':')[1])[0]} | {b} | {s['weight']} | {s['minCount']}~{s['maxCount']} |")
w("")

# ---- 구조물 ----
w("## 2. 구조물")
w("")
w("| ID | 바이옴 | 간격(spacing/separation) |")
w("|---|---|---|")
for f in sorted(glob.glob(J(RES, "data/animalfolklore/worldgen/structure/*.json"))):
    sid = os.path.basename(f)[:-5]
    d = json.load(open(f))
    tag = d["biomes"].lstrip("#")
    tf = J(RES, "data", tag.split(":")[0], "tags/worldgen/biome", tag.split(":")[1] + ".json")
    biomes = ", ".join(v.replace("minecraft:", "") for v in json.load(open(tf))["values"]) if os.path.exists(tf) else tag
    spacing = ""
    for sf in glob.glob(J(RES, "data/animalfolklore/worldgen/structure_set/*.json")):
        sd = json.load(open(sf))
        if any(s["structure"] == f"animalfolklore:{sid}" for s in sd["structures"]):
            spacing = f"{sd['placement'].get('spacing')}/{sd['placement'].get('separation')}"
    w(f"| `animalfolklore:{sid}` | {biomes} | {spacing} |")
w("")
w("찾기: `/locate structure <ID>`")
w("")

# ---- 아이템·블록 ----
w("## 3. 아이템 · 블록")
w("")
w("| 한국어 | 영어 | ID |")
w("|---|---|---|")
for k in sorted(ko):
    m = re.match(r"(item|block)\.animalfolklore\.(\w+)$", k)
    if m:
        w(f"| {ko[k]} | {en.get(k, '')} | `animalfolklore:{m.group(2)}` |")
w("")

# ---- 장신구 칸 ----
w("## 4. Curios 장신구 칸 사용")
w("")
ce = glob.glob(J(RES, "data/animalfolklore/curios/entities/*.json"))
slots = json.load(open(ce[0]))["slots"] if ce else []
w(f"동물설화가 플레이어에게 여는 칸: {', '.join('`'+s+'`' for s in slots)} (Curios 기본 칸 이름. Scrapfire가 같은 칸을 쓰면 겹칠 수 있음)")
w("")
w("| 칸 | 아이템 |")
w("|---|---|")
for f in sorted(glob.glob(J(RES, "data/curios/tags/item/*.json"))):
    slot = os.path.basename(f)[:-5]
    vals = json.load(open(f))["values"]
    w(f"| `{slot}` | {', '.join(item_name(v) for v in vals)} |")
w("")

# ---- 효과·피해 종류·소리 ----
w("## 5. 상태 효과 · 피해 종류 · 소리")
w("")
w("| 효과 ID | 이름 |")
w("|---|---|")
for k in sorted(ko):
    m = re.match(r"effect\.animalfolklore\.(\w+)$", k)
    if m:
        w(f"| `animalfolklore:{m.group(1)}` | {ko[k]} |")
w("")
w("| 피해 종류 ID | 태그 | 죽음 메시지 |")
w("|---|---|---|")
tags = {}
for f in glob.glob(J(RES, "data/minecraft/tags/damage_type/*.json")):
    for v in json.load(open(f))["values"]:
        tags.setdefault(v, []).append(os.path.basename(f)[:-5])
for f in sorted(glob.glob(J(RES, "data/animalfolklore/damage_type/*.json"))):
    did = os.path.basename(f)[:-5]
    msg = ko.get(f"death.attack.animalfolklore.{did}", "")
    w(f"| `animalfolklore:{did}` | {', '.join(tags.get('animalfolklore:'+did, []))} | {msg} |")
w("")
snd = json.load(open(J(RES, "assets/animalfolklore/sounds.json")))
w("전용 소리 (합성): " + ", ".join(f"`{k}`" for k in snd))
w("")

# ---- 레시피 ----
w("## 6. 조합법 전체")
w("")
for f in sorted(glob.glob(J(RES, "data/animalfolklore/recipe/*.json"))):
    d = json.load(open(f))
    res = d.get("result", {})
    rid = res.get("id", "?"); cnt = res.get("count", 1)
    w(f"### {item_name(rid)} ×{cnt}  (`{rid}`)")
    t = d["type"].replace("minecraft:", "")
    if "pattern" in d:
        key = {k: (item_name(v) if isinstance(v, str) else item_name(v.get("item", v.get("tag", "?"))) if isinstance(v, dict) else " / ".join(item_name(x) for x in v)) for k, v in d["key"].items()}
        w("```")
        for row in d["pattern"]:
            w("  ".join((key.get(c, "(빈칸)") if c != " " else "(빈칸)").ljust(8) for c in row))
        w("```")
    elif "ingredients" in d:
        ing = []
        for v in d["ingredients"]:
            ing.append(item_name(v) if isinstance(v, str) else " / ".join(item_name(x) for x in v) if isinstance(v, list) else str(v))
        w(f"모양 없이({t}): " + " + ".join(ing))
    else:
        w(f"({t}) " + json.dumps(d, ensure_ascii=False))
    w("")

# ---- 드롭 ----
w("## 7. 드롭 (전리품 표)")
w("")
w("| 생물 | 아이템 | 개수 | 약탈 | 조건 |")
w("|---|---|---|---|---|")
for f in sorted(glob.glob(J(RES, "data/animalfolklore/loot_table/entities/*.json"))):
    eid = os.path.basename(f)[:-5]
    d = json.load(open(f))
    for pool in d.get("pools", []):
        cond = ", ".join(c["condition"].replace("minecraft:", "") for c in pool.get("conditions", []))
        for e in pool.get("entries", []):
            if e.get("type") != "minecraft:item":
                continue
            cnt, loot = "1", ""
            for fn in e.get("functions", []):
                c = fn.get("count")
                if fn["function"].endswith("set_count"):
                    cnt = f"{c['min']}~{c['max']}" if isinstance(c, dict) and "min" in c else str(c)
                if "looting" in json.dumps(fn):
                    loot = f"+{c['min']}~{c['max']}" if isinstance(c, dict) and "min" in c else "있음"
            for c2 in e.get("conditions", []):
                cond += (", " if cond else "") + c2["condition"].replace("minecraft:", "") + (f" {c2.get('chance','')}" if "chance" in c2 else "")
            w(f"| {name('entity', eid)[0]} | {item_name(e['name'])} | {cnt} | {loot} | {cond} |")
w("")

# ---- README 설명 ----
w("## 8. 게임 속 설명 (README에서)")
w("")
readme = open(J("README.md")).read()
start = readme.find("## 수록 생물")
stop = readme.find("## 한옥 건축 블록")
body = readme[start:stop] if start >= 0 and stop > start else readme
w(body.replace("\n## ", "\n### ").replace("\n### ", "\n#### ", 0))
w("")

# ---- 진행 상황 ----
w("## 9. 진행 상황 · 다음에 할 일 (BUILD_NOTES)")
w("")
notes = open(J("BUILD_NOTES.md")).read()
i = notes.find("다음에 할 일")
w(notes[i - 3:] if i > 0 else notes)
w("")

# ---- 교환 질문 ----
w("## 10. Scrapfire 쪽과 맞추고 싶은 것 (질문)")
w("")
for q in (
    "Scrapfire가 쓰는 Curios 칸 이름과 개수 (동물설화가 쓰는 칸과 겹치는지: necklace·feet·charm·back·bracelet·body·hands).",
    "총알이 엔티티를 맞히는 방식: 투사체 엔티티인지, 레이캐스트(히트스캔)인지. 사방신 부위 히트박스(PartEntity)를 맞히는지 확인하고 싶음 (`Level.getEntities`로 찾으면 부위도 잡힌다).",
    "총알 피해 종류(damage type)와 태그 (예: is_projectile). 보스 쪽에서 막거나 줄이는 피해 종류와 겹치는지.",
    "무기 등급별 1발 피해·연사 속도 → 사방신 체력(1000~1200)·방어(12~30)로 몇 분 싸움이 되는지 밸런스 맞추기. 특히 청룡은 원거리로만 잡는다.",
    "Scrapfire에 출혈·화상 같은 상태 효과가 있다면 이름과 ID (동물설화의 `animalfolklore:bleeding`과 겹치지 않게).",
    "Scrapfire 아이템 중 동물설화 재료(불사조 깃털, 쇠바늘, 사방신 재료 등)를 쓰고 싶은 조합이 있는지. 반대로 동물설화가 Scrapfire 재료를 쓰는 건 피하고 있음 (서로 독립 유지).",
):
    w(f"- {q}")
w("")
open(sys.argv[1], "w").write("\n".join(out))
print("ok", len("\n".join(out)))
