
package dev.anonymous.utils.hud;

import dev.anonymous.utils.AnonymousUtils;
import dev.anonymous.utils.config.HudLayoutManager;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;

import net.minecraft.client.Minecraft;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;

public final class ArmorHud {

        private static final Identifier HUD_ID = AnonymousUtils.id("armor_hud");

        public static boolean enabled = true;

        public static boolean showHelmet = true;
        public static boolean showChestplate = true;
        public static boolean showLeggings = true;
        public static boolean showBoots = true;

        public static boolean showMainHand = true;
        public static boolean showOffhand = true;

        private static final int TILE_WIDTH = 29;
        private static final int TILE_GAP = 3;
        private static final int TILE_HEIGHT = 35;

        private ArmorHud() {
        }

        public static void register() {
                HudElementRegistry.attachElementAfter(
                                VanillaHudElements.HOTBAR,
                                HUD_ID,
                                ArmorHud::render);
        }

        private static void render(
                        GuiGraphicsExtractor graphics,
                        DeltaTracker deltaTracker) {

                Minecraft mc = Minecraft.getInstance();

                if (!enabled
                                || mc.player == null
                                || mc.gui.hud.isHidden()
                                || mc.gui.screen() != null) {
                        return;
                }

                var player = mc.player;

                int tileCount = 0;
                if (showHelmet)
                        tileCount++;
                if (showChestplate)
                        tileCount++;
                if (showLeggings)
                        tileCount++;
                if (showBoots)
                        tileCount++;

                int panelWidth = tileCount == 0
                                ? TILE_WIDTH
                                : tileCount * TILE_WIDTH + (tileCount - 1) * TILE_GAP;

                float scale = HudLayoutManager.getScale(HudLayoutManager.ARMOR);

                int scaledWidth = HudLayoutManager.getScaledWidth(
                                HudLayoutManager.ARMOR, panelWidth);
                int scaledHeight = HudLayoutManager.getScaledHeight(
                                HudLayoutManager.ARMOR, TILE_HEIGHT);

                int x = HudLayoutManager.getX(
                                HudLayoutManager.ARMOR,
                                graphics.guiWidth(),
                                scaledWidth);

                int y = HudLayoutManager.getY(
                                HudLayoutManager.ARMOR,
                                graphics.guiHeight(),
                                scaledHeight);

                // Scale armor tiles around their top-left corner.
                graphics.pose().pushMatrix();
                graphics.pose().translate(
                                x * (1.0f - scale),
                                y * (1.0f - scale));
                graphics.pose().scale(scale, scale);

                int tileX = x;

                if (showHelmet) {
                        drawArmorTile(
                                        graphics, mc, "H",
                                        player.getItemBySlot(EquipmentSlot.HEAD),
                                        tileX, y);
                        tileX += TILE_WIDTH + TILE_GAP;
                }

                if (showChestplate) {
                        drawArmorTile(
                                        graphics, mc, "C",
                                        player.getItemBySlot(EquipmentSlot.CHEST),
                                        tileX, y);
                        tileX += TILE_WIDTH + TILE_GAP;
                }

                if (showLeggings) {
                        drawArmorTile(
                                        graphics, mc, "L",
                                        player.getItemBySlot(EquipmentSlot.LEGS),
                                        tileX, y);
                        tileX += TILE_WIDTH + TILE_GAP;
                }

                if (showBoots) {
                        drawArmorTile(
                                        graphics, mc, "B",
                                        player.getItemBySlot(EquipmentSlot.FEET),
                                        tileX, y);
                }

                graphics.pose().popMatrix();

                // These indicators intentionally remain attached to the hotbar.
                int screenCenter = graphics.guiWidth() / 2;
                int indicatorY = graphics.guiHeight() - 43;

                if (showMainHand) {
                        int selectedSlot = player.getInventory().getSelectedSlot();
                        int slotCenterX = screenCenter - 91 + selectedSlot * 20 + 10;

                        drawHotbarIndicator(
                                        graphics, mc,
                                        player.getMainHandItem(),
                                        slotCenterX, indicatorY);
                }

                if (showOffhand) {
                        HumanoidArm offhandArm = player.getMainArm().getOpposite();

                        int slotCenterX;

                        if (offhandArm == HumanoidArm.LEFT) {
                                slotCenterX = screenCenter - 91 - 19;
                        } else {
                                slotCenterX = screenCenter + 91 + 19;
                        }

                        drawHotbarIndicator(
                                        graphics, mc,
                                        player.getOffhandItem(),
                                        slotCenterX, indicatorY);
                }
        }

        private static void drawArmorTile(
                        GuiGraphicsExtractor graphics,
                        Minecraft mc,
                        String label,
                        ItemStack stack,
                        int x,
                        int y) {

                if (!stack.isEmpty()) {
                        graphics.item(stack, x + 6, y + 3);
                } else {
                        graphics.text(
                                        mc.font, label,
                                        x + 11, y + 8,
                                        0xFF657386, true);
                }

                if (!stack.isEmpty() && stack.isDamageableItem()) {
                        int maxDamage = stack.getMaxDamage();

                        int remaining = Math.max(
                                        0, maxDamage - stack.getDamageValue());

                        float percentage = (float) remaining / maxDamage;
                        int color = getDurabilityColor(percentage);
                        String value = String.valueOf(remaining);

                        int textX = x + (TILE_WIDTH - mc.font.width(value)) / 2;

                        graphics.text(
                                        mc.font, value,
                                        textX, y + 22,
                                        color, true);

                        int barX = x + 3;
                        int barY = y + 31;
                        int barWidth = TILE_WIDTH - 6;

                        graphics.fill(
                                        barX, barY,
                                        barX + barWidth, barY + 2,
                                        0xFF303A49);

                        int filledWidth = Math.round(barWidth * percentage);

                        if (filledWidth > 0) {
                                graphics.fill(
                                                barX, barY,
                                                barX + filledWidth, barY + 2,
                                                color);
                        }
                } else {
                        graphics.fill(
                                        x + 3, y + 31,
                                        x + TILE_WIDTH - 3, y + 33,
                                        0xFF303A49);
                }
        }

        private static void drawHotbarIndicator(
                        GuiGraphicsExtractor graphics,
                        Minecraft mc,
                        ItemStack stack,
                        int centerX,
                        int y) {

                if (stack.isEmpty() || !stack.isDamageableItem()) {
                        return;
                }

                int maxDamage = stack.getMaxDamage();

                int remaining = Math.max(
                                0, maxDamage - stack.getDamageValue());

                float percentage = (float) remaining / maxDamage;
                int color = getDurabilityColor(percentage);

                String value = String.valueOf(remaining);
                int textX = centerX - mc.font.width(value) / 2;

                graphics.text(
                                mc.font, value,
                                textX, y + 1,
                                color, true);

                int barWidth = 18;
                int barX = centerX - barWidth / 2;
                int barY = y + 12;

                graphics.fill(
                                barX, barY,
                                barX + barWidth, barY + 2,
                                0xFF303A49);

                int filledWidth = Math.round(barWidth * percentage);

                if (filledWidth > 0) {
                        graphics.fill(
                                        barX, barY,
                                        barX + filledWidth, barY + 2,
                                        color);
                }
        }

        private static int getDurabilityColor(float percentage) {
                if (percentage > 0.60f) {
                        return 0xFF48D597;
                }

                if (percentage > 0.25f) {
                        return 0xFFFFC857;
                }

                return 0xFFFF5D68;
        }
}
