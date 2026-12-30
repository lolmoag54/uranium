#version 330

#moj_import <minecraft:dynamictransforms.glsl>
#moj_import <minecraft:projection.glsl>

in vec3 Position;
in vec4 Color;
in vec2 UV0;
in ivec2 UV1;
in ivec2 UV2;
in vec3 Normal;

out vec3 vPos;
out vec3 vNor;
out vec2 vUv;
out vec4 vCol;
flat out ivec2 vWhat;
flat out vec4 vTime;

// Effets des boss (UraniumBossArt). UV1 = forme + 32 x style, avancement 0..10000 ; UV2 = age en 1/8 de tick, taille en 1/16 de bloc.
void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    vPos = Position;
    vNor = Normal;
    vUv = UV0;
    vCol = Color;
    vWhat = ivec2(UV1.x & 31, UV1.x >> 5);
    vTime = vec4(float(UV1.y) / 10000.0, float(UV2.x) / 8.0, float(UV2.y) / 16.0, Normal.x);
}
