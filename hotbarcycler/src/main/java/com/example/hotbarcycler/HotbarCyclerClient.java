package com.example.hotbarcycler;

import com.example.hotbarcycler.screen.HotbarCyclerConfigScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.MinecraftClient;

public class HotbarCyclerClient implements ClientModInitializer {

    // 1.21.1 uses a plain String category (KeyBinding.Category.create was added in 1.21.9)
    private static final String CATEGORY = "key.categories.hotbarcycler";

    // ── Keybindings ───────────────────────────────────────────────────────────
    private static KeyBinding nextHotbarKey;
    private static KeyBinding prevHotbarKey;
    private static KeyBinding nextColumnKey;
    private static KeyBinding prevColumnKey;
    private static KeyBinding openSettingsKey;
    private static KeyBinding toggleColumnPreviewKey;
    private static KeyBinding toggleRowIndicatorKey;
    private static KeyBinding toggleInventoryOverlayKey;
    private static final Cycling.Visibility[] state = {
        new Cycling.Visibility(), new Cycling.Visibility(), new Cycling.Visibility()
    };
    private static final KeyBinding[] rows = new KeyBinding[4];
    private static int currentPage;
    private static boolean wheelOpen;
    private static int wheelTarget = -1;
    public static int getCurrentPage() { return currentPage; }
    public static boolean wheelOpen() { return wheelOpen; }
    public static int wheelTarget() { return wheelTarget; }
    public static long now() { return System.nanoTime() / 1_000_000L; }
    private static boolean visible(HudPart p) {
        return !hidden && state[p.ordinal()].visible(HotbarCyclerConfig.get().mode(p), now());
    }
    public static boolean isColumnPreviewVisible() { return visible(HudPart.COLUMN); }
    public static boolean isRowIndicatorVisible() { return visible(HudPart.ROW); }
    public static boolean isInventoryOverlayVisible() { return visible(HudPart.INVENTORY); }
    public static final Slide slide = new Slide();
    private static final net.minecraft.item.ItemStack[] outgoing = new net.minecraft.item.ItemStack[9];

    public static net.minecraft.item.ItemStack outgoing(int slot) { return outgoing[slot]; }
    static long lastSwap;
    static int swapColumn, turns;
    private static boolean hidden;
    private static int combatTick;
    static float motion(HudPart p) { return state[p.ordinal()].transition(now()); }
    static float opacity(HudPart p) { return state[p.ordinal()].opacity(now()); }

    static void updateVisibility(HotbarCyclerConfig before, HotbarCyclerConfig after) {
        for (HudPart part : HudPart.values()) {
            if (before == null || before.mode(part) != after.mode(part) || before.initial(part) != after.initial(part))
                state[part.ordinal()].reset(after.initial(part));
        }
    }

    @Override public void onInitializeClient() {
        updateVisibility(null, HotbarCyclerConfig.get());
        nextHotbarKey = reg("key.hotbarcycler.next");
        prevHotbarKey = reg("key.hotbarcycler.prev");
        nextColumnKey = reg("key.hotbarcycler.column_next");
        prevColumnKey = reg("key.hotbarcycler.column_prev");
        openSettingsKey = reg("key.hotbarcycler.open_settings");
        toggleColumnPreviewKey = reg("key.hotbarcycler.toggle_column_preview");
        toggleRowIndicatorKey = reg("key.hotbarcycler.toggle_row_indicator");
        toggleInventoryOverlayKey = reg("key.hotbarcycler.toggle_inventory_overlay");
        for (int i = 0; i < rows.length; i++) rows[i] = reg("key.hotbarcycler.row_" + (i + 1));
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            currentPage = 0;
            slide.reset(); java.util.Arrays.fill(outgoing,null); lastSwap = 0; hidden = false; combatTick = 0;
            wheelOpen = false;
            updateVisibility(null, HotbarCyclerConfig.get());
        });

        ClientTickEvents.END_CLIENT_TICK.register(HotbarCyclerClient::tick);
    }

    private static void visibility(HudPart part, KeyBinding key, HotbarCyclerConfig c) {
        boolean press = key.wasPressed();
        while (key.wasPressed()) { /* combine repeated events within one tick */ }
        int face = switch (part) {
            case COLUMN -> Pad.X;
            case ROW -> Pad.Y;
            case INVENTORY -> Pad.A;
        };
        boolean shortcut = c.padPreviews && Pad.down(Pad.modifier(c));
        state[part.ordinal()].input(c.mode(part), key.isPressed() || (shortcut && Pad.down(face)),
                press || (shortcut && Pad.pressed(face)), now(), c.duration);
    }

    private static void tick(MinecraftClient client) {
        HotbarCyclerConfig c = HotbarCyclerConfig.get();
        if (client.currentScreen instanceof HotbarCyclerConfigScreen editor) {
            wheelOpen = false;
            editor.controllerTick(client.isWindowFocused());
            return;
        }
        boolean playing = client.player != null && client.interactionManager != null && client.currentScreen == null && client.isWindowFocused()
                && client.player.currentScreenHandler == client.player.playerScreenHandler && !client.player.isSpectator();
        if (playing) {
            var p = client.player;
            int hit = Math.max(p.getLastAttackTime(), p.getLastAttackedTime());
            if (combatTick > p.age) combatTick = 0;
            if (p.hurtTime > 0 || p.handSwinging && client.targetedEntity instanceof net.minecraft.entity.LivingEntity)
                combatTick = p.age;
            combatTick = Math.max(combatTick, hit);
            hidden = Visuals.hide(c, combatTick > 0 ? p.age - combatTick : -1, p.isSwimming(), p.hasVehicle());
        }
        Pad.poll(playing && c.controller);
        if (!playing) {
            wheelOpen = false;
            return;
        }
        if (openSettingsKey.wasPressed() || (Pad.down(Pad.BACK) && Pad.pressed(Pad.START))) {
            client.setScreen(new HotbarCyclerConfigScreen(null));
            return;
        }
        visibility(HudPart.COLUMN, toggleColumnPreviewKey, c);
        visibility(HudPart.ROW, toggleRowIndicatorKey, c);
        visibility(HudPart.INVENTORY, toggleInventoryOverlayKey, c);
        if (c.wheel && Pad.down(Pad.wheel(c))) {
            wheelOpen = true;
            wheelTarget = Pad.direction;
            return;
        }
        if (wheelOpen) {
            if (Pad.connected() && c.wheel && wheelTarget >= 0) direct(client, c, wheelTarget);
            wheelOpen = false;
            wheelTarget = -1;
            return;
        }
        boolean modified = c.modifier && Pad.down(Pad.modifier(c));
        if (nextHotbarKey.wasPressed() || (modified && Pad.pressed(Pad.RIGHT))) cycle(client, c, -1, true);
        if (prevHotbarKey.wasPressed() || (modified && Pad.pressed(Pad.LEFT))) cycle(client, c, -1, false);
        int col = client.player.getInventory().selectedSlot;
        if (nextColumnKey.wasPressed() || (modified && Pad.pressed(Pad.UP))) cycle(client, c, col, true);
        if (prevColumnKey.wasPressed() || (modified && Pad.pressed(Pad.DOWN))) cycle(client, c, col, false);
        for (int i = 0; i < rows.length; i++) if (rows[i].wasPressed()) direct(client, c, i);
    }

    private static void direct(MinecraftClient client, HotbarCyclerConfig c, int target) {
        if ((c.locked & 511) == 511) return;
        rotate(client, c, -1, Cycling.distance(currentPage, target));
    }

    private static void cycle(MinecraftClient client, HotbarCyclerConfig c, int column, boolean next) {
        int n = Cycling.steps(c.locked, column, next, column < 0 ? c.skipEmptyRows : c.skipEmptySlots,
                index -> !client.player.getInventory().getStack(index).isEmpty());
        // Two turns in either direction are equivalent. Three equal one inverse turn.
        rotate(client, c, column, (next ? 1 : -1) * (n == 3 ? -1 : n));
    }

    private static void rotate(MinecraftClient client, HotbarCyclerConfig c, int column, int amount) {
        if (amount == 0) return;
        if (c.slideHotbar) {
            for (int i=0;i<9;i++) if (Slide.affected(column,c.locked,i))
                outgoing[i] = client.player.getInventory().getStack(i).copy();
        }
        for (int i = 0; i < Math.abs(amount); i++) {
            boolean next = amount > 0;
            if (column >= 0) rotateColumn(client, column, next);
            else {
                if ((c.locked & 511) == 0) ClientPlayNetworking.send(new CycleHotbarPayload(next));
                else for (int iCol = 0; iCol < 9; iCol++) if (!c.locked(iCol)) rotateColumn(client, iCol, next);
                currentPage = (currentPage + (next ? 1 : 3)) % 4;
            }
        }
        long time = now();
        slide.start(column,c.locked,amount,time);
        lastSwap = time; turns = amount; swapColumn = column;
        for (HudPart part : HudPart.values())
            state[part.ordinal()].afterSwap(time, c.duration, c.autoHide && part == HudPart.INVENTORY
                    && c.inventoryMode == HotbarCyclerConfig.Mode.TOGGLE);
        if (c.clickSound) client.getSoundManager().play(net.minecraft.client.sound.PositionedSoundInstance.master(net.minecraft.sound.SoundEvents.UI_BUTTON_CLICK.value(), 1.3f, .3f));
    }

    private static void rotateColumn(MinecraftClient client, int column, boolean next) {
        ClientPlayNetworking.send(new CycleColumnPayload(column, next));
    }

    private static KeyBinding reg(String id) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding(
                id, InputUtil.Type.KEYSYM, InputUtil.UNKNOWN_KEY.getCode(), CATEGORY));
    }
}
