#!/bin/bash
# 진짜 클라이언트를 가상 화면(Xvfb)에서 띄워 인벤토리 화면을 찍는다 (개발 확인용, 게임에는 들어가지 않는다).
# 서버를 따로 조용한 평지로 띄우고 붙는다. 찍는 순서는 dev/ClientShots.java.
exec > clientshots.log 2>&1
sudo apt-get install -y -q xvfb imagemagick libgl1-mesa-dri libglx-mesa0 >/dev/null 2>&1
rm -rf run/shots run/shotworld
cat > run/server.properties <<P
online-mode=false
level-name=shotworld
level-type=minecraft\:flat
generate-structures=false
difficulty=peaceful
gamemode=survival
spawn-protection=0
max-tick-time=-1
P
cat > run/options.txt <<P
version:4000
lang:ko_kr
guiScale:2
onboardAccessibility:false
skipMultiplayerWarning:true
joinedFirstServer:true
tutorialStep:none
narrator:0
pauseOnLostFocus:false
renderDistance:3
simulationDistance:5
soundCategory_master:0.0
maxFps:20
P
./gradlew runServer --no-daemon > shotserver.log 2>&1 &
for i in $(seq 1 60); do sleep 3; grep -q "Done (" shotserver.log && break; done
Xvfb :77 -screen 0 1708x960x24 +extension GLX > /dev/null 2>&1 &
sleep 2
DISPLAY=:77 LIBGL_ALWAYS_SOFTWARE=1 timeout 420 ./gradlew runClient -Pshots --no-daemon > shotclient.log 2>&1 &
for i in $(seq 1 130); do sleep 3; grep -q "SHOTS done\|BUILD FAILED\|crash report" shotclient.log && break; done
mkdir -p run/shots; DISPLAY=:77 import -window root run/shots/last.png || true
pkill -f java || true
grep -nE "SHOTS|ERROR|Exception|FAILED|crash" shotclient.log | head -60
tail -60 shotclient.log
(cd run/shots && zip -q ../../clientshots.zip *.png)
