# Hotbar Cycler for Minecraft 26.4.1 (Fabric)

Keep a pickaxe, torches, food and a shovel in one column. Cycle through them without opening your inventory, or change all nine hotbar slots together. The on-screen previews show what you can reach next.

## HUD preview for 26.4.1 only

This 1.8.0 beta 2 tries a new settings menu. Back up your config before testing. Use Java 25, Fabric Loader 0.20.0 or newer, and Fabric API. Keep only one Hotbar Cycler JAR in your mods folder.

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

## Settings

Bind **Open Settings** in Minecraft Controls. The first three buttons open the settings for **Column Preview**, **Row Indicator** and **Inventory Overlay**. You can also open this screen from Mod Menu. You do not need to click a HUD element first.

- **Show** sets when a preview appears. Toggle switches with each key press. Hold shows it while pressed. Always and Hidden are persistent. After cycling shows it briefly after a swap or key press. The timer is shared. Inventory's Toggle mode can also close after swapping.
- **Size** changes slot dimensions. **Opacity** adjusts the frame and icons. Transparent also has a background setting. Counts stay readable until icons are hidden. Oversized models rendered outside the normal item atlas may stay opaque.
- **Anchor** controls how a preview follows the window when resized. Pick Reset position and size to start over.
- Inventory also has **Details** for highlights, equipment and selected item totals, and **Colors** for spacing and accent color.

Back keeps the draft. Save applies every change. Cancel on the home screen or editor discards the draft. Esc returns to the main menu from the editor or a submenu. Esc on the main menu cancels.

## Arrange HUD

Choose **Arrange HUD** for direct editing. Drag a center to move, an edge to stretch one axis, or a corner to resize proportionally. Scroll to zoom. Use the toolbar to move a single pixel, select overlapping elements, undo or redo. Menu returns to settings. Hidden previews remain visible while editing.

### HUD style and hotbar snapping

Click **Style** on the main screen to switch all three previews between **Transparent** and **Default**. Transparent keeps the original adjustable backgrounds and outlines. Default uses the active resource pack's hotbar frame and selection sprite. Neither option resets the layout.

For a narrow four-section meter beside the hotbar, choose **Default**, then **Row Indicator > Position > Left of hotbar** with a gap of zero. The white segment marks the active row. You can also choose **Right of hotbar** or increase **Gap from hotbar** to clear a decorative border or offhand slot. Try **Arrange HUD** before saving.

**Free** is the starting position mode. Snapping temporarily fits the indicator to the standard 22-pixel hotbar height. Switching back to Free restores your previous placement. Moving or resizing the snapped indicator in the editor detaches it and starts a new free placement. Mods that relocate the bar or draw their own textures may need Free placement or Transparent styling.

## HUD effects

- **Appearance** enables editor hover names and durability warnings. Amber means durability has reached your threshold, red means half that threshold or less.
- **Auto-hide** can temporarily hide the previews while swimming, riding or in combat. The five-second combat timer uses recent damage and swings aimed at living entities, so it can trigger on environmental damage or a miss.
- **Guides** shows an orange area in the editor for the usual health, armor, food, experience and hotbar positions. It is a guide, so you can still place previews there. Extra health rows and other mods can extend outside it.
- **Motion** enables sliding icons, sets the duration in milliseconds and fades timed previews. Shorter times look faster.

### Cycling

Skip empty rows or skip empty slots when rotating one column. A row counts as empty when its unlocked slots are empty. Direct page selection still reaches empty pages. Under **Locked hotbar slots**, click a number to switch between Free and Fixed. A fixed column stays put on row changes. You can still rotate it directly. A gold mark indicates a fixed slot in the inventory overlay.

Enable Play a click for audible swap feedback.

### Gamepad

Your existing controller mod can still map the regular keys. To use the built-in controls, enable **Gamepad > Gamepad controls** with a controller recognized by Minecraft's GLFW gamepad mappings. This is optional and off by default. Use one mapping for each action to avoid duplicate input. The prompt setting changes labels only.

| Xbox-style input | Action |
| --- | --- |
| Hold Back and press Start | Open settings during play. |
| Hold the left stick button + D-pad | With Modifier + D-pad enabled, left/right cycles rows and up/down cycles the selected column. |
| Hold the right stick button and tilt | With Row wheel enabled, up/right/down/left picks pages 1/2/3/4. Release to apply or center the stick to cancel. |
| LB / RB in the editor | Select the previous or next element. |
| D-pad / triggers in the editor | Move / resize. |
| X / Y in the editor | Open the menu / undo. Hold Back with Y to redo. |
| Start / B in the editor | Save / return to the main menu. |
| LB / RB / Y in settings | Switch tabs. |
| D-pad up / down in settings | Select a setting. |
| D-pad left / right or A | Change the selected value. |
| B in settings | Return to the main menu. |

On the Gamepad Shortcuts tab, change the modifier or wheel button. Enable **Preview shortcuts** and hold the modifier with the bottom face button for Inventory, left for Column or top for Row. These use the same visibility modes as keyboard shortcuts. For example, choose Hold for Inventory and hold the modifier with the bottom button to peek into your pack.

If your controller mod already handles menu input, leave Gamepad controls off and use its cursor or key bindings. The built-in controls do not replace a general gameplay controller mod.

## Build and check

Switch to the branch matching your game and enter the `hotbarcycler` directory. Run `gradlew.bat build` on Windows or `sh gradlew build` on Linux or macOS with the Java version listed above. The build runs standalone checks for the HUD layout, cycling and settings. Use the mod JAR in `build/libs`, excluding sources.

For a quick game test, start in a spare world. Try a column and its reverse, lock slot 1 and cycle a row, choose Arrange HUD, drag and resize each preview, then save and reopen. Check the layout after a GUI scale change. Try the timed preview and switch back to Toggle if you prefer manual control.
