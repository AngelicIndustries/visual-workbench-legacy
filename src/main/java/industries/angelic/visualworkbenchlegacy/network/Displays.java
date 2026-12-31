package industries.angelic.visualworkbenchlegacy.network;

import java.util.ArrayList;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.ChunkWatchEvent;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;
import industries.angelic.visualworkbenchlegacy.compat.Tables;

public final class Displays {

    private static final Set<TileEntity> DIRTY = ConcurrentHashMap.newKeySet();
    private static final Map<TileEntity, ItemStack[]> LAST = new WeakHashMap<>();
    private static final Map<EntityPlayerMP, TileEntity> EDITING = new WeakHashMap<>();
    private static SimpleNetworkWrapper channel;

    public static void init() {
        channel = NetworkRegistry.INSTANCE.newSimpleChannel("vwl_display");
        channel.registerMessage(DisplayMessage.Handler.class, DisplayMessage.class, 0, Side.CLIENT);
        Displays events = new Displays();
        MinecraftForge.EVENT_BUS.register(events);
        FMLCommonHandler.instance()
            .bus()
            .register(events);
    }

    public static void reset() {
        DIRTY.clear();
        LAST.clear();
        EDITING.clear();
        OpenStations.reset();
    }

    public static void changed(TileEntity tile) {
        if (tile.getWorldObj() instanceof WorldServer) DIRTY.add(tile);
    }

    @SubscribeEvent
    public void watch(ChunkWatchEvent.Watch event) {
        WorldServer world = event.player.getServerForPlayer();
        OpenStations.watch(event.player, event.chunk.chunkXPos, event.chunk.chunkZPos);
        Chunk chunk = world.getChunkFromChunkCoords(event.chunk.chunkXPos, event.chunk.chunkZPos);
        for (TileEntity tile : new ArrayList<>(chunk.chunkTileEntityMap.values())) {
            if (!Tables.visible(tile) || tile.isInvalid()) continue;
            ItemStack[] current = Tables.read(tile, LAST.get(tile));
            LAST.putIfAbsent(tile, current);
            DisplayMessage message = new DisplayMessage(tile, current);
            if (!message.empty()) channel.sendTo(message, event.player);
        }
    }

    // Some host GUIs edit a ghost matrix without dirtying the host tile.
    @SubscribeEvent
    public void interact(PlayerInteractEvent event) {
        if (event.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK
            || !(event.entityPlayer instanceof EntityPlayerMP player)) return;
        TileEntity tile = event.world.getTileEntity(event.x, event.y, event.z);
        if (Tables.kind(tile) > Tables.VANILLA && Tables.visible(tile)) EDITING.put(player, tile);
    }

    @SubscribeEvent
    public void tick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        EDITING.entrySet()
            .removeIf(entry -> {
                EntityPlayerMP player = entry.getKey();
                TileEntity tile = entry.getValue();
                changed(tile);
                return player.isDead || player.worldObj != tile.getWorldObj()
                    || tile.isInvalid()
                    || player.openContainer == player.inventoryContainer
                    || tile.getDistanceFrom(player.posX, player.posY, player.posZ) > 100;
            });
        OpenStations.tick();
        if (DIRTY.isEmpty()) return;
        for (TileEntity tile : new ArrayList<>(DIRTY)) {
            DIRTY.remove(tile);
            if (tile.isInvalid() || !Tables.visible(tile)
                || !(tile.getWorldObj() instanceof WorldServer world)
                || !world.blockExists(tile.xCoord, tile.yCoord, tile.zCoord)
                || world.getTileEntity(tile.xCoord, tile.yCoord, tile.zCoord) != tile) continue;
            ItemStack[] current = Tables.read(tile, LAST.get(tile));
            ItemStack[] previous = LAST.put(tile, current);
            if (identical(previous, current)) continue;
            // RemoteIO edits its matrix without dirtying the containing tile.
            if (Tables.kind(tile) == Tables.REMOTE && previous != null)
                world.markTileEntityChunkModified(tile.xCoord, tile.yCoord, tile.zCoord, tile);
            DisplayMessage message = new DisplayMessage(tile, current);
            if (previous == null && message.empty()) continue;
            broadcast(world, message);
        }
    }

    static void send(DisplayMessage message, EntityPlayerMP player) {
        channel.sendTo(message, player);
    }

    static void broadcast(WorldServer world, DisplayMessage message) {
        for (Object obj : world.playerEntities) {
            if (obj instanceof EntityPlayerMP player && world.getPlayerManager()
                .isPlayerWatchingChunk(player, message.x >> 4, message.z >> 4)) send(message, player);
        }
    }

    static boolean identical(ItemStack[] a, ItemStack[] b) {
        if (a == null) return false;
        for (int i = 0; i < 10; i++) if (!ItemStack.areItemStacksEqual(a[i], b[i])) return false;
        return true;
    }
}
