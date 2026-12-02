# 멸종·설화 동물 (백록·불개·글립토돈·스텔러바다소 …): 모델 상자 표(AncientShapes.java) + 몸 텍스처 + 아이템 + 루트 + 출현 + 조리법 + 번역
# 실행: python3 tools/ancient_gen.py  (저장소 루트에서)
# 모델 상자의 크기·위치와 텍스처 UV를 이 파일 한 곳에서 정해, 자바 모델(AncientModel)과 텍스처가 늘 맞게 한다.
import json, math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from sea_gen import A, D, NS, Tex, faces, mix, wjson, save_item, outline, egg, icon

JAVA = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "java", "com", "example", "animalfolklore", "ancient", "client", "AncientShapes.java")


# ------------------------------------------------------------------ 모델 상자
def P(name, parent, pivot, origin, size, rot=(0, 0, 0), mirror=False):
    return dict(name=name, parent=parent, pivot=pivot, origin=origin, size=size, rot=rot, mirror=mirror)


def legs4(lw, lh, x, zf, zb, top):
    out = []
    for i, (sx, sz) in enumerate(((-x, zf), (x, zf), (-x, zb), (x, zb))):
        out.append(P(f"leg{i}", "", (sx, top, sz), (-lw / 2, 0, -lw / 2), (lw, lh, lw), mirror=sx > 0))
    return out


def baekrok():
    p = [P("body", "", (0, 9, 0), (-4, -4, -8), (8, 8, 16)),
         P("neck", "body", (0, -2, -7), (-2, -9, -2), (4, 10, 4), (0.35, 0, 0)),
         P("tail", "body", (0, -3, 8), (-1, 0, 0), (2, 3, 2), (0.3, 0, 0)),
         P("head", "", (0, -1, -10), (-2.5, -3, -4), (5, 5, 5)),
         P("snout", "head", (0, 0, -4), (-1.5, -1, -3), (3, 3, 3)),
         P("ear_r", "head", (-2.5, -2.5, 0), (-2, -0.5, -1), (2, 1, 2), (0, 0, 0.4)),
         P("ear_l", "head", (2.5, -2.5, 0), (0, -0.5, -1), (2, 1, 2), (0, 0, -0.4), True)]
    for side, sx, rz in (("r", -1.5, -0.35), ("l", 1.5, 0.35)):
        p += [P(f"antler_{side}", "head", (sx, -3, -0.5), (-0.5, -6, -0.5), (1, 6, 1), (-0.3, 0, rz)),
              P(f"tine_{side}1", f"antler_{side}", (0, -3, 0), (-0.5, -3, -0.5), (1, 3, 1), (0.8, 0, 0)),
              P(f"tine_{side}2", f"antler_{side}", (0, -6, 0), (-0.5, -2, -0.5), (1, 2, 1), (0, 0, rz * 1.5))]
    return p + legs4(3, 11, 2.5, -6, 6, 13), 11


def bulgae():
    p = [P("body", "", (0, 12, 0), (-3, -3, -7), (6, 7, 14)),
         P("mane", "body", (0, 0, 0), (-4, -4.5, -8), (8, 8, 6)),
         P("tail", "body", (0, -2, 7), (-1.5, -1.5, 0), (3, 3, 9), (0.5, 0, 0)),
         P("head", "", (0, 10, -7), (-3, -3, -4), (6, 6, 5)),
         P("snout", "head", (0, 1, -4), (-1.5, -1, -3), (3, 3, 3)),
         P("ear_r", "head", (-2, -3, -1), (-1, -3, 0), (2, 3, 1)),
         P("ear_l", "head", (2, -3, -1), (-1, -3, 0), (2, 3, 1), mirror=True)]
    return p + legs4(3, 8, 2, -5, 5, 16), 8


def glyptodon():
    p = [P("body", "", (0, 15, 0), (-6, -5, -9), (12, 9, 18)),
         P("shell", "body", (0, 0, 0), (-7, -7, -10), (14, 8, 20)),
         P("shell_top", "body", (0, 0, 0), (-5, -9, -8), (10, 2, 16)),
         P("tail", "body", (0, 0, 9), (-2, -2, 0), (4, 4, 9), (-0.25, 0, 0)),
         P("head", "", (0, 16, -9), (-2.5, -2, -4), (5, 4, 4)),
         P("helm", "head", (0, 0, 0), (-3, -3, -3.5), (6, 2, 4)),
         P("snout", "head", (0, 0, -4), (-1.5, -0.5, -2), (3, 3, 2))]
    return p + legs4(4, 5, 4, -6, 6, 19), 5


def steller():
    p = [P("body", "", (0, 18, 0), (-6, -5, -10), (12, 10, 20)),
         P("rear", "body", (0, 0, 10), (-5, -4, 0), (10, 8, 10)),
         P("fluke", "rear", (0, 0, 10), (-8, -1, 0), (16, 2, 5)),
         P("flipper_r", "body", (-6, 3, -6), (-5, 0, -1.5), (5, 1, 3), (0, 0, -0.5)),
         P("flipper_l", "body", (6, 3, -6), (0, 0, -1.5), (5, 1, 3), (0, 0, 0.5), True),
         P("head", "", (0, 18, -10), (-3.5, -3, -6), (7, 6, 6)),
         P("snout", "head", (0, 0.5, -6), (-3, -1.5, -3), (6, 5, 3))]
    return p, 0


def mammoth():
    p = [P("body", "", (0, 8, 0), (-7, -7, -10), (14, 14, 20)),
         P("hump", "body", (0, 0, 0), (-5, -10, -9), (10, 4, 10)),
         P("skirt", "body", (0, 0, 0), (-7.5, 5, -9.5), (15, 4, 19)),
         P("tail", "body", (0, -4, 10), (-1, 0, 0), (2, 6, 2), (0.3, 0, 0)),
         P("head", "", (0, 4, -10), (-5, -5, -7), (10, 11, 7)),
         P("dome", "head", (0, 0, 0), (-4, -8, -6), (8, 3, 6)),
         P("ear_r", "head", (-5, -2, -2), (-1, 0, -1.5), (1, 4, 3)),
         P("ear_l", "head", (5, -2, -2), (0, 0, -1.5), (1, 4, 3), mirror=True),
         P("trunk1", "head", (0, 5, -6), (-2, 0, -2), (4, 7, 4), (0.15, 0, 0)),
         P("trunk2", "trunk1", (0, 7, 0), (-1.5, 0, -1.5), (3, 6, 3), (-0.5, 0, 0)),
         P("tusk_r", "head", (-3, 4, -6), (-1, -1, -8), (2, 2, 8), (0.6, 0.25, 0)),
         P("tusk_r2", "tusk_r", (0, 0, -8), (-1, -1, -6), (2, 2, 6), (-1.2, 0, 0)),
         P("tusk_l", "head", (3, 4, -6), (-1, -1, -8), (2, 2, 8), (0.6, -0.25, 0), True),
         P("tusk_l2", "tusk_l", (0, 0, -8), (-1, -1, -6), (2, 2, 6), (-1.2, 0, 0), True)]
    return p + legs4(5, 9, 4, -6, 6, 15), 9


def aurochs():
    p = [P("body", "", (0, 8, 0), (-6, -5, -9), (12, 10, 18)),
         P("hump", "body", (0, 0, 0), (-5, -7, -8), (10, 3, 7)),
         P("tail", "body", (0, -4, 9), (-1, 0, 0), (2, 9, 2), (0.15, 0, 0)),
         P("head", "", (0, 5, -9), (-4, -3, -6), (8, 8, 6)),
         P("snout", "head", (0, 3, -6), (-3, -1, -2), (6, 4, 2)),
         P("ear_r", "head", (-4, -1, -3), (-3, 0, -1), (3, 1, 2)),
         P("ear_l", "head", (4, -1, -3), (0, 0, -1), (3, 1, 2), mirror=True),
         P("horn_r", "head", (-4, -2, -3), (-5, -1, -1), (5, 2, 2), (0, 0.3, 0.3)),
         P("horn_r2", "horn_r", (-5, 0, 0), (-1, -5, -1), (2, 5, 2), (0.6, 0, 0)),
         P("horn_l", "head", (4, -2, -3), (0, -1, -1), (5, 2, 2), (0, -0.3, -0.3), True),
         P("horn_l2", "horn_l", (5, 0, 0), (-1, -5, -1), (2, 5, 2), (0.6, 0, 0), True)]
    return p + legs4(4, 11, 4, -6, 6, 13), 11


def entelodon():
    p = [P("body", "", (0, 10, 0), (-5, -5, -8), (10, 10, 16)),
         P("hump", "body", (0, 0, 0), (-4, -7, -8), (8, 3, 8)),
         P("tail", "body", (0, -3, 8), (-0.5, 0, 0), (1, 5, 1), (0.3, 0, 0)),
         P("head", "", (0, 8, -8), (-4, -4, -9), (8, 8, 9)),
         P("jaw", "head", (0, 4, -1), (-3.5, 0, -8), (7, 3, 8)),
         P("flange_r", "head", (-4, 2, -6), (-1, 0, -1.5), (1, 4, 3)),
         P("flange_l", "head", (4, 2, -6), (0, 0, -1.5), (1, 4, 3), mirror=True),
         P("tusk_r", "head", (-2.5, 4, -8.5), (-0.5, -1, -0.5), (1, 3, 1)),
         P("tusk_l", "head", (2.5, 4, -8.5), (-0.5, -1, -0.5), (1, 3, 1), mirror=True),
         P("ear_r", "head", (-3, -4, -1), (-1, -3, 0), (2, 3, 1)),
         P("ear_l", "head", (3, -4, -1), (-1, -3, 0), (2, 3, 1), mirror=True)]
    return p + legs4(3, 9, 3, -5, 5, 15), 9


def irish_elk():
    p = [P("body", "", (0, 8, 0), (-5, -5, -9), (10, 10, 18)),
         P("neck", "body", (0, -3, -8), (-2.5, -9, -2.5), (5, 10, 5), (0.4, 0, 0)),
         P("tail", "body", (0, -4, 9), (-1, 0, 0), (2, 3, 2), (0.3, 0, 0)),
         P("head", "", (0, -3, -11.5), (-2.5, -3, -5), (5, 5, 6)),
         P("snout", "head", (0, 0, -5), (-2, -1, -3), (4, 3, 3)),
         P("ear_r", "head", (-2.5, -2.5, -1), (-2, -0.5, -1), (2, 1, 2), (0, 0, 0.4)),
         P("ear_l", "head", (2.5, -2.5, -1), (0, -0.5, -1), (2, 1, 2), (0, 0, -0.4), True),
         P("antler_r", "head", (-2, -3, -1), (-7, -0.5, -0.5), (7, 1, 1), (0, 0, 0.25)),
         P("palm_r", "antler_r", (-7, 0, 0), (-7, -7, -0.5), (8, 7, 1), (-1.0, 0, 0.2)),
         P("tine_r", "palm_r", (-7, -7, 0), (-0.5, -3, -0.5), (1, 3, 1), (0, 0, -0.3)),
         P("antler_l", "head", (2, -3, -1), (0, -0.5, -0.5), (7, 1, 1), (0, 0, -0.25), True),
         P("palm_l", "antler_l", (7, 0, 0), (-1, -7, -0.5), (8, 7, 1), (-1.0, 0, -0.2), True),
         P("tine_l", "palm_l", (7, -7, 0), (-0.5, -3, -0.5), (1, 3, 1), (0, 0, 0.3), True)]
    return p + legs4(3, 11, 3, -7, 7, 13), 11


def moa():
    p = [P("body", "", (0, 10, 0), (-4, -4, -6), (8, 8, 12)),
         P("neck", "body", (0, -2, -5), (-1.5, -12, -1.5), (3, 13, 3), (0.15, 0, 0)),
         P("tail", "body", (0, -2, 6), (-3, 0, 0), (6, 4, 4), (-0.4, 0, 0)),
         P("head", "", (0, -4, -7), (-2, -2, -4), (4, 3, 5)),
         P("beak", "head", (0, 0.5, -4), (-1, -0.5, -3), (2, 2, 3)),
         P("legR", "", (-2.5, 14, 0), (-1.5, 0, -1.5), (3, 10, 3)),
         P("legL", "", (2.5, 14, 0), (-1.5, 0, -1.5), (3, 10, 3), mirror=True),
         P("foot_r", "legR", (0, 10, 0), (-2, -1, -3), (4, 1, 4)),
         P("foot_l", "legL", (0, 10, 0), (-2, -1, -3), (4, 1, 4), mirror=True)]
    return p, 10


def dodo():
    p = [P("body", "", (0, 16, 0), (-4, -4, -5), (8, 8, 10)),
         P("neck", "body", (0, -3, -4), (-2, -4, -2), (4, 4, 3)),
         P("wing_r", "body", (-4, -2, -1), (-1, 0, -2), (1, 4, 5)),
         P("wing_l", "body", (4, -2, -1), (0, 0, -2), (1, 4, 5), mirror=True),
         P("tail", "body", (0, -3, 5), (-2, -2, 0), (4, 4, 2), (0.5, 0, 0)),
         P("head", "", (0, 10, -6), (-2.5, -4, -3), (5, 5, 4)),
         P("beak", "head", (0, -1, -3), (-1.5, -1, -4), (3, 3, 4)),
         P("hook", "beak", (0, 1, -4), (-1, -0.5, -1), (2, 2, 1)),
         P("legR", "", (-2, 20, 0), (-1, 0, -1), (2, 4, 2)),
         P("legL", "", (2, 20, 0), (-1, 0, -1), (2, 4, 2), mirror=True)]
    return p, 4


def ammonite():
    p = [P("shell", "", (0, 19, 0), (-2, -5, -2), (4, 9, 9)),
         P("coil", "shell", (0, 0, 0), (-2.5, -3, 0), (5, 5, 5)),
         P("head", "", (0, 20, -2), (-2.5, -2, -3), (5, 5, 3))]
    for i, (x, y) in enumerate(((-1.5, -1), (0, -1.5), (1.5, -1), (-1.5, 1), (0, 1.5), (1.5, 1))):
        p.append(P(f"tentacle{i}", "head", (x, y + 0.5, -3), (-0.5, -0.5, -5), (1, 1, 5), (y * 0.06, x * 0.08, 0)))
    return p, 0


def trilobite():
    p = [P("body", "", (0, 23, 0), (-3, -1.5, -4), (6, 2, 9)),
         P("pygidium", "body", (0, 0, 5), (-2.5, -1, 0), (5, 1, 3)),
         P("head", "", (0, 23, -4), (-4, -1.5, -4), (8, 2, 4)),
         P("antenna_r", "head", (-1.5, -0.5, -4), (-0.5, -0.5, -4), (1, 1, 4), (0, 0.4, 0)),
         P("antenna_l", "head", (1.5, -0.5, -4), (-0.5, -0.5, -4), (1, 1, 4), (0, -0.4, 0), True)]
    return p, 0


def horse():
    p = [P("body", "", (0, 8, 0), (-4, -4, -9), (8, 8, 18)),
         P("neck", "body", (0, -2, -8), (-2, -10, -2), (4, 10, 5), (0.5, 0, 0)),
         P("mane", "neck", (0, 0, 0), (-1, -10, 2.5), (2, 10, 1)),
         P("tail", "body", (0, -3, 9), (-1.5, 0, 0), (3, 10, 3), (0.3, 0, 0)),
         P("head", "", (0, -2.5, -12.5), (-2.5, -2, -7), (5, 5, 7)),
         P("ear_r", "head", (-1.5, -2, -1), (-0.5, -2, -0.5), (1, 2, 1)),
         P("ear_l", "head", (1.5, -2, -1), (-0.5, -2, -0.5), (1, 2, 1), mirror=True)]
    return p + legs4(3, 12, 2.5, -7, 7, 12), 12


def hawk():
    p = [P("body", "", (0, 16, 0), (-3, -3, -5), (6, 6, 10)),
         P("wing_r", "body", (-3, -2, -2), (-12, 0, -3), (12, 1, 8)),
         P("wing_l", "body", (3, -2, -2), (0, 0, -3), (12, 1, 8), mirror=True),
         P("tail", "body", (0, -2, 5), (-3, 0, 0), (6, 1, 6)),
         P("head", "", (0, 13, -5), (-2.5, -3, -4), (5, 5, 4)),
         P("beak", "head", (0, -0.5, -4), (-1, -1, -2), (2, 2, 2)),
         P("legR", "", (-1.5, 19, 0), (-0.5, 0, -0.5), (1, 5, 1)),
         P("legL", "", (1.5, 19, 0), (-0.5, 0, -0.5), (1, 5, 1), mirror=True)]
    return p, 5


def seal():
    p = [P("body", "", (0, 20, 0), (-5, -4, -8), (10, 8, 16)),
         P("flipper_r", "body", (-5, 2, -4), (-4, 0, -1.5), (4, 1, 3), (0, 0, -0.3)),
         P("flipper_l", "body", (5, 2, -4), (0, 0, -1.5), (4, 1, 3), (0, 0, 0.3), True),
         P("fluke", "body", (0, 1, 8), (-4, -0.5, 0), (8, 1, 4)),
         P("head", "", (0, 18, -8), (-3.5, -3, -6), (7, 6, 6)),
         P("snout", "head", (0, 1, -6), (-2, -1, -2), (4, 3, 2))]
    return p, 0


def insect():
    p = [P("body", "", (0, 20, 0), (-2, -2, -2), (4, 4, 5)),
         P("wing_r", "body", (-1, -2, 0), (-5, 0, -1), (5, 1, 4), (0, 0, 0.3)),
         P("wing_l", "body", (1, -2, 0), (0, 0, -1), (5, 1, 4), (0, 0, -0.3), True),
         P("head", "", (0, 20, -2), (-2, -2, -3), (4, 4, 3))]
    return p, 0


SHAPES = {"baekrok": baekrok, "bulgae": bulgae, "glyptodon": glyptodon, "steller_sea_cow": steller,
          "mammoth": mammoth, "aurochs": aurochs, "entelodon": entelodon, "irish_elk": irish_elk,
          "moa": moa, "dodo": dodo, "ammonite": ammonite, "trilobite": trilobite,
          "loki_mare": horse, "svadilfari": horse, "loki_hawk": hawk, "loki_seal": seal, "loki_fly": insect}


def allocate(parts, tw=128):
    """선반 채우기: 상자마다 UV 자리 (폭 2(w+d), 높이 h+d)."""
    order = sorted(range(len(parts)), key=lambda i: -(parts[i]["size"][1] + parts[i]["size"][2]))
    x = y = shelf = 0
    for i in order:
        w, h, d = parts[i]["size"]
        fw, fh = 2 * (w + d), h + d
        if x + fw > tw:
            x, y, shelf = 0, y + shelf, 0
        parts[i]["uv"] = (x, y)
        x += fw
        shelf = max(shelf, fh)
    th = y + shelf
    return tw, (64 if th <= 64 else 128 if th <= 128 else 256)


def f(v):
    return f"{float(v)}f"


def write_java(shapes):
    out = ["package com.example.animalfolklore.ancient.client;", "",
           "/** 자동 생성: tools/ancient_gen.py (손으로 고치지 말 것). 상자: 이름, 부모, 회전축, 상자 시작점, 크기, UV, 회전, 좌우 뒤집기. */",
           "final class AncientShapes {", "    private AncientShapes() {}", "",
           "    record P(String name, String parent, float px, float py, float pz, float x, float y, float z, int w, int h, int d, int u, int v, float rx, float ry, float rz, boolean mirror) {}",
           "", "    record Shape(int texW, int texH, float legLen, P[] parts) {}", ""]
    for kind, (parts, tw, th, leg) in shapes.items():
        out.append(f"    static final Shape {kind.upper()} = new Shape({tw}, {th}, {f(leg)}, new P[]{{")
        for q in parts:
            (px, py, pz), (x, y, z), (w, h, d), (rx, ry, rz), (u, v) = q["pivot"], q["origin"], q["size"], q["rot"], q["uv"]
            out.append(f'            new P("{q["name"]}", "{q["parent"]}", {f(px)}, {f(py)}, {f(pz)}, {f(x)}, {f(y)}, {f(z)}, {w}, {h}, {d}, {u}, {v}, {f(rx)}, {f(ry)}, {f(rz)}, {str(q["mirror"]).lower()}),')
        out.append("    });")
    out += ["", "    static Shape get(String kind) {", "        return switch (kind) {"]
    for kind in shapes:
        out.append(f'            case "{kind}" -> {kind.upper()};')
    out += ['            default -> throw new IllegalArgumentException(kind);', "        };", "    }", "}", ""]
    os.makedirs(os.path.dirname(JAVA), exist_ok=True)
    open(JAVA, "w", encoding="utf-8").write("\n".join(out))


# ------------------------------------------------------------------ 몸 텍스처
PAL = {
    "baekrok": dict(base=(236, 238, 242), dark=(196, 204, 216), belly=(250, 250, 252), eye=(30, 30, 40), nose=(190, 150, 160),
                    hoof=(120, 116, 112), horn=(232, 214, 176), horn_d=(196, 170, 120), inner=(236, 190, 196)),
    "bulgae": dict(base=(70, 22, 18), dark=(36, 10, 10), belly=(110, 40, 24), eye=(255, 236, 90), nose=(20, 8, 8),
                   hoof=(30, 10, 10), flame=(255, 120, 30), flame_l=(255, 214, 80), inner=(200, 70, 30)),
    "glyptodon": dict(base=(120, 98, 76), dark=(78, 60, 46), belly=(150, 128, 104), eye=(20, 16, 14), nose=(60, 44, 36),
                      hoof=(66, 56, 48), shell=(108, 78, 52), shell_d=(70, 48, 30), shell_l=(156, 120, 80)),
    "mammoth": dict(base=(112, 72, 40), dark=(72, 44, 24), belly=(92, 58, 32), eye=(16, 12, 10), nose=(80, 60, 50),
                    hoof=(60, 50, 44), horn=(238, 228, 204), horn_d=(214, 200, 170), light=(150, 100, 60)),
    "aurochs": dict(base=(40, 30, 26), dark=(22, 16, 14), belly=(56, 42, 34), eye=(12, 10, 10), nose=(176, 160, 140),
                    hoof=(30, 26, 24), horn=(226, 214, 186), horn_d=(40, 36, 32), stripe=(170, 140, 100)),
    "entelodon": dict(base=(96, 84, 76), dark=(58, 50, 46), belly=(140, 120, 108), eye=(30, 14, 10), nose=(170, 128, 120),
                      hoof=(52, 44, 40), horn=(230, 220, 196), horn_d=(200, 186, 160), inner=(170, 120, 110)),
    "irish_elk": dict(base=(146, 94, 56), dark=(104, 64, 36), belly=(190, 150, 110), eye=(20, 16, 14), nose=(50, 40, 36),
                      hoof=(54, 44, 38), horn=(214, 196, 160), horn_d=(170, 148, 110), rump=(226, 214, 190), inner=(200, 150, 140)),
    "moa": dict(base=(122, 88, 56), dark=(82, 58, 36), belly=(150, 116, 80), eye=(20, 16, 12), light=(166, 128, 88),
                beak=(206, 196, 164), hoof=(150, 140, 100)),
    "dodo": dict(base=(118, 122, 134), dark=(84, 88, 100), belly=(170, 168, 160), eye=(250, 220, 90), beak=(200, 194, 120),
                 beak_d=(70, 64, 40), face=(226, 222, 206), hoof=(214, 182, 60), tail=(240, 234, 214)),
    "ammonite": dict(base=(226, 210, 170), dark=(150, 112, 70), belly=(240, 228, 200), eye=(16, 16, 16), flesh=(206, 150, 124), flesh_d=(170, 110, 92)),
    "trilobite": dict(base=(96, 84, 72), dark=(58, 50, 44), belly=(130, 118, 100), eye=(30, 30, 24), light=(140, 126, 104)),
    "loki_mare": dict(base=(40, 52, 40), dark=(22, 30, 22), belly=(60, 76, 58), eye=(120, 230, 90), nose=(30, 30, 30), hoof=(26, 26, 26), mane=(150, 200, 60)),
    "svadilfari": dict(base=(110, 104, 98), dark=(70, 66, 62), belly=(150, 144, 136), eye=(20, 20, 20), nose=(60, 56, 52), hoof=(40, 38, 36), mane=(36, 34, 32)),
    "loki_hawk": dict(base=(110, 80, 50), dark=(60, 44, 30), belly=(200, 186, 150), eye=(150, 230, 90), nose=(230, 200, 80), hoof=(230, 200, 80), mane=(40, 70, 40)),
    "loki_seal": dict(base=(90, 96, 92), dark=(50, 56, 54), belly=(150, 150, 140), eye=(140, 230, 90), nose=(40, 40, 40), hoof=(60, 60, 60), mane=(60, 66, 64)),
    "loki_fly": dict(base=(30, 60, 40), dark=(14, 24, 18), belly=(60, 90, 60), eye=(200, 40, 40), nose=(20, 20, 20), hoof=(20, 20, 20), mane=(200, 230, 220)),
    "steller_sea_cow": dict(base=(92, 86, 82), dark=(60, 56, 54), belly=(132, 124, 116), eye=(16, 16, 16), nose=(150, 140, 126),
                            hoof=(70, 66, 62)),
}


def role(name):
    for r in ("beak", "hook", "foot", "wing", "coil", "pygidium", "antenna", "antler", "palm", "tine", "horn", "tusk", "trunk", "dome", "hump", "skirt", "jaw", "flange", "shell_top", "shell", "snout", "head", "helm", "ear", "neck", "mane", "tail", "leg", "fluke", "flipper", "rear", "body"):
        if name.startswith(r):
            return r
    return "body"


def eye_at(k, x, y, w, h):
    """머리 옆면(west/east)의 앞쪽 위에 눈 한 칸."""
    ey = max(1, h // 3)
    if k == "west" and x == w - 2 and y == ey: return True
    if k == "east" and x == 1 and y == ey: return True
    return False


def paint_kind(kind, parts, tw, th):
    T = Tex(tw, th, sum(map(ord, kind)))
    c = PAL[kind]
    for q in parts:
        u, v = q["uv"]
        w, h, d = q["size"]
        r = role(q["name"])
        for k, (x0, y0, fw, fh) in faces(u, v, w, h, d).items():
            for x in range(fw):
                for y in range(fh):
                    col = aurochs_horn(q["name"], k, x, y, fw, fh) if (kind == "aurochs" and r == "horn") else pixel(kind, c, r, k, x, y, fw, fh, T)
                    if col is not None:
                        T.px(x0 + x, y0 + y, col)
    T.img.save(os.path.join(A, "textures", "entity", f"{kind}.png"))


def aurochs_horn(name, k, x, y, w, h):
    """오록스 뿔: 꺾이는 가운데(가로 뿔 끝 ~ 세운 뿔 밑)는 검고 나머지는 흰빛. 가로 뿔은 텍스처 왼쪽(남쪽면은 오른쪽)이 바깥 끝."""
    WHITE, BLACK = (232, 226, 210), (30, 26, 24)
    if name.endswith("2"):                                  # 위로 선 뿔: 아래(꺾인 곳) 검정 → 끝 흰빛
        if k == "bottom": return BLACK
        if k == "top": return WHITE
        return BLACK if y >= h - 2 else mix(WHITE, (210, 200, 180), y / max(1, h))
    if k == "west": return BLACK                            # 바깥 끝 마구리
    if k == "east": return WHITE                            # 머리에 붙는 쪽
    outer = x if k != "south" else w - 1 - x                # 바깥 끝에서 떨어진 칸 수
    return BLACK if outer <= 1 else WHITE


def pixel(kind, c, r, k, x, y, w, h, T):
    rnd = T.rnd.random()
    base, dark, belly = c["base"], c["dark"], c["belly"]
    fur = base if rnd > 0.15 else dark
    if r in ("antler", "palm", "tine", "horn", "tusk"):
        return c.get("horn", base) if (x + y) % 3 else c.get("horn_d", dark)
    if kind == "bulgae":
        if r in ("mane", "tail"):
            # 불꽃: 위·끝으로 갈수록 밝게, 불티 얼룩
            t = (1 - y / max(1, h - 1)) if k not in ("top", "bottom") else (0.8 if k == "top" else 0.2)
            if r == "tail" and k in ("top", "bottom"): t = y / max(1, h - 1)
            col = mix(c["flame"], c["flame_l"], t)
            return mix(col, c["inner"], 0.4) if rnd < 0.2 else col
        if r == "head" and eye_at(k, x, y, w, h): return c["eye"]
        if r == "snout" and k == "north" and y <= 1: return c["nose"]
        if r == "ear" and k == "north": return c["inner"]
        if r == "leg" and y >= h - 2: return c["hoof"]
        if rnd < 0.06: return c["flame"]                      # 털 사이 불씨
        return belly if k == "bottom" else fur
    if kind == "glyptodon":
        if r in ("shell", "shell_top", "helm") or (r == "tail" and k != "bottom"):
            if r == "tail":
                return c["shell_d"] if y % 3 == 0 and k in ("west", "east", "south", "north") or (k == "top" and y % 3 == 0) else c["shell"]
            # 거북 등딱지처럼 작은 육각 판(로제트)
            cx, cy = (x % 4), (y % 4) + (2 if (x // 4) % 2 else 0)
            cy %= 4
            edge = cx == 0 or cy == 0
            if k == "bottom": return c["shell_d"]
            return c["shell_d"] if edge else (c["shell_l"] if cx == 2 and cy == 2 else c["shell"])
        if r == "head" and eye_at(k, x, y, w, h): return c["eye"]
        if r == "snout" and k == "north": return c["nose"]
        if r == "leg":
            return c["hoof"] if y >= h - 1 else (dark if (x + y) % 2 else base)
        return belly if k == "bottom" else fur
    if kind == "steller_sea_cow":
        if r in ("fluke", "flipper"): return dark if rnd > 0.2 else base
        if r == "head" and eye_at(k, x, y, w, h): return c["eye"]
        if r == "snout":
            if k == "north" and rnd < 0.25: return (200, 196, 186)       # 입가의 뻣뻣한 털
            return c["nose"]
        # 나무껍질 같은 거친 가죽: 가로 주름
        if k == "bottom": return belly
        if y % 4 == 0 and rnd < 0.7: return dark
        return mix(base, belly, 0.5) if (k in ("west", "east") and y > h * 0.7) else fur
    if kind == "moa":
        if r == "head" and eye_at(k, x, y, w, h): return c["eye"]
        if r == "beak": return c["beak"]
        if r in ("leg", "foot"): return c["hoof"] if rnd > 0.2 else mix(c["hoof"], dark, 0.4)
        if r == "head": return mix(base, (110, 110, 110), 0.4)
        # 털 같은 깃: 세로로 늘어진 결
        if k in ("west", "east", "north", "south"):
            return c["light"] if (x * 5 + y // 2) % 7 == 0 else (dark if rnd < 0.25 or y % 3 == 2 else base)
        return belly if k == "bottom" else base
    if kind == "dodo":
        if r == "head":
            if eye_at(k, x, y, w, h): return c["eye"]
            if k in ("west", "east") and y >= 1 and ((k == "west" and x >= w - 3) or (k == "east" and x <= 2)): return c["face"]   # 맨살 얼굴
            return base
        if r == "beak": return c["beak"] if not (k in ("west", "east") and y == h - 1) else c["beak_d"]
        if r == "hook": return c["beak_d"]
        if r == "tail": return c["tail"]
        if r == "wing": return dark if (x + y) % 3 == 0 else base
        if r == "leg": return c["hoof"]
        return belly if (k == "bottom" or (k in ("west", "east", "north") and y > h * 0.6)) else (dark if rnd < 0.12 else base)
    if kind == "ammonite":
        if r in ("shell", "coil"):
            if k in ("west", "east"):
                d = math.hypot(x - (w - 1) / 2, y - (h - 1) / 2)
                return c["dark"] if int(d * 1.3) % 2 == 0 else c["base"]      # 감긴 나선
            return c["dark"] if (x if k in ("north", "south") else y) % 2 == 0 else c["base"]   # 가로 늑골
        if r == "head" and eye_at(k, x, y, w, h): return c["eye"]
        if r in ("head", "tentacle"): return c["flesh_d"] if rnd < 0.3 else c["flesh"]
        return base
    if kind == "trilobite":
        if r == "head" and k == "top" and y == 1 and x in (1, 2, w - 3, w - 2): return c["eye"]
        if r == "antenna": return dark
        if k == "bottom": return belly
        if r in ("body", "pygidium"):
            if k == "top":
                axis = abs(x - (w - 1) / 2) < 1.1
                return c["light"] if axis else (dark if y % 2 == 0 else base)
            return dark if (x % 2 == 0) else base
        return c["light"] if (x + y) % 4 == 0 else base
    if kind.startswith("loki_") or kind == "svadilfari":
        if r == "head" and eye_at(k, x, y, w, h): return c["eye"]
        if r in ("beak", "snout") and k == "north": return c["nose"]
        if r == "beak": return c["nose"]
        if r in ("mane",) or (r == "tail" and kind != "loki_hawk" and kind != "loki_seal"): return c["mane"] if rnd > 0.2 else c["dark"]
        if r == "leg" and y >= h - 2: return c["hoof"]
        if r == "leg" and kind == "loki_hawk": return c["hoof"]
        if r == "wing":
            if kind == "loki_fly": return (c["mane"][0], c["mane"][1], c["mane"][2]) if (x + y) % 3 else (150, 180, 170)
            return c["dark"] if (x % 3 == 0) else c["base"]
        if kind == "loki_fly" and r == "head" and k in ("west", "east", "north"): return c["eye"]   # 겹눈
        if kind == "svadilfari" and rnd < 0.12: return mix(c["base"], (230, 230, 230), 0.4)   # 얼룩 무늬
        if kind == "loki_seal" and rnd < 0.1: return c["dark"]
        return belly if k == "bottom" else (dark if rnd < 0.15 else base)
    if kind == "mammoth":
        if r in ("head", "dome") and r == "head" and eye_at(k, x, y, w, h): return c["eye"]
        if r == "leg" and y >= h - 1: return c["hoof"]
        if r == "trunk" and k == "north" and y >= h - 1: return c["nose"]
        # 길게 늘어진 털: 옆면은 세로줄, 아래로 갈수록 어둡게
        if k in ("west", "east", "north", "south"):
            t = y / max(1, h - 1)
            col = mix(c["light"] if (x * 7) % 5 == 0 else base, dark, t * 0.6 if r in ("skirt", "body", "hump") else 0.2)
            return dark if rnd < 0.12 else col
        return belly if k == "bottom" else (dark if rnd < 0.2 else base)
    if kind == "aurochs":
        if r == "head" and eye_at(k, x, y, w, h): return c["eye"]
        if r == "snout": return c["nose"] if k != "bottom" else dark
        if r in ("body", "hump") and k == "top" and abs(x - (w - 1) / 2) < 1: return c["stripe"]   # 등줄 (오록스 황소의 흰 등줄)
        if r == "tail" and y >= h - 2: return dark
        if r == "leg" and y >= h - 2: return c["hoof"]
        return belly if k == "bottom" else (dark if rnd < 0.2 else base)
    if kind == "entelodon":
        if r == "head" and eye_at(k, x, y, w, h): return c["eye"]
        if r in ("jaw", "flange"): return c["nose"] if (k == "north" or rnd < 0.3) else mix(base, c["nose"], 0.4)
        if r == "head" and k == "north": return c["nose"]
        if r == "ear" and k == "north": return c["inner"]
        if r == "hump": return dark if (x + y) % 2 == 0 else (30, 26, 24)    # 어깨의 뻣뻣한 갈기
        if r == "leg" and y >= h - 1: return c["hoof"]
        return belly if k == "bottom" else (dark if rnd < 0.25 else base)
    if kind == "irish_elk":
        if r == "head" and eye_at(k, x, y, w, h): return c["eye"]
        if r == "snout" and k == "north": return c["nose"]
        if r == "ear" and k == "north": return c["inner"]
        if r == "body" and k == "south": return c["rump"]
        if r == "neck" and (k == "north" or k == "bottom"): return dark
        if r == "tail": return c["rump"]
        if r == "leg" and y >= h - 1: return c["hoof"]
        return belly if k == "bottom" else (dark if rnd < 0.12 else base)
    if kind == "baekrok":
        if r == "head" and eye_at(k, x, y, w, h): return c["eye"]
        if r == "snout" and k == "north" and y <= 1: return c["nose"]
        if r == "ear" and k == "north": return c["inner"]
        if r == "leg" and y >= h - 1: return c["hoof"]
        if r == "tail" and k == "south": return belly
        if rnd < 0.08: return dark
        return belly if k == "bottom" else base
    return fur


# ------------------------------------------------------------------ 아이템 그림
def marbled_icon(raw, fat, cooked, seed):
    """마블링 소고기 한 점: 비스듬한 납작한 덩이, 진홍 살에 가는 흰 기름결, 위 가장자리에 흰 지방. 구우면 겉이 갈색, 석쇠 자국 두 줄."""
    from pattern_lib import cracks, fbm
    T = Tex(16, 16, seed)
    meat = raw if not cooked else (128, 72, 42)
    fa = fat if not cooked else (214, 170, 110)
    for x in range(16):
        for y in range(16):
            u = (x - 7.5) * 0.92 + (y - 8.0) * 0.38          # 덩이 길이 방향
            v = -(x - 7.5) * 0.38 + (y - 8.0) * 0.92         # 두께 방향
            if abs(u) > 7.0 or abs(v) > 4.2 or (abs(u) > 5.6 and abs(v) > 2.8): continue
            col = mix(meat, (0, 0, 0), (fbm(x, y, 4.0, seed) - 0.5) * 0.2)
            if cracks(x, y, 3.0, 0.05, seed) > 0.5: col = mix(fa, col, 0.35 if not cooked else 0.6)   # 가는 기름결
            if v < -3.0: col = fa                                                                     # 위 가장자리 지방
            if cooked and abs(((u + v * 0.3) % 5.0) - 2.5) < 0.5 and abs(v) < 3.0: col = (64, 36, 20)   # 석쇠 자국
            T.px(x, y, col, 4)
    outline(T, (100, 28, 32) if not cooked else (60, 34, 20))
    return T.img


def meat_icon(raw, fat, cooked, seed):
    T = Tex(16, 16, seed)
    meat = raw if not cooked else mix(raw, (110, 70, 40), 0.65)
    fa = fat if not cooked else mix(fat, (190, 150, 100), 0.6)
    for x in range(16):
        for y in range(16):
            dx, dy = (x - 7.5) / 6.5, (y - 8.5) / 4.8
            if dx * dx + dy * dy <= 1 and not (x > 11 and y < 6):
                col = fa if abs(((x - 7.5) - (y - 8.5) * 1.6) % 4.5) < 0.9 else meat
                if cooked and (x - y) % 5 == 0: col = mix(col, (70, 40, 20), 0.5)
                T.px(x, y, col, 5)
    outline(T)
    return T.img


def scute_icon():
    T = icon()
    for x in range(16):
        for y in range(16):
            # 육각 판
            ax, ay = abs(x - 7.5), abs(y - 7.5)
            if ax <= 6.5 and ay <= 5.5 and ax + ay * 0.6 <= 7.5:
                edge = ax > 5.4 or ay > 4.6 or ax + ay * 0.6 > 6.6
                col = (70, 48, 30) if edge else ((156, 120, 80) if (x + y) % 5 == 0 else (110, 80, 52))
                T.px(x, y, col, 6)
    outline(T, (40, 28, 18))
    return T.img


def blubber_icon():
    T = icon()
    for x in range(16):
        for y in range(16):
            if 3 <= x <= 12 and 4 <= y <= 12 and not (x + y < 9) and not (x - y > 6):
                col = (240, 224, 168) if y > 5 else (200, 180, 130)
                if (x * 3 + y) % 7 == 0: col = (252, 240, 200)
                T.px(x, y, col, 5)
    outline(T, (120, 100, 60))
    return T.img


def velvet_icon():
    T = icon()
    pts = set()
    def line(x0, y0, x1, y1, r):
        n = int(max(abs(x1 - x0), abs(y1 - y0)) * 2) + 1
        for i in range(n + 1):
            t = i / n
            cx, cy = x0 + (x1 - x0) * t, y0 + (y1 - y0) * t
            for x in range(16):
                for y in range(16):
                    if (x - cx) ** 2 + (y - cy) ** 2 <= r * r: pts.add((x, y))
    line(4, 14, 9, 5, 1.6); line(7, 9, 12, 7, 1.1); line(9, 5, 12, 2, 1.0); line(9, 5, 7, 2, 0.9)
    for (x, y) in pts:
        T.px(x, y, (150, 96, 70) if (x + y) % 3 else (196, 140, 110), 6)
    for x, y in ((4, 14), (3, 14), (4, 13)):
        T.px(x, y, (230, 200, 190), 4)     # 잘린 단면
    outline(T, (70, 40, 30))
    return T.img


def wool_icon():
    T = icon()
    for x in range(16):
        for y in range(16):
            if (x - 7.5) ** 2 / 42 + (y - 8.5) ** 2 / 25 <= 1:
                col = (130, 86, 50) if (x + 2 * y) % 5 else (88, 56, 30)
                if (x * 3 + y) % 7 == 0: col = (170, 120, 76)
                T.px(x, y, col, 6)
    outline(T, (50, 30, 16))
    return T.img


def tusk_icon():
    T = icon()
    for i in range(60):
        t = i / 59
        a = math.pi * (0.95 - 0.75 * t)
        cx, cy = 8 + 6 * math.cos(a), 12 - 9 * math.sin(a) * 0.95
        r = 1.6 - 1.1 * t
        for x in range(16):
            for y in range(16):
                if (x - cx) ** 2 + (y - cy) ** 2 <= r * r:
                    T.px(x, y, (238, 228, 204) if (x + y) % 4 else (212, 198, 166), 4)
    outline(T, (110, 96, 70))
    return T.img


def palm_icon():
    T = icon()
    for x in range(16):
        for y in range(16):
            stem = abs(x - y * 0.5 - 1) < 1.2 and y > 8
            palm = (x - 9) ** 2 / 30 + (y - 6) ** 2 / 14 <= 1 and y < 10
            tine = palm is False and y < 6 and x > 4 and (x - 4) % 3 == 0 and (x - 9) ** 2 / 36 + (y - 5) ** 2 / 20 <= 1.4
            if stem or palm or tine:
                T.px(x, y, (214, 196, 160) if (x + y) % 3 else (170, 148, 110), 5)
    outline(T, (90, 74, 50))
    return T.img


def drumstick_icon(raw, cooked, seed, big=False):
    T = Tex(16, 16, seed)
    meat = raw if not cooked else mix(raw, (150, 90, 40), 0.7)
    for x in range(16):
        for y in range(16):
            dx, dy = (x - (6.5 if big else 6)) / (5.6 if big else 4.8), (y - 6.5) / (5.2 if big else 4.4)
            bone = abs((x - 10) - (y - 10)) < 1.0 and 9 <= x <= 14 and 9 <= y <= 14
            knob = (x - 14) ** 2 + (y - 13) ** 2 <= 2 or (x - 13) ** 2 + (y - 14) ** 2 <= 2
            if dx * dx + dy * dy <= 1:
                col = meat if (x + y) % 5 else mix(meat, (255, 255, 255) if not cooked else (90, 50, 20), 0.25)
                T.px(x, y, col, 6)
            elif bone or knob:
                T.px(x, y, (236, 230, 214), 3)
    outline(T)
    return T.img


def bird_egg_icon(base, spot, seed, boiled=False):
    T = Tex(16, 16, seed)
    for x in range(16):
        for y in range(16):
            dx = (x - 7.5) / 5.0; dy = (y - 8.5) / (6.4 if y < 8.5 else 5.4); d = dx * dx + dy * dy
            if d <= 1:
                col = base if T.rnd.random() > 0.12 else spot
                if boiled and d < 0.35: col = (246, 200, 60)           # 반으로 자른 노른자
                elif boiled and d < 0.8: col = (250, 248, 240)
                T.px(x, y, col, 4)
    outline(T, (90, 86, 76))
    return T.img


def shell_icon(kind):
    T = icon()
    for x in range(16):
        for y in range(16):
            if kind == "ammonite":
                dd = math.hypot(x - 7.5, y - 8)
                if dd <= 6.5:
                    a = math.atan2(y - 8, x - 7.5)
                    col = (150, 112, 70) if int(dd * 1.2 + a * 0.6) % 2 == 0 else (226, 210, 170)
                    T.px(x, y, col, 5)
            else:
                if abs(x - 7.5) <= 4.5 - max(0, y - 11) * 0.8 and 2 <= y <= 14:
                    axis = abs(x - 7.5) < 1.1
                    col = (140, 126, 104) if axis else ((58, 50, 44) if y % 2 == 0 else (96, 84, 72))
                    if y <= 4: col = (110, 98, 84)
                    T.px(x, y, col, 4)
    outline(T, (40, 34, 28))
    return T.img


ITEMS = {  # id: (그림, 종류)
    "glyptodon_meat": lambda: meat_icon((176, 72, 70), (236, 200, 190), False, 11),
    "cooked_glyptodon_meat": lambda: meat_icon((176, 72, 70), (236, 200, 190), True, 12),
    "steller_meat": lambda: meat_icon((150, 40, 50), (244, 226, 196), False, 13),
    "cooked_steller_meat": lambda: meat_icon((150, 40, 50), (244, 226, 196), True, 14),
    "glyptodon_scute": scute_icon,
    "steller_blubber": blubber_icon,
    "baekrok_velvet": velvet_icon,
    "mammoth_meat": lambda: meat_icon((168, 52, 56), (240, 210, 190), False, 21),
    "cooked_mammoth_meat": lambda: meat_icon((168, 52, 56), (240, 210, 190), True, 22),
    "aurochs_beef": lambda: marbled_icon((196, 40, 52), (246, 222, 214), False, 23),
    "cooked_aurochs_beef": lambda: marbled_icon((196, 40, 52), (246, 222, 214), True, 24),
    "entelodon_pork": lambda: meat_icon((224, 120, 120), (250, 226, 220), False, 25),
    "cooked_entelodon_pork": lambda: meat_icon((224, 120, 120), (250, 226, 220), True, 26),
    "elk_venison": lambda: meat_icon((150, 36, 44), (226, 190, 180), False, 27),
    "cooked_elk_venison": lambda: meat_icon((150, 36, 44), (226, 190, 180), True, 28),
    "mammoth_wool": lambda: wool_icon(),
    "mammoth_tusk": lambda: tusk_icon(),
    "elk_antler": lambda: palm_icon(),
    "moa_meat": lambda: drumstick_icon((214, 120, 110), False, 31, True),
    "cooked_moa_meat": lambda: drumstick_icon((214, 120, 110), True, 32, True),
    "dodo_meat": lambda: drumstick_icon((226, 150, 140), False, 33),
    "cooked_dodo_meat": lambda: drumstick_icon((226, 150, 140), True, 34),
    "dodo_egg": lambda: bird_egg_icon((240, 236, 222), (196, 190, 170), 35),
    "boiled_dodo_egg": lambda: bird_egg_icon((240, 236, 222), (196, 190, 170), 36, True),
    "ammonite_meat": lambda: disc_like((226, 180, 160), (200, 140, 120), 37, False),
    "cooked_ammonite_meat": lambda: disc_like((226, 180, 160), (200, 140, 120), 38, True),
    "ammonite_shell": lambda: shell_icon("ammonite"),
    "trilobite_shell": lambda: shell_icon("trilobite"),
}


def disc_like(base, edge, seed, cooked):
    T = Tex(16, 16, seed)
    b = base if not cooked else mix(base, (170, 110, 60), 0.6)
    e = edge if not cooked else mix(edge, (120, 70, 30), 0.6)
    for x in range(16):
        for y in range(16):
            dd = ((x - 7.5) / 6.0) ** 2 + ((y - 8.5) / 3.6) ** 2
            if dd <= 1:
                col = e if dd > 0.6 else b
                if cooked and (x + y) % 4 == 0 and dd < 0.6: col = mix(col, (80, 40, 20), 0.5)
                T.px(x, y, col, 5)
    outline(T)
    return T.img
EGGS = {"baekrok": ((236, 238, 242), (190, 196, 206), (232, 214, 176)), "bulgae": ((70, 22, 18), (36, 10, 10), (255, 140, 40)),
        "glyptodon": ((108, 78, 52), (70, 48, 30), (156, 120, 80)), "steller_sea_cow": ((92, 86, 82), (60, 56, 54), (150, 140, 126)),
        "mammoth": ((112, 72, 40), (72, 44, 24), (238, 228, 204)), "aurochs": ((40, 30, 26), (22, 16, 14), (226, 214, 186)),
        "entelodon": ((96, 84, 76), (58, 50, 46), (170, 128, 120)), "irish_elk": ((146, 94, 56), (104, 64, 36), (214, 196, 160)),
        "moa": ((122, 88, 56), (82, 58, 36), (206, 196, 164)), "dodo": ((118, 122, 134), (84, 88, 100), (200, 194, 120)),
        "ammonite": ((226, 210, 170), (150, 112, 70), (206, 150, 124)), "trilobite": ((96, 84, 72), (58, 50, 44), (140, 126, 104))}
COOK = [("glyptodon_meat", "cooked_glyptodon_meat"), ("steller_meat", "cooked_steller_meat"), ("mammoth_meat", "cooked_mammoth_meat"),
        ("aurochs_beef", "cooked_aurochs_beef"), ("entelodon_pork", "cooked_entelodon_pork"), ("elk_venison", "cooked_elk_venison"),
        ("moa_meat", "cooked_moa_meat"), ("dodo_meat", "cooked_dodo_meat"), ("ammonite_meat", "cooked_ammonite_meat")]
EGG_COOK = [("dodo_egg", "boiled_dodo_egg")]


def items():
    for k, fn in ITEMS.items():
        save_item(k, fn())
    for k, (a, b, s) in EGGS.items():
        save_item(f"{k}_spawn_egg", egg(k, a, b, s))


# ------------------------------------------------------------------ 데이터
def burn():
    return {"function": "minecraft:furnace_smelt", "conditions": [
        {"condition": "minecraft:entity_properties", "entity": "this", "predicate": {"flags": {"is_on_fire": True}}}]}


def pool(item, lo, hi, looting=True, smelt=False):
    fns = [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}}]
    if smelt: fns.append(burn())
    if looting: fns.append({"function": "minecraft:enchanted_count_increase", "enchantment": "minecraft:looting", "count": {"type": "minecraft:uniform", "min": 0, "max": 1}})
    return {"rolls": 1, "entries": [{"type": "minecraft:item", "name": item, "functions": fns}]}


LOOT = {
    "baekrok": [],
    "bulgae": [],
    "glyptodon": [pool(f"{NS}:glyptodon_meat", 1, 3, smelt=True), pool(f"{NS}:glyptodon_scute", 1, 2)],
    "steller_sea_cow": [pool(f"{NS}:steller_meat", 3, 6, smelt=True), pool(f"{NS}:steller_blubber", 1, 3), pool("minecraft:leather", 1, 3)],
    "mammoth": [pool(f"{NS}:mammoth_meat", 3, 6, smelt=True), pool(f"{NS}:mammoth_wool", 2, 4), pool(f"{NS}:mammoth_tusk", 0, 1)],
    "aurochs": [pool(f"{NS}:aurochs_beef", 1, 3, smelt=True), pool("minecraft:leather", 0, 2)],
    "entelodon": [pool(f"{NS}:entelodon_pork", 1, 3, smelt=True)],
    "irish_elk": [pool(f"{NS}:elk_venison", 1, 3, smelt=True), pool(f"{NS}:elk_antler", 0, 1), pool("minecraft:leather", 0, 1)],
    "moa": [pool(f"{NS}:moa_meat", 2, 4, smelt=True), pool("minecraft:feather", 2, 5), pool("minecraft:leather", 1, 2)],
    "dodo": [pool(f"{NS}:dodo_meat", 1, 2, smelt=True), pool("minecraft:feather", 1, 2)],
    "ammonite": [pool(f"{NS}:ammonite_meat", 1, 1, smelt=True), pool(f"{NS}:ammonite_shell", 1, 1, looting=False), pool("minecraft:ink_sac", 0, 1)],
    "trilobite": [pool(f"{NS}:trilobite_shell", 1, 2)],
}
SPAWNS = {  # id: (바이옴, 무게, 최소, 최대)
    "baekrok": (["meadow", "cherry_grove"], 2, 1, 1),
    "bulgae": (["crimson_forest", "nether_wastes"], 2, 1, 2),
    "glyptodon": (["savanna", "savanna_plateau", "wooded_badlands"], 5, 1, 3),
    "steller_sea_cow": (["cold_ocean", "deep_cold_ocean", "frozen_ocean", "deep_frozen_ocean"], 3, 1, 3),
    "mammoth": (["snowy_plains", "snowy_taiga", "grove"], 3, 1, 2),
    "aurochs": (["plains", "sunflower_plains", "forest"], 5, 2, 4),
    "entelodon": (["forest", "birch_forest", "taiga"], 4, 1, 2),
    "irish_elk": (["taiga", "old_growth_pine_taiga", "windswept_forest"], 4, 1, 3),
    "moa": (["old_growth_birch_forest", "flower_forest", "meadow"], 4, 1, 3),
    "dodo": (["jungle", "sparse_jungle", "beach"], 6, 2, 4),
    "ammonite": (["warm_ocean", "lukewarm_ocean", "deep_lukewarm_ocean"], 6, 1, 3),
    "trilobite": (["lukewarm_ocean", "deep_lukewarm_ocean", "ocean", "warm_ocean"], 6, 2, 4),
}


def data():
    for k, pools in LOOT.items():
        wjson(os.path.join(D, "loot_table", "entities", f"{k}.json"), {"type": "minecraft:entity", "pools": pools, "random_sequence": f"{NS}:entities/{k}"})
    for k, (biomes, w, lo, hi) in SPAWNS.items():
        wjson(os.path.join(D, "neoforge", "biome_modifier", f"add_{k}_spawns.json"), {
            "type": "neoforge:add_spawns", "biomes": [f"minecraft:{b}" for b in biomes],
            "spawners": {"type": f"{NS}:{k}", "weight": w, "minCount": lo, "maxCount": hi}})
    for raw, cooked in COOK + EGG_COOK:
        for kind, t in (("smelting", 200), ("smoking", 100), ("campfire_cooking", 600)):
            suffix = "" if kind == "smelting" else f"_from_{kind}"
            wjson(os.path.join(D, "recipe", f"{cooked}{suffix}.json"), {
                "type": f"minecraft:{kind}", "category": "food", "cookingtime": t, "experience": 0.35,
                "ingredient": f"{NS}:{raw}", "result": {"id": f"{NS}:{cooked}"}})
    wjson(os.path.join(D, "recipe", "armadillo_scute_from_glyptodon_scute.json"), {
        "type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": [f"{NS}:glyptodon_scute"],
        "result": {"id": "minecraft:armadillo_scute", "count": 2}})
    wjson(os.path.join(D, "recipe", "candle_from_steller_blubber.json"), {
        "type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": [f"{NS}:steller_blubber", "minecraft:string"],
        "result": {"id": "minecraft:candle", "count": 2}})
    for name, ing, res, n in (("white_wool_from_mammoth_wool", "mammoth_wool", "minecraft:white_wool", 2),
                              ("bone_block_from_mammoth_tusk", "mammoth_tusk", "minecraft:bone_block", 2),
                              ("bone_from_elk_antler", "elk_antler", "minecraft:bone", 4),
                              ("bone_meal_from_trilobite_shell", "trilobite_shell", "minecraft:bone_meal", 3)):
        wjson(os.path.join(D, "recipe", f"{name}.json"), {"type": "minecraft:crafting_shapeless", "category": "misc",
                                                         "ingredients": [f"{NS}:{ing}"], "result": {"id": res, "count": n}})
    wjson(os.path.join(D, "recipe", "nautilus_shell_from_ammonite_shell.json"), {"type": "minecraft:crafting_shapeless", "category": "misc",
          "ingredients": [f"{NS}:ammonite_shell"] * 3, "result": {"id": "minecraft:nautilus_shell", "count": 1}})
    root = os.path.join(D, "..")
    fp = os.path.join(root, "neoforge", "data_maps", "item", "furnace_fuels.json")   # 다른 연료(불사조 깃털 등)와 합친다
    fuels = json.load(open(fp, encoding="utf-8")) if os.path.exists(fp) else {"values": {}}
    fuels["values"][f"{NS}:steller_blubber"] = {"burn_time": 2400}
    wjson(fp, fuels)
    raws = [r for r, _ in COOK]
    raws = [r for r in raws if r != "ammonite_meat"]
    for tag, vals in (("raw_meat", raws), ("cooked_meat", [c for _, c in COOK if c != "cooked_ammonite_meat"]), ("../eggs", ["dodo_egg"])):
        tp = os.path.join(root, "c", "tags", "item", "foods", f"{tag}.json")
        cur = json.load(open(tp, encoding="utf-8")) if os.path.exists(tp) else {"replace": False, "values": []}
        for v in vals:
            if f"{NS}:{v}" not in cur["values"]: cur["values"].append(f"{NS}:{v}")
        wjson(tp, cur)


LANG_KO = {
    "entity.animalfolklore.baekrok": "백록", "entity.animalfolklore.bulgae": "불개",
    "entity.animalfolklore.glyptodon": "글립토돈", "entity.animalfolklore.steller_sea_cow": "스텔러바다소",
    "item.animalfolklore.baekrok_spawn_egg": "백록 생성 알", "item.animalfolklore.bulgae_spawn_egg": "불개 생성 알",
    "item.animalfolklore.glyptodon_spawn_egg": "글립토돈 생성 알", "item.animalfolklore.steller_sea_cow_spawn_egg": "스텔러바다소 생성 알",
    "item.animalfolklore.glyptodon_meat": "글립토돈 고기", "item.animalfolklore.cooked_glyptodon_meat": "구운 글립토돈 고기",
    "item.animalfolklore.steller_meat": "바다소 고기", "item.animalfolklore.cooked_steller_meat": "구운 바다소 고기",
    "item.animalfolklore.glyptodon_scute": "글립토돈 등딱지 조각", "item.animalfolklore.steller_blubber": "바다소 기름",
    "item.animalfolklore.baekrok_velvet": "백록의 녹용",
    "tooltip.animalfolklore.glyptodon_scute.0": "조합대에 하나 넣으면 아르마딜로 인갑 2개 (늑대 갑옷 재료)",
    "tooltip.animalfolklore.steller_blubber.0": "화로 연료 (아이템 12개를 구움), 실과 함께 초 2개",
    "tooltip.animalfolklore.baekrok_velvet.0": "먹으면 재생 II 10초 (배불러도 먹을 수 있음)",
    "message.animalfolklore.baekrok.velvet": "백록이 녹용을 떨어뜨렸다",
    "entity.animalfolklore.mammoth": "매머드", "item.animalfolklore.mammoth_spawn_egg": "매머드 생성 알",
    "entity.animalfolklore.aurochs": "오록스", "item.animalfolklore.aurochs_spawn_egg": "오록스 생성 알",
    "entity.animalfolklore.entelodon": "엔텔로돈", "item.animalfolklore.entelodon_spawn_egg": "엔텔로돈 생성 알",
    "entity.animalfolklore.irish_elk": "큰뿔사슴", "item.animalfolklore.irish_elk_spawn_egg": "큰뿔사슴 생성 알",
    "item.animalfolklore.mammoth_meat": "매머드 고기", "item.animalfolklore.cooked_mammoth_meat": "구운 매머드 고기",
    "item.animalfolklore.aurochs_beef": "오록스 고기", "item.animalfolklore.cooked_aurochs_beef": "오록스 스테이크",
    "item.animalfolklore.entelodon_pork": "엔텔로돈 고기", "item.animalfolklore.cooked_entelodon_pork": "구운 엔텔로돈 고기",
    "item.animalfolklore.elk_venison": "사슴 고기", "item.animalfolklore.cooked_elk_venison": "구운 사슴 고기",
    "item.animalfolklore.mammoth_wool": "매머드 털", "item.animalfolklore.mammoth_tusk": "매머드 상아", "item.animalfolklore.elk_antler": "큰뿔사슴 뿔",
    "tooltip.animalfolklore.mammoth_wool.0": "조합대에 하나 넣으면 흰색 양털 2개",
    "tooltip.animalfolklore.mammoth_tusk.0": "조합대에 하나 넣으면 뼈 블록 2개",
    "tooltip.animalfolklore.elk_antler.0": "조합대에 하나 넣으면 뼈 4개",
    "entity.animalfolklore.moa": "모아", "item.animalfolklore.moa_spawn_egg": "모아 생성 알",
    "entity.animalfolklore.dodo": "도도", "item.animalfolklore.dodo_spawn_egg": "도도 생성 알",
    "entity.animalfolklore.ammonite": "암모나이트", "item.animalfolklore.ammonite_spawn_egg": "암모나이트 생성 알",
    "entity.animalfolklore.trilobite": "삼엽충", "item.animalfolklore.trilobite_spawn_egg": "삼엽충 생성 알",
    "item.animalfolklore.moa_meat": "모아 다리살", "item.animalfolklore.cooked_moa_meat": "구운 모아 다리살",
    "item.animalfolklore.dodo_meat": "도도 고기", "item.animalfolklore.cooked_dodo_meat": "구운 도도 고기",
    "item.animalfolklore.dodo_egg": "도도 알", "item.animalfolklore.boiled_dodo_egg": "삶은 도도 알",
    "item.animalfolklore.ammonite_meat": "암모나이트 살", "item.animalfolklore.cooked_ammonite_meat": "구운 암모나이트 살",
    "item.animalfolklore.ammonite_shell": "암모나이트 껍데기", "item.animalfolklore.trilobite_shell": "삼엽충 껍질",
    "tooltip.animalfolklore.dodo_egg.0": "도도가 가끔 낳는 알. 화로·훈연기·모닥불에 익히면 삶은 도도 알",
    "tooltip.animalfolklore.ammonite_shell.0": "조합대에 3개 넣으면 앵무조개 껍데기 1개",
    "tooltip.animalfolklore.trilobite_shell.0": "조합대에 하나 넣으면 뼛가루 3개",
}
LANG_EN = {
    "entity.animalfolklore.baekrok": "Baengnok", "entity.animalfolklore.bulgae": "Bulgae",
    "entity.animalfolklore.glyptodon": "Glyptodon", "entity.animalfolklore.steller_sea_cow": "Steller's Sea Cow",
    "item.animalfolklore.baekrok_spawn_egg": "Baengnok Spawn Egg", "item.animalfolklore.bulgae_spawn_egg": "Bulgae Spawn Egg",
    "item.animalfolklore.glyptodon_spawn_egg": "Glyptodon Spawn Egg", "item.animalfolklore.steller_sea_cow_spawn_egg": "Steller's Sea Cow Spawn Egg",
    "item.animalfolklore.glyptodon_meat": "Raw Glyptodon", "item.animalfolklore.cooked_glyptodon_meat": "Cooked Glyptodon",
    "item.animalfolklore.steller_meat": "Raw Sea Cow", "item.animalfolklore.cooked_steller_meat": "Cooked Sea Cow",
    "item.animalfolklore.glyptodon_scute": "Glyptodon Scute", "item.animalfolklore.steller_blubber": "Sea Cow Blubber",
    "item.animalfolklore.baekrok_velvet": "Baengnok Velvet Antler",
    "tooltip.animalfolklore.glyptodon_scute.0": "Craft one into 2 Armadillo Scutes (for Wolf Armor)",
    "tooltip.animalfolklore.steller_blubber.0": "Furnace fuel (smelts 12 items); with String makes 2 Candles",
    "tooltip.animalfolklore.baekrok_velvet.0": "Eat for Regeneration II for 10s (even when full)",
    "message.animalfolklore.baekrok.velvet": "The Baengnok shed its velvet antler",
    "entity.animalfolklore.mammoth": "Mammoth", "item.animalfolklore.mammoth_spawn_egg": "Mammoth Spawn Egg",
    "entity.animalfolklore.aurochs": "Aurochs", "item.animalfolklore.aurochs_spawn_egg": "Aurochs Spawn Egg",
    "entity.animalfolklore.entelodon": "Entelodon", "item.animalfolklore.entelodon_spawn_egg": "Entelodon Spawn Egg",
    "entity.animalfolklore.irish_elk": "Irish Elk", "item.animalfolklore.irish_elk_spawn_egg": "Irish Elk Spawn Egg",
    "item.animalfolklore.mammoth_meat": "Raw Mammoth", "item.animalfolklore.cooked_mammoth_meat": "Cooked Mammoth",
    "item.animalfolklore.aurochs_beef": "Raw Aurochs", "item.animalfolklore.cooked_aurochs_beef": "Aurochs Steak",
    "item.animalfolklore.entelodon_pork": "Raw Entelodon", "item.animalfolklore.cooked_entelodon_pork": "Cooked Entelodon",
    "item.animalfolklore.elk_venison": "Raw Venison", "item.animalfolklore.cooked_elk_venison": "Cooked Venison",
    "item.animalfolklore.mammoth_wool": "Mammoth Wool", "item.animalfolklore.mammoth_tusk": "Mammoth Tusk", "item.animalfolklore.elk_antler": "Irish Elk Antler",
    "tooltip.animalfolklore.mammoth_wool.0": "Craft one into 2 White Wool",
    "tooltip.animalfolklore.mammoth_tusk.0": "Craft one into 2 Bone Blocks",
    "tooltip.animalfolklore.elk_antler.0": "Craft one into 4 Bones",
    "entity.animalfolklore.moa": "Moa", "item.animalfolklore.moa_spawn_egg": "Moa Spawn Egg",
    "entity.animalfolklore.dodo": "Dodo", "item.animalfolklore.dodo_spawn_egg": "Dodo Spawn Egg",
    "entity.animalfolklore.ammonite": "Ammonite", "item.animalfolklore.ammonite_spawn_egg": "Ammonite Spawn Egg",
    "entity.animalfolklore.trilobite": "Trilobite", "item.animalfolklore.trilobite_spawn_egg": "Trilobite Spawn Egg",
    "item.animalfolklore.moa_meat": "Raw Moa Drumstick", "item.animalfolklore.cooked_moa_meat": "Cooked Moa Drumstick",
    "item.animalfolklore.dodo_meat": "Raw Dodo", "item.animalfolklore.cooked_dodo_meat": "Cooked Dodo",
    "item.animalfolklore.dodo_egg": "Dodo Egg", "item.animalfolklore.boiled_dodo_egg": "Boiled Dodo Egg",
    "item.animalfolklore.ammonite_meat": "Raw Ammonite", "item.animalfolklore.cooked_ammonite_meat": "Cooked Ammonite",
    "item.animalfolklore.ammonite_shell": "Ammonite Shell", "item.animalfolklore.trilobite_shell": "Trilobite Shell",
    "tooltip.animalfolklore.dodo_egg.0": "Laid now and then by dodos. Cook it into a Boiled Dodo Egg",
    "tooltip.animalfolklore.ammonite_shell.0": "Craft 3 into 1 Nautilus Shell",
    "tooltip.animalfolklore.trilobite_shell.0": "Craft one into 3 Bone Meal",
}


def lang():
    for code, d in (("ko_kr", LANG_KO), ("en_us", LANG_EN)):
        p = os.path.join(A, "lang", f"{code}.json")
        cur = json.load(open(p, encoding="utf-8"))
        cur.update(d)
        wjson(p, cur)


if __name__ == "__main__":
    built = {}
    for kind, fn in SHAPES.items():
        parts, leg = fn()
        tw, th = allocate(parts)
        built[kind] = (parts, tw, th, leg)
        paint_kind(kind, parts, tw, th)
    write_java(built)
    items(); data(); lang()
    print("ok", {k: (v[1], v[2]) for k, v in built.items()})
