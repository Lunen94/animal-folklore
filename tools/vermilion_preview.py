import math, sys
from PIL import Image, ImageDraw, ImageFont
base = sys.argv[1]; out = sys.argv[2]
src = open("/home/claude/tools/phoenix_preview.py").read().split("panels = []")[0]
sys.argv = [sys.argv[0], base, out]
exec(src)
TEX["phoenix_awakened"] = Image.open(f"{base}/textures/entity/vermilion_bird.png").convert("RGBA")
FONT = ImageFont.truetype("/usr/share/fonts/opentype/noto/NotoSansCJK-Black.ttc", 22)
# 주작 (8배) + 사람 + 엔더 드래곤 크기 막대(몸길이 약 16블록)
s = Scene(); phoenix(s, "fly", True, 8.0, 3.0)
person(s, 60)
img = render(s, (1100, 560), 1.7, 470)
d = ImageDraw.Draw(img)
d.text((20, 20), "주작: 날개 폭 약 26블록 (오른쪽 작은 사람 = 키 1.8블록)", fill=(240, 220, 200), font=FONT)
# 화산 단면 (가운데를 지나는 동서 단면) 과 위에서 본 모습
R_OUT, R_RIM, R_ISLAND, H_RIM, LAVA, H_ISLAND = 56, 24, 7, 28, 12, 20
sec = Image.new("RGBA", (1100, 260), (140, 190, 230, 255)); sd = ImageDraw.Draw(sec)
S2 = 8; GY = 230
sd.rectangle([0, GY, 1100, 260], fill=(196, 120, 70))
for x in range(-R_OUT, R_OUT + 1):
    d0 = abs(x); px = 550 + x * S2 // 1 * 1
    px = 550 + int(x * 9)
    if d0 >= R_RIM:
        h = H_RIM * ((R_OUT - d0) / (R_OUT - R_RIM)) ** 1.2
        col = (196, 110, 70) if h < 8 else (70, 70, 76) if h < 20 else (40, 34, 40)
        sd.rectangle([px, GY - int(h * 6), px + 9, GY], fill=col)
    elif d0 < R_ISLAND:
        sd.rectangle([px, GY - H_ISLAND * 6, px + 9, GY], fill=(40, 34, 40))
    else:
        if d0 > R_RIM - 4:
            h = LAVA + (H_RIM - LAVA) * (d0 - (R_RIM - 4)) / 4.0
            sd.rectangle([px, GY - int(h * 6), px + 9, GY], fill=(40, 34, 40))
        else:
            sd.rectangle([px, GY - (LAVA - 1) * 6, px + 9, GY], fill=(60, 50, 50))
            sd.rectangle([px, GY - LAVA * 6, px + 9, GY - (LAVA - 1) * 6], fill=(255, 120, 20))
sd.rectangle([550 - 4, GY - (H_ISLAND + 1) * 6, 550 + 13, GY - H_ISLAND * 6], fill=(200, 30, 30))   # 제단
sd.text((20, 10), "화산 둥지 단면: 지름 약 112블록, 높이 28. 분화구 용암 호수 가운데 섬 위에 주작의 제단(빨간 점), 남쪽 다리로 건너감", fill=(20, 20, 30), font=FONT)
sheet = Image.new("RGBA", (1100, 820), (30, 30, 34, 255)); sheet.paste(img, (0, 0)); sheet.paste(sec, (0, 560))
sheet.save(out)
