# restat.py 표를 Java 코드에 적용한다 (python3 apply_restat.py [--dry])
import json, re, glob, sys
exec(open(__file__.replace("apply_restat","restat")).read())
ROOT = __file__.rsplit("/tools/", 1)[0]
JAVA = ROOT + "/src/main/java/com/example/animalfolklore"
ents = {e["id"]: e for e in json.load(open(__file__.rsplit("/", 1)[0] + "/data.json"))["entities"]}
def fmt(v): return ("%g" % v) if v != int(v) else "%d.0" % v
files = {}
def get(p):
    if p not in files: files[p] = open(p, encoding="utf-8").read()
    return files[p]
def put(p, s): files[p] = s
log = []
def set_attr(blk, name, val, src):
    """블록 안의 Attributes.NAME, 값을 바꾼다. 값이 상수 이름이면 상수 정의를 바꾼다. (새 블록, 새 소스) 돌려줌"""
    m = re.search(r"(Attributes\.%s,\s*)([\w.]+)" % name, blk)
    if not m: return None
    v = m.group(2)
    if re.match(r"^[\d.]+f?$", v):
        return blk[:m.start(2)] + fmt(val) + blk[m.end(2):], src
    s2, n = re.subn(r"(\b%s\s*=\s*)[\d.]+(f?;)" % re.escape(v), lambda mm: mm.group(1) + fmt(val) + mm.group(2), src, count=1)
    return (blk, s2) if n else None
for id_, (hp, ar, ts, at) in R.items():
    e = ents[id_]; cls = e["cls"]
    p = glob.glob(f"{JAVA}/**/{cls}.java", recursive=True)[0]
    src = get(p)
    i0 = src.find("createAttributes"); i1 = src.find(";", i0) + 1
    blk = src[i0:i1] if i0 >= 0 else ""
    names = re.findall(r"Attributes\.(\w+)", blk)
    orig_blk = blk
    if cls == "WarFolkEntity":
        rp = JAVA + "/mushroom/MushroomRegistry.java"; r = get(rp)
        def f(m): return "WarFolkEntity.attributes(%d, %s, %d, %d)%s" % (hp, m.group(1), at, ar, ".add(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS, %s)" % fmt(ts) if ts else "")
        r2, n = re.subn(r"WarFolkEntity\.attributes\(\d+, ([\d.]+), \d+, \d+\)", f, r[:0] + r[r.find("put(%s.get()" % id_.upper()):][:200])
        pos = r.find("put(%s.get()" % id_.upper()); seg = r[pos:pos + 200]
        seg2, n = re.subn(r"WarFolkEntity\.attributes\(\d+, ([\d.]+), \d+, \d+\)", f, seg, count=1)
        put(rp, r[:pos] + seg2 + r[pos + 200:]); log.append((id_, "warfolk", n)); continue
    if "MAX_HEALTH" not in names and "base(" in blk:
        mm = re.search(r"base\(([\d.]+),\s*([\d.]+),\s*([\d.]+),\s*([\d.]+)\)", blk)
        new = "base(%d, %d, %d, %s)%s" % (hp, ar, at, mm.group(4), ".add(Attributes.ARMOR_TOUGHNESS, %s)" % fmt(ts) if ts else "")
        put(p, src[:i0] + blk[:mm.start()] + new + blk[mm.end():] + src[i1:]); log.append((id_, "base", 1)); continue
    if id_ == "mammoth":
        ap = JAVA + "/ancient/AncientKind.java"; a = get(ap)
        a = re.sub(r'(MAMMOTH\("mammoth", )\d+(, [\d.]+, )\d+(, )\d+', lambda m: "%s%d%s%d%s%d" % (m.group(1), hp, m.group(2), ar, m.group(3), at), a, count=1); put(ap, a)
        rp = JAVA + "/ancient/AncientRegistry.java"; r = get(rp)
        r = r.replace("Attributes.ARMOR_TOUGHNESS, 7.0", "Attributes.ARMOR_TOUGHNESS, %s" % fmt(ts), 1); put(rp, r); log.append((id_, "ancient", 1)); continue
    if id_ in ("goinn","moinn","grafvitnir","grabakr","grafvolludr","ofnir","svafnir"):
        np_ = JAVA + "/norse/NidSerpentEntity.java"; n_ = get(np_)
        n_, k = re.subn(r'(\("%s", )[\d.]+(, )[\d.]+(, )[\d.]+(, )' % id_, lambda m: "%s%d%s%d%s%d%s" % (m.group(1), hp, m.group(2), ar, m.group(3), at, m.group(4)), n_, count=1)
        put(np_, n_); log.append((id_, "nid", k)); continue
    # 일반 형태
    res = []
    for name, val in (("MAX_HEALTH", hp), ("ARMOR", ar), ("ATTACK_DAMAGE", at)):
        if val is None: continue
        if name not in names:
            res.append((name, "없음")); continue
        out = set_attr(blk, name, val, src)
        if out is None: res.append((name, "실패")); continue
        blk, src = out
    # 방어 강도
    if "ARMOR_TOUGHNESS" in names:
        out = set_attr(blk, "ARMOR_TOUGHNESS", ts, src)
        if out: blk, src = out
        else: res.append(("ARMOR_TOUGHNESS", "실패"))
    elif "ARMOR" in names:
        blk = re.sub(r"(\.add\(Attributes\.ARMOR,\s*[^)]*\))", lambda m: m.group(1) + "\n                .add(Attributes.ARMOR_TOUGHNESS, %s)" % fmt(ts), blk, count=1)
    elif "MAX_HEALTH" in names:
        blk = re.sub(r"(\.add\(Attributes\.MAX_HEALTH,\s*[^)]*\))", lambda m: m.group(1) + "\n                .add(Attributes.ARMOR, %s)\n                .add(Attributes.ARMOR_TOUGHNESS, %s)" % (fmt(ar), fmt(ts)), blk, count=1)
        res.append(("ARMOR", "추가함"))
    src = src.replace(orig_blk, blk, 1) if i0 >= 0 else src   # 상수 고침으로 앞쪽 길이가 달라져도 안전하게
    # set_attr 이 상수를 고쳤다면 src 가 바뀐 것: blk 길이는 같음
    put(p, src)
    log.append((id_, "gen", res))
# --- 따로 처리: 니드호그의 뱀 방어 강도 표, 불가사리 성장, 불사조 환생, 우투리 완전체
np_ = JAVA + "/norse/NidSerpentEntity.java"; n_ = get(np_)
if "toughnessOf" not in n_:
    tough = {k.upper(): R[k][2] for k in ("goinn","moinn","grafvitnir","grabakr","grafvolludr","ofnir","svafnir")}
    sw = "\n    /** 방어 강도 (뱀마다 다름) */\n    static double toughnessOf(Kind k) {\n        return switch (k) {\n" + "".join("            case %s -> %s;\n" % (k, fmt(v)) for k, v in tough.items()) + "        };\n    }\n"
    n_ = n_.replace("    public static AttributeSupplier.Builder createAttributes(Kind k) {", sw.lstrip("\n") + "\n    public static AttributeSupplier.Builder createAttributes(Kind k) {", 1)
    n_ = n_.replace(".add(Attributes.ARMOR, k.armor)", ".add(Attributes.ARMOR, k.armor).add(Attributes.ARMOR_TOUGHNESS, toughnessOf(k))", 1)
    put(np_, n_)
bp = JAVA + "/entity/BulgasariEntity.java"; b = get(bp)
hp, ar, ts, at = R["bulgasari"]
b = re.sub(r"setBase\(Attributes\.MAX_HEALTH, [^;]*;[^\n]*", "setBase(Attributes.MAX_HEALTH, 200.0 + growth * 100.0);  // 최대 300", b, count=1)
b = re.sub(r"setBase\(Attributes\.ARMOR, [^;]*;[^\n]*", "setBase(Attributes.ARMOR, 10.0 + growth * 4.0);          // 최대 14\n        setBase(Attributes.ARMOR_TOUGHNESS, 4.0 + growth * 2.0);  // 최대 6", b, count=1)
b = re.sub(r"setBase\(Attributes\.ATTACK_DAMAGE, [^;]*;[^\n]*", "setBase(Attributes.ATTACK_DAMAGE, 12.0 + growth * 6.0);  // 최대 18", b, count=1)
put(bp, b)
pp = JAVA + "/entity/PhoenixEntity.java"; ph = get(pp)
ph = ph.replace("setBase(Attributes.MAX_HEALTH, 80.0);","setBase(Attributes.MAX_HEALTH, 120.0);").replace("setBase(Attributes.ATTACK_DAMAGE, 10.0);","setBase(Attributes.ATTACK_DAMAGE, 10.0);").replace("setBase(Attributes.ARMOR, 6.0);","setBase(Attributes.ARMOR, 6.0);\n        setBase(Attributes.ARMOR_TOUGHNESS, 1.0);",1)
put(pp, ph)
for l in log:
    if l[1] == "gen" and not l[2]: continue
    print(l)
if "--dry" not in sys.argv:
    for p, s in files.items(): open(p, "w", encoding="utf-8").write(s)
else:
    print("dry run")
