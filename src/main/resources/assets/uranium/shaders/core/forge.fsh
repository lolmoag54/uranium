#version 330

#moj_import <minecraft:dynamictransforms.glsl>
#moj_import <minecraft:globals.glsl>

// Matiere des boss (UraniumForge) : metal use en pixels nets, eclats, contre-jour, lueurs qui vivent.
// Sampler0 : couleur (alpha = decoupe). Sampler1 : lueur ; alpha = fissure animee. LOOK = boss x 10 + phase.
uniform sampler2D Sampler0;
uniform sampler2D Sampler1;

in vec3 vPos;
in vec3 vNor;
in vec2 vUv;
in vec4 vCol;
in vec4 vRest;
flat in int vFlat;

out vec4 fragColor;

#if LOOK == 11
const vec3 DIR = vec3(0.3505, 0.6210, 0.7011);
const vec3 KEY = vec3(0.6200, 0.5500, 0.4200);
const vec3 SKY = vec3(0.5600, 0.5800, 0.5800);
const vec3 GROUND = vec3(0.2800, 0.2900, 0.2600);
const vec3 RIM = vec3(0.3500, 0.7500, 0.2500);
#elif LOOK == 12
const vec3 DIR = vec3(0.3505, 0.6210, 0.7011);
const vec3 KEY = vec3(0.6600, 0.5000, 0.3400);
const vec3 SKY = vec3(0.5600, 0.5200, 0.5000);
const vec3 GROUND = vec3(0.3600, 0.2600, 0.2000);
const vec3 RIM = vec3(1.0000, 0.5000, 0.1200);
#elif LOOK == 13
const vec3 DIR = vec3(0.1011, 0.3538, 0.9299);
const vec3 KEY = vec3(0.5200, 0.3600, 0.2400);
const vec3 SKY = vec3(0.5000, 0.4000, 0.3600);
const vec3 GROUND = vec3(0.6000, 0.3000, 0.1200);
const vec3 RIM = vec3(1.3000, 0.5000, 0.1000);
#elif LOOK == 21
const vec3 DIR = vec3(0.3505, 0.6210, 0.7011);
const vec3 KEY = vec3(0.6000, 0.5400, 0.4200);
const vec3 SKY = vec3(0.5600, 0.5800, 0.6000);
const vec3 GROUND = vec3(0.3000, 0.2800, 0.2600);
const vec3 RIM = vec3(0.4000, 0.8000, 0.3500);
#elif LOOK == 22
const vec3 DIR = vec3(-0.2981, 0.7454, 0.5963);
const vec3 KEY = vec3(0.5000, 0.6000, 0.7800);
const vec3 SKY = vec3(0.4800, 0.5600, 0.7200);
const vec3 GROUND = vec3(0.2600, 0.2600, 0.3400);
const vec3 RIM = vec3(0.4500, 0.7500, 1.3000);
#elif LOOK == 23
const vec3 DIR = vec3(0.0000, 0.7071, 0.7071);
const vec3 KEY = vec3(0.8000, 0.7600, 0.6000);
const vec3 SKY = vec3(0.5800, 0.6200, 0.8000);
const vec3 GROUND = vec3(0.3400, 0.3000, 0.3600);
const vec3 RIM = vec3(1.1000, 1.0000, 0.7000);
#elif LOOK == 31
const vec3 DIR = vec3(0.3505, 0.6210, 0.7011);
const vec3 KEY = vec3(0.6200, 0.5400, 0.4000);
const vec3 SKY = vec3(0.5800, 0.5700, 0.5400);
const vec3 GROUND = vec3(0.3000, 0.2700, 0.2400);
const vec3 RIM = vec3(0.3000, 0.7500, 0.6000);
#elif LOOK == 32
const vec3 DIR = vec3(-0.3505, 0.6210, 0.7011);
const vec3 KEY = vec3(0.4800, 0.4400, 0.6200);
const vec3 SKY = vec3(0.5000, 0.4600, 0.6400);
const vec3 GROUND = vec3(0.2800, 0.2200, 0.3600);
const vec3 RIM = vec3(0.7000, 0.4000, 1.1000);
#elif LOOK == 33
const vec3 DIR = vec3(0.1005, 0.7035, 0.7035);
const vec3 KEY = vec3(0.6600, 0.6000, 0.7000);
const vec3 SKY = vec3(0.4600, 0.4400, 0.6600);
const vec3 GROUND = vec3(0.2400, 0.2000, 0.4000);
const vec3 RIM = vec3(1.0000, 0.8500, 0.5000);
#elif LOOK == 41
const vec3 DIR = vec3(0.3505, 0.6210, 0.7011);
const vec3 KEY = vec3(0.5200, 0.4600, 0.5400);
const vec3 SKY = vec3(0.5400, 0.5000, 0.6200);
const vec3 GROUND = vec3(0.2800, 0.2400, 0.3400);
const vec3 RIM = vec3(0.7000, 0.4500, 1.0000);
#elif LOOK == 42
const vec3 DIR = vec3(-0.3055, 0.6313, 0.7128);
const vec3 KEY = vec3(0.6000, 0.4200, 0.5000);
const vec3 SKY = vec3(0.5400, 0.4400, 0.5400);
const vec3 GROUND = vec3(0.3400, 0.2000, 0.2800);
const vec3 RIM = vec3(1.2000, 0.3500, 0.7000);
#elif LOOK == 43
const vec3 DIR = vec3(0.2018, 0.5549, 0.8071);
const vec3 KEY = vec3(0.6600, 0.6200, 0.6600);
const vec3 SKY = vec3(0.5600, 0.5400, 0.6000);
const vec3 GROUND = vec3(0.3400, 0.2600, 0.3000);
const vec3 RIM = vec3(1.3000, 0.3000, 0.4200);
#elif LOOK == 51
const vec3 DIR = vec3(0.3505, 0.6210, 0.7011);
const vec3 KEY = vec3(0.5600, 0.5400, 0.4600);
const vec3 SKY = vec3(0.5200, 0.5600, 0.6200);
const vec3 GROUND = vec3(0.2600, 0.2700, 0.3000);
const vec3 RIM = vec3(0.3500, 0.7500, 1.2000);
#elif LOOK == 52
const vec3 DIR = vec3(-0.3505, 0.6210, 0.7011);
const vec3 KEY = vec3(0.5200, 0.4600, 0.6000);
const vec3 SKY = vec3(0.5200, 0.4800, 0.6400);
const vec3 GROUND = vec3(0.2800, 0.2200, 0.3600);
const vec3 RIM = vec3(0.8500, 0.4000, 1.2000);
#elif LOOK == 53
const vec3 DIR = vec3(0.0000, 0.4061, 0.9138);
const vec3 KEY = vec3(0.5600, 0.3800, 0.3400);
const vec3 SKY = vec3(0.5200, 0.4200, 0.4400);
const vec3 GROUND = vec3(0.4200, 0.1600, 0.1400);
const vec3 RIM = vec3(1.3000, 0.2200, 0.1800);
#elif LOOK == 54
const vec3 DIR = vec3(0.0000, 0.7557, 0.6549);
const vec3 KEY = vec3(0.6200, 0.7400, 0.8600);
const vec3 SKY = vec3(0.5000, 0.6200, 0.8000);
const vec3 GROUND = vec3(0.3000, 0.3800, 0.5600);
const vec3 RIM = vec3(0.7000, 1.2000, 1.6000);
#elif LOOK == 61
const vec3 DIR = vec3(0.3505, 0.6210, 0.7011);
const vec3 KEY = vec3(0.6200, 0.5600, 0.4400);
const vec3 SKY = vec3(0.5000, 0.5000, 0.6000);
const vec3 GROUND = vec3(0.2600, 0.2400, 0.3200);
const vec3 RIM = vec3(1.0000, 0.8000, 0.4500);
#elif LOOK == 62
const vec3 DIR = vec3(-0.3505, 0.6210, 0.7011);
const vec3 KEY = vec3(0.5400, 0.4600, 0.6400);
const vec3 SKY = vec3(0.4800, 0.4400, 0.6600);
const vec3 GROUND = vec3(0.2800, 0.2000, 0.4000);
const vec3 RIM = vec3(0.9000, 0.5000, 1.4000);
#elif LOOK == 63
const vec3 DIR = vec3(0.0000, 0.7071, 0.7071);
const vec3 KEY = vec3(0.6000, 0.6400, 0.8000);
const vec3 SKY = vec3(0.4600, 0.5000, 0.7800);
const vec3 GROUND = vec3(0.2600, 0.2600, 0.5000);
const vec3 RIM = vec3(0.7000, 0.9000, 1.7000);
#elif LOOK == 65
const vec3 DIR = vec3(-0.2526, 0.5555, 0.7923);
const vec3 KEY = vec3(0.4600, 0.6000, 0.6200);
const vec3 SKY = vec3(0.4400, 0.5300, 0.5700);
const vec3 GROUND = vec3(0.1200, 0.3000, 0.3000);
const vec3 RIM = vec3(0.3500, 1.5000, 1.4000);
#elif LOOK == 71
const vec3 DIR = vec3(-0.3010, 0.6220, 0.7224);
const vec3 KEY = vec3(0.7000, 0.6400, 0.5400);
const vec3 SKY = vec3(0.6000, 0.5800, 0.6600);
const vec3 GROUND = vec3(0.3400, 0.2900, 0.3300);
const vec3 RIM = vec3(1.2000, 0.9500, 0.5500);
#elif LOOK == 72
const vec3 DIR = vec3(0.0000, 0.3987, 0.9171);
const vec3 KEY = vec3(0.6600, 0.5200, 0.4200);
const vec3 SKY = vec3(0.5600, 0.4600, 0.4600);
const vec3 GROUND = vec3(0.5000, 0.2200, 0.1200);
const vec3 RIM = vec3(1.7000, 0.7000, 0.3000);
#elif LOOK == 73
const vec3 DIR = vec3(0.3505, 0.6210, 0.7011);
const vec3 KEY = vec3(0.5600, 0.6200, 0.7400);
const vec3 SKY = vec3(0.5000, 0.5800, 0.7600);
const vec3 GROUND = vec3(0.2400, 0.2800, 0.4200);
const vec3 RIM = vec3(0.5000, 1.0000, 1.7000);
#elif LOOK == 74
const vec3 DIR = vec3(-0.3505, 0.6210, 0.7011);
const vec3 KEY = vec3(0.7200, 0.6400, 0.5600);
const vec3 SKY = vec3(0.6000, 0.5600, 0.6000);
const vec3 GROUND = vec3(0.4000, 0.2800, 0.3200);
const vec3 RIM = vec3(1.4000, 0.7000, 0.7500);
#elif LOOK == 81
const vec3 DIR = vec3(0.3505, 0.6210, 0.7011);
const vec3 KEY = vec3(0.6400, 0.5400, 0.3800);
const vec3 SKY = vec3(0.5600, 0.5400, 0.5400);
const vec3 GROUND = vec3(0.3200, 0.2400, 0.1800);
const vec3 RIM = vec3(1.0000, 0.6600, 0.2800);
#elif LOOK == 82
const vec3 DIR = vec3(-0.3001, 0.6202, 0.7202);
const vec3 KEY = vec3(0.6000, 0.4400, 0.4200);
const vec3 SKY = vec3(0.5400, 0.4600, 0.5000);
const vec3 GROUND = vec3(0.3600, 0.1800, 0.2000);
const vec3 RIM = vec3(1.3000, 0.3600, 0.4000);
#elif LOOK == 83
const vec3 DIR = vec3(0.0000, 0.4192, 0.9079);
const vec3 KEY = vec3(0.6200, 0.5000, 0.3600);
const vec3 SKY = vec3(0.5400, 0.4600, 0.4200);
const vec3 GROUND = vec3(0.5800, 0.3000, 0.1200);
const vec3 RIM = vec3(1.6000, 0.9000, 0.3500);
#elif LOOK == 64
const vec3 DIR = vec3(0.0000, 0.3987, 0.9171);
const vec3 KEY = vec3(0.6200, 0.5000, 0.4400);
const vec3 SKY = vec3(0.6000, 0.5400, 0.5400);
const vec3 GROUND = vec3(0.4600, 0.2000, 0.1400);
const vec3 RIM = vec3(1.5000, 0.5000, 0.2500);
#endif
float h31(vec3 p) { p = fract(p * 0.1031); p += dot(p, p.zyx + 31.32); return fract((p.x + p.y) * p.z); }
float vn(vec3 p) {
    vec3 i = floor(p), f = p - i;
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(mix(h31(i), h31(i + vec3(1, 0, 0)), f.x), mix(h31(i + vec3(0, 1, 0)), h31(i + vec3(1, 1, 0)), f.x), f.y), mix(mix(h31(i + vec3(0, 0, 1)), h31(i + vec3(1, 0, 1)), f.x), mix(h31(i + vec3(0, 1, 1)), h31(i + vec3(1, 1, 1)), f.x), f.y), f.z);
}

// Pixels nets de pres (comme un bloc), sans scintillement de loin.
vec4 pix(sampler2D s, vec2 uv) {
    vec2 z = vec2(textureSize(s, 0)), dx = dFdx(uv), dy = dFdy(uv), w = clamp((abs(dx) + abs(dy)) * z, 1e-4, 1.0), t = uv * z - 0.5 * w;
    return textureGrad(s, (floor(t) + 0.5 + smoothstep(1.0 - w, vec2(1.0), fract(t))) / z, dx, dy);
}

void main() {
    vec4 tb = pix(Sampler0, vUv);
    if (tb.a < 0.25) discard;
#ifdef WRECK // releve par Ylem : troue, calcine, fendu ; ce qui reste brule d'une lumiere d'ame
    vec3 wq = floor(vRest.xyz * 1.0) + 0.5;
    float hole = vn(wq * 0.105 + 3.1) * 0.70 + vn(wq * 0.31 + 9.0) * 0.36;
    if (hole > 0.705) discard;
#ifdef SPECTRE // Ylem sort de la grande tombe : on voit a travers lui par lambeaux qui montent
    float veil = vn(vec3(vRest.x * 0.055, vRest.y * 0.045 - mod(GameTime * 24000.0, 24000.0) * 0.022, vRest.z * 0.055));
    if (veil > 0.40 && mod(floor(gl_FragCoord.x) + floor(gl_FragCoord.y), 2.0) < 1.0) discard;
#endif
#endif
    vec4 tg = pix(Sampler1, vUv);
    vec3 N = normalize(vNor), V = vFlat == 1 ? vec3(0.0, 0.0, -1.0) : normalize(-vPos), glow = tg.rgb, q = floor(vRest.xyz * 2.0) * 0.5;
    float ao = pow(clamp(vRest.w * 1.12, 0.0, 1.0), 1.2), ndl = max(dot(N, DIR), 0.0), ndv = max(dot(N, V), 0.0), h = 0.5 + 0.5 * N.y, tm = mod(GameTime * 24000.0, 24000.0);
    vec3 c = tb.rgb * (mix(GROUND, SKY, h) + KEY * ndl) * (0.42 + 0.58 * ao);
    if (ndl > 0.0) c += KEY * pow(max(dot(N, normalize(DIR + V)), 0.0), 26.0) * 0.55 * dot(tb.rgb, vec3(0.30, 0.55, 0.15)) * ao;
    c += RIM * (tb.rgb * 0.6 + 0.2) * pow(1.0 - ndv, 3.5) * 0.60 * (0.4 + 0.6 * h) * ao;
    glow *= 0.90 + 0.10 * sin(tm * 0.11 + q.y * 0.12);
    if (tg.a > 0.5) {
#if LOOK == 13 || LOOK == 83
        float n = vn(vec3(q.x * 0.14, q.y * 0.10 - tm * 0.045, q.z * 0.14)) * 0.65 + vn(vec3(q.x * 0.4, q.y * 0.3 - tm * 0.12, q.z * 0.4)) * 0.45; // corium qui coule
        glow *= mix(vec3(0.60, 0.36, 0.20), vec3(1.15), smoothstep(0.28, 0.75, n));
        c += vec3(0.16, 0.045, 0.010) * n * ao;
#elif LOOK / 10 == 2
        float n = vn(vec3(q.x * 0.22, q.y * 0.22 - tm * 0.55, q.z * 0.22)); // decharges
        glow *= 0.35 + 1.35 * smoothstep(0.52, 0.82, n);
#elif LOOK == 33 || LOOK == 63
        float a = h31(q * 1.7); // etoiles
        glow *= 0.30 + 0.70 * (0.5 + 0.5 * sin(tm * (0.05 + 0.10 * a) + a * 300.0));
#else
        float n = vn(vec3(q.x * 0.16, q.y * 0.13 - tm * 0.07, q.z * 0.16));
        glow *= 0.40 + 1.00 * smoothstep(0.30, 0.72, n);
#endif
    }
#ifdef WRECK
    float rim = smoothstep(0.650, 0.705, hole), crack = smoothstep(0.016, 0.0, abs(vn(wq * 0.17 + 21.0) - 0.5)), beat = 0.72 + 0.28 * sin(tm * 0.21 + wq.y * 0.20);
    c = mix(vec3(dot(c, vec3(0.30, 0.55, 0.15))), c, 0.60) * mix(0.80, 0.20, rim);
    glow = glow * 0.16 + vec3(0.22, 1.00, 0.92) * (floor((rim * 0.95 + crack * 0.70) * 5.0 + 0.5) / 5.0) * beat;
#endif
    float m = min(1.0, max(glow.x, max(glow.y, glow.z)) * 1.15);
    fragColor = vec4((c * (1.0 - m) + glow) * vCol.rgb, vCol.a) * ColorModulator;
}
