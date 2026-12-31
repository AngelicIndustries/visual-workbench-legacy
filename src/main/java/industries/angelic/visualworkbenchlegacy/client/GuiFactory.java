package industries.angelic.visualworkbenchlegacy.client;

import java.util.List;
import java.util.Set;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.common.config.ConfigElement;

import cpw.mods.fml.client.IModGuiFactory;
import cpw.mods.fml.client.config.GuiConfig;
import cpw.mods.fml.client.config.IConfigElement;
import industries.angelic.visualworkbenchlegacy.VisualWorkbenchLegacy;

public class GuiFactory implements IModGuiFactory {

    @Override
    public void initialize(Minecraft minecraft) {}

    @Override
    public Class<? extends GuiScreen> mainConfigGuiClass() {
        return Screen.class;
    }

    @Override
    public Set<RuntimeOptionCategoryElement> runtimeGuiCategories() {
        return null;
    }

    @Override
    public RuntimeOptionGuiHandler getHandlerFor(RuntimeOptionCategoryElement element) {
        return null;
    }

    public static class Screen extends GuiConfig {

        public Screen(GuiScreen parent) {
            super(parent, categories(), VisualWorkbenchLegacy.MODID, false, false, "Visual Workbench Legacy");
        }

        private static List<IConfigElement> categories() {
            List<IConfigElement> elements = new ConfigElement(Config.configuration.getCategory("display"))
                .getChildElements();
            elements.add(new ConfigElement(Config.configuration.getCategory("tables")));
            elements.add(new ConfigElement(Config.configuration.getCategory("native")));
            elements.add(new ConfigElement(Config.configuration.getCategory("automation")));
            elements.add(new ConfigElement(Config.configuration.getCategory("compatibility")));
            return elements;
        }
    }
}
