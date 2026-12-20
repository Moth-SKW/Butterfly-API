package moth.butterflyapi.client.mixin;

//? if <1.21.11 {
/*
import moth.butterflyapi.client.item.LegacyItemModels;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.ItemModelGenerator;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Function;

@Mixin(ItemModelGenerator.class)
public abstract class LegacyGeneratedItemMixin {
    @Inject(method = "generateBlockModel", at = @At("RETURN"))
    private void butterflyApi$alignHeldFaces(Function<Material, TextureAtlasSprite> sprites, BlockModel source,
                                             CallbackInfoReturnable<BlockModel> result) {
        if (FabricLoader.getInstance().isModLoaded("modelfix") || !LegacyItemModels.isHeldModel(source.name)) return;

        for (var element : result.getReturnValue().getElements()) {
            for (var entry : element.faces.entrySet()) {
                if (entry.getKey().getAxis() != Direction.Axis.Z) continue;
                var face = entry.getValue();
                float shrink = sprites.apply(source.getMaterial(face.texture())).uvShrinkRatio();
                LegacyItemModels.alignCap(face.uv().uvs, shrink);
            }
        }
    }
}
*///?}
