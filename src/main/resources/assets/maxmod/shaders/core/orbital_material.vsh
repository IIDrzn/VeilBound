#version 330
#moj_import <minecraft:projection.glsl>
#moj_import <minecraft:dynamictransforms.glsl>
in vec3 Position;
in vec4 Color;
in vec2 UV0;
in vec3 Normal;
out vec3 orbitalNormal;
out vec3 orbitalRay;
flat out vec3 solarDirection;
flat out int materialId;
void main(){
    gl_Position=ProjMat*ModelViewMat*vec4(Position,1.0);
    orbitalNormal=Normal;
    orbitalRay=Position;
    solarDirection=Color.rgb*2.0-1.0;
    materialId=int(UV0.x+0.5);
}
