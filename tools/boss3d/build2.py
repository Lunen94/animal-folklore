"""새 보스 모델 (2026-12-24 두 번째 묶음): 텍스처·빛나는 그림·client/geo/*Geo.java. 실행: python3 tools/boss3d/build2.py [이름…]"""
import sys, re, os
from rig import *
import tiger, beasts, beasts2, serpents, birds, deep, humans, folk, vermin, early, early2, early3, early4
def raiju_geo(m):
    write_geo(m, None, "라이주 (족제비·늑대)"); p = os.path.join(GEODIR, "RaijuGeo.java"); s = open(p).read(); f = lambda R: "{%sf, %sf, %sf, %sf}" % (R.f["ha"], R.f["rz"], R.h["ha"], R.h["rz"])
    open(p, "w").write(s.replace("\n    public static LayerDefinition layer()", "    /** 앞·뒤 발의 {발 높이, 발이 놓이는 앞뒤 자리}: 족제비, 늑대. */\n    public static final float[] RIG_W = %s, RIG_F = %s;\n\n    public static LayerDefinition layer()" % (f(beasts2.WEASEL), f(beasts2.RWOLF)), 1))
JOBS = {"white_tiger": lambda: (tiger.build(), tiger.RIG, "백호"), "raiju": lambda: (beasts2.raiju(), None, "라이주"), "taotie": lambda: (beasts2.taotie(), beasts2.TAOTIE, "도철"), "qilin": lambda: (beasts2.qilin(), beasts2.QILIN, "기린"),
        **{k: (lambda f=f, R=R, k=k: (f(), R, k)) for k, (f, R) in beasts.ALL.items()},
        "azure_dragon": lambda: (serpents.dragon(), None, "청룡·신룡"), "imugi": lambda: (serpents.imugi(), None, "이무기"), "vermilion_bird": lambda: (birds.vermilion(), None, "주작"), "bifang": lambda: (birds.bifang(), None, "필방"),
        "black_tortoise": lambda: (deep.tortoise(), deep.TORT, "현무"), "kraken": lambda: (deep.kraken(), None, "크라켄"), "aspidochelone": lambda: (deep.aspido(), None, "아스피도켈론"), "fafnir": lambda: (deep.fafnir(), deep.FAF, "파프니르"),
        **{k: (lambda f=f, k=k: (f(), None, k)) for k, f in {**humans.ALL, **folk.ALL, **vermin.ALL, **early.ALL, **early2.ALL, **early3.ALL, **early4.ALL}.items()}}
def run(n):
    m, R, doc = JOBS[n](); R = early2.HYENA if n == "ghoul" else early3.RAT if n == "fire_rat" else early4.RIGS.get(n, R); m.save()
    if n == "raiju": raiju_geo(m)
    else: write_geo(m, R, doc)
    if n == "qilin": [beasts2.qilin(k).save() for k in ("qilin_golden", "qilin_frost")]
    if n == "azure_dragon": serpents.dragon("divine_dragon").save(); Image.fromarray(m.storm).save(os.path.join(TEXDIR, "azure_dragon_storm_glow.png"))
    if n == "kappa": early2.kappa(True).save()
    if n == "draugr": early2.draugr(True).save()
    if n == "redcap": early.redcap(True).save()
    if n == "haetae": beasts.haetae(True).save()
if __name__ == "__main__":
    for n in sys.argv[1:] or JOBS: run(n)
