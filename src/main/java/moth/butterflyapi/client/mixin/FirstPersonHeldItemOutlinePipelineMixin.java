package moth.butterflyapi.client.mixin;

//? if >=26.2 && <26.3 {
/*
import com.mojang.blaze3d.resource.CrossFrameResourcePool;
import moth.butterflyapi.client.outline.internal.FirstPersonModernOutlinePostChain;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(GameRenderer.class)
public abstract class FirstPersonHeldItemOutlinePipelineMixin {
    @Shadow @Final private Minecraft minecraft;
    @Shadow @Final private CrossFrameResourcePool resourcePool;

    @Redirect(
            method = "renderItemInHand",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher;renderAllFeatures(Lnet/minecraft/client/renderer/SubmitNodeStorage;)V"
            ),
            require = 1
    )
    private void butterflyApi$renderHeldItemOutline(
            FeatureRenderDispatcher dispatcher,
            SubmitNodeStorage collector
    ) {
        try (FeatureRenderDispatcher.PreparedFrame frame = dispatcher.prepareFrame(collector)) {
            frame.executeSolid();
            frame.executeTranslucent();
            frame.executeTranslucentAfterTerrain();
            frame.executeAlwaysOnTop();
            FirstPersonModernOutlinePostChain.render(minecraft, resourcePool, frame);
        }
    }
}
*///?}
