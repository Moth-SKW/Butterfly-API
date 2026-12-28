package moth.butterflyapi.registry;

import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.RegisterEvent;

public final class NeoForgeRegistration {
    private static final ThreadLocal<NeoForgeRegistration> ACTIVE = new ThreadLocal<>();

    private final Map<Registry<?>, Map<Identifier, Runnable>> pending = new IdentityHashMap<>();
    private Runnable definitions;

    private NeoForgeRegistration(Runnable definitions) {
        this.definitions = Objects.requireNonNull(definitions, "definitions");
    }

    public static void register(IEventBus modBus, Runnable definitions) {
        Objects.requireNonNull(modBus, "modBus");
        NeoForgeRegistration batch = new NeoForgeRegistration(definitions);
        modBus.addListener(batch::onRegister);
    }

    private void onRegister(RegisterEvent event) {
        Registry<?> registry = event.getRegistry();
        if (definitions != null) {
            ACTIVE.set(this);
            try {
                definitions.run();
            } finally {
                ACTIVE.remove();
                definitions = null;
            }
        }
        Map<Identifier, Runnable> entries = pending.remove(registry);
        if (entries != null) {
            entries.values().forEach(Runnable::run);
        }
    }

    static <T> T submit(Registry<? super T> registry, Identifier id, T value) {
        NeoForgeRegistration batch = ACTIVE.get();
        if (batch == null) {
            throw new IllegalStateException("Register " + id + " inside NeoForgeRegistration.register(modBus, definitions)");
        }
        if (BuiltInRegistries.REGISTRY.stream().noneMatch(candidate -> candidate == registry)) {
            throw new IllegalArgumentException("Not a static registry: " + registry.key());
        }
        Map<Identifier, Runnable> entries = batch.pending.computeIfAbsent(registry, ignored -> new LinkedHashMap<>());
        Runnable existing = entries.putIfAbsent(id, () -> {
            if (registry.containsKey(id)) {
                throw new IllegalStateException("Duplicate registration for " + id + " in " + registry.key());
            }
            Registry.register(registry, id, value);
        });
        if (existing != null) {
            throw new IllegalStateException("Duplicate registration for " + id + " in " + registry.key());
        }
        return value;
    }
}
