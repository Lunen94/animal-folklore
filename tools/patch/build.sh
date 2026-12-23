unset JAVA_TOOL_OPTIONS _JAVA_OPTIONS
cd /home/claude/patch/v5; J=/home/claude/animal-folklore/src/main/java/com/example/animalfolklore
rm -rf stub new; mkdir stub new
javac -nowarn -proc:none -Xmaxerrs 40 -cp /opt/apache-maven-3.9.11/lib/jspecify-1.0.0.jar -d stub $(find stubsrc -name "*.java") 2>&1 | grep -E "error|errors" | head -${N:-30}
F="gear/DamageRules gear/ElementCycle gear/DivineGearEvents gear/MythicEvents gear/MythicGear gear/JormGear gear/LaevateinnItem gear/LaevateinnBlazeEffect gear/TierEnchant gear/QilinBoltEntity gear/QilinSpiritEntity gear/AzureStaff imugi/ImugiGearEvents norse/NorseItems item/TooltipItem craft/CelestialBowItem"
javac -proc:none --release 21 -Xmaxerrs ${M:-60} -cp stub:cur:/opt/apache-maven-3.9.11/lib/jspecify-1.0.0.jar -d new $(for f in $F; do echo $J/$f.java; done) 2>&1 | grep -A2 -E "error:|errors?$" | sed 's#/home/claude/animal-folklore/src/main/java/com/example/animalfolklore/##' | cut -c1-200
