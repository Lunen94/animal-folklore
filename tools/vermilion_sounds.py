# 주작 울음 합성: 매(붉은꼬리말똥가리)의 "삐이이익—" 같은 쉰 소리로 내려가는 비명. 모노 44.1kHz → ogg(vorbis).
import numpy as np, subprocess, sys, os
from scipy.signal import butter, lfilter
SR = 44100
out = sys.argv[1]
os.makedirs(out, exist_ok=True)

def lp(x, fc, order=2):
    b, a = butter(order, fc / (SR / 2), "low"); return lfilter(b, a, x)
def hp(x, fc, order=2):
    b, a = butter(order, fc / (SR / 2), "high"); return lfilter(b, a, x)

def screech(dur, f_start, f_peak, f_end, drop=0.75, hoarse=0.55, seed=0, echo=True, swell=1.0):
    rng = np.random.default_rng(seed)
    n = int(dur * SR); t = np.arange(n) / SR; u = t / dur
    # 높이: 짧게 치솟았다가 서서히 내려오고, 끝에서 "아-악" 하고 꺾인다
    rise = 0.06
    f = np.where(u < rise, f_start + (f_peak - f_start) * (u / rise) ** 0.6,
                 f_peak * (f_end / f_peak) ** ((u - rise) / (1 - rise)))
    tail = np.clip((u - 0.8) / 0.2, 0, 1)
    f = f * (1 - (1 - drop) * tail ** 1.5)
    # 떨림: 느린 흔들림 + 거친 지터
    wob = lp(rng.standard_normal(n), 12) ; wob /= (np.abs(wob).max() + 1e-9)
    jit = lp(rng.standard_normal(n), 300); jit /= (np.abs(jit).max() + 1e-9)
    f = f * (1 + 0.025 * wob + 0.012 * jit)
    phase = 2 * np.pi * np.cumsum(f) / SR
    tone = (np.sin(phase) + 0.55 * np.sin(2 * phase + 0.3) + 0.28 * np.sin(3 * phase + 1.1)
            + 0.14 * np.sin(4 * phase + 2.0) + 0.07 * np.sin(5 * phase))
    # 쉰 소리: 기본음 둘레의 좁은 잡음 + 불규칙한 세기 흔들림
    nb = lp(rng.standard_normal(n), 450); nb /= (np.abs(nb).max() + 1e-9)
    nb2 = lp(rng.standard_normal(n), 700); nb2 /= (np.abs(nb2).max() + 1e-9)
    rasp = nb * np.sin(phase) + 0.6 * nb2 * np.sin(2 * phase)
    am = lp(rng.standard_normal(n), 180); am /= (np.abs(am).max() + 1e-9)
    sig = (1 - hoarse) * tone * (1 + 0.35 * am) + hoarse * 1.6 * rasp
    # 숨 소리(공기 잡음) 조금
    breath = hp(lp(rng.standard_normal(n), 7000), 1500) * 0.08
    sig = sig + breath
    # 세기: 빠르게 터지고, 살짝 부풀었다가, 끝에서 사라진다
    att = np.clip(t / 0.025, 0, 1)
    rel = np.clip((dur - t) / (0.22 * dur), 0, 1) ** 1.3
    body = 0.8 + 0.2 * swell * np.sin(np.pi * np.clip(u / 0.7, 0, 1))
    sig = sig * att * rel * body
    sig = hp(sig, 600)
    if echo:  # 하늘 높이 울려 퍼지는 메아리
        out_ = np.zeros(n + int(0.5 * SR))
        out_[:n] += sig
        for d, g in ((0.11, 0.32), (0.23, 0.18), (0.37, 0.09)):
            k = int(d * SR); out_[k:k + n] += g * lp(sig, 5000)
        sig = out_
    sig = sig / (np.abs(sig).max() + 1e-9) * 0.89
    return sig.astype(np.float32)

def save(name, sig, folder=None):
    raw = f"/tmp/snd/{name}.f32"
    sig.tofile(raw)
    subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-f", "f32le", "-ar", str(SR), "-ac", "1", "-i", raw,
                    "-c:a", "libvorbis", "-q:a", "5", f"{folder or out}/{name}.ogg"], check=True)
    np.save(f"/tmp/snd/{name}.npy", sig)

# 평소 울음: 길게 "삐이이이익—" (세 가지)
save("screech1", screech(1.5, 2300, 3100, 2000, seed=1))
save("screech2", screech(1.8, 2100, 2900, 1800, drop=0.7, seed=2))
save("screech3", screech(1.2, 2500, 3300, 2200, hoarse=0.6, seed=3))
# 맞았을 때: 짧고 날카롭게 "삑!" (두 가지)
save("hurt1", screech(0.38, 2800, 3500, 2600, drop=0.8, hoarse=0.5, seed=11, echo=False, swell=0.3))
save("hurt2", screech(0.45, 2600, 3400, 2300, drop=0.8, hoarse=0.6, seed=12, echo=False, swell=0.3))
# 기술 쓰기 전 포효: 크고 거칠게 (두 가지)
save("roar1", screech(2.2, 1900, 2800, 1500, drop=0.65, hoarse=0.65, seed=21))
save("roar2", screech(2.0, 2000, 3000, 1600, drop=0.7, hoarse=0.62, seed=22))
# 쓰러질 때: 길게 꺾이며 잦아드는 울음
save("death", screech(3.2, 2200, 3000, 900, drop=0.55, hoarse=0.6, seed=31))
# ── 불사조: 더 높고 맑은 새 울음 (쉰 소리 적게) ──
ph = sys.argv[2] if len(sys.argv) > 2 else out
os.makedirs(ph, exist_ok=True)
save("phoenix_hurt1", screech(0.26, 3600, 4300, 3400, drop=0.85, hoarse=0.28, seed=41, echo=False, swell=0.2), ph)
save("phoenix_hurt2", screech(0.32, 3400, 4100, 3100, drop=0.85, hoarse=0.32, seed=42, echo=False, swell=0.2), ph)
save("phoenix_hurt3", screech(0.22, 3800, 4500, 3600, drop=0.9, hoarse=0.25, seed=43, echo=False, swell=0.2), ph)
save("phoenix_death", screech(1.3, 3500, 4200, 1600, drop=0.6, hoarse=0.35, seed=44, echo=True, swell=0.6), ph)
print("ok")
