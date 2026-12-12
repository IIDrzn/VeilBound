#version 330

#moj_import <minecraft:fog.glsl>
#moj_import <minecraft:projection.glsl>
#moj_import <minecraft:dynamictransforms.glsl>

in vec3 Position;
in vec4 Color;
in vec2 UV0;
#ifdef VEILFX_LEGACY_EMISSION
in ivec2 UV1;
flat out float legacyEmissionMultiplier;
#endif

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
#ifdef VEILFX_LEGACY_EMISSION
    legacyEmissionMultiplier=UV1.x==0?1.0:clamp(float(UV1.x-1)/256.0,0.0,32.0);
#endif
    sphericalVertexDistance = fog_spherical_distance(Position);
    cylindricalVertexDistance = fog_cylindrical_distance(Position);
}
