#!/bin/bash
# Step "data" + "test" of moving a phone port INSIDE the one app (jak\HANDOFF.md, 2026-12-30). use: port-inside-data.sh <id> [copy|test|remove]
# copy: the old app's files (outside and inside folders, settings) -> the hub's files/ports/<id>, every folder made AS THE APP (run-as; a shell-made folder is unreadable to it),
#       checksum lists compared. test: starts the game inside the hub, muted, 35 s, process list + guarded picture. remove: keeps the old APK on the PC, then uninstalls the old app.
export MSYS_NO_PATHCONV=1 ANDROID_SERIAL=RFGL332KEHN; ADB=/d/oasis-tools/android/sdk/platform-tools/adb.exe
ID=$1; OLD=com.oasis.$ID; HUB=com.oasis.jak.next
SO=/storage/emulated/0/Android/data/$OLD/files; DO=/storage/emulated/0/Android/data/$HUB/files/ports/$ID
front() { $ADB shell "dumpsys activity activities | grep topResumedActivity" | grep -q "sec.android.app.launcher\|$HUB"; }
case "$2" in
copy)
  [ -n "$($ADB shell pidof $OLD $OLD:game | tr -d '\r')" ] && { echo "his copy of $ID is running: not touched"; exit 1; }
  $ADB shell "am force-stop $HUB"
  echo "free before: $($ADB shell "df -h /storage/emulated/0 | tail -1" | tr -s ' ' | cut -d' ' -f4)  old outside: $($ADB shell "du -sm $SO | cut -f1" | tr -d '\r') MB  old inside: $($ADB shell "run-as $OLD du -sm files | cut -f1" | tr -d '\r') MB"
  $ADB shell "run-as $HUB mkdir -p $DO; run-as $HUB mkdir -p files/ports/$ID"
  T0=$(date +%s)
  $ADB exec-out "cd $SO && tar cf - ." | $ADB exec-in run-as $HUB sh -c "cd $DO && tar xf -"
  $ADB exec-out run-as $OLD sh -c "cd files && tar cf - ." | $ADB exec-in run-as $HUB sh -c "cd files/ports/$ID && tar xf -"
  for x in $($ADB shell "run-as $OLD ls shared_prefs" | tr -d '\r' | grep -v "WebView\|ActivityThread"); do $ADB exec-out run-as $OLD cat shared_prefs/$x | $ADB exec-in run-as $HUB sh -c "cat > shared_prefs/$x"; echo "settings $x"; done
  echo "copy took $(( $(date +%s)-T0 )) s"
  a=$($ADB shell "cd $SO && find . -type f | sort | xargs md5sum | md5sum" | cut -c1-16); b=$($ADB shell "run-as $HUB sh -c 'cd $DO && find . -type f | sort | xargs md5sum | md5sum'" | cut -c1-16)
  c=$($ADB shell "run-as $OLD sh -c 'cd files && find . -type f | sort | xargs md5sum | md5sum'" | cut -c1-16); d=$($ADB shell "run-as $HUB sh -c 'cd files/ports/$ID && find . -type f | sort | xargs md5sum | md5sum'" | cut -c1-16)
  echo "outside files: $([ "$a" = "$b" ] && echo SAME || echo DIFFERENT $a $b)   inside files: $([ "$c" = "$d" ] && echo SAME || echo DIFFERENT $c $d)" ;;
test)
  front || { echo "phone in use: not started"; exit 1; }
  $ADB shell "am force-stop $HUB"; $ADB logcat -c
  $ADB shell "am start -n $HUB/com.oasis.$ID.GameActivity --ez mute true --es env PS2_VOLUME=0" >/dev/null 2>&1; sleep ${3:-35}
  echo "procs: $($ADB shell 'ps -A -o NAME | grep com.oasis' | tr -d '\r' | tr '\n' ' ')"
  bash /d/oasis-tools/android/nx.sh shot inside-$ID
  $ADB logcat -d 2>/dev/null | grep -i "port ended\|FATAL EXCEPTION\|UnsatisfiedLink" | tail -3 | cut -c40-200
  P=$($ADB shell "dumpsys activity processes | grep -m1 'ProcessRecord{.*$HUB:$ID'" | grep -o ' [0-9]*:com' | tr -dc 0-9); [ -n "$P" ] && $ADB shell "dumpsys meminfo $P | grep -e 'TOTAL PSS'" | tr -s ' ' | tr -d '\r' | cut -c1-30
  $ADB shell "am force-stop $HUB" ;;
remove)
  [ -n "$($ADB shell pidof $OLD $OLD:game | tr -d '\r')" ] && { echo "his copy of $ID is running: not removed"; exit 1; }
  B=D:/oasis-backup/phone-saves/s26-20261230/$ID; mkdir -p /d/oasis-backup/phone-saves/s26-20261230/$ID
  A=$($ADB shell "pm path $OLD" | tr -d '\r' | head -1 | sed 's/package://'); $ADB pull -q "$A" "$B/old-app-$ID.apk" >/dev/null 2>&1
  [ -s /d/oasis-backup/phone-saves/s26-20261230/$ID/old-app-$ID.apk ] || { echo "old APK not saved: not removed"; exit 1; }
  ls -la /d/oasis-backup/phone-saves/s26-20261230/$ID/old-app-$ID.apk | cut -c24-
  $ADB uninstall $OLD | tail -1; echo "free after: $($ADB shell "df -h /storage/emulated/0 | tail -1" | tr -s ' ' | cut -d' ' -f4)" ;;
esac
