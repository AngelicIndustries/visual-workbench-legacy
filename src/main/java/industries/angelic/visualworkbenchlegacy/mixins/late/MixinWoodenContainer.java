package industries.angelic.visualworkbenchlegacy.mixins.late;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import industries.angelic.visualworkbenchlegacy.inventory.TableGrid;

@Pseudo
@Mixin(
    targets = { "ganymedes01.etfuturum.inventory.ContainerSmithingTable", "com.pam.harvestcraft.ContainerPamPot",
        "com.pam.harvestcraft.ContainerPamCuttingBoard", "mods.natura.gui.WorkbenchContainer",
        "DelirusCrux.Netherlicious.Common.BlockItemUtility.ContainerNetherWorkbench" },
    remap = false)
public abstract class MixinWoodenContainer extends Container {

    @Unique
    private TableGrid visualworkbenchlegacy$grid;

    @Redirect(
        method = "<init>",
        at = @At(value = "NEW", target = "net/minecraft/inventory/InventoryCrafting"),
        require = 1)
    private InventoryCrafting visualworkbenchlegacy$create(Container owner, int width, int height) {
        InventoryCrafting inventory = TableGrid.create(owner, width, height);
        if (inventory instanceof TableGrid grid) visualworkbenchlegacy$grid = grid;
        return inventory;
    }

    // Et Futurum only computes the result when an input changes.
    @Inject(method = "<init>", at = @At("RETURN"))
    private void visualworkbenchlegacy$restore(CallbackInfo ci) {
        TableGrid grid = visualworkbenchlegacy$grid;
        if (grid != null && grid.resultSlot() == 2) onCraftMatrixChanged(grid);
    }

    // Natura and Netherlicious drop getStackInSlot(i) directly, even for a shared inventory.
    @Inject(method = { "onContainerClosed", "func_75134_a" }, at = @At("HEAD"), cancellable = true, require = 1)
    private void visualworkbenchlegacy$close(EntityPlayer player, CallbackInfo ci) {
        TableGrid grid = visualworkbenchlegacy$grid;
        if (grid != null) {
            grid.close();
            super.onContainerClosed(player);
            ci.cancel();
        }
    }

    @Inject(method = { "canInteractWith", "func_75145_c" }, at = @At("HEAD"), cancellable = true, require = 1)
    private void visualworkbenchlegacy$validate(EntityPlayer player, CallbackInfoReturnable<Boolean> cir) {
        TableGrid grid = visualworkbenchlegacy$grid;
        if (grid != null) cir.setReturnValue(grid.isUseableByPlayer(player));
    }

    @Override
    public ItemStack slotClick(int slot, int button, int mode, EntityPlayer player) {
        TableGrid grid = visualworkbenchlegacy$grid;
        if (grid != null) {
            if (!grid.isUseableByPlayer(player)) return null;
            if (slot == grid.resultSlot()) onCraftMatrixChanged(grid);
        }
        return super.slotClick(slot, button, mode, player);
    }
}
