package industries.angelic.visualworkbenchlegacy.client;

import java.util.HashMap;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiCrafting;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.WorldEvent;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import industries.angelic.visualworkbenchlegacy.CommonProxy;
import industries.angelic.visualworkbenchlegacy.compat.TableOptions;
import industries.angelic.visualworkbenchlegacy.network.DisplayMessage;

public final class ClientProxy extends CommonProxy {

    private final Queue<DisplayMessage> pending = new ConcurrentLinkedQueue<>();
    private final Map<ChunkPosition, Tabletop> shown = new HashMap<>();
    private TableRenderer renderer;
    private ChunkPosition clicked;

    @Override
    public void init(FMLPreInitializationEvent event) {
        FMLCommonHandler.instance()
            .bus()
            .register(new Config());
        FMLCommonHandler.instance()
            .bus()
            .register(this);
        MinecraftForge.EVENT_BUS.register(this);
    }

    @Override
    public void accept(DisplayMessage message) {
        pending.add(message);
    }

    @SubscribeEvent
    public void unload(WorldEvent.Unload event) {
        if (event.world.isRemote) {
            shown.clear();
            pending.clear();
            clicked = null;
        }
    }

    @SubscribeEvent
    public void interact(PlayerInteractEvent event) {
        if (event.world.isRemote && event.action == PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK)
            clicked = new ChunkPosition(event.x, event.y, event.z);
    }

    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        World world = mc.theWorld;
        if (world == null) return;
        DisplayMessage msg;
        while ((msg = pending.poll()) != null) {
            if (world.provider.dimensionId != msg.dimension || !world.blockExists(msg.x, msg.y, msg.z)) continue;
            ChunkPosition pos = new ChunkPosition(msg.x, msg.y, msg.z);
            Tabletop display = shown.get(pos);
            if (msg.empty()) {
                if (display != null && display.kind == msg.kind) shown.remove(pos);
                continue;
            }
            if (display == null || !display.valid(world)) display = new Tabletop(world, pos);
            if (msg.kind == 0 || display.kind != msg.kind || !TableOptions.displays(display.block, display.kind))
                continue;
            display.setItems(msg.stacks);
            shown.put(pos, display);
        }
        shown.values()
            .removeIf(display -> {
                if (!display.valid(world)) return true;
                display.turn.tick();
                if (Config.rotation == Config.Rotation.NEVER) display.turn.face(0, 1);
                else {
                    EntityPlayer player = null;
                    if (Config.rotation == Config.Rotation.CLOSEST_PLAYER)
                        player = world.getClosestPlayer(display.x + .5, display.y + .5, display.z + .5, 3);
                    else if (display.pos.equals(clicked) && crafting(mc)
                        && display.distanceSq(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ) <= 9)
                        player = mc.thePlayer;
                    if (player != null) display.turn.face(player.posX - display.x - .5, player.posZ - display.z - .5);
                }
                return false;
            });
    }

    private boolean crafting(Minecraft mc) {
        if (mc.currentScreen == null) return false;
        String name = mc.currentScreen.getClass()
            .getSimpleName();
        return mc.currentScreen instanceof GuiCrafting || name.equals("GuiWorktable")
            || name.equals("GuiSmithingTable")
            || name.equals("GuiProjectBench")
            || name.equals("GuiIntelligentWorkbench")
            || name.equals("CraftingStationGui")
            || name.equals("WorkbenchGui")
            || name.equals("GuiNetherCrafting")
            || name.equals("GuiSkyrootCrafting")
            || name.equals("GuiTFGoblinCrafting")
            || name.equals("GuiPamCuttingBoard")
            || name.equals("GuiPamPot")
            || name.equals("GuiArcaneWorkbench")
            || name.equals("GUIGolemWorkbench")
            || name.equals("GuiCuttingTable")
            || name.equals("GuiFancyWorkbench");
    }

    @SubscribeEvent
    public void render(RenderWorldLastEvent event) {
        if (shown.isEmpty()) return;
        if (renderer == null) renderer = new TableRenderer();
        renderer.draw(shown.values(), event.partialTicks);
    }
}
