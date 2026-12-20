package moth.butterflyapi.client.outline.internal;

//? if <1.21.11 {
/*
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import moth.butterflyapi.ButterflyApi;
import moth.butterflyapi.client.outline.GuiItemOutlineRenderer;
import moth.butterflyapi.outline.OutlineStyle;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.rendering.v1.CoreShaderRegistrationCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

public final class LegacyGuiItemOutlineRenderer {
    private static ShaderInstance shader;
    private static TextureTarget mask;

    private LegacyGuiItemOutlineRenderer() {
    }

    public static void initialize() {
        CoreShaderRegistrationCallback.EVENT.register(context -> context.register(
                ButterflyApi.id("legacy_gui_item_outline"), DefaultVertexFormat.POSITION_TEX_COLOR,
                loaded -> shader = loaded));
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            if (mask != null) {
                mask.destroyBuffers();
                mask = null;
            }
        });
    }

    public static void draw(GuiGraphics gui, ItemStack stack, BakedModel model, OutlineStyle style) {
        if (shader == null) {
            return;
        }
        Minecraft client = Minecraft.getInstance();
        int size = 16 * Math.max(1, (int) Math.round(client.getWindow().getGuiScale()));
        int framebuffer = GlStateManager.getBoundFramebuffer();
        int x = GlStateManager.Viewport.x(), y = GlStateManager.Viewport.y();
        int width = GlStateManager.Viewport.width(), height = GlStateManager.Viewport.height();
        boolean scissor = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);
        Matrix4f projection = RenderSystem.getProjectionMatrix();
        VertexSorting sorting = RenderSystem.getVertexSorting();
        try {
            if (scissor) {
                RenderSystem.disableScissor();
            }
            if (mask == null) {
                mask = new TextureTarget(size, size, true, Minecraft.ON_OSX);
                mask.setClearColor(0, 0, 0, 0);
            } else if (mask.width != size) {
                mask.resize(size, size, Minecraft.ON_OSX);
            }
            mask.clear(Minecraft.ON_OSX);
            mask.bindWrite(true);
            RenderSystem.setProjectionMatrix(new Matrix4f(projection)
                    .m00(2.0F / 16).m11(-2.0F / 16).m30(-1).m31(1), VertexSorting.ORTHOGRAPHIC_Z);
            PoseStack slot = new PoseStack();
            slot.translate(8, 8, 150);
            slot.scale(16, -16, 16);
            client.getItemRenderer().render(stack, ItemDisplayContext.GUI, false, slot, gui.bufferSource(),
                    LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, model);
            gui.flush();
        } finally {
            RenderSystem.setProjectionMatrix(projection, sorting);
            GlStateManager._glBindFramebuffer(GL30.GL_FRAMEBUFFER, framebuffer);
            RenderSystem.viewport(x, y, width, height);
            if (scissor) {
                GlStateManager._enableScissorTest();
            }
        }
        drawEdges(gui.pose().last().pose(), style);
    }

    private static void drawEdges(Matrix4f pose, OutlineStyle style) {
        int inside = GuiItemOutlineRenderer.interiorThickness(style);
        int outside = GuiItemOutlineRenderer.exteriorThickness(style);
        float pad = (outside + (style.blackBorder() && outside > 0 ? 1 : 0)) / 16.0F;
        float half = 0.5F + pad;
        int color = 0xFF000000 | style.rgb();
        int texture = RenderSystem.getShaderTexture(0);
        ShaderInstance previous = RenderSystem.getShader();
        boolean blend = GL11.glIsEnabled(GL11.GL_BLEND);
        RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        try {
            RenderSystem.setShader(() -> shader);
            RenderSystem.setShaderTexture(0, mask.getColorTextureId());
            shader.safeGetUniform("Radii").set((float) inside, (float) outside, style.blackBorder() ? 1F : 0F);
            BufferBuilder quad = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
            quad.addVertex(pose, -half, -half, 0).setUv(-pad, -pad).setColor(color);
            quad.addVertex(pose, half, -half, 0).setUv(1 + pad, -pad).setColor(color);
            quad.addVertex(pose, half, half, 0).setUv(1 + pad, 1 + pad).setColor(color);
            quad.addVertex(pose, -half, half, 0).setUv(-pad, 1 + pad).setColor(color);
            BufferUploader.drawWithShader(quad.buildOrThrow());
        } finally {
            RenderSystem.setShaderTexture(0, texture);
            RenderSystem.setShader(() -> previous);
            if (!blend) {
                RenderSystem.disableBlend();
            }
            RenderSystem.enableDepthTest();
        }
    }
}
*///?}
