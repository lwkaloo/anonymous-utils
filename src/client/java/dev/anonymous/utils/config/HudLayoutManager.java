
package dev.anonymous.utils.config;

import java.util.LinkedHashMap;
import java.util.Map;

public final class HudLayoutManager {

    public static final String ARMOR = "armor";
    public static final String STATUS_EFFECTS = "statusEffects";
    public static final String COORDINATES = "coordinates";
    public static final String DURABILITY_WARNINGS = "durabilityWarnings";
    public static final String FPS = "fps";
    public static final String PING = "ping";
    public static final String BIOME = "biome";

    private static final float DEFAULT_SCALE = 1.0f;
    private static final float MIN_SCALE = 0.5f;
    private static final float MAX_SCALE = 2.0f;

    private static final Map<String, HudLayout> LAYOUTS = new LinkedHashMap<>();

    private HudLayoutManager() {
    }

    public static HudLayout getLayout(String id) {
        return LAYOUTS.computeIfAbsent(id, key -> new HudLayout());
    }

    public static int getX(
            String id,
            int guiWidth,
            int elementWidth) {
        HudLayout layout = getLayout(id);

        int x = layout.x != null
                ? layout.x
                : getDefaultX(id, guiWidth, elementWidth);

        return clamp(x, 0, Math.max(0, guiWidth - elementWidth));
    }

    public static int getY(
            String id,
            int guiHeight,
            int elementHeight) {
        HudLayout layout = getLayout(id);

        int y = layout.y != null
                ? layout.y
                : getDefaultY(id, guiHeight, elementHeight);

        return clamp(y, 0, Math.max(0, guiHeight - elementHeight));
    }

    public static void setPosition(
            String id,
            int x,
            int y,
            int guiWidth,
            int guiHeight,
            int elementWidth,
            int elementHeight) {
        HudLayout layout = getLayout(id);

        layout.x = clamp(
                x, 0, Math.max(0, guiWidth - elementWidth));

        layout.y = clamp(
                y, 0, Math.max(0, guiHeight - elementHeight));
    }

    public static float getScale(String id) {
        return getLayout(id).scale;
    }

    public static void setScale(String id, float scale) {
        getLayout(id).scale = clampScale(scale);
    }

    public static void reset(String id) {
        LAYOUTS.remove(id);
    }

    public static void resetAll() {
        LAYOUTS.clear();
    }

    public static Map<String, HudLayout> getAllLayouts() {
        return LAYOUTS;
    }

    public static void loadLayout(
            String id,
            Integer x,
            Integer y,
            float scale) {
        HudLayout layout = new HudLayout();
        layout.x = x;
        layout.y = y;
        layout.scale = clampScale(scale);
        LAYOUTS.put(id, layout);
    }

    private static int getDefaultX(
            String id,
            int guiWidth,
            int elementWidth) {
        return switch (id) {
            case STATUS_EFFECTS, DURABILITY_WARNINGS ->
                guiWidth - elementWidth - 8;
            default -> 8;
        };
    }

    private static int getDefaultY(
            String id,
            int guiHeight,
            int elementHeight) {
        return switch (id) {
            case COORDINATES -> 48;
            case DURABILITY_WARNINGS ->
                guiHeight - elementHeight - 65;
            case FPS -> guiHeight - elementHeight - 40;
            case PING -> guiHeight - elementHeight - 24;
            case BIOME -> guiHeight - elementHeight - 8;
            default -> 8;
        };
    }

    public static int getScaledWidth(String id, int width) {
        return Math.max(1, Math.round(width * getScale(id)));
    }

    public static int getScaledHeight(String id, int height) {
        return Math.max(1, Math.round(height * getScale(id)));
    }

    private static float clampScale(float scale) {
        return Math.max(MIN_SCALE, Math.min(MAX_SCALE, scale));
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    public static final class HudLayout {
        private Integer x;
        private Integer y;
        private float scale = DEFAULT_SCALE;

        public Integer getX() {
            return x;
        }

        public Integer getY() {
            return y;
        }

        public float getScale() {
            return scale;
        }
    }
}
