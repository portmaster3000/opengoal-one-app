plugins { id("com.android.application") }

// The native library (libmain.so and its libraries) is built apart by CMake in D:\jak-android\build and
// copied, stripped, into src/main/jniLibs by D:\oasis-tools\android\build-jak.sh: Gradle only packages it.
android {
    namespace = "com.oasis.jak"
    compileSdk = 37
    defaultConfig {
        applicationId = "com.oasis.jak"
        minSdk = 28  // his S8 Active: Android 9 (2026-12-23)
        targetSdk = 37
        versionCode = 94
        versionName = "0.1"
        ndk { abiFilters += "arm64-v8a" }
    }
    // "next" (2026-12-30): the app built from OpenGOAL v0.4.3 (D:\\jak-android\\build-043), installed BESIDE the working app as com.oasis.jak.next, so his
    // installed Jak 1 / II / 3 (built for the v0.3.9 engine) are never touched. Its libraries come from src/next-jni, its name from src/next/res. Build: build-jak-next.sh.
    buildTypes {
        getByName("debug") { isJniDebuggable = false }
        create("next") { initWith(getByName("debug")); applicationIdSuffix = ".next"; versionNameSuffix = "-043"; signingConfig = signingConfigs.getByName("debug"); matchingFallbacks += "debug" }
    }
    sourceSets { getByName("next") { jniLibs.setSrcDirs(listOf("src/next-jni", "src/ports-jni")); java.srcDir("src/ports/java"); kotlin.srcDir("src/ports/java") }; getByName("main") { if (gradle.startParameter.taskNames.any { it.contains("Next") }) java.setSrcDirs(listOf("src/main/java", "src/next-java")) else java.setSrcDirs(listOf("src/main/java", "src/sdl-039")); if (gradle.startParameter.taskNames.any { it.contains("Next") }) jniLibs.setSrcDirs(listOf<String>()) } }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    packaging { jniLibs { useLegacyPackaging = true; keepDebugSymbols += "**/*.so" } }
}
