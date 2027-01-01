package com.example.hotbarcycler;

import java.util.function.IntPredicate;

/** Inventory indices 0..8 are hotbar slots. Rows 1..3 run from top to bottom. */
public final class Cycling {
    private Cycling() {}

    public static int steps(int locked, int column, boolean next, boolean skip, IntPredicate occupied) {
        for (int step = 1; step <= 3; step++) {
            int row = next ? step : 4 - step;
            for (int i = 0; i < 9; i++) {
                if (column >= 0 ? i != column : (locked & (1 << i)) != 0) continue;
                if (!skip || occupied.test(row * 9 + i)) return step;
            }
        }
        return 0;
    }

    public static int distance(int current, int target) {
        int delta = (target - current + 4) % 4;
        return delta == 3 ? -1 : delta;
    }

    public static int direction(int x, int y) {
        if (Math.max(Math.abs(x), Math.abs(y)) < 16000) return -1;
        if (Math.abs(x) > Math.abs(y)) return x > 0 ? 1 : 3;
        return y > 0 ? 0 : 2;
    }

    public static final class Visibility {
        private boolean toggled;
        private boolean held;
        private long until, changed;
        public void reset(boolean initial) {
            toggled = initial;
            held = false;
            until = changed = 0;
        }
        public void input(HotbarCyclerConfig.Mode mode, boolean down, boolean pressed, long now, int seconds) {
            held = down;
            if (pressed && mode == HotbarCyclerConfig.Mode.TOGGLE) toggled = !toggled;
            if (pressed && mode == HotbarCyclerConfig.Mode.TIMED) pulse(now, seconds);
        }
        public void afterSwap(long now, int seconds, boolean autoHide) {
            if (autoHide) toggled = false;
            pulse(now, seconds);
        }
        public void pulse(long now, int seconds) {
            changed = now;
            until = now + 1000L * Math.max(1, Math.min(15, seconds));
        }
        public boolean visible(HotbarCyclerConfig.Mode mode, long now) {
            return switch (mode) {
                case ALWAYS -> true;
                case TOGGLE -> toggled;
                case HOLD -> held;
                case TIMED -> now < until;
                case OFF -> false;
            };
        }
        public float transition(long now) {
            return changed == 0 ? 0 : Math.max(0, 1 - (now - changed) / 140f);
        }
        public float opacity(long now) { return Math.max(0, Math.min(1, (until - now) / 350f)); }
    }
}
