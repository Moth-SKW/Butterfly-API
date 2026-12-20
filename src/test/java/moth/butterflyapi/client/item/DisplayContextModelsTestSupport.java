package moth.butterflyapi.client.item;

//? if <1.21.11 {
/*
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

public final class DisplayContextModelsTestSupport {
    private DisplayContextModelsTestSupport() {
    }

    public static void verify(String generated) {
        verifyCapAlignment();
        verifyModels(DisplayContextModels.parse(JsonParser.parseString(generated)).orElseThrow(), "test:item/probe_held");
        try (var stream = DisplayContextModelsTestSupport.class.getResourceAsStream("/assets/butterfly_api/items/integration_probe.json");
             var reader = new InputStreamReader(Objects.requireNonNull(stream), StandardCharsets.UTF_8)) {
            verifyModels(DisplayContextModels.parse(JsonParser.parseReader(reader)).orElseThrow(),
                    "butterfly_api:item/integration_probe_held");
        } catch (IOException e) {
            throw new AssertionError(e);
        }
        if (DisplayContextModels.parse(JsonParser.parseString("{\"model\":{\"type\":\"minecraft:condition\"}}")).isPresent()) {
            throw new AssertionError("Unrelated item definitions must keep their vanilla model");
        }
    }

    private static void verifyCapAlignment() {
        for (float shrink : new float[]{0, 4F / 1024, 4F / 2048, 4F / 4096}) {
            for (float[] original : new float[][]{{0, 0, 16, 16}, {16, 0, 0, 16}}) {
                float[] uv = original.clone();
                LegacyItemModels.alignCap(uv, shrink);
                for (int i = 0; i < uv.length; i++) {
                    float baked = uv[i] + shrink * (8F - uv[i]);
                    if (Math.abs(baked - original[i]) > 0.00001F) {
                        throw new AssertionError("Generated item cap moved off the side-face grid");
                    }
                }
            }
        }
        float[] partial = {0, 0, 8, 16};
        LegacyItemModels.alignCap(partial, 4F / 1024);
        if (!java.util.Arrays.equals(partial, new float[]{0, 0, 8, 16})) {
            throw new AssertionError("Partial UVs must not be expanded");
        }
    }

    private static void verifyModels(DisplayContextModels models, String held) {
        for (String context : new String[]{"gui", "ground", "fixed", "on_shelf"}) {
            if (!models.model(context).toString().equals("minecraft:item/iron_sword")) {
                throw new AssertionError("Expected the iron sword in " + context);
            }
        }
        for (String context : new String[]{"firstperson_lefthand", "firstperson_righthand", "thirdperson_lefthand", "thirdperson_righthand"}) {
            if (!models.model(context).toString().equals(held)) {
                throw new AssertionError("Wrong held model in " + context);
            }
        }
    }
}
*///?}
