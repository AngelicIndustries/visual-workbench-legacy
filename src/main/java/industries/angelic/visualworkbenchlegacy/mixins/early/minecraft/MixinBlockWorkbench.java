package industries.angelic.visualworkbenchlegacy.mixins.early.minecraft;

import net.minecraft.block.Block;
import net.minecraft.block.BlockWorkbench;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import industries.angelic.visualworkbenchlegacy.compat.TableOptions;
import industries.angelic.visualworkbenchlegacy.compat.Workbenches;
import industries.angelic.visualworkbenchlegacy.inventory.TableGrid;
import industries.angelic.visualworkbenchlegacy.inventory.TableTile;

@Mixin(BlockWorkbench.class)
public abstract class MixinBlockWorkbench extends Block {

    protected MixinBlockWorkbench(Material material) {
        super(material);
    }

    @Override
    public boolean hasTileEntity(int meta) {
        return TableOptions.mode(this).storage || super.hasTileEntity(meta);
    }

    @Override
    public TileEntity createTileEntity(World world, int meta) {
        return TableOptions.mode(this).storage ? new TableTile() : super.createTileEntity(world, meta);
    }

    @Redirect(
        method = "onBlockActivated",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/EntityPlayer;displayGUIWorkbench(III)V"))
    private void visualworkbenchlegacy$open(EntityPlayer player, int x, int y, int z) {
        if (Workbenches.supports(this))
            TableGrid.open(player, player.worldObj, x, y, z, () -> player.displayGUIWorkbench(x, y, z));
        else player.displayGUIWorkbench(x, y, z);
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block oldBlock, int meta) {
        if (!world.isRemote && Workbenches.supports(this)) {
            TableGrid.recover(world, x, y, z);
            if (TableOptions.mode(this).storage) world.func_147453_f(x, y, z, this);
        }
        super.breakBlock(world, x, y, z, oldBlock, meta);
    }

    @Override
    public boolean hasComparatorInputOverride() {
        return (TableOptions.comparatorOutput && TableOptions.mode(this).storage) || super.hasComparatorInputOverride();
    }

    @Override
    public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
        if (TableOptions.comparatorOutput && TableOptions.mode(this).storage
            && world.getTileEntity(x, y, z) instanceof TableTile table) return table.occupied();
        return super.getComparatorInputOverride(world, x, y, z, side);
    }
}
