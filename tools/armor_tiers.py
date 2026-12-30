# 갑옷 단계표 (사용자 결정 2026-12-23). 정리표와 설명문이 이 표를 쓴다. 자바 쪽 값과 맞는지 `python3 tools/armor_tiers.py` 로 확인한다.
# 세트: (단계, [투구, 갑옷, 각반, 장화] 방어, 부위마다 강도, 내구 배수, 밀치기 저항 %)
import json, os, re
P4 = ("helmet", "chestplate", "leggings", "boots")
SETS = {
    "sky_feather": ("하위신수", (3, 7, 6, 3), 2.25, 35, 0), "heat_scale": ("하위신수", (4, 8, 7, 4), 3.25, 35, 0),
    "bristle_white_fur": ("하위신수", (3, 8, 7, 3), 2.75, 35, 0), "ink_silk": ("하위신수", (3, 8, 6, 3), 2.5, 35, 0),
    "frozen_orichalcum": ("하위신수와 중간보스 사이", (4, 8, 7, 3), 3.0, 37, 10),
    "raiju_hide": ("중간보스", (3, 8, 7, 3), 3.0, 48, 0), "bifang_flame": ("중간보스", (4, 9, 7, 4), 3.25, 48, 0),
    "luwu_pelt": ("중간보스", (4, 8, 7, 4), 3.5, 48, 0), "earth_turtle": ("중간보스", (4, 9, 8, 4), 3.75, 48, 5),
    "imugi": ("이무기", (4, 9, 7, 4), 3.75, 60, 10),
    "azure_dragon_guard": ("사신수", (4, 9, 7, 4), 3.75, 74, 15), "vermilion_guard": ("사신수", (4, 9, 8, 4), 3.75, 74, 15),
    "white_tiger_guard": ("사신수", (5, 9, 8, 4), 4.0, 74, 15), "black_tortoise_guard": ("사신수", (5, 11, 9, 5), 4.5, 74, 15),
    "qilin_guard": ("기린", (5, 11, 9, 5), 5.0, 93, 20), "qilin": ("기린 진화", (5, 10, 8, 5), 4.5, 93, 20),
}
PIECES = {f"{s}_{p}": (v[1][i], v[2], v[4]) for s, v in SETS.items() for i, p in enumerate(P4)}
EVO = {"하위신수 진화": {"flowing_frost_helmet": 3, "heatproof_scale_chestplate": 8, "storm_feather_leggings": 6, "bristle_fur_boots": 3},
       "중간보스 진화": {"earth_turtle_flowing_frost_helmet": 4, "blazing_heatproof_scale_chestplate": 8, "thunder_storm_feather_leggings": 7, "luwu_bristle_fur_boots": 4},
       "사신수 진화": {"black_tortoise_helmet": 5, "vermilion_chestplate": 9, "azure_dragon_leggings": 8, "white_tiger_boots": 4}}
EVO_T = {"하위신수 진화": (2.5, 0), "중간보스 진화": (3.25, 0), "사신수 진화": (4.0, 15)}
for t, d in EVO.items():
    for i, v in d.items(): PIECES[i] = (v, *EVO_T[t])
PIECES["vermilion_winged_chestplate"] = PIECES["vermilion_chestplate"]; PIECES["qilin_winged_chestplate"] = PIECES["qilin_chestplate"]

def head(item):
    d, t, kb = PIECES[item]; return f"방어 {d} · 강도 {t:g}" + (f" · 밀치기 저항 {kb}%" if kb else "")
def fix(item, text):
    """정리표 설명의 옛 수치를 지우고 표의 값으로 바꾼다."""
    if item not in PIECES: return text
    t = re.sub(r"^(네더라이트급 |하늘 깃털급 |라이주 가죽급 )?(\([^)]*강도[^)]*\)|방어 [\d.]+)?([·, ]*(방어 )?강도 [\d.]+)?( \([^)]*(약하게|약함)\))?([·, ]*(밀치기 저항|넉백 저항|밀치기) \+?[\d.]+%?(씩)?)?[.,· ]*", "", text)
    return head(item) + (", " + t if t else "")
def totals(): return {**{s: (sum(v[1]), v[2] * 4) for s, v in SETS.items()}, **{t: (sum(d.values()), EVO_T[t][0] * 4) for t, d in EVO.items()}}

if __name__ == "__main__":
    J = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src/main/java/com/example/animalfolklore/")
    src = open(J + "craft/SkyRegistry.java").read() + open(J + "craft/GuardianLineRegistry.java").read(); bad = 0
    for s, (d, u, e, k, o) in SETS.items():
        m = re.search(r'armor\("%s", (\d+), new int\[\]\{([\d, ]+)\}, \d+, [\w.]+, ([\d.]+)f, ([\d.]+)f' % s, src)
        if m and (int(m[1]), tuple(map(int, m[2].split(", "))), float(m[3]), round(float(m[4]) * 100)) != (k, u, e, o): bad += 1; print("다름", s, m.groups())
        b = re.search(r'case "%s" -> make\(set, (\d+), new int\[\]\{([\d, ]+)\}, \d+, ([\d.]+)f, ([\d.]+)f' % s.replace("_guard", ""), open(J + "gear/BeastArmorStats.java").read())
        if s.endswith("_guard") and (not b or (int(b[1]), tuple(map(int, b[2].split(", "))), float(b[3]), round(float(b[4]) * 100)) != (k, u, e, o)): bad += 1; print("다름", s)
    for n, (d, t) in totals().items(): print(f"{n:24} 방어 {d}  강도 {t:g}")
    print("다른 곳", bad)
