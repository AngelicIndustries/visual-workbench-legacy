package industries.angelic.visualworkbenchlegacy.network;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.world.WorldServer;

import industries.angelic.visualworkbenchlegacy.compat.Station;
import industries.angelic.visualworkbenchlegacy.compat.TableOptions;

public final class OpenStations {

    private static final List<OpenStations> OPEN = new ArrayList<>();
    private final Map<EntityPlayerMP, Container> viewers = new LinkedHashMap<>();
    private final WorldServer world;
    private final Block block;
    private final Station station;
    private final int x, y, z;
    private DisplayMessage last;

    private OpenStations(WorldServer world, int x, int y, int z, Block block, Station station) {
        this.world = world;
        this.x = x;
        this.y = y;
        this.z = z;
        this.block = block;
        this.station = station;
    }

    public static void opened(EntityPlayerMP player, WorldServer world, int x, int y, int z) {
        Block block = world.getBlock(x, y, z);
        Station station = Station.find(block);
        if (station == null || TableOptions.mode(block) != TableOptions.Mode.DISPLAY_ONLY
            || !station.accepts(block, player.openContainer)) return;
        for (OpenStations active : OPEN) {
            if (active.world == world && active.block == block && active.x == x && active.y == y && active.z == z) {
                active.viewers.put(player, player.openContainer);
                return;
            }
        }
        OpenStations active = new OpenStations(world, x, y, z, block, station);
        active.viewers.put(player, player.openContainer);
        OPEN.add(active);
    }

    static void reset() {
        OPEN.clear();
    }

    static void watch(EntityPlayerMP player, int chunkX, int chunkZ) {
        for (OpenStations active : OPEN) {
            if (active.world == player.worldObj && active.x >> 4 == chunkX
                && active.z >> 4 == chunkZ
                && active.last != null) Displays.send(active.last, player);
        }
    }

    static void tick() {
        OPEN.removeIf(OpenStations::update);
    }

    private boolean update() {
        if (!world.blockExists(x, y, z) || world.getBlock(x, y, z) != block) viewers.clear();
        viewers.entrySet()
            .removeIf(entry -> {
                EntityPlayerMP player = entry.getKey();
                return player.isDead || player.worldObj != world
                    || player.openContainer != entry.getValue()
                    || player.getDistanceSq(x + .5, y + .5, z + .5) > 64
                    || !world.playerEntities.contains(player);
            });
        // Different players have private grids. Show one complete recipe at a time, in opening order.
        DisplayMessage next = null;
        for (Container menu : viewers.values()) {
            ItemStack[] stacks = station.read(menu);
            DisplayMessage candidate = new DisplayMessage(world.provider.dimensionId, x, y, z, station.kind, stacks);
            if (!candidate.empty()) {
                next = candidate;
                break;
            }
        }
        if (next == null && last != null) {
            Displays.broadcast(
                world,
                new DisplayMessage(world.provider.dimensionId, x, y, z, station.kind, new ItemStack[10]));
        } else if (next != null && (last == null || !Displays.identical(last.stacks, next.stacks))) {
            Displays.broadcast(world, next);
        }
        last = next;
        return viewers.isEmpty();
    }
}
