package moth.butterflyapi.client.mixin;

//? if >=26.3 {
/*
import com.mojang.blaze3d.vertex.PoseStack;
import moth.butterflyapi.client.outline.OutlineRenderBridge;
import moth.butterflyapi.client.outline.internal.ClientOutlineManager;
import moth.butterflyapi.outline.EntityOutlinePart;
import moth.butterflyapi.outline.OutlineStyle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class FirstPersonHandsAndItemsOutlineMixin {
    @Redirect(
            method = "submitArmWithItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V"
            ),
            require = 1
    )
    private void butterflyApi$submitFirstPersonItemOutline(
            ItemStackRenderState state,
            PoseStack renderMatrices,
            SubmitNodeCollector nodeCollector,
            int renderLight,
            int overlay,
            int originalColor,
            PlayerRenderState playerState,
            FirstPersonHandsAndItemsRenderState handState,
            float partialTick,
            float pitch,
            InteractionHand hand,
            float swing,
            ItemStack stack,
            float equippedProgress,
            PoseStack matrices,
            SubmitNodeCollector collector,
            int light
    ) {
        int outlineColor = butterflyApi$outlineColor(originalColor, hand, stack);
        if (outlineColor != originalColor) {
            state.submit(renderMatrices, nodeCollector, renderLight, overlay, originalColor);
        }
        state.submit(renderMatrices, nodeCollector, renderLight, overlay, outlineColor);
    }

    private static int butterflyApi$outlineColor(int originalColor, InteractionHand hand, ItemStack stack) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return originalColor;
        }
        EntityOutlinePart part = hand == InteractionHand.MAIN_HAND
                ? EntityOutlinePart.MAIN_HAND
                : EntityOutlinePart.OFF_HAND;
        OutlineStyle style = ClientOutlineManager.resolveHeldStyle(player, part, stack);
        return style == null
                ? originalColor
                : OutlineRenderBridge.encodedColor(
                        player,
                        style,
                        Minecraft.getInstance().gameRenderer.mainCamera().position()
                );
    }
}
*///?}
