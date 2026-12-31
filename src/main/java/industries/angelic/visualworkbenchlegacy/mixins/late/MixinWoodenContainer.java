package industries.angelic.visualworkbenchlegacy.mixins.late;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import industries.angelic.visualworkbenchlegacy.inventory.TableGrid;

@Pseudo
@Mixin(
    targets = { "com.pam.harvestcraft.ContainerPamPot", "com.pam.harvestcraft.ContainerPamCuttingBoard",
        "mods.natura.gui.WorkbenchContainer",
        "DelirusCrux.Netherlicious.Common.BlockItemUtility.ContainerNetherWorkbench" },
    remap = false)
public abstract class MixinWoodenContainer extends Container {

    @Shadow(remap = false)
    public InventoryCrafting craftMatrix;

    @Redirect(
        method = "<init>",
        at = @At(value = "NEW", target = "net/minecraft/inventory/InventoryCrafting"),
        require = 1)
    private InventoryCrafting visualworkbenchlegacy$create(Container owner, int width, int height) {
        return TableGrid.create(owner, width, height);
    }

    // Natura and Netherlicious drop getStackInSlot(i) directly, even for a shared inventory.
    @Inject(method = { "onContainerClosed", "func_75134_a" }, at = @At("HEAD"), cancellable = true, require = 1)
    private void visualworkbenchlegacy$close(EntityPlayer player, CallbackInfo ci) {
        if (craftMatrix instanceof TableGrid grid) {
            grid.close();
            super.onContainerClosed(player);
            ci.cancel();
        }
    }

    @Inject(method = { "canInteractWith", "func_75145_c" }, at = @At("HEAD"), cancellable = true, require = 1)
    private void visualworkbenchlegacy$validate(EntityPlayer player, CallbackInfoReturnable<Boolean> cir) {
        if (craftMatrix instanceof TableGrid grid) cir.setReturnValue(grid.isUseableByPlayer(player));
    }

    @Override
    public ItemStack slotClick(int slot, int button, int mode, EntityPlayer player) {
        if (craftMatrix instanceof TableGrid grid) {
            if (!grid.isUseableByPlayer(player)) return null;
            if (slot == 0) onCraftMatrixChanged(grid);
        }
        return super.slotClick(slot, button, mode, player);
    }
}
