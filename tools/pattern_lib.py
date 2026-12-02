# 몹 텍스처용 '있을 법한' 무늬: 규칙 격자·체크 대신 부드러운 값 잡음, 등은 짙고 배는 옅은 음영,
# 불규칙한 호랑이 줄·얼룩·반점·비늘판·용암 틈·곱슬 털.  (x, y)는 한 면 안의 좌표, w·h는 면 크기.
import math


def _h(ix, iy, seed):
    n = (ix * 374761393 + iy * 668265263 + seed * 2147483647) & 0xFFFFFFFF
    n = ((n ^ (n >> 13)) * 1274126177) & 0xFFFFFFFF
    return ((n ^ (n >> 16)) & 0xFFFF) / 65535.0


def vnoise(x, y, s=4.0, seed=0):
    """부드러운 값 잡음 0..1 (크기 s 픽셀)."""
    fx, fy = x / s, y / s
    ix, iy = math.floor(fx), math.floor(fy)
    tx, ty = fx - ix, fy - iy
    tx, ty = tx * tx * (3 - 2 * tx), ty * ty * (3 - 2 * ty)
    a, b = _h(ix, iy, seed), _h(ix + 1, iy, seed)
    c, d = _h(ix, iy + 1, seed), _h(ix + 1, iy + 1, seed)
    return a + (b - a) * tx + (c - a) * ty + (a - b - c + d) * tx * ty


def fbm(x, y, s=6.0, seed=0):
    return 0.6 * vnoise(x, y, s, seed) + 0.3 * vnoise(x, y, s / 2, seed + 7) + 0.1 * vnoise(x, y, s / 4, seed + 13)


def tone(c, d):
    return tuple(max(0, min(255, int(v + d))) for v in c[:3])


def mix(a, b, t):
    t = max(0.0, min(1.0, t))
    return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))


def soft(c, x, y, amp=7, s=5.0, seed=0):
    """바탕색에 부드러운 얼룩 (amp 만큼 밝기 흔들림)."""
    return tone(c, (fbm(x, y, s, seed) - 0.5) * 2 * amp)


def shade(base, belly, k, y, h, seed=0, x=0, amp=6):
    """등(top)은 짙게, 옆면은 위에서 아래로 배 색으로, 배(bottom)는 옅게."""
    if k == "top":
        c = tone(base, -10)
    elif k == "bottom":
        c = belly
    elif k in ("west", "east", "north", "south"):
        t = y / max(1, h - 1)
        c = mix(tone(base, -6), base, t * 1.4) if t < 0.72 else mix(base, belly, (t - 0.72) / 0.28)
    else:
        c = base
    return soft(c, x, y, amp, 5.0, seed)


def tiger(x, y, period=5.5, width=0.32, seed=0, s=3.0):
    """불규칙한 호랑이 줄 (x 방향으로 반복, 끝이 가늘어지고 휘어짐). 줄이면 True."""
    wob = (vnoise(x, y, s, seed) - 0.5) * 2.2 + (vnoise(x, y * 0.5, 7, seed + 3) - 0.5) * 1.5
    ph = ((x + wob) / period) % 1.0
    taper = width * (0.55 + 0.9 * vnoise(x // 3, y, 3.0, seed + 9))
    return ph < taper


def spots(x, y, cell=5, r=1.3, seed=0, chance=0.8):
    """흩어진 둥근 반점: 격자마다 한 점을 흔들어 놓고 크기도 다르게."""
    cx, cy = math.floor(x / cell), math.floor(y / cell)
    for ix in (cx - 1, cx, cx + 1):
        for iy in (cy - 1, cy, cy + 1):
            if _h(ix, iy, seed + 5) > chance: continue
            px = (ix + 0.15 + 0.7 * _h(ix, iy, seed)) * cell
            py = (iy + 0.15 + 0.7 * _h(ix, iy, seed + 1)) * cell
            rr = r * (0.7 + 0.6 * _h(ix, iy, seed + 2))
            if (x - px) ** 2 + (y - py) ** 2 <= rr * rr: return True
    return False


def rosette(x, y, cell=6, r=1.6, seed=0):
    """표범 꽃무늬: 테두리는 짙고 안은 바탕보다 조금 짙음. 0 없음, 1 안, 2 테두리."""
    cx, cy = math.floor(x / cell), math.floor(y / cell)
    best = 9.0
    for ix in (cx - 1, cx, cx + 1):
        for iy in (cy - 1, cy, cy + 1):
            px = (ix + 0.2 + 0.6 * _h(ix, iy, seed)) * cell
            py = (iy + 0.2 + 0.6 * _h(ix, iy, seed + 1)) * cell
            rr = r * (0.8 + 0.5 * _h(ix, iy, seed + 2))
            best = min(best, math.hypot(x - px, y - py) / rr)
    return 2 if 0.75 <= best <= 1.25 else 1 if best < 0.75 else 0


def cracks(x, y, s=5.0, width=0.06, seed=0):
    """갈라진 틈(용암·나무껍질): 잡음의 등고선을 따라 이어지는 가는 선. 0..1 (1이면 틈 한가운데)."""
    n = fbm(x, y, s, seed)
    d = abs(n - 0.5)
    return max(0.0, 1.0 - d / width)


def curls(x, y, seed=0):
    """곱슬 털(양털): 작은 덩이마다 위는 밝고 아래는 짙게. -1..1."""
    n = vnoise(x, y, 1.7, seed)
    m = vnoise(x, y + 0.8, 1.7, seed)
    return max(-1.0, min(1.0, (n - m) * 4))


def lava_rock(rock, lava, x, y, seed=0, s=6.0, width=0.07):
    """검게 식은 바위에 이어진 용암 틈: 한가운데는 밝은 용암, 둘레는 달아오른 빛."""
    c = cracks(x, y, s, width, seed)
    if c > 0.55:
        return mix(lava, (255, 230, 140), (c - 0.55) * 1.6)
    if c > 0.2:
        return mix(soft(rock, x, y, 6, 4.0, seed), (190, 60, 20), (c - 0.2) * 1.8)
    return soft(rock, x, y, 8, 4.0, seed)
