
package dev.anonymous.utils.config;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.LinkedHashMap;
import java.util.Map;

public final class HudLayoutEditorScreen extends Screen {

    private final Screen parent;

    private static final Map<String, Panel> PANELS = new LinkedHashMap<>();

    static {
        PANELS.put(HudLayoutManager.ARMOR, new Panel("Armor HUD", 90, 38));
        PANELS.put(HudLayoutManager.STATUS_EFFECTS, new Panel("Status Effects", 155, 58));
        PANELS.put(HudLayoutManager.COORDINATES, new Panel("Coordinates", 115, 48));
        PANELS.put(HudLayoutManager.DURABILITY_WARNINGS, new Panel("Durability Warnings", 190, 38));
        PANELS.put(HudLayoutManager.FPS, new Panel("FPS", 65, 20));
        PANELS.put(HudLayoutManager.PING, new Panel("Ping", 65, 20));
        PANELS.put(HudLayoutManager.BIOME, new Panel("Biome", 110, 20));
    }

    private String selected = HudLayoutManager.ARMOR;
    private String dragging;
    private double dragOffsetX;
    private double dragOffsetY;

    public HudLayoutEditorScreen(Screen parent) {
        super(Component.literal("HUD Layout Editor"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int center = width / 2;
        int buttonY = height - 32;

        addRenderableWidget(net.minecraft.client.gui.components.Button.builder(
                Component.literal("Scale -"),
                button -> changeScale(-0.1f))
                .bounds(center - 205, buttonY, 90, 20).build());

        addRenderableWidget(net.minecraft.client.gui.components.Button.builder(
                Component.literal("Scale +"),
                button -> changeScale(0.1f))
                .bounds(center - 110, buttonY, 90, 20).build());

        addRenderableWidget(net.minecraft.client.gui.components.Button.builder(
                Component.literal("Reset Selected"),
                button -> {
                    HudLayoutManager.reset(selected);
                    ConfigManager.save();
                }).bounds(center - 15, buttonY, 110, 20).build());

        addRenderableWidget(net.minecraft.client.gui.components.Button.builder(
                Component.literal("Reset All"),
                button -> {
                    HudLayoutManager.resetAll();
                    ConfigManager.save();
                }).bounds(center + 100, buttonY, 90, 20).build());

        addRenderableWidget(net.minecraft.client.gui.components.Button.builder(
                Component.literal("Done"),
                button -> minecraft.gui.setScreen(parent))
                .bounds(center - 45, buttonY - 27, 90, 20).build());
    }

    private void changeScale(float amount) {
        float scale = HudLayoutManager.getScale(selected);
        HudLayoutManager.setScale(selected, scale + amount);
        ConfigManager.save();
    }

    @Override
    public void extractRenderState(
            GuiGraphicsExtractor graphics,
            int mouseX,
            int mouseY,
            float partialTick) {

        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        graphics.centeredText(font, title, width / 2, 12, 0xFFFFFFFF);
        graphics.centeredText(
                font,
                "Drag a panel to move it. Select a panel to adjust its scale.",
                width / 2,
                28,
                0xFFBBBBBB);

        for (Map.Entry<String, Panel> entry : PANELS.entrySet()) {
            String id = entry.getKey();
            Panel panel = entry.getValue();

            int panelWidth = HudLayoutManager.getScaledWidth(id, panel.width);
            int panelHeight = HudLayoutManager.getScaledHeight(id, panel.height);

            int x = HudLayoutManager.getX(id, width, panelWidth);
            int y = HudLayoutManager.getY(id, height - 45, panelHeight);

            boolean active = id.equals(selected);
            int background = active ? 0xCC493A70 : 0xCC20202A;
            int border = active ? 0xFFFFFFFF : 0xFF777777;

            graphics.fill(x, y, x + panelWidth, y + panelHeight, background);
            graphics.outline(x, y, panelWidth, panelHeight, border);

            graphics.centeredText(
                    font,
                    panel.label,
                    x + panelWidth / 2,
                    y + panelHeight / 2 - 4,
                    0xFFFFFFFF);
        }

        Panel current = PANELS.get(selected);

        graphics.centeredText(
                font,
                "Selected: " + current.label
                        + " | Scale: "
                        + String.format(java.util.Locale.ROOT, "%.1fx",
                                HudLayoutManager.getScale(selected)),
                width / 2,
                height - 54,
                0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) {
            return true;
        }

        if (event.buttonInfo().button() != 1) {
            return false;
        }

        double mouseX = event.x();
        double mouseY = event.y();

        for (Map.Entry<String, Panel> entry : PANELS.entrySet()) {
            String id = entry.getKey();
            Panel panel = entry.getValue();

            int panelWidth = HudLayoutManager.getScaledWidth(id, panel.width);
            int panelHeight = HudLayoutManager.getScaledHeight(id, panel.height);

            int x = HudLayoutManager.getX(id, width, panelWidth);
            int y = HudLayoutManager.getY(id, height - 45, panelHeight);

            if (mouseX >= x && mouseX <= x + panelWidth
                    && mouseY >= y && mouseY <= y + panelHeight) {

                selected = id;
                dragging = id;
                dragOffsetX = mouseX - x;
                dragOffsetY = mouseY - y;
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (dragging != null && event.buttonInfo().button() == 1) {
            Panel panel = PANELS.get(dragging);

            int panelWidth = HudLayoutManager.getScaledWidth(dragging, panel.width);
            int panelHeight = HudLayoutManager.getScaledHeight(dragging, panel.height);

            int x = (int) (event.x() - dragOffsetX);
            int y = (int) (event.y() - dragOffsetY);

            HudLayoutManager.setPosition(
                    dragging,
                    x,
                    y,
                    width,
                    height - 45,
                    panelWidth,
                    panelHeight);

            return true;
        }

        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (dragging != null) {
            dragging = null;
            ConfigManager.save();
            return true;
        }

        return super.mouseReleased(event);
    }

    @Override
    public void onClose() {
        ConfigManager.save();
        minecraft.gui.setScreen(parent);
    }

    private record Panel(String label, int width, int height) {
    }
}
