# 장산범 "사람 같은 소리" 합성 (말은 없음): 흐느낌·아파하는 신음·겁먹은 훌쩍임·거친 숨.
# 성대 펄스(로젠버그) + 숨소리 → 모음 공명(포먼트) 필터 → 떨림·끊김 → 멀리서 들리는 느낌(고음 깎기·숲 메아리).
import numpy as np, subprocess, sys, os
from scipy.signal import butter, lfilter
SR = 44100
out = sys.argv[1]
os.makedirs(out, exist_ok=True)
rng = np.random.default_rng(77)

def lp(x, fc, order=2):
    b, a = butter(order, fc / (SR / 2), "low"); return lfilter(b, a, x)
def hp(x, fc, order=2):
    b, a = butter(order, fc / (SR / 2), "high"); return lfilter(b, a, x)

def glottal(f0, breath, shimmer=0.15):
    """f0(t) 배열을 따라 성대 펄스열 + 숨 잡음."""
    n = len(f0); src = np.zeros(n); i = 0.0
    while i < n:
        f = max(60.0, f0[int(i)])
        T = SR / f * (1 + rng.normal(0, 0.015))            # 지터
        L = int(T)
        if L < 4: L = 4
        k = np.arange(L); op = 0.6 * L; cl = 0.15 * L
        pulse = np.where(k < op, 0.5 * (1 - np.cos(np.pi * k / op)), np.where(k < op + cl, np.cos(np.pi / 2 * (k - op) / cl), 0.0))
        amp = 1 + rng.normal(0, shimmer)                    # 쉼머
        j = int(i); m = min(L, n - j)
        src[j:j + m] += amp * np.diff(np.concatenate([[0], pulse]))[:m]
        i += T
    noise = hp(lp(rng.standard_normal(n), 6000), 300)
    return src * (1 - breath) * 8 + noise * breath

def formants(x, F, BW=(90, 110, 160, 220)):
    """F: (n, 4) 시간에 따라 바뀌는 포먼트. 5ms 블록마다 공명기 계수를 바꾼다."""
    y = x.copy(); n = len(x); blk = int(0.005 * SR)
    out_ = np.zeros(n)
    sig = x
    for fi in range(4):
        res = np.zeros(n); zi = np.zeros(2)
        for s in range(0, n, blk):
            f = F[min(s, n - 1), fi]; bw = BW[fi]
            r = np.exp(-np.pi * bw / SR); th = 2 * np.pi * f / SR
            a = [1, -2 * r * np.cos(th), r * r]; b = [1 - r]
            seg, zi = lfilter(b, a, sig[s:s + blk], zi=zi)
            res[s:s + blk] = seg
        out_ += res * (1.0, 0.7, 0.35, 0.2)[fi]
    return out_

def vowel_track(n, seq):
    """seq: [(시점 0~1, F1, F2, F3, F4)] 를 이어 붙인 포먼트 궤적."""
    t = np.linspace(0, 1, n); F = np.zeros((n, 4))
    pts = np.array([s[0] for s in seq])
    for k in range(4):
        F[:, k] = np.interp(t, pts, [s[k + 1] for s in seq])
    return F

U = (0.0, 380, 900, 2600, 3500)   # 우
A = (0.0, 800, 1300, 2700, 3600)  # 아
EU = (0.0, 420, 1500, 2700, 3600) # 으
H = (0.0, 600, 1500, 2600, 3600)  # 흐 (숨)
def at(v, t): return (t,) + v[1:]

def voice(dur, f0_pts, vowels, breath=0.45, tremble=0.04, env_pts=None, seed=0):
    n = int(dur * SR); t = np.arange(n) / SR; u = t / dur
    f0 = np.interp(u, [p[0] for p in f0_pts], [p[1] for p in f0_pts])
    trem = lp(rng.standard_normal(n), 9); trem /= np.abs(trem).max() + 1e-9
    f0 = f0 * (1 + tremble * trem + 0.03 * np.sin(2 * np.pi * 6.5 * t))   # 떨리는 목소리
    sig = formants(glottal(f0, breath), vowel_track(n, vowels))
    if env_pts:
        sig *= np.interp(u, [p[0] for p in env_pts], [p[1] for p in env_pts])
    return sig / (np.abs(sig).max() + 1e-9)

def gasp(dur, strength=1.0):
    """들이쉬는 훌쩍임 ('흡'): 위로 올라가는 숨 잡음."""
    n = int(dur * SR); u = np.linspace(0, 1, n)
    x = hp(lp(rng.standard_normal(n), 5000), 700)
    F = vowel_track(n, [at(H, 0), at(EU, 1)])
    y = formants(x, F, (200, 250, 300, 350)) * np.sin(np.pi * u) ** 0.7
    return strength * y / (np.abs(y).max() + 1e-9)

def silence(d): return np.zeros(int(d * SR))

def finish(sig, far=True):
    sig = hp(sig, 120)
    if far:  # 숲 너머에서 들리는 느낌
        sig = lp(sig, 3800)
        o = np.zeros(len(sig) + int(0.6 * SR)); o[:len(sig)] += sig
        for d, g in ((0.09, 0.22), (0.21, 0.13), (0.37, 0.07)):
            k = int(d * SR); o[k:k + len(sig)] += g * lp(sig, 2000)
        sig = o
    a = np.abs(sig).max() + 1e-9
    return (sig / a * 0.85).astype(np.float32)

def save(name, sig):
    raw = f"/tmp/jsnd/{name}.f32"; sig.tofile(raw)
    subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-f", "f32le", "-ar", str(SR), "-ac", "1", "-i", raw,
                    "-c:a", "libvorbis", "-q:a", "5", f"{out}/{name}.ogg"], check=True)
    np.save(f"/tmp/jsnd/{name}.npy", sig)

def cat(*parts): return np.concatenate(parts)

# 흐느낌: 흡-흡-흡 하고 끊어 들이쉰 뒤 "흐으으윽—" 떨리며 우는 소리
def sob(seed, base):
    g = cat(gasp(0.16, 0.6), silence(0.06), gasp(0.14, 0.7), silence(0.05), gasp(0.2, 0.8), silence(0.08))
    cry = voice(1.3, [(0, base * 1.25), (0.15, base * 1.4), (0.6, base * 1.15), (1, base * 0.8)],
                [at(H, 0), at(EU, 0.15), at(U, 0.7), at(EU, 1)], breath=0.55, tremble=0.07,
                env_pts=[(0, 0), (0.08, 1), (0.5, 0.8), (0.75, 0.5), (0.8, 0.15), (0.84, 0.6), (1, 0)])
    return cat(g * 0.7, cry)

save("sob1", finish(cat(sob(1, 300), silence(0.25), gasp(0.18, 0.5))))
save("sob2", finish(cat(gasp(0.2, 0.6), silence(0.1), sob(2, 330))))
save("sob3", finish(cat(sob(3, 280), silence(0.2), sob(4, 300)[: int(1.0 * SR)])))
# 아파하는 신음: "으으으…" 낮게 끌다가 숨이 끊긴다
for i, base in enumerate((230, 250), 1):
    m = voice(1.8, [(0, base), (0.3, base * 1.12), (0.8, base * 0.95), (1, base * 0.75)],
              [at(EU, 0), at(EU, 0.6), at(U, 1)], breath=0.5, tremble=0.05,
              env_pts=[(0, 0), (0.12, 1), (0.6, 0.9), (0.85, 0.4), (1, 0)])
    save(f"moan{i}", finish(cat(gasp(0.25, 0.5), silence(0.05), m)))
# 겁먹은 훌쩍임: 짧고 높게 "흐…응…"
for i, base in enumerate((380, 420), 1):
    w1 = voice(0.35, [(0, base), (0.4, base * 1.15), (1, base * 0.9)], [at(H, 0), at(EU, 0.3), at(EU, 1)], breath=0.6,
               env_pts=[(0, 0), (0.2, 1), (0.7, 0.7), (1, 0)])
    w2 = voice(0.5, [(0, base * 1.1), (0.5, base * 1.2), (1, base * 0.85)], [at(EU, 0), at(U, 1)], breath=0.6,
               env_pts=[(0, 0), (0.2, 1), (0.8, 0.4), (1, 0)])
    save(f"whimper{i}", finish(cat(w1, silence(0.18), gasp(0.15, 0.6), silence(0.05), w2)))
# 거친 숨: 겁에 질려 헐떡인다 (들숨·날숨 불규칙)
parts = []
for k in range(6):
    parts += [gasp(0.22 + rng.uniform(-0.05, 0.08), 0.8), silence(rng.uniform(0.02, 0.08))]
    ex = hp(lp(rng.standard_normal(int(0.3 * SR)), 3000), 250) * np.hanning(int(0.3 * SR)) * 0.5
    parts += [ex, silence(rng.uniform(0.05, 0.15))]
save("breath1", finish(cat(*parts)))
print("ok")
