# Butterfly API

Butterfly API is a lightweight developer library for **Fabric mods on Minecraft 1.21.1, 1.21.11, 26.1, 26.2, and 26.3**.

It simplifies common Minecraft modding tasks through reusable utilities, registration helpers, and customizable systems, reducing boilerplate without replacing standard Minecraft or Fabric functionality.

## Features

Butterfly API provides a collection of tools for mod developers:

- **Registration** — Simplified registration of items, blocks, entities, sounds, particles, and other content through `ModContext`.
- **Blocks and Multiblocks** — Configurable block builders, custom block items, multiblock structures, and automatic structure cleanup.
- **Items** — Item builders, combat attribute utilities, separate GUI and held models, and customizable progress bars.
- **Creative Tabs** — Custom item groups with categories, ordering, backgrounds, colors, and individually styled entries.
- **Plush API** — Interactive plush blocks with customizable sounds, squish behavior, and block-model rendering.
- **Outline API** — Customizable entity, block entity, and item outlines with configurable colors, thickness, visibility, and synchronization.
- **Text API** — Text construction, formatting, gradients, fonts, transformations, visual effects, and expandable tooltips.
- **Particle API** — Reloadable, JSON-defined client particle effects and configurable particle emitters.
- **Client Registration** — Simplified registration of renderers, screens, model layers, and particle factories.
- **Math Utilities** — Helpers for vectors, angles, bounding boxes, motion, interpolation, and sampling.
- **Bootstrap Utilities** — One-time initialization helpers to prevent duplicate registration and setup.

Butterfly API is designed to integrate with existing Minecraft and Fabric systems, allowing developers to use individual features without adopting an entirely new framework.

## Supported Versions

Butterfly API supports multiple Minecraft versions through separate, version-specific builds.

| Minecraft | Java | Mapping / Loom Model |
| --- | --- | --- |
| 1.21.1 | 21 | Official Mojang mappings with remapped Fabric Loom |
| 1.21.11 | 21 | Official Mojang mappings with remapped Fabric Loom |
| 26.1 | 25 | Unobfuscated Minecraft with standard Fabric Loom dependencies |
| 26.2 | 25 | Unobfuscated Minecraft with standard Fabric Loom dependencies |
| 26.3 | 25 | Unobfuscated Minecraft with standard Fabric Loom dependencies |

Each Minecraft version requires its corresponding Butterfly API JAR. Builds are not interchangeable between Minecraft versions.

### Requirements

- A supported Minecraft version
- Fabric Loader
- Fabric API
- Java 21 or Java 25, depending on the Minecraft version

## Getting Started

Butterfly API uses `ModContext` as its primary entry point for registration and other common utilities.

Create a context for your mod:

```java
import moth.butterflyapi.ButterflyApi;
import moth.butterflyapi.mod.ModContext;

public static final ModContext MOD =
        ButterflyApi.mod("example_mod", "Example Mod");
```

The context provides access to registration utilities, namespaced identifiers, creative tabs, and other API functionality.

For installation, dependencies, implementation examples, and detailed API references, see the wiki.

## Documentation

The **[Butterfly API Wiki](https://github.com/Moth-SKW/Butterfly-API/wiki)** contains setup instructions, examples, and references for the available API systems.

Documentation includes:

- Installation and quick-start guides
- Registration and `ModContext`
- Items, blocks, and multiblocks
- Creative tabs and styling
- Plush blocks and resources
- Entity, block entity, and item outlines
- Text effects, fonts, and expandable tooltips
- Particle definitions and emitters
- Client registration and utilities
- Resource conventions and troubleshooting

The wiki is the primary reference for developing mods with Butterfly API.

## Building and Testing

The Gradle wrapper uses Java 25 to run Gradle. Minecraft 1.21.x targets compile with Java 21, and 26.x targets compile with Java 25. The first build downloads the required toolchains and Minecraft dependencies.

| Task | Command (Windows) |
| --- | --- |
| Build all Fabric releases and run regression tests | `.\gradlew.bat buildFabric` |
| Build one Fabric release | `.\gradlew.bat :1.21.11:buildAndCollect` |
| Run the Fabric client | `.\gradlew.bat :1.21.11:runClient` |
| Check all Fabric and NeoForge development targets | `.\gradlew.bat checkAllVersions` |

On macOS and Linux, use `sh gradlew` instead of `.\gradlew.bat`. Replace `1.21.11` with the target Minecraft version. Fabric binaries and source JARs are collected in `build/libs/<library-version>+<minecraft-version>/`. Install the binary JAR, not the `-sources.jar`.

### Project layout

**Fabric is the only supported loader for 1.4.3.** NeoForge has an in-development static registration API; it does not produce release JARs.

| Stonecutter branch | Source | Purpose |
| --- | --- | --- |
| Fabric (root) | [src](./src/) | API implementation, Fabric entrypoints, tests, mixins, shaders and assets |
| Common | [common/src](./common/src/) | Shared code and resources compiled into each target without a separate runtime dependency |
| NeoForge | [neoforge/src](./neoforge/src/) | Registry-event adapter, loader entrypoint and metadata |

Edit the source directories above, not the generated `versions/` directories. The branches share the [Minecraft version list](./settings.gradle.kts) and use [version-specific dependencies](./stonecutter.properties.toml). The active source version is 1.21.11.

Use `.\gradlew.bat checkNeoForge` to check all five development targets, or `.\gradlew.bat :neoforge:1.21.11:check` for one target. Replace `check` in the latter command with `runClient` or `runServer` to launch a separate development environment.

### NeoForge registration (development)

Call `NeoForgeRegistration.register(modBus, Content::initialize)` from the consuming mod's constructor, using its **mod event bus**. The callback runs once when registry events begin. Initialize content classes inside this callback, not in the constructor or static fields of the entrypoint itself.

```java
@Mod("example_mod")
public final class ExampleMod {
    public ExampleMod(IEventBus modBus) {
        NeoForgeRegistration.register(modBus, Content::initialize);
    }
}
```

```java
public final class Content {
    private static final ModContext MOD = ButterflyApi.mod("example_mod", "Example Mod");
    public static final Item GEM = MOD.item("gem", new Item(MOD.itemSettings("gem")));
    public static final Block TILE = MOD.blocks().create("tile", Block::new);
    public static final SoundEvent CHIME = MOD.sound("chime");

    public static void initialize() {}
}
```

Import `moth.butterflyapi.registry.NeoForgeRegistration` for the loader hook. The content code uses the same Butterfly and Minecraft types as Fabric. Helpers return the actual objects immediately; registry lookups are valid **after the corresponding registry event**, not inside the callback. A block gets a matching block item unless registered with `blockOnly` or a builder using `noItem()`. Datapack entries such as enchantments still require data files. Item builders, creative tabs, rendering, networking and plush registration are not part of this milestone.

To exercise the separate [consumer mod](./neoforge/registrationTest/) against real Minecraft 1.21.11 registries, run `.\gradlew.bat -PregistrationTest :neoforge:1.21.11:runRegistrationTest`. This headless server-data run does not start a game world or install test content in normal builds.

## License

Butterfly API is licensed under the **MIT License**.

See [LICENSE](LICENSE) for the full license text.
