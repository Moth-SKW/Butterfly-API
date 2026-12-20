package moth.butterflyapi.client.mixin;

//? if >=1.21.11 && <26.3 {
import com.mojang.blaze3d.vertex.PoseStack;
import moth.butterflyapi.client.outline.OutlineRenderBridge;
import moth.butterflyapi.client.outline.internal.ClientOutlineManager;
//? if <26.2 {
import moth.butterflyapi.client.outline.internal.FirstPersonHeldOutlineState;
//?}
import moth.butterflyapi.outline.EntityOutlinePart;
import moth.butterflyapi.outline.OutlineStyle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ItemInHandRenderer.class)
public abstract class FirstPersonItemOutlineMixin {
    @Redirect(
            method = "renderItem",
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
            LivingEntity entity,
            ItemStack stack,
            ItemDisplayContext displayContext,
            PoseStack matrices,
            SubmitNodeCollector collector,
            int light
    ) {
        int outlineColor = butterflyApi$outlineColor(originalColor, entity, stack, displayContext);
//? if >=26.2 {
/*
        if (outlineColor != originalColor) {
            state.submit(renderMatrices, nodeCollector, renderLight, overlay, originalColor);
        }
        state.submit(renderMatrices, nodeCollector, renderLight, overlay, outlineColor);
*///?} else {
        state.submit(renderMatrices, nodeCollector, renderLight, overlay, outlineColor);
//?}
    }

    private static int butterflyApi$outlineColor(
            int originalColor,
            LivingEntity entity,
            ItemStack stack,
            ItemDisplayContext displayContext
    ) {
        if (!displayContext.firstPerson()) {
            return originalColor;
        }
        EntityOutlinePart part = displayContext.leftHand() == (entity.getMainArm() == HumanoidArm.LEFT)
                ? EntityOutlinePart.MAIN_HAND
                : EntityOutlinePart.OFF_HAND;
        OutlineStyle style = ClientOutlineManager.resolveHeldStyle(entity, part, stack);
        if (style == null) {
            return originalColor;
        }
//? if <26.2 {
        if (!FirstPersonHeldOutlineState.prepare()) {
            return originalColor;
        }
//?}
        return OutlineRenderBridge.encodedColor(entity, style, butterflyApi$camera());
    }

    private static Vec3 butterflyApi$camera() {
        return Minecraft.getInstance().gameRenderer
//? if >=26.2 {
/*
                .mainCamera()
*///?} else {
                .getMainCamera()
//?}
                .position();
    }
}
//?}
