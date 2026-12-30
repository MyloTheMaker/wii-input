#version 150

uniform sampler2D Sampler0;
uniform vec4 ColorModulator;
uniform float Edge;

in vec2 texCoord0;
in vec4 vertexColor;

out vec4 fragColor;

void main() {
    vec4 color = texture(Sampler0, texCoord0);
    // solid things: there or not there, along a clean line. See-through things: as they are, without the dots nobody can see
    if (Edge > 0.5) {
        if (color.a < 0.5) discard;
        color.a = 1.0;
    }
    color *= vertexColor * ColorModulator;
    if (color.a < 0.03) discard;
    fragColor = color;
}
