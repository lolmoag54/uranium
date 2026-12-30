# Images du moteur d'effets des boss (UraniumBossArt, shader core/boss_art) : un sceau par boss, et les bruits qui animent tout.
# python tools/atelier/boss_art.py            Demande numpy et pillow. Sans danger MCreator ouvert (aucun element touche).
#
# boss_sigils.png : 4 x 2 cases de 512 px, dans l'ordre des styles 1 a 8 (Vaelkor, Donar, Bakel, Orlogar, Vesper, Rufus, Uriel, Ylem),
#   puis les memes en 256, 128 et 64 px dessous (un petit cercle au sol lit une petite image : sans cela les traits fins clignotent).
#   rouge = anneau exterieur (tourne), vert = anneau interieur (tourne a l'envers), bleu = embleme du centre, alpha = motif qui remplit la zone de danger.
# boss_noise.png  : 256 px, se repete. rouge = nuages, vert = cellules, bleu = fissures, alpha = filets etires vers le haut.
import os, sys, math
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
OUT = os.path.join(ROOT, 'src/main/resources/assets/uranium/textures/vfx')
N, S = 512, 2                                   # taille d'une case, surechantillonnage
M = N * S
yy, xx = np.mgrid[0:M, 0:M]
X, Y = (xx + .5) / M * 2 - 1, 1 - (yy + .5) / M * 2
R, A = np.hypot(X, Y), np.arctan2(X, Y)         # angle 0 en haut, sens horaire
PX = 2 / N                                      # un pixel final
TAU = 2 * math.pi

# ------------------------------------------------------------------ formes : chacune rend une distance (negatif = dedans)
def fill(d, soft=1.0): return np.clip(.5 - d / (PX * soft), 0, 1)
def ring(r, w, d=None): return np.abs((R if d is None else d) - r) - w / 2
def seg(ax, ay, bx, by, w=0., x=None, y=None):
    x, y = X if x is None else x, Y if y is None else y
    dx, dy = bx - ax, by - ay
    k = np.clip(((x - ax) * dx + (y - ay) * dy) / max(1e-9, dx * dx + dy * dy), 0, 1)
    return np.hypot(x - ax - dx * k, y - ay - dy * k) - w / 2
def disc(cx, cy, r, x=None, y=None): return np.hypot((X if x is None else x) - cx, (Y if y is None else y) - cy) - r
def box(cx, cy, w, h, x=None, y=None): return np.maximum(np.abs((X if x is None else x) - cx) - w / 2, np.abs((Y if y is None else y) - cy) - h / 2)
def rot(a, x=None, y=None):                      # repere tourne : x' vers la droite, y' vers l'exterieur a l'angle a
    x, y = X if x is None else x, Y if y is None else y
    return x * math.cos(a) - y * math.sin(a), x * math.sin(a) + y * math.cos(a)
def poly(pts, x=None, y=None):                   # polygone quelconque, distance signee
    x, y = X if x is None else x, Y if y is None else y
    d, s = np.full(x.shape, 1e9), np.ones(x.shape)
    for i in range(len(pts)):
        (ax, ay), (bx, by) = pts[i], pts[i - 1]
        ex, ey, wx, wy = bx - ax, by - ay, x - ax, y - ay
        k = np.clip((wx * ex + wy * ey) / (ex * ex + ey * ey + 1e-12), 0, 1)
        d = np.minimum(d, (wx - ex * k) ** 2 + (wy - ey * k) ** 2)
        c1, c2, c3 = y >= ay, y < by, ex * wy > ey * wx
        s = np.where((c1 & c2 & c3) | (~c1 & ~c2 & ~c3), -s, s)
    return s * np.sqrt(d)
def fold(n, off=0.):                             # n copies autour du centre : repere (tangente, rayon) de la plus proche
    st = TAU / n
    a = (A - off + st / 2) % st - st / 2
    return R * np.sin(a), R * np.cos(a)
def gon(n, r, off=0., x=None, y=None):
    x, y = X if x is None else x, Y if y is None else y
    a, q = np.arctan2(x, y) - off, np.hypot(x, y)
    st = TAU / n
    return q * np.cos((a + st / 2) % st - st / 2) - r
def U(*d): return np.minimum.reduce(d)
def path(pts, w): return U(*[seg(*pts[i], *pts[i + 1], w) for i in range(len(pts) - 1)])

# ------------------------------------------------------------------ runes : traits dans un carre (-1..1)
RUN = {
    'thor': [(0, -1, 0, 1), (0, .55, .7, .1), (.7, .1, 0, -.35)], 'uruz': [(-.6, -1, -.6, 1), (-.6, 1, .6, .4), (.6, .4, .6, -1)], 'raido': [(-.5, -1, -.5, 1), (-.5, 1, .5, .55), (.5, .55, -.5, .1), (-.5, .1, .6, -1)],
    'isa': [(0, -1, 0, 1)], 'sowilo': [(-.5, 1, -.5, .1), (-.5, .1, .5, -.1), (.5, -.1, .5, -1)], 'mannaz': [(-.6, -1, -.6, 1), (.6, -1, .6, 1), (-.6, 1, .6, .1), (.6, 1, -.6, .1)],
    'dagaz': [(-.7, -.8, -.7, .8), (.7, -.8, .7, .8), (-.7, .8, .7, -.8), (-.7, -.8, .7, .8)], 'tiwaz': [(0, -1, 0, 1), (0, 1, -.6, .4), (0, 1, .6, .4)], 'algiz': [(0, -1, 0, 1), (0, .1, -.65, .9), (0, .1, .65, .9)],
    'othala': [(0, .95, -.6, .3), (0, .95, .6, .3), (-.6, .3, .6, -.95), (.6, .3, -.6, -.95)],
    'fuel': [(-.7, -1, -.7, 1), (0, -1, 0, 1), (.7, -1, .7, 1), (-.7, 1, .7, 1), (-.7, -1, .7, -1)], 'rod': [(0, -1, 0, 1), (-.5, .6, .5, .6), (-.5, -.6, .5, -.6)], 'melt': [(-.7, 1, .7, 1), (-.4, 1, -.4, -.3), (.1, 1, .1, -1), (.55, 1, .55, 0)],
    'gate': [(-.7, -1, -.7, .5), (-.7, .5, 0, 1), (0, 1, .7, .5), (.7, .5, .7, -1), (-.7, -.2, .7, -.2)],
    'I': [(0, -1, 0, 1)], 'V': [(-.7, 1, 0, -1), (0, -1, .7, 1)], 'X': [(-.7, 1, .7, -1), (.7, 1, -.7, -1)],
}
def glyph(name, a, r, w, h, t, x0=0.):           # rune posee sur un cercle, le haut vers l'exterieur
    x, y = rot(a)
    return U(*[seg(x0 + p[0] * w, r + p[1] * h, x0 + p[2] * w, r + p[3] * h, t, x, y) for p in RUN[name]])
def word(s, a, r, w, h, t):                       # chiffre romain
    L = {'I': .62, 'V': 1.5, 'X': 1.5}
    tot, d, c = sum(L[k] for k in s) * w, 9., 0
    out = []
    for k in s:
        out.append(glyph(k, a, r, w * (.7 if k != 'I' else 1), h, t, -tot / 2 + (c + L[k] / 2) * w))
        c += L[k]
    return U(*out)

# ------------------------------------------------------------------ bruits qui se repetent
def lattice(n, seed): return np.random.RandomState(seed).rand(n, n)
def vnoise(size, n, seed, ax=1, ay=1):
    g = np.random.RandomState(seed).rand(n * ay, n * ax)
    y, x = np.mgrid[0:size, 0:size] / size
    x, y = x * n * ax, y * n * ay
    i, j = np.floor(x).astype(int), np.floor(y).astype(int)
    u, v = x - i, y - j
    u, v = u * u * u * (u * (u * 6 - 15) + 10), v * v * v * (v * (v * 6 - 15) + 10)
    H, W = g.shape
    a, b, c, d = g[j % H, i % W], g[j % H, (i + 1) % W], g[(j + 1) % H, i % W], g[(j + 1) % H, (i + 1) % W]
    return (a * (1 - u) + b * u) * (1 - v) + (c * (1 - u) + d * u) * v
def fbm(size, n, seed, oct=5, ax=1, ay=1):
    s, k, t = 0, 1., 0
    for o in range(oct): s, t, k = s + vnoise(size, n * 2 ** o, seed + o, ax, ay) * k, t + k, k * .52
    s = s / t
    return (s - s.min()) / (s.max() - s.min())
def cells(size, n, seed, wrap=True):              # distance au plus proche point, et au bord de la cellule
    rs = np.random.RandomState(seed)
    P = (np.stack(np.meshgrid(np.arange(n), np.arange(n)), -1).reshape(-1, 2) + .15 + .7 * rs.rand(n * n, 2)) / n
    y, x = np.mgrid[0:size, 0:size] / size
    f1, f2 = np.full((size, size), 9.), np.full((size, size), 9.)
    for px, py in P:
        dx, dy = np.abs(x - px), np.abs(y - py)
        if wrap: dx, dy = np.minimum(dx, 1 - dx), np.minimum(dy, 1 - dy)
        d = np.hypot(dx, dy) * n
        f2 = np.where(d < f1, f1, np.minimum(f2, d))
        f1 = np.minimum(f1, d)
    return f1, f2 - f1

def down(a): return a.reshape(N, S, N, S).mean((1, 3))
def lay(d, soft=1.2): return fill(d, soft)
def pack(outer, inner, core, pat): return np.stack([down(np.clip(q, 0, 1)) for q in (outer, inner, core, pat)], -1)

# ------------------------------------------------------------------ 1. Vaelkor : reacteur en fusion, trefle d'epees
def vaelkor():
    x, y = fold(24)
    o = U(ring(.975, .02), ring(.80, .014), np.maximum(box(0, .888, .028, .13, x, y), -box(0, .888, .010, .10, x, y)))
    gaps = np.minimum.reduce([box(0, .888, .17, .20, *rot(k * TAU / 6 + TAU / 12)) for k in range(6)])
    o = np.maximum(o, -gaps)
    names = ['fuel', 'melt', 'rod', 'gate', 'melt', 'fuel']
    o = U(o, *[glyph(names[k], k * TAU / 6 + TAU / 12, .888, .036, .052, .015) for k in range(6)])
    x, y = fold(3)                                 # trois lames qui percent l'anneau
    blade = poly([(0, .77), (.055, .62), (.040, .30), (-.040, .30), (-.055, .62)], x, y)
    i = U(np.maximum(blade, -poly([(0, .70), (.022, .60), (.014, .34), (-.014, .34), (-.022, .60)], x, y)), box(0, .30, .20, .024, x, y), seg(0, .30, 0, .20, .022, x, y))
    x, y = fold(3, TAU / 6)
    i = U(i, np.maximum(np.maximum(ring(.60, .20), np.abs(np.arctan2(x, y)) * R - .30 * R), -np.maximum(ring(.60, .16), np.abs(np.arctan2(x, y)) * R - .30 * R + .02)), ring(.74, .010))
    x, y = fold(3)
    c = U(ring(.17, .018), np.maximum(np.maximum(R - .15, .055 - R), np.abs(np.arctan2(x, y)) * R - .52 * R), disc(0, 0, .032))
    f1, e = cells(M, 9, 5)
    return pack(lay(o), lay(i), lay(c), np.clip(1 - e * 5.5, 0, 1) ** 1.6)

# ------------------------------------------------------------------ 2. Donar : bobines du tokamak, runes, eclairs, marteau
def donar():
    x, y = fold(16)
    o = U(ring(.975, .018), ring(.72, .014), np.maximum(box(0, .915, .10, .085, x, y), -box(0, .915, .07, .055, x, y)))
    names = ['thor', 'othala', 'raido', 'isa', 'uruz', 'mannaz', 'tiwaz', 'algiz', 'sowilo', 'dagaz', 'thor', 'uruz']
    o = U(o, *[glyph(names[k], k * TAU / 12, .79, .026, .042, .014) for k in range(12)])
    x, y = fold(8)
    z = [(0, .69), (.050, .56), (-.012, .54), (.034, .40), (-.004, .40), (.010, .27)]
    i = U(path_xy(z, .020, x, y), path_xy([(-a, b) for a, b in z[1:]], .010, x, y), ring(.26, .012), np.maximum(ring(.55, .008), .03 - np.abs(x)))
    c = U(np.maximum(box(0, .07, .27, .125), -box(0, .07, .215, .07)), box(0, .07, .16, .022), box(0, -.095, .036, .21), box(0, -.205, .075, .028), poly([(-.155, .135), (-.155, .005), (-.19, .03), (-.19, .11)]), poly([(.155, .135), (.155, .005), (.19, .03), (.19, .11)]))
    return pack(lay(o), lay(i), lay(c), lichtenberg(11))
def path_xy(p, w, x, y): return U(*[seg(*p[i], *p[i + 1], w, x, y) for i in range(len(p) - 1)])
def lichtenberg(seed, n=15):                       # figure de foudre : branches qui partent du centre
    rs, d = np.random.RandomState(seed), np.zeros((M, M))
    def go(x, y, a, L, w, depth):
        k = int(L / .035)
        for s in range(k):
            a2 = a + rs.normal(0, .42)
            nx, ny = x + math.sin(a2) * .035, y + math.cos(a2) * .035
            if math.hypot(nx, ny) > 1: return
            ww = w * (1 - s / k * .6)
            i0, i1 = [int(np.clip((v + 1) / 2 * M, 0, M)) for v in (min(x, nx) - .03, max(x, nx) + .03)]
            j0, j1 = [int(np.clip((1 - v) / 2 * M, 0, M)) for v in (max(y, ny) + .03, min(y, ny) - .03)]
            if i1 > i0 and j1 > j0:
                q = seg(x, y, nx, ny, ww, X[j0:j1, i0:i1], Y[j0:j1, i0:i1])
                d[j0:j1, i0:i1] = np.maximum(d[j0:j1, i0:i1], np.maximum(fill(q, 1.4), .45 * np.exp(-np.maximum(q, 0) / .009)))
            x, y = nx, ny
            if depth and rs.rand() < .30: go(x, y, a2 + rs.choice([-1, 1]) * rs.uniform(.4, .9), L * .42 * (1 - s / k), ww * .7, depth - 1)
    for k in range(n): go(0, 0, k * TAU / n + rs.uniform(-.15, .15), rs.uniform(.75, 1.1), .013, 3)
    return d

# ------------------------------------------------------------------ 3. Bakel : couronne d'engrenage, chaine de phenols, moule
def bakel():
    x, y = fold(18)
    o = U(np.maximum(np.maximum(R - .925, .80 - R), -np.maximum(R - .90, .825 - R)), np.maximum(box(0, .95, .15, .07, x, y), -box(0, .945, .11, .05, x, y)))
    x, y = fold(9)
    o = U(o, np.maximum(disc(0, .8625, .034, x, y), -gon(6, .016, 0, x, y - .8625)))
    i = []
    for k in range(6):                             # cycles relies entre eux : la bakelite
        a = k * TAU / 6
        x, y = rot(a)
        h = lambda r: gon(6, r, TAU / 12, x, y - .52)
        i += [np.abs(h(.115)) - .009, np.maximum(np.abs(h(.082)) - .006, -np.where(np.cos(3 * np.arctan2(x, y - .52)) > 0, 1, -1) * .02)]
        cx, cy = math.sin(a) * .52, math.cos(a) * .52
        nx, ny = math.sin(a + TAU / 6) * .52, math.cos(a + TAU / 6) * .52
        ux, uy = (nx - cx) / .52, (ny - cy) / .52
        i += [seg(cx + ux * .125, cy + uy * .125, nx - ux * .125, ny - uy * .125, .018), seg(0, .635, 0, .74, .014, x, y), disc(0, .755, .022, x, y)]
    i = U(*i)
    c = U(np.abs(gon(6, .235, 0)) - .010, np.abs(gon(6, .205, 0)) - .005, np.maximum(poly([(0, .15), (.045, .065), (.075, -.01), (.07, -.07), (0, -.115), (-.07, -.07), (-.075, -.01), (-.045, .065)]), -disc(.022, -.035, .022)))
    f1, e = cells(M, 7, 21)
    return pack(lay(o), lay(i), lay(c), np.clip(1.05 - f1 * 1.35, 0, 1) ** 1.2)

# ------------------------------------------------------------------ 4. Orlogar : cadran, rouage, guilloche
def orlogar():
    x, y = fold(60)
    o = U(ring(.980, .014), ring(.90, .008), box(0, .94, .008, .06, x, y))
    x, y = fold(12)
    o = U(o, box(0, .94, .024, .07, x, y))
    for k, s in enumerate(['XII', 'I', 'II', 'III', 'IIII', 'V', 'VI', 'VII', 'VIII', 'IX', 'X', 'XI']): o = U(o, word(s, k * TAU / 12, .815, .030, .055, .013))
    o = U(o, ring(.73, .010))
    x, y = fold(24)
    teeth = np.maximum(poly([(-.040, .60), (-.022, .665), (.022, .665), (.040, .60)], x, y), -1)
    body = np.maximum(U(teeth, R - .60), .52 - R)
    x, y = fold(6)
    i = U(np.maximum(body, -ring(.56, .034)), np.maximum(np.maximum(np.abs(x) - (.018 + .03 * (R - .2)), .2 - R), R - .53), np.maximum(R - .215, .185 - R))
    x, y = fold(8)
    c = U(np.maximum(R - .105, .075 - R), poly([(-.018, .10), (0, .155), (.018, .10)], x, y), disc(0, 0, .030))
    pat = .5 + .5 * np.cos(R * 62 + 5 * np.cos(A * 24)) * np.cos(R * 9)
    return pack(lay(o), lay(i), lay(c), np.clip(pat, 0, 1) ** 2.2)

# ------------------------------------------------------------------ 5. Vesper : dentelle, aiguilles, rose, masque
def vesper():
    x, y = fold(24)
    o = U(ring(.80, .012), np.maximum(np.abs(disc(0, .86, .105, x, y)) - .007, .80 - R), disc(0, .90, .020, x, y), disc(0, .985, .012, x, y))
    x, y = fold(12)
    o = U(o, poly([(0, .99), (.012, .86), (.006, .70), (-.006, .70), (-.012, .86)], x, y), np.maximum(disc(0, .715, .026, x, y), -disc(0, .715, .012, x, y)))
    q = []                                          # rose : petales qui s'enroulent
    for k, (r, n, w) in enumerate([(.60, 8, .21), (.46, 7, .20), (.34, 6, .16)]):
        for j in range(n):
            a = j * TAU / n + k * .37
            x, y = rot(a)
            p = np.hypot(x, (y - r + .06) * 1.15) - w
            q.append(np.maximum(np.abs(p) - .008, -(y - r + .10)))
    i = np.minimum.reduce(q)
    i = np.maximum(i, R - .68)
    eye = lambda s: np.maximum(np.hypot((X - s * .092) / 1.55, (Y - .030 - s * (X - s * .092) * .25)) - .040, -1)
    face = poly([(0, .10), (.10, .155), (.215, .15), (.235, .06), (.17, -.045), (.075, -.05), (0, -.015), (-.075, -.05), (-.17, -.045), (-.235, .06), (-.215, .15), (-.10, .155)])
    c = U(np.maximum(np.maximum(face, -eye(1)), -eye(-1)), np.maximum(np.abs(face - .022) - .005, -1), seg(.092, -.09, .092, -.19, .012), disc(.092, -.20, .014))
    a2, r2 = A + 2.6 * np.sqrt(R), R
    f = fbm(M, 3, 33, 5)
    pat = np.clip(.5 + .5 * np.sin(a2 * 5 + f * 9) - .15 + f * .3, 0, 1)
    return pack(lay(o), lay(i), lay(c), pat ** 1.8)

# ------------------------------------------------------------------ 6. Rufus : briques de beryllium, reaction en chaine, les deux demi-spheres
def rufus():
    x, y = fold(12)
    brick = np.maximum(ring(.905, .10), np.abs(np.arctan2(x, y)) * R - .205 * R)
    o = U(np.maximum(brick, -np.maximum(ring(.905, .070), np.abs(np.arctan2(x, y)) * R - .205 * R + .015)), ring(.985, .008), ring(.825, .008))
    x, y = fold(60)
    o = U(o, box(0, .795, .006, .04, x, y))
    q = []                                          # chaque neutron en libere deux
    for k in range(3):
        a0 = k * TAU / 3
        def go(x, y, a, L, d):
            nx, ny = x + math.sin(a) * L, y + math.cos(a) * L
            q.extend([seg(x, y, nx, ny, .010), np.maximum(disc(nx, ny, .030 - .004 * (3 - d)), -disc(nx, ny, .012))])
            if d: go(nx, ny, a - .42, L * .80, d - 1); go(nx, ny, a + .42, L * .80, d - 1)
        go(math.sin(a0) * .22, math.cos(a0) * .22, a0, .17, 3)
    i = U(np.minimum.reduce(q), ring(.745, .006))
    up, lo = np.maximum(R - .165, .022 - Y), np.maximum(R - .165, Y + .022)
    c = U(np.maximum(up, -np.maximum(R - .135, .048 - Y)), np.maximum(lo, -np.maximum(R - .135, Y + .048)), disc(0, 0, .014), seg(.03, .0, .30, .0, .014), box(.255, 0, .09, .040))
    pat = np.clip(.5 + .5 * np.cos(np.hypot(X - .16, Y) * 70) * np.cos(np.hypot(X + .16, Y) * 70), 0, 1)
    return pack(lay(o), lay(i), lay(c), pat ** 2)

# ------------------------------------------------------------------ 7. Uriel : aureole aux yeux, rosace, etoile
def uriel():
    x, y = fold(36)
    o = U(ring(.90, .016), ring(.77, .010), poly([(-.018, .915), (0, .995), (.018, .915)], x, y))
    x, y = fold(12)
    lid = np.maximum(disc(0, .835 + .075, .105, x, y), disc(0, .835 - .075, .105, x, y))
    o = U(o, np.maximum(lid, -(lid + .012)), disc(0, .835, .014, x, y))
    x, y = fold(12)
    arch = np.maximum(disc(-.060, .52, .150, x, y), disc(.060, .52, .150, x, y))
    i = U(np.abs(arch) - .007, np.abs(disc(0, .57, .034, x, y)) - .005, ring(.735, .008), ring(.36, .010))
    x, y = fold(12, TAU / 24)
    i = U(i, np.abs(disc(0, .665, .040, x, y)) - .005, seg(0, .37, 0, .60, .007, x, y))
    x, y = fold(4)
    c = poly([(0, .33), (.032, .055), (0, 0), (-.032, .055)], x, y)
    x, y = fold(4, TAU / 8)
    c = U(c, poly([(0, .20), (.024, .045), (0, 0), (-.024, .045)], x, y), np.abs(R - .13) - .005)
    c = np.maximum(c, .028 - R)
    c = U(c, disc(0, 0, .016))
    rs = np.random.RandomState(9)
    w = np.zeros_like(A)
    for k in range(14): w += rs.uniform(.4, 1) * np.cos(A * rs.randint(5, 40) + rs.uniform(0, 6.28))
    pat = np.clip(.45 + w / 6, 0, 1) * np.clip(1.15 - R * .6, 0, 1)
    return pack(lay(o), lay(i), lay(c), pat ** 1.4)

# ------------------------------------------------------------------ 8. Ylem : constellations, eclipse brisee, trou noir
def ylem():
    rs, q = np.random.RandomState(4), []
    x, y = fold(1)
    o = [ring(.985, .008), np.maximum(ring(.78, .006), .02 - np.abs(((A * 24 / TAU) % 1) - .5))]
    for k in range(8):                              # huit constellations : une par boss
        a, pts = k * TAU / 8, []
        for j in range(4 + k % 3):
            r, b = rs.uniform(.81, .955), a + (j - 1.8) * .125 + rs.uniform(-.02, .02)
            pts.append((math.sin(b) * r, math.cos(b) * r))
        o += [seg(*pts[j], *pts[j + 1], .006) for j in range(len(pts) - 1)] + [disc(*p, rs.uniform(.012, .022)) for p in pts]
    o = U(*o)
    shade = np.hypot(X - .10, Y - .05) - .60
    lune, fente = np.maximum(R - .70, -shade), np.minimum.reduce([box(0, .66, .025 + .02 * (k % 2), .30, *rot(k * TAU / 5 + .4)) for k in range(5)])
    i = np.maximum(U(np.abs(lune) - .007, ring(.70, .008)), -fente)
    grave = fill(np.maximum(lune, -fente)) * (.10 + .34 * (np.abs(R * 24 % 1 - .5) < .16)) * np.clip((R - .36) / .30, 0, 1)   # croissant hachure : plein, il blanchirait tout le sol
    for k, (rx, ry, t) in enumerate([(.50, .17, .5), (.50, .17, -.55)]):
        x, y = rot(t)
        e = np.hypot(x / rx, y / ry)
        i = U(i, np.abs(e - 1) * ry * .9 - .006)
    c = U(ring(.150, .014), ring(.185, .004), np.maximum(np.maximum(np.abs(Y) - .012 * (1 - np.abs(X) / .34), np.abs(X) - .34), .15 - R))
    s = np.zeros((M, M))
    for k in range(420):
        px, py, b = rs.uniform(-1, 1), rs.uniform(-1, 1), rs.uniform(.25, 1)
        w = .004 + .006 * b * b
        i0, i1, j0, j1 = [int(np.clip(v, 0, M)) for v in ((px + 1) / 2 * M - 14, (px + 1) / 2 * M + 14, (1 - py) / 2 * M - 14, (1 - py) / 2 * M + 14)]
        d = np.hypot(X[j0:j1, i0:i1] - px, Y[j0:j1, i0:i1] - py)
        s[j0:j1, i0:i1] = np.maximum(s[j0:j1, i0:i1], b * np.clip(1.4 - d / w, 0, 1))
    return pack(lay(o), np.maximum(lay(i), grave), lay(c), s)

def main():
    os.makedirs(OUT, exist_ok=True)
    sheet = np.zeros((N * 2, N * 4, 4))
    for k, f in enumerate([vaelkor, donar, bakel, orlogar, vesper, rufus, uriel, ylem]):
        sheet[k // 4 * N:(k // 4 + 1) * N, k % 4 * N:(k % 4 + 1) * N] = f()
        print(f.__name__, flush=True)
    # l'alpha ne descend jamais a zero : certains outils effaceraient la couleur dessous
    full, y0, lv = np.zeros((N * 2 + N + N // 2 + N // 4, N * 4, 4)), 0, sheet
    for k in range(4):
        h, w = lv.shape[:2]
        full[y0:y0 + h, :w] = np.clip(lv * [1 + .45 * k, 1 + .45 * k, 1 + .45 * k, 1 + .1 * k], 0, 1)
        y0 += h
        lv = lv.reshape(h // 2, 2, w // 2, 2, 4).mean((1, 3))
    full[..., 3] = np.maximum(full[..., 3], 1 / 255)
    Image.fromarray((full * 255 + .5).astype('uint8'), 'RGBA').save(os.path.join(OUT, 'boss_sigils.png'), optimize=True)
    f1, e = cells(256, 8, 3)
    no = np.stack([fbm(256, 4, 1), np.clip(f1 / 1.0, 0, 1), np.clip(1 - e * 3.2, 0, 1), fbm(256, 2, 50, 4, 8, 1)], -1)
    no[..., 3] = np.maximum(no[..., 3], 1 / 255)
    Image.fromarray((np.clip(no, 0, 1) * 255 + .5).astype('uint8'), 'RGBA').save(os.path.join(OUT, 'boss_noise.png'), optimize=True)
    if len(sys.argv) > 1:                           # planche a regarder : chaque canal d'une couleur
        a = np.clip(sheet, 0, 1)
        v = a[..., 0:1] * [1, .75, .3] + a[..., 1:2] * [.35, .9, .5] + a[..., 2:3] * [.55, .75, 1] + a[..., 3:4] * .22
        Image.fromarray((np.clip(v, 0, 1) * 255).astype('uint8')).save(sys.argv[1] + '/boss_sigils.png')
        Image.fromarray((np.concatenate([no[..., k] for k in range(4)], 1) * 255).astype('uint8')).save(sys.argv[1] + '/boss_noise.png')

if __name__ == '__main__': main()
