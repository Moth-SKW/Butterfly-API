package moth.butterflyapi.client.outline.internal;

//? if >=26.2 {
/*
import com.mojang.blaze3d.resource.CrossFrameResourcePool;
import com.mojang.blaze3d.resource.RenderTargetDescriptor;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import org.joml.Vector4f;
//? if >=26.3 {
import com.mojang.renderpearl.api.GpuFormat;
import java.util.Optional;
import java.util.OptionalDouble;
//?} else {
import com.mojang.blaze3d.GpuFormat;
//?}

public final class FirstPersonModernOutlinePostChain {
    private FirstPersonModernOutlinePostChain() {
    }

    public static void render(Minecraft minecraft, CrossFrameResourcePool pool, FeatureRenderDispatcher.PreparedFrame frame) {
        if (!frame.hasAnyOutline()) {
            return;
        }
        var main = minecraft.gameRenderer.mainRenderTarget();
        var transparent = new Vector4f(0.0F);
//? if >=26.3 {
        var color = new RenderTargetDescriptor.TextureProperties(transparent, GpuFormat.RGBA8_UNORM);
        var descriptor = new RenderTargetDescriptor(main.width, main.height, color, null);
//?} else {
        var descriptor = new RenderTargetDescriptor(main.width, main.height, true, transparent, GpuFormat.RGBA8_UNORM);
//?}
        var mask = pool.acquire(descriptor);
        try {
//? if >=26.3 {
            try (var pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
                    () -> "Butterfly API held item outline", mask.getColorTextureView(),
                    Optional.empty(), null, OptionalDouble.empty())) {
                RenderSystem.bindDefaultUniforms(pass);
                frame.executeOutline(pass);
            }
//?} else {
            var previousColor = RenderSystem.outputColorTextureOverride;
            var previousDepth = RenderSystem.outputDepthTextureOverride;
            RenderSystem.outputColorTextureOverride = mask.getColorTextureView();
            RenderSystem.outputDepthTextureOverride = mask.getDepthTextureView();
            try {
                frame.executeOutline();
            } finally {
                RenderSystem.outputColorTextureOverride = previousColor;
                RenderSystem.outputDepthTextureOverride = previousDepth;
            }
//?}
            FirstPersonOutlinePostChain.apply(minecraft, pool, mask);
        } finally {
            pool.release(descriptor, mask);
        }
    }
}
*///?}
