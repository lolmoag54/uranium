# Deuxieme passe (demande de dolbe) : tout rejouer dans le grave. graves.py vox|qwen -> prises2\<numero>_<source><prise>.wav
import os, sys
os.environ["HF_HUB_OFFLINE"] = "1"
import numpy as np, soundfile as sf, librosa, torch
R = r"B:\voix_ia"; P = R + r"\prises2"; os.makedirs(P, exist_ok=True)
F = r"B:\mod\tools\atelier\voix_jouer.py"; ns = {"__file__": F}; exec(open(F, encoding="utf-8").read().split("for d in (P, V)")[0], ns); LINES, TONE, VOICE = ns["LINES"], dict(ns["TONE"]), ns["VOICE"]
sys.path.insert(0, R); from roles import ROLES
for f, ids in ns["DONE"].items():  # les tons des phrases deja choisies
    who = f.split("_")[1]
    for i, (tone, line) in zip(ids, sorted(ROLES[who]["tries"], key=lambda t: [LINES[j] for j in ids].index(t[1]))): TONE[i] = (who, tone)
HIGH = [11, 22, 26, 15, 30, 31, 10, 34, 35]
if sys.argv[1] == "vox":
    from voxcpm import VoxCPM
    m = VoxCPM.from_pretrained(R + r"\modeles\VoxCPM2", load_denoiser=False, optimize=False); sr = m.tts_model.sample_rate
    for k, q in ((1, .72), (5, .70)): w, s = librosa.load(rf"{R}\refs\donar_{k}.wav", sr=48000); sf.write(rf"{R}\refs\donar_bas{k}.wav", librosa.resample(w, orig_sr=48000, target_sr=int(48000 / q)), 48000)
    jobs = [(i, "donar_bas1", "a") for i in (6, 12, 24, 25)] + [(i, "donar_bas5", "b") for i in (6, 12, 24, 25)] + [(i, "ylem_78", "a") for i in range(52) if TONE[i][0] == "ylem"] + [(i, TONE[i][0], "v") for i in HIGH]
    lot = int(sys.argv[2]) if len(sys.argv) > 2 else 0  # 2 = prises en plus pour les phrases courtes
    if lot: jobs = [(i, ref, tag) for i in (24, 25) for ref, tag in (("donar_bas1", "a"), ("donar_bas5", "b"))] + [(21, "ylem_78", "a"), (50, "ylem_78", "a"), (47, "ylem_78", "a")]
    for i, ref, tag in jobs:
        for k in range(lot, lot + 2):
            torch.manual_seed(50 + k); w = m.generate(text=f"(very deep low-pitched voice, {TONE[i][1]}){LINES[i]}", reference_wav_path=rf"{R}\refs\{ref}.wav", cfg_value=2.0, inference_timesteps=20); sf.write(rf"{P}\{i}_{tag}{k}.wav", w, sr)
        print(i, tag, LINES[i], flush=True)
else:
    from qwen_tts import Qwen3TTSModel
    m = Qwen3TTSModel.from_pretrained(R + r"\modeles\Qwen3-VoiceDesign", device_map="cuda:0", dtype=torch.bfloat16, attn_implementation="sdpa")
    for i in HIGH:
        who, tone = TONE[i]
        for k in range(4):
            torch.manual_seed(50 + k); w, sr = m.generate_voice_design(text=LINES[i], language="English", instruct=f"{VOICE[who]}. Very low-pitched from the first word to the last, the pitch never rises, not even on questions. Performance: {tone}, but kept low and restrained."); sf.write(rf"{P}\{i}_q{k}.wav", w[0], sr)
        print(i, "q", LINES[i], flush=True)
