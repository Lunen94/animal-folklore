"""와이번 다침·죽음, 청룡·기린 죽음 소리: 모드의 와이번 울음을 늘이고 낮추며 꺼지게 (엔더 드래곤 소리를 쓰지 않으려고. 사용자 지적 2026-12-24)."""
import subprocess, numpy as np
S = "src/main/resources/assets/animalfolklore/sounds/beast/"; SR = 44100
def load(n): return np.frombuffer(subprocess.run(["ffmpeg","-v","error","-i",S+n,"-f","f32le","-ac","1","-ar",str(SR),"-"],capture_output=True,check=True).stdout,np.float32)
def warp(x, r0, r1):   # 재생 빠르기를 r0 → r1 로 바꾸며
    n = int(len(x)/((r0+r1)/2)); p = np.cumsum(np.linspace(r0,r1,n)); p = p[p < len(x)-1]
    return np.interp(p, np.arange(len(x)), x)
def echo(x, ds, g):
    y = np.concatenate([x, np.zeros(int(SR*0.9))])
    for d, k in zip(ds, g): i = int(SR*d); y[i:i+len(x)] += k*x[:len(y)-i]
    return y
def save(x, n):
    f = int(SR*0.35); x = x.copy(); x[-f:] *= np.linspace(1,0,f)**2; x[:200] *= np.linspace(0,1,200); x = x/np.abs(x).max()*0.85
    subprocess.run(["ffmpeg","-v","error","-y","-f","f32le","-ar",str(SR),"-ac","1","-i","-","-c:a","libvorbis","-q:a","4",S+n],input=x.astype(np.float32).tobytes(),check=True)
a, b = load("wyvern_roar1.ogg"), load("wyvern_roar2.ogg")
save(warp(b[:int(SR*0.55)],1.35,1.0),"wyvern_hurt1.ogg"); save(warp(a[:int(SR*0.5)],1.3,1.05),"wyvern_hurt2.ogg")
d = warp(b,1.05,0.45); d *= np.linspace(1,0.35,len(d)); save(echo(d,[0.09,0.21],[0.3,0.18]),"wyvern_death.ogg")
g1, g2 = warp(a,0.8,0.55), warp(b,0.6,0.32); m = np.zeros(int(SR*1.3)+len(g2)); m[:len(g1)] += g1; m[int(SR*1.3):] += g2*np.linspace(0.9,0.25,len(g2))
save(echo(m,[0.13,0.29,0.47],[0.4,0.28,0.18]),"dragon_death.ogg")
