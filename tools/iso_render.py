# 블록 덩어리(.blocks, DevSection.dumpBlocks)를 마크 텍스처로 비스듬히 내려다본 입체 그림으로 그린다.
# 쓰임: python3 tools/iso_render.py <blocks 파일> <blocktex.zip 푼 폴더> <출력 png> [--cut X] [--scale N]
#   --cut X : 그 x 보다 동쪽(+x) 블록을 잘라 내 안쪽 단면을 보여 준다 (동굴 절단도).
# 보는 방향: 남동쪽 위에서 (위·동·남 면이 보임). 위 면은 밝게, 남 면은 조금, 동 면은 더 어둡게.
import os, sys, glob
from PIL import Image, ImageEnhance

S = 8                                     # 블록 한 칸의 반폭 (그림 픽셀)
GRASS = (124, 189, 92)
FOLIAGE = (92, 160, 64)
WATER = (63, 118, 228)
PLANTS = ("short_grass", "tall_grass", "fern", "large_fern", "dead_bush", "dandelion", "poppy", "azure_bluet", "oxeye_daisy", "cornflower",
          "blue_orchid", "allium", "red_tulip", "orange_tulip", "white_tulip", "pink_tulip", "lily_of_the_valley", "sweet_berry_bush", "sugar_cane",
          "brown_mushroom", "red_mushroom", "short_dry_grass", "tall_dry_grass", "bush", "firefly_bush", "leaf_litter", "wildflowers", "pink_petals", "cactus_flower",
          "seagrass", "tall_seagrass", "kelp", "kelp_plant", "vine", "glow_lichen", "moss_carpet", "lily_pad", "torch", "wall_torch", "sunflower", "rose_bush", "peony", "lilac")
THIN = ("iron_chain", "chain", "lantern", "soul_lantern", "iron_bars")
NOT_SOLID = ("air", "cave_air", "void_air", "water", "lava", "snow", "light") + PLANTS + THIN


def load_blocks(fn):
    with open(fn) as f:
        head = f.readline().split()
        x0, y0, z0, sx, sy, sz = map(int, head)
        pal = []
        line = f.readline()
        while line.startswith("P "):
            pal.append(line[2:].strip())
            line = f.readline()
        data = list(map(int, f.read().split()))
    return (x0, y0, z0), (sx, sy, sz), pal, data


class Tex:
    def __init__(self, root, mod_root):
        self.dirs = [os.path.join(root, "assets/minecraft/textures/block"), mod_root]
        self.cache = {}

    def find(self, *names):
        for n in names:
            for d in self.dirs:
                p = os.path.join(d, n + ".png")
                if os.path.exists(p):
                    im = Image.open(p).convert("RGBA")
                    return im.crop((0, 0, im.width, im.width)) if im.height > im.width else im
        return None

    def faces(self, bid):
        """블록 id -> (위, 옆) 텍스처."""
        if bid in self.cache: return self.cache[bid]
        name = bid.split(":")[1].split("|")[0]
        top = side = None
        if name == "grass_block":
            top = tint(self.find("grass_block_top"), GRASS)
            side = self.find("grass_block_side")
            ov = self.find("grass_block_side_overlay")
            if side is not None and ov is not None: side = Image.alpha_composite(side, tint(ov, GRASS))
        elif name.endswith("_leaves"):
            t = self.find(name)
            top = side = tint(t, FOLIAGE) if name not in ("cherry_leaves", "azalea_leaves", "flowering_azalea_leaves") and t is not None else t
        elif name in ("water", "bubble_column"):
            top = side = tint(self.find("water_still"), WATER, 0.8)
        elif name == "lava":
            top = side = self.find("lava_still")
        elif name in ("vine", "short_grass", "tall_grass", "fern", "large_fern", "moss_carpet", "lily_pad", "seagrass", "tall_seagrass"):
            t = self.find(name, name + "_top", "short_grass")
            top = side = tint(t, GRASS) if t is not None else None
        elif name == "snow":
            top = side = self.find("snow")
        else:
            base = name.replace("_stairs", "").replace("_slab", "").replace("_wall", "").replace("waxed_", "")
            cands = [base, base + "s", base + "_planks", base.replace("_brick", "_bricks"), base.replace("_tile", "_tiles")]
            top = self.find(*([c + "_top" for c in cands] + cands))
            side = self.find(*([c + "_side" for c in cands] + cands))
            if name.endswith("_log") or name.endswith("_wood") or name.endswith("_stem"):
                top = self.find(name + "_top", name.replace("_wood", "_log") + "_top") or side
                side = self.find(name, name.replace("_wood", "_log"))
        if top is None and side is None:
            top = side = Image.new("RGBA", (16, 16), (150, 150, 150, 255))
        top = top or side
        side = side or top
        self.cache[bid] = (top.resize((16, 16), Image.NEAREST), side.resize((16, 16), Image.NEAREST))
        return self.cache[bid]


def tint(im, rgb, k=1.0):
    """회색 텍스처(풀·잎·물)에 바이옴 색을 입힌다."""
    if im is None: return None
    px = im.load()
    out = Image.new("RGBA", im.size)
    po = out.load()
    for x in range(im.width):
        for y in range(im.height):
            r, g, b, a = px[x, y]
            l = (r + g + b) / 3 / 255
            po[x, y] = (int(rgb[0] * l), int(rgb[1] * l), int(rgb[2] * l), int(a * k) if k < 1 else a)
    return out


def face_sprite(tex, A, B, shade):
    """텍스처를 (u 방향 A, v 방향 B) 평행사변형으로 비튼 그림과 그 왼쪽 위 오프셋."""
    xs = [0, A[0], B[0], A[0] + B[0]]
    ys = [0, A[1], B[1], A[1] + B[1]]
    mnx, mny = min(xs), min(ys)
    w, h = int(round(max(xs) - mnx)) + 1, int(round(max(ys) - mny)) + 1
    det = A[0] * B[1] - A[1] * B[0]
    ia, ib, ic, id_ = B[1] / det, -B[0] / det, -A[1] / det, A[0] / det
    # 출력 (X, Y) -> u = ia*(X+mnx) + ib*(Y+mny), v = ic*(X+mnx) + id*(Y+mny);  입력 = 16*(u, v)
    data = (16 * ia, 16 * ib, 16 * (ia * mnx + ib * mny), 16 * ic, 16 * id_, 16 * (ic * mnx + id_ * mny))
    im = tex.transform((w, h), Image.AFFINE, data, resample=Image.NEAREST)
    if shade != 1.0:
        a = im.split()[3]
        im = ImageEnhance.Brightness(im.convert("RGB")).enhance(shade).convert("RGBA")
        im.putalpha(a)
    return im, (mnx, mny)


def render(fn, texroot, modroot, out, cut=None, flip=False, flipz=False, cutz=None):
    (x0, y0, z0), (sx, sy, sz), pal, data = load_blocks(fn)
    if flip:   # 동서를 뒤집어 반대쪽 절반을 보여 준다 (자르는 x 도 뒤집힌 좌표로)
        data = [data[(y * sz + z) * sx + (sx - 1 - x)] for y in range(sy) for z in range(sz) for x in range(sx)]
        if cut is not None: cut = x0 + (sx - 1 - (cut - x0))
    if flipz:  # 남북을 뒤집어 남쪽 벽을 안에서 보게 한다
        data = [data[(y * sz + (sz - 1 - z)) * sx + x] for y in range(sy) for z in range(sz) for x in range(sx)]
        if cutz is not None: cutz = z0 + (sz - 1 - (cutz - z0))
    T = Tex(texroot, modroot)
    names = [p.split(":")[1].split("|")[0] for p in pal]
    solid = [n not in NOT_SOLID for n in names]

    def at(x, y, z):
        if 0 <= x < sx and 0 <= y < sy and 0 <= z < sz:
            if cut is not None and x0 + x > cut: return None
            if cutz is not None and z0 + z > cutz: return None
            return data[(y * sz + z) * sx + x]
        return None

    sprites = {}

    def spr(i, kind):
        key = (i, kind)
        if key not in sprites:
            top, side = T.faces(pal[i])
            if kind == "top": sprites[key] = face_sprite(top, (S, S / 2), (-S, S / 2), 1.0)
            elif kind == "east": sprites[key] = face_sprite(side, (-S, S / 2), (0, S), 0.62)       # u: +z 쪽, v: 아래
            elif kind == "south": sprites[key] = face_sprite(side, (S, S / 2), (0, S), 0.8)        # u: +x 쪽, v: 아래
            else:   # 풀·꽃 같은 십자 모양: 서 있는 납작한 그림
                im = side.resize((2 * S, 2 * S), Image.NEAREST)
                sprites[key] = (im, (-S, -S / 2))
        return sprites[key]

    def scr(x, y, z):
        return ((x - z) * S, (x + z) * S / 2 - y * S)

    pts = [scr(x, y, z) for x in (0, sx) for y in (0, sy) for z in (0, sz)]
    mnx, mny = min(p[0] for p in pts), min(p[1] for p in pts)
    W, H = int(max(p[0] for p in pts) - mnx) + 4, int(max(p[1] for p in pts) - mny) + 4
    img = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    order = sorted(((x, y, z) for x in range(sx) for y in range(sy) for z in range(sz)), key=lambda p: (p[0] + p[1] + p[2], p[1]))
    for (x, y, z) in order:
        i = at(x, y, z)
        if i is None: continue
        n = names[i]
        if n in ("air", "cave_air", "void_air", "light"): continue
        def open_(dx, dy, dz):
            j = at(x + dx, y + dy, z + dz)
            if j is None: return True
            if names[j] == n and n in ("water", "lava"): return False
            return not solid[j]
        if n in PLANTS or n in THIN:
            im, (ox, oy) = spr(i, "plant")
            X, Y = scr(x + 0.5, y + 1, z + 0.5)
            img.alpha_composite(im, (int(X + ox - mnx), int(Y + oy - mny + S / 2)))
            continue
        hgt = 1
        if n == "snow": hgt = 0.15
        if n in ("water", "lava") and not (at(x, y + 1, z) is not None and names[at(x, y + 1, z)] == n): hgt = 0.88
        if open_(0, 1, 0) or hgt < 1:
            im, (ox, oy) = spr(i, "top")
            X, Y = scr(x, y + hgt, z)
            img.alpha_composite(im, (int(X + ox - mnx), int(Y + oy - mny)))
        if hgt < 0.5: continue
        if open_(1, 0, 0):
            im, (ox, oy) = spr(i, "east")
            X, Y = scr(x + 1, y + 1, z)
            img.alpha_composite(im, (int(X + ox - mnx), int(Y + oy - mny)))
        if open_(0, 0, 1):
            im, (ox, oy) = spr(i, "south")
            X, Y = scr(x, y + 1, z + 1)
            img.alpha_composite(im, (int(X + ox - mnx), int(Y + oy - mny)))
    bg = Image.new("RGBA", img.size, (182, 212, 240, 255))
    bg.alpha_composite(img)
    bb = img.getbbox()
    bg = bg.crop(bb) if bb else bg
    bg.convert("RGB").save(out)
    return bg.size


if __name__ == "__main__":
    a = sys.argv[1:]
    cut = int(a[a.index("--cut") + 1]) if "--cut" in a else None
    flip = "--flip" in a
    flipz = "--flipz" in a
    cutz = int(a[a.index("--cutz") + 1]) if "--cutz" in a else None
    here = os.path.dirname(os.path.abspath(__file__))
    print(render(a[0], a[1], os.path.join(here, "..", "src/main/resources/assets/animalfolklore/textures/block"), a[2], cut, flip, flipz, cutz))
