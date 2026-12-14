#!/bin/bash
# 빌드 뒤 마인크래프트 클래스 시그니처를 probe.txt로 뽑는다 (코드 작성 참고용, 게임에는 영향 없음).
# 클래스 목록은 tools/probe/classes.txt (한 줄에 하나, 점 표기).
OUT=probe.txt
: > $OUT
JAR=$(find build ~/.gradle -name "*.jar" 2>/dev/null | grep -E "neoforge-[0-9.]+(-[a-z]+)?-merged|minecraft-merged|neoforge-[0-9.]+.*\.jar" | grep -v sources | head -20)
echo "== candidate jars" >> $OUT; echo "$JAR" >> $OUT
CP=""
for j in $JAR; do CP="$CP:$j"; done
for j in $JAR; do
  if unzip -l "$j" 2>/dev/null | grep -q "net/minecraft/world/entity/Mob.class"; then MC=$j; fi
done
echo "== mc jar: $MC" >> $OUT
if [ -n "$MC" ]; then
  if [ -f tools/probe/grep.txt ]; then
    while read pat; do [ -z "$pat" ] && continue; echo "== list $pat" >> $OUT; unzip -l "$MC" | awk '{print $4}' | grep -E "$pat" | grep -v '\$' >> $OUT; done < tools/probe/grep.txt
  fi
  while read c; do [ -z "$c" ] && continue; echo "== javap $c" >> $OUT; javap -cp "$MC$CP" -p "$c" >> $OUT 2>&1; done < tools/probe/classes.txt
fi
# 메서드 바이트코드 (tools/probe/code.txt: "클래스 메서드이름" 한 줄씩)
if [ -n "$MC" ] && [ -f tools/probe/code.txt ]; then
  while read c m; do [ -z "$c" ] && continue; echo "== code $c $m" >> $OUT
    javap -c -p -cp "$MC$CP" "$c" 2>/dev/null | awk -v m="$m" 'index($0, " " m "(") && /\(/ {p=1} p {print} p && /^$/ {p=0}' | head -200 >> $OUT
  done < tools/probe/code.txt
fi
# Curios 기본 장신구 칸 정의 (data/curios/curios/slots·entities)
CJ=$(find ~/.gradle build -name "curios-neoforge-*.jar" 2>/dev/null | grep -v -E "api|sources" | head -1)
echo "== curios jar: $CJ" >> $OUT
if [ -n "$CJ" ]; then
  for f in $(unzip -l "$CJ" | awk '{print $4}' | grep -E "^data/.*/curios/(slots|entities)/.*\.json$"); do
    echo "== curios $f" >> $OUT; unzip -p "$CJ" "$f" | tr -d '\n' >> $OUT; echo >> $OUT
  done
fi
