package com.example.fastplace;

import com.example.fastplace.config.FastPlaceConfig;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

/**
 * Entry point of the mod (runs once when Minecraft starts).
 * It loads the config, registers the keybind and hooks into the client tick.
 */
public class FastPlaceClient implements ClientModInitializer {

    public static final String MOD_ID = "fastplace";

    // Shows up in Options > Controls > Key Binds under "Fast Block Placement".
    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));

    private static KeyMapping toggleKey;

    @Override
    public void onInitializeClient() {
        FastPlaceConfig.load();

        // Default key is K (unused by vanilla). Players can change it in the Controls menu.
        toggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
        "key.fastplace.toggle",
        InputConstants.KEY_K,
        CATEGORY));

        ClientTickEvents.END_CLIENT_TICK.register(minecraft -> {
            // consumeClick() is true once per key press.
            while (toggleKey.consumeClick()) {
                FastPlaceLogic.onTogglePressed(minecraft);
            }
            FastPlaceLogic.tick(minecraft);
        });
    }
}
