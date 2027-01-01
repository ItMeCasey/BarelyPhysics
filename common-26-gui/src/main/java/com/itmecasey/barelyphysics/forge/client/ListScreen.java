package com.itmecasey.barelyphysics.forge.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** Adds and removes the ids and tags of one list setting. */
final class ListScreen extends Screen {
    private final Screen parent;
    private final PhysicsConfig.ListSetting setting;
    private Entries list;
    private EditBox input;
    private Button add;
    private Button remove;

    ListScreen(Screen parent, PhysicsConfig.ListSetting setting, Component title) {
        super(title);
        this.parent = parent;
        this.setting = setting;
    }

    @Override
    protected void init() {
        int x = width / 2 - 150;
        String typed = input == null ? "" : input.getValue();
        list = addRenderableWidget(new Entries(minecraft, width, height - 104, 40));
        input = addRenderableWidget(new EditBox(font, x, height - 56, 192, 20, Component.translatable("barelyphysics.config.entry")));
        input.setMaxLength(256);
        add = addRenderableWidget(Button.builder(Component.translatable("barelyphysics.config.add"), button -> add()).bounds(x + 196, height - 56, 50, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("barelyphysics.config.pick"),
                button -> Compat.setScreen(new PickerScreen(this, setting, title))).bounds(x + 250, height - 56, 50, 20).build());
        remove = addRenderableWidget(Button.builder(Component.translatable("barelyphysics.config.remove"), button -> remove())
                .bounds(x, height - 30, 148, 20).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose()).bounds(x + 152, height - 30, 148, 20).build());
        input.setResponder(text -> update());
        input.setValue(typed);
        list.fill();
        update();
    }

    /** The typed entry in its saved form, or null if it is not one this list can take. */
    private String typed() {
        String text = input.getValue().trim();
        boolean tag = text.startsWith("#");
        Identifier id = text.isEmpty() ? null : Identifier.tryParse(tag ? text.substring(1) : text);
        if (id == null || id.getPath().isEmpty() || !tag && !setting.exists(id)) {
            return null;
        }
        return tag ? "#" + id : id.toString();
    }

    private void update() {
        String entry = typed();
        add.active = entry != null && !setting.contains(entry);
        input.setTextColor(entry == null && !input.getValue().isBlank() ? 0xFFFF5555 : 0xFFE0E0E0);
        remove.active = list.getSelected() != null;
    }

    private void add() {
        List<String> entries = new ArrayList<>(setting.entries());
        entries.add(typed());
        setting.set(entries);
        input.setValue("");
        list.fill();
        update();
    }

    private void remove() {
        Entries.Row row = list.getSelected();
        if (row == null) {
            return;
        }
        List<String> entries = new ArrayList<>(setting.entries());
        entries.remove(row.text);
        setting.set(entries);
        list.fill();
        update();
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        // 257 and 335 are the two Enter keys.
        if ((key == 257 || key == 335) && input.isFocused() && add.active) {
            add();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.centeredText(font, title, width / 2, 16, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        Compat.setScreen(parent);
    }

    private final class Entries extends ObjectSelectionList<Entries.Row> {
        Entries(Minecraft minecraft, int width, int height, int top) {
            super(minecraft, width, height, top, 14);
        }

        // Both mouse and keyboard selection come through here.
        @Override
        public void setSelected(Row row) {
            super.setSelected(row);
            if (remove != null) {
                update();
            }
        }

        void fill() {
            setSelected(null);
            clearEntries();
            setting.entries().forEach(text -> addEntry(new Row(text)));
            setScrollAmount(scrollAmount());
        }

        private final class Row extends ObjectSelectionList.Entry<Row> {
            private final String text;

            Row(String text) {
                this.text = text;
            }

            @Override
            public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float partialTick) {
                graphics.text(font, text, getContentX() + 4, getContentY() + 1, 0xFFFFFFFF);
            }

            @Override
            public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
                Entries.this.setSelected(this);
                return true;
            }

            @Override
            public Component getNarration() {
                return Component.literal(text);
            }
        }
    }
}
