package moth.butterflyapi.client.outline.internal;

//? if >=1.21.11 {
import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.resource.CrossFrameResourcePool;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.Identifier;

public final class FirstPersonOutlinePostChain {
    private static final Identifier OUTLINE_EFFECT = Identifier.withDefaultNamespace("entity_outline");

    private FirstPersonOutlinePostChain() {
    }

    static void apply(Minecraft minecraft, CrossFrameResourcePool pool, RenderTarget mask) {
        PostChain postChain = minecraft.getShaderManager().getPostChain(OUTLINE_EFFECT, LevelTargetBundle.OUTLINE_TARGETS);
        if (postChain == null) {
            return;
        }
//? if >=26.2 {
/*
        RenderTarget main = minecraft.gameRenderer.mainRenderTarget();
*///?} else {
        RenderTarget main = minecraft.getMainRenderTarget();
//?}
        FrameGraphBuilder frameGraph = new FrameGraphBuilder();
        LevelTargetBundle targets = new LevelTargetBundle();
        targets.main = frameGraph.importExternal("main", main);
        targets.entityOutline = frameGraph.importExternal("entity_outline", mask);
        postChain.addToFrame(frameGraph, mask.width, mask.height, targets);
        frameGraph.execute(pool);
//? if >=26.2 {
/*
        mask.blitAndBlendToTexture(main.getColorTextureView(), main.getDepthTextureView());
*///?} else {
        mask.blitAndBlendToTexture(main.getColorTextureView());
//?}
    }
}
//?}
