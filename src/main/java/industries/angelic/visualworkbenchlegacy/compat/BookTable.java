package industries.angelic.visualworkbenchlegacy.compat;

import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

// Implemented by the base BiblioCraft tile and inherited by BiblioWoods.
public interface BookTable {

    boolean isLocked();

    default ItemStack[] visualworkbenchlegacy$pattern() {
        ItemStack book = ((IInventory) this).getStackInSlot(0);
        if (isLocked() || book == null
            || !book.getItem()
                .getClass()
                .getName()
                .equals("jds.bibliocraft.items.ItemRecipeBook"))
            return new ItemStack[10];
        return readBook(book.getTagCompound());
    }

    static ItemStack[] readBook(NBTTagCompound tag) {
        ItemStack[] display = new ItemStack[10];
        if (tag == null) return display;
        NBTTagList grid = tag.getTagList("grid", 10);
        boolean filled = false;
        for (int i = 0; i < grid.tagCount(); i++) {
            NBTTagCompound entry = grid.getCompoundTagAt(i);
            int slot = entry.getByte("Slot") & 255;
            if (slot >= 9 || !entry.hasKey("Slot")) continue;
            ItemStack stack = ItemStack.loadItemStackFromNBT(entry);
            if (stack == null || stack.stackSize <= 0) continue;
            display[slot] = stack;
            filled = true;
        }
        if (filled && tag.hasKey("result", 10))
            display[9] = ItemStack.loadItemStackFromNBT(tag.getCompoundTag("result"));
        return display;
    }
}
