# backup-stage.py   Makes D:\oasis-backup\phone-ports: the copy of OUR phone-port work that goes to his PRIVATE GitHub repo (his word
# 2026-12-25: "you can upload and mark private only seeable by me ... if i ever loss my phone or break it i dont loss antything").
# ALLOW-LIST, not a block-list: only text sources of ours are copied (by extension), and whole kinds of folders are never entered.
# NEVER in the copy: disc files, packs, saves and cards, boot films, pictures and sounds from the games, APKs and .so/.a libraries (they
# hold each game's program translated from his disc), generated game code, the Android SDK, build folders, keys (apikeynvida.txt, *.jks,
# local.properties). Prints what it copied per source and any file it refused for looking like a secret.
import os, shutil, re, sys
OUT = 'D:/oasis-backup/phone-ports'
EXT = {'.kt', '.kts', '.java', '.cpp', '.hpp', '.h', '.c', '.sh', '.py', '.ps1', '.cmd', '.bat', '.md', '.txt', '.html', '.js', '.css', '.xml',
       '.gradle', '.json', '.cmake', '.tsv', '.pro', '.toml'}
SKIPDIR = {'build', '.gradle', '.cxx', '.idea', 'jnilibs', 'sdk', 'gradle-home', 'shots', 'boot', 'packs', 'cards', 'card-backups', 'quick', 'states',
           'generated', 'node_modules', 'jdk17', 'logs', 'tasks', '.git', '__pycache__', '.phone-lock', 'obj', 'libs'}
SKIPNAME = re.compile(r'(apikey|secret|token|password|keystore|local\.properties|\.jks$|\.pem$|\.key$)', re.I)
SECRET = re.compile(r'(nvapi-[A-Za-z0-9_\-]{20,}|ghp_[A-Za-z0-9]{20,}|github_pat_[A-Za-z0-9_]{20,}|sk-[A-Za-z0-9]{20,}|AKIA[0-9A-Z]{16}|-----BEGIN [A-Z ]*PRIVATE KEY-----)')
MAX = 2 << 20   # a source file of ours is never 2 MB; bigger text is a dump or a log
SRC = [('apps/' + g, 'D:/oasis-%s-android' % g) for g in ('gow', 'sly3', 'sotc', 'okami', 'hp5', 'gta3', 'simpsons', 'ffx', 'kh', 'deadlocked', 'hp3', 'jak', 'tak')]   # all of them again, his word 2026-12-25 ("pack all apk")
SRC += [('tools', 'D:/oasis-tools/android'), ('notes/ps2-android', 'ps2-android')]
# 2026-12-31: the one app (all 12 ports inside the OpenGOAL launcher app, D:/oasis-jak-android) - its notes are the top-level .md files of projects\jak (that folder also holds source trees: not walked)
JAKNOTES = [f for f in os.listdir('jak') if f.endswith('.md')] if os.path.isdir('jak') else []
if os.path.isdir(OUT):
    for n in os.listdir(OUT):
        if n in ('.git', 'apks'): continue   # apks = the built apps for HIS OWN other phones (his word 2026-12-25), copied in per proven build
        p = os.path.join(OUT, n)
        shutil.rmtree(p) if os.path.isdir(p) else os.remove(p)
total = 0
for name, src in SRC:
    if not os.path.isdir(src): print('%-22s (no such folder)' % name); continue
    n = b = 0
    for root, dirs, files in os.walk(src):
        dirs[:] = [d for d in dirs if d.lower() not in SKIPDIR and not d.lower().endswith('-frames') and not d.lower().endswith('-sounds')
                   and not d.lower().startswith('cross-') and not d.lower().startswith('port-probe')]
        for f in files:
            p = os.path.join(root, f)
            if os.path.splitext(f)[1].lower() not in EXT and f != 'CMakeLists.txt': continue
            if SKIPNAME.search(f): print('  refused (name):', p); continue
            if os.path.getsize(p) > MAX: continue
            try: text = open(p, encoding='utf-8', errors='replace').read()
            except OSError: continue
            if SECRET.search(text): print('  refused (looks like a key inside):', p); continue
            if 'base64,' in text and len(text) > 60000: continue   # a page with pictures or sound built into it (mock-ups carry game pictures that way)
            d = os.path.join(OUT, name, os.path.relpath(p, src)); os.makedirs(os.path.dirname(d), exist_ok=True); shutil.copyfile(p, d); n += 1; b += os.path.getsize(p)
    total += b; print('%-22s %5d files %7.1f MB' % (name, n, b / 1048576))
os.makedirs(os.path.join(OUT, 'notes/jak'), exist_ok=True)
for f in JAKNOTES:
    t = open('jak/' + f, encoding='utf-8', errors='replace').read()
    if not SECRET.search(t) and len(t) < MAX: shutil.copyfile('jak/' + f, os.path.join(OUT, 'notes/jak', f))
print('notes/jak %d files' % len(JAKNOTES))
open(os.path.join(OUT, 'README.md'), 'w', encoding='utf-8', newline='\n').write(
 '# Phone ports (private backup)\n\nOur own code only: the Android apps (Kotlin, native glue, launcher pages), the build and test tools, and the notes.\n'
 'Nothing of any game is here: no disc files, data packs, saves, pictures, sound, films, APKs or compiled libraries.\n'
 'To build an app again you need the PC port tree and your own disc (see notes/ps2-android/HANDOFF.md).\n\nMade by tools/tools-py/backup-stage.py.\n')
open(os.path.join(OUT, '.gitignore'), 'w', encoding='utf-8', newline='\n').write('*.so\n*.a\n*.iso\n*.ps2\n*.mp4\n*.wav\n*.png\n*.jpg\n*.state\n*.jks\nlocal.properties\nbuild/\n')
print('total %.1f MB -> %s' % (total / 1048576, OUT))
