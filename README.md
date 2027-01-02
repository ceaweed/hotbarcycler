# Hotbar Cycler for Minecraft 1.21.11 (Fabric)

Keep a pickaxe, torches, food and a shovel in one column. Cycle through them without opening your inventory, or change all nine hotbar slots together. The on-screen previews show what you can reach next.

## 1.9.0

Open Settings and choose **Column Preview**, **Row Indicator** or **Inventory Overlay**. Use **Arrange HUD** to move and resize them. Each preview has its own **Style** tab. Use **Stack** in the editor to switch between horizontal and vertical previews.

## Install the right build

1. Install Fabric Loader (at least 0.15.4 on 1.x) and Fabric API for your Minecraft version. Back up `config/hotbarcycler.json` before upgrading.
2. Put **one** matching Hotbar Cycler JAR in your instance's `mods` folder. Replace the old JAR. For Minecraft 26.4.1 use the separate 26.4.1 build.
3. Open **Options > Controls > Key Binds > Hotbar Cycler**. The keys start unassigned. Bind **Open Settings**, **Column: Rotate Up**, **Column: Rotate Down** and **Toggle Inventory Overlay** first. Mod Menu is optional.

| Minecraft source branches | Java |
| --- | --- |
| [1.20.1](https://github.com/ceaweed/hotbarcycler/tree/1.20.1) | 17 |
| [1.21.1](https://github.com/ceaweed/hotbarcycler/tree/1.21.1) / [1.21.10](https://github.com/ceaweed/hotbarcycler/tree/1.21.10) / [1.21.11](https://github.com/ceaweed/hotbarcycler/tree/1.21.11) | 21 |
| [26.1](https://github.com/ceaweed/hotbarcycler/tree/26.1) / [26.2](https://github.com/ceaweed/hotbarcycler/tree/26.2) / [26.3](https://github.com/ceaweed/hotbarcycler/tree/26.3) / [26.4](https://github.com/ceaweed/hotbarcycler/tree/26.4) / [26.4.1](https://github.com/ceaweed/hotbarcycler/tree/26.4.1) | 25 |

For **1.21.1 multiplayer** install the matching mod on the server too. The other versions use normal client inventory swaps. Cycling changes actual inventory stacks and pauses in screens, containers and spectator mode. The game keeps running while you edit.

## Try your first cycle

Put a pickaxe in hotbar slot 1. Put a shovel, torches and food above it, from top to bottom. Select slot 1 and press **Column: Rotate Up**. The shovel moves into your hand. Press **Column: Rotate Down** to bring the pickaxe back. The other eight hotbar slots stay put.

| Control | What it does |
| --- | --- |
| Row: Rotate Up | Bring the top inventory row into the unlocked hotbar slots. Formerly called Next Hotbar Row. |
| Row: Rotate Down | Bring the bottom inventory row into the unlocked hotbar slots. Formerly called Previous Hotbar Row. |
| Select Hotbar Row 1 through 4 | Go directly to a numbered page. The current hotbar starts as page 1 on join. |
| Column: Rotate Up / Down | Bring the top or bottom inventory stack into the selected hotbar slot. |
| Toggle Column Preview | Show the three items above the selected slot. |
| Toggle Row Indicator | Show four squares marking the active page. |
| Toggle Inventory Overlay | Show the inventory without opening it. Press again to hide it. |
| Open Settings | Edit your HUD and cycling preferences. |

The overlay is read-only. Open the regular inventory to rearrange stacks. Row numbers track rotations rather than saved loadouts. Changing columns, moving stacks or reconnecting can change what you find on a page.

## Settings

Bind **Open Settings** in Minecraft Controls. The first three buttons open the settings for **Column Preview**, **Row Indicator** and **Inventory Overlay**. You can also open this screen from Mod Menu. You do not need to click a HUD element first.

- **Show** sets when a preview appears. Toggle switches with each key press. Hold shows it while pressed. Always and Hidden are persistent. After cycling shows it briefly after a swap or key press. The timer is shared. Inventory's Toggle mode can also close after swapping.
- **Size** changes slot dimensions. **Style** switches the frame and adjusts opacity. Transparent also has a background setting. Counts stay readable until icons are hidden. Oversized models rendered outside the normal item atlas may stay opaque.
- **Position** (Column and Row) or **Place** (Inventory) controls how a preview follows the window when resized. Pick Reset position and size to start over.
- Inventory also has **Info** for highlights and selected item totals, **Gear** for equipment, and **Color** for spacing and accent color.

Back keeps the draft. Save applies every change. Cancel on the home screen or editor discards the draft. Esc returns to the main menu from the editor or a submenu. Esc on the main menu cancels.

## Arrange HUD

Choose **Arrange HUD** for direct editing. Drag a center to move, an edge to stretch one axis, or a corner to resize proportionally. Scroll to zoom. Use the toolbar to move a single pixel, select overlapping elements, undo or redo. Menu returns to settings. Hidden previews remain visible while editing.

Select **Column** or **Row** in the editor and click **Stack: Horizontal** or **Stack: Vertical**. The label shows the current direction. Click it to switch. The same control appears under **Show** for free previews. Inventory keeps its grid. Turning a snapped row horizontal returns it to its saved Free placement. Use Undo to restore the snap or Save to keep your changes.

### HUD style and hotbar snapping

Open **HUD styles & effects > Styles** to pick a preset. **Default** gives the hotbar and previews a silver frame. **Dark Mode** uses charcoal and a bright selected slot. **Better Vanilla** uses your resource pack's hotbar textures. **Transparent** keeps the Minecraft hotbar and clears the preview backgrounds. **Vanilla** hides the previews while leaving cycling available.

New installations start with Default. Upgrading from 1.8.1 keeps your saved preview styles and positions. The original Default preview frame is now called Better Vanilla. The separate experimental Silver and Themes files are not imported. Choose a preset before making individual adjustments. Each preview has its own Style tab, and the hotbar has a separate setting under Styles.

For hotbar frames with a clear inventory, set **Column Preview > Style** and **Row Indicator > Style** to **Default**. Set **Inventory Overlay > Style** to **Transparent** with **Background** at **0%**. Choose **Back** between previews and **Save** when finished.

For a narrow four-section meter beside the hotbar, choose **Row Indicator > Style > Default**, then **Row Indicator > Position > Left of hotbar** with a gap of zero. The white segment marks the active row. You can also choose **Right of hotbar** or increase **Gap from hotbar** to clear a decorative border or offhand slot. Try **Arrange HUD** before saving.

Presets with previews dock the indicator on the left. Choose **Free** to detach it. Snapping temporarily fits the indicator to the standard 22-pixel hotbar height. Switching back to Free restores your previous placement. Moving or resizing the snapped indicator in the editor detaches it and starts a new free placement. Mods that relocate the bar or draw their own textures may need Free placement or Transparent styling.

### Arrange equipment

Open **Inventory Overlay > Gear** and enable **Show equipment**. In **Arrange HUD**, drag the four armor slots as a group or move the offhand slot separately. The picker also lets you select Armor or Offhand and use the arrow and scale buttons. Use **Reset** on either piece to attach it again. Both follow the inventory overlay's visibility.

## HUD styles & effects

- **Details** enables editor hover names and durability warnings. Amber means durability has reached your threshold, red means half that threshold or less.
- **Hide** can temporarily hide the previews while swimming, riding or in combat. The five-second combat timer uses recent damage and swings aimed at living entities, so it can trigger on environmental damage or a miss.
- **Guides** shows an orange area in the editor for the usual health, armor, food, experience and hotbar positions. It is a guide, so you can still place previews there. Extra health rows and other mods can extend outside it.
- **Motion** has four independent switches for Minecraft hotbar, Row indicator, Column preview and Inventory overlay. New installations enable all four. Upgrades carry the previous Slide items preference to each switch. To animate only the hotbar, leave Minecraft hotbar on and turn the other three off.
- **Timing** adjusts slide duration from 75 to 500 ms and controls fading for timed previews. A row change slides the active marker and unlocked hotbar slots. A column change moves just that slot in the hotbar and leaves the row marker alone. Select **Save** to keep the changes.

### Cycling

Skip empty rows or skip empty slots when rotating one column. A row counts as empty when its unlocked slots are empty. Direct page selection still reaches empty pages. Under **Locked hotbar slots**, click a number to switch between Free and Fixed. A fixed column stays put on row changes. You can still rotate it directly. A gold mark indicates a fixed slot in the inventory overlay.

Enable Play a click for audible swap feedback.

### Playing with a controller

Use your controller mod to assign the standard Minecraft key bindings. Try D-pad up and down for column rotation and left and right for row cycling.

The old Gamepad menu is gone. Built-in controller polling is off by default. If you enabled it in an earlier version, the existing shortcuts still work. To disable them, close Minecraft, set `"controller": false` in `config/hotbarcycler.json`, then restart. This avoids processing the same input twice when using another controller mod.

## Build and check

Switch to the branch matching your game and enter the `hotbarcycler` directory. Run `gradlew.bat build` on Windows or `sh gradlew build` on Linux or macOS with the Java version listed above. The build runs standalone checks for the HUD layout, cycling and settings. Use the mod JAR in `build/libs`, excluding sources.

For a quick game test, start in a spare world. Try a column and its reverse, lock slot 1 and cycle a row, choose Arrange HUD, drag and resize each preview, then save and reopen. Check the layout after a GUI scale change. Try the timed preview and switch back to Toggle if you prefer manual control.
