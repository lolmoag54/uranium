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
out vec4 vRest;
flat out int vFlat;

// Uriel : la position est deja relative a la camera ; UV1/UV2 portent l'occultation et la position au repos (1/8 de pixel)
void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    vPos = Position;
    vNor = Normal;
    vUv = UV0;
    vCol = Color;
    vFlat = UV1.x >= 1000 ? 1 : 0; // dessine dans un ecran (arbre technologique) : pas de perspective
    vRest = vec4(float(UV2.x) / 8.0, float(UV1.y) / 8.0, float(UV2.y) / 8.0, float(UV1.x - vFlat * 1000) / 255.0);
}
