"""용궁 템플릿 미리보기 (등각 투영). python3 yonggung_preview.py <out.png> [cut_y]  cut_y: 그 높이 위는 잘라 안을 보인다."""
import math, sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image, ImageDraw
import yonggung_gen as G

COL = {
 "polished_diorite": (196, 196, 198), "smooth_quartz": (236, 230, 222), "quartz_bricks": (232, 226, 218), "chiseled_quartz_block": (226, 220, 210),
 "quartz_pillar": (232, 226, 216), "calcite": (222, 224, 222), "prismarine_bricks": (98, 170, 150), "dark_prismarine": (52, 92, 76),
 "blue_concrete": (45, 47, 143), "gold_block": (246, 208, 62), "sea_lantern": (210, 236, 228), "pearlescent_froglight": (246, 226, 236),
 "stripped_mangrove_log": (150, 50, 44), "mangrove_planks": (118, 54, 48), "mangrove_trapdoor": (110, 46, 40), "mangrove_door": (110, 46, 40),
 "mangrove_fence": (118, 54, 48), "quartz": (236, 230, 222), "giwa_tile": (72, 76, 84), "giwa_tiles": (64, 68, 76), "warped_planks": (43, 104, 99), "warped": (43, 104, 99),
 "waxed_oxidized_cut_copper": (80, 160, 130), "waxed_oxidized_copper": (82, 162, 132), "glass": (190, 225, 235), "diorite_wall": (200, 200, 200),
 "pink_terracotta": (220, 140, 150), "white_terracotta": (226, 210, 200), "blue_carpet": (45, 47, 143), "yellow_carpet": (240, 190, 40),
 "blue_wool": (40, 50, 140), "green_wool": (70, 110, 30), "cyan_wool": (30, 130, 140), "lime_wool": (110, 180, 30), "white_wool": (240, 240, 240),
 "light_blue_wool": (60, 170, 220), "red_wool": (200, 40, 40), "red_terracotta": (150, 60, 50), "amethyst_block": (140, 100, 200),
 "amethyst_cluster": (180, 140, 230), "cherry_leaves": (240, 170, 200), "lantern": (250, 200, 100), "dark_oak_wall_sign": (70, 50, 30),
 "kelp": (60, 130, 40), "kelp_plant": (60, 130, 40), "seagrass": (60, 140, 60), "sea_pickle": (100, 150, 60), "lightning_rod": (200, 120, 90),
 "tube": (50, 90, 220), "brain": (220, 100, 170), "bubble": (170, 30, 170), "fire": (200, 40, 50), "horn": (230, 210, 60),
}
def col(name):
    n = name.split(":")[1]
    if n in COL: return COL[n]
    for k in ("tube", "brain", "bubble", "fire", "horn"):
        if n.startswith(k): return COL[k]
    for suf in ("_stairs", "_slab", "_wall"):
        if n.endswith(suf) and n[:-len(suf)] in COL: return COL[n[:-len(suf)]]
        if n.endswith(suf) and n[:-len(suf)] + "s" in COL: return COL[n[:-len(suf)] + "s"]
    return (255, 0, 255)

def render(p, out, cut=99, s=7, keep=None):
    W, H, L = G.W, G.H, G.L
    img = Image.new("RGB", ((W + L) * s + 40, (W + L) * s // 2 + H * s + 60), (12, 40, 80))
    d = ImageDraw.Draw(img)
    ox = L * s + 20; oy = H * s + 30
    items = [(k, v) for k, v in p.blocks.items() if v[0] != "minecraft:air" and k[1] <= cut and (keep is None or keep(*k))]
    items.sort(key=lambda kv: (kv[0][0] + kv[0][2], kv[0][1]))
    for (x, y, z), (name, props, _) in items:
        c = col(name)
        sx = ox + (x - z) * s; sy = oy + (x + z) * s // 2 - y * s
        half = dict(props).get("type") == "bottom" and name.endswith("_slab")
        top = [(sx, sy), (sx + s, sy + s // 2), (sx, sy + s), (sx - s, sy + s // 2)]
        h = s // 2 if half else s
        if half: top = [(a, b + s // 2) for a, b in top]
        left = [(sx - s, sy + s // 2 + (s // 2 if half else 0)), (sx, sy + s + (s // 2 if half else 0)), (sx, sy + s + s), (sx - s, sy + s // 2 + s)]
        right = [(sx, sy + s + (s // 2 if half else 0)), (sx + s, sy + s // 2 + (s // 2 if half else 0)), (sx + s, sy + s // 2 + s), (sx, sy + s + s)]
        d.polygon(left, fill=tuple(int(v * 0.72) for v in c))
        d.polygon(right, fill=tuple(int(v * 0.86) for v in c))
        d.polygon(top, fill=c)
    img.save(out)

if __name__ == "__main__":
    p = G.Palace(); p.build(); p.finish()
    if len(sys.argv) > 2 and sys.argv[2] == "hall":
        render(p, sys.argv[1], 19, 12, keep=lambda x, y, z: 25 <= x <= 52 and 8 <= z <= 35 and y >= 5)
    else:
        render(p, sys.argv[1], int(sys.argv[2]) if len(sys.argv) > 2 else 99)
