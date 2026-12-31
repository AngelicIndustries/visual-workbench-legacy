package industries.angelic.visualworkbenchlegacy.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import industries.angelic.visualworkbenchlegacy.compat.Station;
import industries.angelic.visualworkbenchlegacy.compat.TableOptions;
import industries.angelic.visualworkbenchlegacy.network.OpenStations;

// Scope binding to the block's own open call. Portable workbenches can use arbitrary coordinates.
public final class TableGrid extends InventoryCrafting {

    private static final ThreadLocal<TableTile> OPENING = new ThreadLocal<>();
    private final TableTile table;
    private final Container menu;

    public static void open(EntityPlayer player, World world, int x, int y, int z, Runnable action) {
        if (!(world instanceof WorldServer server) || !(player instanceof EntityPlayerMP editor)) {
            action.run();
            return;
        }
        TableOptions.Mode mode = TableOptions.mode(world.getBlock(x, y, z));
        if (mode.storage && world.getTileEntity(x, y, z) instanceof TableTile table) {
            open(table, action);
            return;
        }
        if (!mode.storage) recover(world, x, y, z);
        Container previous = player.openContainer;
        action.run();
        if (mode == TableOptions.Mode.DISPLAY_ONLY && player.openContainer != previous)
            OpenStations.opened(editor, server, x, y, z);
    }

    // A table saved before storage was disabled may still have real inputs.
    public static void recover(World world, int x, int y, int z) {
        if (world.isRemote) return;
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof TableTile table) table.dropInputs();
        else if (tile instanceof UncraftingTile table) table.dropInputs();
        else return;
        world.removeTileEntity(x, y, z);
        world.markTileEntityChunkModified(x, y, z, tile);
    }

    private static void open(TableTile table, Runnable action) {
        TableTile previous = OPENING.get();
        OPENING.set(table);
        try {
            action.run();
        } finally {
            if (previous == null) OPENING.remove();
            else OPENING.set(previous);
        }
    }

    public static InventoryCrafting create(Container owner, int width, int height) {
        TableTile table = OPENING.get();
        Station station = table == null ? null : Station.find(table.getBlockType());
        if (station == null || !station.matches(table.getBlockType(), owner)
            || width != table.width
            || height != table.height) return new InventoryCrafting(owner, width, height);
        OPENING.remove();
        TableGrid grid = new TableGrid(owner, table);
        table.open(grid);
        return grid;
    }

    TableGrid(Container menu, TableTile table) {
        super(menu, table.width, table.height);
        this.table = table;
        this.menu = menu;
    }

    void refresh() {
        menu.onCraftMatrixChanged(this);
    }

    public int resultSlot() {
        return table.resultSlot;
    }

    ItemStack result() {
        return menu.getSlot(resultSlot())
            .getStack();
    }

    void clearResult() {
        menu.getSlot(resultSlot())
            .putStack(null);
    }

    public void close() {
        table.close(this);
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int index) {
        return null;
    }

    @Override
    public ItemStack getStackInSlot(int index) {
        return table.getStackInSlot(index);
    }

    @Override
    public ItemStack decrStackSize(int index, int amount) {
        return table.decrStackSize(index, amount);
    }

    @Override
    public void setInventorySlotContents(int index, ItemStack stack) {
        table.setInventorySlotContents(index, stack);
    }

    @Override
    public void markDirty() {
        table.markDirty();
    }

    @Override
    public boolean isUseableByPlayer(EntityPlayer player) {
        return table.isUseableByPlayer(player);
    }
}
