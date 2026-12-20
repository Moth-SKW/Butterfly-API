#version 330
${shader_preamble}

${shader_dynamic_transforms}

uniform sampler2D Sampler0;

${shader_gui_vertex_color_input} vec4 vertexColor;
${shader_gui_texture_input} vec2 texCoord0;

${shader_output} vec4 fragColor;

#ifndef BUTTERFLY_API_GUI_ITEM_OUTLINE_THICKNESS
#define BUTTERFLY_API_GUI_ITEM_OUTLINE_THICKNESS 1
#endif

float alphaAt(ivec2 atlasPixel, ivec2 localPixel, int itemSize) {
    if (localPixel.x < 0 || localPixel.x >= itemSize || localPixel.y < 0 || localPixel.y >= itemSize) {
        return 0.0;
    }
    return texelFetch(Sampler0, atlasPixel + (localPixel - ivec2(
            atlasPixel.x % itemSize,
            atlasPixel.y % itemSize
    )), 0).a;
}

void main() {
    ivec2 atlasSize = textureSize(Sampler0, 0);
    int pixelScale = max(1, int(round(vertexColor.a * 255.0)));
    int itemSize = 16 * pixelScale;
    ivec2 atlasPixel = ivec2(floor(texCoord0 * vec2(atlasSize)));
    ivec2 localPixel = ivec2(atlasPixel.x % itemSize, atlasPixel.y % itemSize);
    float centerAlpha = texelFetch(Sampler0, atlasPixel, 0).a;
    if (centerAlpha < 0.1) {
        discard;
    }

    bool edge = false;
    for (int offsetX = -BUTTERFLY_API_GUI_ITEM_OUTLINE_THICKNESS;
            offsetX <= BUTTERFLY_API_GUI_ITEM_OUTLINE_THICKNESS;
            offsetX++) {
        for (int offsetY = -BUTTERFLY_API_GUI_ITEM_OUTLINE_THICKNESS;
                offsetY <= BUTTERFLY_API_GUI_ITEM_OUTLINE_THICKNESS;
                offsetY++) {
            if (offsetX * offsetX + offsetY * offsetY
                    > BUTTERFLY_API_GUI_ITEM_OUTLINE_THICKNESS * BUTTERFLY_API_GUI_ITEM_OUTLINE_THICKNESS) {
                continue;
            }
            if (alphaAt(
                    atlasPixel,
                    localPixel + ivec2(offsetX, offsetY) * pixelScale,
                    itemSize
            ) < 0.1) {
                edge = true;
            }
        }
    }
    if (!edge) {
        discard;
    }
    fragColor = vec4(vertexColor.rgb * centerAlpha, centerAlpha);
}
