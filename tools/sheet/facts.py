"""서버가 뽑은 사실표(facts.json: DevSection.dumpFacts → builds 브랜치 sections.zip)를 한국어 글로 푼다."""
import json, os, re
HERE = os.path.dirname(os.path.abspath(__file__))
KO = json.load(open(HERE + "/../../src/main/resources/assets/animalfolklore/lang/ko_kr.json", encoding="utf-8"))
F = json.load(open(HERE + "/facts.json", encoding="utf-8"))
ITEMS, MOBS = F["items"], F["mobs"]
VKEY = {"potion.withDuration": "%s (%s)"}
def text(c):
    if isinstance(c, str): return c
    if isinstance(c, list): return "".join(text(x) for x in c)
    s = c.get("text", "")
    if "translate" in c:
        s = KO.get(c["translate"], VKEY.get(c["translate"], c.get("fallback", "{" + c["translate"] + "}")))
        w = [text(x) if isinstance(x, (dict, str, list)) else (f"{x:g}" if isinstance(x, float) else str(x)) for x in c.get("with", [])]
        s = re.sub(r"%(\d+)\$s", lambda m: w[int(m.group(1)) - 1] if int(m.group(1)) <= len(w) else "", s)
        it = iter(w); s = re.sub(r"%s|%d", lambda m: next(it, ""), s).replace("%%", "%")
    return s + "".join(text(x) for x in c.get("extra", []))
def tips(i):
    """이름 줄과 바닐라 능력치 줄을 뺀 설명 줄."""
    out = []
    for c in ITEMS.get(i, {}).get("tip", [])[1:]:
        raw = json.dumps(c)
        if "attribute.modifier" in raw or "item.modifiers" in raw or "attribute.name" in raw: continue
        t = text(c).strip()
        if t: out.append(t)
    return out
def attr(i, name):
    n = 0.0
    for a in ITEMS.get(i, {}).get("attributes", []):
        k, v, op, slot = a.split("|")
        if k == name: n += float(v)
    return n
