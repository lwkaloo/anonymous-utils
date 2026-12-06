
package dev.anonymous.utils.hud;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;

import net.minecraft.client.Minecraft;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;

public final class DurabilityWarningsHud {

    private static final Identifier HUD_ID =
            Identifier.fromNamespaceAndPath("anonymous-utils", "durability_warnings");

    public static boolean enabled = true;

    // Alert when remaining durability reaches this percentage.
    public static int warningThreshold = 20;

    // How long the notification stays visible.
    public static long alertDurationMs = 4000;

    private static final int BOX_WIDTH = 190;
    private static final int BOX_HEIGHT = 38;
    private static final int RIGHT_OFFSET = 8;
    private static final int BOTTOM_OFFSET = 65;

    private static final int BACKGROUND_COLOR = 0xDD151B26;
    private static final int BORDER_COLOR = 0xFFFFB347;
    private static final int TITLE_COLOR = 0xFFFFB347;
    private static final int VALUE_COLOR = 0xFFE5EAF2;

    private static final Map<String, Integer> previousPercentages =
            new HashMap<>();

    private static final Map<String, Item> previousItems =
            new HashMap<>();

    private static String alertName = "";
    private static int alertPercentage = 0;
    private static ItemStack alertStack = ItemStack.EMPTY;
    private static long alertTime = 0;

    private DurabilityWarningsHud() {}

    public static void register() {
        HudElementRegistry.attachElementAfter(
                VanillaHudElements.HOTBAR,
                HUD_ID,
                DurabilityWarningsHud::render
        );
    }

    private static void render(
            GuiGraphicsExtractor graphics,
            DeltaTracker deltaTracker
    ) {
        Minecraft mc = Minecraft.getInstance();

        if (!enabled || mc.player == null
                || mc.gui.hud.isHidden()
                || mc.gui.screen() != null) {
            return;
        }

        var player = mc.player;

        // Check armor.
        checkItem("Helmet", player.getItemBySlot(EquipmentSlot.HEAD));
        checkItem("Chestplate", player.getItemBySlot(EquipmentSlot.CHEST));
        checkItem("Leggings", player.getItemBySlot(EquipmentSlot.LEGS));
        checkItem("Boots", player.getItemBySlot(EquipmentSlot.FEET));

        // Check held items.
        checkItem("Main hand", player.getMainHandItem());
        checkItem("Offhand", player.getOffhandItem());

        // Display the notification if it has not expired.
        if (alertName.isEmpty()) return;

        long elapsed = System.currentTimeMillis() - alertTime;

        if (elapsed >= alertDurationMs) {
            alertName = "";
            alertStack = ItemStack.EMPTY;
            return;
        }

        int x = graphics.guiWidth() - BOX_WIDTH - RIGHT_OFFSET;
        int y = graphics.guiHeight() - BOTTOM_OFFSET - BOX_HEIGHT;

        // Notification background.
        graphics.fill(
                x, y,
                x + BOX_WIDTH, y + BOX_HEIGHT,
                BACKGROUND_COLOR
        );

        graphics.outline(
                x, y,
                BOX_WIDTH, BOX_HEIGHT,
                BORDER_COLOR
        );

        // Item icon.
        if (!alertStack.isEmpty()) {
            graphics.item(alertStack, x + 8, y + 10);
        }

        // Notification text.
        graphics.text(
                mc.font,
                "LOW DURABILITY",
                x + 30, y + 6,
                TITLE_COLOR,
                true
        );

        String message = alertName + " - " + alertPercentage + "% left";

        graphics.text(
                mc.font,
                message,
                x + 30, y + 20,
                VALUE_COLOR,
                true
        );
    }

    private static void checkItem(String slot, ItemStack stack) {

        if (stack.isEmpty() || !stack.isDamageableItem()) {
            previousPercentages.put(slot, 101);
            previousItems.remove(slot);
            return;
        }

        int maxDamage = stack.getMaxDamage();

        if (maxDamage <= 0) return;

        int remaining = maxDamage - stack.getDamageValue();
        int percentage = Math.max(
                0,
                Math.round((remaining * 100.0f) / maxDamage)
        );

        Item currentItem = stack.getItem();
        Item previousItem = previousItems.get(slot);
        Integer previousPercentage = previousPercentages.get(slot);

        boolean itemChanged = previousItem != currentItem;
        boolean crossedThreshold =
                previousPercentage == null
                || previousPercentage > warningThreshold;

        if (percentage <= warningThreshold
                && (itemChanged || crossedThreshold)) {

            alertName = slot;
            alertPercentage = percentage;
            alertStack = stack.copy();
            alertTime = System.currentTimeMillis();
        }

        previousPercentages.put(slot, percentage);
        previousItems.put(slot, currentItem);
    }
}
