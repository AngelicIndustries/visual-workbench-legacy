# Configuration

Open the mod's config screen or edit `config/visualworkbenchlegacy.cfg`. Restart after changing a table setting.
The server controls storage and which displays it sends. Clients can also hide individual displays locally.

| Mode in `tables` | What happens when you close the menu |
| --- | --- |
| `PERSISTENT` | Ingredients stay in the shared grid and remain visible. Default for wooden, Avaritia, smithing and Twilight Forest tables. |
| `DISPLAY_ONLY` | The display clears and the original menu handles the ingredients. Default for HarvestCraft. |
| `STORAGE_ONLY` | Ingredients stay in the shared grid with no display. |
| `OFF` | The table uses its original behavior with no display. |

Each block ID has its own setting. Wood variants sharing an ID use the same mode.

The `native` switches control overlays for blocks that already save their contents. Turning one off leaves that mod's storage and rendering alone.
RemoteIO 2.7.12 needs `compatibility.restoreRemoteGrid` to load saved inputs safely, even with the display off.

## Display and automation

Under `display`, choose flat or floating ingredients, toggle the result and set who the grid faces.

Under `automation`, switch either feature off independently of storage.

* `hopperInsertion` lets hoppers fill shared wooden, Avaritia and HarvestCraft grids.
* `comparatorOutput` lets comparators count occupied slots on wooden tables.

## Removing storage

Tables with added storage cannot be pushed by pistons. Breaking one drops the real inputs.
If you turn storage off, the first use or break drops any previously saved inputs once.
**Empty these tables before uninstalling** so you can recover everything while the mod is still installed.
