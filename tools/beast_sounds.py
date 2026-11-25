# 전설의 괴수 소리 합성: 로크 외침, 모켈레음벰베 울부짖음, 바실리스크 쉿쉿, 코카트리스 꽥.
# 실행: python3 tools/beast_sounds.py  → src/main/resources/assets/animalfolklore/sounds/beast/*.ogg
import os, sys
import numpy as np
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import ghoul_sounds as G

G.OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "assets", "animalfolklore", "sounds", "beast")
os.makedirs(G.OUT, exist_ok=True)
SR, lp, hp, voice, save = G.SR, G.lp, G.hp, G.voice, G.save
rng = np.random.default_rng(9100)


def env(n, a, r):
    e = np.ones(n); na, nr = int(a * SR), int(r * SR)
    e[:na] = np.linspace(0, 1, na); e[-nr:] *= np.linspace(1, 0, nr)
    return e


def screech(seed, base, d, rough):
    """맹금 울음: 높이 찢어지다 떨어지는 외침."""
    r = np.random.default_rng(seed)
    n = int(d * SR); t = np.linspace(0, 1, n)
    f0 = base * (1 + 0.35 * np.sin(np.pi * np.clip(t * 1.6, 0, 1)) - 0.3 * t)
    s = voice(f0, [(1600, 300, 1.0), (2800, 400, 0.7), (4200, 500, 0.4)], bright=1.6, breath=0.35, rough=rough)
    return s * env(n, 0.04, d * 0.5)


def bellow(seed):
    """모켈레음벰베: 물 위로 깔리는 깊고 긴 울음."""
    r = np.random.default_rng(seed)
    d = r.uniform(1.8, 2.4); n = int(d * SR); t = np.linspace(0, 1, n)
    f0 = r.uniform(48, 60) * (1 + 0.25 * np.sin(np.pi * t))
    s = voice(f0, [(300, 100, 1.0), (620, 120, 0.5), (1500, 300, 0.1)], bright=0.7, breath=0.2, rough=0.05)
    return lp(s * env(n, 0.3, 0.7), 2500)


def hiss(seed):
    """바실리스크: 길게 새는 쉿— 소리."""
    r = np.random.default_rng(seed)
    d = r.uniform(0.9, 1.3); n = int(d * SR)
    s = hp(lp(r.standard_normal(n), 9000), 3500) * env(n, 0.05, 0.5)
    return s * (1 + 0.3 * np.sin(2 * np.pi * 9 * np.arange(n) / SR))


def cockcrow(seed):
    """코카트리스: 수탉 울음이 비틀린 듯한 꽥 소리."""
    r = np.random.default_rng(seed)
    parts = []
    for L, f in ((0.12, 700), (0.12, 820), (0.5, 900)):
        n = int(L * SR); t = np.linspace(0, 1, n)
        f0 = f * r.uniform(0.9, 1.1) * (1 + 0.15 * np.sin(np.pi * t))
        parts.append(voice(f0, [(1100, 200, 1.0), (2300, 300, 0.6)], bright=1.4, breath=0.3, rough=0.05) * env(n, 0.02, L * 0.4))
        parts.append(np.zeros(int(0.03 * SR)))
    return np.concatenate(parts)


if __name__ == "__main__":
    save("roc_screech1", screech(1, 900, 1.6, 0.03)); save("roc_screech2", screech(2, 780, 1.9, 0.04))
    save("mokele_bellow1", bellow(3)); save("mokele_bellow2", bellow(4))
    save("basilisk_hiss1", hiss(5)); save("basilisk_hiss2", hiss(6))
    save("cockatrice_screech1", cockcrow(7)); save("cockatrice_screech2", cockcrow(8))
