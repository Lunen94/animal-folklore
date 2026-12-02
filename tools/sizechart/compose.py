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
            for txt, fnt, c in ((name(i), f_name, (30, 30, 30)), (label, f_small, col), (f"높이 {e['top']:.1f}", f_small, (100, 100, 100))):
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

all_ids = [i for i in chart if i != "steve"]
BIG_ELITE = {"umibozu"}   # 엘리트지만 몸집이 커서 큰 판에
normal = [i for i in all_ids if TIER.get(i) == "NORMAL"]
elite = [i for i in all_ids if TIER.get(i) == "ELITE" and i not in BIG_ELITE]
_G = json.load(open(os.path.join(ROOT, "tools/sheet/grades.json"), encoding="utf-8"))
beasts = [i for i in all_ids if _G.get(i) == "동물"]
upper = [i for i in all_ids if TIER.get(i) == "UPPER_ELITE"]
HUGE_MID = {"kraken", "aspidochelone"}   # 중간보스지만 아주 커서 큰 판에
mid = [i for i in all_ids if TIER.get(i) == "MIDBOSS" and i not in HUGE_MID]
big = [i for i in all_ids if TIER.get(i) in ("GUARDIAN", "GOD") or i in BIG_ELITE or i in HUGE_MID]
MAXW = 2600
panels = [panel("일반급", normal, 2.0, MAXW),
          panel("엘리트급", elite, 2.0, MAXW),
          panel("동물·생물", beasts, 2.0, MAXW),
          panel("상급 엘리트", upper, 2.0, MAXW),
          panel("중간보스", mid, 1.0, MAXW),
          panel("큰 몹: 우미보즈 · 크라켄 · 아스피도켈론 · 사방신급 · 신급", big, 0.5, MAXW)]
W = max(p.width for p in panels) + 40
title_h = 90
final = Image.new("RGB", (W, title_h + sum(p.height + 30 for p in panels)), (255, 255, 255))
d = ImageDraw.Draw(final)
d.text((20, 18), "설화 속 동물들 — 스티브와 크기 비교", font=f_title, fill=(20, 20, 40))
d.text((W - 900, 20), "모델을 게임 배율 그대로 렌더 · 판마다 확대 배율이 다름 (눈금 = 블록)", font=f_small, fill=(110, 110, 120))
d.text((W - 900, 46), "아스피도켈론은 등의 섬(블록) 빼고 몸만 · 칼레우체(배)는 빠짐 · 이무기는 머리를 쳐든 자세", font=f_small, fill=(110, 110, 120))
y = title_h
for p in panels:
    final.paste(p, (20, y), p); y += p.height + 30
final.save(OUT)
print(OUT, final.size)
