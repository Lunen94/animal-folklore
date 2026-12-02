# 니드호그 (norse/client/NidhoggModel.java, 256x128): 검푸른 비늘에 비늘 틈마다 자줏빛 붉은 기, 골이 진 배판,
# 짙은 뼈빛에서 끝이 바랜 뿔·가시, 검자줏빛 날개막과 핏줄, 독빛 눈. 실행: python3 tools/nidhogg_skin.py
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from sea_gen import A, Tex
from sea_mobs_gen import paint
from pattern_lib import shade, soft, tone, mix, fbm, vnoise

SCALE, SCALE_L = (34, 36, 54), (58, 62, 86)
GLINT = (96, 44, 76)                    # 비늘 틈의 자줏빛 붉은 기
BELLY = (52, 44, 60)
BONE, BONE_TIP = (66, 58, 70), (164, 146, 150)
MEMB, MEMB_D, VEIN = (40, 28, 46), (24, 16, 30), (86, 46, 92)
MOUTH, TOOTH, EYE = (150, 46, 70), (226, 214, 196), (170, 240, 90)


def hide(k, x, y, w, h, seed):
    """몸 비늘: 등은 짙고 옆구리로 내려오며 조금 밝고, 배는 골진 판. 비늘 틈마다 자줏빛."""
    if k == "bottom":
        return tone(BELLY, -14) if y % 3 == 0 else soft(BELLY, x, y, 4, 3.0, seed)
    c = shade(SCALE, mix(SCALE_L, BELLY, 0.5), k, y, h, seed, x, 5)
    g = fbm(x, y, 2.5, seed + 3)
    if g > 0.66: c = mix(c, GLINT, (g - 0.66) * 3)
    return c


def bone(k, x, y, w, h, along):
    """뿔·가시: 뿌리는 짙고 끝(along 0..1)으로 갈수록 바랜다."""
    return mix(BONE, BONE_TIP, along)


def main():
    T = Tex(256, 128, 9900)
    seeds = iter(range(9910, 9999))
    for (u, v, w, h, d) in ((0, 0, 14, 12, 26), (80, 0, 9, 9, 9), (116, 0, 8, 8, 8), (148, 0, 7, 7, 7),
                            (0, 38, 4, 9, 5), (18, 38, 3, 9, 4), (50, 38, 6, 11, 8), (78, 38, 4, 10, 5),
                            (120, 38, 9, 8, 12), (162, 38, 7, 6, 12), (200, 38, 5, 5, 12), (0, 60, 4, 4, 12), (32, 60, 3, 3, 10)):
        sd = next(seeds)
        paint(T, u, v, w, h, d, lambda k, x, y, fw, fh, sd=sd: hide(k, x, y, fw, fh, sd))

    def skull(k, x, y, w, h):
        if k == "north":
            if y == 2 and x in (1, 2, 7, 8): return EYE if x in (2, 7) else (20, 30, 10)   # 독빛 눈
            if y == 1 and 1 <= x <= 8: return tone(SCALE, -14)                          # 눈두덩
        if k in ("west", "east") and y == 2 and x in (8, 9, 10): return EYE if x == 9 else (20, 30, 10)
        if k == "bottom": return MOUTH
        return hide(k, x, y, w, h, 9960)
    paint(T, 176, 0, 10, 8, 12, skull)
    paint(T, 220, 0, 7, 5, 8, lambda k, x, y, w, h: MOUTH if k == "bottom" else ((14, 10, 14) if k == "north" and y == 1 and x in (1, 5) else hide(k, x, y, w, h, 9961)))
    paint(T, 176, 20, 7, 2, 10, lambda k, x, y, w, h: (MOUTH if k == "top" else (TOOTH if k in ("west", "east") and y == 0 and x % 2 == 0 else hide(k, x, y, w, h, 9962))))
    paint(T, 210, 20, 2, 2, 10, lambda k, x, y, w, h: bone(k, x, y, w, h, (x / max(1, w - 1)) * 0.6 if k in ("west", "east") else 0.3))
    paint(T, 234, 20, 2, 2, 7, lambda k, x, y, w, h: bone(k, x, y, w, h, 0.6 + (x / max(1, w - 1)) * 0.4 if k in ("west", "east") else 0.9))
    paint(T, 176, 32, 2, 5, 2, lambda k, x, y, w, h: bone(k, x, y, w, h, 1.0 - y / max(1, h - 1) if k not in ("top", "bottom") else (1.0 if k == "top" else 0.0)))
    paint(T, 184, 32, 1, 1, 6, lambda k, x, y, w, h: bone(k, x, y, w, h, x / max(1, w - 1) if k in ("west", "east") else 0.5))
    paint(T, 198, 32, 1, 2, 1, lambda k, x, y, w, h: TOOTH)
    paint(T, 32, 38, 4, 2, 5, lambda k, x, y, w, h: BONE_TIP if (k == "north" and x % 2 == 0) else tone(SCALE, -8))   # 앞발톱
    paint(T, 96, 38, 5, 2, 7, lambda k, x, y, w, h: BONE_TIP if (k == "north" and x % 2 == 0) else tone(SCALE, -8))   # 뒷발톱
    paint(T, 58, 60, 1, 6, 8, lambda k, x, y, w, h: mix(BONE, BONE_TIP, 0.5 + 0.5 * x / max(1, w - 1)) if k in ("west", "east") else BONE)  # 꼬리 칼날
    # 날개 뼈대
    paint(T, 0, 80, 24, 3, 3, lambda k, x, y, w, h: soft(tone(SCALE, 6), x, y, 5, 3.0, 9963))
    paint(T, 54, 80, 22, 2, 2, lambda k, x, y, w, h: soft(tone(SCALE, 6), x, y, 5, 3.0, 9964))

    def membrane(k, x, y, w, h, seed):
        """날개막: 검자줏빛, 핏줄이 갈래져 뻗고 가장자리는 해져서 짙다."""
        if k not in ("top", "bottom"): return MEMB_D
        c = soft(mix(MEMB, MEMB_D, vnoise(x, y, 6.0, seed)), x, y, 5, 3.0, seed + 1)
        wob = (vnoise(x, y, 4.0, seed + 2) - 0.5) * 2.2
        for fx in (0.28, 0.6, 0.9):                                   # 날개살 셋: 뼈대에서 뒷가장자리로 갈래져 뻗음
            if abs(x + wob - fx * (w - 1) - (y - h / 2) * 0.12) < 0.7: c = mix(c, VEIN, 0.8)
        if vnoise(x, y, 1.5, seed + 4) > 0.86: c = mix(c, VEIN, 0.35)   # 잔핏줄
        edge = min(y, h - 1 - y)
        if edge == 0 or (edge == 1 and vnoise(x, 0, 2.0, seed + 3) > 0.5): c = MEMB_D            # 해진 가장자리
        return c
    paint(T, 0, 90, 24, 0, 22, lambda k, x, y, w, h: membrane(k, x, y, w, h, 9965))
    paint(T, 92, 90, 22, 0, 22, lambda k, x, y, w, h: membrane(k, x, y, w, h, 9966))
    T.img.save(os.path.join(A, "textures", "entity", "nidhogg.png"))


if __name__ == "__main__":
    main()
    print("ok")
