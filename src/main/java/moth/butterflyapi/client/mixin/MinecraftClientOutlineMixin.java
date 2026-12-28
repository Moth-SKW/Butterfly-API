package moth.butterflyapi.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class MinecraftClientOutlineMixin {
    @Inject(
            method = "shouldEntityAppearGlowing",
            at = @At("RETURN"),
            cancellable = true,
            require = 1
    )
    private void butterflyApi$hideFirstPersonCamera(
            Entity entity,
            CallbackInfoReturnable<Boolean> cir
    ) {
        Minecraft client = Minecraft.getInstance();
        if (entity == client.getCameraEntity() && client.options.getCameraType().isFirstPerson()) {
            cir.setReturnValue(false);
        }
    }
}
