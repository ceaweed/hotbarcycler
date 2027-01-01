package com.example.hotbarcycler.screen;

import com.example.hotbarcycler.*;
import com.example.hotbarcycler.HudPart.Box;
import com.example.hotbarcycler.HudPart.Handle;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

public class HotbarCyclerConfigScreen extends Screen {
    private final Screen parent;
    private final HotbarCyclerConfig draft = HotbarCyclerConfig.get().copy();
    private HudPart selected = HudPart.COLUMN;
    private boolean options, bottom;
    private Handle handle, hover;
    private Box start;
    private double pressX, pressY;
    private int barY;
    private Button picker;

    public HotbarCyclerConfigScreen(Screen parent) {
        super(Component.literal("Hotbar Cycler"));
        this.parent = parent;
    }

    @Override public boolean isPauseScreen() { return false; }

    @Override public void onClose() {
        if (options) {
            options = false;
            rebuild();
        } else minecraft.gui.setScreen(parent);
    }

    private void rebuild() {
        setFocused(null);
        clearWidgets();
        init();
    }

    private Button button(String label, int x, int y, int w, Runnable action) {
        return addRenderableWidget(Button.builder(Component.literal(label), b -> action.run())
                .bounds(x, y, w, 20).build());
    }

    @Override protected void init() {
        start = null;
        int cx = width / 2;
        if (options) {
            settings(cx, height / 2 - 78);
            return;
        }
        barY = bottom ? height - 61 : 4;
        int x = cx - 153, y = barY;
        picker = button(selected.label, x, y, 80, () -> {
            HudPart[] parts = HudPart.values();
            select(parts[(selected.ordinal() + 1) % parts.length]);
        });
        button("Options", x + 82, y, 56, () -> { options = true; rebuild(); });
        button("Reset", x + 140, y, 46, this::resetPlacement);
        button("Save", x + 188, y, 54, () -> { draft.apply(); onClose(); });
        button("Cancel", x + 244, y, 62, this::onClose);
        y += 22;
        button("Left", x, y, 34, () -> move(-1, 0));
        button("Right", x + 36, y, 36, () -> move(1, 0));
        button("Up", x + 74, y, 30, () -> move(0, -1));
        button("Down", x + 106, y, 36, () -> move(0, 1));
        button("-", x + 144, y, 22, () -> zoom(-1));
        button("+", x + 208, y, 22, () -> zoom(1));
        button(bottom ? "Bar: Top" : "Bar: Base", x + 232, y, 74, () -> { bottom = !bottom; rebuild(); });
    }

    private void select(HudPart part) {
        selected = part;
        picker.setMessage(Component.literal(part.label));
    }

    private void resetPlacement() {
        Box b = selected.box(new HotbarCyclerConfig(), width, height);
        selected.place(draft, width, height, b.x(), b.y(), 1, 1);
    }

    private void step(String label, int y, IntSupplier get, IntConsumer set, int min, int max, int delta) {
        int x = width / 2 - 112;
        Button value = button(label + ": " + get.getAsInt(), x + 26, y, 172, () -> {});
        value.active = false;
        for (int sign : new int[]{-1, 1}) {
            button(sign < 0 ? "-" : "+", sign < 0 ? x : x + 200, y, 24, () -> {
                set.accept(Math.max(min, Math.min(max, get.getAsInt() + delta * sign)));
                value.setMessage(Component.literal(label + ": " + get.getAsInt()));
            });
        }
    }

    private void toggle(String label, int y, java.util.function.BooleanSupplier get, Runnable flip) {
        java.util.function.Supplier<Component> msg = () -> Component.literal(label + (get.getAsBoolean() ? ": On" : ": Off"));
        addRenderableWidget(Button.builder(msg.get(), b -> {
            flip.run();
            b.setMessage(msg.get());
        }).bounds(width / 2 - 112, y, 224, 20).build());
    }

    private void settings(int cx, int y) {
        var c = draft;
        switch (selected) {
            case COLUMN -> {
                toggle("Show on join", y, () -> c.showColumnPreview, () -> c.showColumnPreview = !c.showColumnPreview);
                toggle("Show empty columns", y + 24, () -> c.showEmptyColumns, () -> c.showEmptyColumns = !c.showEmptyColumns);
                step("Slot width", y + 48, () -> c.columnPreviewSlotWidth, n -> c.columnPreviewSlotWidth = n, 16, 128, 1);
                step("Slot height", y + 72, () -> c.columnPreviewSlotHeight, n -> c.columnPreviewSlotHeight = n, 16, 128, 1);
                step("Opacity / 255", y + 96, () -> c.columnPreviewAlpha, n -> c.columnPreviewAlpha = n, 0, 255, 15);
            }
            case ROW -> {
                toggle("Show on join", y, () -> c.showRowIndicator, () -> c.showRowIndicator = !c.showRowIndicator);
                step("Square width", y + 24, () -> c.rowIndicatorSquareW, n -> c.rowIndicatorSquareW = n, 1, 64, 1);
                step("Square height", y + 48, () -> c.rowIndicatorSquareH, n -> c.rowIndicatorSquareH = n, 1, 64, 1);
            }
            case INVENTORY -> {
                step("Slot size", y, () -> c.inventoryOverlaySlotSize, n -> c.inventoryOverlaySlotSize = n, 16, 128, 1);
                step("Visible columns", y + 24, () -> c.inventoryOverlaySlotsPerRow, n -> c.inventoryOverlaySlotsPerRow = n, 1, 9, 1);
                step("Hotbar gap", y + 48, () -> c.inventoryOverlayHotbarPadding, n -> c.inventoryOverlayHotbarPadding = n, 0, 128, 1);
                step("Opacity / 255", y + 72, () -> c.inventoryOverlayAlpha, n -> c.inventoryOverlayAlpha = n, 0, 255, 15);
            }
        }
        button("Back to layout", cx - 112, y + 132, 224, this::onClose);
    }

    private Box box(HudPart p) { return p.box(draft, width, height); }

    private void move(int dx, int dy) {
        Box b = box(selected);
        selected.place(draft, width, height, b.x() + dx, b.y() + dy, b.sx(), b.sy());
    }

    private void zoom(int direction) {
        Box b = box(selected);
        selected.zoom(draft, width, height, b, 1 + direction * .05 / Math.max(b.sx(), b.sy()));
    }

    private HudPart hit(double x, double y) {
        if (box(selected).contains(x, y)) return selected;
        for (HudPart p : HudPart.values()) if (box(p).contains(x, y)) return p;
        return null;
    }

    private boolean overBar(double x, double y) {
        return Math.abs(x - width / 2) <= 156 && y >= barY - 3 && y < barY + 58;
    }

    @Override public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent click, boolean doubled) {
        double x = click.x(), y = click.y();
        int button = click.button();
        if (!options && button == 0 && !overBar(x, y)) {
            HudPart p = hit(x, y);
            if (p != null) {
                select(p);
                start = box(p);
                handle = start.handle(x, y);
                pressX = x;
                pressY = y;
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override public boolean mouseDragged(net.minecraft.client.input.MouseButtonEvent click, double dx, double dy) {
        double x = click.x(), y = click.y();
        int button = click.button();
        if (start == null || button != 0) return super.mouseDragged(click, dx, dy);
        double mx = x - pressX, my = y - pressY;
        selected.drag(draft, width, height, start, handle, mx, my);
        return true;
    }

    @Override public boolean mouseReleased(net.minecraft.client.input.MouseButtonEvent click) {
        double x = click.x(), y = click.y();
        int button = click.button();
        if (start != null && button == 0) { start = null; return true; }
        return super.mouseReleased(click);
    }

    @Override public boolean mouseScrolled(double x, double y, double horizontal, double amount) {
        if (options || start != null || amount == 0 || overBar(x, y)) return false;
        HudPart p = hit(x, y);
        if (p == null) return false;
        select(p);
        zoom(amount > 0 ? 1 : -1);
        return true;
    }

    @Override public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float delta) {}

    @Override public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        g.fill(0, 0, width, height, options ? 0xDF11151D : 0x5511151D);
        int cx = width / 2;
        if (options) {
            text(g, selected.label + " options", cx, height / 2 - 98, 0xFFFFDC73);
        } else {
            if (minecraft.player == null) {
                for (int i = 0; i < 9; i++)
                    HudRenderer.outline(g, cx - 90 + 20 * i, height - 21, 20, 20, 0x88999999);
            }
            hover = start != null ? handle : !overBar(mx, my) && box(selected).contains(mx, my)
                    ? box(selected).handle(mx, my) : null;
            for (HudPart p : HudPart.values()) if (p != selected) drawPart(g, p, 0x998CCBFF);
            drawPart(g, selected, 0xFFFFDC73);
            if (start == null) {
                g.fill(cx - 156, barY - 3, cx + 156, barY + 58, 0xEB11151D);
                text(g, Math.round(Math.max(box(selected).sx(), box(selected).sy()) * 100) + "%", cx + 34, barY + 28, 0xFFFFDC73);
                text(g, "Move: center   Axis: edge   Scale: corner / wheel", cx, barY + 46, 0xFFFFFFFF);
            } else return;
        }
        super.extractRenderState(g, mx, my, delta);
    }

    private void text(GuiGraphicsExtractor g, String message, int x, int y, int color) {
        g.centeredText(font, Component.literal(message), x, y, color);
    }

    private void drawPart(GuiGraphicsExtractor g, HudPart p, int color) {
        Box b = box(p);
        HudRenderer.draw(g, minecraft, draft, p, b, true);
        int right = b.x() + b.w(), base = b.y() + b.h();
        HudRenderer.outline(g, b.x() - 1, b.y() - 1, b.w() + 2, b.h() + 2, color);
        if (p != selected) return;
        int x = b.x(), y = b.y();
        int midX = x + b.w() / 2, midY = y + b.h() / 2;
        int hot = 0xFF61F7EA;
        for (Handle h : Handle.values()) {
            if (h == Handle.MOVE) continue;
            int px = h.dx < 0 ? x : h.dx > 0 ? right - 1 : midX;
            int py = h.dy < 0 ? y : h.dy > 0 ? base - 1 : midY;
            if (h == hover) {
                if (h.dx != 0) g.fill(px - 1, y, px + 2, base, hot);
                if (h.dy != 0) g.fill(x, py - 1, right, py + 2, hot);
            }
            int r = b.w() < 10 || b.h() < 10 ? 0 : 1;
            g.fill(px - r, py - r, px + r + 1, py + r + 1, h == hover ? hot : color);
        }
    }
}
