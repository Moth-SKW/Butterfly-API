package moth.butterflyapi.client.mixin;

//? if <1.21.11 {
/*
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import moth.butterflyapi.client.item.LegacyItemModels;
import moth.butterflyapi.client.outline.internal.ClientItemOutlineManager;
import moth.butterflyapi.client.outline.internal.LegacyGuiItemOutlineRenderer;
import moth.butterflyapi.outline.ItemOutlineTarget;
import moth.butterflyapi.outline.OutlineStyle;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiGraphics.class)
public abstract class LegacyGuiItemRendererOutlineMixin {
    private static final String DRAW_ITEM = "renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;IIII)V";

    @ModifyExpressionValue(
            method = DRAW_ITEM,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/ItemRenderer;getModel(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;I)Lnet/minecraft/client/resources/model/BakedModel;"),
            require = 1
    )
    private BakedModel butterflyApi$guiModel(BakedModel model, @Local(argsOnly = true) ItemStack stack) {
        return LegacyItemModels.select(stack, ItemDisplayContext.GUI, model);
    }

    @Inject(
            method = DRAW_ITEM,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;flush()V", shift = At.Shift.AFTER),
            require = 1
    )
    private void butterflyApi$drawOutline(CallbackInfo ci, @Local(argsOnly = true) ItemStack stack, @Local BakedModel model) {
        OutlineStyle style = ClientItemOutlineManager.resolve(stack, ItemOutlineTarget.GUI);
        if (style != null) {
            LegacyGuiItemOutlineRenderer.draw((GuiGraphics) (Object) this, stack, model, style);
        }
    }
}
*///?}
