package moth.butterflyapi.client.mixin;

//? if >=1.21.11 && <26.2 {
import com.mojang.blaze3d.resource.CrossFrameResourcePool;
import com.mojang.blaze3d.vertex.PoseStack;
import moth.butterflyapi.client.outline.internal.FirstPersonHeldOutlineState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(GameRenderer.class)
public abstract class FirstPersonHeldItemOutlineMixin {
    @Shadow @Final private Minecraft minecraft;
    @Shadow @Final private CrossFrameResourcePool resourcePool;

    @Redirect(
            method = "renderItemInHand",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderHandsWithItems(FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/player/LocalPlayer;I)V"
            ),
            require = 1
    )
    private void butterflyApi$renderHeldItemOutline(
            ItemInHandRenderer renderer,
            float partialTick,
            PoseStack matrices,
            SubmitNodeCollector collector,
            LocalPlayer player,
            int light
    ) {
        try (var pass = new FirstPersonHeldOutlineState(resourcePool)) {
            renderer.renderHandsWithItems(partialTick, matrices, collector, player, light);
            pass.composite(minecraft);
        }
    }
}
//?}
