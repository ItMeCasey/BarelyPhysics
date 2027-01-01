package com.itmecasey.barelyphysics.forge.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** A searchable grid of everything a list can hold. Clicking an icon adds it to the list, or removes it again. */
final class PickerScreen extends Screen {
    private static final int CELL = 18;
    private static final int TOP = 58;

    private final Screen parent;
    private final PhysicsConfig.ListSetting setting;
    private final List<PhysicsConfig.Choice> all;
    private final List<PhysicsConfig.Choice> shown = new ArrayList<>();
    private EditBox search;
    private int columns;
    private int rows;
    private int left;
    private int scroll;

    PickerScreen(Screen parent, PhysicsConfig.ListSetting setting, Component title) {
        super(title);
        this.parent = parent;
        this.setting = setting;
        this.all = setting.choices();
    }

    @Override
    protected void init() {
        columns = Math.max(1, Math.min(18, (width - 40) / CELL));
        rows = Math.max(1, (height - TOP - 36) / CELL);
        left = (width - columns * CELL) / 2;
        String typed = search == null ? "" : search.getValue();
        search = addRenderableWidget(new EditBox(font, width / 2 - 100, 30, 200, 20, Component.translatable("barelyphysics.config.search")));
        search.setResponder(this::filter);
        search.setValue(typed);
        filter(typed);
        setInitialFocus(search);
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose()).bounds(width / 2 - 75, height - 28, 150, 20).build());
    }

    private void filter(String text) {
        String wanted = text.trim().toLowerCase(Locale.ROOT);
        shown.clear();
        for (PhysicsConfig.Choice choice : all) {
            if (choice.id().contains(wanted) || choice.icon().getHoverName().getString().toLowerCase(Locale.ROOT).contains(wanted)) {
                shown.add(choice);
            }
        }
        scroll = 0;
    }

    private int maxScroll() {
        return Math.max(0, (shown.size() + columns - 1) / columns - rows);
    }

    /** The choice under the pointer, or null. */
    private PhysicsConfig.Choice at(double mouseX, double mouseY) {
        int column = (int) Math.floor((mouseX - left) / CELL);
        int row = (int) Math.floor((mouseY - TOP) / CELL);
        if (column < 0 || column >= columns || row < 0 || row >= rows) {
            return null;
        }
        int index = (scroll + row) * columns + column;
        return index < shown.size() ? shown.get(index) : null;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        PhysicsConfig.Choice choice = button == 0 ? at(mouseX, mouseY) : null;
        if (choice == null) {
            return super.mouseClicked(mouseX, mouseY, button);
        }
        List<String> entries = new ArrayList<>(setting.entries());
        if (!entries.remove(choice.id())) {
            entries.add(choice.id());
        }
        setting.set(entries);
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        scroll = Math.max(0, Math.min(maxScroll(), scroll - (int) Math.signum(scrollY)));
        return true;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(font, title, width / 2, 14, 0xFFFFFF);
        List<? extends String> entries = setting.entries();
        PhysicsConfig.Choice hovered = at(mouseX, mouseY);
        for (int i = scroll * columns, cell = 0; i < shown.size() && cell < rows * columns; i++, cell++) {
            PhysicsConfig.Choice choice = shown.get(i);
            int x = left + cell % columns * CELL;
            int y = TOP + cell / columns * CELL;
            if (entries.contains(choice.id())) {
                graphics.fill(x, y, x + CELL, y + CELL, 0xFF3C8C3C);
            } else if (choice == hovered) {
                graphics.fill(x, y, x + CELL, y + CELL, 0x60FFFFFF);
            }
            ItemStack icon = choice.icon();
            graphics.renderItem(icon, x + 1, y + 1);
        }
        if (maxScroll() > 0) {
            int track = rows * CELL;
            int thumb = Math.max(8, track * rows / (rows + maxScroll()));
            int x = left + columns * CELL + 4;
            int y = TOP + (track - thumb) * scroll / maxScroll();
            graphics.fill(x, TOP, x + 4, TOP + track, 0x60000000);
            graphics.fill(x, y, x + 4, y + thumb, 0xFFC0C0C0);
        }
        if (hovered != null) {
            graphics.renderTooltip(font, hovered.icon().getHoverName(), mouseX, mouseY);
        }
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
