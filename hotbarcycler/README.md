# Hotbar Cycler for Minecraft 1.21.10 (Fabric)

Keep a pickaxe, torches, food and a shovel in one column. Cycle through them without opening your inventory, or change all nine hotbar slots together. The on-screen previews show what you can reach next.

## What's in 1.5.0

This build combines the cycling, preview and controller updates. Your existing key bindings and layout carry over. Built-in gamepad controls are optional. Try the new settings in a spare world before using them in multiplayer.

## Install the right build

1. Install Fabric Loader and Fabric API for your Minecraft version. Back up `config/hotbarcycler.json` before upgrading.
2. Put **one** matching Hotbar Cycler JAR in your instance's `mods` folder. Replace the old JAR. For Minecraft 26.4.1 use the separate 26.4.1 build.
3. Open **Options > Controls > Key Binds > Hotbar Cycler**. The keys start unassigned. Bind **Open Settings**, **Column: Rotate Up**, **Column: Rotate Down** and **Toggle Inventory Overlay** first. Mod Menu is optional.

| Minecraft source branches | Java |
| --- | --- |
| [1.20.1](https://github.com/ceaweed/hotbarcycler/tree/1.20.1) | 17 |
| [1.21.1](https://github.com/ceaweed/hotbarcycler/tree/1.21.1) · [1.21.10](https://github.com/ceaweed/hotbarcycler/tree/1.21.10) · [1.21.11](https://github.com/ceaweed/hotbarcycler/tree/1.21.11) | 21 |
| [26.1](https://github.com/ceaweed/hotbarcycler/tree/26.1) · [26.2](https://github.com/ceaweed/hotbarcycler/tree/26.2) · [26.3](https://github.com/ceaweed/hotbarcycler/tree/26.3) · [26.4](https://github.com/ceaweed/hotbarcycler/tree/26.4) · [26.4.1](https://github.com/ceaweed/hotbarcycler/tree/26.4.1) | 25 |

For **1.21.1 multiplayer** install the matching mod on the server too. The other versions use normal client inventory swaps. Cycling changes actual inventory stacks and pauses in screens, containers and spectator mode. The game keeps running while you edit.

## Try your first cycle

Put a pickaxe in hotbar slot 1. Put a shovel, torches and food above it, from top to bottom. Select slot 1 and press **Column: Rotate Up**. The shovel moves into your hand. Press **Column: Rotate Down** to bring the pickaxe back. The other eight hotbar slots stay put.

| Control | What it does |
| --- | --- |
| Next / Previous Hotbar Row | Rotate all unlocked columns forward or backward. |
| Select Hotbar Row 1 through 4 | Go directly to a numbered page. The current hotbar starts as page 1 on join. |
| Column: Rotate Up / Down | Bring the top or bottom inventory stack into the selected hotbar slot. |
| Toggle Column Preview | Show the three items above the selected slot. |
| Toggle Row Indicator | Show four squares marking the active page. |
| Toggle Inventory Overlay | Show the inventory without opening it. Press again to hide it. |
| Open Settings | Edit your HUD and cycling preferences. |

The overlay is read-only. Open the regular inventory to rearrange stacks. Row numbers track rotations rather than saved loadouts. Changing columns, moving stacks or reconnecting can change what you find on a page.

## Arrange the HUD

Click the column preview, row indicator or inventory panel. If they overlap, use the first button on the toolbar to cycle through them. The gold outline marks the selection. All three appear in the editor even if hidden during play.

- Drag the center to move. Drag a side to stretch one axis. Drag a corner or scroll to resize proportionally.
- The arrows named **Left**, **Right**, **Up** and **Down** move one GUI pixel. **-** and **+** scale the selection. The percentage shows the larger axis.
- **Bar: Bottom** or **Bar: Top** moves the toolbar. **Reset** restores the selected position, anchor and scale.
- Choose **Options** and use **Next** and **Previous** within a tab. Click a value to advance or use the arrows on either side. **Back to layout** previews the result.
- **Undo** and **Redo** recall up to 40 edits in this session. **Save** applies the whole draft. **Cancel** or **Esc** on the layout discards it. Esc in Options returns to the layout.

### Preview

Select a HUD element first. Choose how it appears during play.

| Show | Behavior |
| --- | --- |
| Toggle | Press its assigned key to switch it on or off. Visible on join sets the starting state. |
| Always | Keep the preview visible during gameplay. |
| Hold | Only show it while its preview key is held. |
| After cycling | Show it after a cycle or a press of its preview key. The timer is shared by timed previews. |
| Hidden | Only show it in the editor. |

Turn on **Keep empty preview** if you want to see empty column boxes. Choose vertical or horizontal layouts for Column and Row. The next page adjusts dimensions, border opacity and slot backgrounds.

For Inventory, set **Visible columns** to 9 to show every slot. Smaller values hide right-hand columns. Additional pages include armor and offhand, the selected column, the next unlocked row, the accent color, plain, gray or textured slots and slot spacing. Item details show durability for damageable items and the total number of items of the same type in the 36 main slots. Different names and enchantments count together.

On wide screens, Preview shows the selected element beside the settings. On smaller screens choose **Back to layout** to check your changes. **Textured** uses the inventory slot from the active resource pack. Gray and textured slots add their own fill.

The last Preview page adjusts item coverage for Column and Inventory, or active fill for Row. Partial coverage uses a striped transparency pattern and keeps stack counts clear. At zero the icon and count both disappear. Keep 100% for the fastest rendering. **Hide after swap** closes a toggled inventory overlay when you cycle.

### Layout

Set the anchor to a screen corner, the center or the hotbar. Changing the anchor keeps the current position and changes how the preview follows window resizing. Turn on guides to line up with the center and hotbar, or grid snapping for even spacing. Use the movement buttons for finer adjustments. Choose **Layout > Next** for Classic, Minimal, Wide margins or Controller. Controller enlarges the panels and places the two small previews beside the hotbar. Presets reset size, spacing, orientation and placement for all three previews.

To keep your own preset, choose **Layout > Next > Next > Store current layout**. Click **Back to layout > Save**. Use **Load stored layout** on that same page to recall it later. This preserves your current controls and cycling preferences. Undo works before saving.

### Cycling

Skip empty rows or skip empty slots when rotating one column. A row counts as empty when its unlocked slots are empty. Direct page selection still reaches empty pages. Under **Locked hotbar slots**, click a number to switch between Free and Fixed. A fixed column stays put on row changes. You can still rotate it directly. A gold mark indicates a fixed slot in the inventory overlay.

Feedback options add a click, a small preview movement or a fade on timed panel backgrounds and borders.

### Gamepad

Your existing controller mod can still map the regular keys. To use the built-in controls, enable **Gamepad > Gamepad controls** with a controller recognized by Minecraft's GLFW gamepad mappings. This is optional and off by default. Use one mapping for each action to avoid duplicate input. The prompt setting changes labels only.

| Xbox-style input | Action |
| --- | --- |
| Hold Back and press Start | Open the editor during play. |
| Hold the left stick button + D-pad | With Modifier + D-pad enabled, left/right cycles rows and up/down cycles the selected column. |
| Hold the right stick button and tilt | With Row wheel enabled, up/right/down/left picks pages 1/2/3/4. Release to apply or center the stick to cancel. |
| LB / RB in the editor | Select the previous or next element. |
| D-pad / triggers in the editor | Move / resize. |
| X / Y in the editor | Open Options / undo. Hold Back with Y to redo. |
| Start / B in the editor | Save / cancel. |
| LB / RB / Y in Options | Switch tabs / advance to the next page. |
| D-pad up / down in Options | Select a setting. |
| D-pad left / right or A | Change the selected value. |
| B in Options | Return to the layout. |

On the second Gamepad page, change the modifier or wheel button. Enable **Preview shortcuts** and hold the modifier with the bottom face button for Inventory, left for Column or top for Row. These use the same visibility modes as keyboard shortcuts. For example, choose Hold for Inventory and hold the modifier with the bottom button to peek into your pack.

If your controller mod already handles menu input, leave Gamepad controls off and use its cursor or key bindings. The built-in controls do not replace a general gameplay controller mod.

## Build and check

Switch to the branch matching your game and enter the `hotbarcycler` directory. Run `gradlew.bat build` on Windows or `sh gradlew build` on Linux or macOS with the Java version listed above. The build runs standalone checks for the HUD layout, cycling and settings. Use the mod JAR in `build/libs`, excluding sources.

For a quick game test, start in a spare world. Try a column and its reverse, lock slot 1 and cycle a row, drag and resize each preview, then save and reopen. Check the layout after a GUI scale change. Try the timed preview and switch back to Toggle if you prefer manual control.
