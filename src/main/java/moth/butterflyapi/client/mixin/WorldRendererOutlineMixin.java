package moth.butterflyapi.client.mixin;

//? if >=1.21.11 {
import moth.butterflyapi.client.outline.internal.ClientOutlineManager;
//? if <26.2 {
import com.mojang.blaze3d.pipeline.RenderTarget;
import moth.butterflyapi.client.outline.internal.FirstPersonHeldOutlineState;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//?}
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.state.LevelRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class WorldRendererOutlineMixin {
//? if <26.2 {
    @Inject(method = "entityOutlineTarget", at = @At("HEAD"), cancellable = true, require = 1)
    private void butterflyApi$routeHandMask(CallbackInfoReturnable<RenderTarget> cir) {
        RenderTarget mask = FirstPersonHeldOutlineState.target();
        if (mask != null) {
            cir.setReturnValue(mask);
        }
    }
//?}

    @Shadow
    private LevelRenderState levelRenderState;

//? if >=26.2 {
/*
    @Inject(method = "render", at = @At("HEAD"), require = 1)
*///?} else {
    @Inject(
            method = "renderLevel",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/LevelRenderer;addMainPass(Lcom/mojang/blaze3d/framegraph/FrameGraphBuilder;Lnet/minecraft/client/renderer/culling/Frustum;Lorg/joml/Matrix4f;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;ZLnet/minecraft/client/renderer/state/LevelRenderState;Lnet/minecraft/client/DeltaTracker;Lnet/minecraft/util/profiling/ProfilerFiller;)V",
                    shift = At.Shift.BEFORE
            ),
            require = 1
    )
//?}
    private void butterflyApi$includeBlockEntityOutlines(CallbackInfo ci) {
        Minecraft client = Minecraft.getInstance();
        ClientLevel world = client.level;
        if (world == null) {
            return;
        }
        if (levelRenderState.
//? if >=26.2 {
/*
                shouldShowEntityOutlines
*///?} else {
                haveGlowingEntities
//?}
                || ClientOutlineManager.hasAnyCustomOutlines()
//? if <26.2 {
                || levelRenderState.entityRenderStates.stream().anyMatch(ClientOutlineManager::hasRenderOutline)
//?}
        ) {
            levelRenderState.
//? if >=26.2 {
/*
                    shouldShowEntityOutlines
*///?} else {
                    haveGlowingEntities
//?}
                    = true;
            return;
        }

        for (BlockEntityRenderState renderState : levelRenderState.blockEntityRenderStates) {
            if (renderState.blockPos != null
                    && ClientOutlineManager.hasOutlineOnlyBlockEntityOutline(renderState.blockPos)) {
                levelRenderState.
//? if >=26.2 {
/*
                        shouldShowEntityOutlines
*///?} else {
                        haveGlowingEntities
//?}
                        = true;
                return;
            }
        }
    }
}
//?}
