#version 330

#moj_import <minecraft:dynamictransforms.glsl>
#moj_import <minecraft:globals.glsl>

// Matiere d'Uriel aux codes du mod : cubes, metal use en pixels nets, lueurs par forme.
// Sampler0 : couleur (alpha = decoupe). Sampler1 : lueur ; alpha = zone vivante (etoiles de la forme 3, braise de la forme 4).
uniform sampler2D Sampler0;
uniform sampler2D Sampler1;

in vec3 vPos;
in vec3 vNor;
in vec2 vUv;
in vec4 vCol;
in vec4 vRest;
flat in int vFlat;

out vec4 fragColor;

#if PHASE == 1
const vec3 DIR = vec3(0.3505, 0.6210, 0.7011);
const vec3 KEY = vec3(0.6000, 0.5200, 0.3800);
const vec3 SKY = vec3(0.5800, 0.5600, 0.6000);
const vec3 GROUND = vec3(0.3000, 0.2700, 0.2700);
const vec3 RIM = vec3(0.5500, 0.5000, 0.4200);
#elif PHASE == 2
const vec3 DIR = vec3(-0.3980, 0.5970, 0.6965);
const vec3 KEY = vec3(0.5000, 0.4500, 0.3600);
const vec3 SKY = vec3(0.6400, 0.6700, 0.7400);
const vec3 GROUND = vec3(0.4400, 0.4100, 0.4000);
const vec3 RIM = vec3(0.6000, 0.6200, 0.6600);
#elif PHASE == 3
const vec3 DIR = vec3(0.3030, 0.5051, 0.8081);
const vec3 KEY = vec3(0.6200, 0.5400, 0.6600);
const vec3 SKY = vec3(0.5800, 0.5300, 0.7200);
const vec3 GROUND = vec3(0.3400, 0.2600, 0.4400);
const vec3 RIM = vec3(0.7500, 0.4000, 1.0000);
#elif PHASE == 4
const vec3 DIR = vec3(0.0000, 0.4553, 0.8903);
const vec3 KEY = vec3(0.4600, 0.3400, 0.2400);
const vec3 SKY = vec3(0.5600, 0.4600, 0.4200);
const vec3 GROUND = vec3(0.5000, 0.3000, 0.1600);
const vec3 RIM = vec3(1.1000, 0.5500, 0.2000);
#endif
float h31(vec3 p) { p = fract(p * 0.1031); p += dot(p, p.zyx + 31.32); return fract((p.x + p.y) * p.z); }
float vn(vec3 p) {
    vec3 i = floor(p), f = p - i;
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(mix(h31(i), h31(i + vec3(1, 0, 0)), f.x), mix(h31(i + vec3(0, 1, 0)), h31(i + vec3(1, 1, 0)), f.x), f.y), mix(mix(h31(i + vec3(0, 0, 1)), h31(i + vec3(1, 0, 1)), f.x), mix(h31(i + vec3(0, 1, 1)), h31(i + vec3(1, 1, 1)), f.x), f.y), f.z);
}
float ss(float a, float b, float x) { float t = clamp((x - a) / (b - a), 0.0, 1.0); return t * t * (3.0 - 2.0 * t); }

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
#endif
    vec4 tg = pix(Sampler1, vUv);
    vec3 N = normalize(vNor), V = vFlat == 1 ? vec3(0.0, 0.0, -1.0) : normalize(-vPos), glow = tg.rgb, q = floor(vRest.xyz * 2.0) * 0.5;
    float ao = pow(clamp(vRest.w * 1.12, 0.0, 1.0), 1.2), ndl = max(dot(N, DIR), 0.0), ndv = max(dot(N, V), 0.0), h = 0.5 + 0.5 * N.y, tm = mod(GameTime * 24000.0, 24000.0);
    vec3 c = tb.rgb * (mix(GROUND, SKY, h) + KEY * ndl) * (0.42 + 0.58 * ao);
    if (ndl > 0.0) c += KEY * pow(max(dot(N, normalize(DIR + V)), 0.0), 22.0) * 0.42 * dot(tb.rgb, vec3(0.30, 0.55, 0.15)) * ao;
    c += RIM * (tb.rgb * 0.6 + 0.2) * pow(1.0 - ndv, 4.0) * 0.55 * (0.4 + 0.6 * h) * ao;
#if PHASE == 3
    if (tg.a > 0.5) { float a = h31(q * 1.7); glow *= 0.35 + 0.65 * (0.5 + 0.5 * sin(tm * (0.05 + 0.10 * a) + a * 300.0)); }
#endif
#if PHASE == 4
    if (tg.a > 0.5) {
        float n1 = vn(vec3(q.x * 0.13, q.y * 0.085 - tm * 0.050, q.z * 0.13)), n2 = vn(vec3(q.x * 0.36 + tm * 0.02, q.y * 0.27 - tm * 0.13, q.z * 0.36)), fl = floor(ss(0.26, 0.78, n1 * 0.62 + n2 * 0.42) * 5.0 + 0.5) / 5.0;
        glow *= mix(vec3(0.86, 0.46, 0.17), vec3(1.08, 1.06, 1.0), fl);
        c += vec3(0.20, 0.055, 0.012) * fl * ao;
    }
#endif
#ifdef WRECK
    float rim = smoothstep(0.650, 0.705, hole), crack = smoothstep(0.016, 0.0, abs(vn(wq * 0.17 + 21.0) - 0.5)), beat = 0.72 + 0.28 * sin(tm * 0.21 + wq.y * 0.20);
    c = mix(vec3(dot(c, vec3(0.30, 0.55, 0.15))), c, 0.60) * mix(0.80, 0.20, rim);
    glow = glow * 0.16 + vec3(0.22, 1.00, 0.92) * (floor((rim * 0.95 + crack * 0.70) * 5.0 + 0.5) / 5.0) * beat;
#endif
    float m = min(1.0, max(glow.x, max(glow.y, glow.z)) * 1.15);
    fragColor = vec4((c * (1.0 - m) + glow) * vCol.rgb, vCol.a) * ColorModulator;
}
