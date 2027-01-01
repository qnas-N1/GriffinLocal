#version 150

uniform sampler2D source;
uniform float scale;
uniform vec2 light;
uniform float transparency;
in vec2 uv;
out vec4 color;

const vec2 size = vec2(320.0,208.0);
const vec2 halfBox = vec2(144.0,87.0);
const float radius = 26.0;

float roundedBox(vec2 p) {
    vec2 q = abs(p) - halfBox + radius;
    return length(max(q, 0.0)) + min(max(q.x,q.y),0.0) - radius;
}

void main() {
    // Top-left GUI coordinates. Distances for the contour are in physical pixels.
    vec2 local = uv * size - vec2(16.0,14.0);
    vec2 p = local - halfBox;
    float sd = roundedBox(p);
    float d = sd * scale;
    float mask = clamp(0.5-d,0.0,1.0);
    float border = mask - clamp(-0.5-d,0.0,1.0);
    float shadowDist = max(0.0, roundedBox(p - vec2(0.0,4.0)));
    float shadow = 0.29 * exp(-shadowDist * shadowDist / 56.0);

    // Bend the captured scene slightly towards the centre near the curved rim.
    vec2 normal = normalize(vec2(roundedBox(p+vec2(0.3,0.0))-sd,
                                 roundedBox(p+vec2(0.0,0.3))-sd) + vec2(0.00001));
    float depth = max(0.0,-sd);
    float rim = exp(-depth * 0.21);
    vec2 refracted = uv - normal * (4.7 * rim) / size;
    vec3 scene = texture(source,refracted).rgb;
    float luma = dot(scene,vec3(0.2126,0.7152,0.0722));
    scene = mix(vec3(luma),scene,1.14);
    // Neutral smoked glass. Compress very bright backgrounds under white lettering.
    vec3 tint = mix(vec3(0.19,0.245,0.325),vec3(0.07,0.105,0.165),local.y/174.0);
    vec3 glass = mix(scene,tint,mix(0.93,0.035,transparency) + 0.22*transparency*smoothstep(0.18,0.86,luma));
    vec2 hotspot = (local-light) / vec2(105.0,62.0);
    float shine = exp(-dot(hotspot,hotspot));
    float top = exp(-max(local.y,0.0)/12.0);
    float sweep = exp(-pow(abs(local.x-light.x)/90.0,2.0));
    glass += vec3(0.85,0.94,1.0) * (0.045*shine + top*(0.055+0.14*sweep));
    glass += vec3(0.83,0.93,1.0) * rim * (0.025 + 0.07*max(0.0,-normal.y));
    float facing = dot(normal,normalize(vec2(-0.65,-1.0)));
    float gleam = 0.22 + 0.58*max(0.0,facing) + 0.27*max(0.0,-facing) + 0.15*shine;
    glass = mix(glass,vec3(0.93,0.975,1.0),gleam * border / max(mask,0.0001));
    // Straight alpha for the standard Minecraft GUI texture pipeline.
    float alpha = mask + (1.0-mask)*shadow;
    color = vec4((glass*mask + vec3(0.015,0.025,0.05)*shadow*(1.0-mask))/max(alpha,0.00001),alpha);
}
