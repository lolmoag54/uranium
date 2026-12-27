# Repliques de la troisieme vie de Ylem (52 a 60) : meme methode que graves.py. faim.py vox|qwen -> prises2
import os, sys
os.environ["HF_HUB_OFFLINE"] = "1"
import soundfile as sf, torch
R = r"B:\voix_ia"; P = R + r"\prises2"
F = r"B:\mod\tools\atelier\voix_jouer.py"; ns = {"__file__": F}; exec(open(F, encoding="utf-8").read().split("for d in (P, V)")[0], ns); LINES, TONE, VOICE = ns["LINES"], ns["TONE"], ns["VOICE"]
if sys.argv[1] == "vox":
    from voxcpm import VoxCPM
    m = VoxCPM.from_pretrained(R + r"\modeles\VoxCPM2", load_denoiser=False, optimize=False); sr = m.tts_model.sample_rate
    for i in ([int(x) for x in sys.argv[2].split(",")] if len(sys.argv) > 2 else (52, 55, 56, 57, 58, 59, 60)):
        for tag, ref in ((("a", "donar_bas1"), ("b", "donar_bas5")) if i == 52 else (("a", "ylem_78"),)):
            for k in range(2 if i == 52 else 5):
                torch.manual_seed(50 + k); w = m.generate(text=f"(very deep low-pitched voice, {TONE[i][1]}){LINES[i]}", reference_wav_path=rf"{R}\refs\{ref}.wav", cfg_value=2.0, inference_timesteps=20); sf.write(rf"{P}\{i}_{tag}{k}.wav", w, sr)
        print(i, LINES[i], flush=True)
else:
    from qwen_tts import Qwen3TTSModel
    m = Qwen3TTSModel.from_pretrained(R + r"\modeles\Qwen3-VoiceDesign", device_map="cuda:0", dtype=torch.bfloat16, attn_implementation="sdpa")
    for i in (53, 54):
        who, tone = TONE[i]
        for k in range(4):
            torch.manual_seed(50 + k); w, sr = m.generate_voice_design(text=LINES[i], language="English", instruct=f"{VOICE[who]}. Performance: {tone}" + (", but kept low, the pitch never rises." if who == "uriel" else ".")); sf.write(rf"{P}\{i}_q{k}.wav", w[0], sr)
        print(i, LINES[i], flush=True)
