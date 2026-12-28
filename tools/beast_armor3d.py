# 신수 갑주 5벌 (기린·청룡·현무·주작·백호): 입체 착용 모델 + 텍스처.
# 외형 기준: mod-board art/armor/five-sacred-beast-armor-approved-2026-12-10.png (사용자 승인). 청룡·현무·주작·백호는 2026-12-11 새 그림(청룡 마법사·현무 중갑전사·주작 궁수·백호 무투가)으로 교체.
# 상자 목록 → (1) Java 모델 정의 BeastArmorModels.java  (2) 128×128 텍스처  (3) 미리보기 그림.
# 부위: head/helm · body/chest · body/belt · right_arm/arm · left_arm/arm · right_leg/greave · right_leg/boot · left_leg/...
# 모든 장식은 머리·몸통·팔·다리의 자식이라, 게임에서 플레이어 모델 자세를 그대로 따라 움직인다 (BeastArmorLayer).
import os, sys, math
from PIL import Image, ImageDraw

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")
A = os.path.join(ROOT, "src/main/resources/assets/animalfolklore")
JAVA = os.path.join(ROOT, "src/main/java/com/example/animalfolklore/gear/client/BeastArmorModels.java")
TEX = 256

def C(h): return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (255,)
def mix(a, b, t): return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3)) + (255,)
def sh(c, k): return tuple(max(0, min(255, int(v * k))) for v in c[:3]) + (c[3] if len(c) > 3 else 255,)

PAL = {
    "qilin": dict(base=C("e8b830"), dark=C("a8781c"), light=C("ffe27a"), white=C("fbf6e6"), white_d=C("d9cfb4"),
                  gem=C("2fc48a"), gem_l=C("9ff2cc"), gem_d=C("17785a"), cloth=C("2c9a6a"), cloth_d=C("1d6a49"), eye=C("2fc48a")),
    "azure_dragon": dict(base=C("2456c8"), dark=C("163a8c"), light=C("3fb8d8"), white=C("dfe4ec"), white_d=C("8a93a4"),
                         gem=C("3fe0c8"), gem_l=C("c0fff4"), gem_d=C("1a8a80"), cloth=C("1e4aa8"), cloth_d=C("142f70"), eye=C("ffe060")),
    "black_tortoise": dict(base=C("2e2c38"), dark=C("1a1920"), light=C("4a4856"), white=C("c8a860"), white_d=C("8a7240"),
                           gem=C("38c0a0"), gem_l=C("9ff0dc"), gem_d=C("1d7a66"), cloth=C("26242e"), cloth_d=C("16151b"), eye=C("6ff0d0")),
    "vermilion": dict(base=C("d0302a"), dark=C("8c1a1c"), light=C("ff8a2a"), white=C("f0c040"), white_d=C("a87820"),
                      gem=C("ff3a2a"), gem_l=C("ffb080"), gem_d=C("9a1010"), cloth=C("ffb030"), cloth_d=C("e86a18"), eye=C("ffe060")),
    "white_tiger": dict(base=C("ecebe6"), dark=C("c4c1b8"), light=C("ffffff"), white=C("9a9890"), white_d=C("6a6862"),
                        gem=C("e8c030"), gem_l=C("fff0a0"), gem_d=C("8a6a10"), cloth=C("f4f3ef"), cloth_d=C("1c1c22"), eye=C("ffd040")),
}
PAL["evo_guardian"] = dict(PAL["vermilion"])   # 사신수 소재 진화 갑옷 (깃털은 주작 빛깔, 나머지는 재질마다 따로)
PAL["imugi_metalhide"] = dict(base=C("4c241c"), dark=C("30161a"), light=C("7a3a22"), cu=C("8e4426"), cu_l=C("d8843e"), cu_d=C("643022"))
PAL["frozen_orichalcum"] = dict(base=C("484b5a"), dark=C("30323e"), light=C("626678"), leather=C("46302a"), leather_d=C("2e1f1c"), frost=C("a8c8e0"), frost_l=C("dceefa"))
ORI = [C("e8ecf7"), C("c2c9de"), C("a9c4e6"), C("7488ae"), C("4e6688")]   # 오리할콘 (은백 · 차가운 청색 반사)
INK = C("1c1c22")

# ---------------------------------------------------------------- 재질 (면 위 무늬)
def paint(s, mat, face, i, j, w, h):
    p = PAL[s]
    if mat == "none": return None
    if mat in p: return p[mat]
    if mat == "ink": return INK
    if mat == "pink": return C("e8a0a0")
    if mat in ("scale", "gscale"):   # 비늘: 반 칸씩 엇갈린 반달 (위 밝게 · 아래 테 어둡게), 면 위→아래 살짝 어두워짐
        k = 1.06 - 0.16 * (j / max(1, h - 1))
        row = j // 3; jj = j % 3; ii = (i + (2 if row % 2 else 0)) % 4
        if jj == 2 and ii in (0, 3): return sh(mix(p["base"], p["dark"], 0.7), k)
        if jj == 0 and ii in (1, 2): return sh(mix(p["base"], p["light"], 0.45), k)
        return sh(p["base"], k)
    if mat == "robe":         # 로브 천: 무늬 없이 위→아래 살짝 짙어짐
        return sh(p["base"], 1.04 - 0.14 * (j / max(1, h - 1)))
    if mat == "robe_d":
        return sh(p["dark"], 1.04 - 0.1 * (j / max(1, h - 1)))
    if mat == "robe_trim":    # 로브 자락: 가장자리 은 테
        if i == 0 or i == w - 1 or j == h - 1: return p["white"]
        return sh(p["base"], 1.02 - 0.12 * (j / max(1, h - 1)))
    if mat in ("tscale", "tscale_trim"):   # 옥빛 비늘 (승인 그림의 가슴·자락)
        if mat == "tscale_trim" and (i == 0 or i == w - 1 or j == h - 1): return p["white"]
        row = j // 3; jj = j % 3; ii = (i + (2 if row % 2 else 0)) % 4
        if jj == 2 and ii in (0, 3): return p["gem_d"]
        if jj == 0 and ii in (1, 2): return p["gem_l"]
        return sh(p["gem"], 1.04 - 0.12 * (j / max(1, h - 1)))
    if mat in ("plate", "plate_trim"):   # 현무 쇠판: 무늬 없이 위 밝게·아래 짙게 (plate_trim 은 청동 가장자리)
        if mat == "plate_trim" and j == h - 1 and face not in ("up", "down"): return p["white"]
        return sh(p["base"], 1.12 - 0.2 * (j / max(1, h - 1)))
    if mat in ("shellplate", "shelldome"):   # 등갑판: 청동 테 + 검은 판에 옥빛 육각 벌집 줄 (승인 그림)
        if mat == "shellplate" and (i == 0 or j == 0 or i == w - 1 or j == h - 1): return p["white"]
        if w < 4 or h < 4: return sh(p["base"], 1.1)
        row = j // 4; jj = j % 4; ii = (i + (3 if row % 2 else 0)) % 6
        line = mix(p["gem_d"], p["gem"], 0.45)
        if jj == 0 and 1 <= ii <= 4: return line
        if ii == 0 and jj in (1, 2, 3): return line
        return sh(p["base"], 1.15 - 0.15 * (j / max(1, h - 1)))
    if mat == "keyplate":     # 청동 테 + 가운데 옥빛 뇌문 하나 (무늬 반복 없음)
        if i == 0 or j == 0 or i == w - 1 or j == h - 1: return p["white"]
        cx, cy = (w - 1) / 2, (h - 1) / 2
        if w >= 5 and h >= 4 and max(abs(i - cx), abs(j - cy)) <= 1.5 and not (abs(i - cx) < 1 and abs(j - cy) < 1 and (i, j) != (int(cx), int(cy) + 1)):
            return p["gem"] if max(abs(i - cx), abs(j - cy)) > 1 or (i, j) == (int(cx), int(cy) + 1) else sh(p["base"], 1.1)
        return sh(p["base"], 1.1)
    if mat == "ring":         # 뱀 매듭 고리: 청동 테, 가운데 비움(검게)
        if i == 0 or j == 0 or i == w - 1 or j == h - 1: return p["white"]
        return p["dark"]
    if mat == "kneepad":      # 팔각 무릎 받이: 청동 테 + 검은 판
        if i == 0 or j == 0 or i == w - 1 or j == h - 1: return p["white"]
        return sh(p["base"], 1.1)
    if mat == "hex":          # 현무 등갑: 검은 칸에 금 테 (6×4 칸)
        row = j // 4; jj = j % 4; ii = (i + (3 if row % 2 else 0)) % 6
        if jj == 0 and 1 <= ii <= 4: return p["white_d"]
        if ii == 0 and jj in (1, 2, 3): return p["white_d"]
        return p["light"] if (ii, jj) == (2, 1) else p["base"]
    if mat == "bighex":       # 큰 등갑 판: 금 테 + 가운데 육각 하나 + 둘레 반쪽 칸
        if i == 0 or j == 0 or i == w - 1 or j == h - 1: return p["white"]
        cx, cy = (w - 1) / 2, (h - 1) / 2
        dx, dy = abs(i - cx), abs(j - cy)
        ring = max(dx * 0.9 + dy * 0.5, dy)
        if abs(ring - min(w, h) * 0.28) < 0.6: return p["white_d"]
        return p["light"] if ring < min(w, h) * 0.12 else p["base"]
    if mat == "feather":      # 깃털 한 장: 뿌리 짙은 빨강 → 끝 주황·노랑, 가운데 깃대
        t = j / max(1, h - 1)
        col = mix(p["base"], p["light"], min(1, t * 1.1))
        if j == h - 1: col = p["cloth"]
        if w >= 2 and i == w // 2 and j < h - 1: col = sh(col, 0.86)
        return col
    if mat == "feather_y":    # 노란 끝 깃털
        t = j / max(1, h - 1)
        col = mix(p["light"], p["cloth"], t)
        if w >= 2 and i == w // 2 and j < h - 1: col = sh(col, 0.9)
        return col
    if mat in ("nplate", "nhelm"):   # 네더라이트 바탕: 짙은 보랏빛 회색, 위 밝게
        if mat == "nhelm" and face == "north" and j == 4 and i in (1, 2, 5, 6): return C("e8e4ee")   # 흰 눈 틈
        # 네더라이트 판금: 너무 검어 보이지 않게 밝은 보랏빛 회색 바탕 + 가장자리 광택 + 안쪽 오목한 판
        g = 1.18 - 0.28 * (j / max(1, h - 1))
        col = sh(C("5c5670"), g)
        if i == 0 or j == 0: return sh(C("8a84a2"), g)                     # 위·왼쪽 모서리 반짝임
        if i == w - 1 or j == h - 1: return sh(C("37334a"), 1.0)            # 아래·오른쪽 그늘
        if w > 5 and h > 5 and (i == 1 or j == 1): return sh(C("77708f"), g)  # 안쪽 판 테두리
        return col
    if mat == "tshell":       # 현무 등딱지: 짙은 녹색 판에 밝은 녹색 육각 줄
        row = j // 3; jj = j % 3; ii = (i + (2 if row % 2 else 0)) % 5
        if jj == 0 and 1 <= ii <= 3: return C("6a9a48")
        if ii == 0 and jj in (1, 2): return C("6a9a48")
        return sh(C("26301f"), 1.1 - 0.1 * (j / max(1, h - 1)))
    if mat == "shellrim":     # 등딱지 테: 밝은 녹색
        return C("7aa858") if j == 0 else C("5a8a40")
    if mat == "bscale":       # 청룡 비늘 치마: 파랑 비늘, 끝(아래) 청록
        row = j // 2; jj = j % 2; ii = (i + (1 if row % 2 else 0)) % 3
        t = j / max(1, h - 1)
        col = mix(C("1f5fc0"), C("3fc8e8"), t)
        if jj == 1 and ii == 0: return sh(col, 0.78)
        return col
    if mat == "furstripe":    # 백호 털가죽: 흰 털에 굵은 검은 줄 (승인 그림)
        v = (i * 0.8 + j * 0.9 + 1.2 * math.sin(i * 0.6)) % 6.0
        if v < 1.3: return INK
        return C("f2f0ea") if j % 3 else C("dedad2")
    if mat == "goldclasp":
        return C("e8a838")
    if mat == "gi":           # 백호 흰 도복: 무늬 없이 위→아래 살짝 그늘
        return sh(p["cloth"], 1.0 - 0.1 * (j / max(1, h - 1)))
    if mat == "gi_hem":       # 도복 자락: 흰 바탕, 아래 끝만 살짝 회색
        return p["dark"] if j == h - 1 and face not in ("up", "down") else sh(p["cloth"], 0.98 - 0.08 * (j / max(1, h - 1)))
    if mat == "pants":        # 검은 바지
        return sh(C("2a2a32"), 1.08 - 0.16 * (j / max(1, h - 1)))
    if mat == "steelp":       # 은 판: 바깥 테 조금 어둡게
        if face not in ("up", "down") and (i == 0 or i == w - 1 or j == h - 1): return C("8e929c")
        return C("cfd3dc") if j == 0 else C("b4b9c4")
    if mat == "band":         # 백호 머리띠: 흰 털에 굵은 검은 줄 (승인 그림의 호랑이 줄무늬)
        v = (i * 0.9 + 1.4 * math.sin(i * 0.5 + j)) % 7.0
        return INK if v < 1.6 else p["light"]
    if mat == "gem_l":
        return p["gem_l"]
    if mat == "tunic":        # 주작 진홍 경갑: 무늬 없이 위→아래 살짝 짙어짐
        return sh(C("8e1f2a"), 1.06 - 0.16 * (j / max(1, h - 1)))
    if mat == "tunic_trim":
        if i == 0 or i == w - 1 or j == h - 1: return p["white"]
        return sh(C("8e1f2a"), 1.04 - 0.12 * (j / max(1, h - 1)))
    if mat == "leather":      # 가죽 끈·띠
        return sh(C("5a2c1e"), 1.05 - 0.1 * (j / max(1, h - 1)))
    if mat == "wood":
        return C("7a3a1c")
    if mat == "quiver":       # 화살통: 진홍 + 금 세로 테
        return sh(C("7a1822"), 1.05 - 0.12 * (j / max(1, h - 1)))
    if mat == "bracer":       # 팔 보호대: 진홍 + 금 위·아래 테
        if j == 0 or j == h - 1: return p["white"]
        return sh(C("8e1f2a"), 1.0)
    if mat in ("feather_up", "feather_up_y"):   # 위로 솟는 깃: 뿌리(아래) 빨강 → 끝(위) 주황·노랑
        t = 1 - j / max(1, h - 1)
        col = mix(p["base"], p["light"] if mat == "feather_up" else p["cloth"], min(1, t * 1.1))
        if w >= 2 and i == w // 2 and j > 0: col = sh(col, 0.88)
        return col
    if mat == "plume":        # 몸판: 겹쳐 내려오는 깃 (4줄마다 끝이 주황, 2칸씩 엇갈림)
        row = j // 4; jj = j % 4; ii = (i + (1 if row % 2 else 0)) % 2
        if jj == 3: return p["light"] if ii == 0 else mix(p["base"], p["light"], 0.6)
        if jj == 2: return mix(p["base"], p["light"], 0.35)
        return p["base"] if ii == 0 or jj == 0 else sh(p["base"], 0.92)
    if mat == "stripe":       # 백호: 흰 털에 굽이치는 검은 줄 (길게 이어짐)
        v = (i * 0.55 + j + 1.6 * math.sin(i * 0.7 + j * 0.15)) % 6.0
        if v < 1.15: return INK
        return p["base"] if v < 4.8 else p["dark"]
    if mat == "fur":          # 흰 털: 아래로 갈수록 살짝 그늘, 끝 털 뭉치만 조금 어둡게
        k = 1.0 - 0.12 * (j / max(1, h - 1))
        if j == h - 1 and i % 2 == 0: return sh(p["dark"], 1.0)
        return sh(p["light"], k)
    if mat == "cloud":        # 흰 구름: 아래 금 테, 가운데 소용돌이 한 줄
        if j == h - 1: return p["base"]
        if h >= 3 and j == h // 2 and (i % 4) in (1, 2): return p["white_d"]
        return p["white"]
    if mat == "gold":         # 금 띠 (바깥 줄 밝게)
        return p["light"] if j == 0 else (p["dark"] if j == h - 1 and h > 1 else p["base"])
    if mat == "trim":         # 테 (청룡·백호 은, 현무 금, 주작 금)
        return p["white"] if j < h - 1 or h == 1 else p["white_d"]
    if mat == "gemc":         # 보석: 왼쪽 위 밝게
        if i + j == 0: return p["gem_l"]
        return p["gem_d"] if (i == w - 1 or j == h - 1) and w > 1 else p["gem"]
    if mat == "snake":        # 뱀 몸: 검은 비늘에 청록 배
        if face == "down": return p["gem"]
        return p["gem_d"] if j == h - 1 else C("23222c")
    if mat == "snakecoil":    # 투구 위 똬리: 검은 비늘, 옆면 아래만 청록
        return p["gem_d"] if (h >= 2 and j == h - 1 and face not in ("up", "down")) else C("23222c")
    if mat == "snakehead":
        if face == "north" and j == 0 and i in (0, w - 1): return p["eye"]
        return C("23222c") if face != "down" else p["gem"]
    if mat == "dragonhead":   # 어깨 용머리
        if face == "north" and j == 0 and i in (0, w - 1): return p["eye"]
        return p["light"] if j == 0 else p["base"]
    if mat == "cloth_trim":   # 앞자락 (가장자리 금 테)
        if i == 0 or i == w - 1 or j == h - 1: return p["base"] if s != "white_tiger" else p["white"]
        return p["cloth"] if (j % 4) else p["cloth_d"]
    if mat == "tabard_t":     # 백호 앞자락: 흰 바탕에 줄
        if i == 0 or i == w - 1: return p["white"]
        return INK if (j % 4 == 1 and 0 < i < w - 1 and (i + j) % 3) else p["cloth"]
    if mat == "key":          # 현무: 청록 뇌문 테
        if j == 0 or j == h - 1 or i == 0 or i == w - 1: return p["gem_d"]
        return p["gem"] if (i + j) % 4 == 0 else p["base"]
    # ---- 이무기 금속가죽 · 오리할콘 · 얼어붙은 갑주 (사용자 시안 2026-12-22, mod-board [465]·[471])
    if mat in ("mscale", "mscale_s"):   # 금속가죽 비늘: 마름모 비늘마다 위 어둡고 아래 끝에 붉은 금빛 반사, 틈은 짙은 적갈색
        k = 1.1 - 0.22 * (j / max(1, h - 1))
        row = j // 3; jj = j % 3; ii = (i + (2 if row % 2 else 0)) % 4
        glow = ((i // 2 * 5 + row * 3) % 7) < 2
        if jj == 0: c = p["dark"] if ii in (0, 3) else p["base"]
        elif jj == 1: c = p["base"] if ii in (0, 3) else p["cu_d"]
        else: c = (p["cu_l"] if glow else p["cu"]) if ii in (1, 2) else p["dark"]
        return sh(c, k)
    if mat == "mplate":        # 큰 비늘 한 장: 아래 끝으로 갈수록 붉은 금빛
        t = j / max(1, h - 1)
        c = mix(p["base"], p["cu"], t)
        if j == h - 1 and h > 1: c = p["cu_l"] if (i % 4) in (1, 2) else p["cu"]
        if i in (0, w - 1) and w > 2: c = sh(c, 0.72)
        return c
    if mat == "mband":         # 금속가죽 띠: 위 밝은 테, 아래 어두운 테
        return p["cu"] if j == 0 else (p["dark"] if j == h - 1 and h > 1 else p["cu_d"])
    if mat in ("ori", "orir"):   # 오리할콘: 은백 바탕, 비스듬한 흰 광택, 차가운 푸른 그늘 (orir = 리벳 띠)
        if mat == "orir" and w >= 6 and j == h // 2 and i % 5 == 2: return ORI[0]
        if face in ("up", "down"): return ORI[0] if (i + j) % 5 == 1 else ORI[1]
        if j == 0: return ORI[0]
        c = mix(ORI[1], ORI[2], 0.55 * j / max(1, h - 1))
        if (i + j) % 6 == 2: c = mix(c, ORI[0], 0.6)
        elif (i + j) % 6 == 5: c = mix(c, ORI[3], 0.25)
        if j == h - 1 and h > 2: c = mix(c, ORI[3], 0.5)
        return c
    if mat == "ori_d": return ORI[3]
    if mat == "ori_l": return ORI[0]
    if mat == "eye_m":
        return C("1a0d0a") if i == w // 2 and w > 1 else C("f0b040")
    if mat == "fleather":      # 낡은 갈색 가죽 (누빔 줄)
        c = p["leather"] if (j % 3) else p["leather_d"]
        return sh(c, 1.1 - 0.16 * (j / max(1, h - 1)) + (0.08 if (i * 7 + j * 3) % 5 == 0 else 0))
    if mat in ("shard", "shardf"):   # 갑주 조각: 짙은 회색의 깨진 판. shardf 는 위쪽에 서리가 앉음
        n = (i * 13 + j * 7 + (i * j) % 5) % 9
        c = p["base"] if n > 3 else (p["light"] if n > 1 else p["dark"])
        if mat == "shardf":
            if face in ("up", "down"):   # 윗면: 가장자리에만 듬성듬성
                rim = min(i, j, w - 1 - i, h - 1 - j)
                return p["frost"] if rim == 0 and (i * 3 + j * 5) % 7 < 4 else c
            edge = (1 if (i * 5 + w) % 4 else 0) + (h > 4 and i % 5 == 3)
            if j < edge: return p["frost_l"] if j == 0 else p["frost"]
            if j == edge and i % 2: return mix(c, p["frost"], 0.5)
        if j == h - 1 or i == w - 1: return sh(c, 0.72)
        return c
    if mat == "ice":
        return p["frost_l"] if j == 0 else (C("e8f6ff") if j == h - 1 else p["frost"])
    return C("ff00ff")

# ---------------------------------------------------------------- 상자 정의
class Cube:
    def __init__(self, group, x, y, z, w, h, d, mat, inf=0.0, pivot=None, rot=(0, 0, 0), front=None, faces=None, local=False):
        # 좌표는 부위 기준 절대값, pivot 이 있으면 그 점을 중심으로 rot 만큼 돌린다 (local=True 면 이미 pivot 기준).
        if pivot is not None and not local:
            x, y, z = x - pivot[0], y - pivot[1], z - pivot[2]
        self.group, self.x, self.y, self.z, self.w, self.h, self.d = group, x, y, z, w, h, d
        self.mat, self.inf, self.pivot, self.rot, self.front, self.faces = mat, inf, pivot, rot, front, faces or {}

GROUPS = {   # 이름 → (부모 부위, 보이는 칸)
    "helm": ("head", "HEAD"), "chest": ("body", "CHEST"), "belt": ("body", "LEGS"),
    "rarm": ("right_arm", "CHEST"), "larm": ("left_arm", "CHEST"),
    "rgreave": ("right_leg", "LEGS"), "lgreave": ("left_leg", "LEGS"), "rboot": ("right_leg", "FEET"), "lboot": ("left_leg", "FEET"),
}

def helm_face(s, open_rows=(3, 8)):
    """투구 앞면: 얼굴 자리 (2..5, 3..7) 를 비운다."""
    def f(face, i, j, w, h):
        if face == "north" and 2 <= i <= 5 and 3 <= j <= 7: return "none"
        return None
    return f

def mirror_arm(cubes):
    """오른팔 장식(rarm)을 왼팔(larm)로 좌우 대칭 복사 (팔 원점 기준 x → -x)."""
    out = []
    for c in cubes:
        if c.group == "rarm":
            m = Cube("larm", -(c.x + c.w), c.y, c.z, c.w, c.h, c.d, c.mat, c.inf,
                     None if c.pivot is None else (-c.pivot[0], c.pivot[1], c.pivot[2]), (c.rot[0], -c.rot[1], -c.rot[2]), c.front, c.faces, local=True)
            m.mirror = True
            out.append(m)
        if c.group in ("rgreave", "rboot") and not getattr(c, "single", False):   # single: 짝짝이 (암팽이의 신)
            m = Cube("l" + c.group[1:], -(c.x + c.w), c.y, c.z, c.w, c.h, c.d, c.mat, c.inf,
                     None if c.pivot is None else (-c.pivot[0], c.pivot[1], c.pivot[2]), (c.rot[0], -c.rot[1], -c.rot[2]), c.front, c.faces, local=True)
            m.mirror = True
            out.append(m)
    return cubes + out

def mirror_x(cubes):
    """머리·몸통 장식 한쪽(x<0)만 적은 것을 반대쪽으로 복사."""
    out = []
    for c in cubes:
        if getattr(c, "sym", False):
            m = Cube(c.group, -(c.x + c.w), c.y, c.z, c.w, c.h, c.d, c.mat, c.inf,
                     None if c.pivot is None else (-c.pivot[0], c.pivot[1], c.pivot[2]), (c.rot[0], -c.rot[1], -c.rot[2]), c.front, c.faces, local=True)
            out.append(m)
    return cubes + out

def S(c):
    c.sym = True; return c

# 공통 바탕 (입은 몸에 붙는 판): 머리 8³ (+1.0), 몸 8×12×4 (+1.02), 팔 4×12×4 (+1.0), 다리 (+0.5), 장화 (+1.0)
def base(s, skull, torso, arm, leg, boot):
    return [
        Cube("helm", -4, -8, -4, 8, 8, 8, skull, 1.0, front=helm_face(s)),
        Cube("chest", -4, 0, -2, 8, 12, 4, torso, 1.02),
        Cube("rarm", -3, -2, -2, 4, 12, 4, arm, 1.0),
        Cube("belt", -4, 7, -2, 8, 5, 4, torso, 0.55),
        Cube("rgreave", -2, 0, -2, 4, 9, 4, leg, 0.5),
        Cube("rboot", -2, 7, -2, 4, 5, 4, boot, 1.0),
    ]

def qilin():
    s = "qilin"
    c = base(s, "gscale", "gscale", "gscale", "gscale", "white")
    c += [
        # 투구: 이마 띠·옥·관
        Cube("helm", -4, -7, -5, 8, 1, 1, "gold", 0.1), Cube("helm", -1, -9, -6, 2, 2, 1, "gemc", 0.1),
        Cube("helm", -3, -10, -5, 6, 2, 1, "gold"), Cube("helm", -1, -11, -5, 2, 1, 1, "gold"),
        Cube("helm", -5.5, -4, -5.4, 2, 4, 1, "gold"), Cube("helm", 3.5, -4, -5.4, 2, 4, 1, "gold"),   # 뺨 막이
        # 갈기 (뒤·옆, 흰)
        Cube("helm", -4, -8, 4.4, 8, 9, 2, "white"), S(Cube("helm", -6, -7, -2, 1, 8, 6, "white")),
        # 가지 뿔: 줄기 + 가지 셋 (관자놀이에서 위·바깥으로)
        S(Cube("helm", -1, -7, -1, 2, 7, 2, "gold", 0, pivot=(-4.5, -8, -0.5), rot=(-0.2, 0, -0.45), local=True)),
        S(Cube("helm", -0.5, -6, -0.5, 1, 4, 1, "gold", 0, pivot=(-6.7, -12.5, -1.8), rot=(0.1, 0, -1.1), local=True)),
        S(Cube("helm", -0.5, -5, -0.5, 1, 5, 1, "gold", 0, pivot=(-7.3, -14, -2), rot=(0.3, 0, 0.35), local=True)),
        S(Cube("helm", -0.5, -4, -0.5, 1, 4, 1, "light", 0, pivot=(-5.6, -11, -0.6), rot=(0.8, 0, 0.2), local=True)),
        S(Cube("helm", -0.5, -3, -0.5, 1, 3, 1, "gold", 0, pivot=(-9.4, -15.2, -2.4), rot=(0, 0, -1.2), local=True)),
        # 옥 술 (관 양옆에서 늘어짐)
        S(Cube("helm", -6.2, -7, -4.2, 1, 1, 1, "gold")), S(Cube("helm", -6.2, -6, -4.2, 1, 3, 1, "gem")),
        # 가슴: 흰 깃·옥 고리·허리띠·옥색 앞자락
        Cube("chest", -4, -0.5, -3.2, 8, 2, 1, "white"), Cube("chest", -1, 1, -3.6, 2, 2, 1, "gemc"),
        Cube("chest", -2, 3, -3.3, 4, 1, 1, "gold"),
        Cube("belt", -4.5, 8, -3.0, 9, 2, 6, "gold", 0.05), Cube("belt", -1.5, 7.5, -3.8, 3, 3, 1, "gemc"),
        Cube("belt", -2, 10, -3.2, 4, 8, 1, "cloth_trim"), Cube("belt", -2, 10, 2.2, 4, 7, 1, "cloth_trim"),
        S(Cube("belt", -4.8, 10, -3.0, 2, 4, 1, "white", 0, pivot=(-3.8, 10, -2.5), rot=(0, 0, 0.12))),
        # 어깨: 흰 구름 어깨받이 + 금 테 + 뿔 장식
        Cube("rarm", -5.5, -4.5, -3.6, 7, 5, 7.2, "cloud"), Cube("rarm", -5.8, 0.4, -3.8, 7.4, 1, 7.6, "gold"), Cube("rarm", -7.0, -3.5, -2.8, 2, 3, 5.6, "cloud"),
        Cube("rarm", -3.5, -5.5, -1, 1, 2, 2, "gold", 0, pivot=(-2.5, -3.5, 0), rot=(0, 0, -0.5)),
        Cube("rarm", -2, -5, -2, 1, 2, 1, "light", 0, pivot=(-1.5, -3.5, -1.5), rot=(0, 0, -0.3)),
        Cube("rarm", -3.6, 6, -2.6, 5.2, 4, 5.2, "cloud"),   # 구름 팔찌
        # 다리: 무릎 구름 + 옥 띠 / 장화: 구름 코
        Cube("rgreave", -2.5, 3, -3.0, 5, 3, 1, "cloud"),
        Cube("rboot", -2.6, 10, -3.6, 5.2, 2, 1.6, "cloud"), Cube("rboot", -2.4, 6.5, -2.6, 4.8, 1, 5.2, "gold"),
    ]
    return c

def azure_dragon():
    """청룡 마법사 (사용자 그림 2026-12-11): 뿔·갈기 달린 두건, 옥빛 비늘 가슴, 넓은 소매, 발목까지 내려오는 로브."""
    s = "azure_dragon"
    def hood_face(face, i, j, w, h):   # 두건 앞: 얼굴 자리를 크게 비운다
        if face == "north" and 1 <= i <= w - 2 and 2 <= j <= h - 1: return "none"
        return None
    c = [
        # ---- 두건: 머리보다 크게, 얼굴은 트이고 둘레에 은 테
        Cube("helm", -4, -8, -4, 8, 8, 8, "robe", 1.25, front=hood_face),
        Cube("helm", -5.4, -9.6, -5.5, 10.8, 1.2, 1, "trim"),                       # 이마 테
        S(Cube("helm", -5.4, -8.6, -5.5, 1.2, 8.8, 1, "trim")),                     # 얼굴 옆 테
        Cube("helm", -1.1, -11.2, -5.9, 2.2, 2.2, 0.8, "gemc", 0, pivot=(0, -10.1, -5.5), rot=(0, 0, 0.785)),   # 이마 마름모 보석
        Cube("helm", -4.5, -8.4, 4.6, 9, 10.5, 1.4, "robe"),                        # 뒤로 처진 두건 자락
        S(Cube("helm", -6.2, -6.5, -2.5, 1, 4, 3, "trim", 0, pivot=(-5.7, -4.5, -1), rot=(0, 0, 0))),    # 귀 옆 구름 장식
        S(Cube("helm", -6.4, -5.5, -1.5, 1, 2, 1.2, "robe_d")),
        # 은 뿔: 정수리 양쪽에서 뒤로 젖혀 올라감
        S(Cube("helm", -0.7, -6, -0.7, 1.4, 6, 1.4, "trim", 0, pivot=(-2.6, -9.2, 0.5), rot=(-0.5, 0, -0.18), local=True)),
        S(Cube("helm", -0.5, -4, -0.5, 1, 4, 1, "white_d", 0, pivot=(-2.9, -14.2, 3.4), rot=(-1.25, 0, -0.12), local=True)),
        S(Cube("helm", -0.5, -2.2, -0.5, 1, 2.2, 1, "trim", 0, pivot=(-2.8, -12.4, 1.7), rot=(0.3, 0, -0.7), local=True)),
        # 정수리~뒤통수 옥빛 갈기 (톱니)
        Cube("helm", -0.6, -11.6, -1.5, 1.2, 2.4, 2.6, "light", 0, pivot=(0, -9.4, 0), rot=(-0.3, 0, 0)),
        Cube("helm", -0.6, -11.2, 1.6, 1.2, 2.4, 2.6, "light", 0, pivot=(0, -9.4, 2.8), rot=(-0.6, 0, 0)),
        Cube("helm", -0.6, -8.8, 4.8, 1.2, 2.6, 2.6, "gem", 0, pivot=(0, -7.5, 5.8), rot=(-1.0, 0, 0)),
        Cube("helm", -0.6, -5.0, 5.6, 1.2, 2.6, 2.2, "light", 0, pivot=(0, -4, 6.2), rot=(-1.3, 0, 0)),
        # 옆 갈기: 두건 양옆 뒤쪽으로 뻗는 옥빛 비늘 깃 세 겹
        S(Cube("helm", -1, -1, 0, 1, 2.2, 4.5, "light", 0, pivot=(-5.6, -7.6, 1.5), rot=(0.2, -0.5, 0), local=True)),
        S(Cube("helm", -1, -1, 0, 1, 2.2, 5, "gem", 0, pivot=(-5.6, -5.4, 2), rot=(0, -0.55, 0), local=True)),
        S(Cube("helm", -1, -1, 0, 1, 2.2, 4.5, "light", 0, pivot=(-5.6, -3.2, 2), rot=(-0.2, -0.5, 0), local=True)),
        # ---- 몸통: 옥빛 비늘 가슴, 은 V 깃, 허리띠 + 마름모 보석
        Cube("chest", -4, 0, -2, 8, 12, 4, "robe", 1.05),
        Cube("chest", -3.2, 0.5, -3.2, 6.4, 7.4, 1, "tscale"),
        S(Cube("chest", -0.6, 0, -0.5, 1.2, 8.2, 1, "trim", 0, pivot=(-3.6, -0.6, -3.3), rot=(0, 0, -0.42), local=True)),   # V 깃
        Cube("chest", -4.4, -1.0, -3.4, 8.8, 1.2, 6.8, "trim"),                      # 목 둘레
        Cube("chest", -5.4, 8.2, -3.3, 10.8, 1.8, 6.6, "trim"),                      # 허리띠
        Cube("chest", -1.3, 7.6, -4.3, 2.6, 2.6, 1, "gemc", 0, pivot=(0, 8.9, -3.8), rot=(0, 0, 0.785)),
        # 앞뒤 늘어진 자락 (허리 아래)
        Cube("belt", -2.6, 10, -3.4, 5.2, 11, 1, "tscale_trim", 0, pivot=(0, 10, -2.9), rot=(-0.3, 0, 0)),
        Cube("belt", -3.6, 10, 2.4, 7.2, 12, 1, "robe_trim", 0, pivot=(0, 10, 2.9), rot=(0.3, 0, 0)),
        Cube("belt", -0.9, 12.2, 3.35, 1, 3.2, 0.4, "gem", 0, pivot=(0, 10, 2.9), rot=(0.3, 0, 0)),     # 뒷자락 번개 (계단 모양, 도드라짐)
        Cube("belt", -0.4, 14.8, 3.35, 1.4, 0.9, 0.4, "gem", 0, pivot=(0, 10, 2.9), rot=(0.3, 0, 0)),
        Cube("belt", 0.0, 15.2, 3.35, 1, 3.2, 0.4, "gem", 0, pivot=(0, 10, 2.9), rot=(0.3, 0, 0)),
        Cube("belt", -0.7, 19.0, 3.35, 1.4, 1.4, 0.5, "gemc", 0, pivot=(0, 10, 2.9), rot=(0.3, 0, 0)),
        # ---- 팔: 어깨 망토 + 은 테, 팔꿈치부터 넓게 벌어지는 소매
        Cube("rarm", -3, -2, -2, 4, 12, 4, "robe", 1.0),
        Cube("rarm", -4.6, -3.4, -3.4, 6.2, 3.4, 6.8, "robe"),                       # 어깨 망토
        Cube("rarm", -4.8, -0.4, -3.6, 6.6, 1.0, 7.2, "trim"),
        Cube("rarm", -4.4, 0.6, -3.2, 2.2, 2.6, 6.4, "gem", 0, pivot=(-3.3, 0.6, 0), rot=(0, 0, 0.2)),   # 망토 아래 옥빛 깃
        Cube("rarm", -4.4, 4, -3.6, 6.4, 6, 7.2, "robe", 0, pivot=(-1, 4, 0), rot=(0, 0, 0.12)),         # 넓은 소매
        Cube("rarm", -4.7, 9.6, -3.9, 7.0, 1.2, 7.8, "trim", 0, pivot=(-1, 4, 0), rot=(0, 0, 0.12)),     # 소매 끝 은 테
        Cube("rarm", -5.2, 5.4, -1.6, 0.6, 2.6, 3.2, "trim", 0, pivot=(-1, 4, 0), rot=(0, 0, 0.12)),     # 소매 바깥 구름 장식
        Cube("rarm", -5.3, 6.2, -0.8, 0.6, 1.0, 1.6, "gem", 0, pivot=(-1, 4, 0), rot=(0, 0, 0.12)),
        # ---- 다리: 아래로 갈수록 넓게 퍼지는 로브 자락 (두 단, 다리를 따라 움직임) + 아래 은 테·구름
        Cube("rgreave", -3.0, -1.5, -3.1, 5.2, 7.0, 6.2, "robe", 0, pivot=(0, -1.5, 0), rot=(0, 0, 0.12)),
        Cube("rgreave", -3.6, 4.6, -4.5, 6.2, 6.6, 9.0, "robe", 0, pivot=(0, -1.5, 0), rot=(0, 0, 0.2)),
        Cube("rgreave", -3.9, 10.2, -4.8, 6.8, 1.4, 9.6, "trim", 0, pivot=(0, -1.5, 0), rot=(0, 0, 0.2)),        # 아래 은 테
        Cube("rgreave", -4.2, 6.6, -1.6, 0.6, 2.6, 3.2, "trim", 0, pivot=(0, -1.5, 0), rot=(0, 0, 0.2)),         # 옆 구름
        Cube("rgreave", -4.2, 7.4, -0.8, 0.7, 1.0, 1.6, "robe_d", 0, pivot=(0, -1.5, 0), rot=(0, 0, 0.2)),
        Cube("rgreave", -2.4, 7.0, -4.6, 3.0, 2.4, 0.6, "trim", 0, pivot=(0, -1.5, 0), rot=(0, 0, 0.2)),         # 앞 구름
        Cube("rgreave", -1.8, 7.8, -4.8, 1.4, 0.8, 0.4, "robe_d", 0, pivot=(0, -1.5, 0), rot=(0, 0, 0.2)),
        Cube("rgreave", -2.6, 6.6, 3.8, 3.6, 2.4, 0.6, "trim", 0, pivot=(0, -1.5, 0), rot=(0, 0, 0.2)),          # 뒤 구름
        # 엉덩이 둘레 옥빛 비늘 깃 (바깥으로 벌어짐)
        Cube("rgreave", -3.6, -2.0, -3.6, 2.2, 4.4, 7.2, "tscale", 0, pivot=(-2.6, -2.0, 0), rot=(0, 0, 0.42)),
        Cube("rgreave", -3.2, 1.4, -3.4, 2.0, 4.2, 6.8, "gem", 0, pivot=(-2.4, 1.4, 0), rot=(0, 0, 0.34)),
        # ---- 신발: 푸른 신 + 은 띠·코
        Cube("rboot", -2, 7, -2, 4, 5, 4, "robe_d", 1.0),
        Cube("rboot", -2.5, 9.2, -2.9, 5, 1, 5.8, "trim"), Cube("rboot", -2.4, 10.6, -3.6, 4.8, 1.4, 1.2, "trim"),
    ]
    return c

def black_tortoise():
    """현무 중갑전사 (사용자 그림 2026-12-11): 뱀이 똬리 튼 통투구(옥빛 눈 틈), 앞뒤 둥근 등갑, 거대한 등갑 어깨받이, 뱀 매듭 허리띠, 겹친 허리 갑판, 팔각 무릎 받이, 두툼한 쇠장화."""
    s = "black_tortoise"
    def closed(face, i, j, w, h):   # 통투구 앞: 눈 높이에 옥빛 틈
        return None
    c = [
        # ---- 통투구
        Cube("helm", -4, -8, -4, 8, 8, 8, "plate", 1.3),
        Cube("helm", -5.4, -6.4, -5.5, 10.8, 1.0, 0.6, "gem"),                        # 옥빛 눈 틈 (빛남)
        Cube("helm", -5.6, -9.8, -5.6, 11.2, 1.4, 11.2, "white"),                     # 정수리 청동 테
        Cube("helm", -5.7, -7.4, -5.9, 11.4, 1.0, 0.8, "white"),                      # 눈 틈 위 테
        Cube("helm", -5.7, -5.4, -5.9, 11.4, 0.8, 0.8, "white"),                      # 눈 틈 아래 테
        Cube("helm", -0.9, -5.4, -6.1, 1.8, 6.6, 0.9, "white"),                       # 코 막이
        S(Cube("helm", -5.8, -9.6, -5.9, 1.4, 10.8, 1.0, "white")),                   # 얼굴 옆 테
        S(Cube("helm", -6.0, -4.6, -4.4, 1.0, 4.4, 5.0, "white")),                    # 뺨 막이
        Cube("helm", -4.4, -11.0, -4.4, 8.8, 1.4, 8.8, "plate"),                      # 통투구 윗단
    ]
    # 투구 위 똬리 + 솟아 앞으로 고개를 내민 뱀
    for (x, z, w, d) in ((-3.5, -3.5, 7, 1.8), (-3.5, 1.7, 7, 1.8), (-3.5, -1.7, 1.8, 3.4), (1.7, -1.7, 1.8, 3.4)):
        c.append(Cube("helm", x, -12.6, z, w, 1.8, d, "snakecoil"))
    c += [
        Cube("helm", -1, -5, -1, 2, 5, 2, "snake", 0, pivot=(0, -12.4, 2.6), rot=(-0.35, 0, 0), local=True),
        Cube("helm", -1, -2, -4, 2, 2, 4, "snake", 0, pivot=(0, -16.8, 4.2), rot=(0.15, 0, 0), local=True),
        Cube("helm", -1.5, -2, -4, 3, 2.5, 4, "snakehead", 0, pivot=(0, -16.6, 0.6), rot=(0.3, 0, 0), local=True, faces={"north": "snakehead"}),
        Cube("helm", -0.5, -0.5, -5, 1, 1, 1, "gem", 0, pivot=(0, -16.6, 0.6), rot=(0.3, 0, 0), local=True),
    ]
    c += [
        # ---- 몸통: 두툼한 판 + 앞뒤 둥근 등갑 (두 겹으로 볼록)
        Cube("chest", -4, 0, -2, 8, 12, 4, "plate", 1.45),
        Cube("chest", -5.2, 0.4, -4.6, 10.4, 8.6, 1.4, "shellplate"),
        Cube("chest", -3.8, 1.6, -5.4, 7.6, 6.2, 1.0, "shelldome"),
        Cube("chest", -5.6, 0.0, 3.2, 11.2, 11.0, 1.6, "shellplate"),
        Cube("chest", -4.2, 1.4, 4.6, 8.4, 8.2, 1.2, "shelldome"),
        Cube("chest", -2.6, 3.2, 5.6, 5.2, 4.6, 0.8, "shelldome"),
        Cube("chest", -5.4, -1.4, -3.8, 10.8, 1.6, 7.6, "white"),                     # 목 둘레 청동
        S(Cube("chest", -4.9, -0.6, -4.2, 1.6, 1.6, 0.8, "gemc")),                    # 어깨 앞 옥
        Cube("chest", -5.8, 8.6, -3.8, 11.6, 2.2, 7.6, "white"),                      # 허리띠
        S(Cube("chest", -4.6, 8.8, -4.1, 1.4, 1.8, 0.6, "gemc")),
        Cube("chest", -2.9, 8.2, -4.4, 2.9, 2.9, 0.9, "ring"), Cube("chest", 0.0, 8.2, -4.4, 2.9, 2.9, 0.9, "ring"),   # 뱀 매듭 버클 (∞)
        # 앞뒤 허리 갑판 (가운데)
        Cube("belt", -2.4, 10.6, -3.9, 4.8, 4.0, 1, "keyplate", 0, pivot=(0, 10.6, -3.4), rot=(-0.12, 0, 0)),
        Cube("belt", -3.4, 10.6, 3.0, 6.8, 4.4, 1, "plate_trim", 0, pivot=(0, 10.6, 3.4), rot=(0.12, 0, 0)),
        # ---- 팔: 거대한 등갑 어깨받이 두 단 + 두툼한 팔 + 뇌문 팔 보호대
        Cube("rarm", -3, -2, -2, 4, 12, 4, "plate", 1.35),
        Cube("rarm", -6.4, -5.6, -4.6, 8.6, 5.0, 9.2, "shellplate", 0, pivot=(-1, -3, 0), rot=(0, 0, 0.12)),
        Cube("rarm", -5.2, -6.6, -3.6, 6.2, 1.2, 7.2, "shelldome", 0, pivot=(-1, -3, 0), rot=(0, 0, 0.12)),
        Cube("rarm", -6.8, -0.8, -4.4, 6.6, 3.0, 8.8, "plate_trim", 0, pivot=(-1, -0.8, 0), rot=(0, 0, 0.22)),   # 아래 단
        Cube("rarm", -4.6, 3.0, -3.0, 6.2, 1.2, 6.0, "white"),                       # 팔 청동 띠
        Cube("rarm", -4.8, 5.4, -3.2, 6.6, 4.4, 6.4, "keyplate"),                         # 뇌문 팔 보호대
        Cube("rarm", -4.9, 9.4, -3.3, 6.8, 1.0, 6.6, "white"),
        # ---- 다리: 겹친 허리 갑판(다리 따라 움직임) + 팔각 무릎 받이 + 청동 띠
        Cube("rgreave", -2, 0, -2, 4, 9, 4, "plate", 0.95),
        Cube("rgreave", -3.4, -2.6, -3.5, 5.4, 3.4, 7.0, "plate_trim", 0, pivot=(0, -2.6, 0), rot=(0, 0, 0.18)),
        Cube("rgreave", -3.8, 0.2, -3.8, 5.8, 3.4, 7.6, "plate_trim", 0, pivot=(0, -2.6, 0), rot=(0, 0, 0.24)),
        Cube("rgreave", -2.6, 5.6, -4.1, 5.2, 4.6, 1.2, "kneepad"),                  # 팔각 무릎 받이
        Cube("rgreave", -1.6, 4.8, -4.3, 3.2, 6.2, 1.0, "kneepad"),
        # ---- 쇠장화: 두툼 + 청동 코·띠 + 옥
        Cube("rboot", -2, 7, -2, 4, 5, 4, "plate", 1.4),
        Cube("rboot", -3.4, 7.2, -3.6, 6.8, 1.2, 7.2, "plate"),
        Cube("rboot", -3.5, 10.6, -4.6, 7.0, 1.8, 8.2, "white"),                      # 밑창·코
        Cube("rboot", -1.0, 7.6, -4.0, 2.0, 2.0, 0.6, "gemc"),
    ]
    return c

def vermilion():
    """주작 궁수 (사용자 그림 2026-12-11): 깃털 볏 모자 + 금 머리띠, 진홍 경갑, 깃털 어깨, 사선 가죽 끈 + 등 화살통, 금 봉황 문장, 깃털 허리 자락, 금 테 팔 보호대·정강이."""
    s = "vermilion"
    c = [
        # ---- 머리: 진홍 모자(얼굴은 트임) + 금 머리띠·이마 보석 + 위·뒤로 솟는 깃털 볏
        Cube("helm", -4, -8, -4, 8, 3, 8, "tunic", 0.75),
        Cube("helm", -4.9, -5.8, -4.9, 9.8, 1.2, 9.8, "white"),                         # 금 머리띠
        Cube("helm", -1.2, -7.6, -5.6, 2.4, 2.4, 0.8, "white", 0, pivot=(0, -6.4, -5.2), rot=(0, 0, 0.785)),   # 이마 마름모 금
        Cube("helm", -0.7, -7.1, -6.0, 1.4, 1.4, 0.6, "gem", 0, pivot=(0, -6.4, -5.7), rot=(0, 0, 0.785)),    # 홍옥
        S(Cube("helm", -3.6, -6.9, -5.4, 2.6, 0.9, 0.6, "white", 0, pivot=(-1.2, -6.2, -5.1), rot=(0, 0, -0.35))),   # 금 날개 휘장
        S(Cube("helm", -0.5, -2.6, -0.3, 1, 2.6, 0.6, "white", 0, pivot=(-4.9, -5.5, -4.6), rot=(0, 0, -0.3), local=True)),
    ]
    # 깃털 볏: 정수리 앞쪽에서 위·뒤로 부채꼴 (빨강 → 끝 주황)
    for k, (ax, az, ln, w) in enumerate(((-0.25, 0.0, 6, 1.6), (-0.55, 0.35, 6, 1.4), (-0.55, -0.35, 6, 1.4), (-0.95, 0.15, 7, 1.6),
                                          (-0.95, -0.2, 6, 1.4), (-1.3, 0.45, 5, 1.2), (-1.3, -0.45, 5, 1.2), (-1.6, 0.0, 5, 1.4))):
        c.append(Cube("helm", -w / 2, -ln, -0.4, w, ln, 0.8, "feather_up" if k % 3 else "feather_up_y", 0,
                      pivot=(az * 3.0, -8.4, -2.8 + k * 0.7), rot=(ax, 0, az), local=True))
    c += [
        # ---- 몸통: 진홍 경갑 + 금 깃 + 금 봉황 문장 + 사선 가죽 끈(앞뒤) + 금 고리
        Cube("chest", -4, 0, -2, 8, 12, 4, "tunic", 1.02),
        Cube("chest", -2.6, -0.9, -3.3, 5.2, 1.4, 1, "white"),                           # 금 깃
        Cube("chest", 0.6, 2.4, -3.3, 1.2, 2.2, 0.5, "white"),                           # 봉황 문장: 몸통
        Cube("chest", 1.6, 1.6, -3.3, 2.2, 0.9, 0.5, "white", 0, pivot=(1.6, 2.1, -3.1), rot=(0, 0, -0.5)),   # 날개
        Cube("chest", -1.6, 1.6, -3.3, 2.2, 0.9, 0.5, "white", 0, pivot=(0.6, 2.1, -3.1), rot=(0, 0, 0.5)),
        Cube("chest", 0.7, 4.4, -3.3, 1.0, 1.4, 0.5, "white_d", 0, pivot=(1.2, 4.4, -3.1), rot=(0, 0, 0.3)),   # 꼬리
        Cube("chest", -0.6, -1.5, -0.4, 1.4, 17.5, 0.8, "leather", 0, pivot=(-3.8, -0.6, -3.0), rot=(0, 0, -0.62), local=True),   # 앞 사선 끈
        Cube("chest", -0.6, -1.5, -0.4, 1.4, 17.5, 0.8, "leather", 0, pivot=(-3.8, -0.6, 3.0), rot=(0, 0, -0.62), local=True),    # 뒤 사선 끈
        Cube("chest", -1.3, 4.0, -3.7, 1.8, 1.8, 0.6, "white", 0, pivot=(-0.4, 4.9, -3.4), rot=(0, 0, 0.2)),   # 끈 금 고리
        # 등 화살통 (오른 어깨 위로 화살이 솟음)
        Cube("chest", -1.6, -1, 0, 3.2, 10, 2.6, "quiver", 0, pivot=(-1.0, 1.0, 3.4), rot=(0, 0, 0.42), local=True),
        Cube("chest", -1.8, -1.6, -0.2, 3.6, 1.0, 3.0, "white", 0, pivot=(-1.0, 1.0, 3.4), rot=(0, 0, 0.42), local=True),
        Cube("chest", -1.8, 8.4, -0.2, 3.6, 0.8, 3.0, "white", 0, pivot=(-1.0, 1.0, 3.4), rot=(0, 0, 0.42), local=True),
        Cube("chest", -0.6, 3.0, 2.6, 1.6, 1.6, 0.3, "white", 0, pivot=(-1.0, 1.0, 3.4), rot=(0, 0, 0.42), local=True),   # 통 문장
        Cube("chest", -1.1, -5.4, 0.6, 0.5, 4.8, 0.5, "wood", 0, pivot=(-1.0, 1.0, 3.4), rot=(0, 0, 0.42), local=True),   # 화살 셋
        Cube("chest", 0.0, -6.0, 1.1, 0.5, 5.4, 0.5, "wood", 0, pivot=(-1.0, 1.0, 3.4), rot=(0, 0, 0.42), local=True),
        Cube("chest", 0.9, -5.2, 0.6, 0.5, 4.6, 0.5, "wood", 0, pivot=(-1.0, 1.0, 3.4), rot=(0, 0, 0.42), local=True),
        Cube("chest", -1.5, -7.4, 0.4, 1.3, 2.4, 0.9, "base", 0, pivot=(-1.0, 1.0, 3.4), rot=(0, 0, 0.42), local=True),   # 깃 (빨강)
        Cube("chest", -0.4, -8.0, 0.9, 1.3, 2.4, 0.9, "base", 0, pivot=(-1.0, 1.0, 3.4), rot=(0, 0, 0.42), local=True),
        Cube("chest", 0.5, -7.2, 0.4, 1.3, 2.4, 0.9, "light", 0, pivot=(-1.0, 1.0, 3.4), rot=(0, 0, 0.42), local=True),
        # 허리띠 + 금 버클 홍옥 + 앞 짧은 자락
        Cube("chest", -4.9, 8.4, -3.0, 9.8, 1.8, 6.0, "leather"),
        Cube("chest", -1.3, 8.0, -3.5, 2.6, 2.6, 0.7, "white", 0, pivot=(0, 9.3, -3.2), rot=(0, 0, 0.785)),
        Cube("chest", -0.7, 8.6, -3.9, 1.4, 1.4, 0.5, "gem", 0, pivot=(0, 9.3, -3.7), rot=(0, 0, 0.785)),
        Cube("belt", -2.0, 10, -3.2, 4.0, 5, 1, "tunic_trim"),
        # ---- 팔: 부채꼴 깃털 어깨 + 가죽 팔띠 + 금 테 팔 보호대 (마름모 홍옥)
        Cube("rarm", -3, -2, -2, 4, 12, 4, "tunic", 0.5),
        Cube("rarm", -4.4, -3.0, -3.0, 5.6, 2.6, 6.0, "tunic"),
        Cube("rarm", -3.6, 2.6, -2.7, 5.2, 1.2, 5.4, "leather"),
        Cube("rarm", -3.9, 5.0, -2.9, 5.8, 4.8, 5.8, "bracer"),
        Cube("rarm", -4.5, 6.4, -0.9, 0.6, 1.8, 1.8, "white", 0, pivot=(-4.2, 7.3, 0), rot=(0.785, 0, 0)),
        Cube("rarm", -4.8, 6.8, -0.5, 0.5, 1.0, 1.0, "gem", 0, pivot=(-4.6, 7.3, 0), rot=(0.785, 0, 0)),
    ]
    for k, (ang, ln, mat, z) in enumerate(((0.3, 5.5, "feather", -2.4), (0.55, 6.0, "feather", -0.8), (0.8, 5.5, "feather_y", 0.8), (1.05, 4.5, "feather_y", 2.2),
                                           (0.45, 5.0, "feather", 1.6), (0.95, 4.0, "feather", -2.0))):
        c.append(Cube("rarm", -0.8, 0, -0.9, 1.6, ln, 1.8, mat, 0, pivot=(-3.4, -2.6, z), rot=(0, 0, ang), local=True))
    # ---- 다리: 진홍 바지 + 다리 따라 움직이는 깃털 허리 자락 (바깥으로 벌어짐, 끝 주황)
    c += [Cube("rgreave", -2, 0, -2, 4, 9, 4, "tunic", 0.45)]
    for k, (x, z, ln, mat, rz, rx) in enumerate(((-2.4, -2.9, 6.5, "feather", 0.18, -0.12), (-0.6, -3.0, 7.5, "feather_y", 0.08, -0.14),
                                               (1.0, -2.9, 6.0, "feather", 0.0, -0.12), (-3.1, -1.0, 6.5, "feather_y", 0.32, 0.0),
                                               (-3.1, 1.0, 7.0, "feather", 0.32, 0.0), (-2.4, 2.6, 6.5, "feather_y", 0.18, 0.12),
                                               (-0.6, 2.7, 6.0, "feather", 0.08, 0.14), (1.0, 2.6, 6.5, "feather_y", 0.0, 0.12))):
        c.append(Cube("rgreave", -0.9, 0, -0.5, 1.8, ln, 1.0, mat, 0, pivot=(x, -2.4, z), rot=(rx, 0, rz), local=True))
    c += [
        # ---- 장화: 진홍 + 금 윗테·밑창 + 정강이 마름모 홍옥
        Cube("rboot", -2, 7, -2, 4, 5, 4, "tunic", 0.85),
        Cube("rboot", -2.9, 6.0, -2.9, 5.8, 1.0, 5.8, "white"),
        Cube("rboot", -2.9, 11.2, -3.6, 5.8, 1.0, 6.6, "white"),
        Cube("rboot", -1.3, 6.6, -3.4, 2.6, 2.6, 0.7, "white", 0, pivot=(0, 7.9, -3.1), rot=(0, 0, 0.785)),
        Cube("rboot", -0.7, 7.2, -3.8, 1.4, 1.4, 0.5, "gem", 0, pivot=(0, 7.9, -3.6), rot=(0, 0, 0.785)),
    ]
    return c

def white_tiger():
    """백호 무투가 (사용자 그림 2026-12-11): 호랑이 줄무늬 머리띠 + 금 보석 + 귀, 흰 도복(검은 깃·검은 띠), 흰 털 목도리, 은 어깨판, 검은 바지 + 은 무릎판, 흰 각반·검은 신."""
    s = "white_tiger"
    c = [
        # ---- 머리: 줄무늬 머리띠(얼굴 트임) + 이마 금 보석 + 흰 귀
        Cube("helm", -4.8, -8.2, -4.8, 9.6, 2.8, 9.6, "band"),
        Cube("helm", -4.4, -8.6, -4.4, 8.8, 0.6, 8.8, "band"),
        Cube("helm", -0.8, -7.6, -5.4, 1.6, 1.6, 0.6, "gem", 0, pivot=(0, -6.8, -5.1), rot=(0, 0, 0.785)),
        Cube("helm", -0.4, -7.2, -5.7, 0.8, 0.8, 0.4, "gem_l", 0, pivot=(0, -6.8, -5.5), rot=(0, 0, 0.785)),
        S(Cube("helm", -4.4, -10.6, -2.2, 2.6, 2.6, 1.2, "light", 0, pivot=(-3.1, -8.4, -1.6), rot=(0, 0, -0.15))),   # 귀
        S(Cube("helm", -3.9, -10.0, -2.5, 1.6, 1.6, 0.4, "pink", 0, pivot=(-3.1, -8.4, -1.6), rot=(0, 0, -0.15))),
        # ---- 몸통: 흰 도복 + 검은 깃(교차) + 흰 털 목도리 + 검은 띠(매듭·늘어진 끈) + 등 백호 문장
        Cube("chest", -4, 0, -2, 8, 12, 4, "gi", 1.02),
        Cube("chest", -0.6, 0, -0.4, 1.4, 9.2, 0.6, "ink", 0, pivot=(-3.2, -0.4, -3.2), rot=(0, 0, -0.5), local=True),   # 깃 (왼→오)
        Cube("chest", -0.8, 0, -0.4, 1.4, 6.0, 0.6, "ink", 0, pivot=(3.2, -0.4, -3.3), rot=(0, 0, 0.62), local=True),
        Cube("chest", -5.2, -1.6, -3.6, 10.4, 2.4, 7.2, "fur"),                        # 털 목도리
        Cube("chest", -4.9, 7.8, -3.4, 9.8, 2.0, 6.8, "ink"),                          # 검은 띠
        Cube("chest", -1.2, 7.4, -3.9, 2.4, 2.6, 0.8, "ink"),                          # 매듭
        Cube("chest", -1.6, 9.6, -3.7, 1.2, 4.2, 0.5, "ink", 0, pivot=(-1.0, 9.6, -3.5), rot=(0, 0, 0.12)),   # 늘어진 끈
        Cube("chest", 0.4, 9.6, -3.7, 1.2, 3.6, 0.5, "ink", 0, pivot=(1.0, 9.6, -3.5), rot=(0, 0, -0.12)),
        Cube("chest", -1.4, 2.6, 3.2, 2.8, 2.4, 0.4, "ink"),                           # 등 백호 머리 (도드라짐)
        Cube("chest", -2.0, 2.0, 3.2, 0.8, 0.8, 0.4, "ink"), Cube("chest", 1.2, 2.0, 3.2, 0.8, 0.8, 0.4, "ink"),
        Cube("chest", -0.9, 3.0, 3.5, 0.5, 0.5, 0.2, "gem"), Cube("chest", 0.4, 3.0, 3.5, 0.5, 0.5, 0.2, "gem"),
        Cube("chest", -2.4, 5.4, 3.2, 3.0, 0.6, 0.4, "ink", 0, pivot=(-0.9, 5.7, 3.4), rot=(0, 0, 0.35)),     # 발톱 자국
        Cube("chest", -0.2, 5.8, 3.2, 3.0, 0.6, 0.4, "ink", 0, pivot=(1.3, 6.1, 3.4), rot=(0, 0, 0.35)),
        # 도복 아랫자락 (앞뒤, 허리 아래)
        Cube("belt", -4.2, 10, -2.9, 8.4, 5.0, 1, "gi_hem", 0, pivot=(0, 10, -2.4), rot=(-0.08, 0, 0)),
        Cube("belt", -4.2, 10, 1.9, 8.4, 5.0, 1, "gi_hem", 0, pivot=(0, 10, 2.4), rot=(0.08, 0, 0)),
        # ---- 팔: 은 어깨판 두 겹 + 흰 소매(팔꿈치 아래 검은 띠) + 은 팔꿈치
        Cube("rarm", -3, -2, -2, 4, 12, 4, "gi", 0.55),
        Cube("rarm", -5.0, -3.6, -3.2, 5.6, 2.6, 6.4, "steelp", 0, pivot=(-2, -2.2, 0), rot=(0, 0, 0.18)),
        Cube("rarm", -5.6, -1.4, -3.0, 4.2, 2.4, 6.0, "steelp", 0, pivot=(-2, -1.4, 0), rot=(0, 0, 0.3)),
        Cube("rarm", -3.6, 5.0, -2.6, 5.2, 1.4, 5.2, "ink"),                           # 소매 끝 검은 띠
        Cube("rarm", -4.0, 3.2, -1.2, 1.0, 2.0, 2.4, "steelp"),                         # 은 팔꿈치 (바깥)
        Cube("rarm", -3.7, 1.0, -2.5, 0.4, 0.5, 1.4, "ink", 0, pivot=(-3.6, 1.2, -1.8), rot=(0, 0, 0.3)),   # 소매 줄 (백호)
        Cube("rarm", -3.7, 2.2, 0.6, 0.4, 0.5, 1.6, "ink", 0, pivot=(-3.6, 2.4, 1.4), rot=(0, 0, 0.3)),
        # ---- 다리: 넉넉한 검은 바지 + 은 무릎판(십자) + 도복 옆자락
        Cube("rgreave", -2, 0, -2, 4, 9, 4, "pants", 0.7),
        Cube("rgreave", -2.6, 3.8, -3.3, 5.2, 3.4, 1.0, "steelp"),
        Cube("rgreave", -1.4, 3.0, -3.5, 2.8, 5.0, 0.8, "steelp"),
        Cube("rgreave", -2.9, -1.6, -2.7, 5.2, 4.2, 5.4, "gi_hem", 0, pivot=(0, -1.6, 0), rot=(0, 0, 0.1)),
        Cube("rgreave", -3.1, 0.2, -2.2, 0.4, 0.6, 1.8, "ink", 0, pivot=(-3.0, 0.4, -1.3), rot=(0.3, 0, 0)),   # 자락 줄
        # ---- 발: 흰 각반 + 검은 신 + 흰 코
        Cube("rboot", -2, 7, -2, 4, 5, 4, "gi", 0.75),
        Cube("rboot", -2.8, 8.8, -2.8, 5.6, 1.0, 5.6, "light"),
        Cube("rboot", -2.9, 10.2, -3.6, 5.8, 1.9, 6.6, "ink"),
        Cube("rboot", -2.4, 10.6, -4.0, 4.8, 1.0, 0.6, "light"),
    ]
    return c

def evo_guardian():
    """사신수 소재 진화 갑옷 (사용자 그림 2026-12-11, 네더라이트 바탕): 현무 등딱지 투구 · 주작 깃털 망토 · 청룡 비늘 치마갑옷 · 백호 털가죽 신발 덮개.
    부위마다 따로 입으므로 칸별 묶음(helm·chest·arm / belt·greave / boot)이 각 아이템 하나씩이다."""
    s = "evo_guardian"
    c = [
        # ---- 투구: 네더라이트 통투구(흰 눈 틈) + 위에 덮은 현무 등딱지 (녹색 테 + 세 단 볼록)
        Cube("helm", -4, -8, -4, 8, 8, 8, "nhelm", 1.0),
        Cube("helm", -4.6, -6.6, -5.0, 9.2, 0.9, 0.9, "goldclasp"),                          # 눈썹 금테
        S(Cube("helm", -4.9, -3.6, -4.9, 1.2, 3.8, 1.2, "nplate")),                          # 볼가리개 (튀어나옴)
        Cube("helm", -0.7, -5.2, -5.2, 1.4, 4.4, 0.9, "nplate"),                             # 콧등 가리개
        Cube("helm", -5.6, -9.6, -5.6, 11.2, 1.8, 11.2, "shellrim"),
        Cube("helm", -5.0, -11.0, -5.0, 10.0, 1.6, 10.0, "tshell"),
        Cube("helm", -4.0, -12.2, -4.0, 8.0, 1.4, 8.0, "tshell"),
        Cube("helm", -2.6, -13.0, -2.6, 5.2, 1.0, 5.2, "tshell"),
        # ---- 갑옷: 네더라이트 몸통·팔 + 금 걸쇠 둘 + 어깨를 덮는 주작 깃털 망토 + 등 뒤로 길게 늘어진 깃털
        Cube("chest", -4, 0, -2, 8, 12, 4, "nplate", 1.02),
        Cube("chest", -3.4, 0.4, -3.4, 1.4, 1.4, 0.7, "goldclasp"), Cube("chest", 2.0, 0.4, -3.4, 1.4, 1.4, 0.7, "goldclasp"),
        Cube("chest", -5.4, -1.4, -3.4, 10.8, 2.2, 7.0, "feather"),                       # 목 둘레 깃 깃
        Cube("rarm", -3, -2, -2, 4, 12, 4, "nplate", 1.0),
        Cube("chest", -3.2, 1.2, -2.8, 6.4, 4.6, 0.9, "nplate"),                           # 가슴판 (볼록)
        Cube("chest", -3.6, 6.0, -2.7, 7.2, 1.2, 0.8, "goldclasp"),                          # 허리 금띠
        Cube("rarm", -3.4, 7.4, -2.4, 4.8, 3.0, 4.8, "nplate", 0.2),                        # 팔뚝 보호대
    ]
    # 어깨 깃털: 바깥·아래로 겹겹이 (빨강 → 끝 주황)
    for k, (ang, ln, z, mat) in enumerate(((0.25, 6.0, -2.6, "feather"), (0.5, 7.0, -1.2, "feather"), (0.75, 6.5, 0.2, "feather_y"),
                                           (1.0, 5.5, 1.6, "feather"), (0.4, 6.5, 2.6, "feather_y"), (0.65, 5.0, -2.4, "feather_y"),
                                           (0.15, 7.5, 0.8, "feather"))):
        c.append(Cube("rarm", -1.0, 0, -0.8, 2.0, ln, 1.6, mat, 0, pivot=(-2.6, -3.0, z), rot=(0, 0, ang), local=True))
    # 등 망토: 다섯 줄로 길게 (무릎 아래까지), 살짝 뒤로 벌어짐
    for k, x in enumerate((-4.4, -2.4, -0.4, 1.6, 3.6)):
        ln = 18 + (3 if k == 2 else 2 if k in (1, 3) else 0)
        c.append(Cube("chest", -1.0, 0, -0.4, 2.0, ln, 0.8, "feather", 0, pivot=(x + 0.4, -0.6, 2.8), rot=(0.12, 0, (2 - k) * -0.05), local=True))
        c.append(Cube("chest", -1.0, 0, -0.4, 2.0, ln - 7, 0.8, "feather_y", 0, pivot=(x + 1.2, 0.4, 3.5), rot=(0.18, 0, (2 - k) * -0.06), local=True))
    for k, x in enumerate((-4.6, 2.6)):   # 망토 옆 앞쪽으로 넘어온 깃
        c.append(Cube("chest", -0.4, 0, -1.0, 0.8, 9, 2.0, "feather", 0, pivot=(x + (0 if k else 0.4), -0.8, -1.8), rot=(0, 0, 0.18 if k == 0 else -0.18), local=True))
    c += [
        # ---- 각반: 네더라이트 바지 + 검은 허리띠 + 다리 따라 움직이는 청룡 비늘 치마 세 단
        Cube("rgreave", -2, 0, -2, 4, 9, 4, "nplate", 0.5),
        Cube("belt", -4.6, 7.6, -2.6, 9.2, 1.6, 5.2, "ink"),
        Cube("belt", -0.8, 7.4, -2.9, 1.6, 2.0, 0.5, "nplate"),
        Cube("rgreave", -3.1, -2.2, -3.3, 5.4, 3.2, 6.6, "bscale", 0, pivot=(0, -2.2, 0), rot=(0, 0, 0.12)),
        Cube("rgreave", -3.5, 0.4, -3.6, 5.8, 3.2, 7.2, "bscale", 0, pivot=(0, -2.2, 0), rot=(0, 0, 0.18)),
        Cube("rgreave", -3.9, 3.0, -3.9, 6.2, 3.2, 7.8, "bscale", 0, pivot=(0, -2.2, 0), rot=(0, 0, 0.24)),
        # ---- 신발: 백호 털가죽 덮개 (두툼, 위 털 깃·검은 발톱)
        Cube("rboot", -2, 7, -2, 4, 5, 4, "furstripe", 1.2),
        Cube("rboot", -3.6, 5.4, -3.6, 7.2, 1.6, 7.2, "furstripe"),
        Cube("rboot", -3.4, 10.4, -4.4, 6.8, 1.8, 2.0, "furstripe"),
        Cube("rboot", -2.6, 11.4, -4.8, 0.8, 0.8, 0.6, "ink"), Cube("rboot", -0.4, 11.4, -4.8, 0.8, 0.8, 0.6, "ink"), Cube("rboot", 1.8, 11.4, -4.8, 0.8, 0.8, 0.6, "ink"),
    ]
    return c

def imugi_metalhide():
    """이무기 금속가죽 · 오리할콘 갑옷 (사용자 시안 2026-12-22): 이무기 머리 투구 + 입·턱 가리개, 흉갑·팔·정강이·발등만 오리할콘 판."""
    s = "imugi_metalhide"
    c = base(s, "mscale", "mscale", "mscale", "mscale", "mscale")
    c += [
        # ---- 투구: 앞으로 내민 윗주둥이, 호박빛 눈, 뒤로 겹친 비늘 갈기
        Cube("helm", -4.6, -9.8, -8.6, 9.2, 3.0, 4.4, "mscale"), Cube("helm", -3.8, -9.2, -10.6, 7.6, 2.4, 2.2, "mplate"),
        Cube("helm", -3.4, -10.4, -7.4, 6.8, 0.9, 4.0, "mplate", 0, pivot=(0, -10, -5), rot=(0.08, 0, 0)),
        S(Cube("helm", -5.1, -8.9, -7.2, 0.7, 1.1, 2.6, "eye_m")),
        S(Cube("helm", -5.5, -10.1, -7.8, 1.6, 1.1, 5.0, "mplate", 0, pivot=(-4.8, -9.6, -5), rot=(0.1, 0, 0.12))),
        S(Cube("helm", -2.7, -8.5, -10.8, 0.9, 0.8, 0.4, "dark")),                                      # 콧구멍
        Cube("helm", -4.6, -10.6, -4.4, 9.2, 1.4, 9.6, "mplate"),                                        # 정수리
        # 오리할콘: 정수리 판 둘
        Cube("helm", -1.8, -11.4, -4.6, 3.6, 1.0, 6.4, "ori"), Cube("helm", -1.3, -11.0, -7.8, 2.6, 0.9, 3.4, "ori"),
        # 입·턱 가리개: 앞판 · 턱 · 볼 · 뒤로 도는 띠
        Cube("helm", -4.7, -3.1, -6.2, 9.4, 1.9, 1.2, "ori"), Cube("helm", -3.9, -1.3, -6.0, 7.8, 1.9, 1.2, "ori"),
        Cube("helm", -1.0, -3.1, -6.6, 2.0, 3.4, 0.6, "ori_l"),
        S(Cube("helm", -5.7, -3.1, -5.9, 1.0, 3.0, 5.4, "ori")), S(Cube("helm", -5.9, -5.3, -1.6, 1.0, 5.4, 2.0, "ori")),
        S(Cube("helm", -5.6, -1.5, 0.2, 0.9, 1.6, 5.2, "ori")), Cube("helm", -5.2, -1.5, 5.0, 10.4, 1.6, 0.9, "ori"),
    ]
    for k, y in enumerate((-9.6, -7.0, -4.4)):   # 비늘 갈기: 옆 두 장씩 세 단, 뒤 세 단
        c.append(S(Cube("helm", -0.6, 0, 0, 1.2, 3.2, 5.0, "mplate", 0, pivot=(-5.0, y, -1.8 + k * 0.5), rot=(-0.22, -0.32, 0), local=True)))
        c.append(S(Cube("helm", -0.6, 0, 0, 1.2, 3.2, 4.2, "mplate", 0, pivot=(-4.8, y + 0.8, 2.0), rot=(-0.3, -0.5, 0), local=True)))
        c.append(Cube("helm", -4.4, 0, -0.6, 8.8, 3.6, 1.2, "mplate", 0, pivot=(0, y, 5.0), rot=(0.42, 0, 0), local=True))
    c += [
        # ---- 상의: 목깃, 세 단으로 좁아지는 흉갑, 허리 띠와 자락
        Cube("chest", -4.8, -1.0, -3.4, 9.6, 1.5, 6.8, "mband"),
        Cube("chest", -4.6, 0.8, -4.0, 9.2, 3.4, 1.0, "ori"), Cube("chest", -3.6, 4.0, -3.9, 7.2, 2.2, 0.9, "ori"), Cube("chest", -2.2, 6.0, -3.8, 4.4, 2.0, 0.8, "ori"),
        Cube("chest", -0.6, 1.2, -4.4, 1.2, 6.2, 0.6, "ori_l"),
        S(Cube("chest", -0.5, 0, -0.5, 1.0, 5.2, 1.0, "ori", 0, pivot=(-4.4, 1.0, -3.6), rot=(0, 0, -0.32), local=True)),
        Cube("chest", -5.3, 9.0, -3.3, 10.6, 1.4, 6.6, "mband"), Cube("chest", -1.2, 8.8, -3.8, 2.4, 1.8, 0.8, "mplate"),
        S(Cube("chest", -5.2, 10.4, -3.3, 4.8, 2.6, 1.0, "mplate", 0, pivot=(-3, 10.4, -3), rot=(-0.12, 0, 0.05))),
        Cube("chest", -5.2, 10.4, 2.3, 10.4, 2.6, 1.0, "mplate", 0, pivot=(0, 10.4, 2.8), rot=(0.12, 0, 0)),
        # 어깨는 가죽 비늘, 위팔·아래팔 바깥에 오리할콘
        Cube("rarm", -4.6, -3.6, -3.4, 6.0, 3.0, 6.8, "mplate"),
        Cube("rarm", -5.0, -0.8, -2.7, 1.2, 3.0, 5.4, "ori", 0, pivot=(-4.4, -0.8, 0), rot=(0, 0, 0.1)), Cube("rarm", -4.8, 2.0, -2.3, 1.0, 2.0, 4.6, "ori"),
        Cube("rarm", -4.1, 3.9, -3.1, 6.0, 1.0, 6.2, "mband"),
        Cube("rarm", -5.0, 5.0, -2.7, 1.2, 4.4, 5.4, "ori"), Cube("rarm", -5.3, 4.4, -1.5, 1.2, 2.2, 3.0, "ori_l"),
        Cube("rarm", -4.2, 5.4, -3.6, 2.6, 3.8, 0.9, "ori"),
        Cube("rarm", -4.1, 9.6, -3.1, 6.0, 1.0, 6.2, "mband"),
        # ---- 하의: 허벅지 비늘판, 무릎에서 내려오는 정강이판
        Cube("belt", -4.8, 7.6, -2.8, 9.6, 1.4, 5.6, "mband"),
        Cube("rgreave", -3.0, 0.4, -2.9, 1.0, 4.2, 5.8, "mplate", 0, pivot=(-2.6, 0.4, 0), rot=(0, 0, 0.08)),
        Cube("rgreave", -2.2, 0.8, -3.0, 4.4, 2.4, 0.7, "mplate"),
        Cube("rgreave", -2.7, 3.0, -2.7, 5.4, 0.9, 5.4, "mband"),
        Cube("rgreave", -2.4, 4.2, -3.9, 4.8, 3.0, 1.2, "ori"), Cube("rgreave", -1.9, 7.0, -3.8, 3.8, 2.6, 1.0, "ori"),
        Cube("rgreave", -0.5, 3.4, -4.3, 1.0, 5.4, 0.6, "ori_l"), Cube("rgreave", -3.45, 4.4, -3.35, 0.9, 3.6, 2.6, "ori"),
        # ---- 신발: 가죽 목 띠, 발등 두 단, 어두운 밑창
        Cube("rboot", -3.2, 6.0, -3.2, 6.4, 1.3, 6.4, "mband"),
        Cube("rboot", -2.4, 8.9, -4.3, 4.8, 1.6, 1.6, "ori"), Cube("rboot", -2.6, 10.3, -5.2, 5.2, 1.7, 2.4, "ori"),
        Cube("rboot", -3.1, 11.9, -5.0, 6.2, 1.1, 8.1, "dark"),
    ]
    return c

def frozen_orichalcum():
    """얼어붙은 오리할콘 전쟁갑옷 (사용자 시안 2026-12-22): 갈색 가죽 위에 깨진 드라우그 갑주 조각을 오리할콘 띠·리벳으로 이어 붙임. 서리와 고드름."""
    s = "frozen_orichalcum"
    c = base(s, "fleather", "fleather", "fleather", "fleather", "fleather")
    def icicles(group, pts):
        return [Cube(group, x, y, z, 0.7, ln, 0.7, "ice") for x, y, z, ln in pts]
    c += [
        # ---- 전쟁헬멧: 조각 덮개 + 이마 띠 + 볼 가리개
        Cube("helm", -4.8, -10.0, -4.8, 9.6, 1.3, 9.6, "shardf"), Cube("helm", -3.4, -10.8, -3.2, 5.0, 1.0, 6.2, "shardf"),
        Cube("helm", 0.6, -11.1, -4.4, 4.0, 1.2, 4.4, "ice"),
        Cube("helm", -5.6, -9.0, -5.5, 5.2, 2.2, 1.0, "shardf"), Cube("helm", 0.6, -8.8, -5.4, 4.8, 2.0, 0.9, "shard"),
        S(Cube("helm", -5.7, -8.8, -3.6, 0.9, 4.0, 7.0, "shardf")),
        Cube("helm", -4.4, -8.4, 5.0, 6.0, 5.4, 0.9, "shardf"), Cube("helm", 0.8, -5.6, 5.0, 4.1, 4.4, 0.7, "shard"),
        Cube("helm", -5.8, -7.2, -5.9, 11.6, 1.7, 1.0, "orir"), Cube("helm", -5.8, -7.2, 5.1, 11.6, 1.7, 1.0, "orir"),
        S(Cube("helm", -6.0, -7.2, -5.6, 1.0, 1.7, 11.2, "orir")),
        Cube("helm", -0.9, -7.6, -6.3, 1.8, 2.5, 0.7, "ori"), S(Cube("helm", -4.4, -7.4, -6.2, 1.5, 2.1, 0.6, "ori_l")),
        S(Cube("helm", -5.7, -5.4, -5.8, 2.2, 5.6, 1.1, "shardf")), S(Cube("helm", -5.9, -5.4, -5.4, 0.9, 5.4, 2.6, "ori")),
        S(Cube("helm", -5.0, -2.6, -6.1, 0.9, 0.9, 0.5, "ori_l")),
    ]
    c += icicles("helm", ((3.2, -5.5, -5.7, 1.6), (-5.9, 0.0, -5.4, 1.4), (5.1, 0.0, -4.6, 1.8)))
    c += [
        # ---- 전쟁갑옷: 엇갈린 가슴 조각, 어깨끈, 비스듬한 가슴 띠
        Cube("chest", -4.9, 0.6, -3.9, 5.2, 4.8, 1.0, "shardf"), Cube("chest", 0.5, 1.8, -3.8, 4.4, 5.0, 0.9, "shard"),
        Cube("chest", -3.6, 5.8, -3.7, 4.0, 3.8, 0.8, "shard"), Cube("chest", 0.0, 7.2, -3.8, 3.8, 3.4, 0.9, "shardf"),
        Cube("chest", -4.4, 0.4, 2.9, 5.0, 5.2, 1.0, "shard"), Cube("chest", 0.2, 3.6, 3.0, 4.4, 5.2, 1.0, "shardf"),
        S(Cube("chest", -4.6, -1.4, -3.6, 1.8, 1.0, 7.2, "ori")), S(Cube("chest", -4.6, -1.0, -4.3, 1.8, 3.4, 0.9, "orir")), S(Cube("chest", -4.6, -1.0, 3.5, 1.8, 3.4, 0.9, "ori")),
        S(Cube("chest", -4.1, 0.6, -4.7, 0.9, 0.9, 0.5, "ori_l")),
        Cube("chest", -6.4, -0.9, -0.5, 12.8, 1.8, 0.9, "orir", 0, pivot=(0, 4.6, -4.3), rot=(0, 0, -0.62), local=True),
        Cube("chest", -1.1, -1.2, -0.9, 2.2, 2.4, 0.6, "ori", 0, pivot=(0, 4.6, -4.3), rot=(0, 0, -0.62), local=True),
        # 어깨: 조각 두 겹 + 서리 + 고드름 / 아래팔: 조각 판을 띠 둘로 고정
        Cube("rarm", -5.0, -4.2, -3.6, 6.4, 3.4, 7.2, "shardf"), Cube("rarm", -5.3, -1.2, -3.3, 2.6, 3.0, 6.6, "shardf", 0, pivot=(-4.4, -1.2, 0), rot=(0, 0, 0.16)),
        Cube("rarm", -4.4, -4.9, -2.4, 4.0, 1.0, 4.6, "ice"),
        Cube("rarm", -4.8, 5.0, -2.8, 1.2, 4.4, 5.6, "shardf"), Cube("rarm", -3.8, 5.4, -3.7, 3.6, 3.8, 0.9, "shard"),
        Cube("rarm", -4.3, 4.8, -3.3, 6.5, 1.2, 6.6, "ori"), Cube("rarm", -4.3, 8.4, -3.3, 6.5, 1.2, 6.6, "ori"),
        Cube("rarm", -5.2, 4.8, -0.8, 0.8, 4.8, 1.6, "ori"), Cube("rarm", -2.6, 4.9, -4.0, 1.0, 1.0, 0.6, "ori_l"), Cube("rarm", -2.6, 8.5, -4.0, 1.0, 1.0, 0.6, "ori_l"),
    ]
    c += icicles("rarm", ((-5.4, 1.6, -2.8, 2.0), (-5.6, 1.6, -0.4, 1.4), (-5.4, 1.6, 1.8, 2.2), (-4.6, 9.4, -2.6, 1.4)))
    c += icicles("chest", ((1.0, 10.4, -3.8, 1.8), (2.8, 10.4, -3.8, 1.2), (-2.8, 9.4, -3.7, 1.4)))
    c += [
        # ---- 전쟁바지: 오리할콘 허리띠·버클, 찢긴 조각 자락, 무릎판과 정강이 띠
        Cube("belt", -5.2, 8.4, -3.3, 10.4, 1.8, 6.6, "orir"),
        Cube("belt", -1.6, 7.8, -4.0, 3.2, 3.0, 0.8, "ori_l"), Cube("belt", -0.8, 8.6, -4.2, 1.6, 1.4, 0.5, "leather_d"),
        Cube("rgreave", -3.1, -1.6, -3.1, 2.4, 5.4, 6.2, "shardf", 0, pivot=(-2.6, -1.6, 0), rot=(0, 0, 0.14)),
        Cube("rgreave", -2.4, -1.4, -3.4, 3.8, 4.4, 0.9, "shardf", 0, pivot=(0, -1.4, -3), rot=(-0.12, 0, 0)),
        Cube("rgreave", -2.2, -1.4, 2.5, 4.0, 5.0, 0.9, "shard", 0, pivot=(0, -1.4, 3), rot=(0.12, 0, 0)),
        Cube("rgreave", -2.9, 4.4, -2.9, 5.8, 1.6, 5.8, "ori"),
        Cube("rgreave", -1.9, 3.4, -4.0, 3.8, 3.6, 1.2, "shardf"), Cube("rgreave", -2.6, 4.2, -3.8, 5.2, 2.0, 0.9, "shard"),
        Cube("rgreave", -2.3, 7.2, -3.3, 3.2, 2.0, 0.8, "shard"),
        # ---- 전쟁부츠: 목의 서리 앉은 띠, 발등 띠, 서리 낀 앞코, 갈색 밑창
        Cube("rboot", -3.3, 6.0, -3.3, 6.6, 1.9, 6.6, "ori"), Cube("rboot", -2.2, 5.6, -3.7, 4.0, 2.2, 0.8, "shardf"),
        Cube("rboot", -2.8, 10.0, -5.2, 5.6, 2.0, 3.0, "shardf"), Cube("rboot", -3.3, 8.6, -4.0, 6.6, 1.3, 3.4, "ori", 0, pivot=(0, 9, -2.5), rot=(0.25, 0, 0)),
        Cube("rboot", -3.4, 8.6, -1.0, 0.7, 3.2, 1.4, "ori"), Cube("rboot", 2.7, 8.6, -1.0, 0.7, 3.2, 1.4, "ori"),
        Cube("rboot", -3.2, 11.8, -5.3, 6.4, 1.2, 8.5, "leather_d"),
    ]
    c += icicles("rgreave", ((-3.4, 3.6, -2.4, 1.8), (-3.5, 3.6, 0.8, 1.3), (-1.8, 2.8, -3.9, 1.4)))
    return c

EXACT = {"imugi_metalhide", "frozen_orichalcum"}   # 소수 크기 상자의 무늬가 옆 칸을 물지 않게: 정수 크기 + 축별 늘림으로 쓴다
DESIGNS = {"qilin": qilin, "azure_dragon": azure_dragon, "black_tortoise": black_tortoise, "vermilion": vermilion, "white_tiger": white_tiger, "evo_guardian": evo_guardian,
           "imugi_metalhide": imugi_metalhide, "frozen_orichalcum": frozen_orichalcum}

ICONS_ONLY = {}   # 아이콘 그림만 쓰는 모델
import armor3d_designs
armor3d_designs.register(globals())   # 2026-12-23: 모든 방어구를 새 재질·새 모델로 (옛 신수 5벌·진화 갑옷도 덮어씀)

def cubes_of(s):
    out = mirror_arm(mirror_x(DESIGNS[s]()))
    for c in out: c.exact = s in EXACT
    return out

# ---------------------------------------------------------------- UV 배치 (상자마다 (2d+2w) × (d+h) 자리)
def uv_size(c):
    r = (lambda v: math.floor(v + 0.5)) if getattr(c, "exact", False) else math.floor
    w, h, d = r(c.w), r(c.h), r(c.d)
    return max(1, w), max(1, h), max(1, d)

def pack(cubes):
    x = y = row = 0
    out = []
    order = sorted(range(len(cubes)), key=lambda k: -(uv_size(cubes[k])[1] + uv_size(cubes[k])[2]))
    pos = {}
    for k in order:
        w, h, d = uv_size(cubes[k]); W, H = 2 * d + 2 * w, d + h
        if x + W > TEX: x, y, row = 0, y + row, 0
        pos[k] = (x, y); x += W; row = max(row, H)
    if y + row > TEX: raise SystemExit("텍스처 자리 모자람")
    return [pos[k] for k in range(len(cubes))]

def faces_uv(u, v, w, h, d):
    # 마크 상자 UV: north = 앞(-z)
    return {"up": (u + d, v, w, d), "down": (u + d + w, v, w, d), "east": (u, v + d, d, h), "north": (u + d, v + d, w, h),
            "west": (u + d + w, v + d, d, h), "south": (u + d + w + d, v + d, w, h)}

def texture(s, cubes, uvs):
    img = Image.new("RGBA", (TEX, TEX), (0, 0, 0, 0))
    for c, (u, v) in zip(cubes, uvs):
        w, h, d = uv_size(c)
        for face, (x0, y0, fw, fh) in faces_uv(u, v, w, h, d).items():
            mat = c.faces.get(face, c.mat)
            k = {"up": 1.08, "down": 0.75, "north": 1.0, "south": 0.92, "east": 0.88, "west": 0.88}[face]
            for j in range(fh):
                for i in range(fw):
                    ii = i
                    if c.front:
                        o = c.front(face, ii, j, fw, fh)
                        if o == "none": continue
                    col = mat(face, ii, j, fw, fh) if callable(mat) else paint(s, mat, face, ii, j, fw, fh)
                    if col is None: continue
                    img.putpixel((x0 + i, y0 + j), sh(col, k))
    return img

# ---------------------------------------------------------------- Java
def java(all_sets):
    L = []
    L.append("package com.example.animalfolklore.gear.client;\n")
    L.append("import net.minecraft.client.model.geom.PartPose;\nimport net.minecraft.client.model.geom.builders.*;\n")
    L.append("/** tools/beast_armor3d.py 가 만든 신수 갑주 입체 모델 (손으로 고치지 말 것). */")
    L.append("public final class BeastArmorModels {\n    private BeastArmorModels() {}\n")
    L.append("    private static PartDefinition group(PartDefinition parent, String name) {\n        return parent.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.ZERO);\n    }\n")
    for s, (cubes, uvs) in all_sets.items():
        fn = "".join(w.capitalize() for w in s.split("_"))
        L.append(f"    public static LayerDefinition {fn[0].lower() + fn[1:]}() {{")
        L.append("        MeshDefinition mesh = new MeshDefinition();\n        PartDefinition root = mesh.getRoot();")
        L.append("        PartDefinition head = root.addOrReplaceChild(\"head\", CubeListBuilder.create(), PartPose.ZERO);")
        L.append("        head.addOrReplaceChild(\"hat\", CubeListBuilder.create(), PartPose.ZERO);")
        L.append("        root.addOrReplaceChild(\"hat\", CubeListBuilder.create(), PartPose.ZERO);")
        L.append("        PartDefinition body = root.addOrReplaceChild(\"body\", CubeListBuilder.create(), PartPose.ZERO);")
        L.append("        PartDefinition rightArm = root.addOrReplaceChild(\"right_arm\", CubeListBuilder.create(), PartPose.offset(-5.0F, 2.0F, 0.0F));")
        L.append("        PartDefinition leftArm = root.addOrReplaceChild(\"left_arm\", CubeListBuilder.create(), PartPose.offset(5.0F, 2.0F, 0.0F));")
        L.append("        PartDefinition rightLeg = root.addOrReplaceChild(\"right_leg\", CubeListBuilder.create(), PartPose.offset(-1.9F, 12.0F, 0.0F));")
        L.append("        PartDefinition leftLeg = root.addOrReplaceChild(\"left_leg\", CubeListBuilder.create(), PartPose.offset(1.9F, 12.0F, 0.0F));")
        parent = {"helm": "head", "chest": "body", "belt": "body", "rarm": "rightArm", "larm": "leftArm",
                  "rgreave": "rightLeg", "lgreave": "leftLeg", "rboot": "rightLeg", "lboot": "leftLeg"}
        for g, p in parent.items():
            L.append(f"        PartDefinition {g} = group({p}, \"{g}\");")
        def f(v): return f"{v:.3f}F"
        for k, (c, (u, v)) in enumerate(zip(cubes, uvs)):
            mir = ""
            cube = f"CubeListBuilder.create().texOffs({u}, {v}){mir}.addBox({f(c.x)}, {f(c.y)}, {f(c.z)}, {f(c.w)}, {f(c.h)}, {f(c.d)}, new CubeDeformation({f(c.inf)}))"
            if s in EXACT:
                W, H, D = uv_size(c); gx, gy, gz = (c.w - W) / 2, (c.h - H) / 2, (c.d - D) / 2
                cube = f"CubeListBuilder.create().texOffs({u}, {v}).addBox({f(c.x + gx)}, {f(c.y + gy)}, {f(c.z + gz)}, {f(W)}, {f(H)}, {f(D)}, new CubeDeformation({f(gx + c.inf)}, {f(gy + c.inf)}, {f(gz + c.inf)}))"
            if c.pivot is None:
                pose = "PartPose.ZERO"
            else:
                px_, py_, pz_ = c.pivot
                pose = f"PartPose.offsetAndRotation({f(px_)}, {f(py_)}, {f(pz_)}, {f(c.rot[0])}, {f(c.rot[1])}, {f(c.rot[2])})"
            L.append(f"        {c.group}.addOrReplaceChild(\"c{k}\", {cube}, {pose});")
        L.append(f"        return LayerDefinition.create(mesh, {TEX}, {TEX});\n    }}\n")
    L.append("}")
    os.makedirs(os.path.dirname(JAVA), exist_ok=True)
    open(JAVA, "w", encoding="utf-8").write("\n".join(L) + "\n")

# ---------------------------------------------------------------- 미리보기 (간이 3D: 상자를 그대로 투영)
PARTS = {"head": (0, 0, 0), "body": (0, 0, 0), "right_arm": (-5, 2, 0), "left_arm": (5, 2, 0), "right_leg": (-1.9, 12, 0), "left_leg": (1.9, 12, 0)}
SKIN = [("head", -4, -8, -4, 8, 8, 8), ("body", -4, 0, -2, 8, 12, 4), ("right_arm", -3, -2, -2, 4, 12, 4), ("left_arm", -1, -2, -2, 4, 12, 4),
        ("right_leg", -2, 0, -2, 4, 12, 4), ("left_leg", -2, 0, -2, 4, 12, 4)]

def rotm(rx, ry, rz):
    cx, sx, cy, sy, cz, sz = math.cos(rx), math.sin(rx), math.cos(ry), math.sin(ry), math.cos(rz), math.sin(rz)
    # 마크 ModelPart: rotationZYX(z, y, x) = Rz·Ry·Rx → 점에는 x, y, z 순으로
    def ap(p):
        x, y, z = p
        y, z = y * cx - z * sx, y * sx + z * cx
        x, z = x * cy + z * sy, -x * sy + z * cy
        x, y = x * cz - y * sz, x * sz + y * cz
        return x, y, z
    return ap

def render(s, cubes, uvs, tex, yaw, pose):
    quads = []
    def addbox(xf, x, y, z, w, h, d, inf, uv=None, col=None, mirror=False, front=None):
        x0, y0, z0, x1, y1, z1 = x - inf, y - inf, z - inf, x + w + inf, y + h + inf, z + d + inf
        P = lambda a, b, c_: xf((a, b, c_))
        fs = {"north": ([(x0, y0, z0), (x1, y0, z0), (x1, y1, z0), (x0, y1, z0)]), "south": ([(x1, y0, z1), (x0, y0, z1), (x0, y1, z1), (x1, y1, z1)]),
              "west": ([(x1, y0, z0), (x1, y0, z1), (x1, y1, z1), (x1, y1, z0)]), "east": ([(x0, y0, z1), (x0, y0, z0), (x0, y1, z0), (x0, y1, z1)]),
              "up": ([(x0, y0, z1), (x1, y0, z1), (x1, y0, z0), (x0, y0, z0)]), "down": ([(x0, y1, z0), (x1, y1, z0), (x1, y1, z1), (x0, y1, z1)])}
        for face, pts in fs.items():
            pp = [P(*q) for q in pts]
            if uv is None:
                quads.append((pp, None, col)); continue
            u, v, fw, fh = uv[face]
            quads.append((pp, (u, v, fw, fh, False), None))
    sk = C("6a5040")
    for (part, x, y, z, w, h, d) in SKIN:
        o = PARTS[part]; r = pose.get(part, (0, 0, 0))
        R = rotm(*r)
        xf = lambda p, o=o, R=R: tuple(a + b for a, b in zip(R(p), o))
        if os.environ.get('SKIN', '1') == '1': addbox(xf, x, y, z, w, h, d, 0, col=(150, 122, 104, 255))   # 맨몸 (마네킹)
    parent = {"helm": "head", "chest": "body", "belt": "body", "rarm": "right_arm", "larm": "left_arm",
              "rgreave": "right_leg", "lgreave": "left_leg", "rboot": "right_leg", "lboot": "left_leg"}
    for c, (u, v) in zip(cubes, uvs):
        part = parent[c.group]; o = PARTS[part]; R = rotm(*pose.get(part, (0, 0, 0)))
        if c.pivot is None:
            xf = lambda p, o=o, R=R: tuple(a + b for a, b in zip(R(p), o))
        else:
            Rc = rotm(*c.rot); pv = c.pivot
            xf = lambda p, o=o, R=R, Rc=Rc, pv=pv: tuple(a + b for a, b in zip(R(tuple(a2 + b2 for a2, b2 in zip(Rc(p), pv))), o))
        w, h, d = uv_size(c)
        addbox(xf, c.x, c.y, c.z, c.w, c.h, c.d, c.inf, uv=faces_uv(u, v, w, h, d), mirror=getattr(c, "mirror", False))
    # 투영 (yaw 회전, 정사영) + 텍스처 샘플: 면을 잘게 나눠 그림
    Sc = int(os.environ.get("SC", 9)); Wd, Ht = 46 * Sc, 56 * Sc
    img = Image.new("RGBA", (Wd, Ht), (205, 200, 196, 255)); dr = ImageDraw.Draw(img)
    cy_, sy_ = math.cos(yaw), math.sin(yaw); pit = 0.18
    def view(p):
        x, y, z = p
        x, z = x * cy_ - z * sy_, x * sy_ + z * cy_
        y, z = y * math.cos(pit) - z * math.sin(pit), y * math.sin(pit) + z * math.cos(pit)
        return x, y, z
    polys = []; polys3 = []
    for pp, uvi, col in quads:
        vv = [view(q) for q in pp]
        # 뒷면 빼기 (화면 기준 감김)
        ax, ay = vv[1][0] - vv[0][0], vv[1][1] - vv[0][1]; bx, by = vv[3][0] - vv[0][0], vv[3][1] - vv[0][1]
        if ax * by - ay * bx < 0: continue   # (2026-12-22 고침: 예전엔 거꾸로여서 안쪽 면이 보였다)
        if uvi is None:
            polys3.append((0, [(Wd / 2 + q[0] * Sc, 22 * Sc + q[1] * Sc, q[2]) for q in vv], col)); continue
        u, v, fw, fh, mir = uvi
        for j in range(fh):
            for i in range(fw):
                c_ = tex.getpixel((u + i, v + j))
                if c_[3] == 0: continue
                ii = (fw - 1 - i) if mir else i
                def lerp(a, b, t): return tuple(a[k] + (b[k] - a[k]) * t for k in range(3))
                def at(fx, fy):
                    top = lerp(vv[0], vv[1], fx); bot = lerp(vv[3], vv[2], fx); return lerp(top, bot, fy)
                pts = [at(ii / fw, j / fh), at((ii + 1) / fw, j / fh), at((ii + 1) / fw, (j + 1) / fh), at(ii / fw, (j + 1) / fh)]
                polys3.append((0, [(Wd / 2 + q[0] * Sc, 22 * Sc + q[1] * Sc, q[2]) for q in pts], c_))
    import numpy as np
    zb = np.full((Ht, Wd), 1e9); cb = np.zeros((Ht, Wd, 4), dtype=np.uint8); cb[:, :] = (205, 200, 196, 255)
    for _, poly, col in polys:
        # poly: 화면 좌표 4점 (깊이는 따로) → 삼각형 둘
        pass
    for zq, pts3, col in polys3:
        for tri in ((0, 1, 2), (0, 2, 3)):
            (x0, y0, z0), (x1, y1, z1), (x2, y2, z2) = (pts3[tri[0]], pts3[tri[1]], pts3[tri[2]])
            minx, maxx = int(max(0, math.floor(min(x0, x1, x2)))), int(min(Wd - 1, math.ceil(max(x0, x1, x2))))
            miny, maxy = int(max(0, math.floor(min(y0, y1, y2)))), int(min(Ht - 1, math.ceil(max(y0, y1, y2))))
            den = (y1 - y2) * (x0 - x2) + (x2 - x1) * (y0 - y2)
            if abs(den) < 1e-9 or maxx < minx or maxy < miny: continue
            xs, ys = np.meshgrid(np.arange(minx, maxx + 1) + 0.5, np.arange(miny, maxy + 1) + 0.5)
            a = ((y1 - y2) * (xs - x2) + (x2 - x1) * (ys - y2)) / den
            b = ((y2 - y0) * (xs - x2) + (x0 - x2) * (ys - y2)) / den
            c_ = 1 - a - b
            m = (a >= -1e-6) & (b >= -1e-6) & (c_ >= -1e-6)
            z = a * z0 + b * z1 + c_ * z2
            sub = zb[miny:maxy + 1, minx:maxx + 1]
            upd = m & (z < sub)
            sub[upd] = z[upd]
            cb[miny:maxy + 1, minx:maxx + 1][upd] = col
    img = Image.fromarray(cb, "RGBA")
    return img

def preview(path, sets):
    tiles = []
    walk = {"right_arm": (-0.6, 0, 0.1), "left_arm": (0.6, 0, -0.1), "right_leg": (0.6, 0, 0), "left_leg": (-0.6, 0, 0), "head": (0, 0.2, 0)}
    for s in sets:
        cubes, uvs, tex = sets[s]
        row = [render(s, cubes, uvs, tex, a, p) for a, p in ((0.5, {}), (math.pi - 0.6, {}), (-0.9, walk))]
        t = Image.new("RGBA", (sum(r.width for r in row), row[0].height))
        x = 0
        for r in row: t.paste(r, (x, 0)); x += r.width
        tiles.append(t)
    out = Image.new("RGBA", (tiles[0].width, sum(t.height for t in tiles)))
    y = 0
    for t in tiles: out.paste(t, (0, y)); y += t.height
    out.save(path)

if __name__ == "__main__":
    sets = {}
    only = [a for a in sys.argv[1:] if a in DESIGNS] if '--write' not in sys.argv else []
    for s in only or DESIGNS:
        cubes = cubes_of(s); uvs = pack(cubes); tex = texture(s, cubes, uvs)
        sets[s] = (cubes, uvs, tex)
    if "--write" in sys.argv:
        os.makedirs(os.path.join(A, "textures/entity/beast_armor"), exist_ok=True)
        for s, (cubes, uvs, tex) in sets.items(): tex.save(os.path.join(A, "textures/entity/beast_armor", f"{s}.png"))
        java({s: (v[0], v[1]) for s, v in sets.items()})
    out = [a for a in sys.argv[1:] if a.endswith(".png")]
    if out: preview(out[0], {k: v for k, v in sets.items() if k in sys.argv} or sets)   # 세트 이름을 주면 그것만
