#!/bin/bash
# 크기 비교 그림용 모델 렌더 (게임과 무관). 결과: sizechart.zip, sizechart.log
./gradlew writeRuntimeClasspath > gradle-cp.log 2>&1
CP=$(cat build/runtime-classpath.txt 2>/dev/null)
if [ -z "$CP" ]; then   # 예비: 컴파일된 클래스 + 그래들 캐시의 모든 라이브러리
  CP="build/classes/java/main:build/resources/main"
  for j in $(find ~/.gradle/caches/modules-2 -name "*.jar" | grep -v -- "-sources" | grep -v -- "-javadoc"); do CP="$CP:$j"; done
fi
MC=""
for j in $(find build ~/.gradle -name "*.jar" 2>/dev/null | grep -E "neoforge-[0-9.]+(-[a-z]+)?-merged|minecraft-merged|neoforge-[0-9.]+.*\.jar" | grep -v sources); do
  if unzip -l "$j" 2>/dev/null | grep -q "net/minecraft/client/model/geom/ModelPart.class"; then MC="$MC:$j"; fi
done
# 클라이언트 자원(스티브 텍스처)이 든 jar
for j in $(find ~/.gradle -name "*client*.jar" 2>/dev/null | head -20); do
  if unzip -l "$j" 2>/dev/null | grep -q "textures/entity/player/wide/steve.png"; then MC="$MC:$j"; break; fi
done
echo "MC=$MC" > sizechart.log
tail -5 gradle-cp.log >> sizechart.log; echo "CP length ${#CP}" >> sizechart.log
mkdir -p build/sizechart sizechart_out
javac -nowarn -encoding UTF-8 -d build/sizechart -cp "$CP$MC" tools/sizechart/SizeChart.java >> sizechart.log 2>&1 || { echo "javac failed" >> sizechart.log; exit 0; }
java -Djava.awt.headless=true -cp "build/sizechart:$CP$MC" SizeChart src/main/resources/assets/animalfolklore/textures/entity sizechart_out >> sizechart.log 2>&1
(cd sizechart_out && zip -q ../sizechart.zip *)
# 등 날개 장식 오프라인 렌더 (진짜 모델 클래스, 게임 화면 아님). 결과: wingshots.zip, wingshots.log
mkdir -p build/wingshots wingshots_out
if javac -nowarn -encoding UTF-8 -d build/wingshots -cp "$CP$MC" tools/wingshots/WingShots.java > wingshots.log 2>&1; then
  java -Djava.awt.headless=true -cp "build/wingshots:$CP$MC" WingShots src/main/resources/assets/animalfolklore/textures/entity wingshots_out >> wingshots.log 2>&1
  (cd wingshots_out && zip -q ../wingshots.zip *)
else echo "javac failed" >> wingshots.log; fi
