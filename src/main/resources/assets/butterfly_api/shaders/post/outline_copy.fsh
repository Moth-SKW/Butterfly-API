#version 330
${shader_preamble}

uniform sampler2D InSampler;

${shader_post_input} vec2 texCoord;
${shader_output} vec4 fragColor;

void main() {
    fragColor = texture(InSampler, texCoord);
}
