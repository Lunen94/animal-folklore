# 구울 소리 합성: 하이에나 낄낄 웃음(둔갑), 정체를 드러낼 때 비명, 드러낸 뒤 그르렁.
# 실행: python3 tools/ghoul_sounds.py  → src/main/resources/assets/animalfolklore/sounds/ghoul/*.ogg
import os, subprocess, tempfile
import numpy as np
from scipy.io import wavfile
from scipy.signal import butter, lfilter

SR = 44100
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "assets", "animalfolklore", "sounds", "ghoul")
os.makedirs(OUT, exist_ok=True)
rng = np.random.default_rng(9401)


def lp(x, fc, order=2):
    b, a = butter(order, fc / (SR / 2), "low"); return lfilter(b, a, x)


def hp(x, fc, order=2):
    b, a = butter(order, fc / (SR / 2), "high"); return lfilter(b, a, x)


def voice(f0, formants, bright=1.0, breath=0.05, rough=0.0):
    """f0(t) 배열 → 배음 합성 + 모음 공명. rough 는 성대 떨림(거친 소리)."""
    n = len(f0)
    if rough:
        f0 = f0 * (1 + rough * lp(rng.standard_normal(n), 60) * 3)
    phase = 2 * np.pi * np.cumsum(f0) / SR; y = np.zeros(n)
    for k in range(1, 30):
        fk = f0 * k
        amp = np.zeros(n)
        for F, bw, g in formants:
            amp += g * np.exp(-0.5 * ((fk - F) / bw) ** 2)
        amp *= (1.0 / k) ** (0.6 / bright)
        amp[fk > SR / 2 - 500] = 0
        y += amp * np.sin(k * phase + rng.uniform(0, 6.28))
    y += breath * hp(lp(rng.standard_normal(n), 7000), 900)
    return y


def save(name, x, peak=0.8):
    x = x / (np.max(np.abs(x)) + 1e-9) * peak
    with tempfile.NamedTemporaryFile(suffix=".wav", delete=False) as f:
        wavfile.write(f.name, SR, (x * 32767).astype(np.int16))
        subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-i", f.name, "-c:a", "libvorbis", "-q:a", "5", "-ac", "1",
                        os.path.join(OUT, name + ".ogg")], check=True)
        os.unlink(f.name)


EE = [(500, 120, 0.6), (2300, 260, 1.0), (3300, 300, 0.6)]    # 콧소리 섞인 "히"
AH = [(850, 140, 1.0), (1250, 160, 0.6), (2900, 260, 0.3)]


def laugh(n_syl, base, seed):
    """하이에나 웃음: 짧은 '히히히' 마디가 빠르게 이어지고, 마디마다 음이 확 올랐다 떨어진다."""
    r = np.random.default_rng(seed)
    out = [np.zeros(int(0.05 * SR))]
    for i in range(n_syl):
        d = r.uniform(0.07, 0.11); n = int(d * SR); t = np.linspace(0, 1, n)
        top = base * (1 + 0.25 * i / n_syl) * r.uniform(0.92, 1.1)
        f0 = top * (0.75 + 0.45 * np.sin(np.pi * t) ** 0.6)
        s = voice(f0, EE if i % 3 else AH, bright=1.3, breath=0.12)
        s *= np.sin(np.pi * t) ** 0.8
        out += [s, np.zeros(int(r.uniform(0.03, 0.06) * SR))]
    y = np.concatenate(out)
    return lp(hp(y, 300), 7000)


def shriek():
    """정체를 드러낼 때: 하이에나 웃음이 찢어지는 비명으로 바뀐다."""
    d = 1.1; n = int(d * SR); t = np.linspace(0, 1, n)
    f0 = 380 + 640 * np.clip(t * 2.5, 0, 1) - 260 * np.clip(t - 0.55, 0, 1) * 2
    s = voice(f0, [(900, 200, 1.0), (1500, 260, 0.8), (3100, 400, 0.6)], bright=1.6, breath=0.4, rough=0.02)
    s += 0.35 * hp(lp(rng.standard_normal(n), 5000), 1500) * np.sin(np.pi * t)
    s *= np.clip(t * 12, 0, 1) * np.clip((1 - t) * 4, 0, 1)
    pre = laugh(3, 760, 7)
    return np.concatenate([pre, s])


def growl(seed):
    """드러낸 뒤: 목 깊은 데서 끓는 그르렁."""
    r = np.random.default_rng(seed)
    d = r.uniform(1.0, 1.4); n = int(d * SR); t = np.linspace(0, 1, n)
    f0 = r.uniform(70, 85) * (1 + 0.15 * np.sin(np.pi * t))
    s = voice(f0, [(400, 120, 1.0), (900, 160, 0.4), (2400, 300, 0.1)], bright=0.8, breath=0.15, rough=0.06)
    am = 0.6 + 0.4 * np.abs(np.sin(2 * np.pi * r.uniform(9, 13) * np.linspace(0, d, n)))  # 그르르르 떨림
    s *= am * np.sin(np.pi * t) ** 0.5
    return lp(s, 3000)


if __name__ == "__main__":
    save("laugh1", laugh(7, 700, 1))
    save("laugh2", laugh(9, 780, 2))
    save("laugh3", laugh(5, 640, 3))
    save("shriek", shriek())
    save("growl1", growl(4))
    save("growl2", growl(5))
