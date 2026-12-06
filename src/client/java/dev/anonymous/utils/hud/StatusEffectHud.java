
package dev.anonymous.utils.hud;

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

    private static final Identifier HUD_ID =
            Identifier.fromNamespaceAndPath(
                    "anonymous-utils",
                    "status_effect_hud"
            );

    public static boolean enabled = true;

    public static boolean showIcons = true;
    public static boolean showNames = true;
    public static boolean showDuration = true;

    private static final int START_X_OFFSET = 8;
    private static final int START_Y = 8;

    // More vertical breathing room between effects
    private static final int ROW_HEIGHT = 29;

    // Softer duration color
    private static final int DURATION_COLOR = 0xFF596579;

    private StatusEffectHud() {}

    public static void register() {
        HudElementRegistry.attachElementAfter(
                VanillaHudElements.HOTBAR,
                HUD_ID,
                StatusEffectHud::render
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

        var effects = mc.player.getActiveEffects();

        if (effects.isEmpty()) {
            return;
        }

        int x = graphics.guiWidth() - 155 - START_X_OFFSET;
        int y = START_Y;

        for (MobEffectInstance instance : effects) {

            if (!instance.showIcon()) {
                continue;
            }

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
                            x,
                            y,
                            18,
                            18
                    );
                }
            }

            if (showNames) {
                String name = Component.translatable(
                        instance.getDescriptionId()
                ).getString();

                if (instance.getAmplifier() > 0) {
                    name += " " + (instance.getAmplifier() + 1);
                }

                graphics.text(
                        mc.font,
                        name,
                        x + 23,
                        y,
                        color,
                        true
                );
            }

            if (showDuration) {
                String duration = formatDuration(instance);

                graphics.text(
                        mc.font,
                        duration,
                        x + 23,
                        y + 12,
                        DURATION_COLOR,
                        true
                );
            }

            y += ROW_HEIGHT;
        }
    }

    private static Identifier getEffectSprite(
            Holder<MobEffect> effect
    ) {
        return effect.unwrapKey()
                .map(ResourceKey::identifier)
                .map(id -> id.withPrefix("mob_effect/"))
                .orElse(null);
    }

    private static String formatDuration(
            MobEffectInstance instance
    ) {
        if (instance.isInfiniteDuration()) {
            return "∞";
        }

        int seconds = Math.max(0, instance.getDuration() / 20);

        int minutes = seconds / 60;
        int remainingSeconds = seconds % 60;

        return String.format(
                "%d:%02d",
                minutes,
                remainingSeconds
        );
    }
}
