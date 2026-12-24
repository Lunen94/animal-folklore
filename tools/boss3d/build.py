"""python3 tools/boss3d/build.py : 네 보스의 텍스처·빛 그림·NorseBossGeo.java 를 만든다."""
import surtr, hel, jorm, nid
from lib import write_java
ms = [x.build() for x in (surtr, hel, jorm, nid)]
for m in ms: m.save()
write_java(ms)
