#!/bin/bash
# Plays by itself in the real game, without a screen, and takes pictures. Run by hand: Actions > client-check.
export LIBGL_ALWAYS_SOFTWARE=1 DISPLAY=:99 ALSOFT_DRIVERS=null
Xvfb :99 -screen 0 1280x720x24 >/dev/null 2>&1 & sleep 2
trap "pkill Xvfb; true" EXIT
mkdir -p run/mods shots; rm -f run/pad-*
curl -sSLo run/mods/fabric-api.jar "https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/0.116.4%2B1.21.1/fabric-api-0.116.4%2B1.21.1.jar"
# Encore Edition too, if its newest version can be had
J=$(curl -fsSL https://api.github.com/repos/MyloTheMaker/Rhythm-Mod/releases/latest 2>/dev/null | grep -o 'https://[^"]*\.jar' | grep -v sources | head -1)
[ -n "$J" ] && curl -fsSLo run/mods/encore.jar "$J" && echo "with Encore: $J" || echo "without Encore"
printf 'version:3955\nonboardAccessibility:false\nnarrator:0\npauseOnLostFocus:false\ntutorialStep:none\nskipMultiplayerWarning:true\nguiScale:2\nsoundCategory_master:0.5\nmaxFps:60\n' > run/options.txt
sudo modprobe uinput 2>/dev/null || { sudo apt-get install -y -qq linux-modules-extra-$(uname -r) >/dev/null 2>&1; sudo modprobe uinput; }
sudo python3 tools/ci/pad.py "$PWD/run" > pad.log 2>&1 &
./gradlew -q wiiMod --no-daemon
timeout 780 ./gradlew packedClient -Pdemo --no-daemon > client.log 2>&1
cp run/screenshots/*.png shots/; (cd shots && mogrify -format jpg -quality 84 *.png && rm *.png)
cat pad.log; grep -E "CHECK|Padventure|padventure|Exception" client.log | cut -c1-400 | tail -60
grep -q "CHECK finished" client.log && ! grep -qE "CHECK failed|stumbled|No sound" client.log
