package industries.angelic.visualworkbenchlegacy.client;

import net.minecraftforge.common.config.Configuration;

import cpw.mods.fml.client.event.ConfigChangedEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import industries.angelic.visualworkbenchlegacy.VisualWorkbenchLegacy;
import industries.angelic.visualworkbenchlegacy.compat.TableOptions;

public final class Config {

    enum Rotation {
        CLOSEST_PLAYER,
        CRAFTING_PLAYER,
        NEVER
    }

    static Configuration configuration;
    static boolean flat;
    static boolean result;
    static Rotation rotation;

    Config() {
        configuration = TableOptions.config;
        sync();
    }

    @SubscribeEvent
    public void changed(ConfigChangedEvent.OnConfigChangedEvent event) {
        if (VisualWorkbenchLegacy.MODID.equals(event.modID)) sync();
    }

    private void sync() {
        flat = configuration.getBoolean("flatRendering", "display", false, "Lay ingredients flat on the table.");
        result = configuration.getBoolean("renderResult", "display", true, "Show the recipe result above the grid.");
        String choice = configuration.getString(
            "rotateIngredients",
            "display",
            "CLOSEST_PLAYER",
            "Who the grid turns to face.",
            new String[] { "CLOSEST_PLAYER", "CRAFTING_PLAYER", "NEVER" });
        try {
            rotation = Rotation.valueOf(choice);
        } catch (IllegalArgumentException e) {
            rotation = Rotation.CLOSEST_PLAYER;
        }
        if (configuration.hasChanged()) configuration.save();
    }
}
