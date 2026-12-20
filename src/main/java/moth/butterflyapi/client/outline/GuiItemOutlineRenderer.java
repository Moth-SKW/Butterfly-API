package moth.butterflyapi.client.outline;

import moth.butterflyapi.client.outline.internal.ClientItemOutlineManager;
import moth.butterflyapi.client.outline.internal.GuiItemOutlinePass;
import moth.butterflyapi.client.outline.internal.GuiItemOutlinePipelines;
import moth.butterflyapi.outline.ItemOutlineTarget;
import moth.butterflyapi.outline.OutlineStyle;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

@Environment(EnvType.CLIENT)
public final class GuiItemOutlineRenderer {
    public static final int MAX_SUPPORTED_THICKNESS = 8;

    private static final ThreadLocal<GuiItemOutlinePass> ACTIVE_PASS = new ThreadLocal<>();

    private GuiItemOutlineRenderer() {
    }

    public static void initialize() {
//? if >=1.21.11 {
        GuiItemOutlinePipelines.initialize();
//?} else {
/*
        moth.butterflyapi.client.outline.internal.LegacyGuiItemOutlineRenderer.initialize();
*///?}
    }

    @FunctionalInterface
    public interface ItemDraw {
        void render(int x, int y);
    }

    private static ItemDraw defaultDraw(GuiGraphics context, ItemStack stack) {
//? if >=26.1 {
/*
        return (x, y) -> context.item(stack, x, y);
*///?} else {
        return (x, y) -> context.renderItem(stack, x, y);
//?}
    }

    public static void renderBefore(GuiGraphics context, ItemStack stack, int x, int y) {
        if (isRenderingPass()) {
            return;
        }
        OutlineStyle style = ClientItemOutlineManager.resolve(stack, ItemOutlineTarget.GUI);
        if (style != null) {
            renderBefore(style, x, y, defaultDraw(context, stack));
        }
    }

    public static void renderBefore(OutlineStyle style, int x, int y, ItemDraw draw) {
        int exteriorThickness = exteriorThickness(style);
        if (exteriorThickness == 0) {
            return;
        }
        if (style.blackBorder()) {
            renderExterior(draw, x, y, exteriorThickness + 1, 0xFF000000);
        }
        renderExterior(draw, x, y, exteriorThickness, opaque(style.rgb()));
    }

    public static void renderAfter(GuiGraphics context, ItemStack stack, int x, int y) {
        if (isRenderingPass()) {
            return;
        }
        OutlineStyle style = ClientItemOutlineManager.resolve(stack, ItemOutlineTarget.GUI);
        if (style != null) {
            renderAfter(style, x, y, defaultDraw(context, stack));
        }
    }

    public static void renderAfter(OutlineStyle style, int x, int y, ItemDraw draw) {
        int interiorThickness = interiorThickness(style);
        if (interiorThickness == 0) {
            return;
        }
        if (style.blackBorder()) {
            renderInterior(draw, x, y, interiorThickness + 1, 0xFF000000);
        }
        renderInterior(draw, x, y, interiorThickness, opaque(style.rgb()));
    }

    @Nullable
    public static GuiItemOutlinePass activePass() {
        return ACTIVE_PASS.get();
    }

    public static boolean isRenderingPass() {
        return activePass() != null;
    }

    private static void renderExterior(
            ItemDraw draw,
            int x,
            int y,
            int thickness,
            int color
    ) {
        int radiusSquared = thickness * thickness;
        for (int offsetX = -thickness; offsetX <= thickness; offsetX++) {
            for (int offsetY = -thickness; offsetY <= thickness; offsetY++) {
                if ((offsetX == 0 && offsetY == 0)
                        || offsetX * offsetX + offsetY * offsetY > radiusSquared) {
                    continue;
                }
                renderPass(draw, x + offsetX, y + offsetY, GuiItemOutlinePass.silhouette(color));
            }
        }
    }

    private static void renderInterior(
            ItemDraw draw,
            int x,
            int y,
            int thickness,
            int color
    ) {
        renderPass(draw, x, y, GuiItemOutlinePass.innerEdge(color, thickness));
    }

    private static void renderPass(
            ItemDraw draw,
            int x,
            int y,
            GuiItemOutlinePass pass
    ) {
        GuiItemOutlinePass previous = ACTIVE_PASS.get();
        ACTIVE_PASS.set(pass);
        try {
            draw.render(x, y);
        } finally {
            if (previous == null) {
                ACTIVE_PASS.remove();
            } else {
                ACTIVE_PASS.set(previous);
            }
        }
    }

    public static int exteriorThickness(OutlineStyle style) {
        return switch (style.placement()) {
            case OUTSIDE -> style.thickness();
            case INSIDE -> 0;
            case CENTERED -> (style.thickness() + 1) / 2;
        };
    }

    public static int interiorThickness(OutlineStyle style) {
        return switch (style.placement()) {
            case OUTSIDE -> 0;
            case INSIDE -> style.thickness();
            case CENTERED -> style.thickness() / 2;
        };
    }

    private static int opaque(int rgb) {
        return 0xFF000000 | rgb;
    }
}
