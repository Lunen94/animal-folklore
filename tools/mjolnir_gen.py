# 묠니르 아이콘: 4배 크게 똑바로 그린 뒤 45도 돌려 32x32로 줄인다 (손에 든 모습도 같은 그림). 직접 그린 새 디자인.
import math
from PIL import Image, ImageDraw

W = 560


def lerp(a, b, t):
    return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))


def vgrad(d, x0, y0, x1, y1, top, bot):
    for y in range(y0, y1):
        d.line([(x0, y), (x1 - 1, y)], fill=lerp(top, bot, (y - y0) / max(1, y1 - y0 - 1)) + (255,))


def mjolnir_img():
    im = Image.new("RGBA", (W, W), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    cx = W // 2
    steel_t, steel_b = (196, 204, 220), (92, 100, 120)
    gold, gold_d, dark = (232, 190, 70), (140, 100, 30), (30, 30, 38)
    # 자루: 가죽을 감은 짧은 자루
    vgrad(d, cx - 22, 200, cx + 22, 450, (128, 84, 48), (82, 52, 30))
    for y in range(206, 430, 26):
        d.line([(cx - 22, y), (cx + 22, y + 16)], fill=(52, 32, 18, 255), width=5)
    # 자루 금장(위, 아래)
    for y0, y1 in ((196, 226), (428, 448)):
        vgrad(d, cx - 28, y0, cx + 28, y1, (245, 214, 110), gold_d)
    # 끝고리
    d.ellipse([cx - 30, 446, cx + 30, 520], outline=dark + (255,), width=18)
    d.ellipse([cx - 30, 446, cx + 30, 520], outline=gold + (255,), width=9)
    # 머리: 양끝이 살짝 벌어진 네모난 쇠망치
    x0, x1, y0, y1 = 96, 464, 50, 202
    body = [(x0 + 70, y0), (x1 - 70, y0), (x1 - 70, y1), (x0 + 70, y1)]
    vgrad(d, x0 + 70, y0, x1 - 70, y1, steel_t, steel_b)
    for side in (0, 1):
        def px(x):
            return x if side == 0 else (2 * cx - x)
        cap = [(px(x0 + 70), y0), (px(x0), y0 - 14), (px(x0), y1 + 14), (px(x0 + 70), y1)]
        d.polygon(cap, fill=lerp(steel_t, steel_b, 0.45) + (255,))
        # 뚜껑 안쪽 매듭: 어긋난 사선 무늬
        for k in range(-4, 6):
            a = px(x0 + 6 + k * 16)
            d.line([(a, y0 + 6), (px(x0 + 6 + k * 16 + 50), y1 - 6)], fill=(60, 66, 86, 255), width=5)
            d.line([(a, y1 - 6), (px(x0 + 6 + k * 16 + 50), y0 + 6)], fill=(60, 66, 86, 255), width=5)
        # 뚜껑 바깥 테두리와 금띠
        d.line([(px(x0), y0 - 14), (px(x0), y1 + 14)], fill=dark + (255,), width=10)
        d.rectangle([min(px(x0 + 64), px(x0 + 76)), y0, max(px(x0 + 64), px(x0 + 76)), y1], fill=gold + (255,))
        d.line([(px(x0 + 76), y0), (px(x0 + 76), y1)], fill=gold_d + (255,), width=4)
    # 가운데 판: 금 마름모와 고리 (겹쳐 짠 매듭)
    ccx, ccy = cx, (y0 + y1) // 2
    d.rectangle([cx - 100, y0 + 14, cx + 100, y1 - 14], outline=gold_d + (255,), width=6)
    dia = [(ccx, ccy - 62), (ccx + 78, ccy), (ccx, ccy + 62), (ccx - 78, ccy)]
    d.line(dia + [dia[0]], fill=dark + (255,), width=22, joint="curve")
    d.line(dia + [dia[0]], fill=gold + (255,), width=11, joint="curve")
    d.ellipse([ccx - 52, ccy - 52, ccx + 52, ccy + 52], outline=dark + (255,), width=22)
    d.ellipse([ccx - 52, ccy - 52, ccx + 52, ccy + 52], outline=(250, 224, 130, 255), width=11)
    d.ellipse([ccx - 14, ccy - 14, ccx + 14, ccy + 14], fill=(120, 210, 250, 255))   # 번개 구슬
    # 위쪽 하이라이트
    d.line([(x0 + 80, y0 + 6), (x1 - 80, y0 + 6)], fill=(240, 244, 255, 255), width=6)
    # 윤곽 굵게
    d.rectangle([x0 + 70, y0, x1 - 70, y1], outline=dark + (255,), width=8)
    im = im.rotate(-45, resample=Image.BICUBIC, expand=True)
    bb = im.getchannel("A").getbbox()
    im = im.crop(bb)
    s = max(im.size)
    sq = Image.new("RGBA", (s, s), (0, 0, 0, 0))
    sq.paste(im, ((s - im.size[0]) // 2, (s - im.size[1]) // 2))
    sm = sq.resize((32, 32), Image.LANCZOS)
    px = sm.load()
    for x in range(32):
        for y in range(32):
            r, g, b, a = px[x, y]
            px[x, y] = (r, g, b, 255) if a >= 110 else (0, 0, 0, 0)
    out = sm.copy()
    po = out.load()
    for x in range(32):
        for y in range(32):
            if px[x, y][3] == 0:
                for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    nx, ny = x + dx, y + dy
                    if 0 <= nx < 32 and 0 <= ny < 32 and px[nx, ny][3] == 255 and px[nx, ny][:3] != (0, 0, 0):
                        po[x, y] = (22, 22, 30, 255)
                        break
    return out


if __name__ == "__main__":
    img = mjolnir_img()
    img.save("/tmp/mjolnir.png")
    img.resize((256, 256), Image.NEAREST).save("/tmp/mjolnir_x8.png")
