package moth.butterflyapi.client.mixin;

//? if >=26.3 {
/*
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.resource.CrossFrameResourcePool;
import moth.butterflyapi.client.outline.internal.FirstPersonModernOutlinePostChain;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class FirstPersonHeldItemOutlineRenderPassMixin {
    @Shadow @Final private Minecraft minecraft;
    @Shadow @Final private CrossFrameResourcePool resourcePool;

    @Inject(
            method = "renderItemInHand",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame;close()V",
                    ordinal = 0
            ),
            require = 1
    )
    private void butterflyApi$compositeHeldOutline(CallbackInfo ci, @Local FeatureRenderDispatcher.PreparedFrame frame) {
        FirstPersonModernOutlinePostChain.render(minecraft, resourcePool, frame);
    }
}
*///?}
