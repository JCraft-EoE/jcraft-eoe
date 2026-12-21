#version 150

uniform sampler2D DiffuseSampler;
uniform float GameTime;
uniform float BiomeWeight;

in vec2 texCoord;

out vec4 fragColor;

void main() {
    vec4 color = texture(DiffuseSampler, texCoord);

    vec3 dawnTint  = vec3(0.9, 0.48, 0.18);
    vec3 dayTint   = vec3(0.97, 0.71, 0.15); // warm orange
    vec3 duskTint  = vec3(0.9, 0.48, 0.18);
    vec3 nightTint = vec3(0.2, 0.77, 0.81); // cold blue

    vec3 biomeTint = vec3(1.0); // placeholder
    float blendFactor = 0.0; // placeholder
    // old formula: mix(dayTint, nightTint, blendFactor)

    // day
    if (GameTime > 0.008333 && GameTime < 0.491667) {
        biomeTint = dayTint;
    }
    // day to sunset/dusk
    else if (GameTime >= 0.491667 && GameTime <= 0.508333) {
        blendFactor = smoothstep(0.491667, 0.508333, GameTime);
        biomeTint = mix(dayTint, duskTint, blendFactor);
    }
    // sunset/dusk
    else if (GameTime > 0.508333 && GameTime < 0.533333) {
        biomeTint = duskTint;
    }
    // sunset/dusk to night
    else if (GameTime >= 0.533333 && GameTime <= 0.55) {
        blendFactor = smoothstep(0.533333, 0.55, GameTime);
        biomeTint = mix(duskTint, nightTint, blendFactor);
    }
    // night
    else if (GameTime > 0.55 && GameTime < 0.95) {
        biomeTint = nightTint;
    }
    // night to sunrise/dawn
    else if (GameTime >= 0.95 && GameTime <= 0.966667) {
        blendFactor = smoothstep(0.95, 0.966667, GameTime);
        biomeTint = mix(nightTint, dawnTint, blendFactor);
    }
    // sunrise/dawn
    else if (GameTime > 0.966667 && GameTime < 0.991667) {
        biomeTint = dawnTint;
    }
    // sunrise/dawn to daytime
    else if (GameTime >= 0.991667 || GameTime <= 0.008333) {
        // adjust for the 1.0 to 0.0 loop boundary point
        float adjustedTime = (GameTime >= 0.991667) ? GameTime : (GameTime + 1.0);
        blendFactor = 1.0 - smoothstep(0.991667, 1.008333, adjustedTime);
        biomeTint = mix(dayTint, dawnTint, blendFactor);
    }

    vec3 finalTint = mix(vec3(1.0), biomeTint, BiomeWeight);
    color.rgb *= finalTint;

    fragColor = color;
}
