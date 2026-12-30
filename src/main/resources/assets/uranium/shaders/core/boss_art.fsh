#version 330

#moj_import <minecraft:globals.glsl>

uniform sampler2D Sampler0; // les sceaux : rouge anneau, vert contre-anneau, bleu embleme, alpha motif de la zone
uniform sampler2D Sampler1; // les bruits : rouge nuages, vert cellules, bleu fissures, alpha filets

in vec3 vPos;
in vec3 vNor;
in vec2 vUv;
in vec4 vCol;
flat in ivec2 vWhat; // forme, style (1 Vaelkor, 2 Donar, 3 Bakel, 4 Orlogar, 5 Vesper, 6 Rufus, 7 Uriel, 8 Ylem)
flat in vec4 vTime;  // avancement 0..1, age en ticks, taille en blocs, graine

out vec4 fragColor;

// Formes : memes numeros que UraniumBossArt
const int SIGIL = 0, WAVE = 1, BAND = 2, COLUMN = 3, BEAM = 4, BALL = 5, SLASH = 6, SCAR = 7, FLARE = 8, GLYPH = 9, LANE = 10, STREAK = 11, PUFF = 12, WALL = 13;
const float TAU = 6.2831853;

vec4 nz(vec2 p) { return texture(Sampler1, p); }
/** Bruit sur une boule, sans couture : trois projections melangees. */
vec4 around(vec3 w, vec3 n) { vec3 b = pow(abs(n), vec3(4.0)); b /= b.x + b.y + b.z; return nz(w.zy) * b.x + nz(w.xz) * b.y + nz(w.xy) * b.z; }
vec2 snap(vec2 p, float n) { return (floor(p * n) + 0.5) / n; } // tout est dessine en pixels nets, a l'echelle du monde
vec2 turn(vec2 p, float a) { float c = cos(a), s = sin(a); return vec2(p.x * c - p.y * s, p.x * s + p.y * c); }

/** Lit le sceau du style ; petit cercle : petite image. */
vec4 sigil(vec2 p, int style, float px) {
    if (max(abs(p.x), abs(p.y)) >= 0.998) return vec4(0.0);
    int lv = int(clamp(log2(512.0 / max(px * 2.0, 1.0)) + 0.4, 0.0, 3.0));
    float w = float(512 >> lv);
    vec2 cell = vec2(float((style - 1) & 3), float((style - 1) >> 2)), at = clamp(vec2(p.x, -p.y) * 0.5 + 0.5, 0.75 / w, 1.0 - 0.75 / w);
    float y0 = lv == 0 ? 0.0 : lv == 1 ? 1024.0 : lv == 2 ? 1536.0 : 1792.0;
    return texture(Sampler0, ((cell + at) * w + vec2(0.0, y0)) / vec2(2048.0, 1920.0));
}

/** Du plus sombre au blanc, en passant par la couleur du boss. */
vec3 ramp(float x, int style) {
    vec3 c = vCol.rgb, hot = mix(c, style == 1 ? vec3(1.0, 1.0, 0.62) : style == 3 ? vec3(1.0, 0.93, 0.72) : style == 5 ? vec3(1.0, 0.82, 0.96) : style == 7 ? vec3(1.0, 0.97, 0.82) : vec3(0.88, 0.97, 1.0), 0.72);
    vec3 deep = c * (style == 7 ? vec3(0.62, 0.42, 0.22) : style == 5 ? vec3(0.42, 0.16, 0.44) : style == 1 ? vec3(0.34, 0.40, 0.10) : style == 8 ? vec3(0.30, 0.18, 0.46) : vec3(0.26, 0.30, 0.42));
    vec3 o = mix(deep, c, smoothstep(0.05, 0.50, x));
    o = mix(o, hot, smoothstep(0.62, 1.05, x));
    return mix(o, vec3(1.0), smoothstep(1.10, 1.55, x));
}

/** Lumiere e, et opacite : 0 = lueur pure, 1 = peint. Quelques paliers francs, comme un dessin en pixels. */
vec4 light(float e, float cover, int style) {
    e = max(e, 0.0);
    e = mix(e, floor(e * 7.0 + 0.5) / 7.0, 0.65);
    float a = clamp(cover, 0.0, 1.0);
    return vec4(ramp(e, style) * min(e * 1.25, 1.35), a);
}

float bump(float x, float c, float w) { return max(0.0, 1.0 - abs(x - c) / w); }

/** Motif de la zone dangereuse : x = lumiere, y = obscurite. */
vec2 floorArt(int s, vec2 p, float r, float a, float k, float T, float seed, float R) {
    vec2 w = p * R; // en blocs
    float n = nz(w * 0.055 + seed).r;
    if (s == 1) { // croute qui se fend et laisse voir le corium
        float c = nz(w * 0.085 + seed + (n - 0.5) * 0.05).b, m = nz(w * 0.03 - vec2(T * 0.03, 0.0)).r, open = smoothstep(r - 0.25, r + 0.1, k * 1.2);
        return vec2((c * 1.15 + smoothstep(0.62, 0.8, m) * 0.7) * open * (0.35 + 0.65 * k), 0.62);
    }
    if (s == 2) { // la foudre cherche ou tomber
        float st = floor(T * 9.0), q = sigil(turn(p, st * 2.399), 2, R * 16.0).a, q2 = sigil(turn(p, -st * 1.7 - 1.0), 2, R * 16.0).a;
        return vec2(max(q, q2 * 0.6) * (0.4 + k), 0.42);
    }
    if (s == 3) { // matiere qui coule vers le bord
        float b = nz(w * 0.05 + vec2(T * 0.018, -T * 0.026) + (n - 0.5) * 0.16).g, sh = smoothstep(0.5, 0.18, b);
        return vec2(sh * 0.34 + smoothstep(0.20, 0.12, b) * 0.26, 0.68);
    }
    if (s == 4) return vec2(sigil(turn(p, -T * 0.05), 4, R * 16.0).a * 0.42, 0.55);
    if (s == 5) { // encre et parfum
        float q = nz(turn(p, r * 2.4 - T * 0.5) * 0.35 + seed).r, th = smoothstep(0.52, 0.75, q);
        return vec2(th * 0.55 + smoothstep(0.03, 0.0, abs(q - 0.52)) * 0.5, 0.55 + 0.25 * th);
    }
    if (s == 6) { // rides bleues qui fuient le coeur
        float q = pow(0.5 + 0.5 * cos(r * R * 3.2 - T * 11.0), 6.0), q2 = pow(0.5 + 0.5 * cos(length(p - vec2(0.3, 0.1)) * R * 2.6 - T * 8.0), 8.0);
        return vec2(q * 0.42 + q2 * 0.3 + (1.0 - r) * 0.25, 0.40);
    }
    if (s == 7) { // le jour qui perce
        float q = sigil(turn(p, T * 0.07), 7, R * 16.0).a, q2 = sigil(turn(p, -T * 0.05 + 1.0), 7, R * 16.0).a;
        return vec2(q * q2 * 1.7 * (0.5 + 0.5 * r) + 0.10, 0.30);
    }
    if (s == 8) { // un trou dans le sol, avec ses etoiles
        float st = sigil(turn(p, T * 0.03), 8, R * 24.0).a, q = nz(turn(p, r * 5.0 - T * 0.9) * 0.4).r;
        return vec2(st * (0.7 + 0.3 * sin(T * 6.0 + p.x * 90.0)) + smoothstep(0.55, 0.85, q) * 0.5 * r * r, 0.90);
    }
    return vec2(n * 0.3, 0.3);
}

float hand(vec2 p, float ang, float len, float w) { vec2 q = turn(p, ang); return step(0.0, q.y + 0.08) * step(q.y, len) * step(abs(q.x), w * (1.0 - q.y / len * 0.65)); }

vec4 drawSigil(int s, float k, float age, float R, float seed, float T) {
    float px = R * (R < 4.0 ? 32.0 : R < 9.0 ? 24.0 : 16.0);
    vec2 p = snap(vUv, px);
    float r = length(p), a = atan(p.x, p.y), left = age * (1.0 - k) / max(k, 0.001), beat = 0.82 + 0.18 * sin(age * (0.45 + 1.1 * k * k));
    if (r > 1.0) return vec4(0.0);
    float seen = step(fract(a / TAU + seed * 0.5 + 0.5), age / 5.0), in_ = min(1.0, age / 3.0), out_ = min(1.0, left / 1.5 + 0.15);
    float o = sigil(turn(p, T * 0.16 * (seed > 0.0 ? 1.0 : -1.0) + seed * 3.0), s, px).r * seen, i = sigil(turn(p, (T * -0.24 - k * 1.2) * (s == 4 ? 2.0 : 1.0)), s, px).g * seen, c = sigil(p, s, px).b * smoothstep(2.0, 6.0, age);
    if (s == 4) { i *= 0.55; c = max(c, max(hand(p, k * TAU, 0.88, 0.030), hand(p, k * TAU / 12.0 + 1.0, 0.55, 0.045))); } // l'aiguille fait un tour : midi, c'est l'impact
    vec2 f = floorArt(s, p, r, a, k, T, seed, R);
    float inside = smoothstep(k + 0.015, k - 0.015, r), front = bump(r, k, max(0.02, 1.6 / px * 2.0)) * step(0.02, k), rim = bump(r, 1.0 - 1.5 / px, 2.2 / px + 0.004);
    float hurry = smoothstep(0.72, 1.0, k), e = f.x * (0.30 + 0.70 * inside) + inside * (0.12 + 0.20 * r * r / max(k * k, 0.01)) + front * 0.75;
    float lines = max(max(o * 0.95, i * 0.72), max(c * 0.90, rim * 1.05)) * beat;
    e = max(e, lines) * (1.0 + hurry * 0.55) + lines * inside * 0.35;
    float cover = max(max(lines * 0.92, front * 0.6), f.y * (0.35 + 0.65 * inside) * (0.55 + 0.45 * k));
    return light(e * (0.45 + 0.55 * out_), cover, s) * in_ * out_ * vCol.a;
}

/** Profil du haut de l'onde (0..1) ; x en blocs. */
float crest(int s, float x, float T, float seed) {
    float n = nz(vec2(x * 0.031 + seed, T * 0.11)).r, m = nz(vec2(x * 0.11 - T * 0.05, seed)).r;
    if (s == 1) return 0.30 + 0.55 * n + 0.45 * pow(m, 3.0);
    if (s == 2) { float z = x * 0.8 + floor(T * 14.0) * 0.37; return 0.25 + 0.75 * abs(fract(z) - 0.5) * 2.0 * (0.5 + m); }
    if (s == 3) return 0.55 + 0.28 * sin(x * 0.9 + n * 5.0) + 0.17 * n;
    if (s == 4) return 0.55 + 0.38 * step(0.42, fract(x * 0.55 - T * 0.6));
    if (s == 5) { float z = abs(fract(x * 0.42) - 0.5) * 2.0; return 0.28 + 0.72 * pow(1.0 - z, 3.0) * (0.6 + 0.6 * m); }
    if (s == 6) return 0.62 + 0.12 * sin(x * 3.0 - T * 20.0);
    if (s == 7) { float z = abs(fract(x * 0.36 + 0.3 * n) - 0.5) * 2.0; return 0.30 + 0.70 * sqrt(max(0.0, 1.0 - z)) * (0.55 + 0.6 * n); }
    if (s == 8) return 0.35 + 0.65 * nz(vec2(x * 0.05 + T * 0.10, T * 0.06 + seed)).r + 0.15 * m;
    return 0.6 + 0.3 * n;
}

vec4 drawWave(int s, float k, float age, float H, float seed, float T) {
    vec2 q = vec2(floor(vUv.x * 16.0) / 16.0, (floor(vUv.y * H * 16.0) + 0.5) / (H * 16.0));
    float top = crest(s, q.x, T, seed), y = q.y / max(top, 0.01), fade = min(1.0, (1.0 - k) * 3.2);
    if (y > 1.0) { // gouttes et etincelles arrachees a la crete
        float d = nz(vec2(q.x * 0.21, q.y * 0.6 - T * 0.8 + seed)).g;
        float e = step(d, 0.10) * step(y, 1.7) * (1.7 - y);
        return light(e, e * 0.6, s) * fade * vCol.a;
    }
    float st = nz(vec2(q.x * 0.10, q.y * 0.16 - T * 0.45)).a, body = pow(1.0 - y, 1.4), edge = smoothstep(1.0 - 2.5 / (H * 16.0 * top), 1.0, y);
    float e = body * 0.85 + st * 0.35 * (1.0 - y * 0.5) + edge * 0.85, cover = 0.25 + 0.45 * body + edge * 0.5;
    if (s == 3) { e = 0.32 + 0.35 * smoothstep(0.5, 0.2, nz(q * vec2(0.09, 0.20) + vec2(0.0, T * 0.06)).g) + edge * 0.6; cover = 0.88; }
    if (s == 8) { e = edge * 1.1 + step(0.93, nz(q * vec2(0.3, 0.5)).r) * 0.8 + pow(body, 5.0) * 0.6; cover = 0.92; }
    if (s == 5) cover = 0.55 + 0.35 * body;
    if (s == 6) e = max(e * 0.7, pow(0.5 + 0.5 * cos((q.y * H - T * 1.4) * 9.0), 8.0) * 0.7);
    return light(e, cover, s) * fade * vCol.a;
}

/** Trainee de l'onde au sol : y va de 0 (loin derriere) a 1 (le front). */
vec4 drawBand(int s, float k, float W, float seed, float T) {
    vec2 q = vec2(floor(vUv.x * 16.0) / 16.0, (floor(vUv.y * W * 16.0) + 0.5) / (W * 16.0));
    float st = nz(vec2(q.x * 0.12 + seed, q.y * W * 0.02 - k * 0.3)).a, cr = nz(vec2(q.x, q.y * W) * 0.09 + seed).b, y = q.y, fade = min(1.0, (1.0 - k) * 2.6);
    float e = pow(y, 3.0) * 0.8 + pow(y, 1.5) * smoothstep(0.45, 0.8, st) * 0.6 + cr * y * (s == 1 || s == 8 ? 0.7 : 0.25);
    return light(e, pow(y, 2.0) * 0.55, s) * fade * vCol.a;
}

vec4 drawColumn(int s, float k, float age, float H, float seed, float T) {
    float y = floor(vUv.y * 16.0) / 16.0, x = vUv.x, w = vNor.y * 0.5 + 0.5, wob = (nz(vec2(y * 0.05 - T * 0.6, seed)).r - 0.5) * 0.30;
    float g = min(1.0, age / 3.0), h = y / max(H * g, 0.1), out_ = 1.0 - k;
    x += wob * (0.3 + h);
    float ax = abs(x), st = nz(vec2(x * 0.22 + seed, y * 0.045 - T * 1.15)).a, core = exp(-ax * ax * 26.0 / max(out_ * out_, 0.05)), body = max(0.0, 1.0 - ax * 1.15);
    float hx = 0.0;
    for (int i = 0; i < 2; i++) { float ph = y * (s == 6 ? 2.2 : 1.05) - T * 13.0 + float(i) * 3.14159; hx = max(hx, bump(x, sin(ph) * 0.62, 0.075) * (0.55 + 0.45 * cos(ph))); }
    float e = core * 1.2 + body * body * (0.18 + 0.75 * smoothstep(0.35, 0.8, st)) + hx * 0.8 + exp(-y * 1.1) * body * 0.9;
    float n = nz(vec2(x * 0.3, y * 0.05 - T * 0.7)).r, gone = smoothstep(0.0, 0.16, n * 1.05 + 0.25 - h * 0.95 - k * k * 0.9);
    if (s == 8) { float hole = smoothstep(0.42, 0.30, ax / max(0.35, out_)); vec4 c = light(max(e * (1.0 - hole), bump(ax, 0.36 * max(0.35, out_), 0.06) * 1.2), max(body * 0.4, hole * 0.95), s); return c * gone * min(1.0, out_ * 2.6) * vCol.a; }
    if (s == 3) { // la matiere jaillit : epaisse au pied, en langues au sommet
        float b = smoothstep(0.45, 0.2, nz(vec2(x * 0.25, y * 0.07 - T * 0.35)).g), wide = 0.42 + 0.50 * exp(-y * 1.3) + 0.12 * sin(y * 1.9 - T * 9.0 + seed * 6.0) * (1.0 - h), in_ = smoothstep(wide, wide - 0.06, ax);
        return light(0.30 + b * 0.55 + bump(ax, wide - 0.06, 0.08) * 0.6 + core * 0.3, 0.92, s) * in_ * gone * min(1.0, out_ * 2.6) * vCol.a;
    }
    if (s == 7) e += pow(max(0.0, 1.0 - ax * 0.9), 2.0) * 0.35 * smoothstep(0.55, 0.8, nz(vec2(x * 0.5, seed)).a);
    return light(e, core * 0.55 + body * body * 0.25, s) * gone * min(1.0, out_ * 2.4) * vCol.a;
}

/** Rayon : x le long, en blocs ; y en travers (-1..1). */
vec4 drawBeam(int s, float k, float age, float L, float seed, float T) {
    float x = floor(vUv.x * 16.0) / 16.0, n = nz(vec2(x * 0.045 - T * 1.7, seed)).r - 0.5, y = vUv.y + n * 0.22, ay = abs(y);
    float ends = smoothstep(0.0, 0.35, x) * smoothstep(0.0, 0.25, L - x), st = nz(vec2(y * 0.20 + seed, x * 0.05 - T * 2.4)).a;
    float core = smoothstep(0.24, 0.10, ay), body = max(0.0, 1.0 - ay * 1.05), hx = 0.0;
    for (int i = 0; i < 2; i++) { float ph = x * 1.6 - T * 22.0 + float(i) * 3.14159; hx = max(hx, bump(y, sin(ph) * 0.66, 0.09) * (0.5 + 0.5 * cos(ph))); }
    float e = core * 1.3 + body * body * (0.25 + 0.8 * smoothstep(0.4, 0.8, st)) + hx * 0.9, cover = core * 0.8 + body * 0.35;
    if (s == 8) { cover = smoothstep(0.40, 0.32, ay) * 0.96 + body * 0.3; e = bump(ay, 0.40, 0.08) * 1.3 + hx * 0.7 + body * 0.15 * st; }
    return light(e, cover, s) * ends * vCol.a;
}

vec4 drawBall(int s, float k, float R, float T) {
    vec3 N = normalize(vNor);
    float f = 1.0 - abs(dot(N, normalize(vPos))), out_ = 1.0 - k, G = R < 3.0 ? 16.0 : R < 8.0 ? 10.0 : 6.0;
    vec3 w = (floor(N * R * G) + 0.5) / G;
    vec4 q = around(w * (R < 2.0 ? 0.16 : 0.055) + vec3(T * 0.02, -T * 0.07, 0.0), N);
    float n = q.r, turb = around(w * 0.021 + vec3(q.r * 0.10, T * 0.05, q.g * 0.10), N).r;
    float pat = s == 1 ? q.b * 1.2 : s == 2 ? smoothstep(0.035, 0.0, abs(around(w * 0.045 + floor(T * 14.0) * 0.31, N).r - 0.5)) : s == 3 ? smoothstep(0.42, 0.18, q.g) : s == 4 ? max(step(0.94, fract(vUv.x * 24.0)), step(0.93, fract(vUv.y * 12.0))) : s == 5 ? smoothstep(0.03, 0.0, abs(turb - 0.5)) + smoothstep(0.55, 0.7, turb) * 0.5
        : s == 6 ? pow(0.5 + 0.5 * cos(w.y * 4.5 - T * 14.0), 8.0) : s == 7 ? smoothstep(0.50, 0.8, nz(vec2(floor(vUv.x * R * 40.0) / (R * 40.0) * 2.0, 0.2)).a) : s == 8 ? step(0.80, around(w * 0.4, N).r) : n;
    float t1 = 1.0 - sqrt(min(1.0, 1.7 / R)), t2 = 1.0 - sqrt(min(0.85, 0.14 / R)), rim = smoothstep(t1, t2, f), body = smoothstep(0.42, 0.75, turb);
    float e = rim * rim * 1.05 + smoothstep(t2 - 0.02, 1.0, f) * 0.7 + pat * (0.30 + 0.45 * f) * (0.4 + 0.6 * out_) + body * 0.22 * out_, cover = rim * 0.40 + pat * 0.22 + body * 0.10;
    if (s == 8) cover = 0.94 * smoothstep(0.0, 0.35, out_);
    if (s == 3 && R < 1.6) { e = 0.26 + rim * 0.5 + pat * 0.35; cover = 0.95; } // une boule de resine, pas une bulle de lumiere
    float gone = smoothstep(0.0, 0.14, n + 0.15 - k * k * 1.15);
    float burn = gone * (1.0 - smoothstep(0.14, 0.34, n + 0.15 - k * k * 1.15)) * k;
    return light(e + burn * 0.9, cover, s) * gone * min(1.0, out_ * 2.2) * vCol.a;
}

/** Trainee de lame : x 0 = maintenant, 1 = effacee ; y 0 = garde, 1 = pointe. */
vec4 drawSlash(int s, float k, float T, float seed) {
    float x = vUv.x, y = floor(vUv.y * 40.0 + 0.5) / 40.0, L = vTime.z;
    float st = nz(vec2(y * 0.55 + seed, x * 0.10 - T * 0.4)).a, n = nz(vec2(y * 0.8, x * 0.55 + seed)).r;
    float edge = smoothstep(0.86, 0.97, y), arc = pow(y, 1.6), fresh = pow(1.0 - x, 1.6), thin = smoothstep(0.42, 0.75, st);
    float gone = smoothstep(0.0, 0.12, n * 0.9 + 0.35 - x * 1.25), e = fresh * arc * 0.75 + thin * arc * (0.35 + 0.6 * fresh) + edge * (0.55 + 0.7 * fresh) + pow(1.0 - x, 12.0) * y * 0.9;
    float cover = (edge * 0.7 + thin * 0.4) * (1.0 - x) + arc * fresh * 0.35;
    if (s == 7) cover *= 0.45; // une lame de jour ne cache rien
    if (s == 8 || s == 5) cover = max(cover, arc * (1.0 - x) * (s == 8 ? 0.9 : 0.55));
    if (s == 3) { e = 0.4 * arc + edge * 0.7 + smoothstep(0.4, 0.2, nz(vec2(y * 0.3, x * 0.4)).g) * 0.4; cover = 0.85 * arc; }
    return light(e, cover, s) * gone * vCol.a;
}

/** Marque laissee au sol : vive, puis elle refroidit et s'efface. */
vec4 drawScar(int s, float k, float R, float seed, float T) {
    float px = R * 16.0;
    vec2 p = snap(vUv, px), w = p * R;
    float r = length(p), n = nz(w * 0.07 + seed).r, rough = r + (n - 0.5) * 0.45, heat = pow(1.0 - k, 2.2), fade = min(1.0, (1.0 - k) * 2.5);
    if (r > 1.0) return vec4(0.0);
    float in_ = smoothstep(0.92, 0.70, rough), cr = nz(w * 0.10 + seed * 3.0).b, e, dark = in_ * 0.62;
    if (s == 1) e = cr * 1.25 + smoothstep(0.55, 0.15, rough) * 0.5;
    else if (s == 2) { e = sigil(turn(p, seed * 9.0), 2, px).a * 1.4; dark = in_ * 0.35 + min(1.0, e) * 0.5; }
    else if (s == 3) { float d = smoothstep(0.78, 0.70, rough); e = d * (0.42 + 0.5 * smoothstep(0.35, 0.12, nz(w * 0.09 + seed).g)); return light(e * (0.45 + 0.55 * heat), d * 0.92, s) * fade * vCol.a; }
    else if (s == 4) { vec4 q = sigil(turn(p, seed * 6.0), 4, px); e = max(q.r, q.g * 0.7) * 1.05 * step(0.32, n) + cr * 0.5 * in_; }
    else if (s == 5) { vec4 q = sigil(turn(p, seed * 6.0), 5, px); e = q.g * 0.9 * step(0.30, n); dark = smoothstep(0.95, 0.55, rough) * 0.8; }
    else if (s == 6) { e = pow(0.5 + 0.5 * cos(rough * 26.0), 5.0) * 0.8 * in_ + cr * 0.55 * in_; }
    else if (s == 7) { vec4 q = sigil(turn(p, seed * 6.0), 7, px); e = max(q.a * 1.2 * in_, q.b * 0.9); dark = in_ * 0.4; }
    else if (s == 8) { float h = smoothstep(0.62, 0.52, rough); e = bump(rough, 0.62, 0.10) * 1.3 + h * sigil(p, 8, px).a; dark = h * 0.97 + in_ * 0.3; heat = 1.0 - k; }
    else e = cr;
    return light(e * (0.12 + 1.1 * heat) * smoothstep(1.0, 0.75, r), dark * (0.6 + 0.4 * heat) + min(1.0, e) * heat * 0.6, s) * fade * vCol.a;
}

/** Eclat face a la camera. */
vec4 drawFlare(int s, float k, float seed) {
    vec2 p = snap(vUv, max(34.0, vTime.z * 12.0));
    float r = length(p), a = atan(p.x, p.y), out_ = 1.0 - k, pts = s == 1 ? 3.0 : s == 2 ? 5.0 : s == 3 ? 3.0 : s == 4 ? 6.0 : s == 5 ? 2.0 : s == 6 ? 3.0 : s == 7 ? 4.0 : 2.0;
    float sp = pow(abs(cos(a * pts * 0.5 + seed * 3.0)), 26.0), sp2 = pow(abs(cos(a * pts * 1.5 + seed * 7.0)), 40.0) * 0.5, reach = 0.25 + 0.75 * sqrt(k);
    float star = max(0.0, 1.0 - r / (reach * (0.22 + 0.78 * max(sp, sp2)))), core = max(0.0, 1.0 - r / (0.30 * out_ + 0.02)), rg = bump(r, reach * 0.9, 0.05) * out_;
    float e = star * 1.5 + core * 1.6 + rg * 0.7;
    if (s == 8) return light(rg * 1.2 + star * 0.9, smoothstep(0.30 * out_ + 0.05, 0.28 * out_, r), s) * min(1.0, out_ * 2.0) * vCol.a;
    return light(e, core * 0.8 + star * 0.4, s) * min(1.0, out_ * 2.0) * vCol.a;
}

/** Sceau dresse derriere le boss : il se trace, tourne, puis part en morceaux. */
vec4 drawGlyph(int s, float k, float age, float R, float seed, float T) {
    float px = R * 28.0;
    vec2 p = snap(vUv, px);
    float r = length(p), a = atan(p.x, p.y);
    if (r > 1.0) return vec4(0.0);
    float draw = age / 7.0, seen = step(fract(a / TAU + 0.5), draw), seen2 = step(fract(0.5 - a / TAU), draw - 0.35), n = nz(p * 0.7 + seed).r, go = smoothstep(0.78, 1.0, k), keep = smoothstep(go * 1.1 - 0.12, go * 1.1, n + 0.02);
    vec4 q = vec4(sigil(turn(p, T * 0.35), s, px).r * seen, sigil(turn(p, -T * 0.5), s, px).g * seen2, sigil(p * (1.0 + 0.04 * sin(T * 5.0)), s, px).b * smoothstep(3.0, 9.0, age), 0.0);
    if (s == 4) q.b = max(q.b, max(hand(p, k * TAU * 2.0, 0.88, 0.024), hand(p, k * TAU / 6.0 + 1.0, 0.55, 0.036)) * step(3.0, age));
    float lines = max(max(q.r, q.g * 0.8), q.b), halo = max(max(sigil(turn(p, T * 0.35) * 0.985, s, px * 0.25).r, sigil(turn(p, -T * 0.5), s, px * 0.25).g), 0.0) * 0.25 * seen;
    float e = lines * (0.85 + 0.25 * sin(T * 9.0 + r * 8.0)) + halo + (1.0 - keep) * step(0.01, go) * lines;
    float cover = lines * 0.85 + (s == 8 ? smoothstep(0.72, 0.60, r) * 0.7 : 0.10 * (1.0 - r));
    return light(e, cover, s) * keep * vCol.a;
}

/** Couloir : x le long (blocs), y en travers (-1..1) ; des chevrons filent vers l'avant, il se remplit jusqu'a l'impact. */
vec4 drawLane(int s, float k, float age, float L, float seed, float T) {
    float W = max(vNor.y * 8.0 + 8.0, 0.2), x = floor(vUv.x * 16.0) / 16.0, y = (floor(vUv.y * W * 16.0) + 0.5) / (W * 16.0), ay = abs(y), left = age * (1.0 - k) / max(k, 0.001);
    float f = x / L, inside = step(f, k), front = bump(f, k, 0.02), side = smoothstep(1.0 - 2.2 / (W * 16.0), 1.0 - 1.0 / (W * 16.0), ay), ch = fract(x * 0.38 + ay * W * 0.38 - T * 2.2), v = step(ch, 0.24) * step(ay, 0.78);
    vec2 fl = floorArt(s, vec2(x - L * 0.5, y * W) / 6.0, 0.5, 0.0, k, T, seed, 6.0);
    float tail = smoothstep(1.0, 0.75, f), lines = max(side, v * (0.35 + 0.4 * inside)) * (0.8 + 0.2 * sin(age * (0.5 + k)));
    float e = max(lines, fl.x * (0.25 + 0.75 * inside)) * (1.0 + 0.5 * smoothstep(0.75, 1.0, k)) + front * 0.8 + inside * 0.12, cover = max(lines * 0.85, fl.y * (0.3 + 0.7 * inside) * 0.8);
    float out_ = min(1.0, left / 1.5 + 0.15);
    return light(e * (0.35 + 0.65 * out_), cover, s) * tail * min(1.0, age / 3.0) * out_ * vCol.a;
}

/** Trait de lumiere effile : x 0 = tete, 1 = queue ; y en travers. */
vec4 drawStreak(int s) {
    float w = (1.0 - vUv.x) * smoothstep(0.0, 0.10, vUv.x), y = abs(vUv.y) / max(w, 0.02), core = smoothstep(0.55, 0.15, y), body = max(0.0, 1.0 - y);
    if (s == 8) return light(body * 0.9, core * 0.9, s) * (1.0 - vUv.x) * vCol.a;
    return light(core * 1.1 + body * 0.5, core * 0.55, s) * (1.0 - vUv.x * 0.7) * vCol.a;
}

/** Volute epaisse. */
vec4 drawPuff(int s, float k, float seed, float T) {
    vec2 p = snap(vUv, 22.0);
    float r = length(p), n = nz(p * 0.22 + vec2(seed, seed * 2.0) + T * 0.02).r, d = smoothstep(1.0, 0.35, r + (n - 0.5) * 0.9), in_ = min(1.0, k * 5.0), out_ = min(1.0, (1.0 - k) * 2.2);
    float lit = smoothstep(0.2, 0.9, dot(p, vec2(-0.4, 0.7)) + n * 0.7), rim = smoothstep(0.0, 0.25, d) * (1.0 - smoothstep(0.25, 0.7, d));
    return light((0.18 + lit * 0.35 + rim * 0.25) * d, d * (s == 8 ? 0.9 : 0.55), s) * in_ * out_ * vCol.a;
}

/** Rideau vertical (bord d'une zone sure, mur de feu) : x en blocs, y 0..1. */
vec4 drawWall(int s, float k, float H, float seed, float T) {
    vec2 q = vec2(floor(vUv.x * 16.0) / 16.0, (floor(vUv.y * H * 16.0) + 0.5) / (H * 16.0));
    float st = nz(vec2(q.x * 0.09 + seed, q.y * H * 0.05 - T * 0.5)).a, n = nz(vec2(q.x * 0.06, q.y * H * 0.10 - T * 0.35)).r, gone = smoothstep(0.0, 0.2, n * 0.8 + 0.45 - q.y * 1.15);
    float e = pow(1.0 - q.y, 2.0) * 0.55 + smoothstep(0.45, 0.8, st) * 0.75 * (1.0 - q.y * 0.6) + smoothstep(0.10, 0.0, q.y) * 0.8;
    return light(e, (0.20 + 0.35 * smoothstep(0.45, 0.8, st)) * (1.0 - q.y), s) * gone * vCol.a;
}

void main() {
    int m = vWhat.x, s = vWhat.y;
    float k = clamp(vTime.x, 0.0, 1.0), age = vTime.y, size = vTime.z, seed = vTime.w, T = mod(GameTime * 1200.0, 1200.0);
    vec4 c = m == SIGIL ? drawSigil(s, k, age, size, seed, T) : m == WAVE ? drawWave(s, k, age, size, seed, T) : m == BAND ? drawBand(s, k, size, seed, T) : m == COLUMN ? drawColumn(s, k, age, size, seed, T) : m == BEAM ? drawBeam(s, k, age, size, seed, T)
        : m == BALL ? drawBall(s, k, size, T) : m == SLASH ? drawSlash(s, k, T, seed) : m == SCAR ? drawScar(s, k, size, seed, T) : m == FLARE ? drawFlare(s, k, seed) : m == GLYPH ? drawGlyph(s, k, age, size, seed, T)
        : m == LANE ? drawLane(s, k, age, size, seed, T) : m == STREAK ? drawStreak(s) : m == PUFF ? drawPuff(s, k, seed, T) : drawWall(s, k, size, seed, T);
    c *= smoothstep(0.35, 1.5, length(vPos)); // au ras de l'oeil, l'effet s'efface : il boucherait la vue
    if (max(max(c.r, c.g), max(c.b, c.a)) < 0.004) discard;
    fragColor = c; // deja multiplie par l'opacite : le melange ajoute la lumiere et masque le fond selon alpha
}
