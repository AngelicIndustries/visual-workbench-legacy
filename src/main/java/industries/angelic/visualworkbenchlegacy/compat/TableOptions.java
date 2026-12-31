package industries.angelic.visualworkbenchlegacy.compat;

import java.io.File;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraftforge.common.config.Configuration;

public final class TableOptions {

    public enum Mode {

        OFF(false, false),
        DISPLAY_ONLY(true, false),
        STORAGE_ONLY(false, true),
        PERSISTENT(true, true);

        public final boolean display, storage;

        Mode(boolean display, boolean storage) {
            this.display = display;
            this.storage = storage;
        }
    }

    private static final String AAC = "AAC Worktable", FORESTRY = "Forestry Worktable",
        STATION = "Tinkers Crafting Station", SLAB = "Tinkers Crafting Slab", ARCANE = "Thaumcraft Arcane Workbench",
        GOLEM = "Automagy Golems Workbench", CUTTING = "Witching Gadgets Cutting Table",
        PROJECT = "ProjectRed Project Bench", REMOTE = "RemoteIO Intelligent Workbench";
    private static final Map<Block, Mode> MODES = new IdentityHashMap<>();
    private static final Map<String, Boolean> NATIVE = new HashMap<>();
    private static final String[] CHOICES = { "OFF", "DISPLAY_ONLY", "STORAGE_ONLY", "PERSISTENT" };
    public static Configuration config;
    public static boolean restoreRemoteGrid = true;
    public static boolean hopperInsertion = true;
    public static boolean comparatorOutput = true;

    private TableOptions() {}

    public static void load(File file) {
        config = new Configuration(file);
        config.load();
        config.setCategoryComment(
            "tables",
            "Server modes. PERSISTENT enables both storage and display. Restart to apply.");
        config.setCategoryComment("native", "Display blocks that manage their own storage. Restart to apply.");
    }

    public static void init() {
        restoreRemoteGrid = config
            .get(
                "compatibility",
                "restoreRemoteGrid",
                true,
                "Allow RemoteIO to load saved inputs before a menu opens. Keep enabled even if the display is hidden.")
            .setRequiresMcRestart(true)
            .getBoolean();
        hopperInsertion = config
            .get(
                "automation",
                "hopperInsertion",
                true,
                "Allow sided insertion into shared 3x3 crafting tables and HarvestCraft grids.")
            .setRequiresMcRestart(true)
            .getBoolean();
        comparatorOutput = config
            .get("automation", "comparatorOutput", true, "Report occupied slots on shared wooden tables.")
            .setRequiresMcRestart(true)
            .getBoolean();
        register(Blocks.crafting_table, Mode.PERSISTENT);
        for (Object entry : Block.blockRegistry) {
            Block block = (Block) entry;
            Station station = Station.find(block);
            if (station != null && station != Station.WORKBENCH) register(
                block,
                station == Station.BOARD || station == Station.POT ? Mode.DISPLAY_ONLY : Mode.PERSISTENT);
            String id = Block.blockRegistry.getNameForObject(block);
            if (id != null && (id.endsWith(":BiblioWoodFancyWorkbench")
                || id.equals("BiblioWoodsForestry:BiblioWoodFancyWorkbench2")
                || id.equals("BiblioCraft:BiblioWorkbench"))) nativeDisplay(id);
        }
        for (String name : new String[] { AAC, FORESTRY, STATION, SLAB, ARCANE, GOLEM, CUTTING, PROJECT, REMOTE })
            nativeDisplay(name);
        if (config.hasChanged()) config.save();
    }

    static void register(Block block, Mode fallback) {
        String key = Block.blockRegistry.getNameForObject(block);
        String value = config.get(
            "tables",
            key,
            fallback.name(),
            "OFF disables both features. DISPLAY_ONLY uses the original menu. STORAGE_ONLY hides items. PERSISTENT enables both.",
            CHOICES)
            .setRequiresMcRestart(true)
            .getString();
        try {
            MODES.put(block, Mode.valueOf(value));
        } catch (IllegalArgumentException e) {
            MODES.put(block, fallback);
        }
    }

    private static void nativeDisplay(String key) {
        NATIVE.put(
            key,
            config.get("native", key, true, "Show this table's existing inventory or recipe.")
                .setRequiresMcRestart(true)
                .getBoolean());
    }

    public static Mode mode(Block block) {
        return MODES.getOrDefault(block, Mode.OFF);
    }

    public static boolean displays(Block block, int kind) {
        String key = switch (kind) {
            case Tables.AAC -> AAC;
            case Tables.FORESTRY -> FORESTRY;
            case Tables.TINKERS -> block.getClass()
                .getName()
                .equals("tconstruct.tools.blocks.CraftingSlab") ? SLAB : STATION;
            case Tables.BOOK -> Block.blockRegistry.getNameForObject(block);
            case Tables.ARCANE -> ARCANE;
            case Tables.GOLEM -> GOLEM;
            case Tables.CUTTING -> CUTTING;
            case Tables.PROJECT -> PROJECT;
            case Tables.REMOTE -> REMOTE;
            default -> null;
        };
        return key == null ? mode(block).display : NATIVE.getOrDefault(key, true);
    }
}
