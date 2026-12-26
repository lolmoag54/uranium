# Garde, pour chaque replique, la prise la plus proche du timbre choisi, claire et a un debit normal. clair.json : part des mots reconnus par Windows.
import json, os, re, shutil, glob, warnings
warnings.filterwarnings("ignore")
import numpy as np, librosa
R = r"B:\voix_ia"; os.makedirs(R + r"\choix", exist_ok=True)
src = open(r"B:\mod\tools\atelier\voix_jouer.py", encoding="utf-8").read(); ns = {"__file__": r"B:\mod\tools\atelier\voix_jouer.py"}
exec(src.split("for d in (P, V)")[0], ns); LINES, TONE, DONE = ns["LINES"], ns["TONE"], ns["DONE"]
clear = json.load(open(R + r"\clair.json", encoding="utf-8-sig"))
def feat(f):
    y, sr = librosa.load(f, sr=16000); y, _ = librosa.effects.trim(y, top_db=35)
    m = librosa.feature.mfcc(y=y, sr=sr, n_mfcc=20)[1:]; e = librosa.feature.rms(y=y)[0]; k = e > e.max() * .1; n = min(m.shape[1], len(k)); m = m[:, :n][:, k[:n]]
    f0 = librosa.yin(y, fmin=50, fmax=350, sr=sr); f0 = f0[:len(k)][k[:len(f0)]]
    return m.mean(1), np.median(f0), len(y) / sr
ref = {}
for f, ids in DONE.items():
    a = [feat(f"{R}\\valide\\{i}.wav") for i in ids]; ref[f.split("_")[1]] = (np.mean([x[0] for x in a], 0), np.median([x[1] for x in a]), a, np.mean([len(LINES[i]) / x[2] for i, x in zip(ids, a)]))
for i, (who, tone) in sorted(TONE.items()):
    mu, p0, a, rate = ref[who]; spread = np.mean([np.linalg.norm(x[0] - mu) for x in a]); best = []
    for f in sorted(glob.glob(f"{R}\\prises\\{i}_*.wav")):
        m, p, d = feat(f); k = os.path.basename(f)[:-4]; c = clear.get(k, 0); v = len(LINES[i]) / d
        timbre = np.linalg.norm(m - mu) / spread; pitch = abs(np.log2(p / p0)); pace = max(0, abs(np.log2(v / rate)) - .35)
        best.append((timbre * .5 + pitch * 2 + pace * 1.5 + (1 - c) * 1.2, k, f, timbre, p, d, c))
    best.sort(); b = best[0]; shutil.copy(b[2], f"{R}\\choix\\{i}.wav")
    print(f"{b[1]:5} {who:8} note {b[0]:.2f} (autres {' '.join(f'{x[0]:.2f}' for x in best[1:])})  timbre {b[3]:.1f}  {b[4]:.0f} Hz (choisi {p0:.0f})  {b[5]:.1f}s  compris {b[6]:.0%}  {LINES[i]}")
