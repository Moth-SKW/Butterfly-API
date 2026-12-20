package moth.butterflyapi.client.mixin;

//? if <1.21.11 {
/*
import com.llamalad7.mixinextras.sugar.Local;
import moth.butterflyapi.client.item.LegacyItemModels;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ItemRenderer.class)
public abstract class LegacyItemDisplayContextMixin {
    @ModifyVariable(method = "render", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 1)
    private BakedModel butterflyApi$selectDisplayModel(
            BakedModel model,
            @Local(argsOnly = true) ItemStack stack,
            @Local(argsOnly = true) ItemDisplayContext context
    ) {
        return LegacyItemModels.select(stack, context, model);
    }
}
*///?}
