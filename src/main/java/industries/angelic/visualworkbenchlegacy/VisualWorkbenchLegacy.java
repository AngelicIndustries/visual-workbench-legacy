package industries.angelic.visualworkbenchlegacy;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInterModComms;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStoppedEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.visualworkbenchlegacy.compat.TableOptions;
import industries.angelic.visualworkbenchlegacy.compat.Tables;
import industries.angelic.visualworkbenchlegacy.compat.Workbenches;
import industries.angelic.visualworkbenchlegacy.inventory.SmithingTile;
import industries.angelic.visualworkbenchlegacy.inventory.TableTile;
import industries.angelic.visualworkbenchlegacy.inventory.UncraftingTile;
import industries.angelic.visualworkbenchlegacy.network.Displays;

@Mod(
    modid = VisualWorkbenchLegacy.MODID,
    name = "Visual Workbench Legacy",
    version = Tags.VERSION,
    acceptedMinecraftVersions = "[1.7.10]",
    dependencies = "required-after:unimixins;after:adventuraarcanacore;after:Forestry;after:TConstruct",
    guiFactory = "industries.angelic.visualworkbenchlegacy.client.GuiFactory",
    customProperties = { @Mod.CustomProperty(k = "license", v = "LGPLv3"),
        @Mod.CustomProperty(
            k = "issueTrackerUrl",
            v = "https://github.com/AngelicIndustries/visual-workbench-legacy/issues"),
        @Mod.CustomProperty(k = "iconFile", v = "assets/visualworkbenchlegacy/logo.png"),
        @Mod.CustomProperty(k = "backgroundFile", v = "assets/visualworkbenchlegacy/background.png") })
public class VisualWorkbenchLegacy {

    public static final String MODID = "visualworkbenchlegacy";
    public static final String MODGROUP = "industries.angelic";
    public static final Logger LOG = LogManager.getLogger(MODID);
    @SidedProxy(
        clientSide = "industries.angelic.visualworkbenchlegacy.client.ClientProxy",
        serverSide = "industries.angelic.visualworkbenchlegacy.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        GameRegistry.registerTileEntity(TableTile.class, MODID + ":crafting_table");
        GameRegistry.registerTileEntity(SmithingTile.class, MODID + ":smithing_table");
        GameRegistry.registerTileEntity(UncraftingTile.class, MODID + ":uncrafting_table");
        TableOptions.load(event.getSuggestedConfigurationFile());
        Displays.init();
        proxy.init(event);
    }

    // Register each page with its exact server menu. Other containers may use the same coordinates.
    @Mod.EventHandler
    public void workbenches(FMLInterModComms.IMCEvent event) {
        for (FMLInterModComms.IMCMessage message : event.getMessages()) {
            if (!"woodenWorkbench".equals(message.key) || !message.isNBTMessage()) continue;
            net.minecraft.nbt.NBTTagCompound tag = message.getNBTValue();
            if (!tag.getString("block")
                .isEmpty()
                && !tag.getString("menu")
                    .isEmpty())
                Workbenches.register(message.getSender(), tag.getString("block"), tag.getString("menu"));
        }
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        Tables.init();
        TableOptions.init();
    }

    @Mod.EventHandler
    public void stopped(FMLServerStoppedEvent event) {
        Displays.reset();
    }
}
