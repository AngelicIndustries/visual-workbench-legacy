package industries.angelic.visualworkbenchlegacy.mixins.late;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import industries.angelic.visualworkbenchlegacy.inventory.TableGrid;

@Pseudo
@Mixin(
    targets = { "fox.spiteful.avaritia.blocks.BlockDoubleCraft", "fox.spiteful.avaritia.blocks.BlockTripleCraft",
        "ganymedes01.etfuturum.blocks.BlockSmithingTable", "com.pam.harvestcraft.BlockPamPot",
        "com.pam.harvestcraft.BlockPamCuttingBoard", "twilightforest.block.BlockTFUncraftingTable",
        "industries.angelic.adventuraarcanacore.wood.bench.BenchBlock",
        "mods.natura.blocks.overrides.AlternateWorkbench",
        "DelirusCrux.Netherlicious.Common.Blocks.NetherCraftingTable",
        "com.gildedgames.the_aether.blocks.container.BlockSkyrootWorkbench" },
    remap = false)
public abstract class MixinWoodenWorkbench {

    // Natura and Netherlicious discard the position before constructing their menus.
    @WrapOperation(
        method = { "onBlockActivated", "func_149727_a" },
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/player/EntityPlayer;openGui(Ljava/lang/Object;ILnet/minecraft/world/World;III)V"),
        require = 1)
    private void visualworkbenchlegacy$open(EntityPlayer player, Object mod, int id, World world, int x, int y, int z,
        Operation<Void> original) {
        TableGrid.open(player, world, x, y, z, () -> original.call(player, mod, id, world, x, y, z));
    }
}
