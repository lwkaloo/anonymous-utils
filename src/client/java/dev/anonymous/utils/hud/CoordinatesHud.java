
package dev.anonymous.utils.hud;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;

import net.minecraft.client.Minecraft;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import net.minecraft.resources.Identifier;

import java.util.Locale;

public final class CoordinatesHud {

    private static final Identifier HUD_ID =
            Identifier.fromNamespaceAndPath(
                    "anonymous-utils",
                    "coordinates_hud"
            );

    public static boolean enabled = true;

    public static boolean showCoordinates = true;
    public static boolean showDirection = true;
    public static boolean showDimension = true;

    // Positioned below the Armor HUD
    private static final int START_X = 8;
    private static final int START_Y = 48;
    private static final int LINE_HEIGHT = 12;

    private static final int LABEL_COLOR = 0xFF65C8FF;
    private static final int VALUE_COLOR = 0xFFE5EAF2;
    private static final int DIRECTION_COLOR = 0xFF48D597;
    private static final int DIMENSION_COLOR = 0xFFB8C3D3;

    private static final String[] DIRECTIONS = {
            "S", "SW", "W", "NW",
            "N", "NE", "E", "SE"
    };

    private static final String[] FULL_DIRECTIONS = {
            "South", "South-West",
            "West", "North-West",
            "North", "North-East",
            "East", "South-East"
    };

    private CoordinatesHud() {}

    public static void register() {
        HudElementRegistry.attachElementAfter(
                VanillaHudElements.HOTBAR,
                HUD_ID,
                CoordinatesHud::render
        );
    }

    private static void render(
            GuiGraphicsExtractor graphics,
            DeltaTracker deltaTracker
    ) {
        Minecraft mc = Minecraft.getInstance();

        if (!enabled
                || mc.player == null
                || mc.gui.hud.isHidden()
                || mc.gui.screen() != null) {
            return;
        }

        var player = mc.player;

        int x = START_X;
        int y = START_Y;

        if (showCoordinates) {
            var position = player.position();

            String xValue = String.format(
                    Locale.ROOT, "%.1f", position.x
            );

            String yValue = String.format(
                    Locale.ROOT, "%.1f", position.y
            );

            String zValue = String.format(
                    Locale.ROOT, "%.1f", position.z
            );

            drawLine(graphics, mc, "X: ", xValue, x, y);
            y += LINE_HEIGHT;

            drawLine(graphics, mc, "Y: ", yValue, x, y);
            y += LINE_HEIGHT;

            drawLine(graphics, mc, "Z: ", zValue, x, y);
            y += LINE_HEIGHT;
        }

        if (showDirection) {
            float yaw = player.getYRot();

            int index = Math.floorMod(
                    Math.round(yaw / 45.0f),
                    8
            );

            String direction =
                    DIRECTIONS[index]
                    + " - "
                    + FULL_DIRECTIONS[index];

            graphics.text(
                    mc.font,
                    "Facing: " + direction,
                    x,
                    y,
                    DIRECTION_COLOR,
                    true
            );

            y += LINE_HEIGHT;
        }

        if (showDimension) {
            String dimension = player.level()
                    .dimension()
                    .identifier()
                    .toString();

            graphics.text(
                    mc.font,
                    dimension,
                    x,
                    y,
                    DIMENSION_COLOR,
                    true
            );
        }
    }

    private static void drawLine(
            GuiGraphicsExtractor graphics,
            Minecraft mc,
            String label,
            String value,
            int x,
            int y
    ) {
        graphics.text(
                mc.font,
                label,
                x,
                y,
                LABEL_COLOR,
                true
        );

        graphics.text(
                mc.font,
                value,
                x + mc.font.width(label),
                y,
                VALUE_COLOR,
                true
        );
    }
}
