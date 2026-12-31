package industries.angelic.visualworkbenchlegacy.mixins.late;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

import industries.angelic.visualworkbenchlegacy.compat.Station;
import industries.angelic.visualworkbenchlegacy.compat.TableOptions;
import industries.angelic.visualworkbenchlegacy.inventory.SmithingTile;
import industries.angelic.visualworkbenchlegacy.inventory.TableGrid;
import industries.angelic.visualworkbenchlegacy.inventory.TableTile;
import industries.angelic.visualworkbenchlegacy.inventory.UncraftingTile;

@Pseudo
@Mixin(
    targets = { "fox.spiteful.avaritia.blocks.BlockDoubleCraft", "fox.spiteful.avaritia.blocks.BlockTripleCraft",
        "ganymedes01.etfuturum.blocks.BlockSmithingTable", "twilightforest.block.BlockTFUncraftingTable",
        "com.pam.harvestcraft.BlockPamPot", "com.pam.harvestcraft.BlockPamCuttingBoard" },
    remap = false)
public abstract class MixinStation extends Block {

    protected MixinStation(Material material) {
        super(material);
    }

    @Override
    public boolean hasTileEntity(int meta) {
        return TableOptions.mode(this).storage;
    }

    @Override
    public TileEntity createTileEntity(World world, int meta) {
        if (!hasTileEntity(meta)) return null;
        Station station = Station.find(this);
        if (station == Station.UNCRAFTING) return new UncraftingTile();
        if (station == Station.SMITHING) return new SmithingTile();
        return new TableTile();
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block oldBlock, int meta) {
        TableGrid.recover(world, x, y, z);
        super.breakBlock(world, x, y, z, oldBlock, meta);
    }
}
