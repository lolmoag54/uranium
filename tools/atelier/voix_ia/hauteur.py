# Hauteur de voix de chaque replique : mediane, bas (10 %), haut (90 %), en Hz.
import glob, os, sys, warnings
warnings.filterwarnings("ignore")
import numpy as np, librosa
WHO = [6] * 5 + [0, 1, 2, 3, 4, 5] * 2 + [6] * 5 + [0, 0, 1, 1, 2, 2, 3, 3, 4, 4, 4, 5, 5, 5] + [6] * 16
NAMES = ["vaelkor", "donar", "orlogar", "vesper", "rufus", "uriel", "ylem"]
def pitch(f):
    y, sr = librosa.load(f, sr=16000); y, _ = librosa.effects.trim(y, top_db=35)
    f0, ok, p = librosa.pyin(y, fmin=45, fmax=420, sr=sr, frame_length=1024, hop_length=256)
    v = f0[ok & (p > .3)] if (ok & (p > .3)).sum() > 8 else f0[ok]
    return (0, 0, 0, len(y) / sr) if len(v) < 4 else (np.median(v), np.percentile(v, 10), np.percentile(v, 90), len(y) / sr)
if __name__ == "__main__":
    for w in (0, 1, 2, 4, 5, 6):
        row = []
        for i in range(52):
            if WHO[i] != w: continue
            f = next(x for x in (rf"B:\voix_ia\valide\{i}.wav", rf"B:\voix_ia\choix\{i}.wav") if os.path.exists(x)); row.append((i, *pitch(f)))
        print(f"{NAMES[w]:8} median {np.median([r[1] for r in row]):.0f} | " + "  ".join(f"{r[0]}:{r[1]:.0f}({r[2]:.0f}-{r[3]:.0f})" for r in row), flush=True)
