# La voix de Bakel (2026-12-28, demande de Paul). Kokoro 82M (licence Apache 2.0) par sherpa-onnx : aucune carte graphique, aucun service en ligne.
#   pip install sherpa-onnx soundfile numpy scipy pyworld ; modele : github.com/k2-fsa/sherpa-onnx, tts-models/kokoro-multi-lang-v1_0
#   python voix_bakel.py <dossier kokoro> <dossier de travail>      puis : node voix.js <dossier de travail> <ffmpeg> 61,62,...
# Ecrit <travail>/choix/<numero>.wav : la voix (un timbre grave, un corps plus grand : hauteur x 0,86 et resonances x 0,92 par WORLD, sans l'effet robot d'une simple transposition), un double grave dessous, et la matiere en fusion qui bouillonne au rythme des mots. La salle est ajoutee par voix.js.
import os, re, sys
import numpy as np, soundfile as sf, sherpa_onnx, pyworld as pw
from scipy.signal import butter, sosfilt, resample
K, D = sys.argv[1], sys.argv[2]; os.makedirs(D + "/choix", exist_ok=True)
JAVA = os.path.join(os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__)))), "src/main/java/net/mcreator/uranium/UraniumBosses.java")
LINES = re.findall(r'^\s*"(.*)",?\s*$', re.search(r"SPEECHES = \{(.*?)\n\s*\};", open(JAVA, encoding="utf-8").read(), re.S).group(1), re.M)
FIRST, VOICE = 61, 17  # am_onyx, la plus grave (86 Hz)
SPEED = {61: .84, 62: .82, 63: .78, 64: .70, 68: .74}   # plus lent pour les phrases lourdes et la mort

m = sherpa_onnx.OfflineTts(sherpa_onnx.OfflineTtsConfig(model=sherpa_onnx.OfflineTtsModelConfig(kokoro=sherpa_onnx.OfflineTtsKokoroModelConfig(model=K + "/model.onnx", voices=K + "/voices.bin", tokens=K + "/tokens.txt", data_dir=K + "/espeak-ng-data", dict_dir=K + "/dict", lexicon=K + "/lexicon-us-en.txt"), num_threads=2)))
band = lambda x, lo, hi, sr: sosfilt(butter(2, [lo, hi], "bandpass", fs=sr, output="sos"), x)
low = lambda x, hi, sr: sosfilt(butter(2, hi, "lowpass", fs=sr, output="sos"), x)

def bubbles(env, sr, rng):
    """Bulles de resine : des sinus courts qui montent, plus nombreux quand il parle."""
    out = np.zeros(len(env)); t = 0
    while t < len(env) - sr // 4:
        e = env[t]; size = rng.uniform(.5, 1); f0 = rng.uniform(70, 190) / size; d = int(sr * rng.uniform(.05, .13) * size); k = np.arange(d) / sr
        out[t:t + d] += np.sin(2 * np.pi * (f0 * k + f0 * 3.2 * k * k)) * np.exp(-k * 26) * np.minimum(1, k * 300) * (.12 + e) * rng.uniform(.4, 1); t += int(sr * rng.exponential(.045 / (.25 + e)))
    return out

def giant(x, sr, pitch=.86, body=.92):
    f, sp, ap = pw.wav2world(x, sr); k = np.clip(np.arange(sp.shape[1]) / body, 0, sp.shape[1] - 1).astype(int); return pw.synthesize(f * pitch, np.ascontiguousarray(sp[:, k]), ap, sr)

for i in range(FIRST, len(LINES)):
    a = m.generate(LINES[i], sid=VOICE, speed=SPEED.get(i, .8)); sr = a.sample_rate; x = giant(np.asarray(a.samples, dtype=np.float64), sr); x = np.concatenate([np.zeros(sr // 20), x, np.zeros(sr // 2)]); x /= np.abs(x).max(); rng = np.random.default_rng(i)
    env = low(np.abs(x), 12, sr); env = np.clip(env / env.max(), 0, 1)
    # double grave : la meme phrase lue une octave et demie de ton plus bas, ramenee a la meme duree par petits morceaux recouvrants
    r, w = .72, int(sr * .06); s = np.zeros(len(x) + w * 2); win = np.hanning(w); src = resample(x, int(len(x) / r))
    for p in range(0, len(x) - w, w // 4): q = int(p / 1); c = min(len(src) - w, int(q)); s[p:p + w] += src[int(min(len(src) - w, p / r * r + (p / r - p) * 0 + p * (1 / r - 1))):][:w] * win * .5
    sub = low(s[:len(x)], 520, sr); sub /= np.abs(sub).max() + 1e-9
    # gargouillis : la bande 180-900 Hz s'ouvre et se ferme au hasard, comme de l'air qui passe dans de la resine
    g = np.interp(np.arange(len(x)), np.arange(0, len(x) + sr // 23, sr // 23), rng.uniform(.1, 1, len(x) // (sr // 23) + 2)); wet = band(np.tanh(x * 2.4), 180, 900, sr) * low(g, 18, sr)
    y = x * .82 + sub * .42 + wet * .5 + bubbles(env, sr, rng) * .34; sf.write(f"{D}/choix/{i}.wav", y / np.abs(y).max() * .9, sr); print(i, round(len(x) / sr, 2), LINES[i])
