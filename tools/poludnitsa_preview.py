import math, sys
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, "/home/claude/tools")
T = sys.argv[1]; out = sys.argv[2]
tex = None
FONT = ImageFont.truetype("/usr/share/fonts/opentype/noto/NotoSansCJK-Black.ttc", 20)
def rot(v, xr, yr, zr):
    x, y, z = v
    c, s = math.cos(xr), math.sin(xr); y, z = y*c - z*s, y*s + z*c
    c, s = math.cos(yr), math.sin(yr); x, z = x*c + z*s, -x*s + z*c
    c, s = math.cos(zr), math.sin(zr); x, y = x*c - y*s, x*s + y*c
    return (x, y, z)
def tf_of(parent, pivot, r=(0, 0, 0)):
    return lambda p: parent(tuple(a + b for a, b in zip(rot(p, *r), pivot)))
ident = lambda p: p
def box(q, tf, u, v, x0, y0, z0, w, h, d, mirror=False):
    x1, y1, z1 = x0 + w, y0 + h, z0 + d
    F = [((u + d, v + d), (w, h), (x1, y0, z0), (-1, 0, 0), (0, 1, 0)),
         ((u + 2*d + w, v + d), (w, h), (x0, y0, z1), (1, 0, 0), (0, 1, 0)),
         ((u, v + d), (d, h), (x1, y0, z1), (0, 0, -1), (0, 1, 0)),
         ((u + d + w, v + d), (d, h), (x0, y0, z0), (0, 0, 1), (0, 1, 0)),
         ((u + d, v), (w, d), (x1, y0, z1), (-1, 0, 0), (0, 0, -1)),
         ((u + d + w, v), (w, d), (x1, y1, z0), (-1, 0, 0), (0, 0, 1))]
    for (tu, tv), (cw, ch), o, ca, ra in F:
        cw, ch = int(cw), int(ch)
        for i in range(cw):
            for j in range(ch):
                col = tex.getpixel((tu + (cw - 1 - i if mirror else i), tv + j))
                if col[3] == 0: continue
                q.append(([tf(tuple(o[k] + (i + di) * ca[k] + (j + dj) * ra[k] for k in range(3)))
                           for di, dj in ((0, 0), (1, 0), (1, 1), (0, 1))], col))
def render(q, size, S, OY, yawd=-35):
    yaw, pitch = math.radians(yawd), math.radians(-12)
    def view(p):
        x, y, z = p
        x, z = x*math.cos(yaw) - z*math.sin(yaw), x*math.sin(yaw) + z*math.cos(yaw)
        y, z = y*math.cos(pitch) + z*math.sin(pitch), -y*math.sin(pitch) + z*math.cos(pitch)
        return x, y, z
    img = Image.new("RGBA", size, (28, 32, 30, 255)); d = ImageDraw.Draw(img)
    dr = []
    for pts, col in q:
        v = [view(p) for p in pts]
        dr.append((sum(p[2] for p in v) / 4, [(size[0] / 2 - p[0] * S, OY + p[1] * S) for p in v], col))
    for _, poly, col in sorted(dr, key=lambda x: -x[0]): d.polygon(poly, fill=col)
    return img


def pol(attack=0.0):
    q=[]; b=ident
    hd=tf_of(b,(0,0,0),(0.1,0,0.05))
    box(q,hd,0,0,-4,-8,-4,8,8,8); box(q,hd,0,16,-4.5,-8.5,-4.5,9,9,9); box(q,hd,32,0,-5,-9.5,-5,10,2,10)
    box(q,tf_of(hd,(0,-1,3.6),(0.1,0,0)),36,16,-4.5,0,0,9,16,1)
    box(q,b,0,34,-4,0,-2,8,12,4); box(q,tf_of(b,(0,11,0)),24,34,-5.5,0,-3.5,11,13,7)
    ra=tf_of(b,(-5.5,2,0),(-0.35-1.9*attack,-0.9+1.8*attack*0.5 if attack else 0,0.08))
    box(q,ra,60,16,-1.5,-2,-1.5,3,12,3)
    sk=tf_of(ra,(0,10,0)); box(q,sk,72,16,-0.5,-0.5,-9,1,1,10); box(q,sk,92,16,-0.5,-6,-15,1,6,6)
    box(q,tf_of(b,(5.5,2,0),(0,0,-0.08)),60,16,-1.5,-2,-1.5,3,12,3,mirror=True)
    return q
tex=Image.open(T+"/entity/poludnitsa.png").convert("RGBA")
panels=[("폴루드니차",render(pol(),(360,560),11,250,yawd=-30)),("정면",render(pol(),(360,560),11,250,yawd=0)),("옆",render(pol(),(360,560),11,250,yawd=-90)),("낫 휘두르기",render(pol(0.6),(360,560),11,250,yawd=-40))]
sheet=Image.new("RGBA",(360*4,600),(28,32,30,255)); dd=ImageDraw.Draw(sheet)
for i,(lab,p) in enumerate(panels):
    sheet.paste(p,(i*360,0)); dd.text((i*360+16,565),lab,fill=(230,220,190),font=FONT)
sheet.save(out)
