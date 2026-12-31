package industries.angelic.visualworkbenchlegacy.mixins.late;

import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "twilightforest.inventory.InventoryTFGoblinInput", remap = false)
public interface AccessorGoblinInput {

    @Accessor(value = "stackInput", remap = false)
    void visualworkbenchlegacy$setSource(ItemStack[] source);
}
