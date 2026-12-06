#version 330

#moj_import <minecraft:fog.glsl>
#moj_import <minecraft:projection.glsl>
#moj_import <minecraft:dynamictransforms.glsl>

in vec3 Position;
in vec4 Color;
in vec2 UV0;

out vec3 viewPosition;
out vec4 portalProjection;
out vec2 surfaceUV;
out vec4 surfaceColor;
out float sphericalVertexDistance;
out float cylindricalVertexDistance;

void main() {
    vec4 view = ModelViewMat * vec4(Position, 1.0);
    gl_Position = ProjMat * view;
    viewPosition = view.xyz;
    portalProjection = projection_from_position(gl_Position);
    surfaceUV = UV0;
    surfaceColor = Color;
    sphericalVertexDistance = fog_spherical_distance(Position);
    cylindricalVertexDistance = fog_cylindrical_distance(Position);
}
