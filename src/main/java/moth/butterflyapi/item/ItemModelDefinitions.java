package moth.butterflyapi.item;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.Objects;
import net.minecraft.resources.Identifier;

public final class ItemModelDefinitions {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private ItemModelDefinitions() {
    }

    public static SeparateGuiHeldModels separateGuiAndHeld(Identifier itemId) {
        Objects.requireNonNull(itemId, "itemId");
        Identifier guiModel = itemId.withPrefix("item/");
        Identifier heldModel = itemId.withPrefix("item/").withSuffix("_held");
        return separateGuiAndHeld(itemId, guiModel, heldModel);
    }

    public static SeparateGuiHeldModels separateGuiAndHeld(Identifier itemId, Identifier guiModel, Identifier heldModel) {
        return new SeparateGuiHeldModels(
                Objects.requireNonNull(itemId, "itemId"),
                Objects.requireNonNull(guiModel, "guiModel"),
                Objects.requireNonNull(heldModel, "heldModel")
        );
    }

    public static String modelDefinitionJson(Identifier model) {
        JsonObject root = new JsonObject();
        root.add("model", modelObject(model));
        return GSON.toJson(root);
    }

    public static String generatedModelJson(Identifier texture) {
        return texturedModelJson("minecraft:item/generated", texture);
    }

    public static String handheldModelJson(Identifier texture) {
        return texturedModelJson("minecraft:item/handheld", texture);
    }

    public static String texturedModelJson(String parent, Identifier texture) {
        JsonObject root = new JsonObject();
        root.addProperty("parent", Objects.requireNonNull(parent, "parent"));

        JsonObject textures = new JsonObject();
        textures.addProperty("layer0", Objects.requireNonNull(texture, "texture").toString());
        root.add("textures", textures);
        return GSON.toJson(root);
    }

    private static JsonObject modelObject(Identifier model) {
        JsonObject object = new JsonObject();
        object.addProperty("type", "minecraft:model");
        object.addProperty("model", model.toString());
        return object;
    }

    public record SeparateGuiHeldModels(Identifier itemId, Identifier guiModel, Identifier heldModel) {
        public SeparateGuiHeldModels {
            Objects.requireNonNull(itemId, "itemId");
            Objects.requireNonNull(guiModel, "guiModel");
            Objects.requireNonNull(heldModel, "heldModel");
        }

        public String itemDefinitionPath() {
            return "assets/" + itemId.getNamespace() + "/items/" + itemId.getPath() + ".json";
        }

        public String guiModelPath() {
            return "assets/" + guiModel.getNamespace() + "/models/" + guiModel.getPath() + ".json";
        }

        public String heldModelPath() {
            return "assets/" + heldModel.getNamespace() + "/models/" + heldModel.getPath() + ".json";
        }

        public String itemDefinitionJson() {
            JsonObject root = new JsonObject();
            JsonObject select = new JsonObject();
            select.addProperty("type", "minecraft:select");
            select.addProperty("property", "minecraft:display_context");

            JsonObject guiCase = new JsonObject();
            JsonArray guiContexts = new JsonArray();
            guiContexts.add("gui");
            guiContexts.add("ground");
            guiContexts.add("fixed");
            guiContexts.add("on_shelf");
            guiCase.add("when", guiContexts);
            guiCase.add("model", modelObject(guiModel));

            JsonArray cases = new JsonArray();
            cases.add(guiCase);
            select.add("cases", cases);
            select.add("fallback", modelObject(heldModel));
            root.add("model", select);
            return GSON.toJson(root);
        }

        public String guiModelJson(Identifier texture) {
            return generatedModelJson(texture);
        }

        public String heldModelJson(Identifier texture) {
            return handheldModelJson(texture);
        }
    }
}
