# 우호 신수 소리 합성: 시무르그의 노래, 아세나의 울부짖음, 토템의 맑은 울림.
# 실행: python3 tools/friend_sounds.py  → src/main/resources/assets/animalfolklore/sounds/friend/*.ogg
import os, sys
import numpy as np
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import ghoul_sounds as G

G.OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "assets", "animalfolklore", "sounds", "friend")
os.makedirs(G.OUT, exist_ok=True)
SR, lp, voice, save = G.SR, G.lp, G.voice, G.save
rng = np.random.default_rng(9500)


def env(n, a, r):
    e = np.ones(n); na, nr = max(1, int(a * SR)), max(1, int(r * SR))
    e[:na] = np.linspace(0, 1, na); e[-nr:] *= np.linspace(1, 0, nr)
    return e


def reverb(x, t=1.6, wet=0.35, fc=6000):
    n = int(t * SR); ir = rng.standard_normal(n) * np.exp(-np.linspace(0, 5, n))
    y = np.convolve(x, lp(ir, fc))[:len(x) + n] / 80
    out = np.zeros(len(y)); out[:len(x)] += x * (1 - wet); out += y * wet
    return out


def call(seed):
    """시무르그: 맑고 높은 세 음의 노래 (피리 같은 새소리)."""
    r = np.random.default_rng(seed)
    parts = []
    for m in r.choice([79, 81, 84, 86, 88], 3):
        d = r.uniform(0.18, 0.32); n = int(d * SR); t = np.linspace(0, 1, n)
        f = 440 * 2 ** ((m - 69) / 12) * (1 + 0.04 * np.sin(np.pi * t) + 0.01 * np.sin(2 * np.pi * 7 * t * d))
        ph = 2 * np.pi * np.cumsum(f) / SR
        s = np.sin(ph) + 0.25 * np.sin(2 * ph) + 0.05 * lp(r.standard_normal(n), 3000)
        parts.append(s * env(n, 0.02, 0.08))
        parts.append(np.zeros(int(0.05 * SR)))
    return reverb(np.concatenate(parts), 1.8, 0.4) * 0.6


def howl(seed):
    """아세나: 길게 오르내리는 늑대 울음."""
    r = np.random.default_rng(seed)
    d = r.uniform(2.2, 2.8); n = int(d * SR); t = np.linspace(0, 1, n)
    base = r.uniform(380, 440)
    f0 = base * (1 + 0.45 * np.clip(t * 3, 0, 1) - 0.25 * np.clip((t - 0.65) * 3, 0, 1)) * (1 + 0.01 * np.sin(2 * np.pi * 5 * t * d))
    s = voice(f0, [(700, 120, 1.0), (1500, 200, 0.4)], bright=0.6, breath=0.12)
    return reverb(s * env(n, 0.25, 0.7), 2.2, 0.45, 4000)


def bark(seed):
    """아세나의 축복이 터질 때: 짧게 두 번 '컹컹'."""
    r = np.random.default_rng(seed)
    parts = []
    for i in range(2):
        d = 0.16; n = int(d * SR); t = np.linspace(0, 1, n)
        f0 = r.uniform(300, 340) * (1 + 0.6 * np.exp(-t * 6)) * (0.95 if i else 1.0)
        s = voice(f0, [(800, 160, 1.0), (1700, 260, 0.5), (3000, 400, 0.15)], bright=1.2, breath=0.25, rough=0.05)
        parts.append(s * env(n, 0.005, 0.07))
        parts.append(np.zeros(int(0.09 * SR)))
    return reverb(np.concatenate(parts), 0.6, 0.15) * 0.9


def chime():
    n = int(1.6 * SR); t = np.arange(n) / SR
    s = sum(a * np.sin(2 * np.pi * f * t) * np.exp(-t * k) for f, a, k in ((1318.5, 1.0, 2.5), (1975.5, 0.6, 3.0), (2637.0, 0.35, 4.0), (659.3, 0.3, 2.0)))
    return reverb(s * env(n, 0.005, 0.3), 1.2, 0.3) * 0.5


if __name__ == "__main__":
    save("simurgh_call1", call(1)); save("simurgh_call2", call(2))
    save("asena_howl1", howl(3)); save("asena_howl2", howl(4))
    save("totem_chime", chime())
    save("asena_bark1", bark(5)); save("asena_bark2", bark(6))
