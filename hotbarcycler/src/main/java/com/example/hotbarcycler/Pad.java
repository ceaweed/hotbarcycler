package com.example.hotbarcycler;

/** Optional, read-only Windows XInput support. Other input mods can always use the key mappings. */
public final class Pad {
    private Pad() {}
    public static final int UP=1, DOWN=2, LEFT=4, RIGHT=8, START=16, BACK=32, LS=64, RS=128,
            LB=256, RB=512, A=4096, B=8192, X=16384, Y=32768, LT=65536, RT=131072;
    private static int buttons, previous, repeat, slot;
    private static boolean unavailable, connected;
    private static long nextSearch;
    public static int direction = -1;
    public static boolean down(int key) { return (buttons & key) != 0; }
    public static boolean pressed(int key) { return down(key) && (previous & key) == 0; }
    public static boolean repeating(int key) { return pressed(key) || (down(key) && repeat >= 8 && repeat % 2 == 0); }
    public static boolean connected() { return connected; }

    public static void poll(boolean enabled) {
        previous = buttons;
        buttons = 0;
        direction = -1;
        boolean wasConnected = connected;
        connected = false;
        if (!enabled || unavailable || !System.getProperty("os.name", "").startsWith("Windows")) return;
        if (!wasConnected && System.currentTimeMillis() < nextSearch) return;
        try {
            for (int i = 0; i < 4; i++) {
                int id = (slot + i) % 4;
                if (Windows.read(id)) {
                    slot = id;
                    connected = true;
                    if (!wasConnected) previous = buttons;
                    repeat = previous == buttons ? repeat + 1 : 0;
                    return;
                }
            }
            nextSearch = System.currentTimeMillis() + 1000;
        } catch (LinkageError | RuntimeException e) {
            unavailable = true;
        }
    }

    private static final class Windows {
        private static final com.sun.jna.Memory state = new com.sun.jna.Memory(16);
        private static final com.sun.jna.Function getState =
                com.sun.jna.NativeLibrary.getInstance("XInput1_4").getFunction("XInputGetState", com.sun.jna.Function.ALT_CONVENTION);

        static boolean read(int id) {
            if (getState.invokeInt(new Object[]{id, state}) != 0) return false;
            buttons = Short.toUnsignedInt(state.getShort(4));
            if (Byte.toUnsignedInt(state.getByte(6)) > 120) buttons |= LT;
            if (Byte.toUnsignedInt(state.getByte(7)) > 120) buttons |= RT;
            direction = Cycling.direction(state.getShort(12), state.getShort(14));
            return true;
        }
    }
}
