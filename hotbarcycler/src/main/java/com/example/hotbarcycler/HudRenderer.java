package com.example.hotbarcycler;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import static com.example.hotbarcycler.HudPart.*;

/** Shared by the hotbar mixin and the layout screen. */
public final class HudRenderer {
    private HudRenderer() {}

    public static void outline(DrawContext g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + 1, color);
        g.fill(x, y + h - 1, x + w, y + h, color);
        g.fill(x, y, x + 1, y + h, color);
        g.fill(x + w - 1, y, x + w, y + h, color);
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

    public static void draw(DrawContext g, MinecraftClient mc, HotbarCyclerConfig c,
                            HudPart part, Box box, boolean editing) {
        var matrices = g.getMatrices();
        matrices.pushMatrix();
        try {
            matrices.translate(box.x(), box.y());
            matrices.scale(box.sx(), box.sy());
            int w = part.slotWidth(c), h = part.slotHeight(c);
            if (part == ROW) {
                for (int i = 0; i < 4; i++) {
                    int y = i * (h + 2);
                    boolean active = 3 - i == HotbarCyclerClient.getCurrentPage();
                    if (active) g.fill(0, y, w, y + h, 0xAAFFFFFF);
                    outline(g, 0, y, w, h, active ? 0xAAFFFFFF : 0x55FFFFFF);
                }
                return;
            }
            int selected = mc.player == null ? 0 : mc.player.getInventory().getSelectedSlot();
            if (part == COLUMN) {
                ItemStack a = stack(mc, selected + 9), b = stack(mc, selected + 18), d = stack(mc, selected + 27);
                if (!editing && !c.showEmptyColumns && a.isEmpty() && b.isEmpty() && d.isEmpty()) return;
                for (int i = 0; i < 3; i++) {
                    slot(g, mc, box, i == 0 ? a : i == 1 ? b : d, i * (w + 2), 0, w, h,
                         dark(c.columnPreviewAlpha), i == 2 && !d.isEmpty() ? 0xAAFFFFFF : 0x55FFFFFF, false);
                }
                return;
            }
            int bg = dark(c.inventoryOverlayAlpha);
            int padding = Math.max(0, c.inventoryOverlayHotbarPadding);
            int bottom = 6 + 3 * h + 4;
            if (bg >>> 24 != 0) g.fill(0, 0, part.baseWidth(c), part.baseHeight(c), bg);
            if (padding >= 2) {
                int y = bottom + padding / 2;
                g.fill(6, y, part.baseWidth(c) - 6, y + 1, 0x44FFFFFF);
            }
            for (int row = 0; row < 4; row++) {
                boolean bar = row == 3;
                int y = bar ? bottom + padding : 6 + row * (h + 2);
                for (int col = 0; col < columns(c); col++) {
                    int index = bar ? col : 9 * (row + 1) + col;
                    slot(g, mc, box, stack(mc, index), 6 + col * (w + 2), y, w, h,
                         bg, bar ? 0x88FFFFFF : 0x55FFFFFF, bar && col == selected);
                }
            }
        } finally {
            matrices.popMatrix();
        }
    }

    private static void slot(DrawContext g, MinecraftClient mc, Box box, ItemStack item, int x, int y,
                             int w, int h, int bg, int edge, boolean selected) {
        if (bg >>> 24 != 0) g.fill(x, y, x + w, y + h, bg);
        if (selected) g.fill(x, y, x + w, y + h, 0x3300AAFF);
        outline(g, x, y, w, h, selected ? 0xBB00AAFF : edge);
        if (!item.isEmpty()) {
            // Compensate for rectangular slots so icons and counts stay square.
            float size = Math.min(box.sx(), box.sy());
            var m = g.getMatrices();
            m.pushMatrix();
            try {
                m.translate(x + w / 2f, y + h / 2f);
                m.scale(size / box.sx(), size / box.sy());
                g.drawItemWithoutEntity(item, -8, -8);
                g.drawStackOverlay(mc.textRenderer, item, -8, -8);
            } finally {
                m.popMatrix();
            }
        }
    }
}
