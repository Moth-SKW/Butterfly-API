package moth.butterflyapi.registry;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;

final class RegistryPlatform {
    private RegistryPlatform() {}

    static <T> T register(Registry<? super T> registry, Identifier id, T value) {
        return NeoForgeRegistration.submit(registry, id, value);
    }
}
