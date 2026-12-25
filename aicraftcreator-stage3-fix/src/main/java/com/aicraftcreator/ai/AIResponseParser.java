package com.aicraftcreator.ai;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

import java.util.HashSet;
import java.util.Set;

/** Rebuilds the answer field by field, so nothing unchecked reaches the client. */
public final class AIResponseParser {
    private static final Set<String> RARITIES = Set.of("COMMON", "UNCOMMON", "RARE", "EPIC", "LEGENDARY");
    private static final Set<String> CATEGORIES = Set.of("SWORD", "PICKAXE", "AXE", "SHOVEL", "HOE",
            "HELMET", "CHESTPLATE", "LEGGINGS", "BOOTS");
    private static final Set<String> ABILITIES = Set.of("FIRE_HIT", "LIGHTNING_STRIKE", "LIFE_STEAL",
            "VOID_IMPACT", "FROST_TOUCH", "EXPLOSIVE_IMPACT", "MINING_MASTER", "LAVA_WALKER");
    private static final Set<String> FORBIDDEN = Set.of("air", "barrier", "bedrock", "command_block",
            "chain_command_block", "repeating_command_block", "command_block_minecart", "structure_block",
            "structure_void", "jigsaw", "debug_stick", "knowledge_book", "light", "spawner",
            "trial_spawner", "vault", "end_portal_frame", "reinforced_deepslate", "petrified_oak_slab");

    /** @throws IllegalArgumentException with a reason that can be sent back to the model */
    public static JsonObject parse(String content) {
        JsonObject in;
        try {
            in = JsonParser.parseString(content.substring(content.indexOf('{'), content.lastIndexOf('}') + 1))
                    .getAsJsonObject();
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("not a JSON object");
        }
        JsonObject out = new JsonObject();
        out.addProperty("name", text(in, "name", 40));
        out.addProperty("description", text(in, "description", 160));
        out.addProperty("rarity", choice(in, "rarity", RARITIES));
        out.addProperty("category", choice(in, "category", CATEGORIES));
        out.addProperty("damage", number(in, "damage", 0, 20));
        out.addProperty("attack_speed", number(in, "attack_speed", 0.5, 4));
        out.addProperty("durability", (int) number(in, "durability", 1, 4000));

        JsonArray recipe = new JsonArray();
        Set<String> used = new HashSet<>();
        for (JsonElement element : array(in, "recipe", 1, 5)) {
            JsonObject entry = object(element);
            ResourceLocation id = ResourceLocation.tryParse(text(entry, "item", 80));
            if (id == null || !id.getNamespace().equals("minecraft") || !BuiltInRegistries.ITEM.containsKey(id)
                    || FORBIDDEN.contains(id.getPath()) || id.getPath().endsWith("_spawn_egg")) {
                throw new IllegalArgumentException("unknown or forbidden item in recipe");
            }
            if (!used.add(id.toString())) throw new IllegalArgumentException("duplicate recipe item");
            JsonObject clean = new JsonObject();
            clean.addProperty("item", id.toString());
            clean.addProperty("count", (int) number(entry, "count", 1, 64));
            recipe.add(clean);
        }
        out.add("recipe", recipe);

        JsonArray abilities = new JsonArray();
        for (JsonElement element : array(in, "abilities", 0, 2)) {
            JsonObject entry = object(element);
            JsonObject clean = new JsonObject();
            clean.addProperty("type", choice(entry, "type", ABILITIES));
            clean.addProperty("description", text(entry, "description", 80));
            abilities.add(clean);
        }
        out.add("abilities", abilities);
        out.addProperty("texture_prompt", text(in, "texture_prompt", 200));
        return out;
    }

    private static JsonObject object(JsonElement element) {
        if (!element.isJsonObject()) throw new IllegalArgumentException("array entry is not an object");
        return element.getAsJsonObject();
    }

    private static JsonArray array(JsonObject o, String key, int min, int max) {
        JsonElement e = o.get(key);
        if (e == null || !e.isJsonArray() || e.getAsJsonArray().size() < min || e.getAsJsonArray().size() > max) {
            throw new IllegalArgumentException(key + " must have " + min + " to " + max + " entries");
        }
        return e.getAsJsonArray();
    }

    private static String text(JsonObject o, String key, int max) {
        JsonElement e = o.get(key);
        if (e == null || !e.isJsonPrimitive()) throw new IllegalArgumentException("missing " + key);
        String s = e.getAsString().replaceAll("[\\p{Cntrl}\u00a7]", " ").strip();
        if (s.isEmpty()) throw new IllegalArgumentException("empty " + key);
        return s.length() > max ? s.substring(0, max) : s;
    }

    private static String choice(JsonObject o, String key, Set<String> allowed) {
        String s = text(o, key, 40);
        if (!allowed.contains(s)) throw new IllegalArgumentException("unsupported " + key);
        return s;
    }

    private static double number(JsonObject o, String key, double min, double max) {
        try {
            double d = o.get(key).getAsDouble();
            if (d >= min && d <= max) return d;
        } catch (RuntimeException ignored) {
            // reported below
        }
        throw new IllegalArgumentException(key + " must be between " + min + " and " + max);
    }

    private AIResponseParser() {}
}
