package moth.butterflyapi.client.mixin;

//? if <1.21.11 {
/*
import com.mojang.blaze3d.vertex.PoseStack;
import moth.butterflyapi.client.outline.OutlineRenderBridge;
import moth.butterflyapi.client.outline.internal.ClientOutlineManager;
import moth.butterflyapi.client.outline.internal.LegacyFirstPersonOutlineState;
import moth.butterflyapi.outline.EntityOutlinePart;
import moth.butterflyapi.outline.OutlineStyle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.OutlineBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ItemInHandRenderer.class)
public abstract class LegacyFirstPersonItemOutlineMixin {
    @Redirect(
            method = "renderItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/ItemRenderer;renderStatic(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/level/Level;III)V"
            ),
            require = 1
    )
    private void butterflyApi$submitFirstPersonOutline(
            ItemRenderer renderer,
            LivingEntity entity,
            ItemStack stack,
            ItemDisplayContext displayContext,
            boolean leftHand,
            PoseStack matrices,
            MultiBufferSource buffers,
            Level level,
            int light,
            int overlay,
            int seed
    ) {
        HumanoidArm arm = displayContext == ItemDisplayContext.FIRST_PERSON_LEFT_HAND
                ? HumanoidArm.LEFT
                : HumanoidArm.RIGHT;
        OutlineStyle style = displayContext.firstPerson()
                ? ClientOutlineManager.resolveHeldStyle(entity, EntityOutlinePart.hand(arm, entity.getMainArm()), stack)
                : null;
        if (style == null || !LegacyFirstPersonOutlineState.prepare()) {
            renderer.renderStatic(entity, stack, displayContext, leftHand, matrices, buffers, level, light, overlay, seed);
            return;
        }
        OutlineBufferSource outlineBuffers = Minecraft.getInstance().renderBuffers().outlineBufferSource();
        int color = OutlineRenderBridge.encodedLegacyEntityColor(
                entity,
                style,
                Minecraft.getInstance().gameRenderer.getMainCamera().getPosition()
        );
        outlineBuffers.setColor(
                (color >> 16) & 0xFF,
                (color >> 8) & 0xFF,
                color & 0xFF,
                (color >>> 24) & 0xFF
        );
        renderer.renderStatic(entity, stack, displayContext, leftHand, matrices, outlineBuffers, level, light, overlay, seed);
    }
}
*///?}
