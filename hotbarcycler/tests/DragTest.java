package com.example.hotbarcycler.screen;

import com.example.hotbarcycler.HotbarCyclerConfig;
import com.example.hotbarcycler.HudPart;
import com.example.hotbarcycler.HudPart.Box;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;

import static com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT;
import static com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_RIGHT;

public class DragTest {
    private static MouseButtonEvent event(int button, double x, double y) {
        return new MouseButtonEvent(x, y, new MouseButtonInfo(button, 0));
    }

    public static void main(String[] args) {
        int w = 800, h = 480;
        for (HudPart part : HudPart.values()) {
            var c = new HotbarCyclerConfig();
            var drag = new HudDrag();
            part.place(c, w, h, 120, 110, 1, 1);
            Box a = part.box(c, w, h);
            double x = a.x() + a.w() / 2.0, y = a.y() + a.h() / 2.0;
            assert !drag.press(event(MOUSE_BUTTON_RIGHT, x, y), part, a);
            assert !drag.press(event(MOUSE_BUTTON_LEFT, 5, 5), part, a);
            assert drag.press(event(MOUSE_BUTTON_LEFT, x, y), part, a);
            assert drag.move(event(MOUSE_BUTTON_LEFT, x + 21, y + 11), c, w, h);
            Box b = part.box(c, w, h);
            assert b.x() == 141 && b.y() == 121;
            assert !drag.release(event(MOUSE_BUTTON_RIGHT, x, y), c, w, h);
            assert drag.active();
            assert drag.release(event(MOUSE_BUTTON_LEFT, x + 35, y + 16), c, w, h);
            Box moved = part.box(c, w, h);
            assert moved.x() == 155 && moved.y() == 126;
            assert moved.w() == a.w() && moved.h() == a.h();
            assert !drag.move(event(MOUSE_BUTTON_LEFT, 5, 5), c, w, h);
            assert moved.equals(part.box(c, w, h));
            for (int axis = 1; axis <= 3; axis++) {
                Box before = part.box(c, w, h);
                x = before.x() + ((axis & 1) == 0 ? before.w() / 2.0 : before.w() - 1);
                y = before.y() + ((axis & 2) == 0 ? before.h() / 2.0 : before.h() - 1);
                assert drag.press(event(MOUSE_BUTTON_LEFT, x, y), part, before);
                assert drag.move(event(MOUSE_BUTTON_LEFT, x + 8, y + 12), c, w, h);
                assert drag.release(event(MOUSE_BUTTON_LEFT, x + 8, y + 12), c, w, h);
                Box after = part.box(c, w, h);
                assert after.x() == before.x() && after.y() == before.y();
                assert (after.w() > before.w()) == ((axis & 1) != 0);
                assert (after.h() > before.h()) == ((axis & 2) != 0);
            }
        }
        System.out.println("Mouse press, drag, release and resize checks passed for all three previews");
    }
}
