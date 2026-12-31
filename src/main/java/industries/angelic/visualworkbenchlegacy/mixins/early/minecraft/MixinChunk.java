package industries.angelic.visualworkbenchlegacy.mixins.early.minecraft;

import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.chunk.Chunk;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import industries.angelic.visualworkbenchlegacy.compat.Station;
import industries.angelic.visualworkbenchlegacy.inventory.SmithingTile;
import industries.angelic.visualworkbenchlegacy.inventory.TableTile;
import industries.angelic.visualworkbenchlegacy.inventory.UncraftingTile;

@Mixin(Chunk.class)
public abstract class MixinChunk {

    // Forge would discard saved inputs if the block no longer creates tiles.
    // Accept only existing, nonempty matching inventories until first use or break.
    @WrapOperation(
        method = "func_150812_a",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;hasTileEntity(I)Z", remap = false))
    private boolean visualworkbenchlegacy$keepInputs(Block block, int meta, Operation<Boolean> original,
        @Local(argsOnly = true) TileEntity tile) {
        if (original.call(block, meta)) return true;
        if (tile instanceof UncraftingTile table) return table.hasInputs() && Station.find(block) == Station.UNCRAFTING;
        if (tile instanceof TableTile table && table.occupied() > 0) {
            Station station = Station.find(block);
            return station != null && station != Station.UNCRAFTING
                && (station == Station.SMITHING) == (table instanceof SmithingTile);
        }
        return false;
    }
}
