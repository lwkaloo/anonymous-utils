
package dev.anonymous.utils.config;

import dev.anonymous.utils.hud.ArmorHud;
import dev.anonymous.utils.hud.StatusEffectHud;
import dev.anonymous.utils.hud.CoordinatesHud;
import dev.anonymous.utils.hud.DurabilityWarningsHud;
import dev.anonymous.utils.hud.FpsHud;
import dev.anonymous.utils.hud.PingHud;
import dev.anonymous.utils.hud.BiomeHud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class AnonymousUtilsConfigScreen extends Screen {

        private final Screen parent;
        private final Page page;

        private enum Page {
                MAIN,
                ARMOR,
                STATUS,
                COORDINATES,
                DURABILITY,
                FPS,
                PING,
                BIOME
        }

        public AnonymousUtilsConfigScreen(Screen parent) {
                this(parent, Page.MAIN);
        }

        private AnonymousUtilsConfigScreen(Screen parent, Page page) {
                super(Component.literal("Anonymous Utils"));
                this.parent = parent;
                this.page = page;
        }

        @Override
        protected void init() {
                int center = this.width / 2;
                int startY = 75;

                if (page == Page.MAIN) {

                        addMainModule(center, startY, "Armor HUD",
                                        () -> ArmorHud.enabled,
                                        value -> ArmorHud.enabled = value,
                                        Page.ARMOR);

                        addMainModule(center, startY + 38, "Status Effect HUD",
                                        () -> StatusEffectHud.enabled,
                                        value -> StatusEffectHud.enabled = value,
                                        Page.STATUS);

                        addMainModule(center, startY + 76, "Coordinates HUD",
                                        () -> CoordinatesHud.enabled,
                                        value -> CoordinatesHud.enabled = value,
                                        Page.COORDINATES);

                        addMainModule(center, startY + 114, "Durability Warnings",
                                        () -> DurabilityWarningsHud.enabled,
                                        value -> DurabilityWarningsHud.enabled = value,
                                        Page.DURABILITY);

                        addMainModule(center, startY + 152, "FPS HUD",
                                        () -> FpsHud.enabled,
                                        value -> FpsHud.enabled = value,
                                        Page.FPS);

                        addMainModule(center, startY + 190, "Ping HUD",
                                        () -> PingHud.enabled,
                                        value -> PingHud.enabled = value,
                                        Page.PING);

                        addMainModule(center, startY + 228, "Biome HUD",
                                        () -> BiomeHud.enabled,
                                        value -> BiomeHud.enabled = value,
                                        Page.BIOME);

                        addButton(
                                        center - 100,
                                        startY + 280,
                                        200,
                                        "HUD Layout Editor",
                                        () -> Minecraft.getInstance().gui.setScreen(
                                                        new HudLayoutEditorScreen(this)));

                        addButton(
                                        center - 100,
                                        startY + 318,
                                        200,
                                        "Done",
                                        () -> Minecraft.getInstance().gui.setScreen(parent));

                } else {

                        int y = startY;

                        switch (page) {

                                case ARMOR -> {
                                        addToggle(center, y, "Armor HUD",
                                                        () -> ArmorHud.enabled,
                                                        value -> ArmorHud.enabled = value);
                                        y += 27;

                                        addToggle(center, y, "Helmet",
                                                        () -> ArmorHud.showHelmet,
                                                        value -> ArmorHud.showHelmet = value);
                                        y += 27;

                                        addToggle(center, y, "Chestplate",
                                                        () -> ArmorHud.showChestplate,
                                                        value -> ArmorHud.showChestplate = value);
                                        y += 27;

                                        addToggle(center, y, "Leggings",
                                                        () -> ArmorHud.showLeggings,
                                                        value -> ArmorHud.showLeggings = value);
                                        y += 27;

                                        addToggle(center, y, "Boots",
                                                        () -> ArmorHud.showBoots,
                                                        value -> ArmorHud.showBoots = value);
                                        y += 27;

                                        addToggle(center, y, "Main-hand indicator",
                                                        () -> ArmorHud.showMainHand,
                                                        value -> ArmorHud.showMainHand = value);
                                        y += 27;

                                        addToggle(center, y, "Offhand indicator",
                                                        () -> ArmorHud.showOffhand,
                                                        value -> ArmorHud.showOffhand = value);
                                }

                                case STATUS -> {
                                        addToggle(center, y, "Status Effect HUD",
                                                        () -> StatusEffectHud.enabled,
                                                        value -> StatusEffectHud.enabled = value);
                                        y += 30;

                                        addToggle(center, y, "Show icons",
                                                        () -> StatusEffectHud.showIcons,
                                                        value -> StatusEffectHud.showIcons = value);
                                        y += 30;

                                        addToggle(center, y, "Show names",
                                                        () -> StatusEffectHud.showNames,
                                                        value -> StatusEffectHud.showNames = value);
                                        y += 30;

                                        addToggle(center, y, "Show duration",
                                                        () -> StatusEffectHud.showDuration,
                                                        value -> StatusEffectHud.showDuration = value);
                                }

                                case COORDINATES -> {
                                        addToggle(center, y, "Coordinates HUD",
                                                        () -> CoordinatesHud.enabled,
                                                        value -> CoordinatesHud.enabled = value);
                                        y += 30;

                                        addToggle(center, y, "Show coordinates",
                                                        () -> CoordinatesHud.showCoordinates,
                                                        value -> CoordinatesHud.showCoordinates = value);
                                        y += 30;

                                        addToggle(center, y, "Show direction",
                                                        () -> CoordinatesHud.showDirection,
                                                        value -> CoordinatesHud.showDirection = value);
                                        y += 30;

                                        addToggle(center, y, "Show dimension",
                                                        () -> CoordinatesHud.showDimension,
                                                        value -> CoordinatesHud.showDimension = value);
                                }

                                case DURABILITY -> {
                                        addToggle(center, y, "Durability Warnings",
                                                        () -> DurabilityWarningsHud.enabled,
                                                        value -> DurabilityWarningsHud.enabled = value);
                                        y += 35;

                                        addValueButton(center, y,
                                                        () -> "Warning threshold: "
                                                                        + DurabilityWarningsHud.warningThreshold + "%",
                                                        () -> {
                                                                DurabilityWarningsHud.warningThreshold += 5;

                                                                if (DurabilityWarningsHud.warningThreshold > 100) {
                                                                        DurabilityWarningsHud.warningThreshold = 5;
                                                                }
                                                        });
                                        y += 35;

                                        addValueButton(center, y,
                                                        () -> "Alert duration: "
                                                                        + DurabilityWarningsHud.alertDurationMs / 1000
                                                                        + " seconds",
                                                        () -> {
                                                                DurabilityWarningsHud.alertDurationMs += 1000;

                                                                if (DurabilityWarningsHud.alertDurationMs > 10000) {
                                                                        DurabilityWarningsHud.alertDurationMs = 2000;
                                                                }
                                                        });
                                }

                                case FPS -> addToggle(center, y, "FPS HUD",
                                                () -> FpsHud.enabled,
                                                value -> FpsHud.enabled = value);

                                case PING -> addToggle(center, y, "Ping HUD",
                                                () -> PingHud.enabled,
                                                value -> PingHud.enabled = value);

                                case BIOME -> addToggle(center, y, "Biome HUD",
                                                () -> BiomeHud.enabled,
                                                value -> BiomeHud.enabled = value);

                                default -> {
                                }
                        }

                        addButton(
                                        center - 100,
                                        this.height - 40,
                                        200,
                                        "Back",
                                        () -> Minecraft.getInstance().gui.setScreen(
                                                        new AnonymousUtilsConfigScreen(parent)));
                }
        }

        private void addMainModule(
                        int center,
                        int y,
                        String name,
                        BooleanSupplier getter,
                        Consumer<Boolean> setter,
                        Page targetPage) {
                addToggleAt(
                                center - 175,
                                y,
                                170,
                                name,
                                getter,
                                setter);

                addButton(
                                center + 5,
                                y,
                                170,
                                "Settings",
                                () -> Minecraft.getInstance().gui.setScreen(
                                                new AnonymousUtilsConfigScreen(this, targetPage)));
        }

        private void addToggle(
                        int center,
                        int y,
                        String name,
                        BooleanSupplier getter,
                        Consumer<Boolean> setter) {
                addToggleAt(
                                center - 110,
                                y,
                                220,
                                name,
                                getter,
                                setter);
        }

        private void addToggleAt(
                        int x,
                        int y,
                        int width,
                        String name,
                        BooleanSupplier getter,
                        Consumer<Boolean> setter) {
                Button button = Button.builder(
                                toggleMessage(name, getter.getAsBoolean()),
                                clicked -> {
                                        boolean newValue = !getter.getAsBoolean();
                                        setter.accept(newValue);
                                        ConfigManager.save();
                                        clicked.setMessage(toggleMessage(name, newValue));
                                }).bounds(x, y, width, 20).build();

                this.addRenderableWidget(button);
        }

        private Component toggleMessage(String name, boolean enabled) {
                return Component.literal(
                                name + ": " + (enabled ? "ON" : "OFF"));
        }

        private void addValueButton(
                        int center,
                        int y,
                        Supplier<String> message,
                        Runnable action) {
                Button button = Button.builder(
                                Component.literal(message.get()),
                                clicked -> {
                                        action.run();
                                        ConfigManager.save();
                                        clicked.setMessage(Component.literal(message.get()));
                                }).bounds(center - 110, y, 220, 20).build();

                this.addRenderableWidget(button);
        }

        private void addButton(
                        int x,
                        int y,
                        int width,
                        String label,
                        Runnable action) {
                this.addRenderableWidget(
                                Button.builder(
                                                Component.literal(label),
                                                clicked -> action.run()).bounds(x, y, width, 20).build());
        }
}
