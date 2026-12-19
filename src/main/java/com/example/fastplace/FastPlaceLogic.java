package com.example.fastplace;

import com.example.fastplace.config.FastPlaceConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * The brain of the mod.
 *
 * IMPORTANT: this mod never places blocks by itself and never sends its own packets.
 * Vanilla Minecraft already repeats a right-click while the button is held, waiting
 * "rightClickDelay" ticks (4 by default) between tries. We only shorten that wait, so every
 * placement still goes through the normal game code and the server still checks it.
 */
public final class FastPlaceLogic {

    /** TOGGLE mode only: true while auto-placing is switched on. Not saved between sessions. */
    private static boolean autoActive = false;
    /** True while we are the ones holding the use key down (TOGGLE mode). */
    private static boolean holdingKey = false;

    private FastPlaceLogic() {}

    // ------------------------------------------------------------------
    // Called by the mixin every time vanilla starts a right-click.
    // Returns the delay (in ticks) to use, or -1 to keep vanilla's delay.
    // ------------------------------------------------------------------
    public static int delayFor(Minecraft mc) {
        FastPlaceConfig cfg = FastPlaceConfig.get();
        if (!cfg.enabled) return -1;
        if (cfg.mode == FastPlaceConfig.Mode.TOGGLE && !autoActive) return -1;

        LocalPlayer player = mc.player;
        ClientLevel level = mc.level;
        if (player == null || level == null) return -1;
        if (player.isUsingItem()) return -1;

        // Only speed up real block items. Empty hand, food, bows, tools... keep vanilla timing,
        // so an empty inventory slot never causes a flood of useless clicks.
        ItemStack held = player.getMainHandItem().isEmpty() ? player.getOffhandItem() : player.getMainHandItem();
        if (held.isEmpty() || !(held.getItem() instanceof BlockItem)) return -1;

        // Only speed up when pointing at a block (not at air or an entity).
        if (!(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return -1;

        // Only speed up when the block could actually be placed there.
        if (!canPlaceAt(player, level, hit)) return -1;

        return cfg.delayTicks;
    }

    /** Cheap client-side sanity check so we do not spam clicks at spots that cannot work. */
    private static boolean canPlaceAt(LocalPlayer player, ClientLevel level, BlockHitResult hit) {
        BlockPos clicked = hit.getBlockPos();
        BlockState clickedState = level.getBlockState(clicked);

        // Vanilla places INTO the clicked block if it is replaceable (grass, snow layer...),
        // otherwise on the face that was clicked.
        BlockPos target = clickedState.canBeReplaced() ? clicked : clicked.relative(hit.getDirection());

        if (level.isOutsideBuildHeight(target)) return false;
        if (!level.getWorldBorder().isWithinBounds(target)) return false;
        if (!level.getBlockState(target).canBeReplaced()) return false;

        // Do not try to place a block inside yourself.
        return !player.getBoundingBox().intersects(new AABB(target));
    }

    // ------------------------------------------------------------------
    // Called once per client tick (see FastPlaceClient).
    // ------------------------------------------------------------------
    public static void tick(Minecraft mc) {
        FastPlaceConfig cfg = FastPlaceConfig.get();

        boolean autoAllowed = mc.player != null && mc.level != null
                && cfg.enabled && cfg.mode == FastPlaceConfig.Mode.TOGGLE;
        if (!autoAllowed) autoActive = false;

        if (autoActive) {
            // Act as if the right mouse button were held down.
            mc.options.keyUse.setDown(true);
            holdingKey = true;
        } else if (holdingKey) {
            mc.options.keyUse.setDown(false);
            holdingKey = false;
        }
    }

    // ------------------------------------------------------------------
    // Called when the player presses the Fast Placement keybind.
    // ------------------------------------------------------------------
    public static void onTogglePressed(Minecraft mc) {
        FastPlaceConfig cfg = FastPlaceConfig.get();

        if (cfg.mode == FastPlaceConfig.Mode.HOLD) {
            // HOLD mode: the key switches the whole feature on or off.
            cfg.enabled = !cfg.enabled;
            FastPlaceConfig.save();
            showStatus(mc, "fastplace.message.hold", cfg.enabled);
        } else {
            // TOGGLE mode: the key starts / stops auto-placing.
            if (!cfg.enabled) {
                cfg.enabled = true;
                autoActive = true;
                FastPlaceConfig.save();
            } else {
                autoActive = !autoActive;
            }
            showStatus(mc, "fastplace.message.auto", autoActive);
        }
    }

    private static void showStatus(Minecraft mc, String translationKey, boolean on) {
        if (mc.player == null || !FastPlaceConfig.get().showMessages) return;
        Component state = Component.translatable(on ? "fastplace.on" : "fastplace.off");
        // Small text above the hotbar. (Called displayClientMessage before Minecraft 26.1.)
        mc.player.sendOverlayMessage(Component.translatable(translationKey, state));
    }
}
