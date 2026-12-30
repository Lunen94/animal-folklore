# 몬스터 크기 비교 그림 (build.py가 불러 씀). 히트박스(폭 × 높이, SCALE 속성 반영)를 사람(0.6 × 1.8)과 나란히 그린다.
import math
import os

import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
from matplotlib import font_manager
from matplotlib.patches import Rectangle

_HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(_HERE, "size")
for _f in ("/usr/share/fonts/opentype/noto/NotoSansCJK-Regular.ttc", "/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc"):
    if os.path.exists(_f):
        font_manager.fontManager.addfont(_f)
plt.rcParams["font.family"] = "Noto Sans CJK JP"
plt.rcParams["axes.unicode_minus"] = False

EDGE = {None: "#333333", "신급": "#7B4FA0", "사방신급": "#C0392B", "중간보스급": "#D9822B", "상급 엘리트급": "#C9A400",
        "엘리트급": "#B8A04A", "일반급": "#6B7B8C", "동물": "#4E8A3A"}
FILL = {None: "#DDDDDD", "신급": "#E8D5F5", "사방신급": "#F8D7DA", "중간보스급": "#FFE5CC", "상급 엘리트급": "#FFEFB0",
        "엘리트급": "#FFF8DA", "일반급": "#EEF1F4", "동물": "#E2F0D9"}
PLAYER = ("사람 (플레이어)", 0.6, 1.8)


# 판정 상자를 여러 개 쓰는 거대 보스: 본체 상자는 머리·몸통 하나뿐이라 실제 몸(길이·날개 폭 × 높이)으로 그린다.
BODY = {"azure_dragon": (77.0, 5.8), "vermilion_bird": (46.0, 5.4), "white_tiger": (35.0, 15.0), "black_tortoise": (34.0, 18.0), "nidhogg": (77.0, 14.4), "qilin": (11.0, 7.0),
        "luwu": (10.0, 8.0), "qiongqi": (16.0, 8.0), "taotie": (9.0, 8.0), "bifang": (8.0, 8.0), "fenrir": (15.0, 7.0), "taowu": (18.0, 6.0),   # 2026-12-24 줄인 크기
        "imugi": (24.0, 2.0), "divine_dragon": (30.0, 4.0)}


def _raiju_wolf():
    """라이주 늑대 형태: RaijuEntity의 WOLF_SCALE × 늑대 판정(1.0 × 1.05)."""
    import re
    src = os.path.join(_HERE, "..", "..", "src/main/java/com/example/animalfolklore/entity/RaijuEntity.java")
    m = re.search(r"WOLF_SCALE = ([0-9.]+)", open(src, encoding="utf-8").read())
    k = float(m.group(1)) if m else 5.2
    return round(1.0 * k, 2), round(1.05 * k, 2)


# 모습이 바뀌는 몹: 바뀐 뒤 모습을 따로 한 칸 더 그린다.
FORMS = {"raiju": ("라이주 (늑대)", _raiju_wolf)}


def size_of(e):
    if e["id"] in BODY:
        return BODY[e["id"]]
    s = e["attrs"].get("SCALE", 1.0)
    return round(e["w"] * s, 2), round(e["h"] * s, 2)


def _draw(mobs, grade, title, path):
    """mobs: [(이름, 폭, 높이, 등급)] 큰 순서. 맨 앞에 사람을 세운다."""
    items = [(PLAYER[0], PLAYER[1], PLAYER[2], None)] + mobs
    gap = 0.8
    xs, x = [], 0.0
    for _, w, h, _g in items:
        xs.append(x)
        x += max(w, 0.6) + gap
    total_w = x - gap
    max_h = max(h for _, _, h, _ in items)
    # 그림 크기: 블록 단위를 화면 비율 그대로 (1블록 = 같은 길이)
    unit = min(0.55, 13.0 / max(total_w, 1), 6.0 / max(max_h, 1))
    unit = max(unit, 0.12)
    fw, fh = max(total_w * unit + 1.6, 6.0), max_h * unit + 2.6
    fig, ax = plt.subplots(figsize=(fw, fh), dpi=110)
    for (name, w, h, g), x0 in zip(items, xs):
        if g is None:   # 사람: 회색 실루엣
            ax.add_patch(Rectangle((x0, 0), w, h, facecolor="#3A7BD5", edgecolor="#1F4F99", lw=1.2, alpha=0.85, zorder=3))
            ax.add_patch(Rectangle((x0 + 0.1, h - 0.5), 0.4, 0.4, facecolor="#F2C9A0", edgecolor="#1F4F99", lw=0.8, zorder=4))
        else:
            ax.add_patch(Rectangle((x0, 0), w, h, facecolor=FILL[g], edgecolor=EDGE[g], lw=1.4, zorder=3))
        ax.text(x0 + w / 2, h + max_h * 0.015, f"{h:g}", ha="center", va="bottom", fontsize=7, color="#444", zorder=5)
    # 사람 키 기준선
    ax.axhline(1.8, color="#3A7BD5", lw=0.8, ls="--", zorder=2)
    ax.set_xlim(-0.6, total_w + 0.6)
    ax.set_ylim(0, max_h * 1.1 + 0.3)
    ax.set_aspect("equal")
    ax.set_xticks([xs[i] + max(items[i][1], 0.6) / 2 for i in range(len(items))])
    rot = 0 if len(items) <= 8 else 60
    ax.set_xticklabels([it[0] for it in items], rotation=rot, ha="right" if rot else "center", fontsize=8)
    step = 1 if max_h <= 6 else 2 if max_h <= 12 else 5
    ax.set_yticks([i * step for i in range(int(max_h * 1.1 / step) + 2)])
    ax.tick_params(axis="y", labelsize=7)
    ax.set_ylabel("높이 (블록)", fontsize=8)
    ax.grid(axis="y", color="#DDD", lw=0.5, zorder=0)
    for s in ("top", "right"):
        ax.spines[s].set_visible(False)
    ax.set_title(title, fontsize=11, loc="left", color=EDGE.get(grade, "#333"), fontweight="bold")
    fig.tight_layout()
    fig.savefig(path, facecolor="white", bbox_inches="tight", pad_inches=0.15)
    plt.close(fig)


def _draw_rows(mobs, grade, title, path):
    """몸이 아주 긴 것이 섞인 무리: 한 줄에 하나씩, 옆에서 본 모습(길이 × 높이)을 같은 축척으로. 줄마다 왼쪽에 사람."""
    gap = 1.2
    max_w = max(w for _, w, _, _ in mobs)
    left = 1.6   # 사람 자리
    unit = min(0.5, 13.0 / (max_w + left + 1))
    ys, y = [], 0.0
    for _, _, h, _ in reversed(mobs):
        ys.append(y)
        y += max(h, 1.8) + gap
    ys.reverse()
    total_h = y - gap
    fig, ax = plt.subplots(figsize=((max_w + left + 1) * unit + 2.2, total_h * unit + 0.9), dpi=110)
    for (name, w, h, g), y0 in zip(mobs, ys):
        ax.add_patch(Rectangle((0, y0), 0.6, 1.8, facecolor="#3A7BD5", edgecolor="#1F4F99", lw=1.0, zorder=3))
        ax.add_patch(Rectangle((left, y0), w, h, facecolor=FILL[g], edgecolor=EDGE[g], lw=1.4, zorder=3))
        ax.text(-0.4, y0 + max(h, 1.8) / 2, name, ha="right", va="center", fontsize=9, fontweight="bold", color=EDGE[g])
        ax.text(left + w + 0.3, y0 + h / 2, f"{w:g} × {h:g}", ha="left", va="center", fontsize=8, color="#444")
        ax.axhline(y0, color="#EEE", lw=0.5, zorder=0)
    ax.set_xlim(-0.2, max_w + left + 4)
    ax.set_ylim(-0.3, total_h + 0.3)
    ax.set_aspect("equal")
    ax.set_yticks([])
    ax.set_xticks([left + i * 5 for i in range(int(max_w // 5) + 1)])
    ax.set_xticklabels([f"{i * 5}" for i in range(int(max_w // 5) + 1)], fontsize=7)
    ax.set_xlabel("길이 (블록) · 줄마다 왼쪽 파란 기둥이 사람(0.6 × 1.8)", fontsize=8)
    for sp in ("top", "right", "left"):
        ax.spines[sp].set_visible(False)
    ax.set_title(title, fontsize=11, loc="left", color=EDGE.get(grade, "#333"), fontweight="bold")
    fig.savefig(path, facecolor="white", bbox_inches="tight", pad_inches=0.15)
    plt.close(fig)


def make(order, ents, grade_of):
    """등급별(많으면 나눠서) 그림 파일 경로 목록 [(제목, 경로)]."""
    os.makedirs(OUT, exist_ok=True)
    for f in os.listdir(OUT):
        os.remove(os.path.join(OUT, f))
    rows = []
    for mid in order:
        w, h = size_of(ents[mid])
        rows.append((ents[mid]["name"] + ("*" if mid in BODY else ""), w, h, grade_of(mid)))
        if mid in FORMS:
            fw, fh = FORMS[mid][1]()
            rows.append((FORMS[mid][0], fw, fh, grade_of(mid)))
    out = []
    # 1) 전체에서 가장 큰 15종
    top = sorted(rows, key=lambda r: -(r[2] * max(r[1], 1)))[:15]
    top.sort(key=lambda r: -(r[1] * r[2]))
    p = os.path.join(OUT, "00_top.png")
    _draw_rows(top, None, "가장 큰 몬스터 15종 — 옆에서 본 크기 (*는 몸길이·날개 폭)", p)
    out.append(p)
    grades = ["신급", "사방신급", "중간보스급", "상급 엘리트급", "엘리트급", "일반급", "동물"]
    n = 1
    for g in grades:
        mobs = sorted([r for r in rows if r[3] == g], key=lambda r: -r[2])
        chunk = 20
        parts = max(1, math.ceil(len(mobs) / chunk))
        for i in range(parts):
            part = mobs[i * chunk:(i + 1) * chunk]
            t = f"{g} ({len(mobs)}종)" + (f" — {i + 1}/{parts}" if parts > 1 else "")
            p = os.path.join(OUT, f"{n:02d}_{g}_{i + 1}.png")
            (_draw_rows if max(r[1] for r in part) > 15 else _draw)(part, g, t, p)
            out.append(p)
            n += 1
    return out


def stack(paths, name="크기비교.png"):
    """그림들을 세로로 이어 붙인 한 장."""
    from PIL import Image
    ims = [Image.open(p).convert("RGB") for p in paths]
    W = max(i.width for i in ims)
    H = sum(i.height + 30 for i in ims)
    out = Image.new("RGB", (W, H), "white")
    y = 0
    for i in ims:
        out.paste(i, (0, y))
        y += i.height + 30
    p = os.path.join(OUT, name)
    out.save(p, optimize=True)
    return p
