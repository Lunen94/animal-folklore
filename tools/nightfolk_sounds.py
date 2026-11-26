# 밤길의 요괴들 소리 합성: 그슨새 속삭임, 누리카베 쿵, 달걀귀신 비명·흐느낌, 포포바와 울음, 웬디고 부름, 구미호 웃음·울음.
# 실행: python3 tools/nightfolk_sounds.py  → src/main/resources/assets/animalfolklore/sounds/nightfolk/*.ogg
import os, sys
import numpy as np
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import ghoul_sounds as G

G.OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "assets", "animalfolklore", "sounds", "nightfolk")
os.makedirs(G.OUT, exist_ok=True)
SR, lp, hp, voice, save = G.SR, G.lp, G.hp, G.voice, G.save
rng = np.random.default_rng(7100)


def env(n, a, r):
    e = np.ones(n); na, nr = int(a * SR), int(r * SR)
    e[:na] = np.linspace(0, 1, na); e[-nr:] *= np.linspace(1, 0, nr)
    return e


def whisper(seed):
    """빗소리 속 '스으… 스스' 하는 속삭임: 걸러 낸 숨소리에 마찰음 덩어리."""
    r = np.random.default_rng(seed)
    d = 1.6; n = int(d * SR)
    rain = hp(lp(r.standard_normal(n), 9000), 2500) * 0.25
    out = rain.copy()
    t = 0.15
    while t < d - 0.3:
        L = r.uniform(0.15, 0.35); m = int(L * SR); s = int(t * SR)
        hiss = hp(lp(r.standard_normal(m), r.uniform(5000, 8000)), r.uniform(2500, 4000)) * np.hanning(m)
        out[s:s + m] += hiss * r.uniform(0.6, 1.0)
        t += L + r.uniform(0.05, 0.2)
    return out


def rumble():
    """흙벽이 쿵 솟는 소리."""
    d = 1.2; n = int(d * SR); t = np.arange(n) / SR
    thud = np.sin(2 * np.pi * (45 + 20 * np.exp(-t * 6)) * t) * np.exp(-t * 4)
    grit = lp(rng.standard_normal(n), 900) * np.exp(-t * 3) * 0.6
    return thud + grit


def scream():
    """여자 비명: 높이 치솟아 떨리다 꺾인다."""
    d = 1.3; n = int(d * SR); t = np.linspace(0, 1, n)
    f0 = 520 + 700 * np.clip(t * 4, 0, 1) - 300 * np.clip(t - 0.7, 0, 1) * 3
    f0 *= 1 + 0.03 * np.sin(2 * np.pi * 7 * t * d)
    s = voice(f0, [(1000, 160, 1.0), (1400, 200, 0.8), (2900, 300, 0.5)], bright=1.5, breath=0.25, rough=0.01)
    return s * env(n, 0.03, 0.35)


def weep(seed):
    """흐느낌: 짧게 들이쉬는 숨과 떨리는 낮은 울음이 몇 번."""
    r = np.random.default_rng(seed)
    parts = []
    for i in range(r.integers(3, 5)):
        m = int(r.uniform(0.15, 0.3) * SR)
        parts.append(hp(lp(r.standard_normal(m), 5000), 1500) * np.hanning(m) * 0.4)   # 흑 하고 들이쉼
        L = r.uniform(0.4, 0.7); k = int(L * SR); tt = np.linspace(0, 1, k)
        f0 = r.uniform(300, 360) * (1 - 0.15 * tt) * (1 + 0.04 * np.sin(2 * np.pi * 6 * tt * L))
        parts.append(voice(f0, [(700, 140, 1.0), (1100, 160, 0.5), (2600, 300, 0.2)], bright=0.9, breath=0.3) * np.hanning(k) * 0.6)
        parts.append(np.zeros(int(r.uniform(0.1, 0.25) * SR)))
    return lp(np.concatenate(parts), 6000)


def screech(seed):
    """포포바와: 박쥐 울음을 낮고 거칠게 늘인 듯한 끽끽 소리."""
    r = np.random.default_rng(seed)
    parts = []
    for i in range(r.integers(2, 4)):
        L = r.uniform(0.18, 0.3); k = int(L * SR); tt = np.linspace(0, 1, k)
        f0 = r.uniform(1100, 1500) * (1 + 0.5 * np.sin(np.pi * tt))
        parts.append(voice(f0, [(2400, 400, 1.0), (4200, 500, 0.6)], bright=1.8, breath=0.3, rough=0.04) * np.hanning(k))
        parts.append(np.zeros(int(r.uniform(0.04, 0.1) * SR)))
    return hp(np.concatenate(parts), 600)


def call(seed):
    """웬디고: 멀리서 사람이 '오오—이' 하고 부르는 것 같다가 끝이 비틀려 짐승 소리가 된다."""
    r = np.random.default_rng(seed)
    d = r.uniform(1.8, 2.3); n = int(d * SR); t = np.linspace(0, 1, n)
    f0 = r.uniform(170, 200) * (1 + 0.35 * np.sin(np.pi * np.clip(t * 1.4, 0, 1)) - 0.5 * np.clip(t - 0.75, 0, 1) * 4)
    form = [(450, 100, 1.0), (850, 120, 0.4), (2500, 300, 0.1)]
    s = voice(f0, form, bright=0.9, breath=0.2, rough=0.0)
    late = voice(f0 * 0.5, form, bright=0.7, breath=0.3, rough=0.08) * np.clip((t - 0.7) * 4, 0, 1)
    s = s * (1 - 0.6 * np.clip((t - 0.7) * 4, 0, 1)) + late
    s *= env(n, 0.2, 0.5)
    # 멀리서 들리는 울림
    ir = rng.standard_normal(int(1.5 * SR)) * np.exp(-np.linspace(0, 5, int(1.5 * SR)))
    wet = np.convolve(s, lp(ir, 3000))[:n + int(1.5 * SR)] / 60
    out = np.zeros(len(wet)); out[:n] += s * 0.6; out += wet
    return lp(out, 4000)


def laugh(seed):
    """구미호: 낮고 부드럽게 '호호호…' 웃는 여인, 끝으로 갈수록 음이 내려가며 숨이 섞인다."""
    r = np.random.default_rng(seed)
    parts = []
    base = r.uniform(430, 500)
    for i in range(r.integers(3, 5)):
        L = r.uniform(0.16, 0.22); k = int(L * SR); tt = np.linspace(0, 1, k)
        f0 = base * (1 - 0.07 * i) * (1 + 0.12 * np.sin(np.pi * tt))
        parts.append(voice(f0, [(700, 120, 1.0), (1150, 150, 0.6), (2800, 300, 0.2)], bright=1.0, breath=0.45) * np.hanning(k))
        parts.append(np.zeros(int(r.uniform(0.07, 0.13) * SR)))
    return lp(np.concatenate(parts), 7000)


def cry():
    """구미호: 여우가 '캬아악' 하고 울며 본모습을 드러낸다: 높이 치솟았다 떨리며 꺾인다."""
    d = 0.95; n = int(d * SR); t = np.linspace(0, 1, n)
    f0 = 700 + 800 * np.clip(t * 3, 0, 1) - 500 * np.clip(t - 0.6, 0, 1) * 2.5
    f0 *= 1 + 0.04 * np.sin(2 * np.pi * 9 * t * d)
    s = voice(f0, [(1300, 220, 1.0), (2400, 300, 0.7), (3600, 400, 0.4)], bright=1.6, breath=0.2, rough=0.05)
    return s * env(n, 0.03, 0.3)


if __name__ == "__main__":
    save("gusnsae_whisper1", whisper(1)); save("gusnsae_whisper2", whisper(2))
    save("nurikabe_rumble", rumble())
    save("egg_ghost_scream", scream())
    save("egg_ghost_weep1", weep(3)); save("egg_ghost_weep2", weep(4))
    save("popobawa_screech1", screech(5)); save("popobawa_screech2", screech(6))
    save("wendigo_call1", call(7)); save("wendigo_call2", call(8))
    save("gumiho_laugh1", laugh(9)); save("gumiho_laugh2", laugh(10))
    save("gumiho_cry", cry())
