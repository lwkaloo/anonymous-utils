
package dev.anonymous.utils.hud;

import dev.anonymous.utils.config.HudLayoutManager;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;

import net.minecraft.client.Minecraft;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.network.chat.Component;

public final class StatusEffectHud {

    private static final Identifier HUD_ID = Identifier.fromNamespaceAndPath(
            "anonymous-utils", "status_effect_hud");

    public static boolean enabled = true;
    public static boolean showIcons = true;
    public static boolean showNames = true;
    public static boolean showDuration = true;

    private static final int PANEL_WIDTH = 155;
    private static final int ROW_HEIGHT = 29;
    private static final int DURATION_COLOR = 0xFF596579;

    private StatusEffectHud() {
    }

    public static void register() {
        HudElementRegistry.attachElementAfter(
                VanillaHudElements.HOTBAR,
                HUD_ID,
                StatusEffectHud::render);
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

        var effects = mc.player.getActiveEffects();

        if (effects.isEmpty())
            return;

        int visibleCount = 0;

        for (MobEffectInstance instance : effects) {
            if (instance.showIcon())
                visibleCount++;
        }

        if (visibleCount == 0)
            return;

        int panelHeight = visibleCount * ROW_HEIGHT;

        float scale = HudLayoutManager.getScale(
                HudLayoutManager.STATUS_EFFECTS);

        int scaledWidth = HudLayoutManager.getScaledWidth(
                HudLayoutManager.STATUS_EFFECTS, PANEL_WIDTH);

        int scaledHeight = HudLayoutManager.getScaledHeight(
                HudLayoutManager.STATUS_EFFECTS, panelHeight);

        int x = HudLayoutManager.getX(
                HudLayoutManager.STATUS_EFFECTS,
                graphics.guiWidth(), scaledWidth);

        int y = HudLayoutManager.getY(
                HudLayoutManager.STATUS_EFFECTS,
                graphics.guiHeight(), scaledHeight);

        graphics.pose().pushMatrix();
        graphics.pose().translate(
                x * (1.0f - scale),
                y * (1.0f - scale));
        graphics.pose().scale(scale, scale);

        int rowY = y;

        for (MobEffectInstance instance : effects) {
            if (!instance.showIcon())
                continue;

            Holder<MobEffect> effect = instance.getEffect();

            int color = effect.value().isBeneficial()
                    ? 0xFF48D597
                    : 0xFFFF6975;

            if (showIcons) {
                Identifier sprite = getEffectSprite(effect);

                if (sprite != null) {
                    graphics.blitSprite(
                            RenderPipelines.GUI_TEXTURED,
                            sprite,
                            x, rowY, 18, 18);
                }
            }

            if (showNames) {
                String name = Component.translatable(
                        instance.getDescriptionId()).getString();

                if (instance.getAmplifier() > 0) {
                    name += " " + (instance.getAmplifier() + 1);
                }

                graphics.text(
                        mc.font, name,
                        x + 23, rowY,
                        color, true);
            }

            if (showDuration) {
                String duration = formatDuration(instance);

                graphics.text(
                        mc.font, duration,
                        x + 23, rowY + 12,
                        DURATION_COLOR, true);
            }

            rowY += ROW_HEIGHT;
        }

        graphics.pose().popMatrix();
    }

    private static Identifier getEffectSprite(
            Holder<MobEffect> effect) {
        return effect.unwrapKey()
                .map(ResourceKey::identifier)
                .map(id -> id.withPrefix("mob_effect/"))
                .orElse(null);
    }

    private static String formatDuration(
            MobEffectInstance instance) {
        if (instance.isInfiniteDuration())
            return "∞";

        int seconds = Math.max(0, instance.getDuration() / 20);
        int minutes = seconds / 60;
        int remainingSeconds = seconds % 60;

        return String.format("%d:%02d", minutes, remainingSeconds);
    }
}
