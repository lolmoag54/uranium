# Les sept roles, decrits comme a un acteur. ref : un texte assez long pour fixer le timbre ; essais : (ton, phrase).
ROLES = {
    "vaelkor": dict(
        voice="A battle-hardened knight in his fifties, deep raspy baritone, gravelly and scorched throat, slow, menacing, speaks low through clenched teeth",
        ref="I stood guard over that reactor for thirty years. When it burned, every man ran. I did not run. The fire went through me, and something in it stayed.",
        tries=[("low, threatening, proud", "I am Vaelkor. The core burned, and I am what stood up."), ("mocking, then hungry", "You cut me? Good. Now the core can breathe."), ("dying, exhausted, ashamed, almost whispering", "Forgive me, Father. My fire is out. I am coming back to you.")]),
    "donar": dict(
        voice="A huge old Viking warrior from Norway, strong Norwegian accent, booming deep chest voice, rough and hearty, loud and theatrical",
        ref="Ha! I have waited a thousand winters for a fight like this one. Raise your shield, little one, and pray that it holds, for the thunder comes from the north!",
        ref_no="Ha! Jeg har ventet i tusen vintre på en kamp som denne. Løft skjoldet ditt, lille venn, og be om at det holder, for tordenen kommer fra nord!",
        tries=[("booming, proud, like a challenge", "I am Donar. Count the seconds between my light and your end."), ("laughing out loud, delighted", "Ha! At last, someone worth my hammer!"), ("weak, sad, out of breath", "Forgive me, Father. The storm is over. Open the sky for me.")]),
    "orlogar": dict(
        voice="A very old clockmaker, eighty years old, thin cracked trembling voice, dry and precise, amused and quietly sinister, British accent, slow",
        ref="Every clock in this house stopped on the same night, you know. Mine as well. I have been repairing that one minute ever since, and I am so very close now.",
        tries=[("soft, amused, certain", "I am Orlogar. I have already seen how your hour finishes."), ("teasing, playful, sinister", "Tick, tock. You are running late."), ("frail, tired, relieved", "Forgive me, Father. My time is up. I return to you.")]),
    "vesper": dict(
        voice="An elegant woman in her thirties, low velvety seductive voice, intimate, close to the microphone, aristocratic British accent, dangerous and amused",
        ref="Oh, do sit down. The others never stay for the last dance, and I have poured you something special. Drink slowly, darling. We have all night, and you have very little of it.",
        tries=[("velvety, amused, dangerous", "Call me Vesper. You were poisoned before you walked in."), ("offended, icy, ironic", "You spilled my drink. How rude."), ("crying softly, broken", "Forgive me, Father. They saw my face. Take me home.")]),
    "rufus": dict(
        voice="A massive monster, extremely deep guttural bass voice, slow and heavy, growling, cold, breath like a machine",
        ref="They gave me a name and a table to sleep on. They played with me, every night, with a screwdriver. Then one hand slipped, and the whole room turned blue.",
        tries=[("slow, cold, crushing", "I am Rufus. Two halves of a star, and you came to touch them."), ("quiet, terrifying, certain", "Everyone in this room is already dead."), ("fading, like a tired child in a giant body", "Forgive me, Father. I could not hold it in. Let me sleep in you.")]),
    "uriel": dict(
        voice="A solemn archangel, clear noble tenor voice, calm and majestic, cold and merciful at once, like a priest reading a sentence in a cathedral",
        ref="I was the first light he ever made, and I have never looked away. I weigh every soul that climbs these stairs. Yours is heavy, and it is already on the scale.",
        tries=[("solemn, majestic, a sentence being read", "I am Uriel, first light of my Father. Kneel, or be judged."), ("gentle and terrifying", "Be not afraid. It changes nothing."), ("humble, moved, voice breaking", "Forgive me, Father. My light was not enough. I return to yours.")]),
    "ylem": dict(
        voice="An ancient god, immensely old man, very deep resonant voice, slow, calm, absolute authority, weary and powerful, every word has weight",
        ref="Before there was a sky, there was silence, and the silence was mine. I made the light because I was curious. I made the dark because I was tired. And now, there is you.",
        tries=[("calm, curious, dangerous", "So it was you. You killed my six children."), ("slightly amused, intrigued", "Interesting. Very few have made me try."), ("wise, dying, solemn", "Yours is asleep. And it is immense."), ("sharp, dry, an order", "Wake it.")]),
}
