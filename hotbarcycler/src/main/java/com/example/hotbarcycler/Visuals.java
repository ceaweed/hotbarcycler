package com.example.hotbarcycler;

import static com.example.hotbarcycler.HudPart.*;

public final class Visuals {
    private Visuals() {}

    public static int tint(int percent) {
        int alpha = Math.round(255 * Math.min(100, Math.max(0, percent)) / 100f);
        return alpha * 0x01010101; // premultiplied item atlas
    }

    public static float remaining(long elapsed, int duration) {
        float t = Math.min(1f, Math.max(0f, elapsed / (float)Math.max(1, duration)));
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

}
