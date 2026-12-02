# 크기 비교 그림 조립: sizechart.zip(모델 렌더)를 풀어 둔 폴더 -> 한 장의 그림 (한글 이름·등급·높이)
# python3 tools/sizechart/compose.py <렌더 폴더> <출력 png>
import json, os, sys
from PIL import Image, ImageDraw, ImageFont

SRC, OUT = sys.argv[1], sys.argv[2]
PPB = 32
ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..")
lang = json.load(open(os.path.join(ROOT, "src/main/resources/assets/animalfolklore/lang/ko_kr.json"), encoding="utf-8"))
chart = {e["id"]: e for e in json.load(open(os.path.join(SRC, "chart.json")))}
FONT = "/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc"
REG = "/usr/share/fonts/opentype/noto/NotoSansCJK-Regular.ttc"
f_title, f_name, f_small, f_panel = ImageFont.truetype(FONT, 44), ImageFont.truetype(FONT, 22), ImageFont.truetype(REG, 18), ImageFont.truetype(FONT, 30)

TIER = {}
src = open(os.path.join(ROOT, "src/main/java/com/example/animalfolklore/compat/jade/MobInfoProvider.java"), encoding="utf-8").read()
import re
for m in re.finditer(r'Map\.entry\("([a-z_]+)", new Info\(Tier\.([A-Z_]+)', src):
    TIER[m.group(1)] = m.group(2)
_KO = {"신급": "GOD", "사방신급": "GUARDIAN", "중간보스급": "MIDBOSS", "상급 엘리트급": "UPPER_ELITE", "엘리트급": "ELITE", "일반급": "NORMAL", "동물": None}
for _id, _g in json.load(open(os.path.join(ROOT, "tools/sheet/grades.json"), encoding="utf-8")).items():
    TIER[_id] = _KO[_g]   # 정리표 등급이 기준
TIER["raiju_wolf"] = TIER.get("raiju")   # 변신한 라이주
TIER["ghoul_revealed"] = TIER.get("ghoul")   # 정체를 드러낸 구울
TIER["thor_armored"] = TIER.get("thor")
TIER["gumiho_fox"] = TIER.get("gumiho")
TK = {"GOD": ("신급", (200, 90, 220)), "GUARDIAN": ("사방신급", (190, 40, 40)), "MIDBOSS": ("중간보스", (215, 140, 20)),
      "UPPER_ELITE": ("상급 엘리트", (190, 170, 20)), "ELITE": ("엘리트", (30, 160, 190)), "NORMAL": ("일반", (90, 90, 90)), None: ("생물", (90, 120, 90))}

def name(i):
    return {"steve": "스티브", "raiju": "라이주 (족제비)", "raiju_wolf": "라이주 (늑대)", "ghoul": "구울 (하이에나 둔갑)", "ghoul_revealed": "구울 (정체)", "thor_armored": "토르 (갑옷)", "gumiho_fox": "구미호 (여우)"}.get(i) or lang.get("entity.animalfolklore." + i, i)

def load(i, scale):
    im = Image.open(os.path.join(SRC, i + ".png")).convert("RGBA")
    if scale != 1:
        im = im.resize((max(1, round(im.width * scale)), max(1, round(im.height * scale))), Image.NEAREST if scale > 1 else Image.LANCZOS)
    e = chart[i]
    ground = round(e["ground"] * scale)          # 그림 아래에서 땅까지
    return im, ground, e

def panel(title, ids, scale, max_w):
    """한 판: 스티브를 앞에 두고 키 순서로. 줄이 넘치면 다음 줄."""
    ppb = PPB * scale
    items = [("steve",) + load("steve", scale)] + [(i,) + load(i, scale) for i in sorted(ids, key=lambda i: chart[i]["top"])]
    rows, row, w = [], [], 0
    for it in items:
        need = max(it[1].width, 120) + 30
        if row and w + need > max_w:
            rows.append(row); row, w = [("steve",) + load("steve", scale)], max(load("steve", scale)[0].width, 120) + 30
        row.append(it); w += need
    rows.append(row)
    blocks = []
    for row in rows:
        above = max(it[1].height - it[2] for it in row)      # 땅 위 높이
        below = max(it[2] for it in row)                    # 땅 아래
        H = above + below + 110 + 30
        W = sum(max(it[1].width, 120) + 30 for it in row) + 90
        img = Image.new("RGBA", (W, H), (236, 240, 245, 255))
        d = ImageDraw.Draw(img)
        gy = 30 + above
        # 눈금 (블록)
        step = 1 if ppb >= 24 else 2 if ppb >= 12 else 5
        k = 0
        while gy - k * ppb >= 20:
            y = gy - k * ppb
            d.line([(60, y), (W, y)], fill=(222, 227, 234) if k else (120, 130, 140), width=1 if k else 3)
            d.text((8, y - 11), f"{k}", font=f_small, fill=(140, 150, 160))
            k += step
        d.rectangle([60, gy, W, gy + below + 4], fill=(205, 212, 220))
        x = 80
        for i, im, ground, e in row:
            slot = max(im.width, 120)
            ox = x + (slot - im.width) // 2
            img.alpha_composite(im, (ox, gy - (im.height - ground)))
            label, col = TK[TIER.get(i)] if i != "steve" else ("기준", (60, 60, 60))
            cx = x + slot // 2
            ty = gy + below + 12
            for txt, fnt, c in ((name(i), f_name, (30, 30, 30)), (label, f_small, col), ((f"길이 {e['w']} · 물 위 높이 {e['top']}") if i in SHIP_NAMES else f"높이 {e['top']:.1f}", f_small, (100, 100, 100))):
                tw = d.textlength(txt, font=fnt)
                d.text((cx - tw / 2, ty), txt, font=fnt, fill=c)
                ty += 28 if fnt == f_name else 24
            x += slot + 30
        blocks.append(img)
    W = max(b.width for b in blocks)
    head = 60
    out = Image.new("RGBA", (W, head + sum(b.height for b in blocks) + 10), (236, 240, 245, 255))
    d = ImageDraw.Draw(out)
    d.text((20, 12), title + f"  (눈금 1칸 = 1블록, {ppb:g}px/블록)", font=f_panel, fill=(40, 40, 60))
    y = head
    for b in blocks:
        out.alpha_composite(b, (0, y)); y += b.height
    return out

# ------------------------------------------------------------------ 배 4종: 설계(nbt)를 옆에서 본 모습으로 (1블록 = PPB 픽셀, 물에 잠긴 층은 물선 아래)
import sys as _sys
_sys.path.insert(0, os.path.join(ROOT, "tools"))
import nbt as _nbt
import yonggung_preview as _YP
_YP.COL.update({"dark_oak_planks": (66, 43, 20), "spruce_planks": (114, 84, 48), "oak_planks": (162, 130, 78), "pale_oak_planks": (226, 214, 210),
                "stripped_spruce_log": (115, 89, 52), "stripped_dark_oak_log": (96, 76, 49), "stripped_pale_oak_log": (220, 210, 205), "dark_oak_fence": (66, 43, 20),
                "spruce_fence": (114, 84, 48), "pale_oak_fence": (220, 210, 205), "barrel": (134, 100, 58), "polished_blackstone": (54, 49, 57),
                "green_terracotta": (76, 83, 42), "cyan_terracotta": (86, 91, 91), "blue_terracotta": (74, 59, 91), "black_terracotta": (37, 22, 16),
                "yellow_wool": (248, 197, 39), "iron_bars": (150, 150, 150), "iron_block": (220, 220, 220), "ship_helm": (200, 150, 60), "dark_oak_door": (66, 43, 20),
                "white_terracotta": (209, 178, 161), "light_gray_wool": (142, 142, 134), "gray_wool": (62, 68, 71), "black_wool": (20, 21, 25),
                "soul_lantern": (90, 220, 230), "cobweb": (230, 230, 230), "cyan_stained_glass": (76, 127, 153), "chest": (160, 110, 50),
                "dark_oak_log": (60, 46, 26), "spruce_log": (58, 37, 16), "oak_log": (109, 85, 50), "red_concrete": (142, 32, 32),
                "gold_block": (246, 208, 62), "dark_oak_trapdoor": (66, 43, 20), "spruce_trapdoor": (114, 84, 48)})
SHIP_NAMES = {"ship_sailboat": "돛단배", "ship_galleon": "범선", "ship_turtle_ship": "거북선", "ship_caleuche": "칼레우체"}


def _ship_png(key):
    """배를 몹과 같은 카메라(옆으로 62° 돌리고 10° 내려다봄)로 블록마다 그린다. 물선 = 땅."""
    import math as _m
    d = _nbt.load(os.path.join(ROOT, "src/main/resources/data/animalfolklore/ships", key + ".nbt"))
    pal = [p["Name"] for p in d["Palette"]]
    draft = int(d["Draft"])
    blocks = {}
    for p, si in zip(d["Pos"][2], d["State"][2]):
        v = p & 0xFFFFFFFF
        n = pal[si]
        if not n.endswith(":air"):
            blocks[(((v >> 20) & 1023) - 512, ((v >> 10) & 1023) - 512, (v & 1023) - 512)] = n
    zs = [b[2] for b in blocks]
    zc = (min(zs) + max(zs) + 1) / 2.0
    yaw, pitch = _m.radians(-62), _m.radians(10)
    cy, sy, cp, sp = _m.cos(yaw), _m.sin(yaw), _m.cos(pitch), _m.sin(pitch)
    def cam(x, y, z):
        x1, z1 = x * cy + z * sy, -x * sy + z * cy          # 세로축 회전
        return x1, y * cp - z1 * sp, y * sp + z1 * cp       # 화면 x, 화면 y(위+), 깊이(클수록 앞)
    L = (-0.45, 0.75, 0.5); ll = _m.sqrt(sum(c * c for c in L)); L = tuple(c / ll for c in L)
    FACES = [((1, 0, 0), [(1, 0, 0), (1, 1, 0), (1, 1, 1), (1, 0, 1)]), ((-1, 0, 0), [(0, 0, 0), (0, 0, 1), (0, 1, 1), (0, 1, 0)]),
             ((0, 1, 0), [(0, 1, 0), (0, 1, 1), (1, 1, 1), (1, 1, 0)]), ((0, -1, 0), [(0, 0, 0), (1, 0, 0), (1, 0, 1), (0, 0, 1)]),
             ((0, 0, 1), [(0, 0, 1), (1, 0, 1), (1, 1, 1), (0, 1, 1)]), ((0, 0, -1), [(0, 0, 0), (0, 1, 0), (1, 1, 0), (1, 0, 0)])]
    polys = []
    for (x, y, z), n in blocks.items():
        c = _YP.col(n)
        if c == (255, 0, 255): c = (130, 110, 90)
        for (nx, ny, nz), corners in FACES:
            if (x + nx, y + ny, z + nz) in blocks: continue          # 가려진 면
            pts = [cam(x + a - 0.0, y + b - draft, z + cc - zc) for a, b, cc in corners]
            depth = sum(p[2] for p in pts) / 4
            k = 0.62 + 0.38 * abs(nx * L[0] + ny * L[1] + nz * L[2])
            col = tuple(int(v * k) for v in c)
            polys.append((depth, pts, col))
    xs = [p[0] for _, pts, _ in polys for p in pts]; ys = [p[1] for _, pts, _ in polys for p in pts]
    minx, maxx, miny, maxy = min(xs), max(xs), min(min(ys), 0.0), max(ys)
    pad = 4
    W, H = int((maxx - minx) * PPB) + pad * 2 + 1, int((maxy - miny) * PPB) + pad * 2 + 1
    im = Image.new("RGBA", (W, H), (0, 0, 0, 0)); dr = ImageDraw.Draw(im)
    for depth, pts, col in sorted(polys, key=lambda t: t[0]):     # 뒤에서 앞으로
        xy = [((p[0] - minx) * PPB + pad, (maxy - p[1]) * PPB + pad) for p in pts]
        dr.polygon(xy, fill=col + (255,), outline=tuple(max(0, v - 28) for v in col) + (255,))
    im.save(os.path.join(SRC, "ship_" + key + ".png"))
    ground = int(round((0.0 - miny) * PPB)) + pad                  # 물선(원점) 높이: 그림 아래에서
    ys_top = max(b[1] for b in blocks) + 1 - draft
    chart["ship_" + key] = {"id": "ship_" + key, "ground": ground, "top": ys_top, "w": max(zs) - min(zs) + 1}


for _k in ("sailboat", "galleon", "turtle_ship", "caleuche"):
    _ship_png(_k)
    TIER["ship_" + _k] = "SHIP"
TK["SHIP"] = ("배", (40, 90, 160))
_old_name = name
def name(i):
    return SHIP_NAMES.get(i) or _old_name(i)


all_ids = [i for i in chart if i != "steve"]
SEA = {"umibozu", "kraken", "aspidochelone"}   # 배와 나란히 보는 바다 괴물
normal = [i for i in all_ids if TIER.get(i) == "NORMAL"]
elite = [i for i in all_ids if TIER.get(i) == "ELITE" and i not in SEA]
_G = json.load(open(os.path.join(ROOT, "tools/sheet/grades.json"), encoding="utf-8"))
beasts = [i for i in all_ids if _G.get(i) == "동물"]
upper = [i for i in all_ids if TIER.get(i) == "UPPER_ELITE" and i not in SEA]
mid = [i for i in all_ids if TIER.get(i) == "MIDBOSS" and i not in SEA]
big = [i for i in all_ids if TIER.get(i) in ("GUARDIAN", "GOD")]
sea = [i for i in all_ids if i in SEA or TIER.get(i) == "SHIP"]
MAXW = 2600
panels = [panel("일반급", normal, 2.0, MAXW),
          panel("엘리트급", elite, 2.0, MAXW),
          panel("동물·생물", beasts, 2.0, MAXW),
          panel("상급 엘리트", upper, 2.0, MAXW),
          panel("중간보스", mid, 1.0, MAXW),
          panel("사방신급 · 신급", big, 0.5, MAXW),
          panel("배와 바다 괴물: 돛단배 · 범선 · 거북선 · 칼레우체 · 우미보즈 · 크라켄 · 아스피도켈론", sea, 0.5, MAXW)]
W = max(p.width for p in panels) + 40
title_h = 90
final = Image.new("RGB", (W, title_h + sum(p.height + 30 for p in panels)), (255, 255, 255))
d = ImageDraw.Draw(final)
d.text((20, 18), "설화 속 동물들 — 스티브와 크기 비교", font=f_title, fill=(20, 20, 40))
d.text((W - 900, 20), "모델을 게임 배율 그대로 렌더 · 판마다 확대 배율이 다름 (눈금 = 블록)", font=f_small, fill=(110, 110, 120))
d.text((W - 900, 46), "아스피도켈론은 등의 섬(블록) 빼고 몸만 · 배는 옆에서 본 모습(물선 아래는 잠긴 부분) · 이무기는 머리를 쳐든 자세", font=f_small, fill=(110, 110, 120))
y = title_h
for p in panels:
    final.paste(p, (20, y), p); y += p.height + 30
final.save(OUT)
print(OUT, final.size)
