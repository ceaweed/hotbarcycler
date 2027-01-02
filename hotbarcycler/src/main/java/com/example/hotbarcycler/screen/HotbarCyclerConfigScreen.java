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
    private boolean options = true, bottom;
    private Handle hover;
    private final HudDrag drag = new HudDrag();
    private int barY;
    private Button picker;

    public HotbarCyclerConfigScreen(Screen parent) {
        super(Component.literal("Hotbar Cycler"));
        this.parent = parent;
    }

    @Override public boolean isPauseScreen() { return false; }

    @Override public void onClose() {
        if (!options || group >= 0) home();
        else minecraft.gui.setScreen(parent);
    }

    private void save() {
        draft.apply();
        minecraft.gui.setScreen(parent);
    }

    private void home() { open(-1, 0); }

    private void arrange() {
        options = false;
        rebuild();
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
        drag.cancel();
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
        button("Menu", x + 64, y, 48, () -> home());
        button("Reset", x + 114, y, 37, () -> { remember(); resetPlacement(); });
        button("Undo", x + 153, y, 31, () -> history(false));
        button("Redo", x + 186, y, 32, () -> history(true));
        button("Save", x + 220, y, 36, this::save);
        button("Cancel", x + 258, y, 48, () -> minecraft.gui.setScreen(parent));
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


    private int group = -1, page, focusRow;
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

    private String[] tabs() {
        return switch (group) {
            case 0 -> selected == HudPart.INVENTORY
                    ? new String[]{"Show", "Size", "Details", "Style", "Opacity", "Anchor"}
                    : new String[]{"Show", "Size", "Opacity", "Anchor"};
            case 1 -> new String[]{"Styles", "Sizes", "Custom"};
            case 2 -> new String[]{"Behavior", "Lock slots"};
            case 3 -> new String[]{"Controls", "Shortcuts"};
            default -> new String[]{"Appearance", "Auto-hide", "Guides", "Motion"};
        };
    }

    private int pages() { return tabs().length; }

    private String element(HudPart p) {
        return switch(p) {
            case COLUMN -> "Column Preview";
            case ROW -> "Row Indicator";
            case INVENTORY -> "Inventory Overlay";
        };
    }

    private int[] menuBounds(int cx, int cy, int i) {
        if (i < 3) return new int[]{cx-138, cy-80 + i*23, 276};
        if (i == 3) return new int[]{cx-138, cy+5, 276};
        return new int[]{cx-138 + (i%2)*140, cy+28 + (i-4)/2*23 + (i >= 8 ? 5 : 0), 136};
    }

    private void mainMenu(int cx, int cy) {
        for (HudPart p : HudPart.values()) {
            String mode = new String[]{"Toggle","Always","Hold","After cycling","Hidden"}[draft.mode(p).ordinal()];
            entry(cx,cy,element(p) + "   /   " + mode, () -> { selected = p; open(0,0); });
        }
        entry(cx,cy,"Arrange HUD", this::arrange);
        entry(cx,cy,"Layout presets", () -> open(1,0));
        entry(cx,cy,"HUD effects", () -> open(4,0));
        entry(cx,cy,"Cycling", () -> open(2,0));
        entry(cx,cy,"Gamepad", () -> open(3,0));
        entry(cx,cy,"Cancel", this::onClose);
        entry(cx,cy,"Save", this::save);
    }

    private void entry(int cx, int cy, String label, Runnable action) {
        int[] b = menuBounds(cx,cy,right.size());
        right.add(action);
        button(label, b[0], b[1], b[2], action);
    }

    private void action(String label, Runnable run) {
        Runnable perform = () -> { remember(); run.run(); };
        button(label, width/2-138, height/2-58+24*right.size(), 276, perform);
        left.add(perform);
        right.add(perform);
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
        if (group < 0) { mainMenu(cx, cy); return; }
        String[] names = tabs();
        int step = 300 / names.length;
        for (int n = 0; n < names.length; n++) {
            int tab = n;
            button(names[n], cx - 150 + n * step, cy - 100, step - 2, () -> open(group, tab));
        }
        var c = draft;
        if (group == 0 && page != pages() - 1) previewOptions(c);
        if (group == 0 && page == pages() - 1) {
            describe("Position and alignment", "Anchors keep the same offset after resizing.",
                    "Use Arrange HUD to move this preview.");
            choice("Anchor", selected.anchor(c).ordinal(), new String[]{"Original","Top left","Top right","Bottom left","Bottom right","Center","Hotbar"}, n -> {
                Box b = box(selected);
                selected.anchor(c, HotbarCyclerConfig.Anchor.values()[n]);
                selected.place(c, width, height, b.x(), b.y(), b.sx(), b.sy());
            });
            action("Reset position and size", () -> { resetPlacement(); rebuild(); });
        }
        if (group == 1 && page < 2) {
            describe("Try a layout", "Choose a preset to see it in the editor.",
                    "Undo restores your previous look.");
            String[] labels = {"Vanilla", "Classic Console", "Minimal", "Accessibility", "Compact", "Controller", "Wide margins", "Original"};
            for (int i = page*4; i < page*4+4; i++) {
                int id = i;
                action(labels[i], () -> preset(id));
            }
        }
        if (group == 1 && page == 2) {
            describe("Custom layout", "Store your current layout and colors here.", "Choose Save to keep it for next time.");
            action(c.custom == null ? "Store current layout" : "Replace stored layout", () -> {
                c.custom = c.layout(); c.customStyle = c.style(); rebuild();
            });
            if (c.custom != null) action("Load stored layout", () -> {
                c.custom.restore(c);
                if (c.customStyle != null) c.customStyle.restore(c);
                arrange();
            });
        }
        if (group == 4 && page == 0) {
            describe("All previews", "Hover over icons in the editor for names.", "Worn tools get an amber or red marker.");
            flag("Rounded backgrounds", c.rounded, () -> c.rounded = !c.rounded);
            flag("Item names", c.itemNames, () -> c.itemNames = !c.itemNames);
            flag("Durability warnings", c.wearWarning, () -> c.wearWarning = !c.wearWarning);
            number("Warn below", c.warningPercent, 5, 50, 5, "%", n -> c.warningPercent = n);
        }
        if (group == 4 && page == 1) {
            describe("Hide previews temporarily", "Combat hides previews for five seconds.", "Your visibility settings stay unchanged.");
            flag("In combat", c.hideCombat, () -> c.hideCombat = !c.hideCombat);
            flag("While swimming", c.hideSwimming, () -> c.hideSwimming = !c.hideSwimming);
            flag("While riding", c.hideRiding, () -> c.hideRiding = !c.hideRiding);
        }
        if (group == 4 && page == 2) {
            describe("Layout editor", "Orange marks the usual hotbar and stats area.", "Guides help you line up previews as you drag.");
            flag("Show safe zone", c.safeZone, () -> c.safeZone = !c.safeZone);
            flag("Show guides", c.guides, () -> c.guides = !c.guides);
            flag("Snap to grid", c.snap, () -> c.snap = !c.snap);
            number("Grid spacing", c.grid, 2, 16, 2, " px", n -> c.grid = n);
        }

        if (group == 2 && page == 0) {
            describe("Cycling behavior", "Skip empty rows or empty slots in one column.",
                    "Bind direct row keys in Minecraft Controls.");
            flag("Play a click", c.clickSound, () -> c.clickSound = !c.clickSound);
            flag("Skip empty rows", c.skipEmptyRows, () -> c.skipEmptyRows = !c.skipEmptyRows);
            flag("Skip empty slots", c.skipEmptySlots, () -> c.skipEmptySlots = !c.skipEmptySlots);
        }
        if (group == 4 && page == 3) {
            describe("Motion", "Shorter times make swaps look faster.",
                    "Fade works with After cycling.");
            flag("Fade timed previews", c.fade, () -> c.fade = !c.fade);

            flag("Slide items", c.animate, () -> c.animate = !c.animate);
            number("Slide duration", c.slideMs, 75, 500, 25, " ms", n -> c.slideMs = n);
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
        button("Back", cx - 138, cy + 72, 72, this::home);
        button("Arrange HUD", cx - 62, cy + 72, 124, this::arrange);
        button("Save", cx + 66, cy + 72, 72, this::save);
    }

    private void previewOptions(HotbarCyclerConfig c) {
        boolean col = selected == HudPart.COLUMN, row = selected == HudPart.ROW;
        if (page == pages() - 2) {
            describe(selected.label + " opacity", row ? "Adjust the solid part of the active marker." : "Lower values make the icons transparent.",
                    "Zero hides the " + (row ? "fill." : "item and its count."));
            if (!row) number("Background", Math.round((col ? c.columnPreviewAlpha : c.inventoryOverlayAlpha) * 100 / 255f), 0, 100, 5, "%", n -> {
                int alpha = Math.round(n * 255 / 100f);
                if (col) c.columnPreviewAlpha = alpha; else c.inventoryOverlayAlpha = alpha;
            });
            number("Border opacity", col ? c.columnBorder : row ? c.rowBorder : c.inventoryBorder, 0, 100, 5, "%", n -> {
                if (col) c.columnBorder = n; else if (row) c.rowBorder = n; else c.inventoryBorder = n;
            });
            if (row) number("Active fill", c.rowFill, 0, 100, 5, "%", n -> c.rowFill = n);
            else number("Item opacity", col ? c.columnItems : c.inventoryItems, 0, 100, 5, "%", n -> {
                if (col) c.columnItems = n; else c.inventoryItems = n;
            });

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
            if (!col && !row && mode == 0) flag("Close after a swap", c.autoHide, () -> c.autoHide = !c.autoHide);
            if (mode == 3) {
                number("Time for all previews", c.duration, 1, 15, 1, " s", n -> c.duration = n);
            }
            if (col) flag("Show empty columns", c.showEmptyColumns, () -> c.showEmptyColumns = !c.showEmptyColumns);
            if (col || row) flag("Stack vertically", col ? c.verticalColumn : !c.horizontalRow,
                    () -> { if (col) c.verticalColumn = !c.verticalColumn; else c.horizontalRow = !c.horizontalRow; });
            else number("Visible columns", c.inventoryOverlaySlotsPerRow, 1, 9, 1, "", n -> c.inventoryOverlaySlotsPerRow = n);
        } else if (page == 1) {
            describe(selected.label + " appearance", "Drag an edge in the layout to resize one axis.",
                    "Drag a corner to keep the same proportions.");
            if (col || row) {
                number("Box width", selected.slotWidth(c), row ? 1 : 16, 96, 1, " px", n -> {
                    if (col) c.columnPreviewSlotWidth = n; else c.rowIndicatorSquareW = n;
                });
                number("Box height", selected.slotHeight(c), row ? 1 : 16, 96, 1, " px", n -> {
                    if (col) c.columnPreviewSlotHeight = n; else c.rowIndicatorSquareH = n;
                });
            } else {
                number("Slot size", c.inventoryOverlaySlotSize, 16, 96, 1, " px", n -> c.inventoryOverlaySlotSize = n);
                number("Hotbar gap", c.inventoryOverlayHotbarPadding, 0, 64, 2, " px", n -> c.inventoryOverlayHotbarPadding = n);
            }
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
            number("Space between slots", c.gap, 0, 12, 1, " px", n -> c.gap = n);
            choice("Slot style", c.textureSlots ? 2 : c.vanillaStyle ? 1 : 0, new String[]{"Plain","Gray","Textured"}, n -> {
                c.vanillaStyle = n == 1;
                c.textureSlots = n == 2;
            });
        }
    }

    private void preset(int id) { Visuals.preset(draft, id, width, height); arrange(); }

    public void controllerTick(boolean focused) {
        Pad.poll(focused && (draft.controller || HotbarCyclerConfig.get().controller));
        if (!Pad.connected() || drag.active()) return;
        if (Pad.pressed(Pad.B)) { onClose(); return; }
        if (options) {
            if (Pad.pressed(Pad.START)) { save(); return; }
            if (group < 0) {
                if (Pad.pressed(Pad.UP)) focusRow = Math.floorMod(focusRow - 1, right.size());
                if (Pad.pressed(Pad.DOWN)) focusRow = (focusRow + 1) % right.size();
                if (Pad.pressed(Pad.A)) right.get(focusRow).run();
                return;
            }
            if (Pad.pressed(Pad.LB)) open(group, Math.floorMod(page - 1, pages()));
            else if (Pad.pressed(Pad.RB) || Pad.pressed(Pad.Y)) open(group, (page + 1) % pages());
            else if (Pad.pressed(Pad.UP)) focusRow = Math.floorMod(focusRow - 1, right.size());
            else if (Pad.pressed(Pad.DOWN)) focusRow = (focusRow + 1) % right.size();
            else if (Pad.pressed(Pad.LEFT)) left.get(focusRow).run();
            else if (Pad.pressed(Pad.RIGHT) || Pad.pressed(Pad.A)) right.get(focusRow).run();
            return;
        }
        if (Pad.pressed(Pad.START)) { save(); return; }
        if (Pad.pressed(Pad.X)) { home(); return; }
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
            case 1 -> options ? "L1/R1: tab   Cross: change   Circle: back" : "L1/R1: select  L2/R2: scale  Square: menu";
            case 2 -> options ? "L/R: tab   B: change   A: back" : "L/R: select   ZL/ZR: scale   Y: menu";
            default -> options ? "LB/RB: tab   A: change   B: back" : "LB/RB: select  LT/RT: scale  X: menu";
        };
    }

    private boolean padHints() { return draft.controller && Pad.connected() && draft.promptStyle != 3; }

    private void instructions(GuiGraphicsExtractor g, int cx) {
        int cy = height / 2;
        if (group < 0) {
            text(g, "Hotbar Cycler", cx, cy - 111, 0xFFFFDC73);
            text(g, "Choose a preview to change its settings", cx, cy - 95, 0xFFDAE5F0);
            text(g, "Layout and controls", cx, cy - 8, 0xFF97E9DA);
            if (draft.controller && Pad.connected()) {
                int[] b = menuBounds(cx, cy, focusRow);
                HudRenderer.outline(g, b[0]-1, b[1]-1, b[2]+2, 22, 0xFF61F7EA);
            }
            text(g, padHints() ? "D-pad: move    Bottom button: open    Start: save" : "Save applies all changes. Cancel discards them.", cx, cy+104, 0xFFDBE8F5);
            return;
        }
        text(g, group == 0 ? element(selected) : new String[]{"","Layout presets","Cycling","Gamepad","HUD effects"}[group], cx, cy - 114, 0xFFFFFFFF);
        int step = 300 / pages(), start = cx - 150 + page * step;
        g.fill(start, cy - 79, start + step - 2, cy - 77, 0xFFFFDC73);
        text(g, heading, cx, cy - 72, 0xFFFFDC73);
        text(g, hint, cx, cy + 43, 0xFFFFFFFF);
        text(g, detail, cx, cy + 55, 0xFFE0E6EC);
        if (draft.controller && Pad.connected()) {
            boolean locks = group == 2 && page == 1;
            int x = locks ? cx - 138 + focusRow % 3 * 93 : cx - 138;
            int y = locks ? cy - 54 + focusRow / 3 * 28 : cy - 58 + focusRow * 24;
            HudRenderer.outline(g, x - 2, y - 2, locks ? 94 : 280, 24, 0xFF61F7EA);
        }
        String note = group == 3 && draft.controller && !Pad.connected() ? "No mapped gamepad detected"
                : padHints() ? padHint() : "Back keeps changes until you save or cancel.";
        text(g, note, cx, cy + 101, 0xFFDBE8F5);
    }

    private void guides(GuiGraphicsExtractor g) {
        if (draft.safeZone) {
            int y = Math.max(0, height - 63);
            g.fill(width/2 - 94, y, width/2 + 94, height, 0x33FF8844);
            HudRenderer.outline(g, width/2 - 94, y, 188, height-y, 0xAAFFB46C);
        }
        if (!draft.guides || !drag.active()) return;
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
        if (!options && !overBar(x, y)) {
            HudPart p = hit(x, y);
            if (p != null && drag.press(click, p, box(p))) {
                remember();
                select(p);
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override public boolean mouseDragged(net.minecraft.client.input.MouseButtonEvent click, double dx, double dy) {
        return drag.move(click, draft, width, height) || super.mouseDragged(click, dx, dy);
    }

    @Override public boolean mouseReleased(net.minecraft.client.input.MouseButtonEvent click) {
        return drag.release(click, draft, width, height) || super.mouseReleased(click);
    }

    @Override public boolean mouseScrolled(double x, double y, double horizontal, double amount) {
        if (options || drag.active() || amount == 0 || overBar(x, y)) return false;
        HudPart p = hit(x, y);
        if (p == null) return false;
        select(p);
        zoom(amount > 0 ? 1 : -1);
        return true;
    }

    @Override public void extractBackground(GuiGraphicsExtractor g) {}

    @Override public void extractRenderState(GuiGraphicsExtractor g) {
        int mx = g.mouseX(), my = g.mouseY();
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
            hover = drag.active() ? drag.handle() : !overBar(mx, my) && box(selected).contains(mx, my)
                    ? box(selected).handle(mx, my) : null;
            for (HudPart p : HudPart.values()) if (p != selected) drawPart(g, p, !overBar(mx, my) && hit(mx, my) == p ? 0xFF61F7EA : 0x998CCBFF);
            drawPart(g, selected, 0xFFFFDC73);
            if (!drag.active()) {
                g.fill(cx - 156, barY - 3, cx + 156, barY + 58, 0xEB11151D);
                text(g, Math.round(Math.max(box(selected).sx(), box(selected).sy()) * 100) + "%", cx + 34, barY + 28, 0xFFFFDC73);
                text(g, padHints() ? padHint() : "Center: move   Edge: stretch   Corner: scale", cx, barY + 46, 0xFFFFFFFF);
            } else return;
        }
        super.extractRenderState(g);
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
