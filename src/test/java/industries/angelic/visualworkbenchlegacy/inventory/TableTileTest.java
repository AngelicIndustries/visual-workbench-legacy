package industries.angelic.visualworkbenchlegacy.inventory;

import static org.junit.Assert.*;

import java.io.File;
import java.util.Collections;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Bootstrap;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;

import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.relauncher.FMLInjectionData;
import cpw.mods.fml.relauncher.FMLRelaunchLog;
import cpw.mods.fml.relauncher.Side;
import industries.angelic.visualworkbenchlegacy.compat.BookTable;
import industries.angelic.visualworkbenchlegacy.compat.Station;
import industries.angelic.visualworkbenchlegacy.compat.TableOptions;
import industries.angelic.visualworkbenchlegacy.compat.Tables;
import industries.angelic.visualworkbenchlegacy.network.DisplayMessage;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;

@RunWith(ForgeTestRunner.class)
public class TableTileTest {

    @BeforeClass
    public static void bootstrap() throws Exception {
        Loader.injectData("7", "99", "40", "1614", "1.7.10", "9.05", new File("."), Collections.emptyList());
        java.lang.reflect.Field side = FMLRelaunchLog.class.getDeclaredField("side");
        side.setAccessible(true);
        side.set(null, Side.SERVER);
        java.lang.reflect.Field home = FMLInjectionData.class.getDeclaredField("minecraftHome");
        home.setAccessible(true);
        home.set(null, new File("."));
        Bootstrap.func_151354_b();
        TileEntity.addMapping(TableTile.class, "test:workbench");
        TileEntity.addMapping(SmithingTile.class, "test:smithing");
        TileEntity.addMapping(UncraftingTile.class, "test:uncrafting");
    }

    @Test
    public void closeLeavesSharedSparseGridAndNbtIntact() {
        TableTile table = new TableTile();
        TableGrid first = new TableGrid(null, table);
        TableGrid second = new TableGrid(null, table);
        ItemStack tool = new ItemStack(Items.iron_pickaxe, 1, 53).setStackDisplayName("Old pick");
        first.setInventorySlotContents(8, tool);
        second.setInventorySlotContents(2, new ItemStack(Blocks.planks, 7, 3));
        assertSame(tool, second.getStackInRowAndColumn(2, 2));
        for (int i = 0; i < 9; i++) assertNull(first.getStackInSlotOnClosing(i));
        assertEquals(2, table.occupied());
        NBTTagCompound saved = new NBTTagCompound();
        table.writeToNBT(saved);
        TableTile loaded = new TableTile();
        loaded.setInventorySlotContents(0, new ItemStack(Items.apple));
        loaded.readFromNBT(saved);
        assertEquals(2, loaded.occupied());
        assertNull(loaded.getStackInSlot(0));
        assertTrue(ItemStack.areItemStacksEqual(tool, loaded.getStackInSlot(8)));
        assertTrue(ItemStack.areItemStacksEqual(first.getStackInSlot(2), loaded.getStackInSlot(2)));
        assertEquals(1, loaded.decrStackSize(8, 1).stackSize);
        assertEquals(1, loaded.occupied());
        assertNull(loaded.decrStackSize(8, 1));
    }

    @Test
    public void smithingStoresOnlyTheTwoRealInputs() {
        SmithingTile tile = new SmithingTile();
        TableGrid a = new TableGrid(null, tile);
        TableGrid b = new TableGrid(null, tile);
        assertEquals(2, a.getSizeInventory());
        assertEquals(2, a.resultSlot());
        ItemStack tool = new ItemStack(Items.diamond_pickaxe, 1, 73).setStackDisplayName("Prospector");
        a.setInventorySlotContents(0, tool);
        b.setInventorySlotContents(1, new ItemStack(Items.gold_ingot, 3));
        assertSame(tool, b.getStackInRowAndColumn(0, 0));
        assertSame(tile.getStackInSlot(1), a.getStackInRowAndColumn(1, 0));
        assertNull(a.getStackInSlotOnClosing(0));
        assertFalse(tile.isItemValidForSlot(2, tool));
        assertFalse(tile.canInsertItem(0, tool, 1));
        assertEquals(0, tile.getAccessibleSlotsFromSide(1).length);
        tile.setInventorySlotContents(2, new ItemStack(Items.apple));
        NBTTagCompound tag = new NBTTagCompound();
        tile.writeToNBT(tag);
        SmithingTile loaded = new SmithingTile();
        loaded.readFromNBT(tag);
        assertEquals(2, loaded.occupied());
        assertTrue(ItemStack.areItemStacksEqual(tool, loaded.getStackInSlot(0)));
        assertNull(loaded.getStackInSlot(2));
        assertEquals(3, loaded.getStackInSlot(1).stackSize);
    }

    @Test
    public void smithingDisplaysCopiesAndHidesStaleResults() {
        Container menu = new Container() {

            {
                InventoryCrafting inputs = new InventoryCrafting(this, 2, 1);
                addSlotToContainer(new Slot(inputs, 0, 0, 0));
                addSlotToContainer(new Slot(inputs, 1, 0, 0));
                addSlotToContainer(new Slot(new InventoryBasic("result", false, 1), 0, 0, 0));
            }

            @Override
            public boolean canInteractWith(EntityPlayer player) {
                return true;
            }
        };
        ItemStack pick = new ItemStack(Items.iron_pickaxe);
        menu.getSlot(0)
            .putStack(pick);
        menu.getSlot(2)
            .putStack(new ItemStack(Items.diamond_pickaxe));
        assertNull(Station.SMITHING.read(menu)[9]);
        menu.getSlot(1)
            .putStack(new ItemStack(Items.diamond));
        ItemStack[] stacks = Station.SMITHING.read(menu);
        assertNotSame(pick, stacks[3]);
        assertEquals(Items.iron_pickaxe, stacks[3].getItem());
        assertEquals(Items.diamond, stacks[5].getItem());
        assertEquals(Items.diamond_pickaxe, stacks[9].getItem());
        for (int i : new int[] { 0, 1, 2, 4, 6, 7, 8 }) assertNull(stacks[i]);
    }

    @Test
    public void hopperBalancesOnlyMatchingStacksAndNeverExtracts() {
        TableTile table = new TableTile();
        ItemStack planks = new ItemStack(Blocks.planks);
        table.setInventorySlotContents(1, new ItemStack(Blocks.planks, 8));
        table.setInventorySlotContents(5, new ItemStack(Blocks.planks, 2));
        for (int side = 0; side < 6; side++) {
            assertFalse(table.canInsertItem(0, planks, side));
            assertFalse(table.canInsertItem(1, planks, side));
            assertTrue(table.canInsertItem(5, planks, side));
            assertTrue(table.canInsertItem(0, new ItemStack(Blocks.planks, 1, 1), side));
            assertTrue(
                table.canInsertItem(
                    0,
                    planks.copy()
                        .setStackDisplayName("Named"),
                    side));
            for (int slot : table.getAccessibleSlotsFromSide(side))
                assertFalse(table.canExtractItem(slot, planks, side));
        }
    }

    @Test
    public void resultIsDerivedAndNeverBecomesAStoredStack() {
        TableTile table = new TableTile();
        table.setInventorySlotContents(0, new ItemStack(Blocks.planks));
        table.setInventorySlotContents(3, new ItemStack(Blocks.planks));
        assertEquals(
            Items.stick,
            table.preview()
                .getItem());
        assertEquals(4, table.preview().stackSize);
        NBTTagCompound saved = new NBTTagCompound();
        table.writeToNBT(saved);
        assertEquals(
            2,
            saved.getTagList("Items", 10)
                .tagCount());
        assertEquals(9, table.getSizeInventory());
        assertNull(table.getStackInSlot(9));
        table.decrStackSize(3, 1);
        assertEquals(
            net.minecraft.item.Item.getItemFromBlock(Blocks.wooden_button),
            table.preview()
                .getItem());
        table.decrStackSize(0, 1);
        assertNull(table.preview());
    }

    @Test
    public void unattendedRecipeCannotConsumeStoredItems() {
        TableTile table = new TableTile();
        table.setInventorySlotContents(2, new ItemStack(Items.apple, 3));
        ShapelessRecipes recipe = new ShapelessRecipes(
            new ItemStack(Items.stick),
            Collections.singletonList(new ItemStack(Items.apple))) {

            @Override
            public ItemStack getCraftingResult(InventoryCrafting grid) {
                grid.getStackInSlot(2).stackSize--;
                grid.setInventorySlotContents(2, null);
                return super.getCraftingResult(grid);
            }
        };
        CraftingManager manager = CraftingManager.getInstance();
        manager.getRecipeList()
            .add(0, recipe);
        try {
            assertEquals(
                Items.stick,
                table.preview()
                    .getItem());
            assertEquals(3, table.getStackInSlot(2).stackSize);
        } finally {
            manager.getRecipeList()
                .remove(recipe);
        }
    }

    @Test
    public void displayPacketPreservesPositionsAndOutput() {
        DisplayMessage message = new DisplayMessage();
        message.dimension = -1;
        message.x = -130;
        message.z = 45;
        message.y = 200;
        message.kind = 2;
        message.stacks = new ItemStack[10];
        message.stacks[2] = new ItemStack(Items.iron_pickaxe, 1, 17).setStackDisplayName("Tagged");
        message.stacks[9] = new ItemStack(Items.stick, 4);
        ByteBuf buf = Unpooled.buffer();
        try {
            message.toBytes(buf);
            DisplayMessage copy = new DisplayMessage();
            copy.fromBytes(buf);
            assertEquals(0, buf.readableBytes());
            assertEquals(-1, copy.dimension);
            assertEquals(-130, copy.x);
            assertEquals(45, copy.z);
            assertEquals(200, copy.y);
            assertEquals(2, copy.kind);
            for (int i = 0; i < 10; i++) assertTrue(ItemStack.areItemStacksEqual(message.stacks[i], copy.stacks[i]));
        } finally {
            buf.release();
        }
    }

    @Test
    public void bookReadsSparseSlotsAndIgnoresInvalidOrOrphanResults() {
        NBTTagCompound book = new NBTTagCompound();
        book.setTag("result", new ItemStack(Items.stick, 4).writeToNBT(new NBTTagCompound()));
        assertNull(BookTable.readBook(book)[9]);
        NBTTagList grid = new NBTTagList();
        for (int slot : new int[] { 8, 5, 9, -1 }) {
            NBTTagCompound item = new ItemStack(Blocks.planks, 1, 2).writeToNBT(new NBTTagCompound());
            item.setByte("Slot", (byte) slot);
            grid.appendTag(item);
        }
        book.setTag("grid", grid);
        ItemStack[] shown = BookTable.readBook(book);
        assertNull(shown[0]);
        assertEquals(2, shown[8].getItemDamage());
        assertEquals(2, shown[5].getItemDamage());
        assertEquals(Items.stick, shown[9].getItem());
        assertEquals(4, shown[9].stackSize);
        shown[8].stackSize = 0;
        assertEquals(1, BookTable.readBook(book)[8].stackSize);
    }

    private static class Menu extends Container {

        final InventoryCrafting grid = new InventoryCrafting(this, 3, 3);

        Menu(int first) {
            InventoryBasic other = new InventoryBasic("test", false, first);
            for (int i = 0; i < first; i++) addSlotToContainer(new Slot(other, i, 0, 0));
            for (int i = 0; i < 9; i++) addSlotToContainer(new Slot(grid, i, 0, 0));
        }

        @Override
        public boolean canInteractWith(EntityPlayer player) {
            return true;
        }
    }

    @Test
    public void twilightPersistsOnlyRealSourceAndAssemblySlots() {
        ItemStack tool = new ItemStack(Items.iron_pickaxe, 1, 57).setStackDisplayName("Old pick");
        NBTTagCompound tag = new NBTTagCompound();
        NBTTagList items = new NBTTagList();
        for (int slot : new int[] { 0, 1, 2, 4, 10, 11, 15, 19, 20, 255 }) {
            ItemStack stack = slot == 0 ? tool : new ItemStack(Blocks.planks, slot, 2);
            NBTTagCompound entry = stack.writeToNBT(new NBTTagCompound());
            entry.setByte("Slot", (byte) slot);
            items.appendTag(entry);
        }
        tag.setTag("Items", items);
        UncraftingTile table = new UncraftingTile();
        table.readFromNBT(tag);
        Menu menu = new Menu(11);
        menu.getSlot(1)
            .putStack(new ItemStack(Items.diamond_pickaxe));
        table.changed(menu);
        ItemStack[] display = table.display();
        assertEquals(11, display[0].stackSize);
        assertEquals(15, display[4].stackSize);
        assertEquals(19, display[8].stackSize);
        assertEquals(Items.diamond_pickaxe, display[9].getItem());
        display[4].stackSize = 1;
        NBTTagCompound saved = new NBTTagCompound();
        table.writeToNBT(saved);
        NBTTagList real = saved.getTagList("Items", 10);
        assertEquals(4, real.tagCount());
        assertTrue(ItemStack.areItemStacksEqual(tool, ItemStack.loadItemStackFromNBT(real.getCompoundTagAt(0))));
        UncraftingTile loaded = new UncraftingTile();
        loaded.readFromNBT(saved);
        assertEquals(15, loaded.display()[4].stackSize);
        assertNull(loaded.display()[9]);
        assertNull(loaded.display()[1]);
    }

    @Test
    public void twilightShowsToolAloneAndClearsAfterRemoval() {
        UncraftingTile tile = new UncraftingTile();
        ItemStack tool = new ItemStack(Items.iron_pickaxe, 1, 27).setStackDisplayName("Dismantle");
        NBTTagCompound tag = new NBTTagCompound();
        NBTTagList items = new NBTTagList();
        NBTTagCompound entry = tool.writeToNBT(new NBTTagCompound());
        entry.setByte("Slot", (byte) 0);
        items.appendTag(entry);
        tag.setTag("Items", items);
        tile.readFromNBT(tag);
        ItemStack[] display = tile.display();
        assertTrue(ItemStack.areItemStacksEqual(tool, display[4]));
        for (int i = 0; i < display.length; i++) if (i != 4) assertNull(display[i]);
        tile.readFromNBT(new NBTTagCompound());
        for (ItemStack stack : tile.display()) assertNull(stack);
    }

    @Test
    public void harvestDisplaysCopyIngredientsAndHostOutput() {
        Menu menu = new Menu(1);
        menu.grid.setInventorySlotContents(3, new ItemStack(Items.apple, 2));
        menu.getSlot(0)
            .putStack(new ItemStack(Items.golden_apple));
        for (Station station : new Station[] { Station.POT, Station.BOARD }) {
            ItemStack[] display = station.read(menu);
            assertEquals(Items.apple, display[3].getItem());
            assertEquals(Items.golden_apple, display[9].getItem());
            display[3].stackSize--;
            assertEquals(2, menu.grid.getStackInSlot(3).stackSize);
            assertNotSame(
                display[9],
                menu.getSlot(0)
                    .getStack());
        }
    }

    @Test
    public void temporaryUncraftingHidesVirtualSlotsAndUsesAssemblyResult() {
        Menu menu = new Menu(11);
        menu.getSlot(0)
            .putStack(new ItemStack(Items.iron_pickaxe));
        menu.getSlot(3)
            .putStack(new ItemStack(Items.iron_ingot));
        menu.getSlot(1)
            .putStack(new ItemStack(Items.diamond_pickaxe));
        ItemStack[] tool = Station.UNCRAFTING.read(menu);
        assertEquals(Items.iron_pickaxe, tool[4].getItem());
        for (int i = 0; i < tool.length; i++) if (i != 4) assertNull(tool[i]);
        menu.grid.setInventorySlotContents(2, new ItemStack(Items.diamond));
        ItemStack[] parts = Station.UNCRAFTING.read(menu);
        assertEquals(Items.diamond, parts[2].getItem());
        assertNull(parts[4]);
        assertEquals(Items.diamond_pickaxe, parts[9].getItem());
    }

    @Test
    public void disablingHoppersKeepsManualStorageUsable() {
        boolean previous = TableOptions.hopperInsertion;
        try {
            TableOptions.hopperInsertion = false;
            TableTile table = new TableTile();
            ItemStack apple = new ItemStack(Items.apple);
            for (int side = 0; side < 6; side++) {
                assertEquals(0, table.getAccessibleSlotsFromSide(side).length);
                assertFalse(table.canInsertItem(0, apple, side));
            }
            table.setInventorySlotContents(0, apple);
            assertSame(apple, table.getStackInSlot(0));
        } finally {
            TableOptions.hopperInsertion = previous;
        }
    }

    @Test
    public void modesAreIndependentAndSurviveConfigReload() throws Exception {
        File file = File.createTempFile("visualworkbenchlegacy-", ".cfg");
        file.deleteOnExit();
        TableOptions.load(file);
        TableOptions.init();
        assertEquals(TableOptions.Mode.PERSISTENT, TableOptions.mode(Blocks.crafting_table));
        assertEquals(TableOptions.Mode.OFF, TableOptions.mode(Blocks.stone));
        for (TableOptions.Mode mode : TableOptions.Mode.values()) {
            TableOptions.config.getCategory("tables")
                .get("minecraft:crafting_table")
                .set(mode.name());
            TableOptions.config.getCategory("native")
                .get("Thaumcraft Arcane Workbench")
                .set(false);
            TableOptions.config.save();
            TableOptions.load(file);
            TableOptions.init();
            assertEquals(mode, TableOptions.mode(Blocks.crafting_table));
            assertEquals(mode.display, TableOptions.displays(Blocks.crafting_table, Tables.VANILLA));
            assertFalse(TableOptions.displays(Blocks.crafting_table, Tables.ARCANE));
            assertTrue(TableOptions.displays(Blocks.crafting_table, Tables.GOLEM));
        }
    }
}
