package com.example.hotbarcycler;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Persistent config for Hotbar Cycler. Saved to config/hotbarcycler.json.
 * All offsets are GUI (scaled) pixels.  +X = right,  +Y = down.
 */
public class HotbarCyclerConfig {
    private static final org.slf4j.Logger LOGGER = org.slf4j.LoggerFactory.getLogger("hotbarcycler");

    public boolean showColumnPreview       = true;
    public boolean showEmptyColumns        = false;
    public int     columnPreviewOffsetX    = 129;
    public int     columnPreviewOffsetY    = 0;
    public int     columnPreviewSlotWidth  = 20;
    public int     columnPreviewSlotHeight = 20;
    /** Background opacity for column preview slots (0 = invisible, 255 = opaque). */
    /** 0 = transparent style. 255 = solid dark fill. */
    public int     columnPreviewAlpha = 0;

    public boolean showRowIndicator        = true;
    public int     rowIndicatorOffsetX     = 0;
    public int     rowIndicatorOffsetY     = 0;
    public int     rowIndicatorSquareW     = 5;
    public int     rowIndicatorSquareH     = 5;

    /** X offset from screen centre for the overlay panel. */
    public int     inventoryOverlayOffsetX = 0;
    /** Y offset from screen centre for the overlay panel. */
    public int     inventoryOverlayOffsetY = 0;
    /** Pixel size of each inventory slot. */
    public int     inventoryOverlaySlotSize = 20;
    /** Number of slots per row (1–9). Vanilla inventory uses 9. */
    public int     inventoryOverlaySlotsPerRow = 9;
    /** Extra pixels of gap between the 3 inventory rows and the hotbar row at the bottom. */
    public int     inventoryOverlayHotbarPadding = 6;
    /** Background opacity for the inventory overlay panel (0 = invisible, 255 = opaque). */
    /** 0 = transparent-inventory style (world shows through). 255 = solid dark panel. */
    /** 0 = transparent style. 255 = solid dark fill. */
    public int     inventoryOverlayAlpha = 0;

    private static final Gson   GSON      = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE_NAME = "hotbarcycler.json";
    private static HotbarCyclerConfig instance;

    private void normalize() {
        migrateStyles();
        migrateMotion();
        slideMs = Math.max(75, Math.min(500,slideMs));
        if (hotbar == null) hotbar = Bar.SILVER;
        if (rowDock == null) rowDock = Dock.FREE;
        dockGap = Math.min(64, Math.max(0, dockGap));
        if (columnMode == null) columnMode = Mode.TOGGLE;
        if (rowMode == null) rowMode = Mode.TOGGLE;
        if (inventoryMode == null) inventoryMode = Mode.TOGGLE;
        if (columnAnchor == null) columnAnchor = Anchor.DEFAULT;
        if (rowAnchor == null) rowAnchor = Anchor.DEFAULT;
        if (inventoryAnchor == null) inventoryAnchor = Anchor.DEFAULT;
        gap = Math.max(0, Math.min(12, gap));
        grid = Math.max(2, Math.min(16, grid));
        duration = Math.max(1, Math.min(15, duration));
    }

    public float columnScaleY, rowScaleY, inventoryScaleY;
    public float columnScale = 1f, rowScale = 1f, inventoryScale = 1f;

    // Keep old visibility fields so existing config files still load.
    public enum Mode { TOGGLE, ALWAYS, HOLD, TIMED, OFF }
    public enum Anchor { DEFAULT, TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT, CENTER, HOTBAR }
    public Mode columnMode = Mode.TOGGLE, rowMode = Mode.TOGGLE, inventoryMode = Mode.TOGGLE;
    public Anchor columnAnchor = Anchor.DEFAULT, rowAnchor = Anchor.DEFAULT, inventoryAnchor = Anchor.DEFAULT;
    public boolean showInventoryOnJoin, verticalColumn, horizontalRow, snap, guides;
    public boolean skipEmptyRows, skipEmptySlots, clickSound, fade;
    private Boolean animate; // 1.8.x migration only
    public boolean slideHotbar=true, slideRow=true, slideColumn=true, slideInventory=true;

    void migrateMotion() {
        if (animate == null) return;
        slideHotbar = slideRow = slideColumn = slideInventory = animate;
        animate = null;
    }

    public boolean slides(HudPart part) {
        return switch (part) {
            case COLUMN -> slideColumn;
            case ROW -> slideRow;
            case INVENTORY -> slideInventory;
        };
    }
    public boolean highlightColumn, highlightNext, equipment, totals;
    public boolean hideCombat, hideSwimming, hideRiding, safeZone;
    public boolean itemNames = true, wearWarning = true;
    public int slideMs = 180, warningPercent = 20;
    public enum Dock { FREE, LEFT, RIGHT }
    public Dock rowDock = Dock.FREE;
    public int dockGap;
    public enum Style { TRANSPARENT, DEFAULT, SILVER, DARK }
    // Keep DEFAULT as the old texture-pack style on disk.
    public enum Bar { VANILLA, SILVER, DARK }
    public Bar hotbar = Bar.SILVER;
    public boolean vanillaOnly;
    public enum Theme {
        DEFAULT("Default", Bar.SILVER, Style.SILVER, "Silver frames and a white selection."),
        DARK("Dark Mode", Bar.DARK, Style.DARK, "Charcoal frames with a bright selection."),
        BETTER("Better Vanilla", Bar.VANILLA, Style.DEFAULT, "Your hotbar textures with matching previews."),
        CLEAR("Transparent", Bar.VANILLA, Style.TRANSPARENT, "Your hotbar with clear previews."),
        VANILLA("Vanilla", Bar.VANILLA, null, "Hides all previews. Cycling still works.");

        public final String label, hint;
        final Bar bar;
        final Style style;
        Theme(String label, Bar bar, Style style, String hint) {
            this.label=label; this.bar=bar; this.style=style; this.hint=hint;
        }
    }

    public void applyTheme(Theme theme) {
        vanillaOnly = theme == Theme.VANILLA;
        hotbar = theme.bar;
        if (vanillaOnly) return;
        for (HudPart p : HudPart.values()) setStyle(p, theme.style);
        rowDock = Dock.LEFT;
        dockGap = 0;
        if (theme == Theme.CLEAR) columnPreviewAlpha = inventoryOverlayAlpha = 0;
    }

    public Theme theme() {
        if (vanillaOnly) return Theme.VANILLA;
        for (Theme t : Theme.values()) {
            if (hotbar == t.bar && style(HudPart.COLUMN) == t.style
                    && style(HudPart.ROW) == t.style && style(HudPart.INVENTORY) == t.style)
                return t;
        }
        return null;
    }
    private int configRevision;
    private Boolean defaultStyle; // 1.8.0 only, dropped when the migrated config is saved
    private Style columnStyle, rowStyle, inventoryStyle;

    void migrateStyles() {
        Style previous = Boolean.TRUE.equals(defaultStyle) ? Style.DEFAULT : Style.TRANSPARENT;
        if (columnStyle == null) columnStyle = previous;
        if (rowStyle == null) rowStyle = previous;
        if (inventoryStyle == null) inventoryStyle = previous;
        defaultStyle = null;
    }

    public boolean framed(HudPart part) { return style(part) != Style.TRANSPARENT; }

    public Style style(HudPart part) {
        Style value = switch (part) {
            case COLUMN -> columnStyle;
            case ROW -> rowStyle;
            case INVENTORY -> inventoryStyle;
        };
        return value != null ? value : Boolean.TRUE.equals(defaultStyle) ? Style.DEFAULT : Style.TRANSPARENT;
    }

    public void setFramed(HudPart part, boolean enabled) {
        setStyle(part, enabled ? Style.DEFAULT : Style.TRANSPARENT);
    }

    public void setStyle(HudPart part, Style value) {
        switch (part) {
            case COLUMN -> columnStyle = value;
            case ROW -> rowStyle = value;
            case INVENTORY -> inventoryStyle = value;
        }
    }

    public boolean docked() { return rowDock == Dock.LEFT || rowDock == Dock.RIGHT; }
    public boolean horizontal() { return !docked() && horizontalRow; }

    public boolean autoHide, padPreviews;
    public int columnItems = 100, inventoryItems = 100, rowFill = 100, modifierButton, wheelButton;
    public Layout custom;
    public Gear.Position armorPos, offhandPos;
    public boolean attachedGear() { return equipment && (armorPos == null || offhandPos == null); }

    /** Saved independently of controls and cycling preferences. */
    public record Layout(int cx, int cy, int rx, int ry, int ix, int iy,
                         float cw, float ch, float rw, float rh, float iw, float ih,
                         Anchor column, Anchor row, Anchor inventory, boolean vertical, boolean horizontal,
                         int columnWidth, int columnHeight, int rowWidth, int rowHeight,
                         int size, int columns, int padding, int spacing, Gear.Position armor, Gear.Position offhand) {
        public void restore(HotbarCyclerConfig c) {
            c.columnPreviewOffsetX = cx; c.columnPreviewOffsetY = cy;
            c.rowIndicatorOffsetX = rx; c.rowIndicatorOffsetY = ry;
            c.inventoryOverlayOffsetX = ix; c.inventoryOverlayOffsetY = iy;
            c.columnScale = cw; c.columnScaleY = ch;
            c.rowScale = rw; c.rowScaleY = rh;
            c.inventoryScale = iw; c.inventoryScaleY = ih;
            c.columnAnchor = column; c.rowAnchor = row; c.inventoryAnchor = inventory;
            c.verticalColumn = vertical; c.horizontalRow = horizontal;
            c.columnPreviewSlotWidth = columnWidth; c.columnPreviewSlotHeight = columnHeight;
            c.rowIndicatorSquareW = rowWidth; c.rowIndicatorSquareH = rowHeight;
            c.inventoryOverlaySlotSize = size; c.inventoryOverlaySlotsPerRow = columns;
            c.inventoryOverlayHotbarPadding = padding; c.gap = spacing; c.armorPos = armor; c.offhandPos = offhand;
            c.normalize();
        }
    }

    public Layout layout() {
        return new Layout(columnPreviewOffsetX, columnPreviewOffsetY, rowIndicatorOffsetX, rowIndicatorOffsetY,
                inventoryOverlayOffsetX, inventoryOverlayOffsetY, columnScale, columnScaleY, rowScale, rowScaleY,
                inventoryScale, inventoryScaleY, columnAnchor, rowAnchor, inventoryAnchor, verticalColumn, horizontalRow,
                columnPreviewSlotWidth, columnPreviewSlotHeight, rowIndicatorSquareW, rowIndicatorSquareH,
                inventoryOverlaySlotSize, inventoryOverlaySlotsPerRow, inventoryOverlayHotbarPadding, gap, armorPos, offhandPos);
    }

    public boolean controller, modifier, wheel;
    public int duration = 3, locked, accent, promptStyle, gap = 2, grid = 4;
    public int columnBorder = 100, rowBorder = 100, inventoryBorder = 100;
    public Mode mode(HudPart part) {
        if (vanillaOnly) return Mode.OFF;
        return switch (part) {
            case COLUMN -> columnMode;
            case ROW -> rowMode;
            case INVENTORY -> inventoryMode;
        };
    }
    public boolean initial(HudPart part) {
        return switch (part) {
            case COLUMN -> showColumnPreview;
            case ROW -> showRowIndicator;
            case INVENTORY -> showInventoryOnJoin;
        };
    }
    public boolean locked(int slot) { return (locked & (1 << slot)) != 0; }
    public int color() {
        return switch (accent) {
            case 1 -> 0xFFD35C;
            case 2 -> 0x54F5BB;
            case 3 -> 0xF28FBC;
            case 4 -> 0xFFFFFF;
            default -> 0x00AAFF;
        };
    }

    public HotbarCyclerConfig copy() {
        return GSON.fromJson(GSON.toJson(this), HotbarCyclerConfig.class);
    }

    public void apply() {
        HotbarCyclerClient.updateVisibility(get(), this);
        instance = this;
        save();
    }

    public static HotbarCyclerConfig get() {
        if (instance == null) instance = load();
        return instance;
    }

    private static HotbarCyclerConfig load() {
        Path path = configPath();
        if (Files.exists(path)) {
            try (Reader r = Files.newBufferedReader(path)) {
                HotbarCyclerConfig cfg = GSON.fromJson(r, HotbarCyclerConfig.class);
                if (cfg != null) {
                    if (cfg.configRevision < 190) {
                        cfg.hotbar = Bar.VANILLA;
                        cfg.configRevision = 190;
                    }
                    cfg.normalize();

                    return cfg; }
            } catch (IOException | com.google.gson.JsonParseException e) {
                LOGGER.warn("Failed to load config, using defaults: {}", e.getMessage());
            }
        }
        HotbarCyclerConfig cfg = new HotbarCyclerConfig();
        cfg.configRevision = 190;
        cfg.applyTheme(Theme.DEFAULT);
        cfg.save();
        return cfg;
    }



    public void save() {
        try {
            Path path = configPath();
            Files.createDirectories(path.getParent());
            try (Writer w = Files.newBufferedWriter(path)) {
                GSON.toJson(this, w);
            }
        } catch (IOException e) {
            LOGGER.warn("Failed to save config: {}", e.getMessage());
        }
    }

    private static Path configPath() {
        return FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);
    }
}
