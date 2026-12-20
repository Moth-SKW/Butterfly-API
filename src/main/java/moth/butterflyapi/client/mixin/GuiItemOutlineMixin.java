package moth.butterflyapi.client.mixin;

//? if >=1.21.11 {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import moth.butterflyapi.client.outline.GuiItemOutlineRenderer;
import moth.butterflyapi.client.outline.internal.ClientItemOutlineManager;
import moth.butterflyapi.outline.ItemOutlineTarget;
import moth.butterflyapi.outline.OutlineStyle;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(GuiGraphics.class)
public abstract class GuiItemOutlineMixin {
//? if >=26.1 {
/*
    @WrapMethod(method = "item(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;III)V")
*///?} else {
    @WrapMethod(method = "renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;III)V")
//?}
    private void butterflyApi$drawOutlinedItem(
            LivingEntity owner, Level level, ItemStack stack, int x, int y, int seed, Operation<Void> original
    ) {
        OutlineStyle style = ClientItemOutlineManager.resolve(stack, ItemOutlineTarget.GUI);
        if (style == null || GuiItemOutlineRenderer.isRenderingPass()) {
            original.call(owner, level, stack, x, y, seed);
            return;
        }
        GuiItemOutlineRenderer.ItemDraw draw = (left, top) -> original.call(owner, level, stack, left, top, seed);
        GuiItemOutlineRenderer.renderBefore(style, x, y, draw);
        draw.render(x, y);
        GuiItemOutlineRenderer.renderAfter(style, x, y, draw);
    }
}
//?}
