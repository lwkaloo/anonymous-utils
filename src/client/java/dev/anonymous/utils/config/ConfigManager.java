
package dev.anonymous.utils.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import dev.anonymous.utils.AnonymousUtils;
import dev.anonymous.utils.hud.ArmorHud;
import dev.anonymous.utils.hud.StatusEffectHud;
import dev.anonymous.utils.hud.CoordinatesHud;
import dev.anonymous.utils.hud.DurabilityWarningsHud;
import dev.anonymous.utils.hud.FpsHud;
import dev.anonymous.utils.hud.PingHud;
import dev.anonymous.utils.hud.BiomeHud;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigManager {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static final Path CONFIG_FILE = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("anonymous-utils.json");

    private static final String[] LAYOUT_IDS = {
            HudLayoutManager.ARMOR,
            HudLayoutManager.STATUS_EFFECTS,
            HudLayoutManager.COORDINATES,
            HudLayoutManager.DURABILITY_WARNINGS,
            HudLayoutManager.FPS,
            HudLayoutManager.PING,
            HudLayoutManager.BIOME
    };

    private ConfigManager() {
    }

    public static void load() {

        if (!Files.exists(CONFIG_FILE)) {
            save();
            return;
        }

        try (Reader reader = Files.newBufferedReader(CONFIG_FILE)) {

            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();

            JsonObject armor = getSection(root, "armor");
            ArmorHud.enabled = getBoolean(armor, "enabled", true);
            ArmorHud.showHelmet = getBoolean(armor, "showHelmet", true);
            ArmorHud.showChestplate = getBoolean(armor, "showChestplate", true);
            ArmorHud.showLeggings = getBoolean(armor, "showLeggings", true);
            ArmorHud.showBoots = getBoolean(armor, "showBoots", true);
            ArmorHud.showMainHand = getBoolean(armor, "showMainHand", true);
            ArmorHud.showOffhand = getBoolean(armor, "showOffhand", true);

            JsonObject effects = getSection(root, "statusEffects");
            StatusEffectHud.enabled = getBoolean(effects, "enabled", true);
            StatusEffectHud.showIcons = getBoolean(effects, "showIcons", true);
            StatusEffectHud.showNames = getBoolean(effects, "showNames", true);
            StatusEffectHud.showDuration = getBoolean(effects, "showDuration", true);

            JsonObject coordinates = getSection(root, "coordinates");
            CoordinatesHud.enabled = getBoolean(coordinates, "enabled", true);
            CoordinatesHud.showCoordinates = getBoolean(coordinates, "showCoordinates", true);
            CoordinatesHud.showDirection = getBoolean(coordinates, "showDirection", true);
            CoordinatesHud.showDimension = getBoolean(coordinates, "showDimension", true);

            JsonObject warnings = getSection(root, "durabilityWarnings");
            DurabilityWarningsHud.enabled = getBoolean(warnings, "enabled", true);
            DurabilityWarningsHud.warningThreshold = getInt(warnings, "warningThreshold", 20);
            DurabilityWarningsHud.alertDurationMs = getLong(warnings, "alertDurationMs", 4000);

            FpsHud.enabled = getBoolean(getSection(root, "fps"), "enabled", true);
            PingHud.enabled = getBoolean(getSection(root, "ping"), "enabled", true);
            BiomeHud.enabled = getBoolean(getSection(root, "biome"), "enabled", true);

            loadLayouts(getSection(root, "layout"));

            AnonymousUtils.LOGGER.info(
                    "Anonymous Utils configuration loaded.");

        } catch (IOException | RuntimeException e) {
            AnonymousUtils.LOGGER.error(
                    "Could not load Anonymous Utils configuration. Using defaults.",
                    e);
        }
    }

    public static void save() {

        JsonObject root = new JsonObject();

        JsonObject armor = new JsonObject();
        armor.addProperty("enabled", ArmorHud.enabled);
        armor.addProperty("showHelmet", ArmorHud.showHelmet);
        armor.addProperty("showChestplate", ArmorHud.showChestplate);
        armor.addProperty("showLeggings", ArmorHud.showLeggings);
        armor.addProperty("showBoots", ArmorHud.showBoots);
        armor.addProperty("showMainHand", ArmorHud.showMainHand);
        armor.addProperty("showOffhand", ArmorHud.showOffhand);
        root.add("armor", armor);

        JsonObject effects = new JsonObject();
        effects.addProperty("enabled", StatusEffectHud.enabled);
        effects.addProperty("showIcons", StatusEffectHud.showIcons);
        effects.addProperty("showNames", StatusEffectHud.showNames);
        effects.addProperty("showDuration", StatusEffectHud.showDuration);
        root.add("statusEffects", effects);

        JsonObject coordinates = new JsonObject();
        coordinates.addProperty("enabled", CoordinatesHud.enabled);
        coordinates.addProperty("showCoordinates", CoordinatesHud.showCoordinates);
        coordinates.addProperty("showDirection", CoordinatesHud.showDirection);
        coordinates.addProperty("showDimension", CoordinatesHud.showDimension);
        root.add("coordinates", coordinates);

        JsonObject warnings = new JsonObject();
        warnings.addProperty("enabled", DurabilityWarningsHud.enabled);
        warnings.addProperty("warningThreshold", DurabilityWarningsHud.warningThreshold);
        warnings.addProperty("alertDurationMs", DurabilityWarningsHud.alertDurationMs);
        root.add("durabilityWarnings", warnings);

        JsonObject fps = new JsonObject();
        fps.addProperty("enabled", FpsHud.enabled);
        root.add("fps", fps);

        JsonObject ping = new JsonObject();
        ping.addProperty("enabled", PingHud.enabled);
        root.add("ping", ping);

        JsonObject biome = new JsonObject();
        biome.addProperty("enabled", BiomeHud.enabled);
        root.add("biome", biome);

        root.add("layout", saveLayouts());

        try {
            Files.createDirectories(CONFIG_FILE.getParent());

            try (Writer writer = Files.newBufferedWriter(CONFIG_FILE)) {
                GSON.toJson(root, writer);
            }

        } catch (IOException e) {
            AnonymousUtils.LOGGER.error(
                    "Could not save Anonymous Utils configuration.",
                    e);
        }
    }

    private static JsonObject saveLayouts() {

        JsonObject layouts = new JsonObject();

        for (String id : LAYOUT_IDS) {
            HudLayoutManager.HudLayout layout = HudLayoutManager.getLayout(id);

            JsonObject section = new JsonObject();

            if (layout.getX() == null) {
                section.add("x", JsonNull.INSTANCE);
            } else {
                section.addProperty("x", layout.getX());
            }

            if (layout.getY() == null) {
                section.add("y", JsonNull.INSTANCE);
            } else {
                section.addProperty("y", layout.getY());
            }

            section.addProperty("scale", layout.getScale());

            layouts.add(id, section);
        }

        return layouts;
    }

    private static void loadLayouts(JsonObject layouts) {

        for (String id : LAYOUT_IDS) {

            JsonObject section = getSection(layouts, id);

            Integer x = getNullableInt(section, "x");
            Integer y = getNullableInt(section, "y");

            float scale = getFloat(section, "scale", 1.0f);

            HudLayoutManager.loadLayout(id, x, y, scale);
        }
    }

    private static Integer getNullableInt(
            JsonObject object,
            String key) {
        try {
            if (!object.has(key)
                    || object.get(key).isJsonNull()) {
                return null;
            }

            return object.get(key).getAsInt();

        } catch (RuntimeException e) {
            return null;
        }
    }

    private static float getFloat(
            JsonObject object,
            String key,
            float fallback) {
        try {
            return object.has(key) && !object.get(key).isJsonNull()
                    ? object.get(key).getAsFloat()
                    : fallback;
        } catch (RuntimeException e) {
            return fallback;
        }
    }

    private static JsonObject getSection(
            JsonObject root,
            String name) {
        if (root.has(name) && root.get(name).isJsonObject()) {
            return root.getAsJsonObject(name);
        }

        return new JsonObject();
    }

    private static boolean getBoolean(
            JsonObject object,
            String key,
            boolean fallback) {
        try {
            return object.has(key) && !object.get(key).isJsonNull()
                    ? object.get(key).getAsBoolean()
                    : fallback;
        } catch (RuntimeException e) {
            return fallback;
        }
    }

    private static int getInt(
            JsonObject object,
            String key,
            int fallback) {
        try {
            return object.has(key) && !object.get(key).isJsonNull()
                    ? object.get(key).getAsInt()
                    : fallback;
        } catch (RuntimeException e) {
            return fallback;
        }
    }

    private static long getLong(
            JsonObject object,
            String key,
            long fallback) {
        try {
            return object.has(key) && !object.get(key).isJsonNull()
                    ? object.get(key).getAsLong()
                    : fallback;
        } catch (RuntimeException e) {
            return fallback;
        }
    }
}
