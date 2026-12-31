package industries.angelic.visualworkbenchlegacy.mixins.late;

import net.minecraft.tileentity.TileEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import industries.angelic.visualworkbenchlegacy.network.Displays;

@Pseudo
@Mixin(targets = "mrtjp.projectred.expansion.TileProjectBench", remap = false)
public abstract class MixinProjectBench {

    // The host recalculates its output on the next tile tick, including after loading a chunk.
    @Inject(method = "updateRecipe", at = @At("RETURN"), require = 0)
    private void visualworkbenchlegacy$refresh(CallbackInfo ci) {
        Displays.changed((TileEntity) (Object) this);
    }
}
