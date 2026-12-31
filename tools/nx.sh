#!/bin/bash
# nx.sh shot <name> | tap <x> <y> : only while OUR test app (com.oasis.jak.next) is in front; otherwise nothing is sent or captured (exit 3)
export MSYS_NO_PATHCONV=1 ANDROID_SERIAL=RFGL332KEHN; ADB=/d/oasis-tools/android/sdk/platform-tools/adb.exe; SP="C:/Users/dusti/AppData/Local/Temp/claude/s/883102954981/scratchpad"
$ADB shell "dumpsys activity activities | grep -e topResumedActivity" | tr -d '\r' | grep -q "com.oasis.jak.next/" || { echo "NOT IN FRONT"; exit 3; }
if [ "$1" = tap ]; then $ADB shell input tap $2 $3; else $ADB exec-out screencap -p > "$SP/$2.png"; /d/oasis-tools/ffmpeg/ffmpeg-9.1-essentials_build/bin/ffmpeg.exe -v error -y -i "$SP/$2.png" -vf scale=1170:-1 "$SP/$2.jpg"; rm -f "$SP/$2.png"; fi
