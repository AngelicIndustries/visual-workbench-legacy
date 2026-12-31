# Visual Workbench Legacy backport plan

Target Minecraft 1.7.10 and Forge 10.13.4.1614 on both the client and server.
This page records the design and test plan. The compatibility findings below come from
source and jar inspection. See [verification](Verification.md) for in-game results and implementation differences.

## What players should see

Leave a partly built recipe in a vanilla crafting table, close the GUI and
walk around it. The ingredients stay in their nine positions. Another player
can see the same layout and finish the recipe. Breaking the table drops the
remaining ingredients once. The floating result is only a preview.

AAC and Forestry worktables show the current recipe pattern, even when the
ingredients are unavailable. This lets a player leave a recipe on display.
The preview means "this is the selected recipe". It makes no promise about
what a particular player can craft. Tinkers' stations show the ingredients
actually left in the station. All three mods keep their own GUIs, recipe
rules, automation, saving and drops.

Use [Visual Workbench 21.1.2 for 1.21.1](https://github.com/Fuzss/visual-workbench/tree/d72f53038fa611d5d6326e1ed459ce24e8021f97)
as the behavior reference. Follow its [client settings](https://github.com/Fuzss/visual-workbench/blob/d72f53038fa611d5d6326e1ed459ce24e8021f97/Common/src/main/java/fuzs/visualworkbench/config/ClientConfig.java)
and [inventory and automation rules](https://github.com/Fuzss/visual-workbench/blob/d72f53038fa611d5d6326e1ed459ce24e8021f97/Common/src/main/java/fuzs/visualworkbench/world/level/block/entity/CraftingTableBlockEntity.java).
Credit Fuzss and Prototik's RealBench. Write the Forge implementation from
the behavior specification. Upstream lists [MPL 2.0 for code](https://github.com/Fuzss/visual-workbench/blob/d72f53038fa611d5d6326e1ed459ce24e8021f97/LICENSE.md)
and [separate asset terms](https://github.com/Fuzss/visual-workbench/blob/d72f53038fa611d5d6326e1ed459ce24e8021f97/LICENSE-ASSETS.md).
Use the installed blocks and item renderers with original project artwork.

## Compatibility map

| Target inspected | Nine tabletop positions | Result preview |
| --- | --- | --- |
| Vanilla `minecraft:crafting_table` | New tile holds real inputs 0-8 in row order | Server crafting result derived from the current grid |
| Adventura Arcana Core (AAC) at `29f8058`, also checked against pack snapshot `2dcda3c` | `adventuraarcanacore:worktable`, `TileWorktable.getPattern(0..8)` | `getOutput()` after the selected recipe settles |
| [Stock Forestry 4.2.16.64](https://www.curseforge.com/minecraft/mc-mods/forestry/files/2333823) and [GTNH ForestryMC](https://github.com/GTNewHorizons/ForestryMC) 4.12.3 | `forestry.factory.tiles.TileWorktable.getCraftingDisplay()`, slots 0-8 | `getResult()` on the server |
| [Stock Tinkers' Construct 1.8.8](https://www.curseforge.com/minecraft/mc-mods/tinkers-construct/files/2264246) and [GTNH TinkersConstruct](https://github.com/GTNewHorizons/TinkersConstruct) 1.15.10-GTNH | `tconstruct.tools.logic.CraftingStationLogic`, slots 1-9 | Read slot 0 without removing anything |

* **AAC.** Check both the mod and block registration. With
  `enableWorktable=false` the mod is still present. Use its public getters.
  Its 18 storage slots, nine memories, locks and player inventory stay private.
  Check pattern edits, clear, memory recall, conflict arrows, ingredient
  substitution and NEI transfer. Reading the output can refresh the recipe
  cache, so do it on the server after edits, outside the render loop.
* **Forestry.** Both listed versions share the display API and have a
  separate 18-slot inventory. The older 4.0.11.40 dev jar exposes the same
  nine pattern slots through `getCraftingInventory()`. Use this fallback
  only when `getCraftingDisplay()` is absent. Test
  conflict selection, memory and clearing. GTNH's ingredient source selector
  must have no effect on which inventory is displayed.
* **Tinkers.** Include the full station and `CraftingSlab` metadata 0 and 8.
  Measure the top surface for each placement. Exclude tool stations, pattern
  chests and all adjacent inventories. The station can modify tools, so
  vanilla recipe lookup would give the wrong preview. If the host clears
  its result or the grid is empty, hide the preview.

## Implementation order

### 1. Establish the build and the vanilla inventory

Start from the GTNH convention build with Java 25 for Gradle, Jabel for
Java 8 compatibility and UniMixins. Use `visualworkbenchlegacy` as the
proposed mod ID under `industries.angelic`. Keep optional integrations
behind mod checks and isolated compile-only adapters. Select differing
public APIs once at startup. Log an unsupported signature once and skip
only that adapter. Boot a bare client and dedicated server first.

* Add Forge tile support to `BlockWorkbench` with an early mixin scoped to
  `Blocks.crafting_table`. Keep the block ID, textures, item, recipes and
  drops. Forge's chunk lookup can create a missing tile on first access in
  old worlds. Test that path on a pre-mod save. Avoid scanning or replacing
  blocks at world load. Leave unrelated subclasses and portable crafting alone.
* Give the non-ticking tile one nine-slot inventory. Save slot indices and
  complete stack NBT. Recompute the result after load, edits and opening.
  Never put the preview in the accessible inventory or the drop list.
* Keep the vanilla GUI and `ContainerWorkbench` slot numbering. Bind only
  server containers opened from the actual block. Use an `InventoryCrafting`
  view backed by the tile before `SlotCrafting` and input slots are built.
  Preserve the vanilla crafting callbacks and NEI's shift-click patch. Have
  the bound view return null from `getStackInSlotOnClosing` so normal
  cursor cleanup runs and the grid stays put.
* Track open containers. On mutation, including in-place stack changes,
  mark the tile dirty, refresh every viewer's result and check the current
  grid again before taking a result. Reject stale clicks after another
  craft or tile replacement. Unregister on close, disconnect or removal.
  Drain real inputs once on the server before Forge removes the tile.
* Implement comparator strength as occupied slots (0-9) and notify on change.
  Use `ISidedInventory` for hopper insertion, favoring smaller matching
  stacks as upstream does. Block hopper extraction and test every face.
  Leave all host inventory policies intact.

**World compatibility.** Keeping the block ID avoids an extra conversion
click and the upstream replacement registry. Forge pistons reject blocks
with tiles, so even an empty vanilla table becomes immovable. Check for
competing persistent-table mods before binding. Document that players need
to empty vanilla grids before removing the mod, since vanilla cannot reload
their inventory. Avoid a switch that silently detaches saved inventories.

### 2. Make the display work for bystanders

Use one read-only snapshot with nine copied stacks, an optional result and
surface height. Keep it separate from real inventories. Implement vanilla
first, then AAC, Forestry and Tinkers against the same interface.

1. Send the initial display to a player on Forge `ChunkWatchEvent.Watch`
   using the loaded chunk's tile map. Handle blocks placed in watched chunks
   too. A player arriving after crafting must see the table without opening it.
2. Queue changed positions from vanilla mutations and host edits. Check host
   packet coverage with a second client. AAC's menu sync alone cannot update a
   bystander. Cover memory selection, result-only changes, NEI, hopper changes
   and Tinkers' bulk moves. Use narrow late hooks where notifications are missing.
3. At server tick end send only changed snapshots to current chunk watchers,
   including an explicit clear. Send just the visible stacks with bounded
   item data. Never serialize the host tile, storage, player inventory or
   recipe history. Avoid polling every loaded table or matching recipes per frame.
4. Apply data on the client game thread. Validate dimension, position and
   host type. Discard stale updates after replacement. Clear cached entries
   and animation on removal, chunk unload, world change and disconnect.

### 3. Render once per table

Use a tile renderer for vanilla. For existing host tiles, draw from the
same renderer through a client overlay over nearby cached positions.
Preserve any host renderer. Cull by distance and frustum, skip empty grids,
sample light above the surface and restore GL state after drawing.

Match the [reference renderer](https://github.com/Fuzss/visual-workbench/blob/d72f53038fa611d5d6326e1ed459ce24e8021f97/Common/src/main/java/fuzs/visualworkbench/client/renderer/blockentity/CraftingTableBlockEntityRenderer.java)
and [rotation controller](https://github.com/Fuzss/visual-workbench/blob/d72f53038fa611d5d6326e1ed459ce24e8021f97/Common/src/main/java/fuzs/visualworkbench/world/level/block/entity/CraftingTableAnimationController.java).

* Center the grid at 5/16, 8/16 and 11/16 on both axes. Default to floating
  ingredients with staggered bobbing and a larger spinning result above them.
  Offer flat mode and a separate result toggle. Tune 2D and 3D item sizes
  against screenshots, including enchanted items and custom renderers.
* Default to the closest player within three blocks. Turn the whole grid
  in quarter turns over 20 ticks with quadratic ease-out and partial ticks.
  Also support fixed orientation and following the local crafting player.
  Recognize the matching host GUI for the latter.

### 4. Verify before calling a target supported

Run `VERSION=0.0.1 ./gradlew spotlessApply build` before the first tag.
Use disposable McHarness instances with pinned jars. Run stock and GTNH
forks separately. Keep scenario inputs, logs and reviewed screenshots.

| Run | Pass condition |
| --- | --- |
| Bare Forge, new and pre-mod worlds | A sparse grid with named, damaged and tagged stacks survives close, unload and restart. Break, explosion and replacement never duplicate or lose inputs. Verify comparator and hopper rules. |
| Two clients on a dedicated server | Both viewers and a late arrival see edits and clears. Racing for the last result yields one craft. Break while open, reconnect and replace at the same coordinates without stale items. |
| Vanilla with and without NEI | Test real right-click with food held, drag, split, shift-craft, recipe transfer, repair, buckets, reusable tools, full inventory and crafting events. Portable tables and player 2x2 grids stay unchanged. |
| Adventura Arcana with AAC enabled and disabled | Compare pattern and selected output with the GUI for all source modes, conflicts and memory recall. Fill storage with unrelated items. Only real storage drops on break. Disabled AAC registers no display. |
| Each Forestry jar, then AAC alongside Forestry | Repeat pattern and memory checks with no GUI open on the observing client. Verify identical-looking tables keep independent displays. Exercise the older API separately. |
| Each Tinkers jar with matching Mantle | Check all nine positions, both slab heights, tool modification, adjacent chest, shift-click and GTNH dump. Confirm hosts save and drop exactly what they did without the port. |
| Plain Forge and Angelica with shaders | Compare all four sides, rotation through north, flat and floating modes, result off, night lighting and dense rows of tables. Measure frame cost and confirm idle tables send no repeated updates. |
