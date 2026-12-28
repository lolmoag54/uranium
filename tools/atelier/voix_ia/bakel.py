# Voix de Bakel, refaite (2026-12-28, demande de dolbe) : fini la hauteur trafiquee, de vrais acteurs, comme les autres boss.
#   <vox python> bakel.py vox refs            quatre timbres : une reference et deux phrases d'essai chacun  -> bakel\<timbre>_*.wav
#   <vox python> bakel.py vox tout <timbre>   ses douze repliques avec ce timbre                              -> bakel\<timbre>\<n>_<prise>.wav
#   <vox python> bakel.py vox ylem            les deux repliques de Ylem quand il se divise et se rejoint     -> prises2\<n>_a<prise>.wav
#   <qwen python> bakel.py qwen refs          les memes roles par Qwen3-TTS
import os, sys
os.environ["HF_HUB_OFFLINE"] = "1"
import soundfile as sf, torch
R = r"B:\voix_ia"; O = R + r"\bakel"; P = R + r"\prises2"; os.makedirs(O, exist_ok=True)
ROLE = {
    "radio": "A 1940s radio announcer turned into a giant, deep warm resonant bass-baritone, very low-pitched, smooth and slow, polite, smiling, deeply menacing",
    "usine": "An old foundry worker turned into a colossus, very deep gravelly bass voice, low-pitched, smoke-burnt throat, bitter, heavy and slow",
    "resine": "A gigantic slow creature, extremely deep thick bass voice, very low-pitched, heavy wet breath, drawling, every word sticks and drags, resentful",
    "creux": "A huge hollow giant, very deep calm chest voice, low-pitched, tired, sad and dangerous, speaks slowly like someone who was abandoned",
}
REF = "You made me in a factory, and you were so proud. You used me for one afternoon, and then you threw me away. I did not rot. I did not rust. I waited, and I grew."
LINES = {61: "You burned me. You buried me. You threw me in the sea. I always come back.", 62: "You think I am soft? Watch me set.", 63: "I will still be here when your stars are gone.", 64: "Nobody ever... took me back... before.",
         65: "Cold. My arms... they will not bend.", 66: "Again, the cold? I hate the cold.", 67: "Into the mould with you.", 68: "Pour. Set. Walk.", 69: "Everything you throw away comes back to me.", 70: "You will make a fine shape.", 71: "Another empty shell.", 72: "I am boiling. Can you smell it?"}
TONE = {61: "slow, resentful, proud", 62: "mocking, then hard", 63: "calm, immense, certain", 64: "dying, moved, almost grateful, out of breath", 65: "struggling, stiff, frightened", 66: "angry, disgusted", 67: "commanding, crushing", 68: "cold, mechanical orders, one word at a time", 69: "bitter, quiet, threatening", 70: "amused, appraising", 71: "indifferent, contemptuous", 72: "excited, dangerous, low"}
YLEM = {73: ("What is eternal can be divided.", "calm, ancient, wise, absolute certainty, slow"), 74: ("And it always comes back together.", "calm, final, immense, slow")}
if sys.argv[1] == "vox":
    from voxcpm import VoxCPM
    m = VoxCPM.from_pretrained(R + r"\modeles\VoxCPM2", load_denoiser=False, optimize=False); sr = m.tts_model.sample_rate
    say = lambda text, seed, ref=None: (torch.manual_seed(seed), m.generate(text=text, cfg_value=2.0, inference_timesteps=20, **({"reference_wav_path": ref} if ref else {})))[1]
    if sys.argv[2] == "refs":
        for who, d in ROLE.items():
            for k in range(2): sf.write(rf"{O}\{who}_ref{k}.wav", say(f"({d}){REF}", 200 + k), sr)
            for i in (61, 63): sf.write(rf"{O}\{who}_{i}.wav", say(f"(very deep low-pitched voice, {TONE[i]}){LINES[i]}", 50, rf"{O}\{who}_ref0.wav"), sr)
            print(who, flush=True)
    elif sys.argv[2] == "ylem":
        for i, (text, tone) in YLEM.items():
            for k in range(5): sf.write(rf"{P}\{i}_a{k}.wav", say(f"(very deep low-pitched voice, {tone}){text}", 50 + k, R + r"\refs\ylem_78.wav"), sr)
            print(i, text, flush=True)
    else:
        for who in sys.argv[3].split(","):
            os.makedirs(rf"{O}\{who}", exist_ok=True)
            for i, text in LINES.items():
                for k in range(3): sf.write(rf"{O}\{who}\{i}_{k}.wav", say(f"(very deep low-pitched voice, {TONE[i]}){text}", 50 + k, rf"{O}\{who}_ref0.wav"), sr)
                print(who, i, text, flush=True)
else:
    from qwen_tts import Qwen3TTSModel
    m = Qwen3TTSModel.from_pretrained(R + r"\modeles\Qwen3-VoiceDesign", device_map="cuda:0", dtype=torch.bfloat16, attn_implementation="sdpa")
    for who, d in ROLE.items():
        for i in (61, 63):
            torch.manual_seed(50); w, sr = m.generate_voice_design(text=LINES[i], language="English", instruct=f"{d}. Very low-pitched from the first word to the last. Performance: {TONE[i]}, kept low and restrained."); sf.write(rf"{O}\{who}_q{i}.wav", w[0], sr)
        print(who, "q", flush=True)
