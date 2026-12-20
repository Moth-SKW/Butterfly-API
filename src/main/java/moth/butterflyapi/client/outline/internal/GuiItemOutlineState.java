package moth.butterflyapi.client.outline.internal;

import org.jetbrains.annotations.Nullable;

public interface GuiItemOutlineState {
    void butterflyApi$setGuiItemOutlinePass(@Nullable GuiItemOutlinePass pass);

    @Nullable
    GuiItemOutlinePass butterflyApi$getGuiItemOutlinePass();
}
