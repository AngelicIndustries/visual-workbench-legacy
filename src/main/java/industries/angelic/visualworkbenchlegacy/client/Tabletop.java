package industries.angelic.visualworkbenchlegacy.client;

import net.minecraft.block.Block;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.World;

import industries.angelic.visualworkbenchlegacy.compat.Station;
import industries.angelic.visualworkbenchlegacy.compat.Tables;

final class Tabletop {

    final World world;
    final int x, y, z;
    final ChunkPosition pos;
    final Block block;
    final TileEntity tile;
    final int kind;
    final Station station;
    final EntityItem[] items = new EntityItem[10];
    final Turn turn = new Turn();

    Tabletop(World world, ChunkPosition pos) {
        this.world = world;
        this.pos = pos;
        x = pos.chunkPosX;
        y = pos.chunkPosY;
        z = pos.chunkPosZ;
        block = world.getBlock(x, y, z);
        tile = world.getTileEntity(x, y, z);
        station = Station.find(block);
        kind = station == null ? Tables.kind(tile) : station.kind;
    }

    boolean valid(World current) {
        if (world != current || !world.blockExists(x, y, z) || world.getBlock(x, y, z) != block) return false;
        if (tile == null) return station != null;
        return !tile.isInvalid() && world.getTileEntity(x, y, z) == tile
            && (station != null || Tables.kind(tile) == kind);
    }

    double height() {
        if (station != null) return station.height;
        if (kind == Tables.GOLEM) return .5;
        if (kind == Tables.TINKERS && block.getClass()
            .getName()
            .equals("tconstruct.tools.blocks.CraftingSlab") && (tile.getBlockMetadata() & 8) == 0) return .5;
        return 1;
    }

    double distanceSq(double px, double py, double pz) {
        double dx = x + .5 - px, dy = y + .5 - py, dz = z + .5 - pz;
        return dx * dx + dy * dy + dz * dz;
    }

    void setItems(ItemStack[] stacks) {
        for (int i = 0; i < 10; i++) {
            if (stacks[i] == null) items[i] = null;
            else {
                if (items[i] == null) {
                    items[i] = new EntityItem(world, x + .5, y + height(), z + .5, stacks[i]);
                    items[i].hoverStart = 0;
                } else items[i].setEntityItemStack(stacks[i]);
            }
        }
    }
}
