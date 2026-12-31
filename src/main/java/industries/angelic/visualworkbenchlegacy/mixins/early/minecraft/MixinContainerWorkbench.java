package industries.angelic.visualworkbenchlegacy.mixins.early.minecraft;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerWorkbench;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import industries.angelic.visualworkbenchlegacy.inventory.TableGrid;

@Mixin(ContainerWorkbench.class)
public abstract class MixinContainerWorkbench extends Container {

    @Shadow
    public InventoryCrafting craftMatrix;

    @Redirect(method = "<init>", at = @At(value = "NEW", target = "net/minecraft/inventory/InventoryCrafting"))
    private InventoryCrafting visualworkbenchlegacy$create(Container owner, int width, int height) {
        return TableGrid.create(owner, width, height);
    }

    // A click packet can arrive before the next vanilla distance check.
    @Override
    public ItemStack slotClick(int slot, int button, int mode, EntityPlayer player) {
        if (craftMatrix instanceof TableGrid grid) {
            if (!grid.isUseableByPlayer(player)) return null;
            if (slot == 0) onCraftMatrixChanged(grid);
        }
        return super.slotClick(slot, button, mode, player);
    }

    @Inject(method = "onContainerClosed", at = @At("HEAD"))
    private void visualworkbenchlegacy$close(EntityPlayer player, CallbackInfo ci) {
        if (craftMatrix instanceof TableGrid grid) grid.close();
    }

    @Inject(method = "canInteractWith", at = @At("HEAD"), cancellable = true)
    private void visualworkbenchlegacy$validate(EntityPlayer player, CallbackInfoReturnable<Boolean> cir) {
        if (craftMatrix instanceof TableGrid grid && !grid.isUseableByPlayer(player)) cir.setReturnValue(false);
    }
}
