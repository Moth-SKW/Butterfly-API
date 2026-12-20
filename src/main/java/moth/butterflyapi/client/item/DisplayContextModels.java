package moth.butterflyapi.client.item;

//? if <1.21.11 {
/*
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

record DisplayContextModels(Map<String, ResourceLocation> cases, ResourceLocation fallback) {
    static Optional<DisplayContextModels> parse(JsonElement root) {
        if (!root.isJsonObject() || !root.getAsJsonObject().has("model")
                || !root.getAsJsonObject().get("model").isJsonObject()) {
            return Optional.empty();
        }
        JsonObject select = root.getAsJsonObject().getAsJsonObject("model");
        if (!matches(select, "type", "select") || !matches(select, "property", "display_context")
                || !select.has("cases") || !select.has("fallback")) {
            return Optional.empty();
        }
        ResourceLocation fallback = simpleModel(select.getAsJsonObject("fallback"));
        if (fallback == null) {
            return Optional.empty();
        }
        Map<String, ResourceLocation> cases = new HashMap<>();
        for (JsonElement element : select.getAsJsonArray("cases")) {
            JsonObject entry = element.getAsJsonObject();
            ResourceLocation model = simpleModel(entry.getAsJsonObject("model"));
            if (model == null) {
                return Optional.empty();
            }
            JsonElement when = entry.get("when");
            if (when.isJsonArray()) {
                when.getAsJsonArray().forEach(name -> cases.put(name.getAsString(), model));
            } else {
                cases.put(when.getAsString(), model);
            }
        }
        return Optional.of(new DisplayContextModels(Map.copyOf(cases), fallback));
    }

    ResourceLocation model(String context) {
        return cases.getOrDefault(context, fallback);
    }

    private static ResourceLocation simpleModel(JsonObject model) {
        return matches(model, "type", "model") && model.has("model")
                ? ResourceLocation.tryParse(model.get("model").getAsString()) : null;
    }

    private static boolean matches(JsonObject object, String key, String value) {
        if (object == null || !object.has(key)) {
            return false;
        }
        String actual = object.get(key).getAsString();
        return value.equals(actual) || ("minecraft:" + value).equals(actual);
    }
}
*///?}
