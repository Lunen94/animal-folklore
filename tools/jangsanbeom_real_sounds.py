# 사용자가 가져온 실제 소리(여자 울음·숨소리·공포 비명, Pixabay 무료 소리)를 잘라 장산범 소리로 다듬는다.
# 사용: python3 jangsanbeom_real_sounds.py <cry.mp3> <breath.mp3> <scream.mp3> <out_dir>
# 처리: 모노 44.1kHz → 구간 자르기 → 앞뒤 페이드 → (멀리서) 저역 차단·고역 감쇠·짧은 메아리 → 정규화 → ogg
import subprocess, sys
import numpy as np
from scipy.signal import butter, sosfilt

SR = 44100
cry_src, breath_src, scream_src, out = sys.argv[1:5]


def load(path):
    raw = subprocess.run(["ffmpeg", "-loglevel", "error", "-i", path, "-ac", "1", "-ar", str(SR), "-f", "f32le", "-"],
                         check=True, capture_output=True).stdout
    return np.frombuffer(raw, dtype=np.float32).astype(np.float64)


def hp(s, f): return sosfilt(butter(2, f, "hp", fs=SR, output="sos"), s)
def lp(s, f): return sosfilt(butter(2, f, "lp", fs=SR, output="sos"), s)


def cut(s, a, b, fade=0.08):
    seg = s[int(a * SR):int(b * SR)].copy()
    n = int(fade * SR)
    seg[:n] *= np.linspace(0, 1, n)
    seg[-n:] *= np.linspace(1, 0, n)
    return seg


def finish(sig, far=1.0, cutoff=3800):
    """far: 0이면 가까이, 1이면 숲 너머 (jangsanbeom_sounds.py의 finish와 같은 처리)."""
    sig = hp(sig, 120)
    if far > 0:
        sig = lp(sig, cutoff)
        o = np.zeros(len(sig) + int(0.6 * SR))
        o[:len(sig)] += sig
        for d, g in ((0.09, 0.22), (0.21, 0.13), (0.37, 0.07)):
            k = int(d * SR)
            o[k:k + len(sig)] += g * far * lp(sig, 2000)
        sig = o
    return sig / (np.abs(sig).max() + 1e-9) * 0.85


def save(name, sig):
    p = subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-f", "f32le", "-ar", str(SR), "-ac", "1", "-i", "-",
                        "-c:a", "libvorbis", "-q:a", "5", f"{out}/{name}.ogg"], input=sig.astype(np.float32).tobytes(), check=True)


cry = load(cry_src)
breath = load(breath_src)
scream = load(scream_src)
# 여자 울음: 흐느끼는 세 대목
save("real_cry1", finish(cut(cry, 3.6, 7.0)))
save("real_cry2", finish(cut(cry, 7.0, 10.6)))
save("real_cry3", finish(cut(cry, 11.5, 15.1)))
# 숨소리: 등 뒤 가까이서 (멀리 처리 약하게)
save("real_breath1", finish(cut(breath, 0.7, 3.2), far=0.3, cutoff=6000))
save("real_breath2", finish(cut(breath, 3.0, 7.6), far=0.3, cutoff=6000))
# 비명: 멀리서 한 번, 조금 낮게 한 번
save("real_scream1", finish(cut(scream, 0.0, 3.03, fade=0.03)))
low = subprocess.run(["ffmpeg", "-loglevel", "error", "-i", scream_src, "-ac", "1", "-af", f"asetrate={int(SR*0.88)},aresample={SR}",
                      "-f", "f32le", "-"], check=True, capture_output=True).stdout
save("real_scream2", finish(cut(np.frombuffer(low, dtype=np.float32).astype(np.float64), 0.0, 3.4, fade=0.03), cutoff=3000))
print("ok")
