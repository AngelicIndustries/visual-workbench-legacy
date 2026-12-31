# Thaumcraft 4 and add-ons

These are optional integrations. All three tables already save their contents.
Visual Workbench reads their saved slots, so there is no second inventory to
empty or migrate. The server sends copies of the visible stacks to nearby
players. Each table has its own switch under `native` in
`config/visualworkbenchlegacy.cfg`. Restart after changing a switch.

| Table | What appears | What stays with the host |
| --- | --- | --- |
| Thaumcraft Arcane Workbench | Slots 0-8 and the actual recipe result in slot 9 | The wand in slot 10, research, vis and crafting permission |
| [Automagy](https://www.curseforge.com/minecraft/mc-mods/automagy) Golem's Workbench | The active saved pattern and its grid result, half a block above the base | Stock, upgrades, fuzzy substitutions, pattern selection and golem work |
| Witching Gadgets Cutting Table | The infused gem preview from slot 4 | The table's own renderer shows the gem and three essences |

An arcane result is the host's last computed preview. Opening the table
lets Thaumcraft check the current player's research and wand again. An
Automagy pattern can be visible with no ingredients in stock.

## Development environment

The runtime classpath in [dependencies.gradle](../dependencies.gradle)
includes Thaumcraft 4.2.3.5, Baubles Expanded, DummyCore and seven
add-ons. They are development dependencies and do not change the
Adventura Arcana pack or the requirements of the published mod.

| Add-on | Development version | Scope |
| --- | --- | --- |
| Automagy | CurseForge file 2285272 | Golem's Workbench. The portable arcane crafting focus has no placed table. |
| Witching Gadgets | 1.8.51-GTNH | Cutting Table. The spinning wheel is a machine. |
| Thaumic Tinkerer | 2.13.8 | The animation tablet, enchanter and other machines have specialized slots. |
| Forbidden Magic | 0.10.2-GTNH | No additional placed crafting grid found. |
| [Thaumic Horizons](https://www.curseforge.com/minecraft/mc-mods/thaumic-horizons/files/all?page=1&version=1.7.10) | 1.8.24 | The Fingers crafting grid belongs to a player. |
| Thaumic Bases | 1.9.19 | Anvils and the overchanter use their own layouts. |
| Gadomancy | 1.6.1 (GTNH) | The arcane packager and infusion claw are specialized devices. |

Recipes from any add-on use the same display when crafted at a supported
workbench. The research table, deconstruction table, infusion altar and
personal crafting menus have no ordinary workbench grid to share.
[Thaumic Energistics](https://www.curseforge.com/minecraft/mc-mods/thaumic-energistics)
uses ME terminals and an automated assembler. It is outside this dev set.

Forbidden Magic and Thaumic Bases default to the same focus upgrade IDs.
On a new Gradle client or server run, the build initializes a missing
`ForbiddenMagic.cfg` with Hellfire 84 and Pandemonium 85. Existing
configs are preserved. This setup only runs during development.
