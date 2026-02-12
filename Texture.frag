#version 330 core

in vec3 fN;
in vec3 fE;
in vec3 fL;
in vec2 fTexCoord;

out vec4 fColor;

uniform vec4 AmbientProduct;
uniform vec4 DiffuseProduct;
uniform vec4 SpecularProduct;
uniform float Shininess;
uniform sampler2D texture;

void main() {
    // Normalize
    vec3 N = normalize(fN);
    vec3 E = normalize(fE);
    vec3 L = normalize(fL);

    // Halfway vector
    vec3 H = normalize(L + E);

    // Ambient (very dark)
    vec4 ambient = AmbientProduct;

    // Diffuse with stronger contrast
    float Kd = max(dot(L, N), 0.0);
    vec4 diffuse = Kd * DiffuseProduct;

    // Specular
    float Ks = 0.0;
    if (dot(L, N) > 0.0) {
        Ks = pow(max(dot(N, H), 0.0), Shininess);
    }
    vec4 specular = Ks * SpecularProduct;

    // Sample texture
    vec4 texColor = texture2D(texture, fTexCoord);

    // Blend with clamping to prevent over-brightness
    vec4 litColor = texColor * (ambient + diffuse) + specular;
    fColor = clamp(litColor, 0.0, 1.0);
    fColor.a = 1.0;
}