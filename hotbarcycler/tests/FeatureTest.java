package com.example.hotbarcycler;

import static com.example.hotbarcycler.HotbarCyclerConfig.*;
import static com.example.hotbarcycler.HudPart.*;

public class FeatureTest {
    public static void main(String[] args) {
        HotbarCyclerConfig c = new com.google.gson.Gson().fromJson("{\"columnScale\":1.3,\"columnPreviewOffsetX\":8}", HotbarCyclerConfig.class);
        assert c.columnMode == Mode.TOGGLE && c.columnAnchor == Anchor.DEFAULT;
        assert c.gap == 2 && !c.controller && c.locked == 0;
        assert c.columnItems == 100 && c.inventoryItems == 100 && c.rowFill == 100;
        assert !c.autoHide && !c.framed(COLUMN) && c.custom == null;
        var gson = new com.google.gson.Gson();
        for (boolean old : new boolean[]{false, true}) {
            var migrated = gson.fromJson("{\"defaultStyle\":" + old + "}", HotbarCyclerConfig.class);
            migrated.migrateStyles();
            for (HudPart part : values()) assert migrated.framed(part) == old;
            assert !gson.toJson(migrated).contains("defaultStyle");
        }
        for (int mask = 0; mask < 8; mask++) {
            var styles = new HotbarCyclerConfig();
            for (HudPart part : values()) styles.setFramed(part, (mask & (1 << part.ordinal())) != 0);
            var restored = styles.copy();
            restored.migrateStyles();
            for (HudPart part : values()) {
                assert restored.framed(part) == ((mask & (1 << part.ordinal())) != 0);
                var changed = restored.copy();
                changed.setFramed(part, !restored.framed(part));
                for (HudPart other : values())
                    assert (changed.framed(other) != restored.framed(other)) == (other == part);
            }
        }
        assert Pad.modifier(c) == Pad.LS && Pad.wheel(c) == Pad.RS;
        var keys = java.nio.ByteBuffer.allocate(15);
        int[] expected = {Pad.A, Pad.B, Pad.X, Pad.Y, Pad.LB, Pad.RB, Pad.BACK, Pad.START,
                0, Pad.LS, Pad.RS, Pad.UP, Pad.RIGHT, Pad.DOWN, Pad.LEFT};
        for (int i = 0; i < expected.length; i++) {
            keys.put(i, (byte) 1);
            assert Pad.decode(keys, -1, -1) == expected[i];
            keys.put(i, (byte) 0);
        }
        assert Pad.decode(keys, .5f, 1f) == (Pad.LT | Pad.RT);
        var saved = c.copy();
        saved.columnAnchor = Anchor.HOTBAR;
        saved.inventoryScaleY = 1.75f;
        saved.horizontalRow = true;
        saved.gap = 4;
        saved.custom = saved.layout();
        var loaded = saved.copy();
        loaded.locked = 42;
        loaded.controller = true;
        loaded.modifierButton = loaded.wheelButton = 1;
        new HotbarCyclerConfig().layout().restore(loaded);
        assert !saved.layout().equals(loaded.layout());
        loaded.custom.restore(loaded);
        assert saved.layout().equals(loaded.layout()) && loaded.locked == 42 && loaded.controller;
        assert Pad.modifier(loaded) == Pad.LB && Pad.wheel(loaded) == Pad.RB;
        var inventory = new Cycling.Visibility();
        inventory.reset(true);
        inventory.afterSwap(10, 1, false);
        assert inventory.visible(Mode.TOGGLE, 11);
        inventory.afterSwap(15, 1, true);
        assert !inventory.visible(Mode.TOGGLE, 16) && inventory.visible(Mode.TIMED, 1014);
        assert !inventory.visible(Mode.TIMED, 1015);
        for (int mask = 0; mask < 512; mask++) {
            for (int col = 0; col < 9; col++) {
                int index = col + 9;
                boolean locked = (mask & (1 << col)) != 0;
                assert Cycling.steps(mask, -1, true, true, n -> n == index) == (locked ? 0 : 1);
                assert Cycling.steps(mask, -1, false, true, n -> n == index) == (locked ? 0 : 3);
                assert Cycling.steps(mask, col, true, true, n -> n == index + 9) == 2;
                assert Cycling.steps(mask, -1, true, false, n -> false) == (mask == 511 ? 0 : 1);
                assert Cycling.steps(mask, col, false, true, n -> false) == 0;
            }
        }
        for (int start = 0; start < 4; start++) for (int end = 0; end < 4; end++)
            assert Math.floorMod(start + Cycling.distance(start, end), 4) == end;
        assert Cycling.direction(0, 0) == -1 && Cycling.direction(0, 30000) == 0;
        assert Cycling.direction(-32768, 4000) == 3 && Cycling.direction(0,-26000) == 2;
        var view = new Cycling.Visibility();
        view.reset(false);
        assert !view.visible(Mode.TOGGLE, 1) && view.visible(Mode.ALWAYS, 1);
        view.input(Mode.TOGGLE, false, true, 1, 3);
        assert view.visible(Mode.TOGGLE, 2) && !view.visible(Mode.OFF, 2);
        view.input(Mode.HOLD, true, true, 1, 3);
        assert view.visible(Mode.HOLD, 1);
        view.input(Mode.HOLD, false, false, 2, 3);
        assert !view.visible(Mode.HOLD, 2);
        view.pulse(100, 2);
        assert view.visible(Mode.TIMED,2099) && !view.visible(Mode.TIMED,2100);
        assert view.opacity(2000) > 0 && view.opacity(2000) < 1;
        for (HudPart p : values()) {
            for (Anchor a : Anchor.values()) {
                p.anchor(c, a);
                p.place(c, 800, 480, 120, 100, 1, 1);
                Box b = p.box(c, 800, 480);
                assert b.x() == 120 && b.y() == 100;
                Box resized = p.box(c, 1000, 580);
                if (a == Anchor.TOP_LEFT) assert resized.x() == 120 && resized.y() == 100;
                if (a == Anchor.BOTTOM_RIGHT) assert resized.x() == 320 && resized.y() == 200;
                if (a == Anchor.HOTBAR) assert resized.x() == 220 && resized.y() == 200;
                c.snap = true;
                p.drag(c, 800, 480, b, Handle.MOVE, 7, 11);
                Box shifted = p.box(c, 800, 480);
                assert shifted.x() == 128 && shifted.y() == 112;
            }
        }
        c.verticalColumn = true;
        c.horizontalRow = true;
        assert COLUMN.baseWidth(c) == 20 && COLUMN.baseHeight(c) == 64;
        assert ROW.baseWidth(c) == 26 && ROW.baseHeight(c) == 5;
        c.equipment = c.totals = true;
        for (int gap = 0; gap <= 12; gap++) {
            c.gap = gap;
            for (int col = 1; col <= 9; col++) {
                c.inventoryOverlaySlotsPerRow = col;
                Box panel = INVENTORY.box(c, 320, 240);
                assert panel.x() + panel.w() <= 320 && panel.y() + panel.h() <= 240;
            }
        }
        assert Visuals.tint(100) == -1 && Visuals.tint(0) == 0 && Visuals.tint(50) == 0x80808080;
        assert Visuals.remaining(0, 200) == 1 && Visuals.remaining(100, 200) == .5f && Visuals.remaining(250, 200) == 0;
        assert Visuals.warning(0,0,20) == 0 && Visuals.warning(100,79,20) == 0;
        assert Visuals.warning(100,80,20) == 0xFFFFBA32 && Visuals.warning(100,91,20) == 0xFFFF4545;
        assert !Visuals.hide(c,3,true,true);
        c.hideCombat = true;
        assert Visuals.hide(c,99,false,false) && !Visuals.hide(c,100,false,false);
        c.hideSwimming = c.hideRiding = true;
        assert Visuals.hide(c,-1,true,false) && Visuals.hide(c,-1,false,true);
        assert c.rowDock == Dock.FREE;
        c.horizontalRow = true;
        Box free = ROW.box(c, 427, 240);
        for (boolean styled : new boolean[]{true,false}) {
            c.setFramed(ROW, styled);
            for (int width : new int[]{320,427,640,853}) for (int gap : new int[]{0,3,20,62}) {
                c.dockGap = gap;
                c.rowDock = Dock.LEFT;
                Box left = ROW.box(c,width,240);
                assert left.x()+left.w()+gap == width/2-91 && left.y()==218;
                assert left.w()==6 && left.h()==22 && !c.horizontal();
                c.rowDock = Dock.RIGHT;
                Box right = ROW.box(c,width,480);
                assert right.x()==width/2+91+gap && right.y()==458;
                assert c.copy().rowDock == Dock.RIGHT;
            }
        }
        c.rowDock = Dock.FREE;
        assert c.horizontal() && free.equals(ROW.box(c,427,240));
        c.rowDock = Dock.LEFT;
        Box dock = ROW.box(c,427,240);
        c.snap = false;
        ROW.drag(c,427,240,dock,Handle.MOVE,9,-23);
        assert !c.docked() && ROW.box(c,427,240).x()==dock.x()+9;
        var layout = new HotbarCyclerConfig();
        assert COLUMN.stackLabel(layout).equals("Stack: Horizontal");
        COLUMN.toggleStack(layout);
        assert COLUMN.stackLabel(layout).equals("Stack: Vertical");
        assert COLUMN.baseHeight(layout) > COLUMN.baseWidth(layout);
        assert ROW.stackLabel(layout).equals("Stack: Vertical");
        ROW.toggleStack(layout);
        assert ROW.stackLabel(layout).equals("Stack: Horizontal");
        assert ROW.baseWidth(layout) > ROW.baseHeight(layout);
        for (Dock dockSide : new Dock[]{Dock.LEFT, Dock.RIGHT}) {
            layout.rowDock = dockSide;
            var undo = layout.copy();
            assert ROW.stackLabel(layout).equals("Stack: Vertical");
            ROW.toggleStack(layout);
            assert !layout.docked() && layout.copy().horizontal() && undo.rowDock == dockSide;
            ROW.toggleStack(layout);
            assert !layout.horizontal() && layout.verticalColumn;
        }
        var unchanged = layout.layout();
        INVENTORY.toggleStack(layout);
        assert INVENTORY.stackLabel(layout).isEmpty() && unchanged.equals(layout.layout());
        System.out.println("Feature checks passed");
    }
}

