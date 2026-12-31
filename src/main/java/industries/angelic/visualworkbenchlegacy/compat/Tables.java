package industries.angelic.visualworkbenchlegacy.compat;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.visualworkbenchlegacy.VisualWorkbenchLegacy;
import industries.angelic.visualworkbenchlegacy.inventory.SmithingTile;
import industries.angelic.visualworkbenchlegacy.inventory.TableTile;
import industries.angelic.visualworkbenchlegacy.inventory.UncraftingTile;

public final class Tables {

    public static final int VANILLA = 1, AAC = 2, FORESTRY = 3, TINKERS = 4, BOOK = 5, UNCRAFTING = 6, ARCANE = 9,
        GOLEM = 10, CUTTING = 11, SMITHING = 12, PROJECT = 13, REMOTE = 14;
    private static final Map<Class<?>, Tables> TYPES = new HashMap<>();
    private final int kind;
    private RemoteWorkbench remote;
    private Field recipes, recipeIndex;
    private Method pattern, isPlan;
    private Method result;
    private volatile boolean disabled;

    private Tables(int kind) {
        this.kind = kind;
    }

    public static void init() {
        Workbenches.init();
        TYPES.put(TableTile.class, new Tables(VANILLA));
        if (Loader.isModLoaded("adventuraarcanacore")
            && GameRegistry.findBlock("adventuraarcanacore", "worktable") != null)
            register(AAC, "industries.angelic.adventuraarcanacore.worktable.TileWorktable");
        if (Loader.isModLoaded("ProjRed|Expansion")) register(PROJECT, "mrtjp.projectred.expansion.TileProjectBench");
        if (Loader.isModLoaded("RIO")) register(REMOTE, "remoteio.common.tile.TileIntelligentWorkbench");
        if (Loader.isModLoaded("Forestry")) register(FORESTRY, "forestry.factory.tiles.TileWorktable");
        if (Loader.isModLoaded("Thaumcraft")) register(ARCANE, "thaumcraft.common.tiles.TileArcaneWorkbench");
        if (Loader.isModLoaded("Automagy")) register(GOLEM, "tuhljin.automagy.tiles.TileEntityGolemWorkbench");
        if (Loader.isModLoaded("WitchingGadgets"))
            register(CUTTING, "witchinggadgets.common.blocks.tiles.TileEntityCuttingTable");
        if (Loader.isModLoaded("TConstruct")) register(TINKERS, "tconstruct.tools.logic.CraftingStationLogic");
    }

    // Resolve optional host APIs once. No host classes are linked in a bare Forge game.
    private static void register(int kind, String name) {
        try {
            Class<?> type = Class.forName(name, false, Tables.class.getClassLoader());
            Tables adapter = new Tables(kind);
            if (kind == REMOTE) adapter.remote = new RemoteWorkbench(type);
            else if (kind == PROJECT) {
                type.asSubclass(IInventory.class);
                adapter.pattern = type.getMethod("invCrafting");
                adapter.isPlan = type.getMethod("isPlanRecipe");
                adapter.result = type.getMethod("invResult");
            } else if (kind == AAC) {
                adapter.pattern = type.getMethod("getPattern", int.class);
                adapter.result = type.getMethod("getOutput");
            } else if (kind == FORESTRY) {
                try {
                    adapter.pattern = type.getMethod("getCraftingDisplay");
                } catch (NoSuchMethodException older) {
                    adapter.pattern = type.getMethod("getCraftingInventory");
                }
                adapter.result = type.getMethod("getResult");
            } else if (kind == GOLEM) {
                adapter.recipes = type.getField("invCrafting");
                adapter.recipeIndex = type.getDeclaredField("recipeIndex");
                adapter.recipeIndex.setAccessible(true);
                adapter.result = adapter.recipes.getType()
                    .getComponentType()
                    .getMethod("getCraftingResult");
            } else type.asSubclass(IInventory.class);
            TYPES.put(type, adapter);
            VisualWorkbenchLegacy.LOG.info("Enabled tabletop display for {}", name);
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            VisualWorkbenchLegacy.LOG.warn("Unsupported worktable API for " + name, e);
        }
    }

    public static int packetKind(TileEntity tile) {
        if (tile instanceof TableTile && tile.getWorldObj() != null) {
            Station station = Station.find(tile.getBlockType());
            return station == null ? 0 : station.kind;
        }
        return kind(tile);
    }

    public static int kind(TileEntity tile) {
        if (tile instanceof UncraftingTile) return UNCRAFTING;
        if (tile instanceof SmithingTile) return SMITHING;
        if (tile instanceof BookTable) return BOOK;
        Tables adapter = tile == null ? null : TYPES.get(tile.getClass());
        return adapter == null || adapter.disabled ? 0 : adapter.kind;
    }

    public static boolean visible(TileEntity tile) {
        int kind = kind(tile);
        if (kind == 0) return false;
        if (tile instanceof TableTile || tile instanceof UncraftingTile)
            return TableOptions.mode(tile.getBlockType()) == TableOptions.Mode.PERSISTENT;
        return TableOptions.displays(tile.getBlockType(), kind);
    }

    public static ItemStack[] read(TileEntity tile) {
        return read(tile, null);
    }

    public static ItemStack[] read(TileEntity tile, ItemStack[] previous) {
        if (tile instanceof UncraftingTile table) return table.display();
        if (tile instanceof SmithingTile table) return Station.smithing(table, table.preview());
        if (tile instanceof BookTable book) return book.visualworkbenchlegacy$pattern();
        Tables adapter = TYPES.get(tile.getClass());
        try {
            if (adapter.remote != null) return adapter.remote.read(tile, previous);
            return adapter.snapshot(tile);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
            adapter.disabled = true;
            VisualWorkbenchLegacy.LOG.warn(
                "Disabling display for " + tile.getClass()
                    .getName(),
                ex);
            return new ItemStack[10];
        }
    }

    private ItemStack[] snapshot(TileEntity tile) throws ReflectiveOperationException {
        ItemStack[] stacks = new ItemStack[10];
        IInventory grid = kind == FORESTRY ? (IInventory) pattern.invoke(tile) : kind == AAC ? null : (IInventory) tile;
        if (kind == CUTTING) {
            // The host already renders the gem and three essence vials.
            if (grid.getStackInSlot(0) != null) stacks[9] = ItemStack.copyItemStack(grid.getStackInSlot(4));
            return stacks;
        }
        // ProjectRed leaves invCrafting populated after clearing a recipe. Use it only for an active plan.
        if (kind == PROJECT && (boolean) isPlan.invoke(tile)) grid = (IInventory) pattern.invoke(tile);
        if (kind == GOLEM) {
            // The tile inventory holds stock. Only the selected ghost pattern belongs on the table.
            IInventory[] patterns = (IInventory[]) recipes.get(tile);
            int index = recipeIndex.getInt(tile);
            if (index < 0 || index >= patterns.length || patterns[index] == null) return stacks;
            grid = patterns[index];
        }
        boolean filled = false;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = kind == AAC ? (ItemStack) pattern.invoke(tile, i)
                : grid.getStackInSlot(kind == TINKERS ? i + 1 : i);
            if (stack != null && stack.stackSize > 0) {
                stacks[i] = stack.copy();
                filled = true;
            }
        }
        if (filled) {
            ItemStack output = switch (kind) {
                case VANILLA -> ((TableTile) tile).preview();
                case TINKERS -> grid.getStackInSlot(0);
                // Slots 9-26 are supplies. Slot 27 is the plan, never a display input.
                case PROJECT -> ((IInventory) result.invoke(tile)).getStackInSlot(0);
                case ARCANE -> grid.getStackInSlot(9); // Thaumcraft owns research, vis and the wand in slot 10.
                case GOLEM -> (ItemStack) result.invoke(grid); // Avoid the tile's mutating fuzzy recipe search.
                default -> (ItemStack) result.invoke(tile);
            };
            if (output != null && output.stackSize > 0) stacks[9] = output.copy();
        }
        return stacks;
    }
}
