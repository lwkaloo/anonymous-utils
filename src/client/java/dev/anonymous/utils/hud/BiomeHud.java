package dev.anonymous.utils.hud;

import dev.anonymous.utils.AnonymousUtils;
import dev.anonymous.utils.config.HudLayoutManager;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

import java.util.Locale;

public final class BiomeHud {

    private static final Identifier HUD_ID = AnonymousUtils.id("biome_hud");
    public static boolean enabled = true;

    private BiomeHud() {}

    public static void register() {
        HudElementRegistry.attachElementAfter(
                VanillaHudElements.HOTBAR, HUD_ID, BiomeHud::render);
    }

    private static void render(
            GuiGraphicsExtractor graphics,
            DeltaTracker deltaTracker) {

        Minecraft mc = Minecraft.getInstance();

        if (!enabled || mc.player == null
                || mc.gui.hud.isHidden() || mc.gui.screen() != null) {
            return;
        }

        String biome = mc.player.level()
                .getBiome(mc.player.blockPosition())
                .unwrapKey()
                .map(key -> key.identifier().getPath())
                .orElse("unknown")
                .replace('_', ' ');

        String text = "Biome: " + biome.toLowerCase(Locale.ROOT);
        float scale = HudLayoutManager.getScale(HudLayoutManager.BIOME);
        int width = mc.font.width(text);
        int height = 9;

        int x = HudLayoutManager.getX(
                HudLayoutManager.BIOME, graphics.guiWidth(),
                HudLayoutManager.getScaledWidth(HudLayoutManager.BIOME, width));
        int y = HudLayoutManager.getY(
                HudLayoutManager.BIOME, graphics.guiHeight(),
                HudLayoutManager.getScaledHeight(HudLayoutManager.BIOME, height));

        graphics.pose().pushMatrix();
        graphics.pose().translate(x * (1.0f - scale), y * (1.0f - scale));
        graphics.pose().scale(scale, scale);
        graphics.text(mc.font, text, x, y, 0xFFFFFFFF, true);
        graphics.pose().popMatrix();
    }
}
