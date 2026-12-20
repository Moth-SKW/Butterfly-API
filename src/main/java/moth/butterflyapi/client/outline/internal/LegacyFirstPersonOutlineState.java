package moth.butterflyapi.client.outline.internal;

//? if <1.21.11 {
/*
import moth.butterflyapi.client.mixin.LegacyLevelRendererOutlineAccessor;
import net.minecraft.client.Minecraft;

public final class LegacyFirstPersonOutlineState {
    private static boolean rendered;

    private LegacyFirstPersonOutlineState() {
    }

    public static void reset() {
        rendered = false;
    }

    public static boolean prepare() {
        if (rendered) {
            return true;
        }
        Minecraft client = Minecraft.getInstance();
        var renderer = (LegacyLevelRendererOutlineAccessor) client.levelRenderer;
        var target = renderer.butterflyApi$entityTarget();
        if (target == null || renderer.butterflyApi$entityEffect() == null) {
            return false;
        }
        client.levelRenderer.doEntityOutline();
        target.clear(Minecraft.ON_OSX);
        client.getMainRenderTarget().bindWrite(false);
        rendered = true;
        return true;
    }

    public static boolean consume() {
        boolean current = rendered;
        rendered = false;
        return current;
    }
}
*///?}
