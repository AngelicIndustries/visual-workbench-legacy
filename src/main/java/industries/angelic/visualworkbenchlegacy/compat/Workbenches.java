package industries.angelic.visualworkbenchlegacy.compat;

import java.util.IdentityHashMap;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.block.BlockWorkbench;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerWorkbench;

import cpw.mods.fml.common.registry.GameRegistry;

public final class Workbenches {

    private static final Map<Block, String> MENUS = new IdentityHashMap<>();

    private Workbenches() {}

    public static void init() {
        register(
            "aether_legacy",
            "skyroot_workbench",
            "com.gildedgames.the_aether.inventory.ContainerSkyrootWorkbench");
        register("Natura", "Natura.workbench", "mods.natura.gui.WorkbenchContainer");
        register(
            "netherlicious",
            "NetherCraftingTable",
            "DelirusCrux.Netherlicious.Common.BlockItemUtility.ContainerNetherWorkbench");
    }

    public static void register(String mod, String id, String menu) {
        Block block = GameRegistry.findBlock(mod, id);
        if (block instanceof BlockWorkbench) {
            MENUS.put(block, menu);
            TableOptions.register(block, TableOptions.Mode.PERSISTENT);
        }
    }

    public static boolean supports(Block block) {
        return block == Blocks.crafting_table || MENUS.containsKey(block);
    }

    public static boolean matches(Block block, Container owner) {
        return block == Blocks.crafting_table ? owner.getClass() == ContainerWorkbench.class
            : owner.getClass()
                .getName()
                .equals(MENUS.get(block));
    }
}
