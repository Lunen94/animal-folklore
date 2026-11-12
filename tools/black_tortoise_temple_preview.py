# 현무 해저 신전 단면 미리보기 (BlackTortoiseTemplePiece.blockAt 를 그대로 옮김).
import math, sys
from PIL import Image, ImageDraw, ImageFont
R, H, WALL, POOL_DZ, POOL_R, POOL_DEPTH = 32, 24, 2, -16, 10, 12
SHAFT_Z = R + 2; FY = 31; SEA = 63; seaDy = SEA - FY
def inside(dx, dy, dz): return dy >= 1 and (dx*dx + dz*dz) / (R*R) + dy*dy / (H*H) < 1
def block(dx, dy, dz):
    r = math.hypot(dx, dz)
    so = abs(dx) <= 2 and SHAFT_Z - 1 <= dz <= SHAFT_Z + 3; si = abs(dx) <= 1 and SHAFT_Z <= dz <= SHAFT_Z + 2
    if so and 0 <= dy <= seaDy + 3:
        if dy == 0: return "brick"
        if dz == SHAFT_Z - 1 and abs(dx) <= 1 and 1 <= dy <= 3: return "air"
        if si: return "ladder" if (dx == 0 and dz == SHAFT_Z + 2 and dy <= seaDy) else "air"
        if dy >= seaDy: return "brick" if dy == seaDy else "air"
        return "lantern" if (dy % 6 == 3 and dx == 0) else "brick"
    if abs(dx) <= 1 and R - 4 <= dz < SHAFT_Z and 1 <= dy <= 3: return "air"
    if abs(dx) <= 2 and R - 4 <= dz < SHAFT_Z and 0 <= dy <= 4 and not inside(dx, dy, dz): return "dark" if dy == 4 else "brick"
    if dy == seaDy and abs(dx) <= 4 and SHAFT_Z - 3 <= dz <= SHAFT_Z + 5: return "brick"
    if abs(dx) == 4 and dz in (SHAFT_Z - 3, SHAFT_Z + 5) and seaDy < dy <= seaDy + 4: return "lantern" if dy == seaDy + 4 else "dark"
    if dy == seaDy + 5 and abs(dx) <= 4 and SHAFT_Z - 3 <= dz <= SHAFT_Z + 5: return "dark"
    if dx == 0 and dz == 0 and dy == 1: return "altar"
    pr = math.hypot(dx, dz - POOL_DZ)
    if pr <= POOL_R + 1 and -POOL_DEPTH - 1 <= dy <= 0:
        if pr <= POOL_R and dy >= -POOL_DEPTH: return "water"
        return "lantern" if dy == 0 else "dark"
    if r > R + WALL + 0.5: return None
    if dy >= 1:
        if inside(dx, dy, dz): return "air"
        outer = (dx*dx + dz*dz) / ((R+WALL)**2) + dy*dy / ((H+WALL)**2)
        if outer >= 1: return None
        a = math.atan2(dz, dx); q = (a + math.pi) / (math.pi / 8); seg = math.floor(q); edge = abs(q - round(q))
        if dy <= 8: return "lantern" if (edge < 0.12 and 2 <= dy <= 7) else "brick"
        if dy <= 14:
            if seg % 2 == 0 and edge > 0.2 and 10 <= dy <= 13: return "glass"
            return "lantern" if dy in (9, 14) else "dark"
        return "lantern" if r < 3 else "dark"
    if dy == 0:
        if r < 1: return "brick"
        ring = math.floor(r)
        if ring % 6 == 0:
            st = (math.atan2(dz, dx) + math.pi) / (math.pi / 6)
            if ring in (12, 24) and abs(st - round(st)) < 0.08: return "lantern"
            return "brick"
        return "lantern" if r < 4 else "dark"
    if dy >= -4: return "brick"
    return None
COL = {"brick": (92, 160, 150), "dark": (40, 80, 74), "lantern": (210, 240, 230), "glass": (190, 230, 240), "air": (250, 250, 245),
       "water": (40, 90, 200), "ladder": (150, 110, 60), "altar": (20, 20, 30), None: (30, 70, 150)}
FONT = ImageFont.truetype("/usr/share/fonts/opentype/noto/NotoSansCJK-Black.ttc", 20)
S = 7
# 옆 단면 (x = 0): 가로 dz(북 -> 남), 세로 dy
side = Image.new("RGB", ((2*R + 16) * S, (seaDy + 26) * S), COL[None]); d = ImageDraw.Draw(side)
for dz in range(-R - 4, R + 12):
    for dy in range(-16, seaDy + 8):
        b = block(0, dy, dz)
        c = COL[b] if b else ((30, 70, 150) if dy < seaDy else (150, 200, 240))
        if b is None and dy < -4 and math.hypot(0, dz) <= R + WALL: c = (90, 90, 90)
        x0 = (dz + R + 4) * S; y0 = (seaDy + 8 - dy) * S
        d.rectangle([x0, y0, x0 + S - 1, y0 + S - 1], fill=c)
d.text((10, 10), "옆 단면 (왼쪽이 북쪽): 북쪽 연못(파랑) · 가운데 제단(검정) · 남쪽 사다리 통로 → 수면 위 정자", fill=(255, 255, 255), font=FONT)
# 위에서 본 바닥 (dy = 0)
top = Image.new("RGB", ((2*R + 16) * S, (2*R + 20) * S), COL[None]); d2 = ImageDraw.Draw(top)
for dx in range(-R - 6, R + 8):
    for dz in range(-R - 6, R + 12):
        b = block(dx, 0, dz); b1 = block(dx, 1, dz)
        c = COL[b] if b else COL[None]
        if b1 == "altar": c = COL["altar"]
        x0 = (dx + R + 6) * S; y0 = (dz + R + 6) * S
        d2.rectangle([x0, y0, x0 + S - 1, y0 + S - 1], fill=c)
d2.text((10, 10), "바닥 (위가 북쪽)", fill=(255, 255, 255), font=FONT)
W = side.width + top.width
sheet = Image.new("RGB", (W, max(side.height, top.height)), (20, 30, 40)); sheet.paste(side, (0, 0)); sheet.paste(top, (side.width, 0))
sheet.save(sys.argv[1])
