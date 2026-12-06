package dev.anonymous.utils.hud;

import dev.anonymous.utils.AnonymousUtils;
import dev.anonymous.utils.config.HudLayoutManager;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public final class FpsHud {

    private static final Identifier HUD_ID = AnonymousUtils.id("fps_hud");
    public static boolean enabled = true;

    private FpsHud() {}

    public static void register() {
        HudElementRegistry.attachElementAfter(
                VanillaHudElements.HOTBAR, HUD_ID, FpsHud::render);
    }

    private static void render(
            GuiGraphicsExtractor graphics,
            DeltaTracker deltaTracker) {

        Minecraft mc = Minecraft.getInstance();

        if (!enabled || mc.player == null
                || mc.gui.hud.isHidden() || mc.gui.screen() != null) {
            return;
        }

        String text = "FPS: " + mc.getFps();
        float scale = HudLayoutManager.getScale(HudLayoutManager.FPS);
        int width = mc.font.width(text);
        int height = 9;

        int x = HudLayoutManager.getX(
                HudLayoutManager.FPS, graphics.guiWidth(),
                HudLayoutManager.getScaledWidth(HudLayoutManager.FPS, width));
        int y = HudLayoutManager.getY(
                HudLayoutManager.FPS, graphics.guiHeight(),
                HudLayoutManager.getScaledHeight(HudLayoutManager.FPS, height));

        graphics.pose().pushMatrix();
        graphics.pose().translate(x * (1.0f - scale), y * (1.0f - scale));
        graphics.pose().scale(scale, scale);
        graphics.text(mc.font, text, x, y, 0xFFFFFFFF, true);
        graphics.pose().popMatrix();
    }
}
