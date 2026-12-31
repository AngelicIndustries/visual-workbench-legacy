package industries.angelic.visualworkbenchlegacy.compat;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

final class RemoteWorkbench {

    private final Field matrix;
    private final Constructor<?> create;
    private final Method bind, results;

    RemoteWorkbench(Class<?> type) throws ReflectiveOperationException {
        matrix = type.getField("craftMatrix");
        Class<?> grid = matrix.getType();
        create = grid.getConstructor(int.class, int.class);
        bind = grid.getMethod("setContainer", Container.class);
        Class<?> menu = Class
            .forName("remoteio.common.inventory.container.ContainerIntelligentWorkbench", false, type.getClassLoader());
        results = menu.getMethod("getAllCraftingResults", grid, World.class);
    }

    ItemStack[] read(TileEntity tile, ItemStack[] previous) throws ReflectiveOperationException {
        IInventory grid = (IInventory) matrix.get(tile);
        boolean same = previous != null;
        boolean empty = true;
        for (int i = 0; i < 9; i++) {
            ItemStack item = grid.getStackInSlot(i);
            if (item != null) empty = false;
            if (same && !ItemStack.areItemStacksEqual(item, previous[i])) same = false;
        }
        // The host scans every recipe. Reuse the last preview while the player keeps the GUI open.
        if (same) return previous;
        ItemStack[] display = new ItemStack[10];
        if (empty) return display;

        IInventory copy = (IInventory) create.newInstance(3, 3);
        bind.invoke(copy, new Container() {

            @Override
            public boolean canInteractWith(EntityPlayer player) {
                return false;
            }
        });
        for (int i = 0; i < 9; i++) {
            display[i] = ItemStack.copyItemStack(grid.getStackInSlot(i));
            copy.setInventorySlotContents(i, ItemStack.copyItemStack(display[i]));
        }
        // Each viewer can select a different output. Only one possible result is shared.
        List<?> choices = (List<?>) results.invoke(null, copy, tile.getWorldObj());
        if (choices.size() == 1) display[9] = ItemStack.copyItemStack((ItemStack) choices.get(0));
        return display;
    }
}
