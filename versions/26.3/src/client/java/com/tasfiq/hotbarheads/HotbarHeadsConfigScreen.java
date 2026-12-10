package com.tasfiq.hotbarheads;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Responsive configuration screen exposed through Mod Menu. */
public final class HotbarHeadsConfigScreen extends Screen {
    private final Screen parent;
    private Button headButton;
    private Button ignButton;
    private Button hatButton;
    private Button backgroundButton;
    private Button inlineButton;
    private Button head3dButton;
    private int controlsTop;
    private int rowHeight;
    private int rowGap;
    private int contentLeft;
    private int contentWidth;
    private int valueStartRow;
    private int footerRow;
    private boolean compactLayout;

    public HotbarHeadsConfigScreen(Screen parent) {
        super(Component.literal("Hotbar Heads Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.clearWidgets();
        contentWidth = Math.max(1, Math.min(340, this.width - 20));
        contentLeft = Math.max(0, (this.width - contentWidth) / 2);
        compactLayout = this.width < 360;
        int toggleRows = compactLayout ? 6 : 3;
        valueStartRow = toggleRows;
        footerRow = valueStartRow + 3;
        int rowCount = footerRow + 1;
        rowGap = 3;
        rowHeight = Math.max(14, Math.min(20,
                (this.height - 36 - rowGap * (rowCount - 1)) / rowCount));
        int total = rowHeight * rowCount + rowGap * (rowCount - 1);
        controlsTop = Math.max(18, (this.height - total) / 2);

        int half = Math.max(1, (contentWidth - 6) / 2);
        if (compactLayout) {
            headButton = addRenderableWidget(toggleButton("Head", HotbarHeadsConfig.showHead,
                    () -> { HotbarHeadsConfig.showHead = !HotbarHeadsConfig.showHead; updateToggleLabels(); save(); }, contentLeft, rowY(0), contentWidth));
            ignButton = addRenderableWidget(toggleButton("IGN", HotbarHeadsConfig.showIgn,
                    () -> { HotbarHeadsConfig.showIgn = !HotbarHeadsConfig.showIgn; updateToggleLabels(); save(); }, contentLeft, rowY(1), contentWidth));
            hatButton = addRenderableWidget(toggleButton("Hat layer", HotbarHeadsConfig.showHatLayer,
                    () -> { HotbarHeadsConfig.showHatLayer = !HotbarHeadsConfig.showHatLayer; updateToggleLabels(); save(); }, contentLeft, rowY(2), contentWidth));
            backgroundButton = addRenderableWidget(toggleButton("Name BG", HotbarHeadsConfig.showNameBackground,
                    () -> { HotbarHeadsConfig.showNameBackground = !HotbarHeadsConfig.showNameBackground; updateToggleLabels(); save(); }, contentLeft, rowY(3), contentWidth));
            inlineButton = addRenderableWidget(toggleButton("Head beside name", HotbarHeadsConfig.inlineHead,
                    () -> { HotbarHeadsConfig.inlineHead = !HotbarHeadsConfig.inlineHead; updateToggleLabels(); save(); }, contentLeft, rowY(4), contentWidth));
            head3dButton = addRenderableWidget(toggleButton("3D head", HotbarHeadsConfig.head3d,
                    () -> { HotbarHeadsConfig.head3d = !HotbarHeadsConfig.head3d; updateToggleLabels(); save(); }, contentLeft, rowY(5), contentWidth));
        } else {
            headButton = addRenderableWidget(toggleButton("Head", HotbarHeadsConfig.showHead,
                    () -> { HotbarHeadsConfig.showHead = !HotbarHeadsConfig.showHead; updateToggleLabels(); save(); }, contentLeft, rowY(0), half));
            ignButton = addRenderableWidget(toggleButton("IGN", HotbarHeadsConfig.showIgn,
                    () -> { HotbarHeadsConfig.showIgn = !HotbarHeadsConfig.showIgn; updateToggleLabels(); save(); }, contentLeft + half + 6, rowY(0), half));
            hatButton = addRenderableWidget(toggleButton("Hat layer", HotbarHeadsConfig.showHatLayer,
                    () -> { HotbarHeadsConfig.showHatLayer = !HotbarHeadsConfig.showHatLayer; updateToggleLabels(); save(); }, contentLeft, rowY(1), half));
            backgroundButton = addRenderableWidget(toggleButton("Name BG", HotbarHeadsConfig.showNameBackground,
                    () -> { HotbarHeadsConfig.showNameBackground = !HotbarHeadsConfig.showNameBackground; updateToggleLabels(); save(); }, contentLeft + half + 6, rowY(1), half));
            inlineButton = addRenderableWidget(toggleButton("Head beside name", HotbarHeadsConfig.inlineHead,
                    () -> { HotbarHeadsConfig.inlineHead = !HotbarHeadsConfig.inlineHead; updateToggleLabels(); save(); }, contentLeft, rowY(2), half));
            head3dButton = addRenderableWidget(toggleButton("3D head", HotbarHeadsConfig.head3d,
                    () -> { HotbarHeadsConfig.head3d = !HotbarHeadsConfig.head3d; updateToggleLabels(); save(); }, contentLeft + half + 6, rowY(2), half));
        }

        addValueButtons(rowY(valueStartRow), 0);
        addValueButtons(rowY(valueStartRow + 1), 1);
        addValueButtons(rowY(valueStartRow + 2), 2);

        int footerY = rowY(footerRow);
        addRenderableWidget(Button.builder(Component.literal("Reset"), button -> {
            HotbarHeadsConfig.reset();
            updateToggleLabels();
        }).bounds(contentLeft, footerY, half, rowHeight).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
                .bounds(contentLeft + half + 6, footerY, half, rowHeight).build());
    }

    private Button toggleButton(String name, boolean enabled, Runnable action, int x, int y, int width) {
        return Button.builder(toggleText(name, enabled), button -> action.run())
                .bounds(x, y, width, rowHeight).build();
    }

    private static Component toggleText(String name, boolean enabled) {
        return Component.literal(name + ": " + (enabled ? "ON" : "OFF"));
    }

    private void updateToggleLabels() {
        if (headButton != null) headButton.setMessage(toggleText("Head", HotbarHeadsConfig.showHead));
        if (ignButton != null) ignButton.setMessage(toggleText("IGN", HotbarHeadsConfig.showIgn));
        if (hatButton != null) hatButton.setMessage(toggleText("Hat layer", HotbarHeadsConfig.showHatLayer));
        if (backgroundButton != null) backgroundButton.setMessage(toggleText("Name BG", HotbarHeadsConfig.showNameBackground));
        if (inlineButton != null) inlineButton.setMessage(toggleText("Head beside name", HotbarHeadsConfig.inlineHead));
        if (head3dButton != null) head3dButton.setMessage(toggleText("3D head", HotbarHeadsConfig.head3d));
    }

    private void addValueButtons(int y, int type) {
        int buttonWidth = Math.min(28, Math.max(18, contentWidth / 9));
        int inset = Math.min(8, Math.max(2, (contentWidth - 2 * buttonWidth) / 8));
        int leftButtonX = contentLeft + inset;
        int rightButtonX = contentLeft + contentWidth - inset - buttonWidth;
        addRenderableWidget(Button.builder(Component.literal("-"), button -> changeValue(type, -1))
                .bounds(leftButtonX, y, buttonWidth, rowHeight).build());
        addRenderableWidget(Button.builder(Component.literal("+"), button -> changeValue(type, 1))
                .bounds(rightButtonX, y, buttonWidth, rowHeight).build());
    }

    private void changeValue(int type, int direction) {
        switch (type) {
            case 0 -> HotbarHeadsConfig.headSize = clamp(HotbarHeadsConfig.headSize + direction * 2, 8, 32);
            case 1 -> HotbarHeadsConfig.gap = clamp(HotbarHeadsConfig.gap + direction, 0, 10);
            case 2 -> HotbarHeadsConfig.verticalOffset = clamp(HotbarHeadsConfig.verticalOffset + direction * 2, -32, 0);
            default -> { return; }
        }
        save();
    }

    private int rowY(int row) {
        return controlsTop + row * (rowHeight + rowGap);
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static void save() {
        HotbarHeadsConfig.save();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.centeredText(this.font, this.title, this.width / 2, Math.max(8, controlsTop - 18), 0xFFFFFFFF);
        drawValueLabel(graphics, "Head size: " + HotbarHeadsConfig.headSize + " px", valueStartRow);
        drawValueLabel(graphics, "Gap: " + HotbarHeadsConfig.gap + " px", valueStartRow + 1);
        drawValueLabel(graphics, "Vertical lift: " + HotbarHeadsConfig.verticalOffset + " px", valueStartRow + 2);
    }

    private void drawValueLabel(GuiGraphicsExtractor graphics, String label, int row) {
        graphics.centeredText(this.font, label, this.width / 2, rowY(row) + (rowHeight - 9) / 2, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(this.parent);
    }
}
