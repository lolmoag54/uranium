#version 330

#moj_import <minecraft:fog.glsl>
#moj_import <minecraft:dynamictransforms.glsl>

// Ciel du Wasteland (UraniumSky) : nuages de cendre, soleil voile, lune, aurores, eclairs, ruines a l'horizon. En pixels nets, comme les blocs.
// Sampler0 : bruit (R nuages, G detail, B cretes). Sampler1 : horizon (R centrale, G ville, B feux).
// ColorModulator : couleur du ciel, 1 = ciel entier / 0 = par-dessus celui d'un pack de shaders. ModelOffset : direction du soleil.
// TextureMat : aurore + force | feux de l'horizon + force | couverture, jour, etoiles, eclair | direction de l'eclair, temps, tempete, ruines.
uniform sampler2D Sampler0;
uniform sampler2D Sampler1;

in vec3 ray;

out vec4 fragColor;

const float PI = 3.14159265, GRID = 232.0;

float hash(vec3 p) { p = fract(p * 0.1031); p += dot(p, p.zyx + 31.32); return fract((p.x + p.y) * p.z); }
vec3 noise(vec2 p) { return textureLod(Sampler0, p, 0.0).rgb; }

/** Direction ramenee sur la grille d'un cube : un pixel de ciel. cell : son numero. */
vec3 snap(vec3 d, out vec3 cell) {
    vec3 a = abs(d);
    float m = max(a.x, max(a.y, a.z));
    cell = floor(d / m * GRID);
    return normalize((cell + 0.5) / GRID);
}

float cloud(vec2 p, vec2 drift) { return noise(p + drift).r * 0.68 + noise(p * 3.0 + drift * 1.7).g * 0.32; }

void main() {
    vec3 sky = ColorModulator.rgb, fog = FogColor.rgb, sun = ModelOffset, aurora = TextureMat[0].rgb, fire = TextureMat[1].rgb;
    float auroraK = TextureMat[0].a, fireK = TextureMat[1].a, cover = TextureMat[2].x, day = TextureMat[2].y, starK = TextureMat[2].z, flash = TextureMat[2].w, flashAt = TextureMat[3].x, time = TextureMat[3].y, storm = TextureMat[3].z, ruins = TextureMat[3].w;
    vec3 cell, d = snap(normalize(ray), cell);
    float up = d.y, high = max(up, 0.0), az = atan(d.z, d.x), night = 1.0 - day, dither = hash(cell);

    // fond : la brume du sol monte vers un ciel plus sombre
    vec3 zenith = sky * mix(0.42, 0.36, storm);
    vec3 col = mix(fog, zenith, 1.0 - exp(-high * 2.6));

    // soleil et lune derriere la poussiere
    float s = dot(d, sun), low = smoothstep(0.30, -0.05, sun.y), sunUp = smoothstep(-0.16, 0.06, sun.y);
    vec3 warm = mix(vec3(1.0, 0.93, 0.78), vec3(1.0, 0.42, 0.13), low);
    float halo = (pow(max(s, 0.0), 5.0) * 0.15 + pow(max(s, 0.0), 40.0) * 0.26) * sunUp, dusk = low * sunUp * pow(max(dot(normalize(d.xz + 1e-4), normalize(sun.xz + 1e-4)), 0.0), 2.0) * exp(-high * 4.0);
    col += warm * halo * (1.0 - storm * 0.7) + vec3(0.85, 0.27, 0.07) * dusk * 0.42 * (1.0 - storm * 0.8);
    vec3 e1 = normalize(cross(sun, vec3(0.0, 0.0, 1.0))), e2 = cross(sun, e1);
    float turn = atan(dot(d, e1), dot(d, e2)) / PI, rays = smoothstep(0.42, 0.78, noise(vec2(turn * 2.0, time * 0.0016)).g * 0.6 + noise(vec2(turn * 5.0, 0.3 - time * 0.0010)).g * 0.4) * pow(max(s, 0.0), 7.0) * sunUp * (1.0 - storm);
    float disc = smoothstep(0.9977, 0.9981, s) * sunUp;
    vec3 md = -sun;
    float m = dot(d, md), moonUp = smoothstep(-0.10, 0.08, md.y) * night, moon = smoothstep(0.9968, 0.9972, m) * moonUp;
    vec3 pale = mix(vec3(0.86, 0.90, 0.88), aurora, 0.22);
    col += pale * (pow(max(m, 0.0), 18.0) * 0.10 + pow(max(m, 0.0), 220.0) * 0.22) * moonUp;

    // etoiles, seulement dans les trous de cendre
    float star = step(0.9972, dither) * smoothstep(0.03, 0.25, up) * starK;
    vec3 stars = mix(vec3(0.75, 0.85, 1.0), vec3(1.0, 0.85, 0.65), fract(dither * 9173.0)) * star * (0.45 + 0.55 * sin(time * (0.6 + 2.0 * fract(dither * 517.0)) + dither * 900.0) * 0.5 + 0.3);

    // aurores : cretes du bruit empilees en rideaux
    vec3 veil = vec3(0.0);
    if (auroraK * night > 0.01 && up > 0.04) {
        vec2 q = d.xz / (up + 0.16) * 0.085;
        float sum = 0.0, tip = 0.0, t0 = time * 0.0009;
        for (int i = 0; i < 12; i++) {
            float k = (float(i) + dither) / 12.0;
            vec2 p = q * (1.0 + k * 0.55), w = noise(p * 0.55 + vec2(t0, -t0 * 0.6)).rg - 0.5;
            float fold = 1.0 - abs(sin(p.y * 7.0 + p.x * 2.6 + w.x * 9.0 + w.y * 3.0 + t0 * 9.0));
            float r = pow(fold, 11.0) * smoothstep(0.38, 0.66, noise(p * 0.42 + vec2(-t0 * 0.7, 0.4)).r) * (0.35 + 1.1 * noise(vec2(p.x * 7.0 - p.y * 3.0 + t0 * 2.0, 0.17)).g);
            sum += r * (1.0 - k) * (1.0 - k);
            tip += r * k;
        }
        vec3 crown = mix(aurora.gbr, vec3(0.72, 0.30, 0.95), 0.6);
        veil = (aurora * sum * 0.55 + crown * tip * 0.20) * smoothstep(0.04, 0.26, up) * auroraK * night;
    }

    // deux couches de cendre poussees par le vent, eclairees par le cote du soleil
    float wind = time * 0.0011;
    vec2 plane = d.xz / (high + 0.13), toSun = normalize((day > 0.5 ? sun.xz : md.xz) + 1e-4) * 0.020;
    vec2 pa = plane * 0.058, pb = plane * 0.115;
    float na = cloud(pa, vec2(wind, wind * 0.3)), nb = cloud(pb, vec2(wind * 2.4, -wind * 0.5) + 0.37);
    float gate = 0.92 - cover * 0.72 - storm * 0.14, da = smoothstep(gate, gate + 0.30, na), db = smoothstep(gate + 0.03, gate + 0.24, nb);
    float la = clamp(0.5 + (na - cloud(pa + toSun, vec2(wind, wind * 0.3))) * 5.5, 0.0, 1.0), lb = clamp(0.5 + (nb - cloud(pb + toSun, vec2(wind * 2.4, -wind * 0.5) + 0.37)) * 6.5, 0.0, 1.0);
    vec3 dark = mix(sky * 0.44, fog * 0.52, 0.45) * mix(1.0, 0.78, storm), bright = mix(fog, vec3(dot(fog, vec3(0.33))) * 1.30, 0.30) * mix(1.0, 0.86, storm) * (1.0 + 0.06 * day) + warm * (halo * 0.8 + 0.04 * sunUp) + pale * moonUp * 0.05;
    vec3 below = fire * fireK * (0.10 + 0.30 * night) * exp(-high * 3.2) + aurora * auroraK * night * 0.045;
    float bank = smoothstep(0.015, 0.20, up), a1 = da * 0.80 * bank, a2 = db * 0.92 * bank;
    float open = (1.0 - a1) * (1.0 - a2);
    vec3 orb = mix(warm, vec3(1.0, 0.95, 0.80), 0.72) * disc * (1.12 - 0.5 * storm) + pale * moon * (0.58 + 0.42 * noise(d.xz * 5.0 + d.y * 3.0).r - 0.25 * step(0.62, noise(d.zx * 9.0 + 0.3).g));
    col = mix(col, orb, clamp(max(disc, moon), 0.0, 1.0) * (0.35 + 0.65 * open)) + (stars + veil) * open;
    col = mix(col, mix(dark, bright, la) + below, a1);
    col = mix(col, mix(dark * 0.82, bright * 0.94, lb) + below * 1.35, a2);
    col += warm * rays * 0.12 * (0.35 + 0.65 * open);

    // eclair : la nuee s'allume de l'interieur, puis le trait
    if (flash > 0.004) {
        float x = mod(az - flashAt + PI, 2.0 * PI) - PI, near = exp(-x * x * 5.0 - high * high * 3.0);
        vec3 white = mix(vec3(0.80, 0.88, 1.0), aurora, 0.28);
        col += white * flash * near * (0.16 + 0.75 * max(a1 * (1.0 - la), a2 * (1.0 - lb)) + 0.25 * nb);
        float jag = (noise(vec2(up * 0.7, flashAt)).r - 0.5) * 0.40 + (noise(vec2(up * 2.6, flashAt * 1.7)).g - 0.5) * 0.10, path = x + jag, fork = path + max(0.17 - up, 0.0) * (0.55 + 0.8 * fract(flashAt * 7.0));
        float bolt = step(abs(path), 0.0055) + step(abs(fork), 0.0035) * step(up, 0.17) * 0.6;
        col += white * flash * step(up, 0.36) * smoothstep(-0.03, 0.0, up) * (bolt * 1.6 + exp(-abs(path) * 34.0) * 0.35);
    }

    // brume qui defile au ras du sol
    float mist = noise(vec2(az / PI * 1.5 + wind * 6.0, up * 1.6 + wind)).r - 0.5, band = exp(-abs(up) * 11.0);
    col += fog * mist * band * 0.22 + fire * fireK * band * (0.05 + 0.34 * night) * (0.55 + 0.9 * noise(vec2(az / PI * 1.0 + 0.2, time * 0.002)).r - 0.35);

    // ruines : la brume en mange le pied
    if (ruins > 0.01 && up > -0.05 && up < 0.42) {
        vec2 uv = vec2(az / (2.0 * PI), 1.0 - asin(clamp(up, -1.0, 1.0)) * 2048.0 / (2.0 * PI) / 128.0 - 0.02);
        if (uv.y > 0.0) {
            vec3 h = textureLod(Sampler1, vec2(uv.x, min(uv.y, 0.995)), 0.0).rgb;
            float foot = smoothstep(-0.01, 0.075, up);
            vec3 shade = mix(col, dark * 0.75, 0.62);
            col = mix(col, shade, h.g * ruins * 0.42 * foot);
            col = mix(col, shade * 0.86, h.r * ruins * 0.70 * foot);
            float blink = step(0.45, fract(time * 0.42 + floor(uv.x * 97.0) * 0.37));
            col += (h.b > 0.6 ? vec3(1.0, 0.13, 0.07) * blink : vec3(1.0, 0.62, 0.25) * 0.55) * step(0.2, h.b) * ruins * (0.25 + 0.75 * night);
        }
    }

    // sous un pack de shaders : rien au ras du sol, on garde sa propre brume
    float full = ColorModulator.a, alpha = mix(smoothstep(0.05, 0.30, up), 1.0, full);
    if (alpha < 0.004) discard;
    col += (dither - 0.5) * 0.010; // casse les bandes de degrade
    fragColor = vec4(max(col, 0.0), alpha);
}
