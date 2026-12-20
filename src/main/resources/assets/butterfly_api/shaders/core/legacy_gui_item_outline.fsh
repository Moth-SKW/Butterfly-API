#version 150

uniform sampler2D Sampler0;
uniform vec3 Radii;
in vec2 texCoord0;
in vec4 vertexColor;
out vec4 fragColor;

float alphaAt(ivec2 p, int size) {
    if (any(lessThan(p, ivec2(0))) || any(greaterThanEqual(p, ivec2(size)))) return 0.0;
    return texelFetch(Sampler0, p, 0).a;
}

void main() {
    int size = textureSize(Sampler0, 0).x;
    ivec2 pixel = ivec2(floor(texCoord0 * float(size)));
    float alpha = alphaAt(pixel, size);
    bool inside = alpha >= 0.1;
    int radius = int(inside ? Radii.x : Radii.y);
    if (radius == 0) discard;

    int limit = radius + int(Radii.z);
    bool border = false;
    for (int y = -limit; y <= limit; ++y) {
        for (int x = -limit; x <= limit; ++x) {
            int d = x * x + y * y;
            if (d == 0 || d > limit * limit) continue;
            float neighbor = alphaAt(pixel + ivec2(x, y) * (size / 16), size);
            if ((neighbor >= 0.1) == inside) continue;
            if (d <= radius * radius) {
                fragColor = vec4(vertexColor.rgb, inside ? alpha : neighbor);
                return;
            }
            border = true;
        }
    }
    if (!border) discard;
    fragColor = vec4(0.0, 0.0, 0.0, 1.0);
}
