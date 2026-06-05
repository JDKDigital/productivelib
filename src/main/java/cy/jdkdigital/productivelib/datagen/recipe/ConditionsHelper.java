package cy.jdkdigital.productivelib.datagen.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

/**
 * Static builders for the {@code neoforge:conditions} JSON forms commonly used across the
 * Productive mods' raw-JSON recipe providers. Use these instead of hand-rolling the same five
 * helpers (mod_loaded / not / tag_empty / or / and) in every recipe-provider class.
 */
public final class ConditionsHelper
{
    private ConditionsHelper() {}

    public static JsonObject modLoaded(String modid) {
        JsonObject c = new JsonObject();
        c.addProperty("type", "neoforge:mod_loaded");
        c.addProperty("modid", modid);
        return c;
    }

    public static JsonObject not(JsonObject inner) {
        JsonObject c = new JsonObject();
        c.addProperty("type", "neoforge:not");
        c.add("value", inner);
        return c;
    }

    public static JsonObject tagEmpty(String tagId) {
        JsonObject c = new JsonObject();
        c.addProperty("type", "neoforge:tag_empty");
        c.addProperty("tag", tagId);
        return c;
    }

    public static JsonObject or(JsonObject... inner) {
        JsonObject c = new JsonObject();
        c.addProperty("type", "neoforge:or");
        JsonArray arr = new JsonArray();
        for (JsonObject i : inner) arr.add(i);
        c.add("values", arr);
        return c;
    }

    public static JsonObject and(JsonObject... inner) {
        JsonObject c = new JsonObject();
        c.addProperty("type", "neoforge:and");
        JsonArray arr = new JsonArray();
        for (JsonObject i : inner) arr.add(i);
        c.add("values", arr);
        return c;
    }

    /** Wrap a list of condition objects in a top-level {@code neoforge:conditions} array. */
    public static JsonArray asArray(JsonObject... conditions) {
        JsonArray arr = new JsonArray();
        for (JsonObject c : conditions) arr.add(c);
        return arr;
    }
}
