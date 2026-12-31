# Visual Workbench Legacy 0.0.1

## What gets saved and displayed

Vanilla, Skyroot, Natura, Netherlicious, AAC wooden crafting tables and both compressed Avaritia tables gain shared storage by default.
The original block IDs and container slot numbers stay the same. Each table keeps nine input stacks.
A result preview is never saved or dropped. With no GUI open, the server
checks recipes on copies of the inputs. With viewers, it uses the result
from the shared grid's first open container.

AAC and Forestry show their selected ghost pattern even when storage is
empty. Tinkers' Construct shows the station's real inputs and its own
output. Each host still handles crafting, saving and drops. The adapters
resolve host APIs at startup. Missing optional mods need no extra jars.

The server sends a display snapshot when a player starts watching a chunk
and sends changes to watchers at the end of the tick. The snapshot has room
for nine stacks and a result. Large tags may be omitted from the display
copy to fit the legacy packet format. Stored stacks keep their full NBT.

See [pack compatibility](Pack-compatibility.md) for temporary displays and
BiblioCraft recipe books.

One client render pass draws all supported tables within 32 blocks.
This keeps the rotation and lighting consistent and leaves host
renderers in place. In the mod config, use `flatRendering`, `renderResult`
and `rotateIngredients`. Rotation can face the nearest player within three
blocks, follow the local player while crafting, or stay fixed.

## Automated checks

Run `VERSION=0.0.1 ./gradlew --offline spotlessApply build` with JDK 25
after caching dependencies. Fifteen tests passed.

* Smithing saves two real inputs, keeps damage and names and clears stale previews when either input is absent.
* Two grid views share a sparse inventory. Closing preserves a named damaged
  tool and variant planks through an NBT round trip.
* Changing the grid changes the preview from sticks to a button to empty.
  The output never occupies a storage slot.
* A recipe that edits stacks during an unattended preview cannot consume
  stored inputs.
* Sided insertion respects matching stacks and tags. All six faces deny extraction. Disabling hopper insertion still allows manual storage.
* Display packets preserve coordinates, empty slots, stack data and output.
* A quarter turn takes 20 ticks, follows the short arc and can change target
  without jumping.
* Sparse BiblioCraft book NBT maps to the original slots and ignores invalid
  indices and results without a pattern.
* Twilight Forest shows the real tool or the assembly grid. Virtual ingredients
  never appear. Only the source and the nine real assembly slots survive the NBT round trip.
* All four table modes survive a Forge config reload. Native switches are independent.
* Both HarvestCraft displays copy the real ingredients and the host result.

## In-game checks

These checks ran during development in disposable McHarness instances with
Forge 10.13.4.1614 and UniMixins 0.3.1. Clients used Java 25 with lwjgl3ify.
The dedicated server used Java 8. The mod and UniMixins belong on both sides.

| Environment | Observed |
| --- | --- |
| Bare Forge | Filled an iron pickaxe recipe, closed and reopened it, restarted the game and shift-crafted one pick. Checked flat and floating items and captured a turn midway and at rest. Replacing the filled block with air dropped three iron ingots and two sticks. A hopper above inserted planks and a hopper below could not extract them. |
| Existing world | Placed a table without the mod, then added the mod and used the original block. The pickaxe recipe survived close and reopen. The comparator read 5, then 0 after crafting, then 1 for three planks inserted into one slot by a hopper. Breaking the open table closed the GUI, returned the three planks once and left its replacement empty. |
| Two players on a local dedicated server | A late joiner saw the planks and sticks before opening the table. Shift-crafting four sticks cleared the other player's open menu. A second attempt by the first player yielded nothing. |
| AAC at `29f8058` with local changes | Set two ghost planks and saw four sticks. The player kept all four original planks. The recipe reappeared after restart without opening the GUI. |
| Forestry 4.2.16.64 and ForestryMC 4.12.3 | Both displayed the two-plank pattern and the four sticks shown in result slot 63. Ran stock and GTNH separately, each alongside AAC and the matching Tinkers build. |
| Tinkers' Construct 1.8.8 and 1.15.10-GTNH | Verified the real plank inputs and slot 0 result on the full crafting station and lower and upper slabs. The stock station also retained its display across a restart. |
| Adventura Arcana with local overrides | Checked AAC and vanilla recipes in their GUIs and in the world with Angelica. Restarted the world and checked both saved displays with BSL v10.1.8 enabled. |

## Additional pack checks

* Filled, closed and reopened all 17 wooden variants. All 17 retained the
  correct metadata and two planks with a four-stick result. After restarting,
  shift-crafting one recipe on each of Skyroot, Natura and Netherlicious
  yielded 12 sticks total. Walking out of range closed Natura's menu.
  Breaking an open Netherlicious table closed its menu. The replacement
  had an empty grid.
* In display-only mode the Twilight Forest assembly matched two real planks and four
  sticks. During uncrafting the table showed the iron pickaxe alone. The
  GUI showed the virtual ingots and sticks. The HarvestCraft pot showed a water bucket and salt, and the
  cutting board showed two apples and fruit salad. Each display cleared
  when the player closed the GUI.
* Wrote a recipe for sticks using the Fancy Workbench's own save button
  on BiblioCraft and both BiblioWoods add-ons. All three displayed the
  recipe after a restart. Shelving the active book or locking the bench
  with the Creative Lock cleared the display. Moving the book back or
  unlocking the bench restored it.
* Ran Netherlicious and Twilight Forest together without the other
  integrations. Reopening and shift-crafting worked on the warped table.
  In display-only mode closing the Uncrafting Table removed the display and dropped the iron
  pickaxe as usual.
* Inspected the Cooking for Blockheads table, recipe book container and
  oven in the pack jar. See [pack compatibility](Pack-compatibility.md)
  for the findings.

## Persistence and config checks

* Restarted Twilight Forest 2.8.8 with three saved tables. The source pick,
  two planks and pick-plus-diamonds recrafting pattern reappeared with
  their previews before opening the GUIs. Breaking the recrafting table
  returned the iron pick and three diamonds. The replacement was empty.
  At zero levels taking an ingot failed. With three levels it succeeded,
  leaving two iron ingots and two sticks on the table.
* In HarvestCraft 1.4.0-GTNH the persistent pot saved an apple through
  restart and shift-crafting produced one applesauce. Reopening the
  persistent cutting board showed both apples and the fruit salad result.
  Display-only mode dropped ingredients normally on close.
* Vanilla storage-only mode hid the display and kept both planks.
  After a restart with storage off, opening returned them once.
  Twilight Forest also returned its remaining parts when disabled.
* Restarted with Thaumcraft 4.2.3.5, Automagy file 2285272 and Witching
  Gadgets 1.8.49-GTNH. The Arcane Workbench and Golem's Workbench both
  showed saved stick recipes. The Cutting Table showed the infused gem
  for a diamond and air essence. With the arcane overlay disabled the
  other two displays stayed visible and the arcane GUI still crafted
  four sticks. The full [development set](Thaumcraft.md) reached the
  client menu with all three integrations registered.

## Additional workbenches

Tested together in an isolated Java 25 client with Et Futurum Requiem
2.7.10-GTNH, Avaritia 1.102, ProjectRed 4.12.53-GTNH and RemoteIO 2.7.12.
The last three came from the GTNH 2.9.3 client archive. Its Et Futurum
2.6.68-GTNH smithing block, menu, result slot and recipe manager also
matched the tested bytecode.

* Filled the two compressed tables with a diamond pickaxe and a clock,
  the Smithing Table with a netherite upgrade, the Project Bench with
  a compass and the Intelligent Workbench with a diamond sword.
  Reopened the world and shift-crafted one of each.
* The Project Bench kept an emerald in its supply slots. It never appeared
  in the display. Wrote a stick recipe to a plan and removed both planks.
  The plan still displayed the recipe.
* Set the Compressed Crafting Table to `STORAGE_ONLY`, the Double Compressed
  Crafting Table to `OFF` and the Smithing Table to `DISPLAY_ONLY`.
  After close, only the first retained its inputs. The native RemoteIO
  display switch hid the sword recipe and left its ingredients in place.
* Disabled both native displays and restarted. Both benches stayed hidden
  and reopened with the same items. Switching the Compressed Crafting Table
  to `OFF` returned three diamonds and two sticks once.
* Upgraded a pickaxe named Prospector with 73 damage. The name and damage
  survived closing, reopening and taking the upgraded pickaxe.
* Reopened stick recipes on Natura and Netherlicious tables and fruit
  salad on the HarvestCraft cutting board with the new integrations loaded.

## Remaining coverage

The [backport plan](Backport.md) includes a wider test matrix. The older
Forestry 4.0.11.40 fallback was checked by API inspection only. Same-tick
multiplayer contention, NEI recipe transfer, recipe conflicts and memory
recall, specialized Tinkers tool recipes, explosions and large builds full
of tables still need targeted testing. The two-client test covered vanilla
before the additional pack integrations.
The new blocks were tested on an integrated server. Simultaneous viewers of
the temporary displays and the Uncrafting Table have not been tested in
multiplayer. Vis-gated crafting and golem automation still need gameplay
tests.

Tables with added storage have tile entities and cannot be pushed by pistons. Empty them before removing the mod.
Avoid combining this with another mod that takes over vanilla workbench storage.
