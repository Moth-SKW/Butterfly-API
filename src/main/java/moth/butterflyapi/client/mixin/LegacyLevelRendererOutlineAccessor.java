package moth.butterflyapi.client.mixin;

//? if <1.21.11 {
/*
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.PostChain;
import com.mojang.blaze3d.pipeline.RenderTarget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LevelRenderer.class)
public interface LegacyLevelRendererOutlineAccessor {
    @Accessor("entityEffect")
    PostChain butterflyApi$entityEffect();

    @Accessor("entityTarget")
    RenderTarget butterflyApi$entityTarget();
}
*///?}
