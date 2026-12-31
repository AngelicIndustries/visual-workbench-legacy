# Visual Workbench Legacy

Leave a recipe on a crafting table and come back to finish it in Minecraft 1.7.10.

![A stick recipe on AAC and vanilla worktables in Adventura Arcana with BSL shaders](images/worktables.png)

## Features

* Vanilla, Aether Skyroot, Natura, Netherlicious and Adventura Arcana Core wooden crafting tables keep all nine inputs when you close the screen. Other players can see the recipe and craft from the same grid.
* Worktables from Adventura Arcana Core and Forestry show their selected recipe, even with empty storage.
* Tinkers' Construct crafting stations and slabs show the actual ingredients. Adjacent chests stay private.
* The Twilight Forest Uncrafting Table saves the item to dismantle and the nine assembly inputs. Twilight Forest still calculates the recovered parts, enchantments and XP costs.
* HarvestCraft's cutting board and pot display the recipe while open. Shared storage is optional for each.
* Thaumcraft's Arcane Workbench and Automagy's Golem's Workbench show their saved grids. The Witching Gadgets Cutting Table shows the infused gem above its own ingredients.
* BiblioCraft and BiblioWoods Fancy Workbenches show the recipe in the active book. Lock the bench to hide it.
* Choose floating or flat ingredients, toggle the result and set who the grid faces in the mod config.
* Hoppers can insert into shared wooden grids and HarvestCraft grids with storage enabled. Wooden tables report occupied slots to comparators.

## Configuration

Open the mod's config screen or edit `config/visualworkbenchlegacy.cfg`. Restart after changing a table setting.
The server controls storage and which displays it sends. Clients can also hide individual displays locally.

| Mode in `tables` | What happens when you close the menu |
| --- | --- |
| `PERSISTENT` | Ingredients stay in the shared grid and remain visible. Default for wooden tables and Twilight Forest. |
| `DISPLAY_ONLY` | The display clears and the original menu handles the ingredients. Default for HarvestCraft. |
| `STORAGE_ONLY` | Ingredients stay in the shared grid with no display. |
| `OFF` | The table uses its original behavior with no display. |

Each block ID has its own setting. Wood variants sharing an ID use the same mode.
The `native` switches control overlays for blocks that already save their contents. Turning one off leaves that mod's storage and rendering alone.
Under `automation`, `hopperInsertion` and `comparatorOutput` can be switched off independently of storage. The `display` section controls how ingredients and results look.

Tables with added storage cannot be pushed by pistons. Breaking one drops the real inputs.
If you turn storage off, the first use or break drops any previously saved inputs once.
**Empty these tables before uninstalling** so you can recover everything while the mod is still installed.

See the [wiki](wiki/Home.md) for compatibility and test coverage.

## Dependencies

Install [UniMixins](https://github.com/LegacyModdingMC/UniMixins) and Visual Workbench Legacy on both the Forge server and clients. The other mods are optional.

## Building

Use JDK 25 and run `./gradlew build`. Before the first tag, use `VERSION=0.0.1 ./gradlew build`.

## Credits

* [Fuzss](https://github.com/Fuzss/visual-workbench) for Visual Workbench.
* [Prototik](https://www.curseforge.com/minecraft/mc-mods/realbench) for RealBench.
* [GT New Horizons](https://github.com/GTNewHorizons/ExampleMod1.7.10) for the buildscript.

## License

[LGPLv3](LICENSE)
