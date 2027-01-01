package com.itmecasey.barelyphysics.forge.client;

import java.util.Locale;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** The Config button in the Mods list. */
final class ConfigScreen extends Screen {
    private final Screen parent;

    ConfigScreen(Screen parent) {
        super(Component.translatable("barelyphysics.config.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = width / 2 - 100;
        int y = height / 4;
        addRenderableWidget(new SpeedSlider(x, y));
        for (PhysicsConfig.ListSetting setting : PhysicsConfig.ListSetting.values()) {
            y += 24;
            Component label = Component.translatable(setting.translationKey);
            addRenderableWidget(Button.builder(label, button -> Compat.setScreen(new ListScreen(this, setting, label))).bounds(x, y, 200, 20).build());
        }
        addRenderableWidget(Button.builder(Component.translatable("barelyphysics.config.reset"), button -> confirmReset()).bounds(x, y + 40, 200, 20).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose()).bounds(x, y + 64, 200, 20).build());
    }

    private void confirmReset() {
        Compat.setScreen(new ConfirmScreen(yes -> {
            if (yes) {
                PhysicsConfig.resetToDefaults();
            }
            Compat.setScreen(this);
        }, Component.translatable("barelyphysics.config.reset"), CommonComponents.EMPTY));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.centeredText(font, title, width / 2, 20, 0xFFFFFFFF);
    }

    @Override
    public void removed() {
        PhysicsConfig.save();
    }

    @Override
    public void onClose() {
        Compat.setScreen(parent);
    }

    private static final class SpeedSlider extends AbstractSliderButton {
        SpeedSlider(int x, int y) {
            super(x, y, 200, 20, CommonComponents.EMPTY, PhysicsConfig.rotateSpeed() / PhysicsConfig.MAX_ROTATE_SPEED);
            updateMessage();
        }

        private double speed() {
            return Math.round(value * PhysicsConfig.MAX_ROTATE_SPEED * 10) / 10.0;
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.translatable("barelyphysics.config.rotate_speed", String.format(Locale.ROOT, "%.1f", speed())));
        }

        @Override
        protected void applyValue() {
            PhysicsConfig.setRotateSpeed(speed());
        }
    }
}
