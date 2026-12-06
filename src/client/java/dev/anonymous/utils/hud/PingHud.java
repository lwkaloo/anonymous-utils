package dev.anonymous.utils.hud;

import dev.anonymous.utils.AnonymousUtils;
import dev.anonymous.utils.config.HudLayoutManager;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public final class PingHud {

    private static final Identifier HUD_ID = AnonymousUtils.id("ping_hud");
    public static boolean enabled = true;

    private PingHud() {}

    public static void register() {
        HudElementRegistry.attachElementAfter(
                VanillaHudElements.HOTBAR, HUD_ID, PingHud::render);
    }

    private static void render(
            GuiGraphicsExtractor graphics,
            DeltaTracker deltaTracker) {

        Minecraft mc = Minecraft.getInstance();

        if (!enabled || mc.player == null
                || mc.gui.hud.isHidden() || mc.gui.screen() != null) {
            return;
        }

        String value = "--";
        if (mc.getConnection() != null) {
            var info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
            if (info != null) {
                value = info.getLatency() + " ms";
            }
        }

        String text = "Ping: " + value;
        float scale = HudLayoutManager.getScale(HudLayoutManager.PING);
        int width = mc.font.width(text);
        int height = 9;

        int x = HudLayoutManager.getX(
                HudLayoutManager.PING, graphics.guiWidth(),
                HudLayoutManager.getScaledWidth(HudLayoutManager.PING, width));
        int y = HudLayoutManager.getY(
                HudLayoutManager.PING, graphics.guiHeight(),
                HudLayoutManager.getScaledHeight(HudLayoutManager.PING, height));

        graphics.pose().pushMatrix();
        graphics.pose().translate(x * (1.0f - scale), y * (1.0f - scale));
        graphics.pose().scale(scale, scale);
        graphics.text(mc.font, text, x, y, 0xFFFFFFFF, true);
        graphics.pose().popMatrix();
    }
}
