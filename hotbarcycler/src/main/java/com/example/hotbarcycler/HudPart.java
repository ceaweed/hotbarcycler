package com.example.hotbarcycler;

/** Positions are in scaled GUI pixels. Keep the original three anchor conventions. */
public enum HudPart {
    COLUMN("Column"), ROW("Row"), INVENTORY("Inventory");

    public final String label;
    HudPart(String label) { this.label = label; }

    public enum Handle {
        MOVE(0, 0), LEFT(-1, 0), RIGHT(1, 0), TOP(0, -1), BOTTOM(0, 1),
        NW(-1, -1), NE(1, -1), SW(-1, 1), SE(1, 1);
        public final int dx, dy;
        Handle(int dx, int dy) { this.dx = dx; this.dy = dy; }
    }

    public record Box(int x, int y, int w, int h, float sx, float sy) {
        public boolean contains(double mx, double my) {
            return mx >= x - 4 && mx < x + w + 4 && my >= y - 4 && my < y + h + 4;
        }

        // Preserve a movable centre even for a five-pixel row indicator.
        private static int edge(double offset, int size) {
            int margin = Math.min(4, size / 3);
            if (offset < margin) return -1;
            if (offset >= size - margin) return 1;
            return 0;
        }

        public Handle handle(double mx, double my) {
            int dx = edge(mx - x, w), dy = edge(my - y, h);
            for (Handle handle : Handle.values())
                if (handle.dx == dx && handle.dy == dy) return handle;
            return Handle.MOVE;
        }
    }

    public String stackLabel(HotbarCyclerConfig c) {
        if (this == INVENTORY) return "";
        boolean vertical = this == COLUMN ? c.verticalColumn : !c.horizontal();
        return vertical ? "Stack: Vertical" : "Stack: Horizontal";
    }

    public void toggleStack(HotbarCyclerConfig c) {
        if (this == COLUMN) c.verticalColumn = !c.verticalColumn;
        if (this == ROW) {
            boolean horizontal = !c.horizontal();
            c.rowDock = HotbarCyclerConfig.Dock.FREE;
            c.horizontalRow = horizontal;
        }
    }

    public int slotWidth(HotbarCyclerConfig c) {
        return switch (this) {
            case COLUMN -> Math.max(16, c.columnPreviewSlotWidth);
            case ROW -> c.docked() ? 6 : Math.max(1, c.rowIndicatorSquareW);
            case INVENTORY -> Math.max(16, c.inventoryOverlaySlotSize);
        };
    }

    public int slotHeight(HotbarCyclerConfig c) {
        return switch (this) {
            case COLUMN -> Math.max(16, c.columnPreviewSlotHeight);
            case ROW -> c.docked() ? 4 : Math.max(1, c.rowIndicatorSquareH);
            case INVENTORY -> slotWidth(c);
        };
    }

    public static int columns(HotbarCyclerConfig c) {
        return Math.max(1, Math.min(9, c.inventoryOverlaySlotsPerRow));
    }

    public int baseWidth(HotbarCyclerConfig c) {
        int w = slotWidth(c);
        return switch (this) {
            case COLUMN -> c.verticalColumn ? w : 3 * w + 4;
            case ROW -> c.horizontal() ? 4 * w + 6 : w;
            case INVENTORY -> 12 + Math.max(0, columns(c) - 1) * c.gap + columns(c) * w + (c.attachedGear() ? w + 6 : 0);
        };
    }

    public int baseHeight(HotbarCyclerConfig c) {
        int h = slotHeight(c);
        return switch (this) {
            case COLUMN -> c.verticalColumn ? 3 * h + 4 : h;
            case ROW -> c.horizontal() ? h : 4 * h + 6;
            case INVENTORY -> 18 + 2 * c.gap + 4 * h + (c.totals ? 13 : 0) + Math.max(0, c.inventoryOverlayHotbarPadding);
        };
    }

    public HotbarCyclerConfig.Anchor anchor(HotbarCyclerConfig c) {
        return switch (this) {
            case COLUMN -> c.columnAnchor;
            case ROW -> c.rowAnchor;
            case INVENTORY -> c.inventoryAnchor;
        };
    }

    public void anchor(HotbarCyclerConfig c, HotbarCyclerConfig.Anchor value) {
        switch (this) {
            case COLUMN -> c.columnAnchor = value;
            case ROW -> c.rowAnchor = value;
            case INVENTORY -> c.inventoryAnchor = value;
        }
    }

    private int anchorX(HotbarCyclerConfig c, int sw, int w) {
        switch (anchor(c)) {
            case TOP_LEFT, BOTTOM_LEFT: return 0;
            case TOP_RIGHT, BOTTOM_RIGHT: return sw - w;
            case CENTER, HOTBAR: return sw / 2 - w / 2;
            default: break;
        }
        return sw / 2 - (this == ROW ? 95 + w : w / 2);
    }

    private int anchorY(HotbarCyclerConfig c, int sh, int h) {
        switch (anchor(c)) {
            case TOP_LEFT, TOP_RIGHT: return 0;
            case BOTTOM_LEFT, BOTTOM_RIGHT: return sh - h;
            case CENTER: return sh / 2 - h / 2;
            case HOTBAR: return sh - 22 - h;
            default: break;
        }
        return switch (this) {
            case COLUMN -> sh - h;
            case ROW -> sh - 22 + (22 - h) / 2;
            case INVENTORY -> sh / 2 - h / 2;
        };
    }

    private static int limit(int value, int max) {
        return Math.max(0, Math.min(max, value));
    }

    public Box box(HotbarCyclerConfig c, int sw, int sh) {
        if (this == ROW && c.docked()) {
            int w = baseWidth(c), h = baseHeight(c);
            int x = c.rowDock == HotbarCyclerConfig.Dock.LEFT ? sw / 2 - 91 - w - c.dockGap : sw / 2 + 91 + c.dockGap;
            return new Box(limit(x, sw-w), Math.max(0, sh-h), w, h, 1, 1);
        }
        float scale = switch (this) {
            case COLUMN -> c.columnScale;
            case ROW -> c.rowScale;
            case INVENTORY -> c.inventoryScale;
        };
        int dx = switch (this) {
            case COLUMN -> c.columnPreviewOffsetX;
            case ROW -> c.rowIndicatorOffsetX;
            case INVENTORY -> c.inventoryOverlayOffsetX;
        };
        int dy = switch (this) {
            case COLUMN -> c.columnPreviewOffsetY;
            case ROW -> c.rowIndicatorOffsetY;
            case INVENTORY -> c.inventoryOverlayOffsetY;
        };
        float vertical = switch (this) {
            case COLUMN -> c.columnScaleY;
            case ROW -> c.rowScaleY;
            case INVENTORY -> c.inventoryScaleY;
        };
        // Older layouts only stored the uniform scale.
        float sx = clampScale(scale), sy = vertical > 0 ? clampScale(vertical) : sx;
        int bw = baseWidth(c), bh = baseHeight(c);
        float fit = Math.min(1f, Math.min(sw / (bw * sx), sh / (bh * sy)));
        sx *= fit;
        sy *= fit;
        int w = Math.max(1, Math.round(bw * sx)), h = Math.max(1, Math.round(bh * sy));
        return new Box(limit(anchorX(c, sw, w) + dx, sw - w), limit(anchorY(c, sh, h) + dy, sh - h), w, h, sx, sy);
    }

    private static float clampScale(float value) {
        return Math.max(.5f, Math.min(4f, value));
    }

    // Only direct manipulation detaches. Choosing Free in the menu restores the old layout.
    public void detach(HotbarCyclerConfig c) {
        if (this != ROW || !c.docked()) return;
        c.rowDock = HotbarCyclerConfig.Dock.FREE;
        c.horizontalRow = false;
        c.rowIndicatorSquareW = 6;
        c.rowIndicatorSquareH = 4;
    }

    public void place(HotbarCyclerConfig c, int sw, int sh, int x, int y, float sx, float sy) {
        detach(c);
        switch (this) {
            case COLUMN -> { c.columnScale = sx; c.columnScaleY = sy; }
            case ROW -> { c.rowScale = sx; c.rowScaleY = sy; }
            case INVENTORY -> { c.inventoryScale = sx; c.inventoryScaleY = sy; }
        }
        Box b = box(c, sw, sh);
        int dx = limit(x, sw - b.w) - anchorX(c, sw, b.w);
        int dy = limit(y, sh - b.h) - anchorY(c, sh, b.h);
        switch (this) {
            case COLUMN -> { c.columnPreviewOffsetX = dx; c.columnPreviewOffsetY = dy; }
            case ROW -> { c.rowIndicatorOffsetX = dx; c.rowIndicatorOffsetY = dy; }
            case INVENTORY -> { c.inventoryOverlayOffsetX = dx; c.inventoryOverlayOffsetY = dy; }
        }
    }

    public void zoom(HotbarCyclerConfig c, int sw, int sh, Box b, double factor) {
        double amount = Math.max(.5 / Math.min(b.sx, b.sy), Math.min(factor, 4 / Math.max(b.sx, b.sy)));
        amount = Math.min(amount, Math.min(sw / (baseWidth(c) * (double)b.sx), sh / (baseHeight(c) * (double)b.sy)));
        place(c, sw, sh, b.x, b.y, (float)(b.sx * amount), (float)(b.sy * amount));
    }

    public void drag(HotbarCyclerConfig c, int sw, int sh, Box b, Handle handle, double dx, double dy) {
        if (handle == Handle.MOVE) {
            int x = b.x + (int)Math.round(dx), y = b.y + (int)Math.round(dy);
            if (c.snap && (dx != 0 || dy != 0)) {
                int grid = Math.max(1, c.grid);
                int cx = sw / 2 - b.w / 2, cy = sh / 2 - b.h / 2;
                if (dx != 0) x = Math.abs(x - cx) <= 3 ? cx : Math.round((float)x / grid) * grid;
                if (dy != 0) y = Math.abs(y - cy) <= 3 ? cy : Math.round((float)y / grid) * grid;
            }
            place(c, sw, sh, x, y, b.sx, b.sy);
            return;
        }
        int hx = handle.dx, hy = handle.dy;
        int maxW = hx < 0 ? b.x + b.w : sw - b.x;
        int maxH = hy < 0 ? b.y + b.h : sh - b.y;
        int bw = baseWidth(c), bh = baseHeight(c);
        float sx = b.sx, sy = b.sy;
        if (hx != 0 && hy != 0) {
            // Project the mouse movement onto the original diagonal.
            double factor = 1 + (hx * dx * b.w + hy * dy * b.h) / ((double)b.w * b.w + (double)b.h * b.h);
            factor = Math.max(.5 / Math.min(sx, sy), Math.min(factor, 4 / Math.max(sx, sy)));
            factor = Math.min(factor, Math.min(maxW / (bw * (double)sx), maxH / (bh * (double)sy)));
            sx *= factor;
            sy *= factor;
        } else if (hx != 0) {
            sx = Math.min((float)maxW / bw, clampScale(sx + (float)(hx * dx / bw)));
        } else {
            sy = Math.min((float)maxH / bh, clampScale(sy + (float)(hy * dy / bh)));
        }
        int x = hx < 0 ? b.x + b.w - Math.round(bw * sx) : b.x;
        int y = hy < 0 ? b.y + b.h - Math.round(bh * sy) : b.y;
        place(c, sw, sh, x, y, sx, sy);
    }
}
