# 독립 중간보스 소리 합성: 혼돈의 노래, 흉수 포효, 도철 꿀꺽, 훔바바 포효, 가루다 외침.
# 실행: python3 tools/peril_sounds.py  → src/main/resources/assets/animalfolklore/sounds/peril/*.ogg
import os, sys
import numpy as np
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import ghoul_sounds as G

G.OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "assets", "animalfolklore", "sounds", "peril")
os.makedirs(G.OUT, exist_ok=True)
SR, lp, hp, voice, save = G.SR, G.lp, G.hp, G.voice, G.save
rng = np.random.default_rng(9300)


def env(n, a, r):
    e = np.ones(n); na, nr = int(a * SR), int(r * SR)
    e[:na] = np.linspace(0, 1, na); e[-nr:] *= np.linspace(1, 0, nr)
    return e


def reverb(x, t=1.6, wet=0.4, fc=4000):
    n = int(t * SR); ir = rng.standard_normal(n) * np.exp(-np.linspace(0, 5, n))
    y = np.convolve(x, lp(ir, fc))[:len(x) + n] / 80
    out = np.zeros(len(y)); out[:len(x)] += x * (1 - wet); out += y * wet
    return out


def song(seed):
    """혼돈: 입 없이 웅얼거리는, 음정이 어긋난 이상한 노래."""
    r = np.random.default_rng(seed)
    notes = [r.choice([57, 58, 61, 63, 64, 66]) for _ in range(6)]
    parts = []
    for m in notes:
        d = r.uniform(0.25, 0.45); n = int(d * SR); t = np.linspace(0, 1, n)
        f0 = 440 * 2 ** ((m - 69) / 12) * (1 + 0.03 * np.sin(2 * np.pi * 6 * t * d)) * (1 + 0.02 * t)
        parts.append(voice(f0, [(300, 80, 1.0), (900, 200, 0.2)], bright=0.7, breath=0.05) * env(n, 0.05, 0.1))
    return reverb(np.concatenate(parts), 1.4, 0.35)


def roar(seed, base):
    r = np.random.default_rng(seed)
    d = r.uniform(1.3, 1.7); n = int(d * SR); t = np.linspace(0, 1, n)
    f0 = base * (1 + 0.5 * np.sin(np.pi * np.clip(t * 1.3, 0, 1)))
    s = voice(f0, [(500, 160, 1.0), (1100, 220, 0.6), (2600, 400, 0.25)], bright=1.0, breath=0.4, rough=0.09)
    return lp(s * env(n, 0.08, 0.5), 5000)


def gulp(seed):
    r = np.random.default_rng(seed)
    n = int(0.45 * SR); t = np.arange(n) / SR
    f = 180 * np.exp(-t * 4) + 60
    s = np.sin(2 * np.pi * np.cumsum(f) / SR) * np.exp(-t * 6)
    s += 0.4 * lp(r.standard_normal(n), 800) * np.exp(-t * 10)
    return s


def humbaba():
    a, b = roar(5, 70), roar(6, 55)
    n = max(len(a), len(b)); s = np.zeros(n); s[:len(a)] += a; s[:len(b)] += 0.6 * b
    return reverb(s, 2.2, 0.5, 2500)


def garuda(seed):
    r = np.random.default_rng(seed)
    d = r.uniform(1.2, 1.6); n = int(d * SR); t = np.linspace(0, 1, n)
    f0 = r.uniform(1300, 1500) * (1 + 0.25 * np.sin(np.pi * t) - 0.35 * np.clip(t - 0.6, 0, 1) * 2.5)
    s = voice(f0, [(2000, 400, 1.0), (3400, 500, 0.6)], bright=1.8, breath=0.3, rough=0.03)
    return reverb(s * env(n, 0.03, 0.5), 1.8, 0.3, 6000)


if __name__ == "__main__":
    save("hundun_song1", song(1)); save("hundun_song2", song(2))
    save("roar1", roar(3, 90)); save("roar2", roar(4, 110))
    save("taotie_gulp1", gulp(7)); save("taotie_gulp2", gulp(8))
    save("humbaba_roar", humbaba())
    save("garuda_cry1", garuda(9)); save("garuda_cry2", garuda(10))
