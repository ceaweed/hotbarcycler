package com.example.hotbarcycler;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.entity.EquipmentSlot;
import static com.example.hotbarcycler.HudPart.*;

/** Shared by the hotbar mixin and the layout screen. */
public final class HudRenderer {
    private HudRenderer() {}

    private static final net.minecraft.util.Identifier BAR =
            net.minecraft.util.Identifier.of("minecraft","hud/hotbar");
    private static final net.minecraft.util.Identifier SELECTION =
            net.minecraft.util.Identifier.of("minecraft","hud/hotbar_selection");

    private static void bar(DrawContext g,int u,int v,int x,int y,int w,int h,int tint) {
        g.setShaderColor(1,1,1,(tint >>> 24)/255f);
        try { g.drawGuiTexture(BAR,182,22,u,v,x,y,w,h); }
        finally { g.setShaderColor(1,1,1,1); }
    }

    private static void selection(DrawContext g,int x,int y,int w,int h,float opacity) {
        var m = g.getMatrices();
        m.push();
        try {
            m.translate(x,y,0);
            m.scale(w/24f,h/23f,1);
            g.setShaderColor(1,1,1,opacity);
            g.drawGuiTexture(SELECTION,0,0,24,23);
        } finally { g.setShaderColor(1,1,1,1); m.pop(); }
    }

    // Preserve both outer caps when showing fewer than nine cells.
    private static void strip(DrawContext g, int x, int y, int width, int height,
                              int cells, boolean vertical, float opacity) {
        int span = cells * 20 + 2;
        var m = g.getMatrices();
        m.push();
        try {
            m.translate(x, y, 0);
            if (vertical) {
                m.translate(width, 0, 0);
                m.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Z.rotation((float)(Math.PI / 2)));
            }
            m.scale((vertical ? height : width)/(float)span, (vertical ? width : height)/22f, 1);
            int tint = alpha(0xFFFFFFFF, opacity);

            bar(g,0,0,0,0,span-3,22,tint);
            bar(g,179,0,span-3,0,3,22,tint);
        } finally { m.pop(); }
    }

    private static void marker(DrawContext g, HotbarCyclerConfig c, float fade, float border) {
        boolean horizontal = c.horizontal();
        int w = ROW.baseWidth(c), h = ROW.baseHeight(c);
        var m = g.getMatrices();
        m.push();
        try {
            if (horizontal) {
                m.translate(0,h, 0);
                m.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Z.rotation((float)(-Math.PI / 2)));
            }
            m.scale((horizontal ? h : w)/6f, (horizontal ? w : h)/22f, 1);

            int tint = alpha(0xFFFFFFFF, border);
            bar(g,0,0,0,0,3,22,tint);
            bar(g,179,0,3,0,3,22,tint);
            for (int i = 0; i < 4; i++) {
                int y = 2 + i * 5;
                boolean active = 3 - i == HotbarCyclerClient.getCurrentPage();
                g.fill(1,y-1,5,y+3,alpha(0xFF777777,border));
                g.fill(2,y,4,y+3,active ? alpha(0xFFFFFFFF,fade*c.rowFill/100f) : alpha(0xFF191919,border));
            }
        } finally { m.pop(); }
    }


    public static void outline(DrawContext g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + 1, color);
        g.fill(x, y + h - 1, x + w, y + h, color);
        g.fill(x, y, x + 1, y + h, color);
        g.fill(x + w - 1, y, x + w, y + h, color);
    }

    private static boolean moving(HotbarCyclerConfig c, int col) {
        return HotbarCyclerClient.swapColumn < 0 ? !c.locked(col) : HotbarCyclerClient.swapColumn == col;
    }

    private static int dark(int alpha) {
        return Math.max(0, Math.min(255, alpha)) << 24 | 0x1B1B1B;
    }

    private static ItemStack stack(MinecraftClient mc, int index) {
        if (mc.player != null) return mc.player.getInventory().getStack(index);
        return switch (index) {
            case 0, 9 -> new ItemStack(Items.IRON_PICKAXE);
            case 1, 18 -> new ItemStack(Items.TORCH, 32);
            case 2, 27 -> new ItemStack(Items.APPLE, 5);
            default -> ItemStack.EMPTY;
        };
    }

    public static void wheel(DrawContext g, MinecraftClient mc, int sw, int sh) {
        if (!HotbarCyclerClient.wheelOpen()) return;
        int cx = sw / 2, cy = sh / 2;
        for (int n = 0; n < 4; n++) {
            int x = cx + (n == 1 ? 53 : n == 3 ? -53 : 0);
            int y = cy + (n == 0 ? -37 : n == 2 ? 37 : 0);
            boolean chosen = n == HotbarCyclerClient.wheelTarget();
            g.fill(x - 23, y - 11, x + 23, y + 11, chosen ? 0xFF155555 : 0xED151B25);
            outline(g, x - 23, y - 11, 46, 22, chosen ? 0xFF65FFE0 : 0x88FFFFFF);
            g.drawCenteredTextWithShadow(mc.textRenderer, "Row " + (n + 1), x, y - 4, 0xFFFFFFFF);
        }
        g.drawCenteredTextWithShadow(mc.textRenderer, HotbarCyclerClient.wheelTarget() < 0 ? "Cancel" : "Select", cx, cy - 4, 0xFFFFFFFF);
    }

    private static int alpha(int color, float factor) {
        return (Math.round((color >>> 24) * Math.max(0, Math.min(1, factor))) << 24) | (color & 0xFFFFFF);
    }

    private static void details(DrawContext g, MinecraftClient mc, HotbarCyclerConfig c, int selected, int bottom) {
        ItemStack item = stack(mc, selected);
        if (item.isEmpty()) return;
        int count = 0;
        for (int i = 0; i < 36; i++) {
            ItemStack other = stack(mc, i);
            if (item.getItem() == other.getItem()) count += other.getCount();
        }
        String message = "Total " + count;
        if (item.getMaxDamage() > 0)
            message = Math.round(100f * (item.getMaxDamage() - item.getDamage()) / item.getMaxDamage()) + "%   " + message;
        int width = INVENTORY.baseWidth(c);
        if (mc.textRenderer.getWidth(message) > width - 4) message = Integer.toString(count);
        g.drawCenteredTextWithShadow(mc.textRenderer, message, width / 2, bottom, 0xFFFFFFFF);
    }

    public static void draw(DrawContext g, MinecraftClient mc, HotbarCyclerConfig c,
                            HudPart part, Box box, boolean editing) {
        draw(g,mc,c,part,box,editing,-1,-1);
    }

    public static void draw(DrawContext g, MinecraftClient mc, HotbarCyclerConfig c,
                            HudPart part, Box box, boolean editing, int mx, int my) {
        var matrices = g.getMatrices();
        matrices.push();
        try {
            float pulse = !editing && c.animate && HotbarCyclerClient.lastSwap != 0
                    ? Visuals.remaining(HotbarCyclerClient.now() - HotbarCyclerClient.lastSwap, c.slideMs) : 0;
            var icons = new java.util.ArrayList<Icon>();
            float fade = !editing && c.fade && c.mode(part) == HotbarCyclerConfig.Mode.TIMED
                    ? HotbarCyclerClient.opacity(part) : 1;
            float border = fade * (part == COLUMN ? c.columnBorder : part == ROW ? c.rowBorder : c.inventoryBorder) / 100f;
            int accent = c.color();
            int top = box.y();
            matrices.translate(box.x(), top, 0);
            matrices.scale(box.sx(), box.sy(), 1);
            int w = part.slotWidth(c), h = part.slotHeight(c);
            if (part == ROW) {
                if (c.defaultStyle) { marker(g,c,fade,border); return; }
                for (int i = 0; i < 4; i++) {
                    int x = c.horizontal() ? i * (w + 2) : 0;
                    int y = c.horizontal() ? 0 : i * (h + 2);
                    boolean active = (c.horizontal() ? i : 3 - i) == HotbarCyclerClient.getCurrentPage();
                    int ink = active ? 0xDD000000 | (c.accent == 0 ? 0xFFFFFF : accent) : 0x77FFFFFF;
                    if (active) g.fill(x, y, x+w, y+h, alpha(ink, fade * c.rowFill / 100f));
                    outline(g, x, y, w, h, alpha(ink, border));
                }
                return;
            }
            int selected = mc.player == null ? 0 : mc.player.getInventory().selectedSlot;
            if (part == COLUMN) {
                ItemStack a = stack(mc, selected + 9), b = stack(mc, selected + 18), d = stack(mc, selected + 27);
                if (!editing && !c.showEmptyColumns && a.isEmpty() && b.isEmpty() && d.isEmpty()) return;
                if (c.defaultStyle) strip(g,0,0,part.baseWidth(c),part.baseHeight(c),3,c.verticalColumn,border);
                for (int i = 0; i < 3; i++) {
                    int x = c.verticalColumn ? 0 : i * (w + 2);
                    int y = c.verticalColumn ? i * (h + 2) : 0;
                    float slide = moving(c, selected) ? pulse * HotbarCyclerClient.turns : 0;
                    slot(icons, c, g, c.verticalColumn ? 0 : slide*(w+2), c.verticalColumn ? slide*(h+2) : 0, c.columnItems, false, i == 0 ? a : i == 1 ? b : d, x, y, w, h,
                            alpha(dark(c.columnPreviewAlpha), fade), alpha(i == 2 && !d.isEmpty() ? 0xAAFFFFFF : 0x55FFFFFF, border), false, accent, border);
                }
                renderIcons(g, mc, c, box, icons, editing, fade, part,mx,my);
                return;
            }
            int bg = alpha(dark(c.inventoryOverlayAlpha), fade);
            int padding = Math.max(0, c.inventoryOverlayHotbarPadding);
            int bottom = 6 + 3 * h + 2 * c.gap;
            int width = part.baseWidth(c), height = part.baseHeight(c);
            if (!c.defaultStyle && bg >>> 24 != 0) g.fill(0,0,width,height,bg);
            if (!c.defaultStyle && padding >= 2) {
                int y = bottom + padding / 2;
                g.fill(6, y, width - 6, y + 1, alpha(0x66FFFFFF, border));
            }
            int next = c.highlightNext ? Cycling.steps(c.locked, -1, true, c.skipEmptyRows,
                    index -> !stack(mc, index).isEmpty()) : 0;
            for (int row = 0; row < 4; row++) {
                boolean bar = row == 3;
                int y = bar ? bottom + padding : 6 + row * (h + c.gap);
                if (c.defaultStyle && c.gap <= 2) {
                    int length = columns(c)*w + (columns(c)-1)*c.gap;
                    strip(g,5,y-1,length+2,h+2,columns(c),false,border);
                }
                for (int col = 0; col < columns(c); col++) {
                    int index = bar ? col : 9 * (row + 1) + col;
                    int x = 6 + col * (w + c.gap);
                    boolean marked = (c.highlightColumn && col == selected) || (!bar && next == row + 1 && !c.locked(col));
                    int edge = marked ? 0xDD000000 | accent : bar ? 0x88FFFFFF : 0x55FFFFFF;
                    int from = Math.floorMod(row + HotbarCyclerClient.turns, 4);
                    int sourceY = from == 3 ? bottom + padding : 6 + from * (h + c.gap);
                    float delta = moving(c, col) ? (sourceY - y) * pulse : 0;
                    if (c.defaultStyle && c.gap > 2) strip(g,x-1,y-1,w+2,h+2,1,false,border);
                    slot(icons, c, g, 0, delta, c.inventoryItems, marked, stack(mc, index), x, y, w, h, bg, alpha(edge, border),
                            bar && col == selected, accent, border);
                    if (bar && c.locked(col)) g.fill(x + 2, y + 2, x + 6, y + 5, alpha(0xFFFFDC73, fade));
                }
            }
            if (c.equipment) {
                int cell = Math.max(12, (bottom + padding + h - 6) / 5);
                for (int i = 0; i < 5; i++) {
                    ItemStack item = mc.player == null ? ItemStack.EMPTY : mc.player.getEquippedStack(switch (i) {
                        case 0 -> EquipmentSlot.HEAD;
                        case 1 -> EquipmentSlot.CHEST;
                        case 2 -> EquipmentSlot.LEGS;
                        case 3 -> EquipmentSlot.FEET;
                        default -> EquipmentSlot.OFFHAND;
                    });
                    if (c.defaultStyle) strip(g,width-w-6,6+i*cell,w,cell-1,1,false,border);
                    slot(icons, c, g, 0, 0, c.inventoryItems, false, item, width - w - 6, 6 + i * cell, w, cell - 1, bg, alpha(0x99FFFFFF, border), false, accent, border);
                }
            }
            renderIcons(g, mc, c, box, icons, editing, fade, part,mx,my);
            if (c.totals) details(g, mc, c, selected, bottom + padding + h + 4);
        } finally {
            matrices.pop();
        }
    }

    private record Icon(ItemStack item, float x, float y, int w, int h, int opacity) {}

    private static void slot(java.util.List<Icon> icons, HotbarCyclerConfig c, DrawContext g,
                             float dx, float dy, int opacity, boolean marked, ItemStack item, int x, int y,
                             int w, int h, int bg, int edge, boolean selected, int accent, float border) {
        if (c.defaultStyle) {
            if (marked) g.fill(x+1,y+1,x+w-1,y+h-1,alpha(0x44000000 | accent,border));
            if (selected) selection(g,x-2,y-2,w+4,h+3,border);
        } else {
            if (bg >>> 24 != 0) g.fill(x,y,x+w,y+h,bg);
            if (selected) g.fill(x,y,x+w,y+h,alpha(0x33000000 | accent,border));
            outline(g,x,y,w,h,selected ? alpha(0xBB000000 | accent,border) : edge);
        }
        if (!item.isEmpty() && opacity > 0) icons.add(new Icon(item,x+dx,y+dy,w,h,opacity));
    }

    private static void renderIcons(DrawContext g, MinecraftClient mc, HotbarCyclerConfig c, Box box,
                                    java.util.List<Icon> icons, boolean editing, float fade, HudPart part, int mx, int my) {
        var m = g.getMatrices();

        float localX = (mx-box.x())/box.sx(), localY = (my-box.y())/box.sy();
        ItemStack hover = ItemStack.EMPTY;
        g.enableScissor(box.x(),box.y(),box.x()+box.w(),box.y()+box.h());
        try {
            for (Icon icon : icons) {
                int opacity = Math.round(icon.opacity * fade);
                if (opacity <= 0) continue;
                if (editing && c.itemNames && localX >= icon.x && localX < icon.x + icon.w
                        && localY >= icon.y && localY < icon.y + icon.h) hover = icon.item;
                float size = Math.min(box.sx(),box.sy()) * Math.min(1,Math.min(icon.w,icon.h)/16f);
                m.push();
                try {
                    m.translate(icon.x + icon.w/2f, icon.y + icon.h/2f, 0);
                    m.scale(size/box.sx(), size/box.sy(), 1);
                    g.setShaderColor(1,1,1,opacity / 100f);
                    try { g.drawItemWithoutEntity(icon.item,-8,-8); }
                    finally { g.setShaderColor(1,1,1,1); }
                    if (fade > .25f) g.drawItemInSlot(mc.textRenderer,icon.item,-8,-8);
                    if (c.wearWarning) {
                        int warn = Visuals.warning(icon.item.getMaxDamage(),icon.item.getDamage(),c.warningPercent);
                        if (warn != 0) g.fill(3,-8,8,-5,alpha(warn,fade));
                    }
                } finally { m.pop(); }
            }
        } finally { g.disableScissor(); }
        if (!hover.isEmpty()) g.drawTooltip(mc.textRenderer, hover.getName(),mx,my);
    }
}
