package moth.butterflyapi.client.mixin;

import moth.butterflyapi.client.item.ItemProgressBarRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
//? if <1.21.11 {
/*
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.gui.Font;
*///?} else {
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//?}

@Mixin(GuiGraphics.class)
public abstract class ItemBarMixin {
//? if <1.21.11 {
/*
    @ModifyExpressionValue(
            method = "renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;isBarVisible()Z")
    )
    private boolean butterflyApi$renderCustomBar(boolean vanillaVisible, Font font, ItemStack stack, int x, int y, String text) {
        return !ItemProgressBarRenderer.render((GuiGraphics) (Object) this, stack, x, y) && vanillaVisible;
    }
*///?} else {
//? if >=26.1 {
/*
    @Inject(method = "itemBar", at = @At("HEAD"), cancellable = true)
*///?} else {
    @Inject(method = "renderItemBar", at = @At("HEAD"), cancellable = true)
//?}
    private void butterflyApi$renderCustomBar(ItemStack stack, int x, int y, CallbackInfo ci) {
        if (ItemProgressBarRenderer.render((GuiGraphics) (Object) this, stack, x, y)) {
            ci.cancel();
        }
    }
//?}
}
