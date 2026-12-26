# Choisit la prise la plus grave et la plus reguliere (cible par boss), claire, au timbre proche ; l'ancienne prise concourt aussi. Ecrit choix2\<numero>.wav
import glob, json, os, shutil, sys, warnings
warnings.filterwarnings("ignore"); sys.path.insert(0, r"B:\voix_ia")
import numpy as np, librosa
from hauteur import pitch, WHO, NAMES
R = r"B:\voix_ia"; os.makedirs(R + r"\choix2", exist_ok=True)
GOAL = {"vaelkor": 75, "donar": 105, "orlogar": 98, "rufus": 84, "uriel": 92, "ylem": 68}
src = open(r"B:\mod\tools\atelier\voix_jouer.py", encoding="utf-8").read(); ns = {"__file__": r"B:\mod\tools\atelier\voix_jouer.py"}; exec(src.split("for d in (P, V)")[0], ns); LINES = ns["LINES"]
clear = json.load(open(R + r"\clair2.json", encoding="utf-8-sig")); old = json.load(open(R + r"\clair_fx.json", encoding="utf-8-sig"))
def mfcc(f): y, sr = librosa.load(f, sr=16000); y, _ = librosa.effects.trim(y, top_db=35); return librosa.feature.mfcc(y=y, sr=sr, n_mfcc=20)[1:].mean(1)
KEEP = {"vaelkor": [5], "orlogar": [7], "rufus": [9], "uriel": [16]}
todo = sorted({int(os.path.basename(f).split("_")[0]) for f in glob.glob(R + r"\prises2\*.wav")})
for i in todo:
    who = NAMES[WHO[i]]; cur = next(x for x in (rf"{R}\valide\{i}.wav", rf"{R}\choix\{i}.wav") if os.path.exists(x)); best = []
    ref = [mfcc(rf"{R}\valide\{j}.wav") for j in KEEP.get(who, [])]
    files = [(os.path.basename(f)[:-4], f, clear.get(os.path.basename(f)[:-4], 0)) for f in glob.glob(rf"{R}\prises2\{i}_*.wav")] + ([] if who in ("ylem", "donar") else [("ancienne", cur, old.get(f"line_{i}", 0))])
    for k, f, c in files:
        p, lo, hi, d = pitch(f); up = np.log2(p / GOAL[who]) if p else .3; v = len(LINES[i]) / d
        note = (up * 4 if up > 0 else -up * 1.5) + (max(0, np.log2(hi / lo) - .35) * 1.2 if lo else .4) + (1 - c) * 1.2 + max(0, v - 17) * .15 + max(0, 7 - v) * .3 + (np.linalg.norm(mfcc(f) - ref[0]) / 60 if ref else 0)
        best.append((note, k, f, p, lo, hi, d, c))
    best.sort(); b = best[0]; shutil.copy(b[2], rf"{R}\choix2\{i}.wav")
    print(f"{i:2} {who:8} {b[1]:9} note {b[0]:.2f} (autres {' '.join(f'{x[1]}:{x[0]:.2f}/{x[3]:.0f}' for x in best[1:4])})  {b[3]:.0f} Hz ({b[4]:.0f}-{b[5]:.0f})  {b[6]:.1f}s  compris {b[7]:.0%}  {LINES[i]}", flush=True)
