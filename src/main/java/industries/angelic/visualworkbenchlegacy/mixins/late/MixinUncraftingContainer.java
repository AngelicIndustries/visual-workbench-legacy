package industries.angelic.visualworkbenchlegacy.mixins.late;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import industries.angelic.visualworkbenchlegacy.inventory.UncraftingTile;

@Pseudo
@Mixin(targets = "twilightforest.inventory.ContainerTFUncrafting", remap = false)
public abstract class MixinUncraftingContainer extends Container {

    @Unique
    private UncraftingTile visualworkbenchlegacy$table;
    @Unique
    private long visualworkbenchlegacy$seen = -1;
    @Unique
    private boolean visualworkbenchlegacy$refreshing;

    @Inject(method = "<init>", at = @At("RETURN"), require = 1)
    private void visualworkbenchlegacy$bind(InventoryPlayer inventory, World world, int x, int y, int z,
        CallbackInfo ci) {
        if (!world.isRemote && inventory.player != null
            && world.blockExists(x, y, z)
            && industries.angelic.visualworkbenchlegacy.compat.TableOptions.mode(world.getBlock(x, y, z)).storage
            && world.getTileEntity(x, y, z) instanceof UncraftingTile table) {
            table.bind(this);
            visualworkbenchlegacy$table = table;
            visualworkbenchlegacy$refresh();
        }
    }

    // Rebuild virtual parts and XP costs from the shared inputs when another
    // viewer has edited the recipe, before syncing slots or accepting a click.
    @Unique
    private void visualworkbenchlegacy$refresh() {
        UncraftingTile table = visualworkbenchlegacy$table;
        if (table == null || table.revision() == visualworkbenchlegacy$seen || visualworkbenchlegacy$refreshing) return;
        visualworkbenchlegacy$refreshing = true;
        try {
            onCraftMatrixChanged(getSlot(0).inventory);
            visualworkbenchlegacy$seen = table.revision();
        } finally {
            visualworkbenchlegacy$refreshing = false;
        }
    }

    @Override
    public void detectAndSendChanges() {
        visualworkbenchlegacy$refresh();
        super.detectAndSendChanges();
    }

    @Inject(method = { "onCraftMatrixChanged", "func_75130_a" }, at = @At("RETURN"), require = 1)
    private void visualworkbenchlegacy$changed(IInventory inventory, CallbackInfo ci) {
        if (visualworkbenchlegacy$table == null || visualworkbenchlegacy$refreshing) return;
        if (inventory == getSlot(0).inventory || inventory == getSlot(11).inventory) {
            visualworkbenchlegacy$table.changed(this);
            visualworkbenchlegacy$seen = visualworkbenchlegacy$table.revision();
        }
    }

    @Inject(method = { "slotClick", "func_75144_a" }, at = @At("HEAD"), cancellable = true, require = 1)
    private void visualworkbenchlegacy$click(int slot, int button, int mode, EntityPlayer player,
        CallbackInfoReturnable<ItemStack> cir) {
        if (visualworkbenchlegacy$table == null) return;
        if (!visualworkbenchlegacy$table.usable(player)) cir.setReturnValue(null);
        else visualworkbenchlegacy$refresh();
    }

    // Merging into a stack can change its count in place. InventoryCrafting.markDirty
    // is a no-op, so that path never calls onCraftMatrixChanged on its own.
    @Inject(method = { "slotClick", "func_75144_a" }, at = @At("RETURN"), require = 1)
    private void visualworkbenchlegacy$merged(int slot, int button, int mode, EntityPlayer player,
        CallbackInfoReturnable<ItemStack> cir) {
        if (visualworkbenchlegacy$table == null || slot < 11 || slot > 19) return;
        ItemStack before = cir.getReturnValue();
        ItemStack after = getSlot(slot).getStack();
        if (before != null && after != null && before.stackSize != after.stackSize)
            onCraftMatrixChanged(getSlot(slot).inventory);
    }

    @Inject(method = { "canInteractWith", "func_75145_c" }, at = @At("HEAD"), cancellable = true, require = 1)
    private void visualworkbenchlegacy$validate(EntityPlayer player, CallbackInfoReturnable<Boolean> cir) {
        if (visualworkbenchlegacy$table != null) cir.setReturnValue(visualworkbenchlegacy$table.usable(player));
    }

    @Inject(method = { "onContainerClosed", "func_75134_a" }, at = @At("HEAD"), cancellable = true, require = 1)
    private void visualworkbenchlegacy$close(EntityPlayer player, CallbackInfo ci) {
        if (visualworkbenchlegacy$table == null) return;
        super.onContainerClosed(player);
        ci.cancel();
    }
}
