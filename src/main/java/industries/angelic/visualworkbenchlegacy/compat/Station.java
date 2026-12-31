package industries.angelic.visualworkbenchlegacy.compat;

import net.minecraft.block.Block;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;

// Menu snapshots for display-only mode. Only real inputs may be shown.
public enum Station {

    WORKBENCH(Tables.VANILLA, "", "", 1),
    UNCRAFTING(Tables.UNCRAFTING, "twilightforest.block.BlockTFUncraftingTable",
        "twilightforest.inventory.ContainerTFUncrafting", 1),
    BOARD(7, "com.pam.harvestcraft.BlockPamCuttingBoard", "com.pam.harvestcraft.ContainerPamCuttingBoard", .0625),
    POT(8, "com.pam.harvestcraft.BlockPamPot", "com.pam.harvestcraft.ContainerPamPot", .4);

    public final int kind;
    public final double height;
    private final String blockName, menuName;

    Station(int kind, String blockName, String menuName, double height) {
        this.kind = kind;
        this.blockName = blockName;
        this.menuName = menuName;
        this.height = height;
    }

    public static Station find(Block block) {
        if (Workbenches.supports(block)) return WORKBENCH;
        for (Station station : values()) if (station.blockName.equals(
            block.getClass()
                .getName()))
            return station;
        return null;
    }

    public boolean matches(Block block, Container menu) {
        if (this == WORKBENCH) return Workbenches.matches(block, menu);
        return menuName.equals(
            menu.getClass()
                .getName());
    }

    public boolean accepts(Block block, Container menu) {
        if (!matches(block, menu)) return false;
        if (this == UNCRAFTING) return menu.inventorySlots.size() >= 20;
        return menu.inventorySlots.size() >= 10 && menu.getSlot(1).inventory instanceof InventoryCrafting;
    }

    public ItemStack[] read(Container menu) {
        int first = this == UNCRAFTING ? 11 : 1;
        IInventory grid = menu.getSlot(first).inventory;
        ItemStack[] stacks = new ItemStack[10];
        boolean filled = false;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = grid.getStackInSlot(i);
            if (stack != null && stack.stackSize > 0) {
                stacks[i] = stack.copy();
                filled = true;
            }
        }
        if (filled) stacks[9] = ItemStack.copyItemStack(
            menu.getSlot(this == UNCRAFTING ? 1 : 0)
                .getStack());
        else if (this == UNCRAFTING) stacks[4] = ItemStack.copyItemStack(
            menu.getSlot(0)
                .getStack());
        return stacks;
    }
}
