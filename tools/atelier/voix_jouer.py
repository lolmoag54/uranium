# Les acteurs : fait jouer les repliques des boss par deux modeles de voix (hors ligne, licence Apache 2.0). Suite : voix.js (effets, durees, sounds.json).
#   <B:\voix_ia\vox\Scripts\python.exe>  voix_jouer.py vox   [numeros] [premiere prise]    Donar et Ylem (VoxCPM2 : une voix de reference, puis un ton par phrase)
#   <B:\voix_ia\qwen\Scripts\python.exe> voix_jouer.py qwen  [numeros]    les cinq autres (Qwen3-TTS VoiceDesign : la voix est redecrite a chaque phrase)
#   <B:\voix_ia\vox\Scripts\python.exe>  voix_jouer.py valide              reprend mot pour mot les phrases choisies par dolbe dans les essais du 26/12
# Ecrit B:\voix_ia\prises\<numero>_<prise>.wav ; les textes viennent de UraniumBosses.Client.SPEECHES. Changer un texte = rejouer son numero, supprimer valide\<numero>.wav, puis voix.js.
import os, re, sys
R = r"B:\voix_ia"; P = R + r"\prises"; V = R + r"\valide"
JAVA = os.path.join(os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__)))), r"src\main\java\net\mcreator\uranium\UraniumBosses.java")
LINES = re.findall(r'^\s*"(.*)",?\s*$', re.search(r"SPEECHES = \{(.*?)\n\s*\};", open(JAVA, encoding="utf-8").read(), re.S).group(1), re.M)
VOICE = {
    "vaelkor": "A battle-hardened knight in his fifties, deep raspy baritone, gravelly and scorched throat, slow, menacing, speaks low through clenched teeth",
    "orlogar": "A very old clockmaker, eighty years old, thin cracked trembling voice, dry and precise, amused and quietly sinister, British accent, slow",
    "vesper": "An elegant woman in her thirties, low velvety seductive voice, intimate, close to the microphone, aristocratic British accent, dangerous and amused",
    "rufus": "A massive monster, extremely deep guttural bass voice, slow and heavy, growling, cold, breath like a machine",
    "uriel": "A solemn archangel, clear noble tenor voice, calm and majestic, cold and merciful at once, like a priest reading a sentence in a cathedral",
}
# numero : (qui, ton)
TONE = {
    0: ("ylem", "cold, quiet, almost a whisper, very slow"), 1: ("ylem", "solemn, ancient, remembering, slow"), 2: ("ylem", "restrained anger, grieving, slow"),
    3: ("ylem", "firm, contemptuous, final"), 4: ("ylem", "menacing, commanding, rising"), 18: ("ylem", "curious, dangerous, a challenge"), 19: ("ylem", "wise, dying, solemn, slow"),
    36: ("ylem", "slightly amused, intrigued"), 37: ("ylem", "impressed, then threatening"), 38: ("ylem", "calm, mocking, slow"), 39: ("ylem", "proud, disdainful"), 40: ("ylem", "low, warning, amused"),
    41: ("ylem", "commanding, solemn"), 43: ("ylem", "losing patience, powerful, furious"), 44: ("ylem", "commanding, cold, to a soldier"), 45: ("ylem", "loud, summoning"), 46: ("ylem", "dry, ironic, commanding"),
    47: ("ylem", "tender, sad, then commanding"), 48: ("ylem", "low, slow, waking a monster"), 49: ("ylem", "solemn, proud, grieving"), 50: ("ylem", "exhausted, commanding, desperate"), 51: ("ylem", "furious, alone, final"),
    25: ("donar", "shouting, furious, joyful"),
    52: ("donar", "terrified, begging, voice shaking"), 53: ("vesper", "terrified, whispering, close to tears, begging"), 54: ("uriel", "afraid, pleading, voice breaking"),
    55: ("ylem", "dying, refusing, rage rising, desperate and furious"), 56: ("ylem", "merciless, quiet, final"), 57: ("ylem", "monstrous, triumphant, huge"),
    58: ("ylem", "cruel, delighted, low"), 59: ("ylem", "contemptuous, proud"), 60: ("ylem", "starving, furious, hoarse"),
    23: ("vaelkor", "roaring, burning, unleashed"), 27: ("orlogar", "soft, mad, sinister, whispering"), 29: ("vesper", "cold, dangerous, no longer amused"),
    30: ("rufus", "slow, accusing, cold"), 31: ("rufus", "growling, excited, dangerous"), 33: ("uriel", "calm, cold, triumphant"), 35: ("uriel", "praying, majestic, rising"),
}
# essais ecoutes et choisis : fichier, puis les numeros dans l'ordre
DONE = {"qwen_vaelkor": [5, 22, 11], "vox_donar": [6, 24, 12], "qwen_orlogar": [7, 26, 13], "qwen_vesper": [8, 28, 14], "qwen_rufus": [9, 32, 15], "qwen_uriel": [10, 34, 16], "vox_ylem": [17, 42, 20, 21]}
for d in (P, V): os.makedirs(d, exist_ok=True)
import numpy as np, soundfile as sf
mode, only = sys.argv[1], [int(x) for x in sys.argv[2].split(",")] if len(sys.argv) > 2 else None

if mode == "valide":
    for f, ids in DONE.items():
        w, sr = sf.read(f"{R}\\essai\\{f}.wav"); gap = int(sr * .5); z = np.flatnonzero(w != 0); cuts = [i for i in np.flatnonzero(np.diff(z) > gap - 2)]
        starts = [z[0]] + [z[i + 1] for i in cuts]; ends = [z[i] + 1 for i in cuts] + [z[-1] + 1]
        assert len(starts) == len(ids), (f, len(starts))
        for i, a, b in zip(ids, starts, ends): sf.write(f"{V}\\{i}.wav", w[a:b], sr); print(i, f, f"{(b - a) / sr:.2f}s", LINES[i])
    sys.exit()

os.environ["HF_HUB_OFFLINE"] = "1"
import torch
first = int(sys.argv[3]) if len(sys.argv) > 3 else 0  # premiere prise : 10 = en ajouter sans ecraser
todo = [i for i in TONE if (TONE[i][0] in ("ylem", "donar")) == (mode == "vox") and (only is None or i in only)]
if mode == "vox":
    from voxcpm import VoxCPM
    m = VoxCPM.from_pretrained(R + r"\modeles\VoxCPM2", load_denoiser=False, optimize=False); sr = m.tts_model.sample_rate; takes = 2
    play = lambda i, who, tone: (m.generate(text=f"({tone}){LINES[i]}", reference_wav_path=f"{R}\\essai\\vox_{who}_ref.wav", cfg_value=2.0, inference_timesteps=20), sr)
else:
    from qwen_tts import Qwen3TTSModel
    m = Qwen3TTSModel.from_pretrained(R + r"\modeles\Qwen3-VoiceDesign", device_map="cuda:0", dtype=torch.bfloat16, attn_implementation="sdpa"); takes = 4
    def play(i, who, tone):
        w, sr = m.generate_voice_design(text=LINES[i], language="English", instruct=f"{VOICE[who]}. Performance: {tone}."); return w[0], sr
for i in todo:
    for k in range(first, first + takes):
        torch.manual_seed(7 + k); w, sr = play(i, *TONE[i]); sf.write(f"{P}\\{i}_{k}.wav", w, sr)
    print(i, TONE[i][0], LINES[i], flush=True)
