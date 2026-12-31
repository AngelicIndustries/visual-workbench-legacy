package industries.angelic.visualworkbenchlegacy.mixins.late;

import net.minecraft.inventory.Container;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import industries.angelic.visualworkbenchlegacy.compat.TableOptions;

@Pseudo
@Mixin(targets = "remoteio.common.inventory.InventoryTileCrafting", remap = false)
public abstract class MixinRemoteGrid {

    @Shadow(remap = false)
    private Container eventHandler;

    // RemoteIO 2.7.12 restores Items through the setter before attaching a menu.
    // Keep the slot write, skipping only the call to the absent listener.
    @Inject(
        method = { "setInventorySlotContents", "func_70299_a" },
        at = @At(
            value = "FIELD",
            target = "Lremoteio/common/inventory/InventoryTileCrafting;eventHandler:Lnet/minecraft/inventory/Container;"),
        cancellable = true,
        require = 0)
    private void visualworkbenchlegacy$load(CallbackInfo ci) {
        if (eventHandler == null && TableOptions.restoreRemoteGrid) ci.cancel();
    }
}
