package com.example.fastplace.config;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * The settings screen opened from Mod Menu.
 *
 * It is built only from plain vanilla widgets (buttons, one slider, one text label), so it
 * has no extra dependencies. Every change is applied to the live config immediately and
 * the file is written when the screen closes.
 */
public class FastPlaceConfigScreen extends Screen {

    private final Screen parent;

    public FastPlaceConfigScreen(Screen parent) {
        super(Component.translatable("fastplace.config.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        FastPlaceConfig cfg = FastPlaceConfig.get();

        int rowWidth = 220;
        int left = this.width / 2 - rowWidth / 2;
        int y = this.height / 6;
        int step = 24;

        // Title text
        addRenderableWidget(new StringWidget(left, y - 16, rowWidth, 9, this.title, this.font));

        // 1) Enable / disable
        addRenderableWidget(Button.builder(
                Component.translatable("fastplace.config.enabled", onOff(cfg.enabled)),
                button -> {
                    cfg.enabled = !cfg.enabled;
                    rebuildWidgets();
                }).bounds(left, y, rowWidth, 20).build());
        y += step;

        // 2) Mode: hold or toggle
        Component modeName = Component.translatable(cfg.mode == FastPlaceConfig.Mode.HOLD
                ? "fastplace.config.mode.hold" : "fastplace.config.mode.toggle");
        addRenderableWidget(Button.builder(
                Component.translatable("fastplace.config.mode", modeName),
                button -> {
                    cfg.mode = cfg.mode == FastPlaceConfig.Mode.HOLD
                            ? FastPlaceConfig.Mode.TOGGLE : FastPlaceConfig.Mode.HOLD;
                    rebuildWidgets();
                }).bounds(left, y, rowWidth, 20).build());
        y += step;

        // 3) Speed preset (click to cycle through the presets)
        FastPlaceConfig.Preset current = FastPlaceConfig.Preset.fromTicks(cfg.delayTicks);
        Component presetName = Component.translatable(current != null
                ? current.translationKey : "fastplace.config.preset.custom");
        addRenderableWidget(Button.builder(
                Component.translatable("fastplace.config.preset", presetName),
                button -> {
                    FastPlaceConfig.Preset[] all = FastPlaceConfig.Preset.values();
                    FastPlaceConfig.Preset now = FastPlaceConfig.Preset.fromTicks(cfg.delayTicks);
                    FastPlaceConfig.Preset next = now == null ? all[0] : all[(now.ordinal() + 1) % all.length];
                    cfg.delayTicks = next.ticks;
                    rebuildWidgets();
                }).bounds(left, y, rowWidth, 20).build());
        y += step;

        // 4) Custom delay slider
        addRenderableWidget(new DelaySlider(left, y, rowWidth, 20, cfg));
        y += step;

        // 5) Status messages on/off
        addRenderableWidget(Button.builder(
                Component.translatable("fastplace.config.messages", onOff(cfg.showMessages)),
                button -> {
                    cfg.showMessages = !cfg.showMessages;
                    rebuildWidgets();
                }).bounds(left, y, rowWidth, 20).build());
        y += step + 8;

        // 6) Reset
        addRenderableWidget(Button.builder(
                Component.translatable("fastplace.config.reset"),
                button -> {
                    FastPlaceConfig.resetToDefaults();
                    rebuildWidgets();
                }).bounds(left, y, rowWidth, 20).build());
        y += step;

        // 7) Done
        addRenderableWidget(Button.builder(
                Component.translatable("fastplace.config.done"),
                button -> onClose()).bounds(left, y, rowWidth, 20).build());
    }

    /** Called by Minecraft whenever this screen is closed, however it was closed. */
    @Override
    public void removed() {
        FastPlaceConfig.save();
    }

    @Override
    public void onClose() {
        // Since Minecraft 26.2 the current screen is set through "gui".
        this.minecraft.gui.setScreen(this.parent);
    }

    private static Component onOff(boolean value) {
        return Component.translatable(value ? "fastplace.on" : "fastplace.off");
    }

    /** A slider that edits delayTicks between MIN_DELAY_TICKS and MAX_DELAY_TICKS. */
    private static final class DelaySlider extends AbstractSliderButton {
        private final FastPlaceConfig cfg;

        DelaySlider(int x, int y, int width, int height, FastPlaceConfig cfg) {
            super(x, y, width, height, Component.empty(), toSlider(cfg.delayTicks));
            this.cfg = cfg;
            updateMessage();
        }

        private static double toSlider(int ticks) {
            return (ticks - FastPlaceConfig.MIN_DELAY_TICKS)
                    / (double) (FastPlaceConfig.MAX_DELAY_TICKS - FastPlaceConfig.MIN_DELAY_TICKS);
        }

        private int ticksFromValue() {
            int range = FastPlaceConfig.MAX_DELAY_TICKS - FastPlaceConfig.MIN_DELAY_TICKS;
            return FastPlaceConfig.MIN_DELAY_TICKS + (int) Math.round(this.value * range);
        }

        @Override
        protected void updateMessage() {
            int ticks = ticksFromValue();
            String perSecond = String.format("%.1f", 20.0 / ticks);
            setMessage(Component.translatable("fastplace.config.delay",
                    String.valueOf(ticks),
                    String.valueOf(ticks * FastPlaceConfig.MS_PER_TICK),
                    perSecond));
        }

        @Override
        protected void applyValue() {
            cfg.delayTicks = ticksFromValue();
            cfg.validate();
        }
    }
}
