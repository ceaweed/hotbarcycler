package com.example.hotbarcycler;

/** Optional, read-only GLFW gamepad support. Other input mods can always use the key mappings. */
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

    public static int modifier(HotbarCyclerConfig c) {
        return switch (c.modifierButton) { case 1 -> LB; case 2 -> BACK; default -> LS; };
    }

    public static int wheel(HotbarCyclerConfig c) { return c.wheelButton == 1 ? RB : RS; }

    private static final int[] MASKS = {A, B, X, Y, LB, RB, BACK, START, 0, LS, RS, UP, RIGHT, DOWN, LEFT};

    static int decode(java.nio.ByteBuffer keys, float left, float right) {
        int bits = 0;
        for (int i = 0; i < MASKS.length; i++) if (keys.get(i) != 0) bits |= MASKS[i];
        if (left > 0) bits |= LT;
        if (right > 0) bits |= RT;
        return bits;
    }

    public static void poll(boolean enabled) {
        previous = buttons;
        buttons = 0;
        direction = -1;
        boolean wasConnected = connected;
        connected = false;
        if (!enabled || unavailable) return;
        if (!wasConnected && System.currentTimeMillis() < nextSearch) return;
        try (var stack = org.lwjgl.system.MemoryStack.stackPush()) {
            var state = org.lwjgl.glfw.GLFWGamepadState.malloc(stack);
            for (int i = 0; i <= org.lwjgl.glfw.GLFW.GLFW_JOYSTICK_LAST; i++) {
                int id = (slot + i) % (org.lwjgl.glfw.GLFW.GLFW_JOYSTICK_LAST + 1);
                if (!org.lwjgl.glfw.GLFW.glfwGetGamepadState(id, state)) continue;
                buttons = decode(state.buttons(), state.axes(4), state.axes(5));
                direction = Cycling.direction(Math.round(32767 * state.axes(2)), Math.round(-32767 * state.axes(3)));
                if (!wasConnected || id != slot) {
                    previous = buttons;
                    repeat = 0;
                } else repeat = previous == buttons ? repeat + 1 : 0;
                slot = id;
                connected = true;
                return;
            }
            nextSearch = System.currentTimeMillis() + 1000;
        } catch (LinkageError | RuntimeException e) {
            unavailable = true;
            org.slf4j.LoggerFactory.getLogger("hotbarcycler").warn("Gamepad polling unavailable", e);
        }
    }
}
