# -*- coding: utf-8 -*-
"""Bruits des huit boss et de leurs dix armes (demande du 2026-12-30 : de nouveaux sons). Sons originaux, entierement calcules : rien n'est enregistre ni repris.

  python tools/atelier/boss_bruits.py [filtre]      Demande numpy, scipy et un ffmpeg avec libvorbis (variable FFMPEG, sinon celui du PATH).

Ecrit assets/uranium_boss/sounds/*.ogg et sounds.json. Lus par UraniumBossArt (evenements « <boss>_<role> ») et UraniumBossArms (« arm_<arme>_<role> »).

Une matiere par boss (classes Vaelkor a Ylem) : son air, son choc, ses debris, sa note, son energie, sa voix, sa piece. Les gestes (classe Boss : swing, slam, charge...) assemblent ces matieres :
changer une matiere change donc tous les sons du boss, et ajouter un geste l'ajoute aux huit. Chaque son tire son hasard de son nom : relancer le script redonne les memes fichiers.
"""
import json, os, subprocess, sys, zlib
from concurrent.futures import ProcessPoolExecutor

import numpy as np
from scipy.signal import butter, fftconvolve, sosfilt

R = 44100
DIR = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'src', 'main', 'resources', 'assets', 'uranium_boss')
FFMPEG = os.environ.get('FFMPEG', 'ffmpeg')
TAU = 2 * np.pi
rng = np.random.default_rng(1)


# ---------------------------------------------------------------------------------------------- outils
def n_(d): return max(1, int(d * R))
def tt(d): return np.arange(n_(d)) / R
def noise(d): return rng.standard_normal(n_(d))
def u_(a, b): return rng.uniform(a, b)


def lp(x, f, o=2): return sosfilt(butter(o, min(f, R * .47), 'low', fs=R, output='sos'), x)
def hp(x, f, o=2): return sosfilt(butter(o, f, 'high', fs=R, output='sos'), x)
def bp(x, a, b, o=1): return sosfilt(butter(o, [a, min(b, R * .47)], 'band', fs=R, output='sos'), x)


def rms(x): return float(np.sqrt(np.mean(x ** 2)) + 1e-12)
def unit(x): return x / (np.abs(x).max() + 1e-12)


def curve(*pts, log=False):
    """Courbe qui passe par des points (u, valeur), u de 0 a 1."""
    X, Y = np.array([p[0] for p in pts], float), np.array([p[1] for p in pts], float)
    if log: return lambda u: np.exp(np.interp(u, X, np.log(Y)))
    return lambda u: np.interp(u, X, Y)


def fc(*pts): return curve(*pts, log=True)


def env(d, *pts):
    t = tt(d) / d
    return np.interp(t, [p[0] for p in pts], [p[1] for p in pts])


def fall(d, k, a=.002):
    t = tt(d)
    return np.minimum(1, t / a) * np.exp(-np.maximum(0, t - a) / k)


def lfo(d, rate, lo=0., hi=1.):
    """Hasard lisse, « rate » changements par seconde."""
    k = max(3, int(d * rate) + 3)
    return np.interp(tt(d) * rate, np.arange(k), rng.uniform(lo, hi, k))


class Track:
    def __init__(s, d): s.b = np.zeros(n_(d))

    def add(s, x, at=0., g=1.):
        i = int(at * R)
        if i < 0: x, i = x[-i:], 0
        k = min(len(x), len(s.b) - i)
        if k <= 0: return s
        if k < len(x): # coupe par la fin de la piste : fondu, sinon ca claque
            x, f = x[:k].copy(), min(k, n_(.15))
            x[-f:] *= np.linspace(1, 0, f)
        s.b[i:i + k] += x[:k] * g
        return s


def tf(x, mask, n=1024):
    """Peint un son dans le plan temps-frequence : mask(t, f) donne le gain."""
    h, w, L = n // 4, np.hanning(n), len(x)
    x = np.pad(x, (n, n + (-L) % h))
    m = (len(x) - n) // h + 1
    X = np.fft.rfft(np.stack([x[i * h:i * h + n] for i in range(m)]) * w, axis=1)
    t = np.clip((np.arange(m) * h - n / 2) / R, 0, L / R)[:, None]
    y = np.fft.irfft(X * mask(t, np.maximum(np.fft.rfftfreq(n, 1 / R), 8)[None, :]), n, axis=1) * w
    o = np.zeros(len(x))
    for i in range(m): o[i * h:i * h + n] += y[i]
    return o[n:n + L] / 1.5


def wind(d, f, g, bw=.6, n=1024):
    """Souffle : bande de bruit dont le centre f(u) et la force g(u) bougent."""
    return tf(noise(d), lambda t, q: np.exp(-.5 * (np.log2(q / f(t / d)) / bw) ** 2) * g(t / d) * np.sqrt(500 / f(t / d)), n)


def whoosh(d, f, peak=.5, body=1., air=.5, flutter=0., bw=.55, back=False):
    """Lame ou bras qui passe : ca monte, ca siffle au plus pres, ca retombe. back : envers, coupe net a la fin."""
    p = 1 - peak if back else peak
    g = (lambda u: np.where(u < p, (u / p) ** 2.4, np.exp(-(u - p) / (1 - p) * 4.6)) * np.minimum(1, (1 - u) * 14))
    x = wind(d, fc((0, f * .42), (p, f * 1.5), (1, f * .5)), g, bw) * body
    x += wind(d, fc((0, f * 1.8), (p, f * 6), (1, f * 2)), lambda u: g(u) ** 1.6, .7, 512) * air
    if flutter: x *= 1 + .55 * np.sin(TAU * flutter * tt(d) + u_(0, 6))
    return x[::-1] if back else x


STEEL = [1, 1.51, 2.24, 2.76, 3.42, 4.07, 5.4, 6.8, 8.1]
ANVIL = [1, 1.58, 2.24, 2.9, 4.15, 5.43, 6.79, 8.21]
TUBE = [1, 2.01, 3.05, 4.1, 5.2]
BELL = [.5, 1, 1.2, 1.5, 2, 2.66, 3, 4.2, 5.4]
GLASS = [1, 2.32, 4.25, 6.63, 9.38]
SHELL = [1, 1.42, 1.9, 2.37, 3.0, 3.8, 4.9]
CHIME = [1, 2.0, 3.01, 4.1, 5.43, 6.8]
BONE = [1, 2.57, 4.9, 7.6]


def modal(f, ratios, k, d=None, bright=.72, beat=.0022, jit=.012):
    """Objet frappe : partiels amortis, chacun double d'un voisin qui bat avec lui."""
    d = d or min(5, k * 7)
    t, y = tt(d), np.zeros(n_(d))
    for i, r in enumerate(ratios):
        q = f * r * (1 + jit * u_(-1, 1))
        if q > 17000 or q < 20: continue
        a, kk = bright ** i * u_(.7, 1), k / (1 + .5 * i)
        for s in (-1, 1): y += .5 * a * np.sin(TAU * q * (1 + s * beat * u_(.5, 1)) * t + u_(0, 6)) * np.exp(-t / kk)
    return y * np.minimum(1, t / .0008) * np.minimum(1, (d - t) / (d * .15))


def sub(f0, f1, k, d=None, drive=1.6, glide=.035):
    """Le ventre d'un choc : une note tres grave qui tombe."""
    d = d or min(4, k * 6)
    t = tt(d)
    y = np.sin(TAU * np.cumsum(f1 + (f0 - f1) * np.exp(-t / glide)) / R) * np.exp(-t / k) * np.minimum(1, t / .0015)
    return np.tanh(y * drive) / np.tanh(drive)


def click(v=1., lo=900, hi=9000, k=.0022): return bp(noise(.03), lo, hi) * fall(.03, k, .0003) * v * 2


def grit(d, n, lo, hi, dec=(.0006, .004), dens=None, pw=2.2):
    """Grains : eclats, braises, graviers, compteur Geiger. dens(u) : ou ils tombent."""
    y, U = np.zeros(n_(d)), np.linspace(0, 1, 400)
    if dens is None: at = rng.random(n)
    else:
        c = np.cumsum(np.maximum(0, dens(U)) + 1e-9)
        at = np.interp(rng.random(n), c / c[-1], U)
    for a in at:
        q, k = np.exp(u_(np.log(lo), np.log(hi))), u_(*dec)
        t = np.arange(int(k * 7 * R)) / R
        i = int(a * len(y))
        g = np.sin(TAU * q * t + u_(0, 3)) * np.exp(-t / k) * rng.random() ** pw
        m = min(len(g), len(y) - i)
        y[i:i + m] += g[:m]
    return y


def rumble(d, hi0, hi1, k, am=7., lo=28):
    """Grondement : bruit sombre qui s'etouffe et roule."""
    c = fc((0, hi0), (.35, (hi0 * hi1) ** .5), (1, hi1))
    x = tf(noise(d), lambda t, q: np.sqrt(60 / q) / (1 + (q / c(t / d)) ** 4) / (1 + (lo / q) ** 4))
    return x * fall(d, k, .004) * lfo(d, am, .45, 1.15)


def saw(ph): return 2 * ((ph / TAU) % 1) - 1


def throat(d, f0, form, rough=.4, breath=.2, drive=3., layers=((1, 1.), (.5, .8), (1.49, .35)), amp=None):
    """Voix de creature : cordes irregulieres, formants (centre(u), largeur, force) qui bougent, saturation."""
    u, src = tt(d) / d, np.zeros(n_(d))
    for r, g in layers:
        w = f0(u) * r * (1 + rough * .10 * (lfo(d, 34) - .5) + rough * .06 * (lfo(d, 9) - .5))
        ph = TAU * np.cumsum(w) / R + u_(0, 6)
        src += g * (saw(ph) + .5 * np.tanh(5 * np.sin(ph * .5)) * rough)
    src = src * lfo(d, 26, 1 - .5 * rough, 1.1) + noise(d) * breath * 2
    y = tf(src, lambda t, q: sum(g * np.exp(-.5 * ((q - F(t / d)) / B) ** 2) for F, B, g in form) + .10 / (1 + (q / 240) ** 2) + .012 / (1 + (q / 5000) ** 4), 1024)
    a = env(d, (0, 0), (.10, 1), (.62, .9), (1, 0)) if amp is None else amp
    return np.tanh(y / rms(y) * .42 * drive * (.25 + .75 * a)) * a


VOWEL = {'ah': ((720, 130, 1.), (1180, 150, .6), (2750, 260, .28), (3600, 400, .12)), 'oh': ((460, 110, 1.), (850, 130, .5), (2650, 260, .14)), 'oo': ((320, 90, 1.), (700, 120, .25), (2400, 300, .05)), 'ee': ((300, 90, .9), (2250, 200, .55), (3050, 300, .35))}


def choir(d, notes, vowel='ah', n=4, a=.35, rel=.5, bright=.55):
    """Choeur additif : l'enveloppe des formants donne directement la force de chaque harmonique."""
    t, y, F = tt(d), np.zeros(n_(d)), VOWEL[vowel]
    for f in notes:
        for _ in range(n):
            vib = 1 + .0055 * np.sin(TAU * u_(4.6, 6.1) * t + u_(0, 6)) * np.minimum(1, t / .5)
            ph = TAU * np.cumsum(f * (1 + .005 * rng.standard_normal()) * vib) / R
            on = u_(0, .06)
            for k in range(1, 21):
                q = f * k
                if q > 7500: break
                g = sum(v * np.exp(-.5 * ((q - c) / b) ** 2) for c, b, v in F) + .05 / k
                y += g / k ** bright * np.sin(ph * k + u_(0, 6)) * np.clip((t - on) / a, 0, 1)
    return y / (len(notes) * n) ** .7 * np.minimum(1, (d - t) / rel)


def brass(d, f, open_=(.1, .5), top=9., det=.004):
    """Cor ou trompette : le son s'eclaircit quand il enfle."""
    t, y = tt(d), np.zeros(n_(d))
    b = np.interp(t / d, [0, open_[0], open_[1], 1], [.15, .8, 1, .2])
    for s in (-1, 0, 1):
        ph = TAU * np.cumsum(f * (1 + s * det) * (1 + .003 * np.sin(TAU * 5.2 * t) * np.minimum(1, t / .4)) * (1 - .03 * np.exp(-t / .03))) / R
        for k in range(1, 24):
            if f * k > 9000: break
            y += np.sin(ph * k) / k ** .55 * np.exp(-(k - 1) / (top * b + .4))
    return y * np.minimum(1, t / .03) * np.minimum(1, (d - t) / min(.35, d * .4)) * (.4 + .6 * b)


def fm(d, f, ratio, idx, k, glide=1.):
    t = tt(d)
    q = f * glide ** (1 - np.exp(-t / .08))
    return np.sin(TAU * np.cumsum(q) / R + idx * np.exp(-t / (k * .6)) * np.sin(TAU * np.cumsum(q * ratio) / R)) * np.exp(-t / k) * np.minimum(1, t / .004)


def chirp(d, f0, f1, k=None, a=.003):
    t = tt(d)
    y = np.sin(TAU * np.cumsum(np.exp(np.interp(t / d, [0, 1], np.log([f0, f1])))) / R)
    return y * fall(d, k or d * .45, a) * np.minimum(1, (d - t) / (d * .15))


def arc(d, dens=110, amp=None, buzz=100):
    """Arc electrique : bruit hache au hasard, bourdon et petits claquements."""
    e = np.zeros(n_(d))
    for a in rng.random(int(dens * d) + 2):
        k = u_(.0015, .009)
        t = np.arange(int(k * 6 * R)) / R
        i = int(a * len(e))
        m = min(len(t), len(e) - i)
        e[i:i + m] += (np.exp(-t / k) * rng.random() ** 1.6)[:m]
    t = tt(d)
    x = bp(noise(d), 1400, 9000) * e * 1.4 + bp(saw(TAU * buzz * t) * (.25 + e), 250, 5200) * .55
    for _ in range(max(1, int(d * 9))): i = u_(0, max(.01, d - .05)); x = Track(d).add(x).add(chirp(.035, u_(4200, 7600), u_(700, 1500), .012), i, u_(.2, .7)).b
    return x * (1 if amp is None else amp)


def crack(k=1.):
    """Claquement de foudre : plusieurs fronts tres serres."""
    y = Track(.22)
    for i in range(7): y.add(bp(noise(.12), 260 / k, 8500) * fall(.12, u_(.004, .02), .0004), (i / 7) ** 1.7 * .07 + u_(0, .006), (1 - i / 9) * u_(.6, 1))
    return y.b * 1.6


def bubble(f, d=.09, up=2.6):
    t = tt(d)
    return np.sin(TAU * np.cumsum(f * up ** (t / d)) / R) * np.sin(np.pi * np.minimum(1, t / d)) ** .7 * np.exp(-t / (d * .6))


def bubbles(d, n, lo, hi, dens=None, size=(.03, .13)):
    y, U = Track(d), np.linspace(0, 1, 200)
    c = np.cumsum(np.ones(200) if dens is None else np.maximum(1e-6, dens(U)))
    for a in np.interp(rng.random(n), c / c[-1], U): y.add(bubble(np.exp(u_(np.log(lo), np.log(hi))), u_(*size), u_(1.6, 3.4)), a * d, u_(.2, 1))
    return y.b


def squelch(d, f0, f1, v=1.):
    """Matiere visqueuse : une resonance etroite qui glisse dans du bruit mouille."""
    g = lambda u: np.sin(np.pi * np.minimum(1, u * 1.02)) ** .8
    x = wind(d, fc((0, f0), (.45, f1), (1, f0 * .7)), g, .16) * 2.4 + wind(d, fc((0, f0 * 3), (.5, f1 * 3.4), (1, f0 * 2)), lambda u: g(u) ** 2, .4, 512) * .5
    return x * lfo(d, 48, .35, 1.1) * v


def ratchet(d, r0, r1, f=1900, v=1.):
    """Cliquet : des dents d'engrenage, de r0 a r1 par seconde."""
    y, t, i = Track(d), 0., 0
    while t < d - .01:
        y.add(modal(f * (1 + .05 * (i % 3)) * u_(.97, 1.03), STEEL[:5], .010, .06), t, u_(.5, .9) * (1 if i % 2 else .7)).add(click(.35, 1500, 9000), t)
        t += 1 / np.interp(t / d, [0, 1], [r0, r1])
        i += 1
    return y.b * v


def spring(d, f=180, v=1.):
    """Ressort : les aigus arrivent avant les graves."""
    y, t = np.zeros(n_(d)), tt(d)
    for k in range(1, 26):
        q = f * k ** 1.42
        if q > 9000: break
        y += np.sin(TAU * q * t + u_(0, 6)) * np.exp(-t / (.32 / k ** .35)) / k ** .7 * (1 + .6 * np.sin(TAU * 11 * t + k))
    return y * v * np.minimum(1, t / .002)


def whisper(d, syll=7., bright=1.):
    """Chuchotement sans mots : du souffle passe par des voyelles."""
    k = int(d * syll) + 3
    a, b, g = (rng.uniform(lo, hi, k) for lo, hi in ((380, 900), (1300, 2600), (.1, 1)))
    s = lambda v: (lambda t: np.interp(t * syll, np.arange(k), v))
    return tf(noise(d), lambda t, q: (np.exp(-.5 * ((q - s(a)(t)) / 130) ** 2) + .8 * np.exp(-.5 * ((q - s(b)(t)) / 230) ** 2) + .35 * bright * np.exp(-.5 * ((q - 5200) / 1100) ** 2)) * s(g)(t) ** 1.5 * np.abs(np.sin(np.pi * syll * t)) ** .5) * 2


def shepard(d, f, up=1., oct_=7, tones=1):
    """Montee sans fin : des octaves empilees, fortes au milieu."""
    t, y = tt(d), np.zeros(n_(d))
    for k in range(oct_):
        x = (k + up * t / d) % oct_
        q = f * 2 ** x
        y += np.sin(TAU * np.cumsum(q) / R) * np.exp(-.5 * ((x - oct_ * .42) / 1.25) ** 2) * (q < 12000)
    return y


def verb(x, t60, wet, lo=120, hi=5000, pre=.014, tail=None):
    tail = t60 * .8 if tail is None else tail
    n = n_(t60 * 1.15)
    t = np.arange(n) / R
    ir = rng.standard_normal(n) * 10 ** (-3 * t / t60) * np.minimum(1, t / .006) + lp(rng.standard_normal(n), 900) * 10 ** (-2.2 * t / t60) * .6
    ir = bp(ir, lo, hi)
    for _ in range(6): ir[int(u_(.004, .06) * R)] += u_(-1, 1) * 6
    ir /= np.sqrt((ir ** 2).sum())
    d = np.concatenate([x, np.zeros(n_(tail))])
    w = fftconvolve(d, ir)[:len(d)]
    return d + wet * np.concatenate([np.zeros(int(pre * R)), w])[:len(d)]


def rev(x): return x[::-1]


def fin(x, loud=-9.5, lim=2.2, fade=.03):
    """Niveau : la tranche de 50 ms la plus forte arrive a « loud » dB, comme les sons du jeu, puis un limiteur doux a -0,8 dB."""
    x = hp(x, 26)
    k = 2205
    m = max(1, len(x) // k)
    top = np.sqrt((x[:m * k].reshape(m, -1) ** 2).mean(1)).max() if len(x) >= k else rms(x)
    x = x / (top + 1e-12) * 10 ** (loud / 20)
    c = 10 ** (-.8 / 20)
    x = c * np.tanh(x / c * lim ** .25) / np.tanh(lim ** .25 * max(1, np.abs(x).max() / c)) if np.abs(x).max() > c * .8 else x
    p = np.abs(x)
    alive = np.nonzero(p > p.max() * 10 ** (-44 / 20))[0]
    x = x[:min(len(x), (alive[-1] if len(alive) else 0) + n_(.03))]
    f = min(len(x), n_(fade))
    f = min(len(x) // 2, max(f, len(x) // 7))
    x[-f:] *= np.linspace(1, 0, f) ** 1.5
    return x


# ---------------------------------------------------------------------------------------------- gestes communs
class Boss:
    """z : hauteur generale (1 = le boss ; plus grand = plus petit et plus aigu, pour les armes) ; w : part de la piece."""
    root, scale, room_, weight = 73.4, [0, 3, 7, 12, 15, 19], (1.6, 90, 2600), 1.

    def __init__(s, z=1., w=1.): s.z, s.w = z, w

    def note(s, i):
        k = len(s.scale) - 1
        return s.root * s.z ** .5 * 2 ** ((s.scale[i % k] + 12 * (i // k)) / 12)

    def room(s, x, wet=.35):
        t, lo, hi = s.room_
        return verb(x, t * (.30 + 1.3 * wet) * (.6 + .4 * s.w), wet * s.w, lo, hi) # un geste bref sonne dans une piece plus courte : les coups qui s'enchainent restent lisibles

    # chaque boss definit : air(d, f, v), strike(k), debris(d), tone(f, d), spark(d), voice(d, h), bed(d)
    def swing(s, v):
        d = [.62, .56, .70][v] / s.z ** .3
        return s.room(Track(d).add(s.air(d, [1, 1.14, .88][v])).add(s.spark(d * .6), d * .3, .22).b, .22)

    def rush(s, v):
        d = [.85, .74][v] / s.z ** .3
        return s.room(Track(d).add(s.air(d, 1.3 + .15 * v)).add(s.air(d * .7, 2.1), d * .2, .5).add(s.spark(d * .7), d * .2, .30).add(sub(70 * s.z, 46 * s.z, .18), d * .1, .5 * s.weight).b, .3)

    def slam(s, v):
        k = [1.25, 1.15, 1.4][v]
        x = Track(1.5).add(click(.8)).add(s.strike(k), .001, 1.35).add(sub(128 / k * s.z, 37 * s.z, .24 * k), 0, .80 * s.weight).add(rumble(1.3, 2400, 150, .30), .012, 1.1).add(s.debris(1.2), .04, .85)
        return s.room(x.b, .30)

    def blast(s, v):
        d = 1.7
        x = Track(d).add(crack(.8 + .3 * v), 0, .9).add(sub(170 * s.z, 34 * s.z, .36, glide=.05), 0, .85 * s.weight)
        x.add(tf(noise(d), lambda t, q: np.sqrt(200 / q) / (1 + (q / np.interp(t, [0, .06, .5, d], [7000, 3200, 700, 160])) ** 4)) * fall(d, .30, .001), 0, 2.4).add(s.strike(1), .003, .8).add(s.debris(1.4), .07, .8).add(s.spark(.7), .05, .5)
        return s.room(np.tanh(x.b * 1.3), .38)

    def nova(s, v):
        x, d = Track(3.1), 2.7
        x.add(rev(s.room(s.tone(s.note(4), .30) * .5, .6))[-n_(.34):], 0, .9).add(whoosh(.36, 900, .92, back=False), 0, .5)
        o = .34
        x.add(crack(.7), o, 1.).add(sub(150 * s.z, 29 * s.z, .65, 2.7, 2.2, .08), o, .95 * s.weight).add(rumble(2.4, 3200, 110, .7), o, 1.5)
        x.add(wind(1.5, fc((0, 2600), (.3, 900), (1, 180)), lambda u: np.exp(-u * 3.2) * np.minimum(1, u * 30), .9), o, 1.9)
        for i, k in enumerate((0, 2, 4, 5)): x.add(s.tone(s.note(k + 2), 2.3), o + .02 + i * .012, .60 / (1 + i * .22))
        x.add(s.strike(1.5), o + .002, .9).add(s.debris(2), o + .15, .7)
        return s.room(np.tanh(x.b * 1.1), .42)

    def bolt(s, v):
        x = Track(1.0).add(crack(1.1), 0, .8).add(s.spark(.6), 0, .9).add(s.strike(.75), .004, .6).add(sub(115 * s.z, 50 * s.z, .13), 0, .7 * s.weight).add(s.debris(.7), .05, .35)
        return s.room(x.b, .34)

    def charge(s, v):
        d = 2.1
        e = env(d, (0, 0), (.15, .25), (.9, 1), (.97, 1), (1, 0))
        x = s.bed(d) * e + shepard(d, s.root * s.z / 2, 1.6) * e ** 1.6 * .28 + wind(d, fc((0, 160), (.9, 2400), (1, 3600)), lambda u: u ** 2.4 * np.minimum(1, (1 - u) * 20), .5) * 1.1
        x *= 1 - .45 * (np.sin(TAU * np.cumsum(np.interp(tt(d) / d, [0, 1], [5, 26])) / R) > 0) * env(d, (0, 0), (.3, .6), (1, 1))
        return s.room(x, .22)

    def cast(s, v):
        x = Track(1.1).add(s.air(.45, 1.5), 0, .5).add(s.spark(.5), .06, .35)
        for i, k in enumerate([(0, 2, 4), (2, 3, 5)][v]): x.add(s.tone(s.note(k + 3), .8), .03 + i * .065, .6 - .1 * i)
        return s.room(x.b, .34)

    def heart(s, v):
        x = Track(1.0)
        for at, g in ((.02, 1.), (.27, .72)): x.add(sub(82 * s.z, 40 * s.z, .12, drive=2.4), at, 1.2 * g).add(s.strike(.8), at + .004, .16 * g).add(lp(noise(.2), 240) * fall(.2, .05), at, 1.4 * g)
        return s.room(x.b, .30)

    def hum(s, v):
        d = 3.6
        return s.room(s.bed(d) * env(d, (0, 0), (.3, 1), (.7, 1), (1, 0)), .25)

    def roar(s, v): return s.room(s.voice([2.5, 2.1][v], [1, 1.16][v]), .34)

    def pain(s, v):
        d = [.75, .62][v]
        return s.room(Track(1.0).add(s.voice(d, 1.45 + .2 * v), .02, .8).add(s.strike(.7), 0, .5).add(s.debris(.6), .03, .35).b, .28)

    def fall(s, v):
        d = 4.0
        x = Track(d).add(s.voice(3.0, .82), .05, .9).add(sub(90 * s.z, 24 * s.z, 1.1, 3.4, 2, .9), .6, .8 * s.weight).add(rumble(3.2, 700, 70, 1.3), .7, .9)
        for i, k in enumerate((5, 4, 2, 0)): x.add(s.tone(s.note(k), 1.7), .5 + i * .46, .34)
        x.add(s.debris(2.4), 1.2, .6).add(s.strike(1.5), 2.35, .7).add(sub(110 * s.z, 30 * s.z, .5), 2.35, 1.1 * s.weight)
        return s.room(np.tanh(x.b * 1.05), .42)

    def off(s, v):
        d = 1.2
        t = tt(d)
        g = np.sin(TAU * np.cumsum(s.note(5) * 2 ** (-2.6 * (t / d) ** 1.4)) / R)
        x = (g + .4 * np.tanh(3 * g)) * np.exp(-t / .45) * .5 + s.bed(d) * np.exp(-t / .3) * .7
        return s.room(Track(d).add(x).add(s.strike(.6), .0, .35).b, .32)

    motif = ((0, 0.), (2, .20), (4, .40))

    def sign(s, v):
        x = Track(2.3)
        for k, at in s.motif: x.add(s.tone(s.note(k + 5), 1.7), at, .7)
        return s.room(x.b, .42)

    def tick(s, v): return s.room(s.strike(.35 + .06 * v)[:n_(.18)] * fall(.18, .035), .12)

    def hit(s, v):
        x = Track(.5).add(click(1.)).add(s.strike([.55, .62, .5][v]), .001, .75).add(sub(150 * s.z ** .5, 62 * s.z ** .5, .055), 0, .9).add(bp(noise(.12), 180, 1500) * fall(.12, .022, .001), 0, 1.6).add(s.spark(.25), .01, .30)
        return s.room(x.b, .16)

    def win(s, v):
        x = Track(3.6)
        for i, (k, at) in enumerate(((0, 0), (2, .22), (4, .44), (5, .66), (7, 1.0))): x.add(s.tone(s.note(k + 3), 2.3 if i == 4 else 1.2), at, .55)
        for k in (0, 2, 4): x.add(s.tone(s.note(k), 2.4), 1.0, .4)
        x.add(sub(100, 44, .5), 1.0, .6 * s.weight).add(s.debris(2), 1.05, .3).add(s.air(.9, 1.2), .35, .3)
        return s.room(x.b, .40)

    def ting(s, v):
        x = Track(.95).add(rev(s.gleam(.24)), 0, .35).add(s.gleam(.75), .20, 1.)
        return s.room(x.b, .30)

    def gleam(s, d): return modal(2350 * s.z ** .3, CHIME, .16, d, .62) + .4 * wind(d, fc((0, 5200), (1, 8200)), lambda u: np.exp(-u * 9), .3, 512)


# ---------------------------------------------------------------------------------------------- les matieres
class Vaelkor(Boss):
    """Corium : lave qui cloque, croute qui craque, grande lame d'acier, four."""
    def air(s, d, f, v=0):
        t = tt(d)
        flame = lp(noise(d), 900) * lfo(d, 24, .1, 1.2) * env(d, (0, 0), (.45, 1), (1, 0))
        return whoosh(d, 250 * f * s.z, .52, 1.2, .35, 17) + flame * .55
    def strike(s, k):
        x = Track(1.1).add(modal(172 * s.z / k ** .6, STEEL, .34 * k, 1.1, .74), 0, .55)
        for i in range(4): x.add(bp(noise(.09), 140, 2600) * fall(.09, .014, .0006), i * u_(.008, .022), 1.5 - .3 * i)
        return x.b
    def debris(s, d): return grit(d, int(110 * d), 160, 2400, (.002, .011), lambda u: np.exp(-u * 3.6)) * 1.1 + bubbles(d, int(7 * d) + 1, 90, 260, lambda u: np.exp(-u * 2)) * .6
    def tone(s, f, d):
        t = tt(d)
        y = sum(np.sin(TAU * f * k * (1 + .003 * q) * t + u_(0, 6)) / k ** 1.05 for k in range(1, 12) for q in (-1, 1) if f * k < 5000)
        return np.tanh(y * .9 * (1 + .25 * np.sin(TAU * 6.5 * t))) * np.minimum(1, t / .03) * np.exp(-t / (d * .38)) * .8
    def spark(s, d): return grit(d, int(170 * d), 1100, 5200, (.0004, .0018), lambda u: np.exp(-u * 2.4), 3) * 1.3 + hp(noise(d), 3200) * fall(d, d * .2, .02) * .16
    def bed(s, d):
        t = tt(d)
        return rumble(d, 260, 220, 9) * 1.5 + bubbles(d, int(15 * d), 80, 330) * .5 + np.tanh(2 * np.sin(TAU * s.root * s.z / 2 * t) + np.sin(TAU * s.root * s.z * 1.004 * t)) * .35 + grit(d, int(26 * d), 1400, 5000, (.0004, .0015)) * .6
    def voice(s, d, h):
        x = throat(d, fc((0, 52 * h), (.3, 86 * h), (.7, 74 * h), (1, 40 * h)), ((curve((0, 330), (.35, 610), (1, 300)), 120, 1.), (curve((0, 820), (.35, 1220), (1, 720)), 170, .7), (curve((0, 2100), (1, 1900)), 320, .22)), .85, .30, 4.2)
        return x + lp(noise(d), 700) * lfo(d, 19, .1, 1) * env(d, (0, 0), (.3, .5), (1, 0)) * .8


class Donar(Boss):
    """Tokamak : bobines qui sifflent, arcs, enclume, tonnerre."""
    root, scale, room_ = 82.4, [0, 4, 7, 12, 16, 19], (2.0, 110, 5200)
    def air(s, d, f, v=0): return whoosh(d, 330 * f * s.z, .5, 1.3, .26) + arc(d, 70, env(d, (0, .05), (.5, 1), (1, .05))) * .15
    def strike(s, k): return modal(372 * s.z / k ** .7, ANVIL, .42 * k, 1.5, .80) * .8 + np.pad(click(1.4, 600, 9000), (0, n_(1.5) - n_(.03)))
    def debris(s, d): return arc(d, 60, np.exp(-tt(d) / (d * .3))) * .8 + rumble(d, 900, 110, d * .4, 9) * 1.0
    def tone(s, f, d):
        t = tt(d)
        y = sum(np.sin(TAU * f * k * t * (1 + .0014 * q) + u_(0, 6)) / k for k in (1, 2, 3, 5, 7, 9) for q in (-1, 1) if f * k < 9000)
        whine = np.sin(TAU * f * 12.02 * t) * .10 * (f * 12 < 7000)
        return (np.tanh(y * 1.1) * .7 + whine) * np.minimum(1, t / .012) * np.exp(-t / (d * .36))
    def spark(s, d): return arc(d, 170, np.exp(-tt(d) / (d * .35))) * 1.1
    def bed(s, d):
        t = tt(d)
        w = np.interp(t / d, [0, 1], [380, 2300])
        return np.sin(TAU * np.cumsum(w) / R + 1.4 * np.sin(TAU * 100 * t)) * .22 + np.tanh(3 * np.sin(TAU * 50 * t) + 2 * np.sin(TAU * 100 * t)) * .30 + arc(d, 45) * .45 + rumble(d, 300, 260, 9) * .8
    def voice(s, d, h):
        x = throat(d, fc((0, 72 * h), (.25, 118 * h), (.7, 104 * h), (1, 55 * h)), ((curve((0, 430), (.3, 760), (1, 380)), 130, 1.), (curve((0, 980), (.3, 1420), (1, 900)), 190, .7), (curve((0, 2700), (1, 2500)), 380, .3)), .55, .22, 3.6)
        return x + brass(d, 82.4 * h, (.15, .5), 7) * .10 + rumble(d, 1400, 100, d * .5, 9) * .9 + arc(d, 60, env(d, (0, 0), (.3, .6), (1, 0))) * .3


class Bakel(Boss):
    """Resine : gouttes, tuyaux creux, presse hydraulique, matiere qui s'etire."""
    root, scale, room_ = 103.8, [0, 1, 5, 7, 12, 13], (.75, 110, 2200)
    def air(s, d, f, v=0):
        return whoosh(d, 205 * f * s.z, .52, 1.3, .16, 0, .30) + wind(d, fc((0, 210 * s.z), (.5, 560 * f * s.z), (1, 170 * s.z)), lambda u: np.sin(np.pi * u) ** 1.4, .10) * 1.8 * lfo(d, 40, .4, 1.1)
    def strike(s, k):
        x = Track(.8).add(modal(104 * s.z / k ** .6, TUBE, .075 * k, .6, .74), 0, 1.2).add(modal(296 * s.z, STEEL[:6], .07, .4, .6), .004, .35).add(squelch(.22, 420 * s.z, 1150 * s.z), .012, .9)
        return x.add(bp(noise(.16), 420, 3000) * fall(.16, .028, .001), 0, 1.0).b
    def debris(s, d):
        x = Track(d).add(bubbles(d, int(22 * d), 170, 800, lambda u: np.exp(-u * 2.6)), 0, .9)
        for _ in range(int(5 * d)): x.add(squelch(u_(.08, .2), u_(260, 600), u_(700, 1500)), u_(0, .8) ** 1.6 * d, u_(.2, .6))
        return x.b
    def tone(s, f, d): return fm(d, f * 2, 1.41, 2.6, d * .28, 1.0) * .7 + fm(d, f, .5, 1.6, d * .34, 1.06) * .7 + np.pad(bubble(f * 3, .08), (0, max(0, n_(d) - n_(.08))))[:n_(d)] * .4
    def spark(s, d): return hp(noise(d), 2400) * fall(d, d * .22, .012) * .45 + squelch(d, 500 * s.z, 1300 * s.z, .55)
    def bed(s, d):
        t = tt(d)
        motor = np.tanh(4 * np.sin(TAU * 47 * t) * (1 + .5 * np.sin(TAU * 5.9 * t)))
        return bubbles(d, int(30 * d), 90, 520) * .8 + lp(motor, 420) * .40 + rumble(d, 240, 200, 9) * .7 + squelch(d, 240, 620, .35)
    def voice(s, d, h):
        x = throat(d, fc((0, 46 * h), (.3, 70 * h), (.65, 58 * h), (1, 34 * h)), ((curve((0, 260), (.2, 720), (.42, 380), (.62, 840), (1, 240)), 100, 1.), (curve((0, 760), (.2, 1300), (.42, 820), (.62, 1420), (1, 640)), 150, .6)), .8, .16, 3.8)
        t = tt(d)
        return x * (.55 + .45 * np.sin(TAU * np.cumsum(np.interp(t / d, [0, .5, 1], [11, 19, 8])) / R) ** 2) + bubbles(d, int(34 * d), 110, 640) * .5
    def gleam(s, d): return modal(1180, TUBE, .09, d, .7) + fm(d, 1760, 1.41, 2, .13) * .6


class Orlogar(Boss):
    """Horloge : cloches, cliquets, ressorts, engrenages qui tombent."""
    root, scale, room_, weight = 98.0, [0, 3, 7, 8, 12, 15], (2.6, 140, 4600), .85
    motif = ((4, 0.), (2, .34), (3, .68), (0, 1.02))
    def air(s, d, f, v=0): return whoosh(d, 340 * f * s.z, .5, 1., .5) + ratchet(d, 46, 18, 2300 * s.z, .16) * env(d, (0, .2), (.5, 1), (1, .2))
    def strike(s, k): return Track(1.7).add(modal(228 * s.z / k ** .7, BELL, .55 * k, 1.7, .78), 0, .6).add(modal(690 * s.z, STEEL, .075, .5), 0, .6).add(click(1.2, 700, 8000)).b
    def debris(s, d):
        x = Track(d)
        for _ in range(int(9 * d) + 2):
            at, f, g, gap = u_(0, .5) * d, u_(1100, 4300), u_(.2, .7), u_(.05, .12)
            while g > .05 and at < d: x.add(modal(f * u_(.985, 1.015), STEEL[:5], .030, .2, .62), at, g); at += gap; gap *= .74; g *= .62
        return x.b
    def tone(s, f, d): return modal(f * 2, BELL, d * .42, d, .80, .0016, .002) * .9 + np.pad(click(.5, 1500, 7000), (0, max(0, n_(d) - n_(.03))))[:n_(d)]
    def spark(s, d): return spring(d, 170 * s.z) * .7 + ratchet(d, 60, 22, 2900 * s.z, .28)
    def bed(s, d):
        t = tt(d)
        return ratchet(d, 7, 24, 1500, .55) + rumble(d, 260, 230, 9) * .8 + modal(98 * s.z, BELL, 3, d, .7) * .16 + lp(saw(TAU * 31 * t), 300) * .25
    def voice(s, d, h):
        b = modal(98 * h, BELL, d * .6, d, .84)
        x = throat(d, fc((0, 49 * h), (.35, 60 * h), (1, 36 * h)), ((curve((0, 300), (.4, 560), (1, 280)), 120, 1.), (curve((0, 1100), (.4, 1500), (1, 1000)), 220, .5)), .9, .12, 3.4)
        return x * .75 + rev(b) * .5 * env(d, (0, 0), (.42, 1), (.45, 0), (1, 0)) + Track(d).add(b, d * .42, .7).b + ratchet(d, 14, 58, 860, .5) * env(d, (0, 0), (.45, 1), (1, 0))
    def gleam(s, d): return modal(1568 * s.z ** .3, BELL, .22, d, .7) + ratchet(d, 1, 1, 3800, .4)


class Vesper(Boss):
    """Soie, fioles, chuchotements, boite a musique."""
    root, scale, room_, weight = 185.0, [0, 3, 7, 11, 12, 15], (1.5, 220, 7500), .55
    motif = ((5, 0.), (3, .17), (4, .34), (1, .62))
    def air(s, d, f, v=0): return whoosh(d * .8 if d > .3 else d, 520 * f * s.z, .42, 1., .62, 0, .5)
    def strike(s, k):
        x = Track(.9).add(modal(1480 * s.z / k ** .5, GLASS, .14 * k, .9, .66), 0, .55).add(hp(noise(.12), 3600) * fall(.12, .020, .0008), 0, .8)
        return x.add(wind(.18, fc((0, 7200), (1, 2600)), lambda u: np.exp(-u * 5), .35, 512), 0, .9).add(sub(180, 88, .05), 0, .5).b
    def debris(s, d):
        x = Track(d)
        for _ in range(int(20 * d) + 4): x.add(modal(u_(1900, 6200), GLASS[:4], u_(.02, .07), .35, .55), u_(0, 1) ** 2.1 * d * .9, u_(.08, .5))
        return x.b
    def tone(s, f, d):
        k = modal(f * 2, [1, 2.0, 3.0, 5.6, 8.9], d * .24, d, .52, .0012, .0015)
        t = tt(d)
        return k * .9 + sum(np.sin(TAU * f * 2 * r * t + 2 * np.sin(TAU * 4.5 * t) * .03) for r in (1, 1.498)) * .10 * np.minimum(1, t / .12) * np.exp(-t / (d * .45))
    def spark(s, d): return whisper(d, 9) * env(d, (0, 0), (.2, 1), (1, 0)) * .6 + grit(d, int(60 * d), 3500, 9000, (.0008, .004), lambda u: np.exp(-u * 2)) * .4
    def bed(s, d):
        t = tt(d)
        pad = sum(np.sin(TAU * f * (1 + .002 * q) * t + u_(0, 6)) for f in (92.5, 185, 196, 277.2) for q in (-1, 1)) * .07
        return pad + whisper(d, 6) * .5 + grit(d, int(50 * d), 2500, 8000, (.001, .006)) * .35 + rumble(d, 200, 180, 9) * .5
    def voice(s, d, h):
        x = throat(d, fc((0, 330 * h), (.22, 640 * h), (.55, 560 * h), (1, 250 * h)), ((curve((0, 800), (.3, 1250), (1, 700)), 220, 1.), (curve((0, 1500), (.3, 2100), (1, 1300)), 300, .8), (curve((0, 3300), (1, 3100)), 420, .5)), .40, .55, 2.2, ((1, 1.), (1.06, .7), (.5, .45), (1.5, .35)))
        return x * .8 + rev(x) * .3 * env(d, (0, 1), (.4, 0), (1, 0)) + whisper(d, 8) * .6 * env(d, (0, .3), (.5, 1), (1, 0)) + throat(d, fc((0, 82), (.3, 120), (1, 60)), ((curve((0, 420), (1, 380)), 140, 1.),), .8, .2, 3) * .35
    def gleam(s, d): return modal(3140, GLASS, .13, d, .6) + wind(d, fc((0, 9000), (1, 5200)), lambda u: np.exp(-u * 7), .25, 512) * .8


class Rufus(Boss):
    """Coeur critique : clics Geiger, infra-basses, demi-spheres de beryllium, beton, bassin."""
    root, scale, room_, weight = 69.3, [0, 1, 7, 8, 12, 13], (3.0, 45, 2000), 1.35
    def air(s, d, f, v=0): return whoosh(d, 165 * f * s.z, .54, 1.5, .14, 11, .6) + np.sin(TAU * 41 * s.z * tt(d)) * env(d, (0, 0), (.55, .7), (1, 0)) * .55
    def strike(s, k):
        x = Track(1.4).add(modal(498 * s.z / k ** .5, SHELL, .30 * k, 1.4, .72, .006), 0, .5).add(sub(96 * s.z / k, 29 * s.z, .34 * k), 0, .9)
        for i in range(3): x.add(bp(noise(.14), 90, 1300) * fall(.14, .030, .001), i * .014, 1.3 - .3 * i)
        return x.b
    def geiger(s, d, n, dens=None): return hp(grit(d, n, 1900, 4600, (.0003, .0009), dens, .7), 900) * 1.5
    def debris(s, d): return grit(d, int(80 * d), 90, 1100, (.004, .018), lambda u: np.exp(-u * 3.4)) * 1.2 + s.geiger(d, int(34 * d), lambda u: np.exp(-u * 2)) * .5
    def tone(s, f, d):
        t = tt(d)
        y = sum(np.sin(TAU * f * k * (1 + .004 * q) * t + u_(0, 6)) / k ** 1.5 for k in (1, 2, 3, 4) for q in (-1, 0, 1))
        glow = sum(np.sin(TAU * f * k * t + u_(0, 6)) * (1 + np.sin(TAU * u_(3, 9) * t)) for k in (16, 19, 24, 32) if f * k < 7000) * .05
        return (y * .55 + glow) * np.minimum(1, t / .05) * np.exp(-t / (d * .42))
    def spark(s, d): return s.geiger(d, int(130 * d) + 8, lambda u: np.exp(-u * 2)) + np.tanh(4 * np.sin(TAU * 120 * tt(d))) * fall(d, d * .16) * .16
    def bed(s, d):
        t = tt(d)
        wob = np.sin(TAU * 34.6 * s.z * t + 1.6 * np.sin(TAU * 2.4 * t)) * .8 + np.sin(TAU * 69.3 * s.z * t) * .3
        return np.tanh(wob * 1.6) * .75 + s.geiger(d, int(60 * d), lambda u: .2 + u ** 2) * .8 + rumble(d, 200, 170, 9) * .8 + s.tone(s.root * 4, d) * .12
    def voice(s, d, h):
        x = throat(d, fc((0, 32 * h), (.3, 47 * h), (.7, 42 * h), (1, 25 * h)), ((curve((0, 190), (.35, 340), (1, 170)), 90, 1.), (curve((0, 520), (.35, 820), (1, 460)), 150, .75), (curve((0, 1700), (1, 1500)), 300, .2)), 1., .22, 5.2, ((1, 1.), (2.01, .5), (1.5, .5)))
        t = tt(d)
        horn = np.tanh(2 * np.sin(TAU * np.cumsum(np.interp(t / d, [0, .35, .7, 1], [196, 311, 294, 156]) * h) / R)) * env(d, (0, 0), (.3, 1), (.75, .8), (1, 0))
        return x + lp(horn, 1100) * .22 + sub(60, 26, d * .4, d, 2, .3) * .5
    def gleam(s, d): return modal(1950, SHELL, .18, d, .66, .008) + s.geiger(d, 14, lambda u: np.exp(-u * 5)) * .6

    def step(s, v): return s.room(Track(.7).add(s.strike([.62, .56, .68][v]), 0, 1.).add(sub(74, 27, .16), 0, .9).add(s.debris(.6), .03, .6).b, .22)


class Uriel(Boss):
    """Lumiere : choeur, cloches de verre, orgue, plumes, trompettes."""
    root, scale, room_, weight = 130.8, [0, 4, 7, 11, 12, 16], (3.3, 190, 7000), .7
    motif = ((0, 0.), (2, .22), (4, .44), (3, .66))
    def air(s, d, f, v=0): return whoosh(d, 520 * f * s.z, .5, .8, .8, 33, .6) + modal(1046 * s.z ** .3, CHIME, .22, d, .6) * env(d, (0, 0), (.45, 1), (1, 1)) * .14
    def strike(s, k): return Track(1.9).add(modal(784 * s.z / k ** .6, CHIME, .55 * k, 1.9, .70, .0018), 0, .55).add(sub(132, 58, .16 * k), 0, .7).add(click(.9, 1500, 10000)).add(hp(noise(.2), 2500) * fall(.2, .03, .001), 0, .35).b
    def debris(s, d):
        x = Track(d)
        for _ in range(int(15 * d) + 3): x.add(modal(s.note(int(u_(12, 22))) * 1.0, CHIME[:4], u_(.08, .22), .8, .5), u_(0, 1) ** 1.5 * d * .85, u_(.06, .32))
        return x.b
    def tone(s, f, d): return choir(d, [f * 2], 'ah', 3, min(.12, d * .2), min(.8, d * .6)) * .5 * np.exp(-tt(d) / (d * .6)) + modal(f * 4, CHIME, d * .30, d, .58, .0012, .002) * .5
    def spark(s, d): return choir(d, [s.note(8), s.note(10)], 'ee', 2, d * .3, d * .5) * .5 + s.debris(d) * .5
    def bed(s, d):
        t = tt(d)
        org = sum(np.sin(TAU * f * k * t + u_(0, 6)) / k ** .8 for f in (65.4, 98, 130.8, 196) for k in (1, 2, 4, 8)) * .07
        return org + choir(d, [130.8, 196, 246.9, 293.7], 'oh', 2, .5, .5) * .5 + s.debris(d) * .12
    def voice(s, d, h):
        c = choir(d, [130.8 * h, 164.8 * h, 196 * h, 246.9 * h, 392 * h], 'ah', 3, .12, d * .45) * .9
        x = c * env(d, (0, .3), (.2, 1), (.7, .9), (1, .4)) + brass(d, 130.8 * h, (.1, .45), 8) * .16 + brass(d, 196 * h, (.12, .5), 8) * .12
        return np.tanh(x * 1.3) + Track(d).add(sub(76, 40, .5), .05, .4).b
    def gleam(s, d): return modal(2637, CHIME, .28, d, .58) + modal(3951, CHIME[:4], .20, d, .5) * .5


class Ylem(Boss):
    """Le vide avant le temps : sons a l'envers, infra-basses, os, grains d'etoiles."""
    root, scale, room_, weight = 58.27, [0, 2, 6, 8, 12, 14], (3.8, 55, 4200), 1.2
    motif = ((0, 0.), (3, .30), (1, .60), (4, .90))
    def air(s, d, f, v=0): return whoosh(d, 300 * f * s.z, .30, 1.2, .40, 0, .5, True) + np.sin(TAU * np.cumsum(np.interp(tt(d) / d, [0, .8, 1], [130, 44, 30]) * s.z) / R) * env(d, (0, 0), (.75, .6), (1, 0)) * .5
    def strike(s, k):
        x = Track(1.2).add(modal(216 * s.z / k ** .5, BONE, .045 * k, .4, .75), 0, 1.1).add(sub(78 * s.z / k ** .5, 24 * s.z, .36 * k), 0, 1.1)
        return x.add(modal(932 * s.z, SHELL, .20, 1., .5, .01), .006, .22).add(bp(noise(.1), 200, 2400) * fall(.1, .015, .0006), 0, 1.2).b
    def debris(s, d):
        x = Track(d)
        for _ in range(int(30 * d)):
            g = np.sin(TAU * s.root * int(u_(8, 60)) * tt(.09) + u_(0, 6)) * np.exp(-tt(.09) / .02)
            x.add(rev(g) if rng.random() < .5 else g, u_(0, 1) ** 1.6 * d * .9, u_(.05, .32))
        return x.b + grit(d, int(24 * d), 180, 900, (.003, .010), lambda u: np.exp(-u * 3)) * .8
    def tone(s, f, d):
        t = tt(d)
        y = sum(np.sin(TAU * f * 2 * r * t + u_(0, 6)) * (1 + .5 * np.sin(TAU * u_(.5, 2.5) * t + u_(0, 6))) for r in (.5, 1, 1.003, 1.498, 2.007, 3.02, 4.1)) * .16
        return y * np.minimum(1, t / (d * .12)) * np.exp(-np.maximum(0, t - d * .12) / (d * .36)) + Track(d).add(rev(modal(f * 4, SHELL, d * .10, d * .24, .6)), 0, .22).b
    def spark(s, d): return chirp(d, 3400, 160, d * .4) * lfo(d, 60, 0, 1) * .5 + s.debris(d) * .8
    def bed(s, d):
        t = tt(d)
        return np.tanh(1.5 * np.sin(TAU * 29.1 * s.z * t + .8 * np.sin(TAU * .7 * t)) + .7 * np.sin(TAU * 58.4 * s.z * t)) * .8 + s.debris(d) * .22 + wind(d, fc((0, 500), (.5, 1100), (1, 600)), lambda u: np.ones_like(u), .22) * .35 + choir(d, [116.5, 131], 'oo', 2, .6, .5) * .3
    def voice(s, d, h):
        c = choir(d, [58.27 * h, 87.3 * h, 116.5 * h, 164.8 * h], 'oh', 3, .2, .4)
        x = throat(d, fc((0, 28 * h), (.4, 40 * h), (1, 23 * h)), ((curve((0, 240), (.45, 520), (1, 200)), 110, 1.), (curve((0, 900), (.45, 1250), (1, 760)), 200, .5)), .9, .30, 3.8, ((1, 1.), (2, .6), (3.01, .3)))
        s_ = Track(d).add(rev(c), 0, .55).add(c, d * .25, .5).b
        return x * .8 + s_ * env(d, (0, .2), (.45, 1), (1, .2)) + sub(64, 24, d * .35, d, 2, .5) * .5
    def gleam(s, d): return modal(1864, SHELL, .16, d, .6, .01) * .8 + modal(2794, CHIME, .18, d, .5) * .4


BOSS = {'vaelkor': Vaelkor, 'donar': Donar, 'bakel': Bakel, 'orlogar': Orlogar, 'vesper': Vesper, 'rufus': Rufus, 'uriel': Uriel, 'ylem': Ylem}
# role : nombre de versions, niveau
ROLES = {'swing': (3, -10.5), 'rush': (2, -10), 'slam': (3, -7.5), 'blast': (2, -7), 'nova': (1, -6.5), 'bolt': (2, -8), 'charge': (1, -12), 'cast': (2, -12), 'heart': (1, -9.5), 'hum': (1, -17), 'roar': (2, -8), 'pain': (2, -9.5),
         'fall': (1, -7.5), 'off': (1, -12.5), 'sign': (1, -12), 'tick': (3, -14), 'hit': (3, -9), 'win': (1, -11), 'ting': (1, -13.5)}


# ---------------------------------------------------------------------------------------------- les dix armes : la matiere du boss, en plus petit et plus sec
class Arm:
    def __init__(s, boss, z, d, f, skills): s.boss, s.z, s.d, s.f, s.skills = boss, z, d, f, skills
    def m(s): return BOSS[s.boss](s.z, .55)
    def swing(s, v):
        b, d = s.m(), s.d * [1, .92, 1.1][v]
        return b.room(Track(d + .1).add(b.air(d, s.f * [1, 1.12, .92][v])).add(b.spark(d * .5), d * .35, .16).b, .2)
    def hit(s, v): return s.m().hit(v)
    def draw(s, v):
        b = s.m()
        return b.room(Track(1.0).add(wind(.26, fc((0, 1800), (1, 5200)), lambda u: u ** 1.4 * np.minimum(1, (1 - u) * 12), .35, 512), 0, .8).add(b.gleam(.7), .22, .6).add(b.tone(b.note(5), .7), .22, .35).add(b.spark(.4), .24, .25).b, .3)
    def kill(s, v):
        b = s.m()
        x = Track(1.3).add(b.strike(.9), 0, .8).add(sub(120, 45, .16), 0, .9).add(b.debris(1.0), .03, .6)
        for i, k in enumerate((4, 5)): x.add(b.tone(b.note(k), 1.0), .05 + i * .10, .4)
        return b.room(x.b, .34)
    def skill(s, v): return s.skills[0](s.m())
    def skill2(s, v): return s.skills[1](s.m())


def chord(b, x, at, d, g, *ks):
    for i, k in enumerate(ks): x.add(b.tone(b.note(k), d), at + i * .012, g)
    return x


def wave_(b):  # vague de corium : la lame part, le sol s'ouvre et court devant
    x = Track(2.2).add(b.air(.5, .9), 0, 1.).add(b.strike(1.3), .30, .9).add(sub(130, 38, .4), .30, 1.3).add(crack(.7), .30, .5)
    for i in range(9): x.add(bp(noise(.3), 90, 1700 - i * 110) * fall(.3, .06, .003), .36 + i * .085, 1.5 - i * .11).add(bubbles(.3, 4, 90, 300), .36 + i * .085, .5)
    return b.room(np.tanh(x.add(b.debris(1.5), .4, .6).b), .4)
def thunder_(b):
    x = Track(2.6).add(arc(.18, 260), 0, .8).add(crack(.55), .14, 1.4).add(crack(.9), .20, .7).add(b.strike(1.2), .145, .8).add(sub(150, 33, .5), .14, 1.4).add(rumble(2.3, 2400, 80, .75, 9), .16, 1.6).add(arc(1.3, 80, np.exp(-tt(1.3) / .4)), .2, .5)
    return b.room(np.tanh(x.b * 1.2), .4)
def press_(b):
    x = Track(2.4).add(hp(noise(.22), 1800) * env(.22, (0, .1), (.9, 1), (1, 0)), 0, .4).add(b.strike(1.5), .2, 1.1).add(sub(105, 32, .4), .2, 1.4).add(squelch(.5, 300, 900), .22, 1.2).add(squelch(1.1, 520, 210), .6, .8).add(bubbles(1.8, 34, 110, 620, lambda u: np.exp(-u * 2)), .35, .8)
    return b.room(np.tanh(x.b), .3)
def halt_(b):  # l'heure s'arrete : cloche, ressort qui se bloque, silence qui tremble
    x = Track(3.2).add(rev(modal(196, BELL, .5, .5)), 0, .5).add(b.strike(1.5), .5, 1.).add(modal(98, BELL, 1.6, 2.6, .8), .5, .9).add(sub(98, 40, .5), .5, .8)
    for i in range(6): x.add(modal(1500 if i % 2 else 1180, STEEL[:5], .02, .1), .62 + i * .36, .5 - i * .05)
    return b.room(x.b, .4)
def vanish_(b):
    x = Track(1.5).add(whisper(1.0, 10) * env(1.0, (0, 1), (.4, .8), (1, 0)), 0, 1.).add(whoosh(.7, 1100, .25, .5, 1.1), .05, .9).add(rev(modal(2600, GLASS, .16, .5)), .1, .4)
    return b.room(chord(b, x, .45, .9, .35, 6, 8).b, .4)
def stab_(b): return b.room(Track(1.2).add(b.air(.22, 1.6), 0, .8).add(b.strike(.8), .10, 1.2).add(sub(140, 60, .09), .10, 1.).add(b.debris(.9), .12, .8).add(b.voice(.5, 1.5), .11, .25).b, .3)
def ray_(b):  # rayon Tcherenkov : les demi-spheres se touchent, l'eau s'allume
    d = 1.5
    t = tt(d)
    hum = np.tanh(2.5 * np.sin(TAU * 138.6 * t + 3 * np.sin(TAU * 69.3 * t))) * np.exp(-t / .35) + sum(np.sin(TAU * f * t + u_(0, 6)) for f in (1108, 1661, 2217, 3322)) * .16 * np.exp(-t / .28)
    x = Track(1.9).add(modal(1250, SHELL, .12, .5), 0, .6).add(click(1.)).add(hum, .07, .8).add(sub(140, 34, .3), .07, 1.1).add(wind(.7, fc((0, 5200), (1, 700)), lambda u: np.exp(-u * 4), .5, 512), .07, 1.).add(b.geiger(1.3, 90, lambda u: np.exp(-u * 3)), .08, .7)
    return b.room(x.b, .4)
def blink_(b): return b.room(Track(.9).add(rev(modal(700, SHELL, .10, .22)), 0, .7).add(chirp(.18, 300, 2400, .1), .04, .4).add(sub(110, 48, .10), .2, .9).add(b.geiger(.4, 30, lambda u: np.exp(-u * 3)), .2, .8).add(modal(1050, SHELL, .10, .4), .2, .4).b, .3)
def dawn_(b):
    x = Track(1.7).add(b.air(.55, 1.1), 0, .9).add(choir(1.2, [b.note(5), b.note(7), b.note(9)], 'ah', 2, .06, .8), .08, .7).add(modal(1046, CHIME, .5, 1.5), .10, .5)
    return b.room(x.b, .42)
def judge_(b):
    x = Track(2.8).add(modal(261.6, BELL, 1.4, 2.7, .8), 0, .9).add(brass(1.1, 130.8), .05, .16).add(brass(1.1, 196), .07, .12).add(sub(100, 46, .3), 0, .8)
    return b.room(x.add(choir(1.9, [b.note(3), b.note(5), b.note(7)], 'ah', 2, .3, .8), .2, .7).b, .42)
def stars_(b):
    x = Track(1.9).add(b.air(.5, 1.2), 0, .6)
    for i in range(6): x.add(modal(b.note(5 + i) * 4, CHIME[:5], .16, .6, .55), .06 + i * .085, .42).add(chirp(.26, 3200 - i * 260, 500, .12), .06 + i * .085, .10)
    return b.room(x.b, .45)
def abyss_(b):
    d = 2.0
    x = Track(2.4).add(b.bed(d) * env(d, (0, 0), (.2, .8), (1, 1)), 0, .8).add(wind(d, fc((0, 2600), (1, 120)), lambda u: np.sin(np.pi * u) ** .6, .4), 0, 1.).add(rev(b.debris(1.6)), .3, .9)
    return b.room(x.add(shepard(d, 29, -1.8) * env(d, (0, 0), (.3, 1), (1, .3)), 0, .35).b, .35)
def reap_(b): return b.room(Track(1.7).add(b.air(.7, .8), 0, 1.1).add(whoosh(.6, 700, .5, .7, .9), .10, .8).add(rev(modal(622, SHELL, .2, .4)), 0, .3).add(choir(1.1, [116.5, 174.6, 233], 'oo', 3, .1, .7), .25, .8).add(sub(90, 34, .2), .34, .9).b, .42)
def bones_(b):
    x = Track(2.0).add(sub(80, 26, .5), 0, 1.1).add(modal(116.5, BELL, .9, 1.9, .75), 0, .5)
    for k in range(3):
        for _ in range(6): x.add(modal(u_(180, 420), BONE, .035, .2), .10 + k * .20 + u_(0, .07), u_(.4, .9))
        x.add(bp(noise(.25), 100, 1400) * fall(.25, .05, .002), .10 + k * .20, 1.4)
    return b.room(x.b, .38)
def light_(b):
    x = Track(2.1).add(b.air(.6, .8), 0, 1.).add(brass(1.3, 116.5, (.08, .4), 9), .12, .26).add(brass(1.3, 174.6, (.08, .4), 9), .12, .2).add(sub(110, 36, .4), .14, 1.1).add(choir(1.5, [233, 293.7, 349.2], 'ah', 2, .05, .9), .14, .6)
    return b.room(np.tanh(x.b), .42)
def womb_(b):
    d = 2.1
    x = Track(3.4).add(choir(d, [116.5, 174.6, 233, 349.2], 'oo', 3, .5, .2) * env(d, (0, .2), (1, 1)), 0, .9).add(shepard(d, 58, 1.5) * env(d, (0, 0), (1, 1)), 0, .25).add(crack(.6), d, .9).add(sub(150, 28, .6), d, 1.6)
    return b.room(np.tanh(chord(b, x.add(rumble(1.2, 2600, 90, .5), d, 1.3), d, 1.2, .4, 3, 5, 7).b), .42)


ARMS = {
    'vaelkor_greatsword': Arm('vaelkor', 1.25, .56, 1.0, (wave_,)), 'donar_hammer': Arm('donar', 1.2, .58, .85, (thunder_,)), 'polymer_maul': Arm('bakel', 1.2, .62, .95, (press_,)), 'minute_hand': Arm('orlogar', 1.3, .50, 1.15, (halt_,)),
    'vesper_needle': Arm('vesper', 1.15, .36, 1.2, (vanish_, stab_)), 'slotin_screwdriver': Arm('rufus', 1.7, .44, 1.7, (ray_, blink_)), 'fiat_lux': Arm('uriel', 1.15, .48, 1.05, (dawn_, judge_)),
    'axis_blade': Arm('ylem', 1.5, .48, 1.2, (stars_, abyss_)), 'axis_scythe': Arm('ylem', 1.3, .60, .95, (reap_, bones_)), 'axis_dawn': Arm('ylem', 1.1, .66, .75, (light_, womb_)),
}
ARM_ROLES = {'swing': (3, -12), 'hit': (3, -10), 'draw': (1, -15), 'kill': (1, -11), 'skill': (1, -8.5), 'skill2': (1, -8.5)}


def jobs():
    o = [(f'{b}_{r}', n, loud, b, r) for b in BOSS for r, (n, loud) in ROLES.items()] + [('rufus_step', 3, -9, 'rufus', 'step')]
    return o + [(f'arm_{a}_{r}', n, loud, a, r) for a, k in ARMS.items() for r, (n, loud) in ARM_ROLES.items() if r != 'skill2' or len(k.skills) > 1]


def make(job):
    global rng
    name, n, loud, who, role = job
    out = []
    for v in range(n):
        f = name + (str(v + 1) if n > 1 else '')
        rng = np.random.default_rng(zlib.crc32(f.encode()))
        x = fin(np.nan_to_num(getattr(BOSS[who]() if who in BOSS else ARMS[who], role)(v)), loud)
        p = os.path.join(DIR, 'sounds', f + '.ogg')
        subprocess.run([FFMPEG, '-y', '-v', 'error', '-f', 'f32le', '-ar', str(R), '-ac', '1', '-i', '-', '-c:a', 'libvorbis', '-q:a', '2', '-map_metadata', '-1', '-fflags', '+bitexact', '-flags:a', '+bitexact', p], input=x.astype(np.float32).tobytes(), check=True)
        out.append(f)
    return name, out


if __name__ == '__main__':
    os.makedirs(os.path.join(DIR, 'sounds'), exist_ok=True)
    every = jobs()
    want = [j for j in every if len(sys.argv) < 2 or sys.argv[1] in j[0]]
    with ProcessPoolExecutor() as ex: done = dict(ex.map(make, want, chunksize=1))
    index = {name: {'sounds': [f'uranium_boss:{name}{v + 1 if n > 1 else ""}' for v in range(n)]} for name, n, *_ in every}
    with open(os.path.join(DIR, 'sounds.json'), 'w', encoding='utf-8', newline='\n') as f: json.dump(index, f, separators=(',', ':'))
    size = sum(os.path.getsize(os.path.join(DIR, 'sounds', q)) for q in os.listdir(os.path.join(DIR, 'sounds')))
    print(len(done), 'evenements ecrits,', len(index), 'au total,', size // 1024, 'Kio')
