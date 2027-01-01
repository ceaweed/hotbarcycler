# Hotbar Cycler

Switch tools, swap a whole row of supplies, or check your inventory without opening the inventory screen. Hotbar Cycler adds eight assignable controls and three movable HUD elements to Minecraft Java Edition.

## Install

1. Choose the Fabric build that matches your Minecraft version. For source code, select the matching branch [1.20.1](https://github.com/ceaweed/hotbarcycler/tree/1.20.1), [1.21.1](https://github.com/ceaweed/hotbarcycler/tree/1.21.1), [1.21.10](https://github.com/ceaweed/hotbarcycler/tree/1.21.10), or [1.21.11](https://github.com/ceaweed/hotbarcycler/tree/1.21.11).
2. Install Fabric Loader and the matching Fabric API. Put **one** Hotbar Cycler mod JAR in your instance’s `mods` folder. Remove the previous Hotbar Cycler JAR when upgrading.
3. Start the Fabric profile. Mod Menu is optional and gives you another way to open the settings screen.

**Multiplayer on 1.21.1** requires Hotbar Cycler on the server as well as the client. That branch sends cycling requests to the server. The other three branches use standard inventory swap actions.

## Set up your controls

Open **Options → Controls → Key Binds** and find **Hotbar Cycler**. The controls start unbound. Start with **Column: Rotate Up**, **Toggle Inventory Overlay**, and **Open Settings**.

For a controller, use your controller mod’s binding screen or map buttons to the keyboard keys you assigned. For example, try D-pad up and down for column rotation and left and right for row cycling. Check for conflicts with existing controls. A controller mod that provides a menu cursor can also operate the layout editor.

| Binding | What it does |
| --- | --- |
| Next Hotbar Row | Brings the top inventory row into the hotbar and rotates all nine columns. |
| Previous Hotbar Row | Rotates the rows in reverse. |
| Column: Rotate Up | Brings the top item in the selected column into the hotbar. |
| Column: Rotate Down | Brings the item directly above the hotbar into the selected slot. |
| Open Settings | Opens the HUD editor while playing. |
| Toggle Column Preview | Shows or hides the three slots above your selected hotbar slot. |
| Toggle Row Indicator | Shows or hides the four squares marking your current row. |
| Toggle Inventory Overlay | Shows your inventory and hotbar. Press again to hide them. |

## Try it in a world

1. Put a pickaxe in hotbar slot 1. Place a shovel, a stack of torches, and food in the first inventory column, from top to bottom.
2. Close your inventory and select slot 1. The preview reads left to right in the same order as the column reads top to bottom.
3. Press **Column: Rotate Up** once to equip the shovel. Press **Column: Rotate Down** to get the pickaxe back. The other eight hotbar slots stay put.
4. Try **Next Hotbar Row** and **Previous Hotbar Row** to switch all nine slots together. Cycling moves the actual stacks, including empty slots. Four turns in one direction return them to their starting positions if you make no other changes.
5. Press **Toggle Inventory Overlay** to check your supplies while moving. This is a read-only preview. Use the regular inventory screen to rearrange individual stacks.

## Customize the HUD

Open **Open Settings** in a world or choose Hotbar Cycler’s settings in Mod Menu. The editor shows all three elements, including ones hidden during gameplay. It uses your inventory in a world and example items from the main menu.

Click a preview to select it. If two previews overlap, use the upper-left button to cycle through **Column**, **Row**, and **Inventory**. The selected element has a gold outline. Hover over a handle to highlight the edge you’ll change.

| Action | Result |
| --- | --- |
| Drag the center | Move the preview. |
| Drag the left or right edge | Change only the width. |
| Drag the top or bottom edge | Change only the height. |
| Drag any corner | Resize proportionally while keeping the opposite corner fixed. |
| Scroll over a preview or use **− / +** | Resize proportionally. The percentage shows the larger axis scale. |
| Use **Left**, **Right**, **Up**, or **Down** | Move by one GUI pixel per click. |
| Choose **Bar: Base** or **Bar: Top** | Move the toolbar out of the way. |
| Choose **Reset** | Restore the selected element’s default position and scale. |

Choose **Options** for the selected element. **Column** controls visibility on join, empty columns, slot dimensions, and opacity. **Row** controls visibility on join and square dimensions. **Inventory** controls slot size, visible columns, hotbar spacing, and opacity. Keep **Visible columns** at **9** to see all 36 slots. Lower values hide columns on the right.

Choose **Back to layout** to preview changes. **Save** applies all edits. **Cancel** or **Esc** from the layout discards the draft. Pressing **Esc** inside Options returns to the layout. The game keeps running while you edit, so pick a safe spot first.

## Troubleshooting

- **The column preview disappears.** Select **Column → Options → Show empty columns** to keep it visible even when the three slots are empty. Check the gameplay visibility toggle too.
- **A preview covers the hotbar.** Select it using the upper-left button, then choose **Reset** and **Save**. Older layouts keep their saved offsets.
- **Visibility changed when I rejoined.** Gameplay toggles are temporary. Use **Show on join** to set a default for the column preview or row indicator. The full overlay starts hidden on join.
- **I want to back up my layout.** Copy `config/hotbarcycler.json` from your instance before upgrading.

## Build from source

Check out the branch for your Minecraft version. From the `hotbarcycler` project directory, run `gradlew.bat build` on Windows or `sh gradlew build` on macOS or Linux. Use Java 17 for Minecraft 1.20.1 and Java 21 for the 1.21 branches. Find the mod JAR in `build/libs`. Skip the `-sources.jar` file.
