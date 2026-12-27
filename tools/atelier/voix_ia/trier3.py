# Choix des prises 52 a 60 : grave et reguliere pour les hommes, claire, timbre proche des phrases deja choisies. Ecrit choix2\<n>.wav
import glob, json, os, shutil, sys, warnings
warnings.filterwarnings("ignore"); sys.path.insert(0, r"B:\voix_ia")
import numpy as np, librosa
from hauteur import pitch
R = r"B:\voix_ia"; WHO = {52: "donar", 53: "vesper", 54: "uriel"}; GOAL = {"donar": 112, "uriel": 95, "ylem": 68, "vesper": 190}; KEEP = {"vesper": r"valide\8", "uriel": r"valide\16", "donar": r"choix2\6", "ylem": r"choix2\1"}
clear = json.load(open(R + r"\clair3.json", encoding="utf-8-sig"))
def mfcc(f): y, sr = librosa.load(f, sr=16000); y, _ = librosa.effects.trim(y, top_db=35); return librosa.feature.mfcc(y=y, sr=sr, n_mfcc=20)[1:].mean(1)
for i in ([int(x) for x in sys.argv[1].split(",")] if len(sys.argv) > 1 else range(52, 61)):
    who = WHO.get(i, "ylem"); ref = mfcc(rf"{R}\{KEEP[who]}.wav"); best = []
    for f in glob.glob(rf"{R}\prises2\{i}_*.wav"):
        k = os.path.basename(f)[:-4]; p, lo, hi, d = pitch(f); up = np.log2(p / GOAL[who]) if p else .3; c = clear.get(k, 0)
        best.append(((up * 4 if up > 0 else -up * 1.5) * (0.4 if who == "vesper" else 1) + (max(0, np.log2(hi / lo) - .4) * 1.2 if lo else .4) + (1 - c) * 1.6 + np.linalg.norm(mfcc(f) - ref) / 50, k, f, p, d, c))
    best.sort(); b = best[0]; shutil.copy(b[2], rf"{R}\choix2\{i}.wav")
    print(f"{i} {who:7} {b[1]} {b[3]:.0f} Hz {b[4]:.1f}s compris {b[5]:.0%}  autres " + " ".join(f"{x[1]}:{x[3]:.0f}Hz/{x[5]:.0%}" for x in best[1:]), flush=True)

