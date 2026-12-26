#version 330

#moj_import <minecraft:dynamictransforms.glsl>

// Lueurs des boss, ajoutees a l'image : flammes de la couronne, aura des lames, halo, silhouettes de lumiere.
uniform sampler2D Sampler0;

in vec2 vUv;
in vec4 vCol;

out vec4 fragColor;

// Pixels nets de pres (comme un bloc), sans scintillement de loin.
vec4 pix(sampler2D s, vec2 uv) {
    vec2 z = vec2(textureSize(s, 0)), dx = dFdx(uv), dy = dFdy(uv), w = clamp((abs(dx) + abs(dy)) * z, 1e-4, 1.0), t = uv * z - 0.5 * w;
    return textureGrad(s, (floor(t) + 0.5 + smoothstep(1.0 - w, vec2(1.0), fract(t))) / z, dx, dy);
}

void main() {
    vec4 c = pix(Sampler0, vUv);
#ifdef CUT
    if (c.a < 0.25) discard; // la matiere elle-meme, en silhouette
#endif
    if (c.r + c.g + c.b < 0.004) discard;
    fragColor = vec4(c.rgb * vCol.rgb, 1.0) * ColorModulator;
}
