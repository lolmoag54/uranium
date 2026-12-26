# Voix de reference plus graves : Donar reinvente en basse (plusieurs essais), Ylem = la sienne ralentie, les autres = leurs phrases choisies les plus basses.
import os, sys
os.environ["HF_HUB_OFFLINE"] = "1"
sys.path.insert(0, r"B:\voix_ia")
import numpy as np, soundfile as sf, librosa, torch
from hauteur import pitch
from roles import ROLES
R = r"B:\voix_ia"; O = R + r"\refs"; os.makedirs(O, exist_ok=True)
def slow(w, sr, k): return librosa.resample(w, orig_sr=sr, target_sr=int(sr / k))  # comme une bande ralentie : plus grave et plus lent, sans artefact
def join(name, ids, k, sr=48000):
    out = []
    for i in ids: w, s = librosa.load(rf"{R}\valide\{i}.wav" if os.path.exists(rf"{R}\valide\{i}.wav") else rf"{R}\choix\{i}.wav", sr=sr); out += [slow(w, sr, k), np.zeros(int(sr * .3))]
    f = rf"{O}\{name}.wav"; sf.write(f, np.concatenate(out), sr); print(name, [round(x, 1) for x in pitch(f)], flush=True)
print("donar actuel", [round(x) for x in pitch(R + r"\essai\vox_donar_ref.wav")], "ylem actuel", [round(x) for x in pitch(R + r"\essai\vox_ylem_ref.wav")], flush=True)
w, sr = librosa.load(R + r"\essai\vox_ylem_ref.wav", sr=48000)
for k in (.90, .84, .78): f = rf"{O}\ylem_{int(k * 100)}.wav"; sf.write(f, slow(w, sr, k), sr); print(os.path.basename(f), [round(x) for x in pitch(f)], flush=True)
join("vaelkor", [5, 23], .95); join("orlogar", [13, 7], .95); join("rufus", [9, 32], .88); join("uriel", [16, 33], .94)
from voxcpm import VoxCPM
m = VoxCPM.from_pretrained(R + r"\modeles\VoxCPM2", load_denoiser=False, optimize=False); sr = m.tts_model.sample_rate
D = ["A huge old Viking warrior from Norway, extremely deep bass voice, very low-pitched, chesty, gravelly, strong Norwegian accent, slow and powerful, never shouting",
     "An old Norse thunder god, thick rumbling sub-bass voice, very low-pitched, hoarse, heavy Norwegian accent, calm and massive"]
for k in range(8):
    torch.manual_seed(100 + k); f = rf"{O}\donar_{k}.wav"; sf.write(f, m.generate(text=f"({D[k % 2]}){ROLES['donar']['ref_no']}", cfg_value=2.0, inference_timesteps=20), sr); print("donar", k, [round(x) for x in pitch(f)], flush=True)
