package moth.butterflyapi.client.item;

//? if <1.21.11 {
/*
import com.google.gson.JsonParser;
import moth.butterflyapi.ButterflyApi;
import net.fabricmc.fabric.api.client.model.loading.v1.PreparableModelLoadingPlugin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

public final class LegacyItemModels {
    private static volatile Map<ResourceLocation, DisplayContextModels> selectors = Map.of();
    private static volatile Set<String> heldModels = Set.of();

    private LegacyItemModels() {
    }

    public static void initialize() {
        PreparableModelLoadingPlugin.register(
                (manager, executor) -> CompletableFuture.supplyAsync(() -> load(manager), executor),
                (models, context) -> {
                    Set<String> held = new HashSet<>();
                    models.values().forEach(selector -> {
                        context.addModels(selector.fallback());
                        context.addModels(selector.cases().values());
                        for (String hand : new String[]{"firstperson_righthand", "firstperson_lefthand",
                                "thirdperson_righthand", "thirdperson_lefthand"}) {
                            held.add(selector.model(hand).toString());
                        }
                    });
                    heldModels = Set.copyOf(held);
                    selectors = models;
                });
    }

    private static Map<ResourceLocation, DisplayContextModels> load(ResourceManager manager) {
        Map<ResourceLocation, DisplayContextModels> result = new HashMap<>();
        manager.listResources("items", id -> id.getPath().endsWith(".json")).forEach((file, resource) -> {
            String path = file.getPath();
            ResourceLocation item = file.withPath(path.substring("items/".length(), path.length() - ".json".length()));
            if (!BuiltInRegistries.ITEM.containsKey(item)) {
                return;
            }
            try (var reader = resource.openAsReader()) {
                DisplayContextModels.parse(JsonParser.parseReader(reader)).ifPresent(models -> result.put(item, models));
            } catch (IOException | RuntimeException e) {
                ButterflyApi.LOGGER.warn("Cannot load display-context models from {}", file, e);
            }
        });
        return Map.copyOf(result);
    }

    public static boolean isHeldModel(String name) {
        return name != null && heldModels.contains(name);
    }

    public static void alignCap(float[] uv, float shrink) {
        if (shrink <= 0 || shrink >= 1 || Math.abs(uv[2] - uv[0]) != 16 || Math.abs(uv[3] - uv[1]) != 16) {
            return;
        }
        for (int i = 0; i < uv.length; i++) {
            uv[i] = 8.0F + (uv[i] - 8.0F) / (1.0F - shrink);
        }
    }

    public static BakedModel select(ItemStack stack, ItemDisplayContext context, BakedModel original) {
        if (selectors.isEmpty()) {
            return original;
        }
        DisplayContextModels selector = selectors.get(BuiltInRegistries.ITEM.getKey(stack.getItem()));
        if (selector == null) {
            return original;
        }
        var manager = Minecraft.getInstance().getModelManager();
        BakedModel model = manager.getModel(selector.model(context.getSerializedName()));
        return model == null || model == manager.getMissingModel() ? original : model;
    }
}
*///?}
