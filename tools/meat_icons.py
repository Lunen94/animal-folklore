# 고기 아이콘 (16x16): 고기마다 실제 부위 모양을 따른다. ancient_gen.ITEMS 가 부른다.
#   글립토돈 → 둥근 목살 스테이크 · 바다소 → 두꺼운 지방이 덮인 덩이 · 매머드 → 뼈 붙은 정강이 덩이
#   엔텔로돈 → 삼겹살 두 줄 · 엘크 → 기름기 없는 검붉은 등심 (구우면 단면이 분홍) · 모아 → 큰 북채
#   도도 → 털 뽑은 통 새 (구우면 노릇한 통구이) · 암모나이트 → 돌돌 말린 흰 살
import math
from sea_gen import Tex, mix, outline

SEAR = (120, 66, 36)          # 구운 겉면
SEAR_D = (78, 40, 22)         # 석쇠 자국


def _draw(seed, fn, line):
    """fn(x, y) -> 색 또는 None. 위·왼쪽 가장자리는 밝게, 아래·오른쪽은 어둡게 해 입체감을 준다."""
    T = Tex(16, 16, seed)
    grid = [[fn(x, y) for y in range(16)] for x in range(16)]
    for x in range(16):
        for y in range(16):
            c = grid[x][y]
            if c is None: continue
            up = y == 0 or grid[x][y - 1] is None
            lf = x == 0 or grid[x - 1][y] is None
            dn = y == 15 or grid[x][y + 1] is None
            rt = x == 15 or grid[x + 1][y] is None
            if up or lf: c = mix(c, (255, 255, 255), 0.16)
            elif dn or rt: c = mix(c, (0, 0, 0), 0.22)
            T.px(x, y, c, 3)
    outline(T, line)
    return T.img


def _ell(x, y, cx, cy, rx, ry, rot=0.0):
    """회전한 타원 안의 정규화 좌표 (u, v) 와 반지름비 r."""
    dx, dy = x - cx, y - cy
    ca, sa = math.cos(rot), math.sin(rot)
    u, v = (dx * ca + dy * sa) / rx, (-dx * sa + dy * ca) / ry
    return u, v, math.hypot(u, v)


def neck_steak(cooked, seed=11):
    """글립토돈: 두툼한 둥근 목살. 가운데서 소용돌이치는 흰 기름결, 테두리에 얇은 지방."""
    RED, FAT = (196, 64, 72), (244, 214, 210)
    def f(x, y):
        u, v, r = _ell(x, y, 7.5, 8.0, 7.0, 5.6, -0.25)
        if r > 1: return None
        if r > 0.86: return SEAR if cooked else FAT                              # 겉 지방 테
        ang = math.atan2(v, u)
        swirl = math.sin(ang * 2 + r * 9.0)                                       # 소용돌이 기름결
        if abs(swirl) < 0.22 and r > 0.15: return mix(FAT, SEAR, 0.55) if cooked else FAT
        if cooked:
            if (x + y) % 6 == 0 and r < 0.8: return SEAR_D                         # 석쇠 자국
            return mix(SEAR, (150, 90, 50), 0.4 + 0.3 * (1 - r))
        return mix(RED, (150, 40, 48), r * 0.5)
    return _draw(seed, f, (100, 30, 36) if not cooked else (56, 30, 18))


def fat_slab(cooked, seed=13):
    """바다소: 두꺼운 흰 지방층이 위를 덮은 큼직한 덩이 (옆에서 본 단면)."""
    RED, FAT = (160, 44, 56), (246, 232, 206)
    def f(x, y):
        if not (1 <= x <= 14 and 4 <= y <= 13): return None
        if (x, y) in ((1, 4), (14, 4), (1, 13), (14, 13), (2, 4), (13, 4)): return None   # 둥근 모서리
        top = 4 + (1 if x in (1, 2, 13, 14) else 0)
        if y < top: return None
        if y <= 6: return (232, 190, 120) if cooked else FAT                       # 위 지방층
        if y == 7: return (210, 170, 110) if cooked else (236, 206, 196)           # 지방과 살 경계
        if cooked: return SEAR_D if (x * 2 + y) % 9 == 0 else mix(SEAR, (150, 80, 46), (13 - y) / 8)
        if (x * 3 + y * 5) % 11 == 0: return (230, 190, 186)                        # 잔 기름결
        return mix(RED, (120, 30, 40), (y - 7) / 7)
    return _draw(seed, f, (96, 28, 36) if not cooked else (60, 32, 18))


def shank(cooked, seed=21):
    """매머드: 굵은 뼈가 양 끝으로 튀어나온 큼직한 정강이 덩이."""
    RED, FAT = (180, 56, 60), (238, 206, 198)
    BONE, BONE_D = (240, 232, 212), (200, 188, 164)
    def f(x, y):
        # 뼈: 왼쪽 아래 → 오른쪽 위 대각선
        t = (x - y) / 2.0
        d = abs((x + y) - 15.0) / 1.414
        if d <= 1.1 and abs(t) <= 7.0:
            if abs(t) >= 5.2: return BONE if (x + y) % 2 else BONE_D                # 양 끝 뼈 머리
        u, v, r = _ell(x, y, 7.5, 7.5, 5.6, 4.4, -0.785)
        if r <= 1:
            if cooked:
                if (x * 3 + y) % 7 == 0: return SEAR_D
                return mix(SEAR, (160, 96, 54), (1 - r) * 0.5)
            if abs(math.sin(u * 4.0 + v * 2.0)) < 0.18: return FAT                  # 근막 결
            return mix(RED, (130, 34, 40), r * 0.6)
        if d <= 1.1 and abs(t) <= 6.4: return BONE_D
        return None
    return _draw(seed, f, (90, 30, 32) if not cooked else (56, 30, 18))


def pork_belly(cooked, seed=25):
    """엔텔로돈: 삼겹살 두 줄. 분홍 살과 흰 지방이 겹겹이, 위 줄이 아래 줄에 조금 겹친다."""
    MEAT, MEAT_D, FAT = (232, 116, 122), (204, 86, 96), (250, 230, 224)
    CK, CK_D, CK_F = (196, 120, 70), (150, 84, 46), (236, 200, 140)
    layers = (FAT, MEAT, MEAT, FAT, MEAT_D, MEAT_D)                               # 위에서 아래로 겹 (살이 더 두껍게)
    def strip(x, y, x0, x1, y0):
        if not (x0 <= x <= x1 and y0 <= y < y0 + 6): return None
        if (x in (x0, x1)) and y in (y0, y0 + 5): return None
        k = y - y0
        wave = (1 if k == 2 else -1 if k == 4 else 0) if (x * 3 + y0) % 7 == 0 else 0   # 지방 결이 군데군데 물결친다
        c = layers[max(0, min(5, k + wave))]
        if cooked:
            c = CK_F if c == FAT else (CK if c == MEAT else CK_D)
            if (x - y) % 5 == 0: c = SEAR_D                                         # 노릇한 줄 자국
        return c
    def f(x, y):
        a = strip(x, y, 2, 15, 1)                                                   # 위 줄 (앞)
        return a if a is not None else strip(x, y, 0, 13, 8)                        # 아래 줄
    return _draw(seed, f, (110, 40, 48) if not cooked else (70, 38, 20))


def venison_loin(cooked, seed=27):
    """엘크: 기름기 없는 검붉은 등심 덩이. 구우면 겉은 짙게 그을리고 잘린 단면 둘이 분홍빛."""
    RED, RED_D = (150, 30, 42), (110, 20, 32)
    def f(x, y):
        u, v, r = _ell(x, y, 8.0, 8.0, 7.4, 4.6, -0.35)
        if r > 1: return None
        if cooked:                                                                  # 잘린 단면: 짙은 겉면 안쪽이 분홍
            if r > 0.8: return SEAR_D if (x + y) % 3 else (60, 30, 18)
            if r > 0.66: return SEAR
            return mix((236, 140, 140), (204, 96, 100), r / 0.66)
        if r < 0.9 and abs(math.sin(u * 6.0)) < 0.12: return (196, 120, 120)       # 아주 가는 결
        return mix(RED, RED_D, r)
    return _draw(seed, f, (70, 14, 24) if not cooked else (44, 22, 14))


def drumstick(cooked, seed=31):
    """모아: 큼직한 북채. 둥근 살덩이 끝에서 뼈가 비스듬히 나오고 뼈머리가 둘로 갈라진다."""
    SKIN, SKIN_D = (236, 184, 160), (208, 146, 126)
    CK, CK_L = (184, 106, 46), (222, 150, 70)
    BONE = (244, 238, 222)
    def f(x, y):
        u, v, r = _ell(x, y, 6.2, 6.2, 5.6, 4.4, 0.785)
        if r <= 1:
            if cooked: return CK_L if (u < -0.3 and v < 0.2) else CK
            if (x * 5 + y * 3) % 13 == 0: return (250, 220, 206)                    # 오돌토돌한 껍질
            return mix(SKIN, SKIN_D, r)
        # 뼈 줄기 (살 끝에서 오른쪽 아래로)
        if 9 <= x <= 13 and 9 <= y <= 13 and abs(x - y) <= 1: return BONE
        if (x, y) in ((14, 12), (12, 14), (13, 14), (14, 13), (15, 13), (13, 15)): return BONE   # 갈라진 뼈머리
        return None
    return _draw(seed, f, (120, 70, 56) if not cooked else (80, 44, 18))


def whole_bird(cooked, seed=33):
    """도도: 털을 뽑은 통 새 (생닭처럼). 둥근 몸통 위로 두 북채가 솟는다. 구우면 노릇한 통구이."""
    SKIN, SKIN_D, SKIN_L = (240, 214, 186), (214, 180, 150), (252, 236, 214)
    CK, CK_D, CK_L = (196, 116, 44), (150, 80, 28), (232, 168, 80)
    BONE = (244, 238, 222)
    def f(x, y):
        u, v, r = _ell(x, y, 7.5, 7.0, 6.6, 5.2)
        legs = [_ell(x, y, cx, 11.6, 1.8, 3.2, rot) for cx, rot in ((3.8, 0.7), (11.2, -0.7))]   # 아래로 벌어진 두 다리
        in_leg = any(l[2] <= 1 for l in legs)
        if (x, y) in ((1, 14), (2, 15), (14, 14), (13, 15)): return BONE             # 다리 끝 뼈마디
        if r > 1 and not in_leg: return None
        base, dark, light = (CK, CK_D, CK_L) if cooked else (SKIN, SKIN_D, SKIN_L)
        if in_leg and r > 0.85: return base if y < 13 else dark
        if abs(u) < 0.08 and v < 0.5: return dark                                   # 가슴 한가운데 골
        if r > 0.86: return dark
        if u < -0.2 and v < -0.05: return light                                     # 빛 받은 가슴살
        if cooked and (x * 2 + y) % 9 == 0: return CK_L
        return base
    return _draw(seed, f, (130, 100, 80) if not cooked else (90, 46, 16))


def coiled_flesh(cooked, seed=35):
    """암모나이트: 껍데기에서 꺼낸 돌돌 말린 흰 살."""
    W, W_D = (246, 230, 220), (222, 196, 186)
    CK, CK_D = (226, 170, 110), (184, 120, 66)
    def f(x, y):
        dx, dy = x - 7.5, y - 8.0
        r = math.hypot(dx, dy)
        if r > 6.8: return None
        ang = math.atan2(dy, dx)
        groove = (r - 0.75 * (ang + math.pi)) % 2.6                                # 나선 홈
        if groove < 0.9 and r > 0.8: return CK_D if cooked else (214, 150, 150)                 # 붉은 줄 (껍질 막)
        return (CK if cooked else W) if r < 5.2 else (CK_D if cooked else W_D)
    return _draw(seed, f, (140, 100, 96) if not cooked else (90, 56, 26))
