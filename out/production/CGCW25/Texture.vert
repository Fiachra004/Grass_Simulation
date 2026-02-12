#version 330 core

in vec3 vPosition;
in vec3 vNormal;
in vec2 vTexCoord;

out vec3 fN;
out vec3 fE;
out vec3 fL;
out vec2 fTexCoord;

uniform mat4 ModelView;
uniform mat4 Projection;
uniform mat4 NormalTransform;
uniform vec4 LightPosition;

void main() {
    // Transform vertex to eye space
    vec4 vpos = ModelView * vec4(vPosition, 1.0);

    // Transform normal to eye space
    fN = (NormalTransform * vec4(vNormal, 0.0)).xyz;

    // Eye vector (from vertex to camera at origin in eye space)
    fE = vec3(0.0, 0.0, 0.0) - vpos.xyz;

    // Light vector (from vertex to light)
    if (LightPosition.w == 0.0) {
        // Directional light
        fL = LightPosition.xyz;
    } else {
        // Point light
        fL = LightPosition.xyz - vpos.xyz;
    }

    // Pass texture coordinates
    fTexCoord = vTexCoord;

    // Final position
    gl_Position = Projection * vpos;
}