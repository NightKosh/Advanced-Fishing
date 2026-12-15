package nightkosh.advanced_fishing.gametest;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.Strictness;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;
import net.neoforged.fml.ModList;
import nightkosh.advanced_fishing.api.ModInfo;

import java.io.IOException;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Advanced Fishing
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
final class ResourceIntegrityTests {

    private static final String MOD = ModInfo.ID;
    private static final Gson JSON = new GsonBuilder().setStrictness(Strictness.STRICT).create();
    private final Map<String, JsonObject> files = new TreeMap<>();
    private final Set<String> paths = new HashSet<>();
    private final Set<String> translations = new TreeSet<>();
    private final Set<String> errors = new TreeSet<>();

    static void run(GameTestHelper helper) {
        var test = new ResourceIntegrityTests();
        test.read();
        test.checkRegistries();
        test.files.forEach((path, json) -> {
            try {
                test.references(path, json);
                test.checkLoaded(helper, path, json);
            } catch (RuntimeException e) {
                test.errors.add(path + ": " + e);
            }
        });
        test.languages();
        helper.assertTrue(test.errors.isEmpty(), String.join("\n", test.errors));
        helper.succeed();
    }

    private void read() {
        var contents = ModList.get().getModFileById(MOD).getFile().getContents();
        contents.visitContent((path, resource) -> {
            if (!path.startsWith("assets/") && !path.startsWith("data/")) return;
            paths.add(path);
            if (!path.endsWith(".json")) return;
            try (var reader = resource.bufferedReader()) {
                var json = JSON.fromJson(reader, JsonObject.class);
                if (json == null) errors.add(path + ": empty JSON");
                else files.put(path, json);
            } catch (RuntimeException | IOException e) {
                errors.add(path + ": " + e.getMessage());
            }
        });
    }

    private void checkRegistries() {
        for (var id : BuiltInRegistries.ITEM.keySet()) {
            if (id.getNamespace().equals(MOD)) {
                require(id.toString(), "items/" + id.getPath() + ".json");
                translations.add(BuiltInRegistries.ITEM.get(id).orElseThrow().value().getDescriptionId());
            }
        }
        for (var id : BuiltInRegistries.BLOCK.keySet()) {
            if (id.getNamespace().equals(MOD)) require(id.toString(), "blockstates/" + id.getPath() + ".json");
        }
    }

    private void require(String source, String asset) {
        if (!paths.contains("assets/" + MOD + "/" + asset)) errors.add(source + ": missing " + asset);
    }

    private void references(String path, JsonElement node) {
        if (node.isJsonArray()) {
            node.getAsJsonArray().forEach(child -> references(path, child));
        } else if (node.isJsonObject()) {
            var obj = node.getAsJsonObject();
            if (path.startsWith("assets/" + MOD + "/items/") && !obj.has("model")
                    && (node == files.get(path) || "minecraft:model".equals(obj.get("type") == null ? "" : obj.get("type").getAsString()))) {
                errors.add(path + ": missing model");
            }
            for (var entry : obj.entrySet()) {
                String key = entry.getKey();
                var child = entry.getValue();
                if (key.equals("textures") && child.isJsonObject()) {
                    for (var texture : child.getAsJsonObject().entrySet()) {
                        String value = texture.getValue().getAsString();
                        if (value.startsWith(MOD + ":")) require(path, "textures/" + Identifier.parse(value).getPath() + ".png");
                    }
                }
                if (child.isJsonPrimitive()) {
                    String value = child.getAsString();
                    if (key.equals("translate") && value.contains(MOD)) translations.add(value);
                    if (path.startsWith("assets/") && (key.equals("model") || key.equals("parent")) && value.startsWith(MOD + ":")) {
                        require(path, "models/" + Identifier.parse(value).getPath() + ".json");
                    }
                }
                references(path, child);
            }
        }
    }

    private void checkLoaded(GameTestHelper helper, String path, JsonObject json) {
        if (path.contains("/tags/item/")) {
            for (var value : json.getAsJsonArray("values")) {
                if (value.isJsonObject() && value.getAsJsonObject().has("required")
                        && !value.getAsJsonObject().get("required").getAsBoolean()) continue;
                String item = value.isJsonObject() ? value.getAsJsonObject().get("id").getAsString() : value.getAsString();
                if (!item.startsWith("#") && !BuiltInRegistries.ITEM.containsKey(Identifier.parse(item))) {
                    errors.add(path + ": unknown item " + item);
                }
            }
        }
        String prefix = "data/" + MOD + "/";
        if (!path.startsWith(prefix)) return;
        var server = helper.getLevel().getServer();
        if (path.startsWith(prefix + "advancement/")) {
            if (json.has("parent") && server.getAdvancements().get(Identifier.parse(json.get("parent").getAsString())) == null) {
                errors.add(path + ": unknown parent " + json.get("parent"));
            }
            if (json.has("rewards") && json.getAsJsonObject("rewards").has("recipes")) {
                for (var reward : json.getAsJsonObject("rewards").getAsJsonArray("recipes")) {
                    var recipe = ResourceKey.create(Registries.RECIPE, Identifier.parse(reward.getAsString()));
                    if (server.getRecipeManager().byKey(recipe).isEmpty()) errors.add(path + ": unknown recipe " + reward);
                }
            }
        }
        var parts = path.substring(prefix.length(), path.length() - 5).split("/", 2);
        if (parts.length != 2) return;
        var id = Identifier.fromNamespaceAndPath(MOD, parts[1]);
        boolean loaded = switch (parts[0]) {
            case "advancement" -> server.getAdvancements().get(id) != null;
            case "recipe" -> server.getRecipeManager().byKey(ResourceKey.create(Registries.RECIPE, id)).isPresent();
            case "loot_table" -> server.reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, id)) != LootTable.EMPTY;
            default -> true;
        };
        if (!loaded) errors.add(path + ": not loaded by server");
    }

    private void languages() {
        String prefix = "assets/" + MOD + "/lang/";
        require("languages", "lang/de_de.json");
        require("languages", "lang/en_us.json");
        require("languages", "lang/es_es.json");
        require("languages", "lang/fr_fr.json");
        require("languages", "lang/it_it.json");
        require("languages", "lang/pt_br.json");
        require("languages", "lang/ru_ru.json");
        require("languages", "lang/uk_ua.json");
        require("languages", "lang/zh_cn.json");
        require("languages", "lang/zh_tw.json");
        files.forEach((path, lang) -> {
            if (path.startsWith(prefix)) translations.addAll(lang.keySet());
        });
        files.forEach((path, lang) -> {
            if (!path.startsWith(prefix)) return;
            for (String key : translations) {
                var value = lang.get(key);
                if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString() || value.getAsString().isBlank()) {
                    errors.add(path + ": missing translation " + key);
                }
            }
        });
    }

}
