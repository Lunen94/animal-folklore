# 백호 울음 합성: 낮고 거친 호랑이 포효·으르렁·으앙(피격)·죽음. 모노 44.1kHz → ogg(vorbis).
import numpy as np, subprocess, sys, os
from scipy.signal import butter, lfilter, sosfilt
SR = 44100
out = sys.argv[1]
os.makedirs(out, exist_ok=True)

def lp(x, fc, order=2):
    b, a = butter(order, fc / (SR / 2), "low"); return lfilter(b, a, x)
def hp(x, fc, order=2):
    b, a = butter(order, fc / (SR / 2), "high"); return lfilter(b, a, x)
def bp(x, lo, hi, order=2):
    sos = butter(order, [lo / (SR / 2), hi / (SR / 2)], "band", output="sos"); return sosfilt(sos, x)

def roar(dur, f_lo, f_hi, f_end, rough=0.6, breath=0.35, attack=0.15, seed=0, echo=True, vowel=(550, 1150, 2500)):
    rng = np.random.default_rng(seed)
    n = int(dur * SR); t = np.arange(n) / SR; u = t / dur
    # 높이: 낮게 시작해 치솟았다가 길게 끌며 가라앉는다 ("으-아아앙-")
    f = np.where(u < 0.15, f_lo + (f_hi - f_lo) * (u / 0.15) ** 0.7,
                 f_hi * (f_end / f_hi) ** (np.clip(u - 0.15, 0, None) / 0.85) ** 1.3)
    jit = lp(rng.standard_normal(n), 25); jit /= np.abs(jit).max() + 1e-9
    f = f * (1 + 0.04 * jit)
    phase = 2 * np.pi * np.cumsum(f) / SR
    # 성대: 배음이 많은 톱니파 + 반 높이 그르렁(서브 하모닉)
    src = np.zeros(n)
    for k in range(1, 40):
        src += np.sin(k * phase + rng.uniform(0, 6.28)) / k ** 0.9
    sub = np.sin(0.5 * phase) * 0.6
    src = src + sub
    # 거친 떨림: 30~70Hz 불규칙한 세기 흔들림 (목을 긁는 소리)
    am = bp(rng.standard_normal(n), 25, 70); am /= np.abs(am).max() + 1e-9
    src = src * (1 + rough * am)
    # 입 모양(모음 공명): "아-우"
    v = sum(bp(src, fc * 0.8, fc * 1.25) * g for fc, g in zip(vowel, (1.0, 0.6, 0.25)))
    v = v + 0.25 * lp(src, 400)
    # 숨소리
    br = bp(rng.standard_normal(n), 300, 3000)
    rms = lambda x: np.sqrt(np.mean(x ** 2)) + 1e-9
    sig = v / rms(v) + br / rms(br) * breath * 0.35
    att = np.clip(t / attack, 0, 1)
    rel = np.clip((dur - t) / (0.35 * dur), 0, 1) ** 1.2
    sig = sig * att * rel
    sig = hp(sig, 45)
    if echo:  # 산에 메아리친다
        o = np.zeros(n + int(0.8 * SR)); o[:n] += sig
        for d, g in ((0.18, 0.28), (0.41, 0.15), (0.66, 0.07)):
            k = int(d * SR); o[k:k + n] += g * lp(sig, 2500)
        sig = o
    return (sig / (np.abs(sig).max() + 1e-9) * 0.9).astype(np.float32)

def save(name, sig):
    raw = f"/tmp/tsnd/{name}.f32"; sig.tofile(raw)
    subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-f", "f32le", "-ar", str(SR), "-ac", "1", "-i", raw,
                    "-c:a", "libvorbis", "-q:a", "5", f"{out}/{name}.ogg"], check=True)
    np.save(f"/tmp/tsnd/{name}.npy", sig)

save("roar1", roar(2.2, 95, 190, 85, seed=1))
save("roar2", roar(2.6, 85, 175, 75, rough=0.7, seed=2))
save("growl1", roar(1.4, 60, 80, 55, rough=0.9, breath=0.5, attack=0.3, seed=3, echo=False, vowel=(400, 900, 2100)))
save("growl2", roar(1.7, 55, 72, 50, rough=0.95, breath=0.55, attack=0.35, seed=4, echo=False, vowel=(380, 850, 2000)))
save("snarl1", roar(0.45, 160, 260, 180, rough=0.7, breath=0.45, attack=0.03, seed=5, echo=False, vowel=(700, 1300, 2700)))
save("snarl2", roar(0.55, 150, 240, 160, rough=0.75, breath=0.5, attack=0.03, seed=6, echo=False, vowel=(650, 1250, 2600)))
save("death", roar(3.4, 110, 170, 45, rough=0.8, breath=0.4, attack=0.1, seed=7))
print("ok")
