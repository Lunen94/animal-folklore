# 천상의 궁 소리: 하프 줄을 위로 훑어 튕기는 짧은 아르페지오 (카플러스-스트롱 현 합성 + 맑은 울림).
# 실행: python3 tools/sky_sounds.py  → src/main/resources/assets/animalfolklore/sounds/gear/celestial_harp{1,2}.ogg
import os, sys
import numpy as np
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import ghoul_sounds as G

G.OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "assets", "animalfolklore", "sounds", "gear")
os.makedirs(G.OUT, exist_ok=True)
SR = G.SR


def pluck(f, dur, rng, bright=0.5):
    n = int(dur * SR)
    p = max(2, int(SR / f))
    buf = rng.uniform(-1, 1, p) * 0.5
    buf = np.convolve(buf, [bright, 1 - bright], "same")
    out = np.zeros(n)
    decay = 0.9965
    for i in range(n):
        out[i] = buf[i % p]
        buf[i % p] = decay * 0.5 * (buf[i % p] + buf[(i + 1) % p])
    # 몸통 울림을 조금 더한 맑은 배음
    t = np.arange(n) / SR
    out += 0.25 * np.sin(2 * np.pi * f * t) * np.exp(-t * 2.2)
    return out


def harp(seed, root):
    rng = np.random.default_rng(seed)
    steps = [0, 4, 7, 11, 14, 16]                    # 장7·9화음을 위로 훑는다
    total = np.zeros(int(1.6 * SR))
    for k, s in enumerate(steps):
        f = root * 2 ** (s / 12)
        x = pluck(f, 1.3, rng, 0.45) * (0.9 - 0.08 * k)
        at = int(k * 0.045 * SR)
        total[at:at + len(x)] += x[:len(total) - at]
    ir = rng.standard_normal(int(1.2 * SR)) * np.exp(-np.linspace(0, 5, int(1.2 * SR)))
    wet = np.convolve(total, G.lp(ir, 6000))[:len(total)] / 60
    return total * 0.8 + wet


if __name__ == "__main__":
    G.save("celestial_harp1", harp(21, 523.25))   # 도
    G.save("celestial_harp2", harp(22, 587.33))   # 레
