# Crafting tables in Adventura Arcana

The original pack checks used Adventura Arcana at `61a2576` with local overrides.
See [verification](Verification.md) for in-game coverage, including AAC,
Forestry and Tinkers' Construct. Forestry and Tinkers are optional targets
outside this pack snapshot. See the [follow-up audit](Pack-audit.md) for
the newer AA snapshot and GT New Horizons 2.9.3.

## Shared crafting grids

![Shared recipes on Natura and Netherlicious tables](../images/wooden-workbenches.png)

By default these blocks gain the same persistent nine-slot inventory as a vanilla
crafting table. They keep their own textures, menus, recipes and drops.
Hoppers can insert items. Comparators count occupied slots. The tables
cannot be moved by pistons. Empty them before uninstalling the mod.

| Mod | Registered block | Variants |
| --- | --- | --- |
| Aether Legacy Departure `211ec49` | `aether_legacy:skyroot_workbench` | Skyroot |
| Natura 2.9.2 | `Natura:Natura.workbench` | 13 wood types, metadata 0-12 |
| Netherlicious 3.2.8 | `netherlicious:NetherCraftingTable` | Crimson, warped and foxfire, metadata 0-2 |

The mod binds a grid only during the original block's GUI call and only
for its matching container. Skyroot inherits the vanilla menu. Natura and
Netherlicious normally drop all nine slots directly on close. For shared
grids the mod skips that loop and keeps the standard cursor cleanup.
The original block and tile must still be present and within reach.

## Uncrafting and cooking

The Twilight Forest Uncrafting Table defaults to `PERSISTENT`. It saves the
source stack and the nine assembly slots. Virtual parts, result previews
and level costs are recalculated by the host. Taking a part at the normal
XP cost turns the remaining parts into real assembly stacks. They stay
available to the next player.

Both HarvestCraft blocks default to `DISPLAY_ONLY`. Choose `PERSISTENT`
to save ingredients and keep the preview visible between uses. Unattended
previews use the pot or cutting board recipe manager on copied inputs.

In `DISPLAY_ONLY` each player has a private menu. The first open menu
with ingredients supplies the display. When it clears or closes, the next
occupied menu takes over. Each mod still handles crafting and returns or
drops inputs on close.

| Mod | Table | Display |
| --- | --- | --- |
| Twilight Forest 2.8.8 | Uncrafting Table | The real item in the center when dismantling. During assembly or recrafting, the real 3x3 assembly grid and the host's result take priority. Virtual parts and XP costs stay in the GUI. |
| HarvestCraft 1.4.0-GTNH | Cutting Board | The host grid and result above the 1/16-block surface. |
| HarvestCraft 1.4.0-GTNH | Pot | A smaller grid at the rim and the pot recipe's result. |

## Saved recipe books

BiblioCraft 1.11.7 Fancy Workbenches and the BiblioWoods Biomes O' Plenty
1.9 and Natura 1.5 variants show the active recipe book in slot 0. Write
a recipe using the bench's save button. The pattern stays visible when
the GUI closes. Shelving the book or locking the bench hides the pattern.

The display reads the book's saved `grid` and `result` tags. Shelved
books, each player's temporary crafting grid and the native book and
title renderer are left alone.

BiblioWoods Forestry 1.7 was checked separately. Both
`BiblioWoodsForestry:BiblioWoodFancyWorkbench` and
`BiblioWoodsForestry:BiblioWoodFancyWorkbench2` showed their saved books.
Disabling the second switch hid only the second pattern.

## Other blocks checked

* **Cooking for Blockheads 1.5.0-GTNH** has no shared crafting grid to
  display. The Cooking Table already renders a book. Its recipe browser
  builds a temporary selection for each player from ingredient alternatives
  and nearby kitchen providers. The oven, counters and fridge have their own
  cooking or storage slots. No integration is needed for these blocks.
* **Adventure Backpack 1.5.4-GTNH** shares its crafting slots with storage
  in rows 29-31, 37-39 and 45-47. No backpack contents are displayed.
  A possible future option is a small grid above a placed bag only while
  the crafting panel is in use. Worn and carried bags would stay private.
* Storage Drawers' Framing Table and BiblioCraft's Furniture Paneler have
  custom layouts. Uralte Zauber's Arcane Workbench already renders its
  central item, books and wand assembly. OpenBlocks' Drawing Table is
  disabled in the pack.
