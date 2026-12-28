package moth.butterflyapi;

import java.io.StringReader;
import java.util.concurrent.ThreadLocalRandom;
import moth.butterflyapi.block.multiblock.MultiblockShape;
import moth.butterflyapi.client.outline.GuiItemOutlineRenderer;
import moth.butterflyapi.client.outline.internal.BlockOutlineGeometryGroupsTestSupport;
import moth.butterflyapi.client.outline.internal.ClientItemOutlineManager;
import moth.butterflyapi.client.outline.internal.ClientOutlineManager;
import moth.butterflyapi.client.outline.internal.GuiItemOutlinePass;
import moth.butterflyapi.item.ItemProgressBarDefinition;
import moth.butterflyapi.item.ItemModelDefinitions;
import moth.butterflyapi.item.bar.ItemProgressBar;
import moth.butterflyapi.outline.ItemOutlineTarget;
import moth.butterflyapi.outline.OutlinePlacement;
import moth.butterflyapi.outline.EntityOutline;
import moth.butterflyapi.outline.EntityOutlinePart;
import moth.butterflyapi.outline.OutlineStyle;
import moth.butterflyapi.particle.ParticleColor;
import moth.butterflyapi.particle.ParticleDefinition;
import moth.butterflyapi.particle.ParticleDefinitionException;
import moth.butterflyapi.particle.ParticleDefinitionLoader;
import moth.butterflyapi.particle.ParticleEmitterShape;
import moth.butterflyapi.particle.ParticleVector;
import moth.butterflyapi.text.Texts;
import moth.butterflyapi.text.TextGradient;
import moth.butterflyapi.text.TextRenderBounds;
import moth.butterflyapi.text.TextRenderOffset;
import moth.butterflyapi.text.TextRenderStyle;
import moth.butterflyapi.text.TextShakingOptions;
import moth.butterflyapi.text.TextShadow;
import moth.butterflyapi.text.TextTransform;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;

public final class LogicTests {
    private LogicTests() {
    }

    public static void main(String[] args) {
        parsesParticleDefinition();
        rejectsInvalidParticleDefinition();
        samplesParticleShapesAtBoundaries();
        interpolatesParticleColors();
        validatesExistingPublicValueObjects();
        rejectsInvalidTextRenderValues();
        composesEntityOutlineParts();
        updatesEmptyEntityOutlines();
        preservesVanillaGlowOnUnstyledParts();
        validatesOutlineRenderingContracts();
        reusesConfigurationDefinitions();
        System.out.println("Butterfly API logic tests passed");
    }

    private static void parsesParticleDefinition() {
        String json = """
                {
                  "format_version": 1,
                  "emitter": {
                    "lifetime": [1.0, 2.0],
                    "emission_rate": 24,
                    "shape": {"type": "sphere", "radius": 0.75}
                  },
                  "particle": {
                    "lifetime": [0.25, 0.75],
                    "position": [0, 0.25, 0],
                    "velocity": [0, 0.1, 0],
                    "acceleration": [0, -0.05, 0],
                    "color": {"start": "#FF000080", "end": "#0000FFFF"},
                    "size": {"start": [0.25, 0.5], "end": 0.1},
                    "texture": "minecraft:generic_0"
                  }
                }
                """;
        ParticleDefinition definition = ParticleDefinitionLoader.parse(
                Identifier.fromNamespaceAndPath("test", "spark"),
                new StringReader(json)
        );
        require(definition.emissionShape().type() == ParticleEmitterShape.Type.SPHERE, "expected a sphere emitter");
        require(definition.emissionShape().extent().x() == 0.75D, "expected sphere radius");
        require(definition.startColor().alpha() == 128.0F / 255.0F, "expected start alpha");
        require(definition.endColor().blue() == 1.0F, "expected end color");
        require(definition.texture().isPresent(), "expected texture reference");
    }

    private static void rejectsInvalidParticleDefinition() {
        String unsupported = """
                {
                  "format_version": 1,
                  "emitter": {"lifetime": 1, "emission_rate": 1, "unknown": true},
                  "particle": {"lifetime": 1, "color": "#FFFFFF", "size": 1}
                }
                """;
        expectParticleFailure(unsupported);

        String fractionalFormat = """
                {
                  "format_version": 1.5,
                  "emitter": {"lifetime": 1, "emission_rate": 1},
                  "particle": {"lifetime": 1, "color": "#FFFFFF", "size": 1}
                }
                """;
        expectParticleFailure(fractionalFormat);
    }

    private static void samplesParticleShapesAtBoundaries() {
        ParticleVector point = ParticleEmitterShape.point().sample(ThreadLocalRandom.current());
        require(point.equals(ParticleVector.ZERO), "point emitters must sample their origin");
        ParticleVector flatBox = ParticleEmitterShape.box(ParticleVector.ZERO).sample(ThreadLocalRandom.current());
        require(flatBox.equals(ParticleVector.ZERO), "zero-sized boxes must sample their origin");
        ParticleVector sphere = ParticleEmitterShape.sphere(2.0D).sample(ThreadLocalRandom.current());
        require(sphere.lengthSquared() <= 4.0D, "sphere samples must remain within the radius");
    }

    private static void interpolatesParticleColors() {
        ParticleColor start = new ParticleColor(0.0F, 0.0F, 0.0F, 0.0F);
        ParticleColor end = new ParticleColor(1.0F, 0.5F, 0.25F, 1.0F);
        ParticleColor midpoint = start.lerp(end, 0.5F);
        require(midpoint.red() == 0.5F, "expected interpolated red channel");
        require(midpoint.alpha() == 0.5F, "expected interpolated alpha channel");
    }

    private static void validatesExistingPublicValueObjects() {
        ItemProgressBar bar = ItemProgressBar.of(Double.NaN, 0xFFAA00);
        require(bar.progress() == 0.0D, "invalid progress must clamp to zero");
        require(bar.color(-1) == 0xFFAA00, "negative layer indices must wrap");
        OutlineStyle style = OutlineStyle.builder().color("#FFFFFF").placement(OutlinePlacement.OUTSIDE).build();
        require(style.rgb() == 0xFFFFFF, "outline color parsing must retain white");
    }

    private static void reusesConfigurationDefinitions() {
        ItemProgressBarDefinition definition = ItemProgressBarDefinition.builder(stack -> 1.5D)
                .visibleWhen(stack -> true)
                .pixelSnap(false)
                .colors(0x112233, 0x445566)
                .build();
        require(!definition.pixelSnap(), "progress definitions should retain rendering options");
        require(definition.colors()[1] == 0x445566, "layered definition colors should be retained");
        require(definition.bar(1.5D).progress() == 1.5D, "progress definitions should create reusable bars");

        MultiblockShape shape = new MultiblockShape(2, 2, 1);
        require(shape.partsList().size() == 4, "multiblock parts should be precomputed once per shape");
        require(shape.partsList() == shape.partsList(), "multiblock part lists should be cached");
        require(Texts.of("Butterfly").getString().equals("Butterfly"), "compact text creation should preserve content");

        String separateModelJson = ItemModelDefinitions.separateGuiAndHeld(
                Identifier.fromNamespaceAndPath("test", "probe"),
                Identifier.fromNamespaceAndPath("minecraft", "item/iron_sword"),
                Identifier.fromNamespaceAndPath("test", "item/probe_held")
        ).itemDefinitionJson();
        require(separateModelJson.contains("\"gui\""), "GUI display contexts should be explicit");
        require(separateModelJson.contains("\"model\": \"minecraft:item/iron_sword\""), "GUI model should be retained");
        require(separateModelJson.contains("\"model\": \"test:item/probe_held\""), "held model should be the fallback");
//? if <1.21.11 {
/*
        moth.butterflyapi.client.item.DisplayContextModelsTestSupport.verify(separateModelJson);
*///?}
    }

    private static void rejectsInvalidTextRenderValues() {
        require(TextRenderStyle.clamp01(Float.NaN) == 0.0F, "NaN opacity must resolve safely");
        require(TextRenderStyle.clamp01(Float.POSITIVE_INFINITY) == 1.0F, "infinite opacity must clamp high");
        require(TextRenderStyle.clamp01(Float.NEGATIVE_INFINITY) == 0.0F, "infinite opacity must clamp low");
        expectIllegal(() -> new TextShakingOptions(Float.NaN, null, 1.0F, 0L));
        expectIllegal(() -> new TextShakingOptions(1.0F, null, Float.POSITIVE_INFINITY, 0L));
        expectIllegal(() -> TextGradient.advanced(Float.NaN, 0x000000, 0xFFFFFF));
        expectIllegal(() -> new TextTransform(Float.NaN, 0.0F, 0.0F, false, false, null));
        expectIllegal(() -> TextShadow.offset(Float.POSITIVE_INFINITY, 0.0F));
        expectIllegal(() -> new TextRenderOffset(0.0F, Float.NEGATIVE_INFINITY));

        TextGradient gradient = TextGradient.horizontal(0x000000, 0xFFFFFF);
        int color = gradient.colorAt(
                TextRenderBounds.of(0.0F, 0.0F, 10.0F, 10.0F),
                TextRenderBounds.of(4.0F, 0.0F, 6.0F, 10.0F),
                0x7F000000
        );
        require(color == 0x7F808080, "text gradients must preserve the fallback alpha while interpolating RGB");
    }

    private static void updatesEmptyEntityOutlines() {
        EntityOutline empty = EntityOutline.empty();
        OutlineStyle body = OutlineStyle.of("#F72585");
        OutlineStyle hand = OutlineStyle.of("#7CFF6B");
        EntityOutline first = empty.with(EntityOutlinePart.BODY, body);
        require(first.primaryStyle() == body && empty.isEmpty(), "adding the first part must preserve the empty outline");
        require(empty.without(EntityOutlinePart.BODY).isEmpty(), "removing from an empty outline must be safe");

        EntityOutline combined = first.with(EntityOutlinePart.MAIN_HAND, hand);
        require(combined.style(EntityOutlinePart.BODY).orElseThrow() == body, "overlay must retain existing parts");
        require(first.style(EntityOutlinePart.MAIN_HAND).isEmpty(), "overlay must not modify the original outline");
        EntityOutline cleared = first.without(EntityOutlinePart.BODY);
        require(cleared.isEmpty() && cleared.with(EntityOutlinePart.MAIN_HAND, hand).primaryStyle() == hand,
                "an outline must accept a new part after its last part is removed");
    }

    private static void composesEntityOutlineParts() {
        OutlineStyle body = OutlineStyle.of("#F72585");
        OutlineStyle helmet = OutlineStyle.of("#4CC9F0");
        OutlineStyle hand = OutlineStyle.of("#7CFF6B");
        EntityOutline outline = EntityOutline.builder()
                .body(body)
                .armor(EquipmentSlot.HEAD, helmet)
                .mainHand(hand)
                .build();
        require(outline.style(EntityOutlinePart.BODY).orElseThrow() == body, "body style should be retained");
        require(outline.armor(EquipmentSlot.HEAD).orElseThrow() == helmet, "armor slots should map to their part");
        require(outline.style(EntityOutlinePart.MAIN_HAND).orElseThrow() == hand, "hand styles should be retained");
        require(outline.without(EntityOutlinePart.MAIN_HAND).style(EntityOutlinePart.MAIN_HAND).isEmpty(), "parts should be removable");
        require(EntityOutline.attached(body).styles().size() == EntityOutlinePart.values().length, "attached outlines should include every part");
    }

    private static void preservesVanillaGlowOnUnstyledParts() {
        Object state = new Object();
        EntityOutline hands = EntityOutline.heldItems(OutlineStyle.DEFAULT);
        for (int color : new int[]{0xFFFFFFFF, 0xFFFF5555, 0xFF000000, 0}) {
            ClientOutlineManager.bindRenderState(state, null, hands, color);
            require(ClientOutlineManager.resolveRenderPartColor(state, EntityOutlinePart.BODY, 0) == color,
                    "hand-only outlines must preserve vanilla body glow and its removal");
            ClientOutlineManager.bindRenderState(state, null, EntityOutline.body(OutlineStyle.DEFAULT), color);
            require(ClientOutlineManager.resolveRenderPartColor(state, EntityOutlinePart.MAIN_HAND, 0xFEFC0001) == color,
                    "a custom body color must not leak onto unstyled hands");
        }
        ClientOutlineManager.bindRenderState(state, null, null);
        require(ClientOutlineManager.resolveRenderPartColor(state, EntityOutlinePart.BODY, 0xFF55FFFF) == 0xFF55FFFF,
                "unbound states must use the renderer's original color");
    }

    private static void validatesOutlineRenderingContracts() {
        BlockOutlineGeometryGroupsTestSupport.verify();

        OutlineStyle inset = OutlineStyle.builder("#F72585").placement(OutlinePlacement.INSIDE).thickness(1).build();
        require(GuiItemOutlineRenderer.exteriorThickness(inset) == 0, "an inset must not extend outside the GUI model");
        require(GuiItemOutlineRenderer.interiorThickness(inset) == 1, "the probe must retain its one-pixel inset");
        GuiItemOutlineRenderer.renderBefore(inset, 8, 12, (x, y) -> {
            throw new AssertionError("An inset must not emit silhouette copies");
        });
        int[] passes = {0};
        GuiItemOutlineRenderer.renderAfter(inset, 8, 12, (x, y) -> {
            require(x == 8 && y == 12, "inset mask must be aligned with the original item");
            require(GuiItemOutlinePass.innerEdge(0xFFF72585, 1).equals(GuiItemOutlineRenderer.activePass()),
                    "the inset must use a one-pixel inner edge, not a filled silhouette");
            passes[0]++;
        });
        require(passes[0] == 1 && !GuiItemOutlineRenderer.isRenderingPass(), "GUI pass state must not leak");
        expectIllegal(() -> GuiItemOutlineRenderer.renderAfter(inset, 0, 0, (x, y) -> {
            throw new IllegalArgumentException("simulated failed draw");
        }));
        require(!GuiItemOutlineRenderer.isRenderingPass(), "failed draws must restore GUI pass state");
        for (OutlinePlacement placement : OutlinePlacement.values()) {
            for (int size = 1; size <= GuiItemOutlineRenderer.MAX_SUPPORTED_THICKNESS; size++) {
                OutlineStyle style = OutlineStyle.builder().placement(placement).thickness(size).build();
                require(GuiItemOutlineRenderer.exteriorThickness(style) + GuiItemOutlineRenderer.interiorThickness(style) == size,
                        "GUI pass widths must add up to the requested outline thickness");
            }
        }

        ClientItemOutlineManager.validate(ItemOutlineTarget.GUI, OutlineStyle.DEFAULT);
        expectIllegal(() -> ClientItemOutlineManager.validate(
                ItemOutlineTarget.GUI,
                OutlineStyle.builder().thickness(9).build()
        ));
        expectIllegal(() -> ClientItemOutlineManager.validate(
                ItemOutlineTarget.GUI,
                OutlineStyle.builder().matchModelLayer().build()
        ));
        expectIllegal(() -> ClientItemOutlineManager.validate(
                ItemOutlineTarget.GUI,
                OutlineStyle.builder().occludedByWalls().build()
        ));
        expectIllegal(() -> ClientItemOutlineManager.validate(
                ItemOutlineTarget.GUI,
                OutlineStyle.builder().consistentThickness(false).build()
        ));
    }

    private static void expectParticleFailure(String json) {
        try {
            ParticleDefinitionLoader.parse(Identifier.fromNamespaceAndPath("test", "invalid"), new StringReader(json));
            throw new AssertionError("Expected invalid particle definition to fail");
        } catch (ParticleDefinitionException expected) {
        }
    }

    private static void expectIllegal(Runnable action) {
        try {
            action.run();
            throw new AssertionError("Expected an illegal argument failure");
        } catch (IllegalArgumentException expected) {
        }
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
