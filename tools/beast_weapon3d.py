# 신수 무기 5종 입체 아이템 모델 (기린 지팡이 · 청룡 지팡이 · 현무 전투망치 · 주작 활 · 백호 클로).
# 외형 기준: 사용자 첨부 무기 그림 (2026-12-10). 손에 들면 입체, 가방(인벤토리)·바닥·액자에서는 2D 그림.
# 무기 좌표: 세운 상태 (아래 자루 → 위 머리), 손잡이 = (8, 1.6, 8). 통째로 z축 -45° 돌려 바닐라 검 그림처럼 오른쪽 위를 향하게 한다.
# 활: 활대가 세로(y), 볼록한 쪽이 +x, 통째로 +45° 돌려 바닐라 활 그림과 같은 방향.
import os, sys, json, math
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import weapon3d_designs as W2
from PIL import Image

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")
A = os.path.join(ROOT, "src/main/resources/assets/animalfolklore")
NS = "animalfolklore"

def C(h): return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (255,)
COL = {
    "gold": C("e8b830"), "gold_d": C("a8781c"), "gold_l": C("ffe27a"), "ivory": C("f6efdc"), "ivory_d": C("d6ccb0"),
    "jade": C("2fc48a"), "jade_l": C("9ff2cc"), "jade_d": C("17785a"),
    "blue": C("2456c8"), "blue_d": C("163a8c"), "cyan": C("3fb8d8"), "teal": C("3fe0c8"), "teal_l": C("c0fff4"), "silver": C("dfe4ec"), "silver_d": C("8a93a4"),
    "cloud": C("eef0f4"), "yellow": C("ffe060"),
    "shell": C("2e2c38"), "shell_d": C("1a1920"), "shell_l": C("4a4856"), "bronze": C("c8a860"), "bronze_d": C("8a7240"), "sea": C("38c0a0"), "sea_d": C("1d7a66"),
    "red": C("d0302a"), "red_d": C("8c1a1c"), "orange": C("ff8a2a"), "amber": C("ffb030"), "string": C("f0e0b0"), "wood": C("7a3a1c"),
    "neth": C("3e3644"), "neth_d": C("26202a"), "neth_l": C("5c5066"), "tshell": C("27331f"), "tgreen": C("6a9a48"), "scale_b": C("1f5fc0"), "scale_c": C("3fc8e8"),
    "white": C("f4f3ef"), "white_d": C("c4c1b8"), "ink": C("1c1c22"), "steel": C("d8dce6"), "steel_d": C("9aa0ae"), "grip": C("2a2a30"),
    # 이무기 창 · 얼어붙은 전쟁둔기 (사용자 시안 2026-12-22)
    "hide": C("4c241c"), "hide_d": C("30161a"), "cu": C("8e4426"), "adam": C("c8643a"), "adam_l": C("f6c98a"), "adam_d": C("7c2a24"), "fang": C("ece6d2"), "fang_d": C("beb496"),
    "ori": C("aab6d6"), "ori_l": C("eef1fa"), "ori_d": C("5f76a4"), "fbone": C("dcdcd2"), "fbone_l": C("d6e8f0"), "fbone_d": C("a8c0ce"), "ice": C("bfe2f6"), "fgrip": C("46302a"), "fgrip_d": C("2e1f1c"),
}
KEYS = list(COL)
TEXW, TEXH = 256, 128   # 색마다 8×8 칸: 얼룩과 결이 있어 면이 밋밋하지 않다 (2026-12-23)

def _n(i, j, k):
    v = (i * 374761393 + j * 668265263 + k * 1274126177) & 0xffffffff
    v = ((v ^ (v >> 13)) * 1274126177) & 0xffffffff
    return ((v ^ (v >> 16)) & 0xffff) / 65535.0

def palette():
    img = Image.new("RGBA", (TEXW, TEXH), (0, 0, 0, 0))
    for k, name in enumerate(KEYS):
        x, y = (k % 32) * 8, (k // 32) * 8
        for dx in range(8):
            for dy in range(8):
                m = 1.0 + 0.20 * (_n(dx, dy, k) - 0.5) + (0.05 if (dx + dy) % 5 == 0 else 0)
                img.putpixel((x + dx, y + dy), tuple(max(0, min(255, int(v * m))) for v in COL[name][:3]) + (255,))
    return img

def uv(name, w=1, h=1, seed=0):
    """면 크기(칸)에 맞춰 색 칸에서 잘라 쓴다: 1 단위 ≈ 1 텍셀."""
    k = KEYS.index(name)
    if k >= 32 * (TEXH // 8): raise SystemExit("팔레트 자리 모자람")
    w, h = max(1, min(8, round(w))), max(1, min(8, round(h)))
    x = (k % 32) * 8 + int(_n(seed, 1, k) * (8 - w + 0.999)); y = (k // 32) * 8 + int(_n(seed, 2, k) * (8 - h + 0.999))
    return [x * 16 / TEXW, y * 16 / TEXH, (x + w) * 16 / TEXW, (y + h) * 16 / TEXH]

class Box:
    def __init__(self, x, y, z, w, h, d, col, rot=0.0, pivot=None, top=None):
        self.f = (x, y, z); self.t = (x + w, y + h, z + d); self.col = col; self.rot = rot
        self.pivot = pivot if pivot is not None else (x + w / 2, y + h / 2, z + d / 2); self.top = top

def B(cx, y0, cz, w, h, d, col, **k):
    """가운데 (cx, cz) 기준 세운 상자."""
    return Box(cx - w / 2, y0, cz - d / 2, w, h, d, col, **k)

# ---------------------------------------------------------------- 무기 모양 (세운 좌표, 손잡이 y≈1.6)
def qilin_staff():
    L = []
    L += [B(8, -6, 8, 1.6, 1.4, 1.6, "gold"), B(8, -5.6, 8, 2.2, 1.6, 2.2, "jade")]           # 물미 + 옥
    L += [B(8, -4.2, 8, 1.4, 22, 1.4, "ivory")]                                               # 상아 자루
    for y, c in ((0, "gold"), (3.2, "jade"), (6, "gold"), (10, "gold"), (11.2, "jade"), (12.6, "gold")):
        L.append(B(8, y, 8, 1.8, 1.0, 1.8, c))
    L += [B(8, 17.5, 8, 2.4, 1.2, 2.4, "gold"), B(8, 18.6, 8, 3.0, 1.0, 3.0, "gold_l")]         # 머리 받침
    # 가지 뿔 두 줄기: 받침에서 바깥 위로 22.5° → 끝에서 곧게 위로, 중간에서 바깥 45° 가지, 끝에서 안쪽 45° 가지
    for sd in (-1, 1):
        bx = 8 + sd * 1.0
        L.append(B(bx, 19.2, 8, 1.3, 6.4, 1.3, "gold", rot=-sd * 22.5, pivot=(bx, 19.2, 8)))
        ex, ey = bx + sd * 6.0 * math.sin(math.radians(22.5)), 19.2 + 6.0 * math.cos(math.radians(22.5))
        L.append(B(ex, ey - 0.6, 8, 1.2, 3.6, 1.2, "gold"))
        L.append(B(ex, ey + 2.4, 8, 1.0, 2.6, 1.0, "gold_l", rot=sd * 45, pivot=(ex, ey + 2.6, 8)))
        mx_, my_ = bx + sd * 3.0 * math.sin(math.radians(22.5)), 19.2 + 3.0 * math.cos(math.radians(22.5))
        L.append(B(mx_, my_, 8, 1.0, 3.2, 1.0, "gold", rot=-sd * 45, pivot=(mx_, my_, 8)))
        L.append(B(mx_ + sd * 0.4, my_ - 1.2, 8, 1.8, 1.2, 1.8, "cloud"))                       # 구름 장식
        L.append(B(8 + sd * 2.6, 17.6, 8, 0.6, 1.6, 0.6, "gold"))                               # 술 끈
        L.append(B(8 + sd * 2.6, 15.0, 8, 1.0, 2.8, 1.0, "jade"))                               # 옥 술
        L.append(B(8 + sd * 1.8, 18.8, 8, 1.8, 0.6, 0.8, "gold"))                                # 술 받침
    L += [B(8, 21.6, 8, 2.8, 2.8, 2.8, "jade"), B(8, 22.4, 6.6, 1.2, 1.2, 0.4, "jade_l")]           # 옥 보주
    return L

def dragon_spear():
    L = []
    L += [B(8, -7, 8, 1.2, 1.6, 1.2, "silver"), B(8, -5.6, 8, 1.8, 1.2, 1.8, "teal")]
    L += [B(8, -4.6, 8, 1.3, 21, 1.3, "blue")]                                                # 푸른 비늘 자루
    for y in (-1, 6.5):
        L.append(B(8, y, 8, 1.9, 1.2, 1.9, "silver")); L.append(B(8, y + 0.2, 7.0, 0.8, 0.8, 0.6, "teal"))
    # 자루를 감아 오르는 청룡 (몸 마디 지그재그 + 머리)
    for k in range(6):
        s = -1 if k % 2 == 0 else 1
        L.append(B(8 + s * 1.2, 8 + k * 1.4, 8, 1.4, 1.6, 1.6, "cyan" if k % 2 else "teal"))
    L += [B(8 - 1.6, 16.6, 8, 2.6, 2.0, 2.2, "teal"), B(8 - 3.2, 16.9, 8, 1.6, 1.2, 1.6, "teal_l"),   # 용머리 + 주둥이
          B(8 - 1.2, 18.6, 8, 0.6, 1.6, 0.6, "silver", rot=22.5, pivot=(8 - 1.2, 18.6, 8)),            # 뿔
          B(8 - 2.8, 17.5, 7.0, 0.5, 0.5, 0.4, "yellow"),
          B(8 + 2.4, 13.0, 8, 2.0, 1.2, 1.2, "cloud"), B(8 - 2.6, 9.5, 8, 2.0, 1.2, 1.2, "cloud")]      # 구름
    L += [B(8, 17.0, 8, 2.2, 1.0, 2.2, "silver"), B(8, 18.0, 8, 1.6, 1.0, 1.6, "silver_d")]         # 날 받침
    L += [B(8 - 1.6, 17.6, 8, 1.0, 2.2, 0.8, "silver", rot=45, pivot=(8 - 1.2, 18.0, 8)),
          B(8 + 1.6, 17.6, 8, 1.0, 2.2, 0.8, "silver", rot=-45, pivot=(8 + 1.2, 18.0, 8))]
    L += [B(8, 19.0, 8, 2.2, 5.0, 0.8, "silver"), B(8, 19.4, 8, 1.0, 5.6, 1.0, "teal"),               # 창날
          B(8, 24.0, 8, 1.4, 2.0, 0.7, "silver"), B(8, 25.8, 8, 0.6, 1.6, 0.6, "teal_l")]
    return L

def dragon_staff():
    """청룡 지팡이 (사용자 그림 2026-12-11): 푸른 자루 + 은 고리, 위에 S자로 휜 용의 목, 벌린 입에 번개 여의주."""
    L = []
    L += [B(8, -7.2, 8, 1.8, 1.4, 1.8, "silver"), B(8, -6.9, 6.9, 0.8, 0.8, 0.4, "teal_l"), B(8, -5.8, 8, 1.6, 0.6, 1.6, "silver_d")]   # 물미 + 보석
    L += [B(8, -5.4, 8, 1.4, 20.2, 1.4, "blue")]                                                # 푸른 자루
    L += [B(8, -0.6, 8, 1.6, 4.4, 1.6, "blue_d")]                                               # 감은 손잡이
    for y in (-1.4, 3.8, 9.0):
        L.append(B(8, y, 8, 1.9, 0.8, 1.9, "silver"))
    L += [B(8, 6.0, 8, 1.6, 0.6, 1.6, "teal"), B(8, 11.6, 8, 1.6, 0.6, 1.6, "teal")]
    L += [B(8, 13.4, 8, 2.0, 1.2, 2.0, "silver"), B(8, 13.7, 6.9, 0.7, 0.7, 0.3, "teal")]       # 목 받침 (회문 고리)
    # S자 목: 오른쪽(+x)으로 휘었다가 왼쪽 위로 돌아온다. 왼쪽(-x)에 옥빛 배.
    neck = [(8.3, 14.6), (9.2, 15.9), (9.9, 17.2), (9.9, 18.5), (9.3, 19.7), (8.4, 20.6)]
    for k, (x, y) in enumerate(neck):
        L.append(B(x, y, 8, 2.0, 1.5, 2.0, "blue"))
        L.append(B(x - 1.0, y + 0.2, 8, 0.4, 1.1, 1.4, "teal"))                                # 배
        L.append(B(x + 1.2, y + 0.4, 8, 1.4, 0.6, 0.8, "cyan", rot=-22.5, pivot=(x + 0.8, y + 0.7, 8)))   # 갈기
    L += [B(9.2, 16.4, 6.9, 0.8, 0.8, 0.2, "silver"), B(9.2, 16.4, 9.1, 0.8, 0.8, 0.2, "silver")]  # 은 소용돌이 장식
    for y, x in ((15.6, 7.6), (18.4, 8.4)):                                                    # 은 발톱
        L.append(B(x, y, 8, 1.2, 0.6, 1.2, "silver"))
        L.append(B(x - 0.7, y - 0.6, 8, 0.5, 0.9, 0.5, "silver"))
    # 머리: 왼쪽(-x)을 보고 입을 벌림
    L += [B(7.2, 20.8, 8, 3.2, 2.6, 2.8, "blue"),
          B(4.8, 22.8, 8, 2.8, 1.1, 2.4, "blue"), B(3.3, 23.0, 8, 0.6, 0.8, 1.8, "blue_d"),         # 윗턱 + 코
          B(5.0, 20.2, 8, 2.4, 0.7, 2.2, "blue"),                                                   # 아랫턱
          B(3.8, 22.3, 6.9, 0.4, 0.5, 0.3, "silver"), B(3.8, 22.3, 8.8, 0.4, 0.5, 0.3, "silver"),   # 송곳니
          B(4.0, 20.9, 6.9, 0.4, 0.5, 0.3, "silver"), B(4.0, 20.9, 8.8, 0.4, 0.5, 0.3, "silver"),
          B(6.6, 23.0, 8, 3.0, 0.4, 3.0, "silver"),                                                 # 은 눈썹 테
          B(6.0, 22.5, 6.5, 0.6, 0.4, 0.2, "teal_l"), B(6.0, 22.5, 9.5, 0.6, 0.4, 0.2, "teal_l")]    # 눈
    L += [B(4.0, 20.8, 8, 2.4, 2.1, 2.4, "cyan"), B(4.0, 21.4, 6.7, 1.0, 0.9, 0.3, "teal_l"), B(4.0, 21.4, 9.0, 1.0, 0.9, 0.3, "teal_l")]       # 여의주 (입 속)
    for z in (7.2, 8.8):                                                                         # 은 뿔: 뒤(+x) 위로
        L.append(B(7.8, 23.2, z, 0.6, 3.0, 0.6, "silver", rot=-45, pivot=(7.8, 23.4, z)))
        L.append(B(9.6, 24.6, z, 0.5, 1.6, 0.5, "silver"))
    for k, y in enumerate((21.0, 22.0, 23.0)):                                                   # 머리 뒤 갈기
        L.append(B(9.4 + k * 0.2, y, 8, 1.8, 0.7, 1.6, "cyan" if k % 2 else "teal", rot=-22.5, pivot=(8.8, y + 0.3, 8)))
    return L

def tortoise_hammer():
    """현무 전투망치 (사용자 그림 2026-12-11 '현무 중갑전사'): 긴 검은 자루(청동 띠·옥빛 줄), 가로로 누운 등갑 통 머리
    (팔각 단면, 청동 끝 테 + 옥빛 육각 끝면, 가운데 청동 뇌문 띠), 머리 위에 똬리 틀고 고개 든 뱀."""
    L = []
    L += [B(8, -8.0, 8, 2.4, 1.4, 2.4, "bronze"), B(8, -8.6, 8, 1.6, 0.8, 1.6, "shell")]          # 자루 끝
    L += [B(8, -6.6, 8, 1.8, 18.0, 1.8, "shell_d")]                                              # 검은 자루
    for y in (-5.6, 1.6, 8.6):
        L.append(B(8, y, 8, 2.3, 0.9, 2.3, "bronze"))
    for y0, y1 in ((-4.4, 0.8), (2.8, 7.6)):                                                     # 옥빛 줄 (앞·뒤)
        L.append(Box(7.7, y0, 6.95, 0.6, y1 - y0, 0.2, "sea")); L.append(Box(7.7, y0, 8.85, 0.6, y1 - y0, 0.2, "sea"))
    L += [B(8, 10.0, 8, 3.0, 1.2, 3.0, "bronze")]                                                # 머리 받침
    # 머리: 가로 등갑 통 두 개 (팔각 단면 = 두 상자 교차) + 가운데 청동 띠
    L += [Box(6.2, 11.0, 4.6, 3.6, 7.6, 6.8, "bronze"), Box(6.2, 11.4, 4.2, 3.6, 6.8, 7.6, "bronze"),
          Box(7.4, 13.6, 4.0, 1.2, 2.4, 0.3, "sea"), Box(7.4, 13.6, 11.7, 1.2, 2.4, 0.3, "sea")]          # 뇌문 자리
    for x0 in (0.0, 9.8):
        L += [Box(x0, 11.2, 4.6, 6.2, 7.2, 6.8, "shell"), Box(x0, 11.6, 4.2, 6.2, 6.4, 7.6, "shell"),
              Box(x0 + 2.7, 11.0, 4.4, 0.8, 7.6, 7.2, "bronze")]                                    # 통 가운데 청동 테
    for xe, sd in ((-0.5, -1), (16.0, 1)):                                                        # 끝면: 청동 테 + 옥빛 육각
        L += [Box(xe, 11.6, 4.6, 0.5, 6.4, 6.8, "bronze"), Box(xe, 12.0, 4.2, 0.5, 5.6, 7.6, "bronze"),
              Box(xe + (-0.15 if sd < 0 else 0.15), 12.6, 5.6, 0.5, 4.4, 4.8, "shell_l")]
        xs = xe + (-0.3 if sd < 0 else 0.3)
        L += [Box(xs, 13.2, 6.2, 0.5, 0.4, 3.6, "sea"), Box(xs, 16.0, 6.2, 0.5, 0.4, 3.6, "sea"),
              Box(xs, 13.2, 6.2, 0.5, 3.2, 0.4, "sea"), Box(xs, 13.2, 9.4, 0.5, 3.2, 0.4, "sea")]
    # 머리 위 뱀: 똬리 → 고개 들어 앞을 봄 (옥빛 눈)
    L += [Box(5.0, 18.6, 6.2, 6.0, 1.2, 3.6, "shell"), Box(6.0, 19.6, 6.8, 4.0, 1.2, 2.4, "shell"),
          Box(7.4, 20.6, 7.3, 1.4, 3.0, 1.4, "shell"), Box(6.4, 23.2, 7.2, 2.6, 1.4, 1.6, "shell"),
          Box(4.8, 23.0, 7.1, 1.8, 1.6, 1.8, "shell_l"), Box(4.6, 23.9, 6.9, 0.5, 0.5, 0.3, "teal_l"),
          Box(4.6, 23.9, 8.8, 0.5, 0.5, 0.3, "teal_l"), Box(5.4, 20.0, 6.0, 1.0, 0.4, 0.3, "sea")]
    return L

def tiger_greatsword():
    L = []
    L += [B(8, -6.6, 8, 2.0, 2.4, 1.2, "white"), B(8, -7.4, 8, 1.4, 1.0, 1.0, "white_d")]      # 흰 털 술
    L += [B(8, -4.4, 8, 1.2, 1.2, 1.2, "gold"), B(8, -3.6, 8, 1.4, 5.6, 1.4, "grip")]
    for y in (-2.6, -0.6, 1.4): L.append(B(8, y, 8, 1.6, 0.4, 1.6, "ink"))
    L += [B(8, 2.0, 8, 7.0, 1.6, 2.0, "steel_d"), B(8, 2.0, 8, 2.6, 2.6, 2.4, "steel")]        # 코등이
    for s in (-1, 1):
        L.append(B(8 + s * 3.8, 1.4, 8, 1.2, 2.8, 1.6, "steel", rot=-s * 22.5, pivot=(8 + s * 3.5, 2.8, 8)))
        L.append(B(8 + s * 1.6, 0.2, 8, 0.6, 1.6, 0.6, "white", rot=s * 22.5, pivot=(8 + s * 1.6, 1.0, 8)))    # 송곳니
    L += [B(8, 3.2, 6.6, 2.0, 2.0, 0.6, "white"), B(8 - 0.5, 4.4, 6.3, 0.4, 0.4, 0.3, "yellow"), B(8 + 0.5, 4.4, 6.3, 0.4, 0.4, 0.3, "yellow")]   # 호랑이 얼굴
    L += [B(8, 4.4, 8, 4.4, 15.0, 1.0, "white"), B(8, 4.4, 8, 5.0, 15.0, 0.6, "steel_d"), B(8, 19.4, 8, 3.2, 1.6, 0.9, "white"), B(8, 21.0, 8, 1.6, 1.4, 0.8, "steel")]
    for k, y in enumerate((6.0, 8.6, 11.2, 13.8, 16.4)):   # 칼날의 검은 줄 (양면)
        w = 2.6 if k % 2 == 0 else 3.2
        L.append(B(8 - 0.4 + (k % 2) * 0.8, y, 8, w, 0.8, 1.15, "ink", rot=22.5 * (1 if k % 2 else -1), pivot=(8, y + 0.4, 8)))
    return L

def tiger_claws():
    """백호 클로 (사용자 그림 2026-12-11): 주먹을 감싸는 검은 장갑 + 흰 털 손목 + 손등(바깥) 백호 얼굴 판 + 은 손마디 + 은 갈고리 발톱 셋.
    세운 좌표: 주먹 가운데 (8, 3, 8), 발톱이 +y (팔 끝 방향), 손등(바깥) = -x."""
    L = []
    L += [B(8, 0.6, 8, 5.0, 5.0, 5.0, "grip"),                                        # 장갑
          B(8, -2.4, 8, 6.6, 3.0, 6.6, "white"), B(8, -2.9, 8, 6.0, 0.6, 6.0, "white_d")]   # 흰 털 손목
    # 손등 백호 얼굴 판 (바깥 -x): 이마는 손목 쪽, 입은 손마디 쪽
    L += [Box(4.7, 0.9, 5.7, 0.9, 4.6, 4.6, "white"),
          Box(4.4, 1.6, 6.3, 0.4, 0.6, 1.0, "yellow"), Box(4.4, 1.6, 8.7, 0.4, 0.6, 1.0, "yellow"),     # 금빛 눈
          Box(4.4, 2.9, 7.5, 0.4, 0.8, 1.0, "ink"),                                                    # 코
          Box(4.4, 4.0, 6.6, 0.4, 0.5, 2.8, "ink"),                                                    # 입
          Box(4.5, 0.9, 5.8, 0.3, 0.5, 1.2, "ink"), Box(4.5, 0.9, 9.0, 0.3, 0.5, 1.2, "ink"),          # 이마 줄
          Box(4.3, 0.2, 5.6, 1.0, 1.0, 1.0, "white"), Box(4.3, 0.2, 9.4, 1.0, 1.0, 1.0, "white")]       # 귀
    c = W2.col
    for q in range(3):                                                                 # 털 손목 결 · 손등 호피 줄 (2026-12-23)
        for z in (5.0, 7.0, 9.0, 10.8): L.append(Box(4.4 + (q % 2) * .1, -3.6 + q * .5, z - .5 + q * .3, 7.2, .9, .8, c(("d4cecc", "f8f6f4", "e8e4e0")[q])))
        L.append(Box(4.55, 1.9 + q * 1.0, 5.6, .3, .45, .9 + .2 * (q % 2), "ink")); L.append(Box(4.55, 1.9 + q * 1.0, 9.5 - .2 * (q % 2), .3, .45, .9, "ink"))
    L += [Box(4.4, 2.4, 7.2, .5, 1.4, 1.6, "white_d"), Box(5.2, .8, 5.3, 5.6, 4.4, .3, c("3a3840")), Box(5.2, .8, 10.4, 5.6, 4.4, .3, c("3a3840")), B(8, -.2, 8, 5.6, .8, 5.6, "steel_d")]
    L += [B(8, 5.6, 8, 5.4, 1.0, 5.4, "steel")] + [Box(5.0, 5.4, z - .6, 6, 1.5, 1.2, "steel_d") for z in (6.3, 8.0, 9.7)]    # 은 손마디
    for z in (6.3, 8.0, 9.7):                                                          # 갈고리 발톱: 곧게 → 손바닥 쪽(+x)으로 휨
        L.append(Box(7.2, 6.6, z - 0.45, 0.9, 5.0, 0.9, "steel"))
        L.append(Box(7.25, 11.4, z - 0.4, 0.8, 3.4, 0.8, "steel_d", rot=-22.5, pivot=(7.65, 11.4, z)))
    return L

def guardian_sword():
    """사신검 (사용자 그림 2026-12-11 '사신수 네더라이트 검'): 네더라이트 날 + 가운데 청룡 비늘, 현무 등갑 코등이 + 뼈 가시,
    네더라이트 갈고리 날밑(녹색 줄), 백호 털가죽 손잡이, 네더라이트 자루 끝(녹색 띠), 주작 깃털 술."""
    L = []
    # 주작 깃털 술 (자루 끝 아래로 늘어짐)
    L += [B(8, -7.4, 8, 1.0, 1.0, 1.0, "gold")]
    for dx, ln, c in ((-1.0, 4.4, "red"), (0.0, 5.4, "red_d"), (1.0, 4.6, "red"), (-0.5, 3.2, "orange"), (0.6, 3.4, "orange")):
        L.append(B(8 + dx, -7.4 - ln, 8, 1.0, ln, 0.6, c))
    L += [B(8 + dx, -12.4, 8, 0.9, 1.4, 0.5, "amber") for dx in (-1.0, 1.0)]
    # 자루 끝 네더라이트 + 녹색 띠
    L += [B(8, -6.4, 8, 2.8, 2.0, 2.8, "neth"), B(8, -5.6, 8, 3.0, 0.6, 3.0, "tgreen")]
    # 백호 털가죽 손잡이: 흰 털에 검은 줄 고리, 위에 털 깃
    L += [B(8, -4.4, 8, 2.2, 7.4, 2.2, "white")]
    for y in (-3.6, -1.6, 0.6):
        L.append(B(8, y, 8, 2.35, 0.6, 2.35, "ink", rot=22.5, pivot=(8, y + 0.3, 8)))
    L += [B(8, 2.4, 8, 3.4, 1.2, 3.4, "white"), B(8, 2.2, 8, 2.8, 0.5, 2.8, "white_d")]
    # 현무 등갑 코등이 (볼록) + 녹색 테 + 뼈 가시
    L += [B(8, 3.4, 8, 5.4, 3.2, 3.6, "tshell"), B(8, 3.8, 8, 4.4, 2.4, 4.4, "tshell"), B(8, 3.2, 8, 5.8, 0.6, 4.0, "tgreen"),
          B(8, 4.6, 6.0, 3.0, 0.5, 0.3, "tgreen"), B(8, 4.6, 10.0, 3.0, 0.5, 0.3, "tgreen")]
    for sd in (-1, 1):
        L.append(B(8 + sd * 2.0, 6.4, 8, 0.8, 2.6, 0.8, "ivory", rot=-sd * 22.5, pivot=(8 + sd * 2.0, 6.4, 8)))
        L.append(B(8 + sd * 1.2, 6.4, 8.8, 0.6, 1.8, 0.6, "ivory_d", rot=-sd * 22.5, pivot=(8 + sd * 1.2, 6.4, 8.8)))
        # 네더라이트 갈고리 날밑: 옆으로 뻗고 끝이 위로 꺾임 + 녹색 줄
        L.append(B(8 + sd * 5.0, 4.0, 8, 4.4, 1.8, 2.0, "neth"))
        L.append(B(8 + sd * 5.0, 4.0, 7.0, 4.2, 0.5, 0.2, "tgreen"))
        L.append(B(8 + sd * 6.8, 5.6, 8, 1.6, 2.2, 2.0, "neth_l"))
    # 네더라이트 날 + 가운데 청룡 비늘 (양면, 파랑·청록 번갈아)
    L += [B(8, 6.6, 8, 4.2, 15.0, 1.2, "neth"), B(8, 6.6, 8, 4.6, 15.0, 0.8, "neth_d"),
          B(8, 21.6, 8, 3.2, 2.0, 1.1, "neth"), B(8, 23.6, 8, 1.8, 1.8, 1.0, "neth_l"), B(8, 25.4, 8, 0.8, 1.0, 0.8, "neth_l")]
    for k in range(7):
        y = 7.4 + k * 1.9
        c = "scale_b" if k % 2 == 0 else "scale_c"
        for z in (7.3, 8.5):
            L.append(Box(7.3, y, z, 1.4, 1.7, 0.2, c))
    return L

def bow(stage):
    """세로 활대 (y -2..18, 손잡이 y 8), 볼록한 쪽 +x, 화살은 +x 로. stage None/0/1/2 = 당기는 정도."""
    pull = {None: 0, 0: 1, 1: 2, 2: 3}[stage]
    L = []
    k_b = 0.16 + pull * 0.02           # 휘는 정도
    def xat(y): return 8 + 2.6 - k_b * (y - 8) ** 2 / 3.0
    # 활대: 1.6 높이 마디를 이어 붙임 (위·아래로 갈수록 -x 로 휨), 바깥(+x)에 깃털
    ys = [y / 10 for y in range(-16, 177, 16)]
    for y in ys:
        x = xat(y + 0.8)
        near = abs(y + 0.8 - 8) < 1.6
        L.append(B(x, y, 8, 1.4, 1.7, 1.4, "gold" if near else ("red" if abs(y - 8) < 6 else "red_d")))
        if not near and abs(y + 0.8 - 8) < 9:
            sd = 1 if y > 8 else -1
            L.append(B(x + 1.6, y + 0.2, 8, 2.0, 1.2, 0.5, "orange" if abs(y - 8) < 5 else "amber", rot=-22.5 * sd, pivot=(x + 0.7, y + 0.8, 8)))
    L += [B(xat(8) + 0.9, 7.4, 8, 0.6, 1.2, 0.9, "red")]                                           # 손잡이 보석
    L += [B(xat(13) + 1.8, 12.8, 8, 1.6, 1.6, 1.2, "orange"), B(xat(13) + 2.8, 13.2, 8, 0.9, 0.7, 0.7, "gold")]   # 새 머리
    top, bot = 17.5, -1.5
    tx = xat(top)
    L += [B(tx, top, 8, 1.6, 1.0, 1.6, "gold"), B(xat(bot), bot - 0.6, 8, 1.6, 1.0, 1.6, "gold")]  # 끝 장식
    # 활시위
    if pull == 0:
        L.append(Box(tx - 0.95, bot, 7.9, 0.3, top - bot + 0.5, 0.2, "string"))
    else:
        nx = tx - 0.8 - 9.5 * math.tan(math.radians(22.5))      # 22.5° 로 당긴 줄 → 시위 끝(nock)
        for sd, y0 in ((1, 8), (-1, 8)):
            ln = 9.5 / math.cos(math.radians(22.5))
            if sd > 0:
                L.append(Box(nx - 0.15, 8, 7.9, 0.3, ln, 0.2, "string", rot=-22.5, pivot=(nx, 8, 8)))
            else:
                L.append(Box(nx - 0.15, 8 - ln, 7.9, 0.3, ln, 0.2, "string", rot=22.5, pivot=(nx, 8, 8)))
        al = 12 + pull
        L += [Box(nx, 7.8, 7.8, al, 0.4, 0.4, "wood"), Box(nx + al, 7.5, 7.7, 1.4, 1.0, 0.6, "red"), Box(nx + al + 1.4, 7.8, 7.8, 0.6, 0.4, 0.4, "gold"),
              Box(nx - 0.3, 7.3, 7.9, 1.8, 1.4, 0.2, "orange")]
    return L

def mirror(boxes):
    """x=8 기준 좌우 뒤집기 (손에 든 활: 당길 때 화살이 앞을 보게 -45° 로 돌려 쓴다)."""
    out = []
    for b in boxes:
        nb = Box(16 - b.t[0], b.f[1], b.f[2], b.t[0] - b.f[0], b.t[1] - b.f[1], b.t[2] - b.f[2], b.col, rot=-b.rot,
                 pivot=(16 - b.pivot[0], b.pivot[1], b.pivot[2]))
        out.append(nb)
    return out

def hand_bow(stage):
    return mirror(bow(stage))

def imugi_spear():
    """이무기 창 (사용자 시안 2026-12-22): 금속가죽을 감은 자루, 아다만타이트 고리·물미, 양옆으로 휜 독니 갈고리가 달린 긴 창날."""
    L = [B(8, -9.0, 8, 0.7, 1.2, 0.7, "adam_l"), B(8, -7.9, 8, 1.2, 1.8, 1.2, "adam"), B(8, -6.2, 8, 1.9, 1.2, 1.9, "adam_l"), B(8, -5.0, 8, 1.6, 0.6, 1.6, "adam_d")]
    L.append(B(8, -4.6, 8, 1.2, 20.4, 1.2, "hide_d"))
    for k in range(10):                                                                     # 감긴 비늘: 엇갈린 금빛 끝
        y = -4.0 + k * 1.85; sd = -1 if k % 2 else 1
        L += [B(8, y, 8, 1.5, 1.2, 1.5, "hide"), B(8 + sd * 0.35, y + 0.2, 8, 1.0, 0.6, 1.7, "cu")]
    L += [B(8, 14.4, 8, 2.0, 0.9, 2.0, "adam"), B(8, 15.3, 8, 1.6, 0.9, 1.6, "adam_d"), B(8, 16.1, 8, 2.2, 1.2, 2.2, "adam_l"), B(8, 17.2, 8, 1.7, 1.2, 1.4, "adam")]
    for sd in (-1, 1):                                                                      # 독니 갈고리: 바깥으로 벌어졌다가 위로
        L.append(B(8 + sd * 1.0, 17.0, 8, 1.1, 2.8, 0.9, "adam", rot=-sd * 45, pivot=(8 + sd * 0.8, 17.4, 8)))
        L.append(B(8 + sd * 2.6, 18.6, 8, 0.9, 2.2, 0.8, "fang_d")); L.append(B(8 + sd * 2.5, 20.6, 8, 0.6, 1.5, 0.6, "fang"))
    for y, w, h in ((18.2, 1.8, 1.4), (19.4, 2.8, 2.4), (21.7, 2.3, 2.0), (23.6, 1.7, 1.8), (25.3, 1.1, 1.5), (26.7, 0.5, 1.2)):   # 창날: 밝은 날 + 가운데 짙은 등
        L += [B(8, y, 8, w, h, 0.5, "adam_l"), B(8, y, 8, max(0.3, w - 1.0), h, 0.8, "adam" if w > 1.2 else "adam_l")]
    L.append(B(8, 18.4, 8, 0.5, 6.4, 1.1, "adam_d"))
    return L

def frozen_war_mace():
    """얼어붙은 전쟁둔기 (사용자 시안 2026-12-22): 가죽 감은 손잡이, 위로 굵어지는 서리뼈 몸통을 오리할콘 띠 셋으로 조인 몽둥이."""
    L = [B(8, -8.0, 8, 1.8, 0.7, 1.8, "ori_d"), B(8, -7.4, 8, 2.5, 1.5, 2.5, "ori")]
    L.append(B(8, -6.0, 8, 1.7, 9.4, 1.7, "fgrip_d"))
    for k in range(5): L.append(B(8, -5.7 + k * 1.8, 8, 2.0, 1.1, 2.0, "fgrip"))
    L.append(B(8, 3.2, 8, 2.6, 1.3, 2.6, "ori"))
    for y, h, w in ((4.4, 3.6, 1.9), (7.8, 3.2, 2.4), (10.8, 3.0, 3.2), (13.6, 3.2, 4.1), (16.6, 3.6, 5.0), (20.0, 3.4, 5.4)):
        L += [B(8, y, 8, w, h, w, "fbone"), B(8 - w * 0.22, y + 0.3, 8, w * 0.42, h * 0.55, w + 0.3, "fbone_l"), B(8 + w * 0.25, y + h * 0.4, 8, w * 0.34, h * 0.45, w + 0.3, "fbone_d")]
    L += [B(6.4, 22.8, 7.2, 2.8, 1.9, 3.4, "fbone_l"), B(9.5, 22.6, 8.4, 2.6, 2.4, 3.2, "fbone"), B(8.6, 23.0, 6.6, 2.0, 1.2, 1.8, "fbone_d")]   # 뼈 끝 혹
    for y, w in ((11.6, 3.9), (15.2, 4.9), (19.0, 5.9)):                                      # 오리할콘 띠 + 리벳
        L += [B(8, y, 8, w, 1.4, w, "ori"), B(8, y + 1.1, 8, w + 0.1, 0.35, w + 0.1, "ori_l"), B(8, y - 0.35, 8, w + 0.05, 0.5, w + 0.05, "ori_d")]
        L += [B(8 - w * 0.25, y + 0.3, 8, 0.8, 0.8, w + 0.7, "ori_l"), B(8, y + 0.3, 8 - w * 0.0, w + 0.7, 0.8, 0.8, "ori_l")]
    L += [B(8, 12.4, 8, 0.8, 7.0, 5.5, "ori_d")]                                              # 띠를 잇는 세로 살
    for x, z, y, h in ((10.8, 7.0, 17.0, 2.2), (10.9, 8.6, 17.8, 1.4), (5.2, 8.4, 17.4, 1.8), (10.2, 8.0, 13.8, 1.6)):   # 고드름
        L.append(B(x, y, z, 0.5, h, 0.5, "ice"))
    return L

WEAPONS = {"imugi_spear": imugi_spear, "frozen_war_mace": frozen_war_mace, "qilin_staff": qilin_staff, "azure_dragon_staff": dragon_staff, "black_tortoise_hammer": tortoise_hammer,
           "white_tiger_claws": tiger_claws}

W2.register(globals())   # 2026-12-23: 납작하던 무기들

# ---------------------------------------------------------------- JSON (통째 회전과 상자 회전을 하나로 합침)
def compose(box, total_angle, origin):
    """상자 하나: 자기 pivot 기준 box.rot 만큼 돈 뒤 origin 기준 total_angle 만큼 → z축 회전 하나 (각 = 합, 중심 = 고정점)."""
    a1, a2 = math.radians(box.rot), math.radians(total_angle)
    ang = box.rot + total_angle
    if abs(box.rot) < 1e-9:
        return ang, origin
    def R(a, p): return (p[0] * math.cos(a) - p[1] * math.sin(a), p[0] * math.sin(a) + p[1] * math.cos(a))
    # T(x) = R2(R1(x - P) + P - O) + O
    P, O = box.pivot, origin
    def T(x):
        q = R(a1, (x[0] - P[0], x[1] - P[1])); q = (q[0] + P[0] - O[0], q[1] + P[1] - O[1]); q = R(a2, q); return (q[0] + O[0], q[1] + O[1])
    b = T((0.0, 0.0)); at = math.radians(ang)
    if abs(ang) < 1e-9:
        return 0.0, ("shift", b[0], b[1])
    m00, m01, m10, m11 = 1 - math.cos(at), math.sin(at), -math.sin(at), 1 - math.cos(at)
    det = m00 * m11 - m01 * m10
    qx = (b[0] * m11 - m01 * b[1]) / det; qy = (m00 * b[1] - m10 * b[0]) / det
    return ang, (qx, qy, origin[2])

ALLOWED = (-45.0, -22.5, 0.0, 22.5, 45.0)

def elements(boxes, total, origin=(8, 8, 8)):
    out = []
    for b in boxes:
        ang, org = compose(b, total, origin)
        ang = round(ang * 2) / 2
        if ang not in ALLOWED:   # 상자를 제 중심에서 90° 돌린 것(가로·세로 바꿈)으로 바꿔 허용 각도로
            cx, cy = (b.f[0] + b.t[0]) / 2, (b.f[1] + b.t[1]) / 2
            w, h = b.t[0] - b.f[0], b.t[1] - b.f[1]
            d = 90 if ang < -45 else -90          # B' = pivot 기준 -d 만큼 돌린 B, 회전은 +d
            a = math.radians(-d); P = b.pivot
            ncx = P[0] + (cx - P[0]) * math.cos(a) - (cy - P[1]) * math.sin(a)
            ncy = P[1] + (cx - P[0]) * math.sin(a) + (cy - P[1]) * math.cos(a)
            b = Box(ncx - h / 2, ncy - w / 2, b.f[2], h, w, b.t[2] - b.f[2], b.col, rot=b.rot + d, pivot=b.pivot)
            ang, org = compose(b, total, origin)
            ang = round(ang * 2) / 2
        if ang not in ALLOWED: raise SystemExit(f"허용되지 않는 각도 {ang}")
        f = [round(v, 3) for v in b.f]; t = [round(v, 3) for v in b.t]
        if isinstance(org, tuple) and org and org[0] == "shift":
            f = [round(f[0] + org[1], 3), round(f[1] + org[2], 3), f[2]]; t = [round(t[0] + org[1], 3), round(t[1] + org[2], 3), t[2]]
        for v in f + t:
            if not -16 <= v <= 32: raise SystemExit(f"범위 밖 {v}")
        e = {"from": f, "to": t, "_c": b.col}
        W_, H_, D_ = b.t[0] - b.f[0], b.t[1] - b.f[1], b.t[2] - b.f[2]
        e["faces"] = {d: {"uv": uv(b.col, a1, a2, len(out) * 7 + q), "texture": "#0"} for q, (d, a1, a2) in enumerate((("north", W_, H_), ("east", D_, H_), ("south", W_, H_), ("west", D_, H_), ("up", W_, D_), ("down", W_, D_)))}
        if ang != 0 and org[0] != "shift": e["rotation"] = {"angle": ang, "axis": "z", "origin": [round(org[0], 3), round(org[1], 3), round(org[2], 3)]}
        out.append(e)
    return out

HANDHELD = {
    "thirdperson_righthand": {"rotation": [0, -90, 55], "translation": [0, 4.0, 0.5], "scale": [0.85, 0.85, 0.85]},
    "thirdperson_lefthand": {"rotation": [0, 90, -55], "translation": [0, 4.0, 0.5], "scale": [0.85, 0.85, 0.85]},
    "firstperson_righthand": {"rotation": [0, -90, 25], "translation": [1.13, 3.2, 1.13], "scale": [0.68, 0.68, 0.68]},
    "firstperson_lefthand": {"rotation": [0, 90, -25], "translation": [1.13, 3.2, 1.13], "scale": [0.68, 0.68, 0.68]},
    "head": {"rotation": [0, 180, 0], "translation": [0, 13, 7], "scale": [1, 1, 1]},
}
BOW = {
    "thirdperson_righthand": {"rotation": [-80, 260, -40], "translation": [-1, -2, 2.5], "scale": [0.9, 0.9, 0.9]},
    "thirdperson_lefthand": {"rotation": [-80, -280, 40], "translation": [-1, -2, 2.5], "scale": [0.9, 0.9, 0.9]},
    "firstperson_righthand": {"rotation": [0, -90, 25], "translation": [1.13, 3.2, 1.13], "scale": [0.68, 0.68, 0.68]},
    "firstperson_lefthand": {"rotation": [0, 90, -25], "translation": [1.13, 3.2, 1.13], "scale": [0.68, 0.68, 0.68]},
}

CROSSBOW = {
    "thirdperson_righthand": {"rotation": [-90, 0, -60], "translation": [2, 0.1, -3], "scale": [0.9, 0.9, 0.9]},
    "thirdperson_lefthand": {"rotation": [-90, 0, 30], "translation": [2, 0.1, -3], "scale": [0.9, 0.9, 0.9]},
    "firstperson_righthand": {"rotation": [-90, 0, -55], "translation": [1.13, 3.2, 1.13], "scale": [0.68, 0.68, 0.68]},
    "firstperson_lefthand": {"rotation": [-90, 0, 35], "translation": [1.13, 3.2, 1.13], "scale": [0.68, 0.68, 0.68]},
}

def wjson(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    open(path, "w", encoding="utf-8").write(json.dumps(obj, ensure_ascii=False, indent=2) + "\n")

def model3d(name, boxes, total, display):
    wjson(os.path.join(A, "models/item", name + "_3d.json"),
          {"textures": {"0": f"{NS}:item/beast_weapon_palette", "particle": f"{NS}:item/{name.split('_3d')[0].replace('_pulling_0','').replace('_pulling_1','').replace('_pulling_2','').replace('crossbow_arrow','crossbow')}"},
           "elements": [{k: v for k, v in e.items() if k != "_c"} for e in elements(boxes, total)], "display": display})

def icon_model(name, tex):
    wjson(os.path.join(A, "models/item", name + ".json"), {"parent": "minecraft:item/generated", "textures": {"layer0": f"{NS}:item/{tex}"}})

def item_def(name, hand_model):
    wjson(os.path.join(A, "items", name + ".json"), {"model": {"type": "minecraft:select", "property": "minecraft:display_context",
          "cases": [{"when": ["gui", "ground", "fixed"], "model": {"type": "minecraft:model", "model": f"{NS}:item/{name}"}}],
          "fallback": hand_model}})

# 백호 클로: 주먹을 감싸게 (tools/weapon_motion.py 와 같은 손 계산으로 구한 값). 1인칭은 발톱이 앞, 손등이 위.
CLAW_HAND = dict(HANDHELD,
                 thirdperson_righthand={"rotation": [90, 0, 180], "translation": [0, -2, -3], "scale": [1, 1, 1]},
                 thirdperson_lefthand={"rotation": [-90, 0, 0], "translation": [0, -2, -3], "scale": [1, 1, 1]},
                 firstperson_righthand={"rotation": [-90, 180, 0], "translation": [0, 0, 0], "scale": [0.8, 0.8, 0.8]},
                 firstperson_lefthand={"rotation": [-90, 180, 0], "translation": [0, 0, 0], "scale": [0.8, 0.8, 0.8]})

# 기린 지팡이: 3인칭에서 늘어뜨린 손에 곧게 세워 쥠 (tools/weapon_motion.py 로 맞춘 값)
STAFF_HAND = dict(HANDHELD,
                  thirdperson_righthand={"rotation": [-110, -180, -140], "translation": [0.47, 1.84, 5.06], "scale": [0.85, 0.85, 0.85]},
                  thirdperson_lefthand={"rotation": [-110, 180, 140], "translation": [0.47, 1.84, 5.06], "scale": [0.85, 0.85, 0.85]})

# 우산: 기린 지팡이처럼 곧게 세워 들되 조금 높이. 1인칭은 갓이 앞을 가리지 않게 작고 비스듬히
UMBRELLA_HAND = dict(STAFF_HAND,
                     firstperson_righthand={"rotation": [0, -90, 38], "translation": [3.4, 4.2, 0], "scale": [0.5, 0.5, 0.5]},
                     firstperson_lefthand={"rotation": [0, 90, -38], "translation": [3.4, 4.2, 0], "scale": [0.5, 0.5, 0.5]})

def write():
    palette().save(os.path.join(A, "textures/item/beast_weapon_palette.png"))
    for name, ic in preview("ICONS").items(): ic.save(os.path.join(A, "textures/item", name + ".png"))
    for name, fn in WEAPONS.items():
        if name == "white_tiger_claws":
            model3d(name, fn(), 0.0, CLAW_HAND)
        else:
            model3d(name, fn(), -45.0, UMBRELLA_HAND if name == "karakasa_umbrella" else STAFF_HAND if name in ("qilin_staff", "azure_dragon_staff", "hundun_wand", "foxfire_wand") else HANDHELD)
        icon_model(name, name)
        item_def(name, {"type": "minecraft:model", "model": f"{NS}:item/{name}_3d"})
    # 사신검 (진화 무기): 손에는 입체, 가방·바닥·액자에는 사용자 그림 그대로 옮긴 아이콘 (tools/art/four_guardian_sword_icon.png)
    import shutil
    shutil.copy(os.path.join(os.path.dirname(os.path.abspath(__file__)), "art/four_guardian_sword_icon.png"), os.path.join(A, "textures/item/four_guardian_sword.png"))
    model3d("four_guardian_sword", guardian_sword(), -45.0, HANDHELD)
    icon_model("four_guardian_sword", "four_guardian_sword")
    item_def("four_guardian_sword", {"type": "minecraft:model", "model": f"{NS}:item/four_guardian_sword_3d"})
    # 활: 쉬는 모습 + 당김 셋 (바닐라 활과 같은 시간 나눔)
    for nm, f in (("vermilion_bow", bow), ("celestial_bow", W2.celestial_bow), ("centaur_bow", W2.centaur_bow), ("cedar_forest_longbow", W2.cedar_forest_longbow), ("wendigo_antler_bow", W2.wendigo_antler_bow)):
        model3d(nm, mirror(f(None)), -45.0, BOW)
        for k in range(3): model3d(f"{nm}_pulling_{k}", mirror(f(k)), -45.0, BOW)
        icon_model(nm, nm)
        m = lambda x: {"type": "minecraft:model", "model": f"{NS}:item/{nm}{x}_3d"}
        pulled = {"type": "minecraft:range_dispatch", "property": "minecraft:use_duration", "scale": 0.05,
                  "entries": [{"threshold": 0.65, "model": m("_pulling_1")}, {"threshold": 0.9, "model": m("_pulling_2")}], "fallback": m("_pulling_0")}
        item_def(nm, {"type": "minecraft:condition", "property": "minecraft:using_item", "on_true": pulled, "on_false": m("")})

    # 석궁: 앞이 왼쪽 위 (바닐라 석궁 그림과 같은 방향), 손에 든 자세도 바닐라 값
    nm = "imugi_fang_crossbow"; m = lambda x: {"type": "minecraft:model", "model": f"{NS}:item/{nm}{x}_3d"}
    for x, st in (("", None), ("_pulling_0", 0), ("_pulling_1", 1), ("_pulling_2", 2), ("_arrow", 3)): model3d(nm + x, W2.imugi_fang_crossbow(st), 45.0, CROSSBOW)
    icon_model(nm, nm)
    item_def(nm, {"type": "minecraft:select", "property": "minecraft:charge_type", "cases": [{"when": ["arrow", "rocket"], "model": m("_arrow")}],
             "fallback": {"type": "minecraft:condition", "property": "minecraft:using_item", "on_false": m(""), "on_true": {"type": "minecraft:range_dispatch", "property": "minecraft:crossbow/pull",
                          "entries": [{"threshold": 0.58, "model": m("_pulling_1")}, {"threshold": 1.0, "model": m("_pulling_2")}], "fallback": m("_pulling_0")}}})

# ---------------------------------------------------------------- 미리보기 (앞에서 본 모습, 회전 적용)
def preview(path):
    from PIL import ImageDraw
    import numpy as np
    S = 14
    tiles = []
    def draw(boxes, total, yaw=0.5, bg=(205, 200, 196, 255)):
        W, H = 52 * S // 2, 52 * S // 2
        zb = np.full((H, W), 1e9); cb = np.zeros((H, W, 4), np.uint8); cb[:] = bg
        for e in elements(boxes, total):
            f, t = e["from"], e["to"]
            rot = e.get("rotation")
            col = COL[e["_c"]]
            corners = [(x, y, z) for x in (f[0], t[0]) for y in (f[1], t[1]) for z in (f[2], t[2])]
            def tr(p):
                x, y, z = p
                if rot:
                    a = math.radians(rot["angle"]); o = rot["origin"]
                    x, y = x - o[0], y - o[1]
                    x, y = x * math.cos(a) - y * math.sin(a), x * math.sin(a) + y * math.cos(a)
                    x, y = x + o[0], y + o[1]
                x, z = x - 8, z - 8
                x, z = x * math.cos(yaw) - z * math.sin(yaw), x * math.sin(yaw) + z * math.cos(yaw)
                return (W / 2 + x * S / 2, H * 0.62 - (y - 8) * S / 2, z)
            P = [tr(c) for c in corners]
            faces = [(0, 1, 3, 2), (4, 6, 7, 5), (0, 4, 5, 1), (2, 3, 7, 6), (0, 2, 6, 4), (1, 5, 7, 3)]
            shade = [0.8, 0.8, 0.9, 1.0, 0.85, 0.95]
            for fi, fc in enumerate(faces):
                q = [P[i] for i in fc]
                c = tuple(int(v * shade[fi]) for v in col[:3]) + (255,)
                for tri in ((0, 1, 2), (0, 2, 3)):
                    (x0, y0, z0), (x1, y1, z1), (x2, y2, z2) = q[tri[0]], q[tri[1]], q[tri[2]]
                    den = (y1 - y2) * (x0 - x2) + (x2 - x1) * (y0 - y2)
                    if abs(den) < 1e-9: continue
                    minx, maxx = max(0, int(min(x0, x1, x2))), min(W - 1, int(max(x0, x1, x2)) + 1)
                    miny, maxy = max(0, int(min(y0, y1, y2))), min(H - 1, int(max(y0, y1, y2)) + 1)
                    if maxx < minx or maxy < miny: continue
                    xs, ys = np.meshgrid(np.arange(minx, maxx + 1) + 0.5, np.arange(miny, maxy + 1) + 0.5)
                    a_ = ((y1 - y2) * (xs - x2) + (x2 - x1) * (ys - y2)) / den
                    b_ = ((y2 - y0) * (xs - x2) + (x0 - x2) * (ys - y2)) / den
                    c_ = 1 - a_ - b_
                    m = (a_ >= 0) & (b_ >= 0) & (c_ >= 0)
                    z = a_ * z0 + b_ * z1 + c_ * z2
                    sub = zb[miny:maxy + 1, minx:maxx + 1]; up = m & (z < sub)
                    sub[up] = z[up]; cb[miny:maxy + 1, minx:maxx + 1][up] = c
        return Image.fromarray(cb, "RGBA")
    if path == "ICONS":
        out = {}
        for name, fn in list(WEAPONS.items()) + [("vermilion_bow", lambda: bow(None)), ("celestial_bow", lambda: W2.celestial_bow(None)), ("centaur_bow", lambda: W2.centaur_bow(None)), ("cedar_forest_longbow", lambda: W2.cedar_forest_longbow(None)), ("wendigo_antler_bow", lambda: W2.wendigo_antler_bow(None)), ("imugi_fang_crossbow", lambda: W2.imugi_fang_crossbow(3))]:
            yaw = 1.3 if name == "white_tiger_claws" else 0.0001     # 클로: 손등 호랑이 얼굴이 보이게
            bx = fn()
            if name.endswith(("_bow", "_longbow")):   # 가는 활시위가 줄이면서 사라지지 않게 그림에서만 굵게
                for b in bx:
                    if b.t[0] - b.f[0] < 0.35 and b.t[1] - b.f[1] > 8: b.f = (b.f[0] - 0.3, b.f[1], b.f[2]); b.t = (b.t[0] + 0.3, b.t[1], b.t[2])
            img = draw(bx, 45.0 if name.endswith(("_bow", "_longbow", "_crossbow")) else -45.0, yaw=yaw, bg=(0, 0, 0, 0))
            bb = img.getbbox(); img = img.crop(bb)
            side = max(img.width, img.height); sq = Image.new("RGBA", (side, side), (0, 0, 0, 0)); sq.paste(img, ((side - img.width) // 2, (side - img.height) // 2))
            small = sq.resize((30, 30), Image.LANCZOS)
            ic = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
            for y in range(30):
                for x in range(30):
                    c = small.getpixel((x, y))
                    if c[3] > 110: ic.putpixel((x + 1, y + 1), c[:3] + (255,))
            src = ic.copy()   # 어두운 테두리
            for y in range(32):
                for x in range(32):
                    if src.getpixel((x, y))[3]: continue
                    if any(0 <= x + dx < 32 and 0 <= y + dy < 32 and src.getpixel((x + dx, y + dy))[3] for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                        ic.putpixel((x, y), (34, 26, 30, 255))
            out[name] = ic
        return out
    for name, fn in WEAPONS.items(): tiles.append(draw(fn(), -45.0))
    for f in (bow, W2.celestial_bow):
        for st in (None, 2): tiles.append(draw(f(st), 45.0))
    out = Image.new("RGBA", (6 * tiles[0].width, (len(tiles) + 5) // 6 * tiles[0].height))
    for q, t in enumerate(tiles): out.paste(t, (q % 6 * t.width, q // 6 * t.height))
    out.save(path)

if __name__ == "__main__":
    if "--write" in sys.argv: write()
    outs = [a for a in sys.argv[1:] if a.endswith(".png")]
    if outs: preview(outs[0])
