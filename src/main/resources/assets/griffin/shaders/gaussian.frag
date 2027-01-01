#version 150

uniform sampler2D source;
uniform vec2 axis;
in vec2 uv;
out vec4 color;

void main() {
    // A separable 29-tap Gaussian. Linear interpolation combines adjacent taps.
    const float sigma = 5.0;
    vec3 sum = texture(source, uv).rgb;
    float weight = 1.0;
    for (int i = 1; i <= 13; i += 2) {
        vec2 x = vec2(float(i),float(i+1));
        vec2 w = exp(-0.5 * x*x / (sigma*sigma));
        float pairWeight = w.x + w.y;
        vec2 delta = axis * (x.x + w.y / pairWeight);
        sum += (texture(source, uv+delta).rgb + texture(source, uv-delta).rgb) * pairWeight;
        weight += 2.0 * pairWeight;
    }
    color = vec4(sum / weight, 1.0);
}
