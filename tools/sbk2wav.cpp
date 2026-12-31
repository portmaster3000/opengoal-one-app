// OASiS tool (2026-12-30): one sound of a game's own sound bank -> a wav file, made by the game's own sound player (no speaker involved).
// For the phone launcher's menu sounds: his order "add nav sounds files forom jak 3 to the opengoal menu". use: sbk2wav <bank.SBK> <out folder> <sound name>...
#include <cstdio>
#include <vector>
#include "common/util/FileUtil.h"
#include "player.h"

namespace oasis_feed { bool asleep() { return false; } }  // the game's "world asleep" switch lives in the game library; never asleep here

int main(int argc, char* argv[]) {
  if (argc < 4) { printf("use: sbk2wav bank.SBK outdir name...\n"); return 1; }
  setvbuf(stdout, nullptr, _IONBF, 0);
  printf("start\n");
  snd::Player player;
  printf("player up\n");
  player.DestroyCubeb();  // no live sound: this tool pulls the samples itself
  auto buf = file_util::read_binary_file(fs::path(argv[1]));
  printf("file read: %d bytes\n", (int)buf.size());
  auto bank = player.LoadBank(buf);
  printf("bank loaded\n");
  if (std::string(argv[3]) == "?") { player.DebugPrintAllSoundsInBank(bank); fflush(stdout); _exit(0); }   // list the bank's sound names
  for (int a = 3; a < argc; a++) {
    u32 h = player.PlaySoundByName(bank, nullptr, argv[a], 0x400, 0, 0, 0);
    if (!h) { printf("%s: NOT IN BANK\n", argv[a]); continue; }
    std::vector<snd::s16Output> out;
    snd::s16Output chunk[200];
    int quiet = 0;
    for (int t = 0; t < 240 * 6 && quiet < 24; t++) {   // at most 6 s; stops 0.1 s after the sound ended
      memset(chunk, 0, sizeof(chunk));
      player.TickOffline(chunk, 200);
      out.insert(out.end(), chunk, chunk + 200);
      quiet = player.SoundStillActive(h) ? 0 : quiet + 1;
    }
    std::string path = std::string(argv[2]) + "/" + argv[a] + ".wav";
    FILE* f = fopen(path.c_str(), "wb");
    u32 n = (u32)out.size() * 4, v;
    fwrite("RIFF", 1, 4, f); v = 36 + n; fwrite(&v, 4, 1, f); fwrite("WAVEfmt ", 1, 8, f);
    v = 16; fwrite(&v, 4, 1, f); u16 s = 1; fwrite(&s, 2, 1, f); s = 2; fwrite(&s, 2, 1, f);
    v = 48000; fwrite(&v, 4, 1, f); v = 48000 * 4; fwrite(&v, 4, 1, f); s = 4; fwrite(&s, 2, 1, f); s = 16; fwrite(&s, 2, 1, f);
    fwrite("data", 1, 4, f); fwrite(&n, 4, 1, f); fwrite(out.data(), 4, out.size(), f); fclose(f);
    printf("%s: %.2f s\n", argv[a], out.size() / 48000.0);
  }
  fflush(stdout);
  _exit(0);  // the stream is already gone: skip the player's own shutdown, which would take it down a second time
}
