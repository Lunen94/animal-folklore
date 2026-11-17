# 바다 설화 몹 소리 합성: 세이렌 노래·비명, 인어 흥얼거림, 부 다리야 울부짖음, 우미보즈 우르릉.
# 실행: python3 tools/sea_sounds.py  → src/main/resources/assets/animalfolklore/sounds/sea/*.ogg
import os, subprocess, tempfile
import numpy as np
from scipy.io import wavfile
from scipy.signal import butter, lfilter

SR = 44100
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "assets", "animalfolklore", "sounds", "sea")
os.makedirs(OUT, exist_ok=True)
rng = np.random.default_rng(2026)


def lp(x, fc, order=2):
    b, a = butter(order, fc / (SR / 2), "low"); return lfilter(b, a, x)


def hp(x, fc, order=2):
    b, a = butter(order, fc / (SR / 2), "high"); return lfilter(b, a, x)


def env(n, a=0.05, r=0.3):
    e = np.ones(n); na, nr = int(a * SR), int(r * SR)
    e[:na] = np.linspace(0, 1, na); e[-nr:] *= np.linspace(1, 0, nr)
    return e


def reverb(x, t=1.6, wet=0.35):
    n = int(t * SR); ir = rng.standard_normal(n) * np.exp(-np.linspace(0, 6, n)); ir = lp(ir, 5000)
    y = np.convolve(x, ir) / np.sqrt(n) * 3
    out = np.zeros(len(y)); out[:len(x)] += x * (1 - wet); out += y * wet
    return out


def voice(f0, formants, bright=1.0, breath=0.05):
    """f0(t) 배열 → 배음 합성 + 모음 공명(포먼트 가우스)."""
    n = len(f0); phase = 2 * np.pi * np.cumsum(f0) / SR; y = np.zeros(n)
    for k in range(1, 28):
        fk = f0 * k
        amp = np.zeros(n)
        for F, bw, g in formants:
            amp += g * np.exp(-0.5 * ((fk - F) / bw) ** 2)
        amp *= (1.0 / k) ** (0.6 / bright)
        amp[fk > SR / 2 - 500] = 0
        y += amp * np.sin(k * phase + rng.uniform(0, 6.28))
    y += breath * hp(lp(rng.standard_normal(n), 6000), 800)
    return y


def melody(notes, dur, glide=0.08, vib=0.007):
    f = np.concatenate([np.full(int(d * SR), 440 * 2 ** ((m - 69) / 12)) for m, d in zip(notes, dur)])
    k = int(glide * SR); f = np.convolve(f, np.ones(k) / k, mode="same")       # 음 사이를 미끄러지듯
    t = np.arange(len(f)) / SR
    f *= 1 + vib * np.sin(2 * np.pi * 5.4 * t) * np.clip(t * 2, 0, 1)
    return f


def save(name, x, peak=0.8):
    x = x / (np.max(np.abs(x)) + 1e-9) * peak
    with tempfile.NamedTemporaryFile(suffix=".wav", delete=False) as f:
        wavfile.write(f.name, SR, (x * 32767).astype(np.int16))
        subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-i", f.name, "-c:a", "libvorbis", "-q:a", "5", "-ac", "1",
                        os.path.join(OUT, name + ".ogg")], check=True)
        os.unlink(f.name)


AH = [(800, 110, 1.0), (1150, 130, 0.6), (2900, 220, 0.25), (3900, 300, 0.12)]
OO = [(330, 80, 1.0), (800, 110, 0.3), (2400, 200, 0.08)]
MM = [(260, 70, 1.0), (1900, 300, 0.06)]
EE = [(400, 90, 0.6), (2300, 200, 0.9), (3200, 260, 0.6)]

# 세이렌 노래 (가단조, 멀리서 들리는 높은 여자 목소리)
for i, (notes, dur) in enumerate((([76, 69, 72, 71, 69, 67, 69], [0.7, 0.6, 0.8, 0.5, 0.6, 0.6, 1.4]),
                                  ([69, 72, 76, 74, 72, 71, 69], [0.6, 0.6, 0.9, 0.5, 0.6, 0.6, 1.5])), 1):
    f0 = melody(notes, dur)
    v = voice(f0, AH, bright=1.2) * env(len(f0), 0.15, 0.8)
    v += 0.25 * voice(f0 * 2.0, AH, bright=0.8) * env(len(f0), 0.3, 0.9)             # 맑은 배음 겹
    save(f"siren_song{i}", reverb(lp(v, 7000), 2.2, 0.45))

# 세이렌 비명 (본모습)
n = int(1.0 * SR); t = np.arange(n) / SR
f0 = 1100 + 700 * np.sin(np.pi * t / 1.0) - 300 * t
rough = 1 + 0.5 * np.sin(2 * np.pi * 70 * t)
s = voice(f0, EE, bright=1.5, breath=0.4) * rough * env(n, 0.02, 0.4)
s += 0.4 * hp(rng.standard_normal(n), 2000) * env(n, 0.01, 0.6)
save("siren_shriek", reverb(s, 0.8, 0.25), 0.9)

# 인어 흥얼거림 (다장조 5음, 부드럽게)
for i, (notes, dur) in enumerate((([67, 69, 72, 69], [0.5, 0.5, 0.8, 1.0]), ([72, 69, 67, 64, 67], [0.4, 0.4, 0.5, 0.6, 1.0])), 1):
    f0 = melody(notes, dur, glide=0.12)
    v = voice(f0, MM, bright=0.7, breath=0.02) * env(len(f0), 0.2, 0.6)
    save(f"mermaid_hum{i}", reverb(lp(v, 3000), 1.0, 0.3), 0.6)

# 부 다리야 울부짖음 (낮은 남자 목소리 "우우—", 물속처럼 먹먹하게)
for i, (a, b, c) in enumerate(((105, 165, 85), (90, 140, 70)), 1):
    n = int(3.0 * SR); t = np.arange(n) / SR
    f0 = np.interp(t, [0, 1.2, 3.0], [a, b, c]) * (1 + 0.02 * np.sin(2 * np.pi * 4.3 * t))
    v = voice(f0, OO, bright=0.8, breath=0.3) * (0.7 + 0.3 * np.sin(2 * np.pi * 3.1 * t)) * env(n, 0.3, 1.0)
    bub = np.zeros(n)
    for _ in range(40):                                        # 물방울 소리
        p = rng.integers(0, n - 4000); fr = rng.uniform(400, 1200); m = np.arange(3000)
        bub[p:p + 3000] += 0.15 * np.sin(2 * np.pi * fr * (1 + m / 3000) * m / SR) * np.exp(-m / 600)
    save(f"bu_darya_wail{i}", reverb(lp(v, 1400) + bub, 1.8, 0.4), 0.8)

# 우미보즈 우르릉 (아주 낮은 바다 울림 + 신음)
for i, g in enumerate((48, 38), 1):
    n = int(4.0 * SR); t = np.arange(n) / SR
    rumble = lp(rng.standard_normal(n), 90, 4) * 6
    f0 = g * (1 + 0.15 * np.sin(2 * np.pi * 0.4 * t))
    groan = voice(f0, OO, bright=0.6, breath=0.2)
    roar = lp(hp(rng.standard_normal(n), 120), 900) * 0.4 * (0.5 + 0.5 * np.sin(np.pi * t / 4.0))
    save(f"umibozu_rumble{i}", reverb((rumble + lp(groan, 500) * 0.8 + roar) * env(n, 0.6, 1.4), 2.5, 0.35), 0.95)
print("ok")
