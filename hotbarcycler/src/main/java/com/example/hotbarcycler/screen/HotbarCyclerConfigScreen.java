package com.example.hotbarcycler.screen;

import com.example.hotbarcycler.*;
import com.example.hotbarcycler.HudPart.Box;
import com.example.hotbarcycler.HudPart.Handle;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import java.util.function.IntConsumer;

public class HotbarCyclerConfigScreen extends Screen {
    private final Screen parent;
    private HotbarCyclerConfig draft = HotbarCyclerConfig.get().copy();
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
            settings(cx);
            return;
        }
        barY = bottom ? height - 61 : 4;
        int x = cx - 153, y = barY;
        picker = button(selected.label, x, y, 62, () -> {
            HudPart[] parts = HudPart.values();
            select(parts[(selected.ordinal() + 1) % parts.length]);
        });
        button("Options", x + 64, y, 48, () -> open(group, Math.min(page, pages() - 1)));
        button("Reset", x + 114, y, 37, () -> { remember(); resetPlacement(); });
        button("Undo", x + 153, y, 31, () -> history(false));
        button("Redo", x + 186, y, 32, () -> history(true));
        button("Save", x + 220, y, 36, () -> { draft.apply(); onClose(); });
        button("Cancel", x + 258, y, 48, this::onClose);
        y += 22;
        button("Left", x, y, 34, () -> move(-1, 0));
        button("Right", x + 36, y, 36, () -> move(1, 0));
        button("Up", x + 74, y, 30, () -> move(0, -1));
        button("Down", x + 106, y, 36, () -> move(0, 1));
        button("-", x + 144, y, 22, () -> zoom(-1));
        button("+", x + 208, y, 22, () -> zoom(1));
        button(bottom ? "Bar: Top" : "Bar: Bottom", x + 232, y, 74, () -> { bottom = !bottom; rebuild(); });
    }

    private void select(HudPart part) {
        if (selected != part) { group = 0; page = 0; }
        selected = part;
        picker.setMessage(Component.literal(part.label));
    }

    private void resetPlacement() {
        selected.anchor(draft, HotbarCyclerConfig.Anchor.DEFAULT);
        Box b = selected.box(new HotbarCyclerConfig(), width, height);
        selected.place(draft, width, height, b.x(), b.y(), 1, 1);
    }

    private static final String[] GROUPS = {"Preview", "Layout", "Cycling", "Gamepad"};
    private int group, page, focusRow;
    private String heading, hint, detail;
    private final java.util.List<Runnable> left = new java.util.ArrayList<>(), right = new java.util.ArrayList<>();
    private final java.util.Deque<HotbarCyclerConfig> past = new java.util.ArrayDeque<>(), future = new java.util.ArrayDeque<>();

    private void remember() {
        if (past.size() == 40) past.removeFirst();
        past.addLast(draft.copy());
        future.clear();
    }

    private void history(boolean redo) {
        var from = redo ? future : past;
        if (from.isEmpty()) return;
        (redo ? past : future).addLast(draft);
        draft = from.removeLast();
        rebuild();
    }

    private void open(int tab, int index) {
        options = true;
        group = tab;
        page = index;
        focusRow = 0;
        rebuild();
    }

    private int pages() {
        return switch (group) {
            case 0 -> selected == HudPart.INVENTORY ? 5 : 3;
            case 1 -> 3;
            case 2 -> 3;
            default -> 2;
        };
    }

    private void describe(String title, String first, String second) {
        heading = title;
        hint = first;
        detail = second;
    }

    private void row(String label, Runnable less, Runnable more) {
        int n = right.size(), x = width / 2 - 138, y = height / 2 - 58 + 24 * n;
        Runnable prev = () -> { remember(); less.run(); rebuild(); };
        Runnable next = () -> { remember(); more.run(); rebuild(); };
        left.add(prev);
        right.add(next);
        button("<", x, y, 24, prev);
        button(label, x + 26, y, 224, next);
        button(">", x + 252, y, 24, next);
    }

    private void flag(String label, boolean value, Runnable action) {
        row(label + (value ? ": On" : ": Off"), action, action);
    }

    private void number(String label, int value, int min, int max, int step, String unit, IntConsumer setter) {
        row(label + ": " + value + unit, () -> setter.accept(Math.max(min, value - step)),
                () -> setter.accept(Math.min(max, value + step)));
    }

    private void choice(String label, int index, String[] names, IntConsumer setter) {
        row(label + ": " + names[Math.floorMod(index, names.length)],
                () -> setter.accept(Math.floorMod(index - 1, names.length)),
                () -> setter.accept(Math.floorMod(index + 1, names.length)));
    }

    private void settings(int cx) {
        int cy = height / 2;
        left.clear();
        right.clear();
        for (int n = 0; n < GROUPS.length; n++) {
            int tab = n;
            button(GROUPS[n], cx - 150 + n * 76, cy - 100, 72, () -> open(tab, 0));
        }
        var c = draft;
        if (group == 0) previewOptions(c);
        if (group == 1 && page == 0) {
            describe("Position and alignment", "Anchors keep the same offset after resizing.",
                    "Snap applies to dragging. Buttons move one pixel.");
            choice("Anchor", selected.anchor(c).ordinal(), new String[]{"Original","Top left","Top right","Bottom left","Bottom right","Center","Hotbar"}, n -> {
                Box b = box(selected);
                selected.anchor(c, HotbarCyclerConfig.Anchor.values()[n]);
                selected.place(c, width, height, b.x(), b.y(), b.sx(), b.sy());
            });
            flag("Show guides", c.guides, () -> c.guides = !c.guides);
            flag("Snap to grid", c.snap, () -> c.snap = !c.snap);
            number("Grid spacing", c.grid, 2, 16, 2, " px", n -> c.grid = n);
        }
        if (group == 1 && page == 1) {
            describe("Layout presets", "Presets reposition all three previews.",
                    "Return to the layout to preview or undo.");
            for (int i = 0; i < 4; i++) {
                int id = i;
                row(new String[]{"Classic", "Minimal", "Wide margins", "Controller"}[i], () -> preset(id), () -> preset(id));
            }

        }
        if (group == 1 && page == 2) {
            describe("Custom layout", "Store your layout before trying a preset.",
                    "Save in the editor to keep your changes.");
            Runnable store = () -> c.custom = c.layout();
            row(c.custom == null ? "Store current layout" : "Replace stored layout", store, store);
            if (c.custom != null) {
                Runnable restore = () -> c.custom.restore(c);
                row("Load stored layout", restore, restore);
            }
        }
        if (group == 2 && page == 0) {
            describe("Cycling behavior", "Skip empty rows or empty slots in one column.",
                    "Bind direct row keys in Minecraft Controls.");
            flag("Skip empty rows", c.skipEmptyRows, () -> c.skipEmptyRows = !c.skipEmptyRows);
            flag("Skip empty slots", c.skipEmptySlots, () -> c.skipEmptySlots = !c.skipEmptySlots);
        }
        if (group == 2 && page == 2) {
            describe("Feedback", "A click and a small lift can confirm a swap.",
                    "Fading applies to timed preview panels.");
            flag("Fade panel edges", c.fade, () -> c.fade = !c.fade);
            flag("Play a click", c.clickSound, () -> c.clickSound = !c.clickSound);
            flag("Animate previews", c.animate, () -> c.animate = !c.animate);
        }
        if (group == 2 && page == 1) {
            describe("Locked hotbar slots", "Locked slots stay put during row changes.",
                    "You can still cycle that column by itself.");
            for (int i = 0; i < 9; i++) {
                int id = i;
                Runnable flip = () -> { remember(); c.locked ^= 1 << id; rebuild(); };
                left.add(flip);
                right.add(flip);
                button((i + 1) + (c.locked(i) ? "  Fixed" : "  Free"), cx - 138 + i % 3 * 93,
                        cy - 54 + i / 3 * 28, 90, flip);
            }
        }
        if (group == 3 && page == 1) {
            describe("Gamepad shortcuts", "Hold the modifier with a face button.",
                    "Bottom: inventory   Left: column   Top: row");
            choice("Modifier", c.modifierButton, new String[]{"Left stick","Left bumper","Back"}, n -> c.modifierButton = n);
            choice("Wheel button", c.wheelButton, new String[]{"Right stick","Right bumper"}, n -> c.wheelButton = n);
            flag("Preview shortcuts", c.padPreviews, () -> c.padPreviews = !c.padPreviews);
        }
        if (group == 3 && page == 0) {
            describe("Controller", "Hold the modifier and use the D-pad.",
                    "Hold the wheel button and tilt the right stick.");
            flag("Gamepad controls", c.controller, () -> c.controller = !c.controller);
            flag("Modifier + D-pad", c.modifier, () -> c.modifier = !c.modifier);
            flag("Row wheel", c.wheel, () -> c.wheel = !c.wheel);
            choice("Hints", c.promptStyle, new String[]{"Xbox","PlayStation","Nintendo","Off"}, n -> c.promptStyle = n);
        }
        focusRow = Math.min(focusRow, right.size() - 1);
        if (pages() > 1) {
            button("Previous", cx - 138, cy + 72, 74, () -> open(group, Math.floorMod(page - 1, pages())));
            button("Next", cx + 64, cy + 72, 74, () -> open(group, (page + 1) % pages()));
        }
        button("Back to layout", cx - 62, cy + 72, 124, this::onClose);
    }

    private void previewOptions(HotbarCyclerConfig c) {
        boolean col = selected == HudPart.COLUMN, row = selected == HudPart.ROW;
        if (page == pages() - 1) {
            describe(selected.label + " opacity", row ? "Adjust the solid part of the active marker." : "Lower settings show gaps through the icon.",
                    "Zero hides the " + (row ? "fill." : "item and its count."));
            if (row) number("Active fill", c.rowFill, 0, 100, 5, "%", n -> c.rowFill = n);
            else number("Item coverage", col ? c.columnItems : c.inventoryItems, 0, 100, 25, "%", n -> {
                if (col) c.columnItems = n; else c.inventoryItems = n;
            });
            if (!col && !row) flag("Hide after swap (Toggle)", c.autoHide, () -> c.autoHide = !c.autoHide);
        } else if (page == 0) {
            String[] modes = {"Toggle", "Always", "Hold", "After cycling", "Hidden"};
            int mode = c.mode(selected).ordinal();
            describe(selected.label + " visibility", new String[]{"Press the preview key to show or hide it.",
                    "Shown throughout gameplay.", "Hold the preview key to see it.",
                    "Shown briefly after cycling or pressing its key.", "Only shown while editing."}[mode],
                    "Set preview keys under Controls > Key Binds.");
            choice("Show", mode, modes, n -> {
                var m = HotbarCyclerConfig.Mode.values()[n];
                if (col) c.columnMode = m; else if (row) c.rowMode = m; else c.inventoryMode = m;
            });
            if (mode == 0) flag("Visible on join", c.initial(selected), () -> {
                if (col) c.showColumnPreview = !c.showColumnPreview;
                else if (row) c.showRowIndicator = !c.showRowIndicator;
                else c.showInventoryOnJoin = !c.showInventoryOnJoin;
            });
            if (mode == 3) {
                number("Time for all previews", c.duration, 1, 15, 1, " s", n -> c.duration = n);
            }
            if (col) flag("Keep empty preview", c.showEmptyColumns, () -> c.showEmptyColumns = !c.showEmptyColumns);
            if (col || row) flag("Vertical layout", col ? c.verticalColumn : !c.horizontalRow,
                    () -> { if (col) c.verticalColumn = !c.verticalColumn; else c.horizontalRow = !c.horizontalRow; });
            else number("Visible columns", c.inventoryOverlaySlotsPerRow, 1, 9, 1, "", n -> c.inventoryOverlaySlotsPerRow = n);
        } else if (page == 1) {
            describe(selected.label + " appearance", "Drag an edge in the layout to resize one axis.",
                    "Drag a corner to keep the same proportions.");
            if (col || row) {
                number("Cell width", selected.slotWidth(c), row ? 1 : 16, 96, 1, " px", n -> {
                    if (col) c.columnPreviewSlotWidth = n; else c.rowIndicatorSquareW = n;
                });
                number("Cell height", selected.slotHeight(c), row ? 1 : 16, 96, 1, " px", n -> {
                    if (col) c.columnPreviewSlotHeight = n; else c.rowIndicatorSquareH = n;
                });
            } else {
                number("Slot size", c.inventoryOverlaySlotSize, 16, 96, 1, " px", n -> c.inventoryOverlaySlotSize = n);
                number("Hotbar gap", c.inventoryOverlayHotbarPadding, 0, 64, 2, " px", n -> c.inventoryOverlayHotbarPadding = n);
            }
            if (!row) number("Background", Math.round((col ? c.columnPreviewAlpha : c.inventoryOverlayAlpha) * 100 / 255f), 0, 100, 5, "%", n -> {
                int alpha = Math.round(n * 255 / 100f);
                if (col) c.columnPreviewAlpha = alpha; else c.inventoryOverlayAlpha = alpha;
            });
            number("Border opacity", col ? c.columnBorder : row ? c.rowBorder : c.inventoryBorder, 0, 100, 5, "%", n -> {
                if (col) c.columnBorder = n; else if (row) c.rowBorder = n; else c.inventoryBorder = n;
            });
        } else if (page == 2) {
            describe("Inventory details", "Row and column highlights use the accent color.",
                    "Item details use the selected hotbar stack.");
            flag("Highlight column", c.highlightColumn, () -> c.highlightColumn = !c.highlightColumn);
            flag("Highlight next row", c.highlightNext, () -> c.highlightNext = !c.highlightNext);
            flag("Armor and offhand", c.equipment, () -> c.equipment = !c.equipment);
            flag("Item count and durability", c.totals, () -> c.totals = !c.totals);
        } else {
            describe("Inventory style", "The accent also colors the active row marker.",
                    "Textured slots use your resource pack.");
            choice("Accent", c.accent, new String[]{"Blue","Gold","Mint","Pink","White"}, n -> c.accent = n);
            number("Slot spacing", c.gap, 0, 12, 1, " px", n -> c.gap = n);
            choice("Slot style", c.textureSlots ? 2 : c.vanillaStyle ? 1 : 0, new String[]{"Plain","Gray","Textured"}, n -> {
                c.vanillaStyle = n == 1;
                c.textureSlots = n == 2;
            });
        }
    }

    private void preset(int id) {
        var c = draft;
        new HotbarCyclerConfig().layout().restore(c);
        c.verticalColumn = id == 1 || id == 3;
        c.horizontalRow = id == 1;
        for (HudPart p : HudPart.values()) {
            p.anchor(c, HotbarCyclerConfig.Anchor.DEFAULT);
            Box b = p.box(new HotbarCyclerConfig(), width, height);
            float size = id == 1 ? .8f : 1;
            int x = b.x(), y = b.y();
            if (id == 1) {
                x = p == HudPart.INVENTORY ? (width - Math.round(p.baseWidth(c) * size)) / 2 : p == HudPart.COLUMN ? width - 26 : 8;
                y = p == HudPart.INVENTORY ? (height - Math.round(p.baseHeight(c) * size)) / 2 : height - 8 - Math.round(p.baseHeight(c) * size);
            }
            if (id == 2 && p != HudPart.INVENTORY) {
                x = p == HudPart.COLUMN ? width - 16 - p.baseWidth(c) : 16;
                y = height - 50 - p.baseHeight(c);
            }
            if (id == 3) {
                size = 1.25f;
                p.anchor(c, p == HudPart.INVENTORY ? HotbarCyclerConfig.Anchor.CENTER : HotbarCyclerConfig.Anchor.HOTBAR);
                x = (width - Math.round(p.baseWidth(c) * size)) / 2;
                y = (height - Math.round(p.baseHeight(c) * size)) / 2;
                if (p != HudPart.INVENTORY) {
                    x = p == HudPart.COLUMN ? width / 2 + 99 : width / 2 - 99 - Math.round(p.baseWidth(c) * size);
                    y = height - 10 - Math.round(p.baseHeight(c) * size);
                }
            }
            p.place(c, width, height, x, y, size, size);
        }
    }

    public void controllerTick(boolean focused) {
        Pad.poll(focused && (draft.controller || HotbarCyclerConfig.get().controller));
        if (!Pad.connected() || start != null) return;
        if (Pad.pressed(Pad.B)) { onClose(); return; }
        if (options) {
            if (Pad.pressed(Pad.LB)) open((group + 3) % 4, 0);
            else if (Pad.pressed(Pad.RB)) open((group + 1) % 4, 0);
            else if (Pad.pressed(Pad.Y)) open(group, (page + 1) % pages());
            else if (Pad.pressed(Pad.UP)) focusRow = Math.floorMod(focusRow - 1, right.size());
            else if (Pad.pressed(Pad.DOWN)) focusRow = (focusRow + 1) % right.size();
            else if (Pad.pressed(Pad.LEFT)) left.get(focusRow).run();
            else if (Pad.pressed(Pad.RIGHT) || Pad.pressed(Pad.A)) right.get(focusRow).run();
            return;
        }
        if (Pad.pressed(Pad.START)) { draft.apply(); onClose(); return; }
        if (Pad.pressed(Pad.X)) { open(group, Math.min(page, pages() - 1)); return; }
        if (Pad.pressed(Pad.Y)) { history(Pad.down(Pad.BACK)); return; }
        if (Pad.pressed(Pad.LB)) select(HudPart.values()[(selected.ordinal() + 2) % 3]);
        if (Pad.pressed(Pad.RB)) select(HudPart.values()[(selected.ordinal() + 1) % 3]);
        if (Pad.repeating(Pad.UP)) move(0, -1);
        if (Pad.repeating(Pad.DOWN)) move(0, 1);
        if (Pad.repeating(Pad.LEFT)) move(-1, 0);
        if (Pad.repeating(Pad.RIGHT)) move(1, 0);
        if (Pad.repeating(Pad.LT)) zoom(-1);
        if (Pad.repeating(Pad.RT)) zoom(1);
    }

    private String padHint() {
        return switch (draft.promptStyle) {
            case 1 -> options ? "L1/R1: tab   Triangle: page   Circle: back" : "L1/R1: select  L2/R2: scale  Square: options";
            case 2 -> options ? "L/R: tab   X: page   A: back" : "L/R: select   ZL/ZR: scale   Y: options";
            default -> options ? "LB/RB: tab   Y: page   B: back" : "LB/RB: select  LT/RT: scale  X: options";
        };
    }

    private boolean padHints() { return draft.controller && Pad.connected() && draft.promptStyle != 3; }

    private void instructions(GuiGraphicsExtractor g, int cx) {
        int cy = height / 2;
        text(g, "Hotbar Cycler   /   " + selected.label, cx, cy - 114, 0xFFFFFFFF);
        g.fill(cx - 150 + group * 76, cy - 79, cx - 78 + group * 76, cy - 77, 0xFFFFDC73);
        text(g, heading + (pages() > 1 ? "   " + (page + 1) + "/" + pages() : ""), cx, cy - 72, 0xFFFFDC73);
        text(g, hint, cx, cy + 43, 0xFFFFFFFF);
        text(g, detail, cx, cy + 55, 0xFFE0E6EC);
        if (draft.controller && Pad.connected()) {
            boolean locks = group == 2 && page == 1;
            int x = locks ? cx - 138 + focusRow % 3 * 93 : cx - 138;
            int y = locks ? cy - 54 + focusRow / 3 * 28 : cy - 58 + focusRow * 24;
            HudRenderer.outline(g, x - 2, y - 2, locks ? 94 : 280, 24, 0xFF61F7EA);
        }
        String note = group == 3 && draft.controller && !Pad.connected() ? "No mapped gamepad detected"
                : padHints() ? padHint() : "Changes apply when you save the layout.";
        text(g, note, cx, cy + 101, 0xFFDBE8F5);
    }

    private void guides(GuiGraphicsExtractor g) {
        if (!draft.guides || start == null) return;
        int color = 0x88A3F5EA;
        g.fill(width / 2, 0, width / 2 + 1, height, color);
        g.fill(0, height / 2, width, height / 2 + 1, color);
        for (int offset : new int[]{-91,91}) g.fill(width / 2 + offset, 0, width / 2 + offset + 1, height, color);
        g.fill(0, height - 22, width, height - 21, color);
    }

    private Box box(HudPart p) { return p.box(draft, width, height); }

    private void move(int dx, int dy) {
        remember();
        Box b = box(selected);
        selected.place(draft, width, height, b.x() + dx, b.y() + dy, b.sx(), b.sy());
    }

    private void zoom(int direction) {
        remember();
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
                remember();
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
        g.fill(0, 0, width, height, options ? 0xF411151D : 0x5511151D);
        int cx = width / 2;
        if (options) {
            if (group == 0 && width >= 520) {
                int limit = width / 2 - 170;
                float scale = Math.min(1f, Math.min((float) limit / selected.baseWidth(draft),
                        (float) (height - 24) / selected.baseHeight(draft)));
                int w = Math.round(scale * selected.baseWidth(draft));
                int h = Math.round(scale * selected.baseHeight(draft));
                HudRenderer.draw(g, minecraft, draft, selected,
                        new Box((limit - w) / 2 + 4, (height - h) / 2, w, h, scale, scale), true);
            }
            instructions(g, cx);
        } else {
            if (minecraft.player == null) {
                for (int i = 0; i < 9; i++)
                    HudRenderer.outline(g, cx - 90 + 20 * i, height - 21, 20, 20, 0x88999999);
            }
            guides(g);
            hover = start != null ? handle : !overBar(mx, my) && box(selected).contains(mx, my)
                    ? box(selected).handle(mx, my) : null;
            for (HudPart p : HudPart.values()) if (p != selected) drawPart(g, p, !overBar(mx, my) && hit(mx, my) == p ? 0xFF61F7EA : 0x998CCBFF);
            drawPart(g, selected, 0xFFFFDC73);
            if (start == null) {
                g.fill(cx - 156, barY - 3, cx + 156, barY + 58, 0xEB11151D);
                text(g, Math.round(Math.max(box(selected).sx(), box(selected).sy()) * 100) + "%", cx + 34, barY + 28, 0xFFFFDC73);
                text(g, padHints() ? padHint() : "Center: move   Edge: stretch   Corner: scale", cx, barY + 46, 0xFFFFFFFF);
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
