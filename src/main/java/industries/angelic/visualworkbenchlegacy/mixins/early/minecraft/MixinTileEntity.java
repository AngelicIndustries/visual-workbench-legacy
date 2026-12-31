package industries.angelic.visualworkbenchlegacy.mixins.early.minecraft;

import net.minecraft.tileentity.TileEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import industries.angelic.visualworkbenchlegacy.compat.Tables;
import industries.angelic.visualworkbenchlegacy.network.Displays;

@Mixin(TileEntity.class)
public abstract class MixinTileEntity {

    @Inject(method = { "markDirty", "validate" }, at = @At("RETURN"))
    private void visualworkbenchlegacy$notify(CallbackInfo ci) {
        TileEntity tile = (TileEntity) (Object) this;
        if (tile.getWorldObj() != null && !tile.getWorldObj().isRemote && Tables.kind(tile) != 0)
            Displays.changed(tile);
    }
}
