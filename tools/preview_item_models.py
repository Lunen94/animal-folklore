# 아이템 모델 JSON 을 그대로 읽어 그려 보는 검사용 (텍스처·UV·회전 확인). 실행: python3 tools/preview_item_models.py out.png 이름…
import json, math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import numpy as np
from PIL import Image
A = os.path.join(os.path.dirname(os.path.abspath(__file__)), "../src/main/resources/assets/animalfolklore")
def draw(name, yaw=0.5, pit=0.25, S=9, W=420, bg=(205, 200, 196)):
    m = json.load(open(f"{A}/models/item/{name}.json")); tx = {}
    for k, v in m["textures"].items(): tx["#" + k] = np.array(Image.open(f"{A}/textures/{v.split(':')[1]}.png").convert("RGBA"))
    zb = np.full((W, W), 1e9); cb = np.zeros((W, W, 3), np.uint8); cb[:] = bg
    for e in m["elements"]:
        (x0, y0, z0), (x1, y1, z1) = e["from"], e["to"]; r = e.get("rotation")
        def pt(x, y, z):
            if r:
                a = math.radians(r["angle"]); o = r["origin"]; dx, dy = x - o[0], y - o[1]; x, y = o[0] + dx * math.cos(a) - dy * math.sin(a), o[1] + dx * math.sin(a) + dy * math.cos(a)
            c = (8, 8, 8) if "_3d" in name else (0, 0, 0); x, y, z = x - c[0], y - c[1], z - c[2]
            x, z = x * math.cos(yaw) + z * math.sin(yaw) * -1, x * math.sin(yaw) + z * math.cos(yaw); y, z = y * math.cos(pit) - z * math.sin(pit), y * math.sin(pit) + z * math.cos(pit)
            return W / 2 + x * S, W / 2 - y * S, -z
        F = {"south": ((x0, y1, z1), (x1, y1, z1), (x1, y0, z1), (x0, y0, z1), 1), "north": ((x1, y1, z0), (x0, y1, z0), (x0, y0, z0), (x1, y0, z0), .8), "east": ((x1, y1, z1), (x1, y1, z0), (x1, y0, z0), (x1, y0, z1), .75), "west": ((x0, y1, z0), (x0, y1, z1), (x0, y0, z1), (x0, y0, z0), .75), "up": ((x0, y1, z0), (x1, y1, z0), (x1, y1, z1), (x0, y1, z1), 1.1), "down": ((x0, y0, z1), (x1, y0, z1), (x1, y0, z0), (x0, y0, z0), .6)}
        for n, f in e["faces"].items():
            a, b, c, d, k = F[n]; T = tx[f["texture"]]; h, w = T.shape[:2]; u0, v0, u1, v1 = (q / 16 for q in f["uv"])
            pa, pb, pd = np.array(pt(*a)), np.array(pt(*b)), np.array(pt(*d)); eb, ed = pb - pa, pd - pa; det = eb[0] * ed[1] - eb[1] * ed[0]
            if det <= 1e-6: continue
            q = [pa, pb, pd, pb + ed]; ix0, ix1 = max(0, int(min(p[0] for p in q))), min(W - 1, int(max(p[0] for p in q)) + 1); iy0, iy1 = max(0, int(min(p[1] for p in q))), min(W - 1, int(max(p[1] for p in q)) + 1)
            if ix1 <= ix0 or iy1 <= iy0: continue
            X, Y = np.meshgrid(np.arange(ix0, ix1) + .5, np.arange(iy0, iy1) + .5); dx, dy = X - pa[0], Y - pa[1]; s = (dx * ed[1] - dy * ed[0]) / det; t = (eb[0] * dy - eb[1] * dx) / det
            M = (s >= 0) & (s <= 1) & (t >= 0) & (t <= 1); Z = pa[2] + s * eb[2] + t * ed[2]
            U = np.clip(((u0 + (u1 - u0) * np.clip(s, 0, .9999)) * w).astype(int), 0, w - 1); V = np.clip(((v0 + (v1 - v0) * np.clip(t, 0, .9999)) * h).astype(int), 0, h - 1); col = T[V, U]
            z = zb[iy0:iy1, ix0:ix1]; up = M & (Z < z) & (col[..., 3] > 100); z[up] = Z[up]; cb[iy0:iy1, ix0:ix1][up] = np.clip(col[up][:, :3] * k, 0, 255)
    return Image.fromarray(cb)
if __name__ == "__main__":
    n = sys.argv[2:]; t = [draw(x, y) for x in n for y in (0.5, 2.7)]; c = 6; o = Image.new("RGB", (c * 420, (len(t) + c - 1) // c * 420))
    for q, i in enumerate(t): o.paste(i, (q % c * 420, q // c * 420))
    o.save(sys.argv[1])
