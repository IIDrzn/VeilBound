#version 330
#moj_import <minecraft:fog.glsl>
#moj_import <minecraft:projection.glsl>
#moj_import <minecraft:dynamictransforms.glsl>
in vec3 Position;
in vec4 Color;
in vec2 UV0;
in ivec2 UV1;
out vec3 viewPosition;
out vec2 surfaceUV;
out vec4 surfaceColor;
flat out ivec2 materialParams;
out float sphericalVertexDistance;
out float cylindricalVertexDistance;
void main(){
    vec4 view=ModelViewMat*vec4(Position,1.0);
    gl_Position=ProjMat*view;
    viewPosition=view.xyz;
    surfaceUV=UV0;
    surfaceColor=Color;
    materialParams=UV1;
    sphericalVertexDistance=fog_spherical_distance(Position);
    cylindricalVertexDistance=fog_cylindrical_distance(Position);
}
