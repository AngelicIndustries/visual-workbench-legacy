# More crafting tables

The December 2026 check covered the 159 installed jars in Adventura Arcana
at `4e87082` with local overrides and the 244 jars under `mods/` in the
[GT New Horizons 2.9.3 Java 17-26 client](https://www.gtnewhorizons.com/downloads/).
The [release manifest](https://github.com/GTNewHorizons/DreamAssemblerXXL/blob/master/releases/manifests/2.9.3.json)
also lists server components.

See the [gallery](Gallery.md) for supported tables.
The check used block names, container and inventory references, host bytecode
and pack configs. The gallery used isolated clients. The full GTNH pack was
not launched. A block can exist in a jar without a survival recipe.

## Adventura Arcana

The ordinary placed 3x3 benches found in this snapshot are covered.
**Et Futurum Requiem's Smithing Table** is enabled in
`etfuturum/blocksitems.cfg`. The two inputs persist by default. The host
calculates the result, including durability and NBT. Only the inputs
are stored or dropped. Hoppers cannot insert into this table.

* Storage Drawers' Framing Table and BiblioCraft's Furniture Paneler need
  layouts for their own material slots. Keep these separate from the
  Fancy Workbench recipe book.
* Uralte Zauber already renders the ingredients on its Pocket Workbench.
  The Arcane Workbench also has its own display.
* Cooking for Blockheads chooses ingredients from providers. Adventure
  Backpack shares slots with storage. Keep both private. OpenBlocks'
  Drawing Table is disabled. See [AA details](Pack-compatibility.md).

## GT New Horizons

| Supported block | Display and storage |
| --- | --- |
| Avaritia 1.102, Compressed and Double Compressed Crafting Tables | Both support all four modes. Set `Avaritia:Double_Craft` and `Avaritia:Triple_Craft` independently. |
| Et Futurum Requiem, Smithing Table | Set `etfuturum:smithing_table` to any of the four modes. |
| ProjectRed 4.12.53, Project Bench | Displays real ingredients or the recipe from an active plan. The plan item and the 18 supply slots stay private. ProjectRed owns storage. |
| RemoteIO 2.7.12, Intelligent Workbench | Shows the saved grid. Different viewers can choose different outputs, so the result appears only for a single match. RemoteIO owns storage. |

The two native benches have independent switches under `native`. RemoteIO
2.7.12 calls a missing menu while reading saved items. Keep
`compatibility.restoreRemoteGrid` enabled to skip that callback, even
when hiding the display. Empty the bench before disabling this workaround.

### Other designs

* **Avaritia Dire Crafting Table** saves 81 inputs and a result. A 9x9
  display needs a readability test at normal viewing distance. Keep its
  autocrafter separate.
* **BuildCraft Auto Workbench and Advanced Crafting Table**, **Logistics
  Pipes Crafting Table and Fuzzy Crafting Table**, and **Railcraft Rolling
  Machine** are candidates for displaying the machine's recipe. Read the
  pattern without exposing buffers or advancing the machine. Test idle,
  powered and blocked states separately.
* **Ender IO Inventory Panel**, **Logistics Pipes Request Table** and
  **Draconic Evolution Draconium Chest** combine crafting and storage.
  Check access rules and the surface to use before sending any grid.
  Keep AE2 and Thaumic Energistics terminal sessions private.
* **GregTech** has a Crafting Table Cover and powered Auto Workbench.
  A cover can be on a side face. A machine's contents are not necessarily
  a recipe. The two `blockWorkbenchGT` language entries alone do not
  establish placeable benches. **Galacticraft's NASA Workbench** uses
  vehicle-specific slots. **Translocators** has its crafting grid key
  disabled in this pack.
