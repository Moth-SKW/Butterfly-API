#version 330
${shader_preamble}

layout(std140) uniform SamplerInfo {
    vec2 OutSize;
    vec2 InSize;
};

uniform sampler2D InSampler;

${shader_post_input} vec2 texCoord;
${shader_output} vec4 fragColor;

bool inBounds(ivec2 pixel) {
    ivec2 size = ivec2(InSize);
    return all(greaterThanEqual(pixel, ivec2(0)))
        && all(lessThan(pixel, size));
}

int packedStyleBits(vec4 mask) {
    ivec3 bytes = ivec3(round(mask.rgb * 255.0));
    return ((bytes.r & 15) << 8) | ((bytes.g & 15) << 4) | (bytes.b & 15);
}

bool filled(ivec2 pixel) {
    if (!inBounds(pixel)) {
        return false;
    }
    vec4 mask = texelFetch(InSampler, pixel, 0);
    int alpha = int(round(mask.a * 255.0));
    return alpha > 127 && alpha != 253;
}

vec4 encodeCoordinate(ivec2 pixel) {
    int x = pixel.x + 1;
    int y = pixel.y + 1;
    return vec4(
        float(x & 255) / 255.0,
        float((x >> 8) & 255) / 255.0,
        float(y & 255) / 255.0,
        float((y >> 8) & 255) / 255.0
    );
}

void main() {
    ivec2 pixel = clamp(ivec2(texCoord * InSize), ivec2(0), ivec2(InSize) - ivec2(1));
    if (!filled(pixel)) {
        fragColor = vec4(0.0);
        return;
    }

    bool boundary = false;
    for (int y = -1; y <= 1 && !boundary; ++y) {
        for (int x = -1; x <= 1; ++x) {
            ivec2 neighbor = pixel + ivec2(x, y);
            if ((x != 0 || y != 0) && inBounds(neighbor) && !filled(neighbor)) {
                boundary = true;
                break;
            }
        }
    }

    fragColor = boundary ? encodeCoordinate(pixel) : vec4(0.0);
}
