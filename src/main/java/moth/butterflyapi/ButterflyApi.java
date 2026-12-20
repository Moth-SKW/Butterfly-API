package moth.butterflyapi;

import moth.butterflyapi.internal.ButterflyMetadata;
import moth.butterflyapi.mod.ModContext;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ButterflyApi {
    public static final String MOD_ID = ButterflyMetadata.ID;
    public static final String MOD_NAME = ButterflyMetadata.NAME;
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_NAME);

    private ButterflyApi() {
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public static ModContext mod(String modId) {
        return ModContext.of(modId);
    }

    public static ModContext mod(String modId, String modName) {
        return ModContext.of(modId, modName);
    }
}
