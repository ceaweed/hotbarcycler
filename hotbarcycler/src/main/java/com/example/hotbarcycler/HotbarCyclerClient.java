package com.example.hotbarcycler;

import com.example.hotbarcycler.screen.HotbarCyclerConfigScreen;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.ContainerInput;

public class HotbarCyclerClient implements ClientModInitializer {
    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath("hotbarcycler", "hotbarcycler"));
    private static KeyMapping nextHotbarKey;
    private static KeyMapping prevHotbarKey;
    private static KeyMapping nextColumnKey;
    private static KeyMapping prevColumnKey;
    private static KeyMapping openSettingsKey;
    private static KeyMapping toggleColumnPreviewKey;
    private static KeyMapping toggleRowIndicatorKey;
    private static KeyMapping toggleInventoryOverlayKey;
    private static final Cycling.Visibility[] state = {
        new Cycling.Visibility(), new Cycling.Visibility(), new Cycling.Visibility()
    };
    private static final KeyMapping[] rows = new KeyMapping[4];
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
    private static final net.minecraft.world.item.ItemStack[] outgoing = new net.minecraft.world.item.ItemStack[9];

    public static net.minecraft.world.item.ItemStack outgoing(int slot) { return outgoing[slot]; }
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
        HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR,
                Identifier.fromNamespaceAndPath("hotbarcycler", "previews"),
                HotbarCyclerClient::drawHud);
        ClientTickEvents.END_CLIENT_TICK.register(HotbarCyclerClient::tick);
    }

    private static void drawHud(GuiGraphicsExtractor g) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.player.isSpectator() || client.gui.screen() != null) return;
        if (wheelOpen) { HudRenderer.wheel(g, client, g.guiWidth(), g.guiHeight()); return; }
        if (hidden) return;
        if (isColumnPreviewVisible()) draw(g, client, HudPart.COLUMN);
        if (isRowIndicatorVisible()) draw(g, client, HudPart.ROW);
        if (isInventoryOverlayVisible()) draw(g, client, HudPart.INVENTORY);
    }

    private static void draw(GuiGraphicsExtractor g, Minecraft client, HudPart part) {
        HotbarCyclerConfig config = HotbarCyclerConfig.get();
        var box = part.box(config, g.guiWidth(), g.guiHeight());
        if (part == HudPart.ROW && config.docked() && client.player != null
                && !client.player.getOffhandItem().isEmpty()) {
            boolean left = client.player.getMainArm() == net.minecraft.world.entity.HumanoidArm.RIGHT;
            if (left == (config.rowDock == HotbarCyclerConfig.Dock.LEFT)) {
                int x = box.x() + (left ? -29 : 29);
                box = new HudPart.Box(Math.max(0,Math.min(x,g.guiWidth()-box.w())),box.y(),box.w(),box.h(),1,1);
            }
        }
        HudRenderer.draw(g, client, config, part, box, false);
        if (part == HudPart.INVENTORY && config.equipment) {
            for (Gear gear : Gear.values()) if (gear.position(config) != null)
                HudRenderer.drawGear(g,client,config,gear,gear.box(config,g.guiWidth(),g.guiHeight()),false,-1,-1);
        }
    }

    private static void visibility(HudPart part, KeyMapping key, HotbarCyclerConfig c) {
        boolean press = key.consumeClick();
        while (key.consumeClick()) { /* combine repeated events within one tick */ }
        int face = switch (part) {
            case COLUMN -> Pad.X;
            case ROW -> Pad.Y;
            case INVENTORY -> Pad.A;
        };
        boolean shortcut = c.padPreviews && Pad.down(Pad.modifier(c));
        state[part.ordinal()].input(c.mode(part), key.isDown() || (shortcut && Pad.down(face)),
                press || (shortcut && Pad.pressed(face)), now(), c.duration);
    }

    private static void tick(Minecraft client) {
        HotbarCyclerConfig c = HotbarCyclerConfig.get();
        if (client.gui.screen() instanceof HotbarCyclerConfigScreen editor) {
            wheelOpen = false;
            editor.controllerTick(client.isWindowActive());
            return;
        }
        boolean playing = client.player != null && client.gameMode != null && client.gui.screen() == null && client.isWindowActive()
                && client.player.containerMenu == client.player.inventoryMenu && !client.player.isSpectator();
        if (playing) {
            var p = client.player;
            int hit = Math.max(p.getLastHurtMobTimestamp(), p.getLastHurtByMobTimestamp());
            if (combatTick > p.tickCount) combatTick = 0;
            if (p.hurtTime > 0 || p.isSwinging() && client.crosshairPickEntity instanceof net.minecraft.world.entity.LivingEntity)
                combatTick = p.tickCount;
            combatTick = Math.max(combatTick, hit);
            hidden = Visuals.hide(c, combatTick > 0 ? p.tickCount - combatTick : -1, p.isSwimming(), p.isPassenger());
        }
        Pad.poll(playing && c.controller);
        if (!playing) {
            wheelOpen = false;
            return;
        }
        if (openSettingsKey.consumeClick() || (Pad.down(Pad.BACK) && Pad.pressed(Pad.START))) {
            client.gui.setScreen(new HotbarCyclerConfigScreen(null));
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
        if (nextHotbarKey.consumeClick() || (modified && Pad.pressed(Pad.RIGHT))) cycle(client, c, -1, true);
        if (prevHotbarKey.consumeClick() || (modified && Pad.pressed(Pad.LEFT))) cycle(client, c, -1, false);
        int col = client.player.getInventory().getSelectedSlot();
        if (nextColumnKey.consumeClick() || (modified && Pad.pressed(Pad.UP))) cycle(client, c, col, true);
        if (prevColumnKey.consumeClick() || (modified && Pad.pressed(Pad.DOWN))) cycle(client, c, col, false);
        for (int i = 0; i < rows.length; i++) if (rows[i].consumeClick()) direct(client, c, i);
    }

    private static void direct(Minecraft client, HotbarCyclerConfig c, int target) {
        if ((c.locked & 511) == 511) return;
        rotate(client, c, -1, Cycling.distance(currentPage, target));
    }

    private static void cycle(Minecraft client, HotbarCyclerConfig c, int column, boolean next) {
        int n = Cycling.steps(c.locked, column, next, column < 0 ? c.skipEmptyRows : c.skipEmptySlots,
                index -> !client.player.getInventory().getItem(index).isEmpty());
        // Two turns in either direction are equivalent. Three equal one inverse turn.
        rotate(client, c, column, (next ? 1 : -1) * (n == 3 ? -1 : n));
    }

    private static void rotate(Minecraft client, HotbarCyclerConfig c, int column, int amount) {
        if (amount == 0) return;
        if (c.slideHotbar) {
            for (int i=0;i<9;i++) if (Slide.affected(column,c.locked,i))
                outgoing[i] = client.player.getInventory().getItem(i).copy();
        }
        for (int i = 0; i < Math.abs(amount); i++) {
            boolean next = amount > 0;
            if (column >= 0) rotateColumn(client, column, next);
            else {
                for (int iCol = 0; iCol < 9; iCol++) if (!c.locked(iCol)) rotateColumn(client, iCol, next);
                currentPage = (currentPage + (next ? 1 : 3)) % 4;
            }
        }
        long time = now();
        slide.start(column,c.locked,amount,time);
        lastSwap = time;
        turns = amount;
        swapColumn = column;
        for (HudPart part : HudPart.values())
            state[part.ordinal()].afterSwap(time, c.duration, c.autoHide && part == HudPart.INVENTORY
                    && c.inventoryMode == HotbarCyclerConfig.Mode.TOGGLE);
        if (c.clickSound) client.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.3f, 0.3f));
    }

    private static void rotateColumn(Minecraft client, int column, boolean next) {
        Rotation.apply(column, next, (slot, button) -> client.gameMode.handleContainerInput(
                client.player.inventoryMenu.containerId, slot, button, ContainerInput.SWAP, client.player));
    }

    private static KeyMapping reg(String id) {
        return KeyMappingHelper.registerKeyMapping(new KeyMapping(
                id, InputConstants.UNKNOWN.getValue(), CATEGORY));
    }
}
