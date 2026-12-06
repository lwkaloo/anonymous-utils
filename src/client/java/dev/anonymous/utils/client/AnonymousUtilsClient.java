
package dev.anonymous.utils.client;

import com.mojang.blaze3d.platform.InputConstants;

import dev.anonymous.utils.AnonymousUtils;
import dev.anonymous.utils.config.AnonymousUtilsConfigScreen;
import dev.anonymous.utils.config.ConfigManager;
import dev.anonymous.utils.hud.ArmorHud;
import dev.anonymous.utils.hud.StatusEffectHud;
import dev.anonymous.utils.hud.CoordinatesHud;
import dev.anonymous.utils.hud.DurabilityWarningsHud;
import dev.anonymous.utils.hud.FpsHud;
import dev.anonymous.utils.hud.PingHud;
import dev.anonymous.utils.hud.BiomeHud;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;

import net.minecraft.client.KeyMapping;

public class AnonymousUtilsClient implements ClientModInitializer {

        private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
                        AnonymousUtils.id("main"));

        private static final KeyMapping CONFIG_KEY = KeyMappingHelper.registerKeyMapping(
                        new KeyMapping(
                                        "key.anonymous-utils.open_config",
                                        InputConstants.Type.KEYBOARD,
                                        InputConstants.KEY_O,
                                        CATEGORY));

        @Override
        public void onInitializeClient() {

                // Load saved settings before registering HUD modules.
                ConfigManager.load();

                ArmorHud.register();
                StatusEffectHud.register();
                CoordinatesHud.register();
                DurabilityWarningsHud.register();
                FpsHud.register();
                PingHud.register();
                BiomeHud.register();

                ClientTickEvents.END_CLIENT_TICK.register(client -> {
                        while (CONFIG_KEY.consumeClick()) {
                                if (client.player != null) {
                                        client.gui.setScreen(
                                                        new AnonymousUtilsConfigScreen(
                                                                        client.gui.screen()));
                                }
                        }
                });

                AnonymousUtils.LOGGER.info(
                                "Anonymous Utils client initialized!");
        }
}
