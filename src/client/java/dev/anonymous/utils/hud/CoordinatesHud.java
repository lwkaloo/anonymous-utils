
package dev.anonymous.utils.hud;

import dev.anonymous.utils.config.HudLayoutManager;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;

import net.minecraft.client.Minecraft;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

import java.util.Locale;

public final class CoordinatesHud {

        private static final Identifier HUD_ID = Identifier.fromNamespaceAndPath(
                        "anonymous-utils", "coordinates_hud");

        public static boolean enabled = true;
        public static boolean showCoordinates = true;
        public static boolean showDirection = true;
        public static boolean showDimension = true;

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

        private CoordinatesHud() {
        }

        public static void register() {
                HudElementRegistry.attachElementAfter(
                                VanillaHudElements.HOTBAR,
                                HUD_ID,
                                CoordinatesHud::render);
        }

        private static void render(
                        GuiGraphicsExtractor graphics,
                        DeltaTracker deltaTracker) {

                Minecraft mc = Minecraft.getInstance();

                if (!enabled || mc.player == null
                                || mc.gui.hud.isHidden()
                                || mc.gui.screen() != null) {
                        return;
                }

                var player = mc.player;
                var position = player.position();

                String xValue = String.format(Locale.ROOT, "%.1f", position.x);
                String yValue = String.format(Locale.ROOT, "%.1f", position.y);
                String zValue = String.format(Locale.ROOT, "%.1f", position.z);

                float yaw = player.getYRot();
                int index = Math.floorMod(Math.round(yaw / 45.0f), 8);

                String direction = DIRECTIONS[index] + " - " + FULL_DIRECTIONS[index];

                String dimension = player.level()
                                .dimension()
                                .identifier()
                                .toString();

                int lineCount = 0;
                int panelWidth = 0;

                if (showCoordinates) {
                        lineCount += 3;
                        panelWidth = Math.max(panelWidth, mc.font.width("X: " + xValue));
                        panelWidth = Math.max(panelWidth, mc.font.width("Y: " + yValue));
                        panelWidth = Math.max(panelWidth, mc.font.width("Z: " + zValue));
                }

                if (showDirection) {
                        lineCount++;
                        panelWidth = Math.max(
                                        panelWidth, mc.font.width("Facing: " + direction));
                }

                if (showDimension) {
                        lineCount++;
                        panelWidth = Math.max(panelWidth, mc.font.width(dimension));
                }

                if (lineCount == 0)
                        return;

                int panelHeight = lineCount * LINE_HEIGHT;

                float scale = HudLayoutManager.getScale(
                                HudLayoutManager.COORDINATES);

                int scaledWidth = HudLayoutManager.getScaledWidth(
                                HudLayoutManager.COORDINATES, panelWidth);
                int scaledHeight = HudLayoutManager.getScaledHeight(
                                HudLayoutManager.COORDINATES, panelHeight);

                int x = HudLayoutManager.getX(
                                HudLayoutManager.COORDINATES,
                                graphics.guiWidth(), scaledWidth);

                int y = HudLayoutManager.getY(
                                HudLayoutManager.COORDINATES,
                                graphics.guiHeight(), scaledHeight);

                graphics.pose().pushMatrix();
                graphics.pose().translate(
                                x * (1.0f - scale),
                                y * (1.0f - scale));
                graphics.pose().scale(scale, scale);

                int lineY = y;

                if (showCoordinates) {
                        drawLine(graphics, mc, "X: ", xValue, x, lineY);
                        lineY += LINE_HEIGHT;

                        drawLine(graphics, mc, "Y: ", yValue, x, lineY);
                        lineY += LINE_HEIGHT;

                        drawLine(graphics, mc, "Z: ", zValue, x, lineY);
                        lineY += LINE_HEIGHT;
                }

                if (showDirection) {
                        graphics.text(
                                        mc.font, "Facing: " + direction,
                                        x, lineY, DIRECTION_COLOR, true);
                        lineY += LINE_HEIGHT;
                }

                if (showDimension) {
                        graphics.text(
                                        mc.font, dimension,
                                        x, lineY, DIMENSION_COLOR, true);
                }

                graphics.pose().popMatrix();
        }

        private static void drawLine(
                        GuiGraphicsExtractor graphics,
                        Minecraft mc,
                        String label,
                        String value,
                        int x,
                        int y) {

                graphics.text(
                                mc.font, label,
                                x, y, LABEL_COLOR, true);

                graphics.text(
                                mc.font, value,
                                x + mc.font.width(label), y,
                                VALUE_COLOR, true);
        }
}
