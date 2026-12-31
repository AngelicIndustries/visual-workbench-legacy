package industries.angelic.visualworkbenchlegacy.inventory;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;

import industries.angelic.visualworkbenchlegacy.VisualWorkbenchLegacy;
import industries.angelic.visualworkbenchlegacy.compat.Station;
import industries.angelic.visualworkbenchlegacy.compat.TableOptions;
import industries.angelic.visualworkbenchlegacy.network.Displays;

public class TableTile extends TileEntity implements ISidedInventory {

    static final int[] NO_SLOTS = {};
    private static final int[] SLOTS = { 0, 1, 2, 3, 4, 5, 6, 7, 8 };
    final int width, height, resultSlot;
    private final ItemStack[] items;
    private final List<TableGrid> viewers = new ArrayList<>();
    private boolean removed;
    private boolean refreshing;
    private ItemStack preview;
    private boolean previewDirty = true;

    public TableTile() {
        this(3, 3, 0);
    }

    TableTile(int width, int height, int resultSlot) {
        this.width = width;
        this.height = height;
        this.resultSlot = resultSlot;
        items = new ItemStack[width * height];
    }

    @Override
    public boolean canUpdate() {
        return false;
    }

    void open(TableGrid menu) {
        viewers.add(menu);
        previewDirty = true;
        Displays.changed(this);
    }

    void close(TableGrid menu) {
        viewers.remove(menu);
    }

    public ItemStack preview() {
        if (previewDirty) {
            if (occupied() == 0) preview = null;
            else if (!viewers.isEmpty()) preview = ItemStack.copyItemStack(
                viewers.get(0)
                    .result());
            else preview = computePreview();
            previewDirty = false;
        }
        return preview;
    }

    // A modded recipe may edit its inputs. Previewing an unattended table must leave storage alone.
    private ItemStack computePreview() {
        Container owner = new Container() {

            @Override
            public boolean canInteractWith(EntityPlayer player) {
                return false;
            }
        };
        InventoryCrafting copy = new InventoryCrafting(owner, width, height);
        for (int i = 0; i < items.length; i++) {
            if (items[i] != null) copy.setInventorySlotContents(i, items[i].copy());
        }
        Station station = worldObj == null ? null : Station.find(getBlockType());
        if (station == Station.POT || station == Station.BOARD || station == Station.SMITHING) {
            String manager = station == Station.SMITHING ? "ganymedes01.etfuturum.recipes.SmithingTableRecipes"
                : "com.pam.harvestcraft.CraftingManagerPam" + (station == Station.POT ? "Pot" : "CuttingBoard");
            try {
                Class<?> type = Class.forName(manager);
                Object instance = type.getMethod("getInstance")
                    .invoke(null);
                return (ItemStack) type
                    .getMethod("findMatchingRecipe", InventoryCrafting.class, net.minecraft.world.World.class)
                    .invoke(instance, copy, worldObj);
            } catch (ReflectiveOperationException | LinkageError e) {
                VisualWorkbenchLegacy.LOG.warn("Cannot preview " + manager, e);
                return null;
            }
        }
        return CraftingManager.getInstance()
            .findMatchingRecipe(copy, worldObj);
    }

    @Override
    public void markDirty() {
        previewDirty = true;
        if (worldObj == null || worldObj.isRemote || removed || refreshing) return;
        refreshing = true;
        try {
            for (TableGrid menu : viewers) menu.refresh();
            super.markDirty();
        } finally {
            refreshing = false;
        }
    }

    public int occupied() {
        int count = 0;
        for (ItemStack stack : items) if (stack != null && stack.stackSize > 0) count++;
        return count;
    }

    public void dropInputs() {
        if (removed) return;
        removed = true;
        for (TableGrid menu : viewers) menu.clearResult();
        viewers.clear();
        for (int slot = 0; slot < items.length; slot++) {
            ItemStack stack = items[slot];
            items[slot] = null;
            if (stack == null || stack.stackSize <= 0) continue;
            EntityItem entity = new EntityItem(worldObj, xCoord + 0.5, yCoord + 0.5, zCoord + 0.5, stack);
            entity.delayBeforeCanPickup = 10;
            worldObj.spawnEntityInWorld(entity);
        }
    }

    @Override
    public int getSizeInventory() {
        return items.length;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return slot >= 0 && slot < items.length ? items[slot] : null;
    }

    @Override
    public ItemStack decrStackSize(int slot, int amount) {
        ItemStack stack = getStackInSlot(slot);
        if (stack == null || amount <= 0) return null;
        ItemStack taken;
        if (amount >= stack.stackSize) {
            items[slot] = null;
            taken = stack;
        } else taken = stack.splitStack(amount);
        markDirty();
        return taken;
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int slot) {
        return null;
    }

    @Override
    public void setInventorySlotContents(int slot, ItemStack stack) {
        if (removed || slot < 0 || slot >= items.length) return;
        items[slot] = stack != null && stack.stackSize > 0 ? stack : null;
        markDirty();
    }

    @Override
    public String getInventoryName() {
        return "container.crafting";
    }

    @Override
    public boolean hasCustomInventoryName() {
        return false;
    }

    @Override
    public int getInventoryStackLimit() {
        return 64;
    }

    @Override
    public boolean isUseableByPlayer(EntityPlayer player) {
        return !removed && !isInvalid()
            && player.worldObj == worldObj
            && player.getDistanceSq(xCoord + .5, yCoord + .5, zCoord + .5) <= 64
            && TableOptions.mode(worldObj.getBlock(xCoord, yCoord, zCoord)).storage
            && worldObj.getTileEntity(xCoord, yCoord, zCoord) == this;
    }

    @Override
    public void openInventory() {}

    @Override
    public void closeInventory() {}

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return slot >= 0 && slot < items.length
            && !removed
            && (worldObj == null || TableOptions.mode(getBlockType()).storage);
    }

    @Override
    public int[] getAccessibleSlotsFromSide(int side) {
        return TableOptions.hopperInsertion ? SLOTS : NO_SLOTS;
    }

    @Override
    public boolean canExtractItem(int slot, ItemStack stack, int side) {
        return false;
    }

    @Override
    public boolean canInsertItem(int slot, ItemStack stack, int side) {
        if (!TableOptions.hopperInsertion || stack == null || !isItemValidForSlot(slot, stack)) return false;
        ItemStack current = items[slot];
        if (current != null && !matches(stack, current)) return false;
        int limit = current == null ? stack.getMaxStackSize() : current.stackSize;
        for (int i = current == null ? 0 : slot + 1; i < items.length; i++) {
            if (items[i] != null && items[i].stackSize < limit && matches(stack, items[i])) return false;
        }
        return true;
    }

    private static boolean matches(ItemStack a, ItemStack b) {
        return a.isItemEqual(b) && ItemStack.areItemStackTagsEqual(a, b);
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        NBTTagList list = new NBTTagList();
        for (int i = 0; i < items.length; i++) if (items[i] != null && items[i].stackSize > 0) {
            NBTTagCompound entry = items[i].writeToNBT(new NBTTagCompound());
            entry.setByte("Slot", (byte) i);
            list.appendTag(entry);
        }
        tag.setTag("Items", list);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        Arrays.fill(items, null);
        NBTTagList list = tag.getTagList("Items", 10);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound entry = list.getCompoundTagAt(i);
            int index = entry.getByte("Slot") & 255;
            ItemStack stack = ItemStack.loadItemStackFromNBT(entry);
            if (index < items.length && stack != null && stack.stackSize > 0) items[index] = stack;
        }
        previewDirty = true;
    }
}
