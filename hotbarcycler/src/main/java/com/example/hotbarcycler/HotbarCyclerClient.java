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

    private static int     currentPage             = 0;
    private static boolean columnPreviewVisible    = true;
    private static boolean rowIndicatorVisible     = true;
    private static boolean inventoryOverlayVisible = false;

    public static int     getCurrentPage()            { return currentPage; }
    public static boolean isColumnPreviewVisible()    { return columnPreviewVisible; }
    public static boolean isRowIndicatorVisible()     { return rowIndicatorVisible; }
    public static boolean isInventoryOverlayVisible() { return inventoryOverlayVisible; }

    @Override
    public void onInitializeClient() {
        HotbarCyclerConfig.get();

        nextHotbarKey             = reg("key.hotbarcycler.next");
        prevHotbarKey             = reg("key.hotbarcycler.prev");
        nextColumnKey             = reg("key.hotbarcycler.column_next");
        prevColumnKey             = reg("key.hotbarcycler.column_prev");
        openSettingsKey           = reg("key.hotbarcycler.open_settings");
        toggleColumnPreviewKey    = reg("key.hotbarcycler.toggle_column_preview");
        toggleRowIndicatorKey     = reg("key.hotbarcycler.toggle_row_indicator");
        toggleInventoryOverlayKey = reg("key.hotbarcycler.toggle_inventory_overlay");

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            currentPage             = 0;
            inventoryOverlayVisible = false;
            columnPreviewVisible    = HotbarCyclerConfig.get().showColumnPreview;
            rowIndicatorVisible     = HotbarCyclerConfig.get().showRowIndicator;
        });


        HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR,
                Identifier.fromNamespaceAndPath("hotbarcycler", "previews"),
                (graphics, delta) -> drawHud(graphics));
        ClientTickEvents.END_CLIENT_TICK.register(HotbarCyclerClient::tick);
    }

    private static void drawHud(GuiGraphicsExtractor g) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.player.isSpectator() || client.gui.screen() != null) return;
        if (columnPreviewVisible) draw(g, client, HudPart.COLUMN);
        if (rowIndicatorVisible) draw(g, client, HudPart.ROW);
        if (inventoryOverlayVisible) draw(g, client, HudPart.INVENTORY);
    }

    private static void draw(GuiGraphicsExtractor g, Minecraft client, HudPart part) {
        HotbarCyclerConfig config = HotbarCyclerConfig.get();
        HudRenderer.draw(g, client, config, part, part.box(config, g.guiWidth(), g.guiHeight()), false);
    }

    private static void tick(Minecraft client) {
        if (client.player == null || client.gameMode == null || client.gui.screen() != null
                || client.player.containerMenu != client.player.inventoryMenu || client.player.isSpectator()) return;
        if (openSettingsKey.consumeClick()) {
            client.gui.setScreen(new HotbarCyclerConfigScreen(null));
            return;
        }
        while (toggleColumnPreviewKey.consumeClick()) columnPreviewVisible = !columnPreviewVisible;
        while (toggleRowIndicatorKey.consumeClick()) rowIndicatorVisible = !rowIndicatorVisible;
        while (toggleInventoryOverlayKey.consumeClick()) inventoryOverlayVisible = !inventoryOverlayVisible;
        while (nextHotbarKey.consumeClick()) rotateRows(client, true);
        while (prevHotbarKey.consumeClick()) rotateRows(client, false);
        int slot = client.player.getInventory().getSelectedSlot();
        while (nextColumnKey.consumeClick()) rotateColumn(client, slot, true);
        while (prevColumnKey.consumeClick()) rotateColumn(client, slot, false);
    }

    private static void rotateRows(Minecraft client, boolean next) {
        for (int column = 0; column < 9; column++) rotateColumn(client, column, next);
        currentPage = (currentPage + (next ? 1 : 3)) % 4;
    }

    private static void rotateColumn(Minecraft client, int column, boolean next) {
        int menu = client.player.inventoryMenu.containerId;
        Rotation.apply(column, next, (slot, button) ->
                client.gameMode.handleContainerInput(menu, slot, button, ContainerInput.SWAP, client.player));
    }

    private static KeyMapping reg(String id) {
        return KeyMappingHelper.registerKeyMapping(new KeyMapping(
                id, InputConstants.UNKNOWN.getValue(), CATEGORY));
    }

    // Keep temporary keybind toggles when only the layout changed.
    static void updateVisibility(HotbarCyclerConfig before, HotbarCyclerConfig after) {
        if (before.showColumnPreview != after.showColumnPreview) columnPreviewVisible = after.showColumnPreview;
        if (before.showRowIndicator != after.showRowIndicator) rowIndicatorVisible = after.showRowIndicator;
    }
}
