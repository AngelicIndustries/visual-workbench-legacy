package industries.angelic.visualworkbenchlegacy.inventory;

import java.util.Arrays;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import industries.angelic.visualworkbenchlegacy.VisualWorkbenchLegacy;
import industries.angelic.visualworkbenchlegacy.mixins.early.minecraft.AccessorCraftingGrid;
import industries.angelic.visualworkbenchlegacy.mixins.late.AccessorGoblinInput;

// Only the source and assembly inventories belong to the block. Each viewer keeps
// their own Twilight Forest menu, virtual components, result and XP checks.
public final class UncraftingTile extends TileEntity {

    private final ItemStack[] source = new ItemStack[1];
    private final ItemStack[] assembly = new ItemStack[9];
    private long revision;
    private boolean removed;
    private boolean needsPreview;
    private ItemStack preview;

    @Override
    public boolean canUpdate() {
        return false;
    }

    public void bind(Container menu) {
        ((AccessorGoblinInput) menu.getSlot(0).inventory).visualworkbenchlegacy$setSource(source);
        ((AccessorCraftingGrid) menu.getSlot(11).inventory).visualworkbenchlegacy$setStacks(assembly);
    }

    public boolean usable(EntityPlayer player) {
        return !removed && !isInvalid()
            && player.worldObj == worldObj
            && player.getDistanceSq(xCoord + .5, yCoord + .5, zCoord + .5) <= 64
            && worldObj.blockExists(xCoord, yCoord, zCoord)
            && worldObj.getTileEntity(xCoord, yCoord, zCoord) == this;
    }

    public long revision() {
        return revision;
    }

    public void changed(Container menu) {
        if (removed || isInvalid()) return;
        preview = ItemStack.copyItemStack(
            menu.getSlot(1)
                .getStack());
        needsPreview = false;
        revision++;
        markDirty();
    }

    public ItemStack[] display() {
        ItemStack[] stacks = new ItemStack[10];
        boolean filled = false;
        for (int i = 0; i < assembly.length; i++) {
            if (assembly[i] != null && assembly[i].stackSize > 0) {
                stacks[i] = assembly[i].copy();
                filled = true;
            }
        }
        if (filled) {
            if (needsPreview && worldObj != null) {
                needsPreview = false;
                preview = restoredPreview();
            }
            stacks[9] = ItemStack.copyItemStack(preview);
        } else stacks[4] = ItemStack.copyItemStack(source[0]);
        return stacks;
    }

    // After a reload the host must resolve recrafting and enchantments as well as
    // ordinary recipes. Use a detached menu once, without a player or live inputs.
    private ItemStack restoredPreview() {
        try {
            Container menu = Class.forName("twilightforest.inventory.ContainerTFUncrafting")
                .asSubclass(Container.class)
                .getConstructor(InventoryPlayer.class, World.class, int.class, int.class, int.class)
                .newInstance(new InventoryPlayer(null), worldObj, xCoord, yCoord, zCoord);
            ItemStack[] copy = new ItemStack[assembly.length];
            for (int i = 0; i < copy.length; i++) copy[i] = ItemStack.copyItemStack(assembly[i]);
            ((AccessorCraftingGrid) menu.getSlot(11).inventory).visualworkbenchlegacy$setStacks(copy);
            menu.getSlot(0).inventory.setInventorySlotContents(0, ItemStack.copyItemStack(source[0]));
            return menu.getSlot(1)
                .getStack();
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            VisualWorkbenchLegacy.LOG.warn("Could not preview the saved Twilight Forest recipe", e);
            return null;
        }
    }

    public boolean hasInputs() {
        if (source[0] != null) return true;
        for (ItemStack stack : assembly) if (stack != null) return true;
        return false;
    }

    public void dropInputs() {
        if (removed) return;
        removed = true;
        drop(source);
        drop(assembly);
    }

    private void drop(ItemStack[] items) {
        for (int i = 0; i < items.length; i++) {
            ItemStack stack = items[i];
            items[i] = null;
            if (stack == null || stack.stackSize <= 0) continue;
            EntityItem item = new EntityItem(worldObj, xCoord + .5, yCoord + .5, zCoord + .5, stack);
            item.delayBeforeCanPickup = 10;
            worldObj.spawnEntityInWorld(item);
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        // Match the host slot numbers. Slot 1 and slots 2-10 are always derived.
        NBTTagList items = new NBTTagList();
        save(items, 0, source[0]);
        for (int i = 0; i < assembly.length; i++) save(items, i + 11, assembly[i]);
        tag.setTag("Items", items);
    }

    private static void save(NBTTagList items, int slot, ItemStack stack) {
        if (stack == null || stack.stackSize <= 0) return;
        NBTTagCompound item = stack.writeToNBT(new NBTTagCompound());
        item.setByte("Slot", (byte) slot);
        items.appendTag(item);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        source[0] = null;
        Arrays.fill(assembly, null);
        NBTTagList items = tag.getTagList("Items", 10);
        for (int i = 0; i < items.tagCount(); i++) {
            NBTTagCompound item = items.getCompoundTagAt(i);
            if (!item.hasKey("Slot", 1)) continue;
            int slot = item.getByte("Slot") & 255;
            if (slot != 0 && (slot < 11 || slot > 19)) continue;
            ItemStack stack = ItemStack.loadItemStackFromNBT(item);
            if (stack == null || stack.stackSize <= 0) continue;
            if (slot == 0) source[0] = stack;
            else assembly[slot - 11] = stack;
        }
        preview = null;
        needsPreview = true;
        revision++;
    }
}
