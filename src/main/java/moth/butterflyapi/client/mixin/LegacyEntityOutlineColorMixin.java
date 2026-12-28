package moth.butterflyapi.client.mixin;

//? if <1.21.11 {
/*
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import moth.butterflyapi.client.outline.LegacyOutlineParts;
import moth.butterflyapi.client.outline.internal.ClientOutlineManager;
import moth.butterflyapi.outline.EntityOutlinePart;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.OutlineBufferSource;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LegacyEntityOutlineColorMixin {
    @ModifyExpressionValue(method = "renderLevel", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/Minecraft;shouldEntityAppearGlowing(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean butterflyApi$includeCustomOutlines(boolean vanilla, @Local Entity entity) {
        return vanilla || ClientOutlineManager.resolveOutline(entity) != null;
    }

    @Inject(method = "renderLevel", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/OutlineBufferSource;setColor(IIII)V", shift = At.Shift.AFTER))
    private void butterflyApi$useCustomOutlineColor(CallbackInfo ci, @Local Entity entity,
                                                    @Local OutlineBufferSource provider) {
        LegacyOutlineParts.configure(provider, entity, EntityOutlinePart.BODY);
    }
}
*///?}
