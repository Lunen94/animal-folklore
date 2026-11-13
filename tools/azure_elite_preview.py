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


import math
def raiju(wolf, state="idle"):
    q=[]; b=ident
    if not wolf:
        cr=1.5 if state=="charge" else 0
        box(q,tf_of(b,(0,17+cr,0)),0,0,-2,0,-5,4,4,10)
        hd=tf_of(b,(0,18+cr,-5),(0.2 if state=="charge" else 0,0,0))
        box(q,hd,28,0,-2,-2,-4,4,4,4); box(q,hd,44,0,-1,0,-6,2,2,2); box(q,hd,52,0,-1.8,-3.5,-2,1,2,1); box(q,hd,52,0,0.8,-3.5,-2,1,2,1,mirror=True)
        box(q,tf_of(b,(0,18+cr,4.5),(0.6+(0.6 if state=="charge" else 0),0,0)),0,14,-1.5,-1.5,0,3,3,8)
        for x,z in ((-1.2,-3.5),(1.2,-3.5),(-1.2,3.5),(1.2,3.5)): box(q,tf_of(b,(x,21,z)),56,0,-1,0,-1,2,3,2)
    else:
        box(q,tf_of(b,(0,9,1)),0,26,-3.5,0,-6,7,7,12); box(q,tf_of(b,(0,9,-4)),64,45,-4,-1,-2.5,8,8,5)
        hd=tf_of(b,(0,10,-7)); box(q,hd,38,26,-3,-3,-5,6,6,6); box(q,hd,62,26,-1.5,0,-9,3,3,4); box(q,hd,76,26,-3,-6,-2,2,3,1); box(q,hd,76,26,1,-6,-2,2,3,1,mirror=True)
        box(q,tf_of(b,(0,10,6.5),(0.9,0,0)),38,45,-1.5,-1.5,0,3,3,10)
        for x,z in ((-2.2,-3.5),(2.2,-3.5),(-2.2,5.5),(2.2,5.5)): box(q,tf_of(b,(x,16,z)),82,26,-1.5,0,-1.5,3,8,3)
    return q
def harpy(dive=False, flap=0.5):
    q=[]; b=ident
    hd=tf_of(b,(0,6,0)); box(q,hd,0,0,-3,-6,-3,6,6,6); box(q,hd,24,0,-3.5,-6.5,-3.5,7,7,7); box(q,tf_of(hd,(0,-1,3),(0.15,0,0)),52,0,-3.5,0,0,7,10,1)
    bd=tf_of(b,(0,6,0),(0.6 if dive else 0.15,0,0)); box(q,bd,0,14,-3,0,-1.5,6,8,3); box(q,bd,18,14,-3.5,7,-2,7,4,4)
    box(q,tf_of(bd,(0,10,1.5),(0.5,0,0)),24,25,-3,0,0,6,0,8)
    for side in (-1,1):
        m=side>0; zr=(0.2 if dive else flap*0.6)*(-side); yr=(0.9 if dive else 0)*(-side)
        w=tf_of(b,(3*side,7,0.5),(0,yr,zr))
        box(q,w,40,14,0 if m else -10,-1,-1,10,2,2,mirror=m); box(q,w,64,0,0 if m else -10,0.5,0,10,9,0,mirror=m)
        t=tf_of(w,(10*side,0,0),(0,0,(0 if dive else 0.3)*(-side)))
        box(q,t,40,18,0 if m else -8,-1,-1,8,2,2,mirror=m); box(q,t,84,0,0 if m else -9,0.5,0,9,11,0,mirror=m)
        lg=tf_of(b,(1.6*side,14,0),(-1.1 if dive else 0.25,0,0))
        box(q,lg,0,25,-1,0,-1,2,5,2,mirror=m); box(q,lg,8,25,-0.5,4.5,-0.5,1,5,1,mirror=m); box(q,lg,12,25,-1.5,9,-2,3,1,3,mirror=m)
    return q
panels=[]
tex=Image.open(T+"/entity/raiju.png").convert("RGBA")
panels.append(("라이주 (족제비)", render(raiju(False),(360,560),20,-120)))
panels.append(("번개 두르기", render(raiju(False,"charge"),(360,560),20,-120,yawd=-70)))
panels.append(("늑대로 진화", render(raiju(True),(360,560),13,40)))
tex=Image.open(T+"/entity/harpy.png").convert("RGBA")
panels.append(("하피", render(harpy(flap=0.6),(360,560),10,240,yawd=-25)))
panels.append(("날갯짓", render(harpy(flap=-0.6),(360,560),10,240,yawd=0)))
panels.append(("급강하", render(harpy(dive=True),(360,560),10,240,yawd=-70)))
sheet=Image.new("RGBA",(360*6,600),(28,32,30,255)); dd=ImageDraw.Draw(sheet)
for i,(lab,p) in enumerate(panels):
    sheet.paste(p,(i*360,0)); dd.text((i*360+16,565),lab,fill=(230,220,190),font=FONT)
sheet.save(out)
