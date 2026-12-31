# Moves one phone port's game code INSIDE the one app (D:\oasis-jak-android), step "code" of jak\HANDOFF.md "HOW A PORT MOVES INSIDE" (2026-12-30).
# use: python -I port-inside-code.py <id> <old project folder> <index in LauncherActivity.PORTS>      e.g. kh D:/oasis-kh-android 3
# Copies the .kt files (not the old launcher / data setup pages), points their folders at files/ports/<id>, copies the library and icon, adds the game screen to the manifest
# in its own process, and writes the old app's label into INSIDE_NAME. Stops (assert) instead of guessing when a line it expects is not there.
import sys, os, re, shutil, glob
pid, old, idx = sys.argv[1], sys.argv[2], int(sys.argv[3])
hub = 'D:/oasis-jak-android/app'
src = f'{old}/app/src/main/java/com/oasis/{pid}'
dst = f'{hub}/src/ports/java/com/oasis/{pid}'; os.makedirs(dst, exist_ok=True)
skip = {'LauncherActivity.kt', 'DataSetup.kt', 'FastInstall.kt', 'TitleActivity.kt'}
for f in sorted(os.listdir(src)):
    if f in skip or not f.endswith('.kt'): continue
    s = open(f'{src}/{f}', encoding='utf-8').read()
    if f == 'Settings.kt':
        a = 'fun dir(c: Context): File = c.getExternalFilesDir(null)!!'
        assert s.count(a) == 1, 'Settings.dir'
        s = s.replace(a, f'// INSIDE THE ONE APP (jak\\\\ONE-APP-PLAN.md stage 2): this game\'s own folder in the hub app\n    fun dir(c: Context): File = File(c.getExternalFilesDir(null)!!, "ports/{pid}").apply {{ mkdirs() }}')
        s = s.replace('c.filesDir', f'File(c.filesDir, "ports/{pid}")')
    if f == 'GameActivity.kt':
        a = 'val dir = getExternalFilesDir(null)!!'
        assert s.count(a) == 1, 'GameActivity dir'
        s = s.replace(a, 'val dir = Settings.dir(this)   // inside the one app: its own folder')
    assert 'getExternalFilesDir' not in s.replace('File(c.getExternalFilesDir(null)!!, "ports/', ''), f + ' has another getExternalFilesDir'
    left = [l for l in s.splitlines() if re.search(r'\bfilesDir\b', l) and 'ports/' not in l]
    assert not left, f + ' has another filesDir: ' + left[0][:120]
    open(f'{dst}/{f}', 'w', encoding='utf-8', newline='\n').write(s)
    print('code', f)
libs = glob.glob(f'{old}/app/src/main/jniLibs/arm64-v8a/*.so')
for l in libs:
    shutil.copy2(l, f'{hub}/src/ports-jni/arm64-v8a/'); print('lib', os.path.basename(l), os.path.getsize(l) // 1048576, 'MB')
ic = glob.glob(f'{old}/app/src/main/res/mipmap-*/ic_launcher.png'); assert ic, 'icon'
os.makedirs(f'{hub}/src/next/assets/ports', exist_ok=True); shutil.copy2(sorted(ic)[-1], f'{hub}/src/next/assets/ports/{pid}.png')
om = open(f'{old}/app/src/main/AndroidManifest.xml', encoding='utf-8').read()
label = re.search(r'<application[^>]*android:label="([^"]+)"', om).group(1)
if label.startswith('@string/'):
    st = open(f'{old}/app/src/main/res/values/strings.xml', encoding='utf-8').read()
    label = re.search(r'name="%s">([^<]+)<' % label[8:], st).group(1)
print('label', label)
m = f'{hub}/src/next/AndroidManifest.xml'; s = open(m, encoding='utf-8').read()
if f'com.oasis.{pid}.GameActivity' not in s:
    s = s.replace('    </application>', f'''        <activity android:name="com.oasis.{pid}.GameActivity" android:exported="true" android:screenOrientation="sensorLandscape" android:launchMode="singleTask" android:process=":{pid}"
            android:configChanges="orientation|screenSize|screenLayout|keyboard|keyboardHidden|navigation|uiMode|density|smallestScreenSize" />
    </application>''')
    open(m, 'w', encoding='utf-8', newline='\n').write(s)
j = f'{hub}/src/main/java/com/oasis/jak/LauncherActivity.java'; s = open(j, encoding='utf-8').read()
mm = re.search(r'INSIDE_NAME = \{([^}]*)\};', s); names = [x.strip() for x in mm.group(1).split(',')]
names[idx] = '"%s"' % label
s = s.replace(mm.group(0), 'INSIDE_NAME = {' + ', '.join(names) + '};'); open(j, 'w', encoding='utf-8', newline='\n').write(s)
print('done', pid)
