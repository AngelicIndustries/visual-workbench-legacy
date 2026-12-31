package industries.angelic.visualworkbenchlegacy.mixins.late;

import net.minecraft.tileentity.TileEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import industries.angelic.visualworkbenchlegacy.compat.BookTable;
import industries.angelic.visualworkbenchlegacy.network.Displays;

@Pseudo
@Mixin(targets = "jds.bibliocraft.tileentities.TileEntityFancyWorkbench", remap = false)
public abstract class MixinFancyWorkbench implements BookTable {

    // BiblioCraft sends a block update without calling TileEntity.markDirty.
    @Inject(method = { "setLocked", "setInventorySlotContents", "func_70299_a" }, at = @At("RETURN"), require = 2)
    private void visualworkbenchlegacy$changed(CallbackInfo ci) {
        Displays.changed((TileEntity) (Object) this);
    }
}
