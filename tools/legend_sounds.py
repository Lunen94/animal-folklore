# 세계의 엘리트 요괴 소리 합성: 누에 울음(호랑지빠귀 같은 휘파람), 트롤 으르렁, 늑대인간 울부짖음, 닌겐 바다 밑 울림.
# 실행: python3 tools/legend_sounds.py  → src/main/resources/assets/animalfolklore/sounds/legend/*.ogg
import os, sys
import numpy as np
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import ghoul_sounds as G

G.OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "assets", "animalfolklore", "sounds", "legend")
os.makedirs(G.OUT, exist_ok=True)
SR, lp, hp, voice, save = G.SR, G.lp, G.hp, G.voice, G.save
rng = np.random.default_rng(8100)


def env(n, a, r):
    e = np.ones(n); na, nr = int(a * SR), int(r * SR)
    e[:na] = np.linspace(0, 1, na); e[-nr:] *= np.linspace(1, 0, nr)
    return e


def tone(f, amp=1.0):
    return amp * np.sin(2 * np.pi * np.cumsum(f) / SR)


def nue_cry(seed):
    """누에(호랑지빠귀) 울음: 가늘고 긴 '히이—' 휘파람이 한 번 높게, 한 번 낮게, 사이에 쓸쓸한 틈."""
    r = np.random.default_rng(seed)
    parts = []
    for f0 in (r.uniform(2300, 2600), r.uniform(1700, 1900)):
        d = r.uniform(0.9, 1.2); n = int(d * SR); t = np.linspace(0, 1, n)
        f = f0 * (1 + 0.01 * np.sin(2 * np.pi * 5 * t * d)) * (1 - 0.03 * t)
        s = tone(f) + 0.15 * tone(f * 2) + 0.04 * hp(rng.standard_normal(n), 3000)
        parts += [s * env(n, 0.25, 0.4), np.zeros(int(r.uniform(0.5, 0.8) * SR))]
    y = np.concatenate(parts)
    ir = rng.standard_normal(int(1.8 * SR)) * np.exp(-np.linspace(0, 5, int(1.8 * SR)))
    wet = np.convolve(y, lp(ir, 6000))[:len(y)] / 80
    return y * 0.7 + wet


def troll_roar(seed):
    """트롤: 낮고 탁하게 우는 소리, 끝에 콧김."""
    r = np.random.default_rng(seed)
    d = r.uniform(1.2, 1.6); n = int(d * SR); t = np.linspace(0, 1, n)
    f0 = r.uniform(55, 70) * (1 + 0.3 * np.sin(np.pi * t))
    s = voice(f0, [(350, 120, 1.0), (700, 140, 0.6), (1800, 300, 0.15)], bright=0.8, breath=0.3, rough=0.08)
    s *= env(n, 0.15, 0.4)
    m = int(0.35 * SR)
    snort = lp(hp(rng.standard_normal(m), 300), 2500) * np.hanning(m) * 0.6
    return lp(np.concatenate([s, snort]), 4000)


def howl():
    """늑대인간: 길게 끌어올렸다 내려앉는 울부짖음 (늑대보다 낮고 굵다)."""
    d = 3.2; n = int(d * SR); t = np.linspace(0, 1, n)
    f0 = 260 + 220 * np.sin(np.pi * np.clip(t * 1.25, 0, 1)) ** 0.7
    f0 *= 1 + 0.008 * np.sin(2 * np.pi * 5.5 * t * d)
    s = voice(f0, [(500, 120, 1.0), (850, 160, 0.6), (2400, 300, 0.2)], bright=1.0, breath=0.2, rough=0.02)
    s *= env(n, 0.3, 0.9)
    ir = rng.standard_normal(int(2.0 * SR)) * np.exp(-np.linspace(0, 4, int(2.0 * SR)))
    wet = np.convolve(s, lp(ir, 4000))[:n] / 90
    return s * 0.7 + wet


def ningen_call(seed):
    """닌겐: 고래 울음처럼 바다 밑에서 길게 미끄러지는 낮은 울림."""
    r = np.random.default_rng(seed)
    d = r.uniform(2.2, 2.8); n = int(d * SR); t = np.linspace(0, 1, n)
    f0 = r.uniform(90, 120) * (1 + 0.6 * np.sin(np.pi * t) ** 2 - 0.2 * t)
    s = tone(f0) + 0.4 * tone(f0 * 2.01) + 0.15 * tone(f0 * 3.02)
    s *= env(n, 0.5, 0.8)
    ir = rng.standard_normal(int(2.5 * SR)) * np.exp(-np.linspace(0, 3, int(2.5 * SR)))
    wet = np.convolve(s, lp(ir, 1200))[:n] / 120
    return lp(s * 0.5 + wet, 1500)


if __name__ == "__main__":
    save("nue_cry1", nue_cry(1)); save("nue_cry2", nue_cry(2))
    save("troll_roar1", troll_roar(3)); save("troll_roar2", troll_roar(4))
    save("werewolf_howl", howl())
    save("ningen_call1", ningen_call(5)); save("ningen_call2", ningen_call(6))
