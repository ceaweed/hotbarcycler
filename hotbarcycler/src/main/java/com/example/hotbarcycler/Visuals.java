package com.example.hotbarcycler;

import static com.example.hotbarcycler.HudPart.*;

public final class Visuals {
    private Visuals() {}

    public static int tint(int percent) {
        int alpha = Math.round(255 * Math.clamp(percent, 0, 100) / 100f);
        return alpha * 0x01010101; // premultiplied item atlas
    }

    public static float remaining(long elapsed, int duration) {
        float t = Math.clamp(elapsed / (float)Math.max(1, duration), 0f, 1f);
        return 1 - t*t*(3-2*t);
    }

    public static boolean hide(HotbarCyclerConfig c, int sinceHit, boolean swimming, boolean riding) {
        return c.hideCombat && sinceHit >= 0 && sinceHit < 100 || c.hideSwimming && swimming || c.hideRiding && riding;
    }

    public static int warning(int max, int damage, int threshold) {
        if (max <= 0) return 0;
        double pct = 100.0 * (max - damage) / max;
        return pct > threshold ? 0 : pct <= threshold/2.0 ? 0xFFFF4545 : 0xFFFFBA32;
    }

    public static void preset(HotbarCyclerConfig c, int id, int width, int height) {
        var defaults = new HotbarCyclerConfig();
        defaults.layout().restore(c);
        defaults.style().restore(c);
        c.horizontalRow = id == 1 || id == 2 || id == 4;
        c.verticalColumn = id == 0 || id == 4 || id == 5;
        switch (id) {
            case 0 -> { c.textureSlots = true; c.inventoryOverlaySlotSize = 18; c.gap = 0; c.columnPreviewAlpha = 155; }
            case 1 -> { c.rounded = true; c.accent = 2; c.inventoryOverlayAlpha = 185; c.columnPreviewAlpha = 190; }
            case 2 -> { c.inventoryBorder = c.columnBorder = 0; c.gap = 0; }
            case 3 -> { c.accent = 1; c.inventoryOverlayAlpha = c.columnPreviewAlpha = 245; c.rowIndicatorSquareH = c.rowIndicatorSquareW = 8; }
            case 4 -> { c.inventoryOverlaySlotSize = 16; c.gap = 0; c.inventoryOverlayHotbarPadding = 2; }
            case 5 -> { c.rounded = true; c.inventoryOverlayAlpha = 145; c.columnPreviewAlpha = 160; }
            default -> {}
        }
        if (id == 7) return;
        for (HudPart p : values()) {
            float size = switch(id) { case 2 -> .9f; case 3 -> 1.5f; case 4 -> .8f; case 5 -> 1.25f; default -> 1; };
            size = Math.min(size, Math.min((width-10f)/p.baseWidth(c), (height-10f)/p.baseHeight(c)));
            int w = Math.round(p.baseWidth(c)*size), h = Math.round(p.baseHeight(c)*size);
            int x = (width-w)/2, y = (height-h)/2;
            if (p == INVENTORY) {
                p.anchor(c, HotbarCyclerConfig.Anchor.CENTER);
                y = Math.max(4, Math.min(y, height-66-h));
            } else {
                boolean right = p == COLUMN;
                boolean edge = id == 6 || id == 4 || width/2 < 105+w;
                p.anchor(c, edge ? right ? HotbarCyclerConfig.Anchor.BOTTOM_RIGHT : HotbarCyclerConfig.Anchor.BOTTOM_LEFT
                        : HotbarCyclerConfig.Anchor.HOTBAR);
                x = edge ? right ? width-w-8 : 8 : width/2 + (right ? 98 : -98-w);
                y = height-h-(id == 6 ? 50 : 8);
            }
            p.place(c,width,height,x,y,size,size);
        }
    }
}
