# 장승 3종 텍스처 (kfolk/client/JangseungModel.java, 128x256): 결이 세로로 흐르는 나무 기둥, 깎아 낸 얼굴, 갓.
# 천하대장군·지하여장군은 기둥 앞 글씨판(16x76 @ 앞면 (1,129), 모델에서 0.5배)에 '天下大將軍'·'地下女將軍'을 먹으로 쓴다.
# 일반 장승은 글씨 없음. 실행: python3 tools/jangseung_skins.py
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image, ImageDraw, ImageFont
from sea_gen import A, Tex
from sea_mobs_gen import paint
from pattern_lib import vnoise, soft, tone, mix

WOOD, WOOD_D, WOOD_L = (150, 118, 82), (112, 86, 58), (176, 146, 106)
OLD, OLD_D = (128, 112, 92), (96, 82, 66)          # 비바람에 바랜 잿빛 나무 (일반 장승)
INK = (26, 20, 16)
FONT = "/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc"


def grain(base, x, y, seed):
    """세로로 흐르는 나뭇결 + 드문 옹이."""
    g = vnoise(x * 1.3, y * 0.12, 1.0, seed) - 0.5
    c = tone(base, g * 30)
    if vnoise(x, y, 3.0, seed + 5) > 0.93: c = tone(base, -34)            # 옹이
    return soft(c, x, y, 4, 4.0, seed + 9)


def inscription(T, text):
    """앞면 16x76 글씨판에 세로로 다섯 글자 (한 칸 16x15)."""
    font = ImageFont.truetype(FONT, 15, index=1)   # 한국 한자 글꼴 (將)
    for i, ch in enumerate(text):
        cell = Image.new("L", (16, 15), 0)
        d = ImageDraw.Draw(cell)
        bb = d.textbbox((0, 0), ch, font=font)
        d.text(((16 - (bb[2] - bb[0])) / 2 - bb[0], (15 - (bb[3] - bb[1])) / 2 - bb[1]), ch, fill=255, font=font)
        for x in range(16):
            for y in range(15):
                if cell.getpixel((x, y)) > 110:
                    T.px(1 + x, 129 + i * 15 + y, INK, 3)


GREEN, GREEN_D = (70, 150, 70), (36, 90, 40)
BEARD = (26, 22, 20)


def post(name, seed, wood, hat, cheek, beard, text, style="carved"):
    """style: carved 일반 장승(깎아 낸 얼굴) · smile 천하대장군(웃는 할아버지) · lady 지하여장군(곤지·연지 찍은 고운 얼굴)."""
    T = Tex(128, 256, seed)
    carved_hat = style == "carved"
    dk = tone(wood, -48)                 # 파낸 홈
    hl = tone(wood, 16)                  # 도드라진 볼

    def pole(k, x, y, w, h):
        if k in ("top", "bottom"):
            r = ((x - 4.5) ** 2 + (y - 4.5) ** 2) ** 0.5
            return tone(wood, 12) if int(r) % 2 else wood                  # 나이테
        return grain(wood, x, y, seed)
    paint(T, 0, 0, 10, 40, 10, pole)

    def face(x, y):
        if style == "carved":
            if y in (3, 4) and (1 <= x <= 4 or 7 <= x <= 10): return (34, 26, 22)            # 치켜 올라간 눈썹
            if 5 <= y <= 8 and (1 <= x <= 4 or 7 <= x <= 10): return dk                       # 깊게 판 눈자위 (눈알은 따로)
            if 11 <= y <= 13 and 2 <= x <= 9:                                                 # 벌린 입과 이
                if y == 12 and 3 <= x <= 8: return (236, 230, 210) if x % 2 else dk
                return (40, 28, 24) if y == 11 else dk
        elif style == "smile":                                                                # 눈꼬리가 처진 웃는 얼굴
            if y == 3 and (2 <= x <= 4 or 7 <= x <= 9): return dk                             # 순한 눈썹
            if y == 5 and x in (3, 8): return dk                                              # 반달 눈 위 테
            if y == 6 and x in (2, 4, 7, 9): return dk
            if y == 6 and x in (3, 8): return GREEN                                           # 녹색 눈동자
            if 7 <= y <= 9 and x in (1, 2, 9, 10): return hl                                  # 도드라진 볼
            if y == 11 and 2 <= x <= 9: return dk                                             # 크게 웃는 입
            if y == 12 and 3 <= x <= 8: return (236, 230, 210) if x % 2 else (210, 200, 176)
            if y == 13 and 3 <= x <= 8: return dk
        elif style == "lady":                                                                 # 곤지·연지 찍은 고운 얼굴
            if y == 2 and x in (5, 6): return (200, 40, 40)                                   # 이마 곤지
            if y == 4 and (2 <= x <= 4 or 7 <= x <= 9): return dk                             # 가는 눈썹
            if y == 6 and x in (2, 4, 7, 9): return dk                                        # 가늘게 뜬 눈
            if y == 6 and x in (3, 8): return GREEN
            if y == 9 and x in (2, 9): return cheek                                           # 볼연지
            if 7 <= y <= 10 and x in (1, 10): return hl
            if y == 12 and 4 <= x <= 7: return (176, 52, 48)                                  # 작은 입
            if y >= 13 and 3 <= x <= 8: return hl                                             # 둥근 턱
        if beard and y >= 14 and 2 <= x <= 9: return BEARD                                    # 턱수염 (새까맣게)
        return None

    def head(k, x, y, w, h):
        if k == "north":
            c = face(x, y)
            if c: return c
        if k == "top": return tone(wood, -20)
        return grain(wood, x + 3, y, seed + 1)
    paint(T, 0, 50, 12, 16, 12, head)
    if style == "carved":                                                  # 튀어나온 눈알: 녹색 눈동자
        paint(T, 48, 50, 3, 3, 1, lambda k, x, y, w, h: (GREEN if (x, y) == (1, 1) else GREEN_D if k == "north" and (x == 1 or y == 1) else tone(wood, -10)) if k == "north" else dk)
        paint(T, 56, 50, 3, 4, 2, lambda k, x, y, w, h: tone(wood, 10) if k == "north" else wood)
    else:                                                                  # 눈은 얼굴에 그려서 튀어나온 눈알은 비움, 코는 길게 깎음
        paint(T, 56, 50, 3, 4, 2, lambda k, x, y, w, h: hl if k == "north" else wood)
    if carved_hat:                                                         # 깎아 만든 관: 빗살 무늬
        paint(T, 0, 78, 18, 1, 18, lambda k, x, y, w, h: grain(wood, x, y, seed + 2))
        paint(T, 72, 78, 8, 7, 8, lambda k, x, y, w, h: tone(wood, -28) if k != "top" and ((x + y) % 3 == 0 or (x - y) % 3 == 0) else grain(wood, x, y, seed + 3))
    else:
        paint(T, 0, 78, 18, 1, 18, lambda k, x, y, w, h: soft(hat, x, y, 5, 3.0, seed + 4))
        paint(T, 72, 78, 8, 7, 8, lambda k, x, y, w, h: soft(tone(hat, -8 if k == "top" else 0), x, y, 5, 3.0, seed + 5))
    if text:
        inscription(T, text)
    T.img.save(os.path.join(A, "textures", "entity", f"{name}.png"))


if __name__ == "__main__":
    post("jangseung", 9107, OLD, None, None, True, None, "carved")                             # 바랜 나무, 깎은 관, 글씨 없음
    post("cheonha_daejanggun", 9712, WOOD, (36, 32, 30), None, True, "天下大將軍", "smile")     # 검은 갓, 웃는 얼굴, 수염
    post("jiha_yeojanggun", 9711, WOOD, (150, 40, 38), (206, 70, 70), False, "地下女將軍", "lady")   # 붉은 갓, 곤지·연지
    print("ok")
