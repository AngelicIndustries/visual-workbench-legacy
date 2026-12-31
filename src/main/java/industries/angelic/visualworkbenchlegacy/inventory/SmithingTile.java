package industries.angelic.visualworkbenchlegacy.inventory;

import net.minecraft.item.ItemStack;

public final class SmithingTile extends TableTile {

    public SmithingTile() {
        super(2, 1, 2);
    }

    // The two inputs have different roles. Only the smithing menu chooses their slots.
    @Override
    public boolean canInsertItem(int slot, ItemStack stack, int side) {
        return false;
    }

    @Override
    public int[] getAccessibleSlotsFromSide(int side) {
        return NO_SLOTS;
    }
}
