package moth.butterflyapi.client.outline.internal;

//? if >=1.21.11 && <26.2 {
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.resource.CrossFrameResourcePool;
import com.mojang.blaze3d.resource.RenderTargetDescriptor;
import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.Nullable;

public final class FirstPersonHeldOutlineState implements AutoCloseable {
    private static FirstPersonHeldOutlineState active;

    private final CrossFrameResourcePool pool;
    private final FirstPersonHeldOutlineState previous;
    private RenderTargetDescriptor descriptor;
    private RenderTarget mask;

    public FirstPersonHeldOutlineState(CrossFrameResourcePool pool) {
        this.pool = pool;
        previous = active;
        active = this;
    }

    public static boolean prepare() {
        if (active == null) {
            return false;
        }
        if (active.mask == null) {
            RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
            active.descriptor = new RenderTargetDescriptor(main.width, main.height, true, 0);
            active.mask = active.pool.acquire(active.descriptor);
        }
        return true;
    }

    @Nullable
    public static RenderTarget target() {
        return active == null ? null : active.mask;
    }

    public void composite(Minecraft minecraft) {
        if (mask != null) {
            minecraft.renderBuffers().outlineBufferSource().endOutlineBatch();
            FirstPersonOutlinePostChain.apply(minecraft, pool, mask);
        }
    }

    @Override
    public void close() {
        active = previous;
        if (mask != null) {
            pool.release(descriptor, mask);
        }
    }
}
//?}
