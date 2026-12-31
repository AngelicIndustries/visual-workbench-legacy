package industries.angelic.visualworkbenchlegacy.mixins.late;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ContainerWorkbench;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import industries.angelic.visualworkbenchlegacy.inventory.TableGrid;

@Pseudo
@Mixin(
    targets = { "fox.spiteful.avaritia.gui.ContainerCustomWorkbench",
        "com.gildedgames.the_aether.inventory.ContainerSkyrootWorkbench",
        "industries.angelic.adventuraarcanacore.wood.bench.WoodBenches$BenchContainer" },
    remap = false)
public abstract class MixinSkyrootContainer {

    @Inject(method = { "canInteractWith", "func_75145_c" }, at = @At("HEAD"), cancellable = true, require = 1)
    private void visualworkbenchlegacy$validate(EntityPlayer player, CallbackInfoReturnable<Boolean> cir) {
        if (((ContainerWorkbench) (Object) this).craftMatrix instanceof TableGrid grid
            && !grid.isUseableByPlayer(player)) cir.setReturnValue(false);
    }
}
