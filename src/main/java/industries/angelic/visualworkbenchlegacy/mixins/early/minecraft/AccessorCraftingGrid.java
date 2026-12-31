package industries.angelic.visualworkbenchlegacy.mixins.early.minecraft;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(InventoryCrafting.class)
public interface AccessorCraftingGrid {

    @Accessor("stackList")
    void visualworkbenchlegacy$setStacks(ItemStack[] stacks);
}
