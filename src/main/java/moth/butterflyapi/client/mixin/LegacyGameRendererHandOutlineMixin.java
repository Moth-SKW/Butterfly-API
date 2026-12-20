package moth.butterflyapi.client.mixin;

//? if <1.21.11 {
/*
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.player.LocalPlayer;
import moth.butterflyapi.client.outline.internal.LegacyFirstPersonOutlineState;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class LegacyGameRendererHandOutlineMixin {
    @Shadow @Final private Minecraft minecraft;

    @Inject(method = "renderItemInHand", at = @At("HEAD"), require = 1)
    private void butterflyApi$resetHandOutline(
            Camera camera,
            float partialTick,
            Matrix4f projection,
            CallbackInfo ci
    ) {
        LegacyFirstPersonOutlineState.reset();
    }

    @Redirect(
            method = "renderItemInHand",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderHandsWithItems(FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;Lnet/minecraft/client/player/LocalPlayer;I)V"
            ),
            require = 1
    )
    private void butterflyApi$renderHandOutline(
            ItemInHandRenderer renderer,
            float partialTick,
            com.mojang.blaze3d.vertex.PoseStack matrices,
            MultiBufferSource.BufferSource buffers,
            LocalPlayer player,
            int light,
            Camera camera,
            float tickDelta,
            Matrix4f projection
    ) {
        renderer.renderHandsWithItems(partialTick, matrices, buffers, player, light);
        if (!LegacyFirstPersonOutlineState.consume()) {
            return;
        }
        buffers.endBatch();
        minecraft.renderBuffers().outlineBufferSource().endOutlineBatch();
        PostChain effect = ((LegacyLevelRendererOutlineAccessor) minecraft.levelRenderer)
                .butterflyApi$entityEffect();
        if (effect != null) {
            effect.process(partialTick);
            minecraft.getMainRenderTarget().bindWrite(false);
        }
    }
}
*///?}
