package moth.butterflyapi.mod;

import moth.butterflyapi.block.Blocks;
import moth.butterflyapi.item.Items;
import moth.butterflyapi.registry.Registrar;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ModContext extends RegistrationContext {
    private final Registrar registrar;
    private final Blocks blocks;
    private final Items items;

    private ModContext(String modId, String modName, Logger logger) {
        super(modId, modName, logger);
        this.registrar = new Registrar(this);
        this.blocks = new Blocks(this);
        this.items = new Items(this);
    }

    public static ModContext of(String modId) {
        return new ModContext(modId, modId, LoggerFactory.getLogger(modId));
    }

    public static ModContext of(String modId, String modName) {
        return new ModContext(modId, modName, LoggerFactory.getLogger(modName));
    }

    public Registrar registrar() {
        return registrar;
    }

    @Override
    public Items items() {
        return items;
    }

    public Blocks blocks() {
        return blocks;
    }
}
