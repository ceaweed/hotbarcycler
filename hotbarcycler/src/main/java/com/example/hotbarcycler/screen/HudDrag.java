package com.example.hotbarcycler.screen;

import com.example.hotbarcycler.HotbarCyclerConfig;
import com.example.hotbarcycler.HudPart;
import com.example.hotbarcycler.HudPart.Box;
import com.example.hotbarcycler.HudPart.Handle;
import net.minecraft.client.input.MouseButtonEvent;

/** Keep the original bounds and handle until the primary button is released. */
final class HudDrag {
    private HudPart part;
    private Box start;
    private Handle handle;
    private double pressX, pressY;

    private static boolean primary(MouseButtonEvent event) {
        return event.button() == com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT;
    }

    boolean active() { return part != null; }
    Handle handle() { return handle; }

    void cancel() {
        part = null;
        start = null;
        handle = null;
    }

    boolean press(MouseButtonEvent event, HudPart target, Box box) {
        if (!primary(event) || !box.contains(event.x(), event.y())) return false;
        part = target;
        start = box;
        pressX = event.x();
        pressY = event.y();
        handle = start.handle(pressX, pressY);
        return true;
    }

    boolean move(MouseButtonEvent event, HotbarCyclerConfig draft, int width, int height) {
        if (!active() || !primary(event)) return false;
        part.drag(draft, width, height, start, handle, event.x() - pressX, event.y() - pressY);
        return true;
    }

    boolean release(MouseButtonEvent event, HotbarCyclerConfig draft, int width, int height) {
        if (!active() || !primary(event)) return false;
        if (event.x() != pressX || event.y() != pressY) move(event, draft, width, height);
        else if (!part.box(draft, width, height).equals(start)) move(event, draft, width, height);
        cancel();
        return true;
    }
}
