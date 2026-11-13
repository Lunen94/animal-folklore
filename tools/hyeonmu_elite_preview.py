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
def draugr(attack=0.0, left=False):
    q=[]; b=ident
    head=tf_of(b,(0,0,-0.5))
    box(q,head,0,0,-4,-8,-4,8,8,8); box(q,head,32,0,-4.5,-9,-4.5,9,3,9); box(q,head,68,0,-0.5,-6,-5,1,3,1); box(q,head,72,0,-3.5,-3,-4.6,7,6,2)
    bod=tf_of(b,(0,0,0),(0.08,0,0)); box(q,bod,0,16,-6,0,-3,12,12,6)
    box(q,tf_of(b,(0,10,0)),36,16,-6.5,0,-3.5,13,5,7)
    for sx,m in ((-8.5,False),(8.5,True)):
        xr=-0.25; 
        if attack and (m==left): xr=-2.8*attack
        arm=tf_of(b,(sx,2,0),(xr,0,0.12 if sx<0 else -0.12))
        box(q,arm,0,34,-2.5,-2,-2.5,5,14,5,mirror=m); box(q,arm,76,16,-3,-3,-3,6,4,6,mirror=m)
        axe=tf_of(arm,(0,11,0)); box(q,axe,40,34,-0.5,-0.5,-11,1,1,13); box(q,axe,68,34,-0.5,-6.5,-11.5,1,7,3)
    for sx,m in ((-3,False),(3,True)): box(q,tf_of(b,(sx,12,0)),20,34,-2.5,0,-2.5,5,12,5,mirror=m)
    return q
def ghost(pose):
    q=[]; b=ident
    head=tf_of(b,(0,0,0),(0.25 if pose!="cling" else 0.5,0,0.12))
    box(q,head,0,0,-4,-8,-4,8,8,8); box(q,head,0,16,-4.5,-8.5,-4.5,9,9,9); box(q,head,32,0,-4.5,-8,-4.7,9,12,0)
    box(q,tf_of(head,(0,0,3.6),(0.08,0,0)),36,16,-4.5,0,0,9,14,1)
    box(q,b,0,34,-4,0,-2,8,12,4); box(q,tf_of(b,(0,12,0)),24,34,-5,0,-3,10,12,6)
    xr={"idle":0.0,"chase":-1.35,"cling":-1.55}[pose]; yr=0.45 if pose=="cling" else 0
    for sx,m in ((-6,False),(6,True)):
        arm=tf_of(b,(sx,2,0),(xr,-yr if sx<0 else yr,0.06 if sx<0 else -0.06))
        box(q,arm,56,16,-2,-2,-2,4,12,4,mirror=m); box(q,arm,72,16,-1.5,10,-1.5,3,3,3,mirror=m)
    return q
panels=[]
tex=Image.open(T+"/entity/draugr.png").convert("RGBA")
panels.append(("드라우그", render(draugr(),(360,560),9,250)))
panels.append(("내려찍기", render(draugr(1.0,True),(360,560),9,250,yawd=-60)))
tex=Image.open(T+"/entity/draugr_enraged.png").convert("RGBA")
panels.append(("분노 (1.2배)", render(draugr(),(360,560),10.8,270,yawd=10)))
tex=Image.open(T+"/entity/water_ghost.png").convert("RGBA")
panels.append(("물귀신", render(ghost("idle"),(360,560),11,250,yawd=-20)))
panels.append(("쫓아올 때", render(ghost("chase"),(360,560),11,250,yawd=-50)))
panels.append(("정면", render(ghost("idle"),(360,560),11,250,yawd=0)))
sheet=Image.new("RGBA",(360*6,600),(28,32,30,255)); dd=ImageDraw.Draw(sheet)
for i,(lab,p) in enumerate(panels):
    sheet.paste(p,(i*360,0)); dd.text((i*360+16,565),lab,fill=(230,220,190),font=FONT)
sheet.save(out)
