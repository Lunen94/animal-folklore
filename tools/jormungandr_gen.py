# 요르문간드 새 모델 텍스처 (norse/client/JormungandrModel.java, 128x128) + 아홉 걸음의 맹독 아이콘 + 번역.
# 실행: python3 tools/jormungandr_gen.py
import json, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from sea_gen import A, Tex, wjson
from sea_mobs_gen import paint

NAVY, NAVY_D, NAVY_L = (28, 36, 66), (16, 20, 40), (48, 62, 104)
GOLD, GOLD_D = (214, 168, 60), (150, 104, 30)
RED, RED_D, BONE = (196, 40, 36), (110, 20, 22), (236, 228, 204)
CYAN, PURPLE, PINK = (90, 240, 250), (150, 60, 200), (236, 110, 150)


def scale(x, y):
    """비늘: 엇갈린 반달 무늬, 가끔 금빛 틈."""
    if (x * 5 + y * 11) % 23 == 0: return GOLD
    if (y % 3 == 0 and (x + (y // 3) * 2) % 4 == 0): return NAVY_D
    return NAVY_L if (x + y) % 7 == 0 else NAVY


def belly(x, y):
    return GOLD_D if y % 3 == 0 else GOLD


def body(T, u, v, w, h, d):
    def f(k, x, y, fw, fh):
        if k == "down": return belly(x, y)
        if k == "up": return scale(x, y)
        if k in ("east", "west"): return GOLD if y >= fh - 2 else scale(x, y)
        return scale(x, y)
    paint(T, u, v, w, h, d, f)


def main():
    T = Tex(128, 128, 9640)
    body(T, 0, 0, 7, 7, 11)
    # 목: 앞(north)이 배
    paint(T, 40, 0, 6, 10, 6, lambda k, x, y, fw, fh: belly(x, y) if k == "north" else scale(x, y))
    # 머리뼈: 앞면 이마에 눈 (청록), 옆에 금빛 무늬
    def skull(k, x, y, fw, fh):
        if k == "north":
            if y in (2, 3) and x in (1, 2, 7, 8): return CYAN
            return NAVY_D if y >= 6 else scale(x, y)
        if k in ("east", "west"):
            if y == 2 and 1 <= x <= 4: return CYAN
            if y == fh - 1: return RED
            return GOLD if (x + y) % 9 == 0 else scale(x, y)
        if k == "down": return RED_D
        return scale(x, y)
    paint(T, 0, 32, 10, 8, 12, skull)
    paint(T, 44, 32, 6, 4, 8, lambda k, x, y, fw, fh: RED if k == "down" else (NAVY_D if k == "north" and y == 2 and x in (1, 4) else scale(x, y)))
    paint(T, 72, 32, 6, 2, 8, lambda k, x, y, fw, fh: RED if k == "up" else GOLD if k == "down" else NAVY)
    paint(T, 100, 32, 1, 4, 1, lambda k, x, y, fw, fh: BONE)
    # 뿔 (뿌리는 짙고 끝은 붉게)
    paint(T, 0, 56, 2, 2, 8, lambda k, x, y, fw, fh: RED_D if (k in ("up", "down") and y < 4) or (k in ("east", "west") and x < 4) else RED)
    paint(T, 20, 56, 2, 2, 6, lambda k, x, y, fw, fh: RED)
    # 가시: 뿌리 검푸름 → 끝 붉음 (y 0 이 끝)
    paint(T, 36, 56, 2, 6, 2, lambda k, x, y, fw, fh: RED if (k in ("up",) or y < 2) else RED_D if y < 4 else NAVY_D)
    # 관과 보석
    paint(T, 44, 56, 10, 3, 1, lambda k, x, y, fw, fh: GOLD_D if y == fh - 1 else (PURPLE if k == "north" and x in (2, 7) and y == 1 else GOLD))
    paint(T, 66, 56, 2, 3, 1, lambda k, x, y, fw, fh: (200, 120, 250) if (x + y) % 3 == 0 else PURPLE)
    # 꼬리 갈퀴 (분홍, 결 무늬), 꼬리 끝, 볏
    paint(T, 0, 72, 1, 10, 10, lambda k, x, y, fw, fh: (196, 70, 110) if x % 3 == 0 else PINK)
    body(T, 24, 72, 4, 4, 8)
    paint(T, 48, 72, 1, 6, 8, lambda k, x, y, fw, fh: RED if y < 3 else RED_D)
    T.img.save(os.path.join(A, "textures", "entity", "jormungandr.png"))
    # 아홉 걸음의 맹독 아이콘 18x18: 녹색 독방울 + 발자국 셋
    im = Image.new("RGBA", (18, 18), (0, 0, 0, 0))
    for x in range(18):
        for y in range(18):
            if (x - 6) ** 2 + (y - 7) ** 2 * 0.8 <= 16 or (y < 6 and abs(x - 6) <= (6 - y) * 0.5 and y > 1):
                im.putpixel((x, y), (60, 170, 70, 255) if (x + y) % 5 else (120, 220, 110, 255))
    for fx, fy in ((12, 14), (14, 10), (12, 5)):
        for dx in range(2):
            for dy in range(3):
                im.putpixel((fx + dx, fy + dy), (40, 110, 50, 255))
    im.save(os.path.join(A, "textures", "mob_effect", "nine_steps.png"))
    lang = {
        "effect.animalfolklore.nine_steps": ("아홉 걸음의 맹독", "Venom of Nine Steps"),
        "message.animalfolklore.jormungandr.ouroboros": ("세계뱀이 제 꼬리를 문다 — 우로보로스!", "The World Serpent bites its own tail — Ouroboros!"),
        "message.animalfolklore.jormungandr.nine_steps": ("세계뱀을 쓰러뜨렸지만, 그 독이 몸에 퍼진다… 아홉 걸음", "The Serpent falls, but its venom spreads… nine steps"),
    }
    for code, i in (("ko_kr", 0), ("en_us", 1)):
        p = os.path.join(A, "lang", f"{code}.json")
        cur = json.load(open(p, encoding="utf-8"))
        cur.update({k: v[i] for k, v in lang.items()})
        wjson(p, cur)


if __name__ == "__main__":
    main()
