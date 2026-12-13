#version 330

#moj_import <minecraft:fog.glsl>
#moj_import <minecraft:projection.glsl>
#moj_import <minecraft:dynamictransforms.glsl>

in vec3 Position;
in vec4 Color;
in vec2 UV0;
#if defined(VEILFX_LEGACY_EMISSION) || defined(FUGA_FLAME) || defined(HEIAN_CRIMSON) || defined(ICE_AUTHORED) || defined(FIRE_PLUME)
in ivec2 UV1;
#endif
#ifdef VEILFX_LEGACY_EMISSION
flat out float legacyEmissionMultiplier;
#endif
#if defined(FUGA_FLAME) || defined(HEIAN_CRIMSON) || defined(ICE_AUTHORED) || defined(FIRE_PLUME)
flat out vec3 authoredShaderTint;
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
#if defined(FUGA_FLAME) || defined(HEIAN_CRIMSON) || defined(ICE_AUTHORED) || defined(FIRE_PLUME)
    int tintBits=UV1.y & 65535;
    authoredShaderTint=(tintBits & 32768)!=0?vec3(float((tintBits>>10)&31),float((tintBits>>5)&31),float(tintBits&31))/31.0:vec3(-1.0);
#endif
#ifdef VEILFX_LEGACY_EMISSION
    legacyEmissionMultiplier=UV1.x==0?1.0:clamp(float(UV1.x-1)/256.0,0.0,32.0);
#endif
    sphericalVertexDistance = fog_spherical_distance(Position);
    cylindricalVertexDistance = fog_cylindrical_distance(Position);
}
