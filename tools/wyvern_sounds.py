# 와이번 소리 합성: 낮고 거친 포효 둘, 독 뿜는 쉿 소리.
# 실행: python3 tools/wyvern_sounds.py  → src/main/resources/assets/animalfolklore/sounds/beast/wyvern_*.ogg
import os, sys
import numpy as np
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import ghoul_sounds as G

G.OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "assets", "animalfolklore", "sounds", "beast")
os.makedirs(G.OUT, exist_ok=True)
SR, lp, hp, voice, save = G.SR, G.lp, G.hp, G.voice, G.save


def env(n, a, r):
    e = np.ones(n); na, nr = int(a * SR), int(r * SR)
    e[:na] = np.linspace(0, 1, na); e[-nr:] *= np.linspace(1, 0, nr)
    return e


def roar(seed):
    """와이번: 가슴 깊은 데서 올라오는 거친 포효. 낮게 시작해 한 번 치솟았다 갈라지며 끝난다."""
    r = np.random.default_rng(seed)
    d = r.uniform(1.3, 1.7); n = int(d * SR); t = np.linspace(0, 1, n)
    f0 = r.uniform(90, 120) * (1 + 0.9 * np.sin(np.pi * np.clip(t * 1.2, 0, 1)) ** 2 - 0.35 * np.clip(t - 0.7, 0, 1) * 3)
    f0 = f0 * (1 + 0.02 * np.sin(2 * np.pi * 8 * t * d))
    s = voice(f0, [(520, 130, 1.0), (1000, 160, 0.7), (2200, 300, 0.25)], bright=1.2, breath=0.2, rough=0.06)
    grit = hp(lp(r.standard_normal(n), 3500), 400) * 0.25 * np.sin(np.pi * np.clip(t * 1.1, 0, 1))
    return lp((s + grit) * env(n, 0.08, 0.5), 5000)


def hiss():
    """독을 뿜는 쉬이익: 걸러 낸 숨소리가 서서히 커졌다 잦아든다."""
    r = np.random.default_rng(31)
    d = 1.0; n = int(d * SR); t = np.linspace(0, 1, n)
    x = hp(lp(r.standard_normal(n), 9000), 2200) * np.sin(np.pi * t) ** 1.5
    wet = lp(r.standard_normal(n), 700) * 0.15 * np.sin(np.pi * t)
    return x + wet


if __name__ == "__main__":
    save("wyvern_roar1", roar(21)); save("wyvern_roar2", roar(22))
    save("wyvern_hiss", hiss())
