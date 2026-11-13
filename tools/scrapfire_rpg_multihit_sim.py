# Scrapfire 0.19 RPG(반경 10, 부위당 최대 80, 부위별 다중 히트)가 사방신 부위를 몇 개 맞히는지 몬테카를로로 추정한다.
# 부위 좌표·크기는 각 보스 tickParts/생성자에서 옮겨 왔다 (1.3배 적용). 폭발 지점 = 임의 부위 겉면, 노출도 1.
import math, random
S=1.3
def after(d,a,t):
    f=2+t/4; g=min(max(a-d/f,a*0.2),20); return d*(1-g/25)
def rpg(dist):
    if dist>=10: return 0.0
    s=1-dist/10; return 80*s*s
def box_dist(p,c,w,h):
    dx=max(abs(p[0]-c[0])-w/2,0); dy=max(abs(p[1]-c[1])-h/2,0); dz=max(abs(p[2]-c[2])-w/2,0)
    return math.sqrt(dx*dx+dy*dy+dz*dz)
def mk(U,drop,pts):  # pts: (name,mx,my,mz,w,h,mult)
    return [(n,(mx*U,(24-my)*U-drop,-mz*U),w*S,h*S,m) for n,mx,my,mz,w,h,m in pts]
def bird(t):
    U=6*S/16; D=1.5*S; P=[("head",0,9,-17,2,2,1.5),("neck",0,12,-11,1.6,1.6,1)]
    sp=.22; flap=math.sin(t*sp); lag=math.sin(t*sp-.8); inner=.15+flap*.55; outer=lag*.4
    for sx in (-1,1):
        jx=3+12*math.cos(inner); jy=13.5-12*math.sin(inner); ix=3+6*math.cos(inner); iy=13.5-6*math.sin(inner)
        ox=jx+6*math.cos(inner+outer); oy=jy-6*math.sin(inner+outer); tx=jx+16*math.cos(inner+outer); ty=jy-16*math.sin(inner+outer)
        P+= [("wing",sx*ix,iy,2,3.5,3,1),("wing",sx*ox,oy,4.5,3.5,3,1),("wing",sx*tx,ty,6,3.5,3,1),
             ("str",sx*3.5,15,12.5,2.2,2,1),("str",sx*6,14,21.5,2.2,2,1),("str",sx*8,11.5,30,2.2,2,1)]
    P.append(("tail",0,15,11,3,1.5,1))
    return mk(U,D,P)
SN=[(3,16,13),(7,14,10),(7.5,13,4),(5,11,-1),(0,9.5,-3),(-5,11,-4),(-7.5,13,-7),(-7,10,-11),(-5,6,-14),(-2,3.5,-18),(0,4.5,-22)]
def tortoise(t):
    U=10*S/16; P=[("head",0,16.5,-16.5,3.5,3.5,1.5),("neck",0,17,-10,3,3,1),("shell",0,11.5,0,6.5,3,1)]
    P+=[("snake",x,y,z,2,2,1) for x,y,z in SN]; P.append(("snakehead",0,9,-25.5,2.5,2.5,1.25))
    return mk(U,0,P)
def tiger(t):
    U=6*S/16; P=[("head",0,7,-16,3.5,3.5,1.5),("chest",0,15,-7,4.5,6.5,1),("hips",0,15,8,4.5,6.5,1),
       ("tail",0,11,14,2,2,1),("tail",0,15,19,2,2,1),("tail",0,12,24.5,2,2,1)]
    return mk(U,0,P)
def dragon(t):
    U=4.5*S/16; N=10; ph=t*.12; p=[]
    for i in range(N):
        k=min(1,i/2); p.append((8*k*math.sin(ph-i*.75),18+4*math.sin(ph*.8-i*.6),-54+i*12))
    P=[("head",p[0][0]+(p[0][0]-p[1][0])*.6,p[0][1]+(p[0][1]-p[1][1])*.6,p[0][2]-7,3.5,3.5,1.5)]
    for i in range(N-1): P.append(("seg",(p[i][0]+p[i+1][0])/2,(p[i][1]+p[i+1][1])/2,(p[i][2]+p[i+1][2])/2,2.8,2.8,1))
    P.append(("tail",p[-1][0],p[-1][1],p[-1][2]+6,2.5,2.5,1))
    return mk(U,0,P)
B={"주작":(bird,1400,16,8),"현무":(tortoise,1200,30,20),"백호":(tiger,1500,20,12),"청룡":(dragon,1500,18,10)}
random.seed(1)
print("보스 | 1발 평균(방어 후) | 1발 최대 | 부위 1개만(최대) | 평균 부위 수 | 처치 로켓 수 | 처치 시간(4초/발)")
for name,(fn,hp,a,t) in B.items():
    tot=[];cnt=[];single=after(80*1.0,a,t)
    for _ in range(4000):
        parts=fn(random.uniform(0,200))
        n,c,w,h,m=random.choice(parts)
        # 부위 겉면의 한 점 (로켓이 닿는 곳)
        face=random.choice([0,1,2]); p=[c[0]+random.uniform(-w/2,w/2),c[1]+random.uniform(-h/2,h/2),c[2]+random.uniform(-w/2,w/2)]
        half=[w/2,h/2,w/2]; p[face]=c[face]+random.choice([-1,1])*(half[face]+0.05)
        s=0;k=0
        for n2,c2,w2,h2,m2 in parts:
            d=rpg(box_dist(p,c2,w2,h2))
            if d>0: s+=after(d*m2,a,t); k+=1
        tot.append(s);cnt.append(k)
    avg=sum(tot)/len(tot)
    print(f"{name} | {avg:.0f} | {max(tot):.0f} | {single:.0f} | {sum(cnt)/len(cnt):.1f} | {math.ceil(hp/avg)} | 약 {math.ceil(hp/avg)*4}초 (예전 1히트 기준 {math.ceil(hp/single)*4}초)")
