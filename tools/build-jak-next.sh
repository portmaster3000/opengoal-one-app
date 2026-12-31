#!/bin/bash
# Builds the Jak app (D:\oasis-jak-android): the engine library by CMake/ninja in D:\jak-android\build (target "main"), every .so stripped into
# jniLibs with Android's shared C++ library, then the APK by Gradle. Log: D:\oasis-tools\android\logs\jak-app-N.log (N = first argument).
unset MSYS_NO_PATHCONV   # set by the phone scripts, it makes "cmd //c" open a prompt and build nothing (app 57, 2026-12-25)
export JAVA_HOME="D:/oasis-tools/android/jdk17/jdk-17.0.21.1+2"; export ANDROID_HOME="D:/oasis-tools/android/sdk"; export ANDROID_SDK_ROOT="$ANDROID_HOME"
export GRADLE_USER_HOME="D:/oasis-tools/android/gradle-home"; export PATH="$JAVA_HOME/bin:$PATH"
T=/d/oasis-tools/android; L=$T/logs/jak-next-${1:-1}.log; R=$T/sdk/ndk/29.0.14206865/toolchains/llvm/prebuilt/windows-x86_64
cmd //c "start /b /belownormal /wait D:\oasis-tools\android\sdk\cmake\3.31.6\bin\ninja.exe -C D:\jak-android\build-043 main" > $L 2>&1 || { grep -E "error:|undefined symbol" $L | head -20 | cut -c1-240; exit 1; }
# the NDK's clang crashes now and then on this PC (0xC0000005, 2026-12-30) and "start /wait" does not pass ninja's failure on: read the log, try once more, else stop
if grep -q "^FAILED:\|ninja: build stopped" $L; then cmd //c "start /b /belownormal /wait D:\oasis-tools\android\sdk\cmake\3.31.6\bin\ninja.exe -C D:\jak-android\build-043 main" > $L 2>&1; fi
if grep -q "^FAILED:\|ninja: build stopped" $L; then echo "ENGINE NOT BUILT, see $L"; exit 1; fi
J=/d/oasis-jak-android/app/src/next-jni/arm64-v8a; rm -f $J/*.so
for f in $(find /d/jak-android/build-043 -name "*.so" | grep -v "/CMakeFiles/\|libcompiler\|libZydis\|libdecomp\|libxdelta3"); do "$R/bin/llvm-strip.exe" -o $J/$(basename $f) $f; done
cp "$R/sysroot/usr/lib/aarch64-linux-android/libc++_shared.so" $J/
cd /d/oasis-jak-android; cmd //c "start /b /belownormal /wait gradlew.bat :app:assembleNext --max-workers=4" >> $L 2>&1
grep -q "^ninja: \|^\[[0-9]*/" $L && grep -q "BUILD SUCCESSFUL" $L || { echo "NOT BUILT, see $L"; exit 1; }
grep -h "BUILD \|^e: \|error:" $L | sort -u | head -20 | cut -c1-240; find app/build/outputs -name "*.apk" 2>/dev/null | xargs -r ls -la | cut -c24-
