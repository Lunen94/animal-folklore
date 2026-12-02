# 몹 텍스처에 반복해서 들어간 옅은 규칙 줄무늬(사선 격자·한 줄 건너 어두운 줄)를 지운다.
# 같은 면 안에서 주변과 색이 '조금만' 다른 점(세 채널 평균 차 <= LIM)을 3x3 중앙값으로 바꾼다.
# 눈·무늬처럼 색이 뚜렷이 다른 점, 투명한 점, 면 경계는 그대로 둔다.
# 실행: python3 tools/destripe.py [파일 ...]  (인자 없으면 textures/entity 아래 모든 png)
import glob, os, sys
from PIL import Image

DIAG = 110  # 사선 줄무늬로 볼 최대 차
LIM = 40   # 세 채널 평균 차 (이보다 뚜렷한 무늬·눈·입은 남김)
ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "assets", "animalfolklore", "textures", "entity")


def destripe(path):
    im = Image.open(path).convert("RGBA")
    w, h = im.size
    px = im.load()
    out = im.copy()
    op = out.load()
    changed = total = 0
    for y in range(h):
        for x in range(w):
            c = px[x, y]
            if c[3] < 200: continue
            total += 1
            nb = []
            for dy in (-1, 0, 1):
                for dx in (-1, 0, 1):
                    xx, yy = x + dx, y + dy
                    if 0 <= xx < w and 0 <= yy < h:
                        n = px[xx, yy]
                        if n[3] >= 200 and sum(abs(n[i] - c[i]) for i in range(3)) <= 3 * LIM:
                            nb.append(n)
            if len(nb) < 6: continue          # 면 경계·작은 무늬
            med = tuple(sorted(n[i] for n in nb)[len(nb) // 2] for i in range(3))
            if sum(abs(med[i] - c[i]) for i in range(3)) >= 18:
                op[x, y] = med + (c[3],)
                changed += 1
    # 2) 사선 한 줄 무늬: 대각선 이웃은 같은 색, 상하좌우는 서로 비슷하고 이 점과 다름 (차 <= DIAG) → 상하좌우 색으로
    px2 = out.load()
    snap = out.copy().load()
    def d(a, b):
        return sum(abs(a[i] - b[i]) for i in range(3)) / 3
    for y in range(1, h - 1):
        for x in range(1, w - 1):
            c = snap[x, y]
            if c[3] < 200: continue
            four = [snap[x + 1, y], snap[x - 1, y], snap[x, y + 1], snap[x, y - 1]]
            if any(n[3] < 200 for n in four): continue
            if max(d(a, b) for a in four for b in four) > 14: continue
            dc = d(c, four[0])
            if not (8 <= dc <= DIAG): continue
            line = any(d(snap[x + a, y + b], c) <= 14 or d(snap[x - a, y - b], c) <= 14 for a, b in ((1, 1), (1, -1)))
            if not line: continue
            px2[x, y] = tuple(sorted(n[i] for n in four)[2] for i in range(3)) + (c[3],)
            changed += 1
    if changed:
        out.save(path)
    return changed, total


if __name__ == "__main__":
    files = sys.argv[1:] or sorted(f for f in glob.glob(os.path.join(ROOT, "**", "*.png"), recursive=True) if os.sep + "equipment" + os.sep not in f)
    for f in files:
        c, t = destripe(f)
        if c: print(f"{os.path.relpath(f, ROOT)}\t{c}/{t}")
