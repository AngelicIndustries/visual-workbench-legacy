package industries.angelic.visualworkbenchlegacy.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.gtnewhorizon.gtnhmixins.ILateMixinLoader;
import com.gtnewhorizon.gtnhmixins.LateMixin;

@LateMixin
public class LateMixinLoader implements ILateMixinLoader {

    @Override
    public String getMixinConfig() {
        return "mixins.visualworkbenchlegacy.late.json";
    }

    @Override
    public List<String> getMixins(Set<String> mods) {
        List<String> mixins = new ArrayList<>();
        boolean wood = mods.contains("Natura") || mods.contains("netherlicious");
        if (wood || mods.contains("TwilightForest")
            || mods.contains("harvestcraft")
            || mods.contains("aether_legacy")
            || mods.contains("adventuraarcanacore")) mixins.add("MixinWoodenWorkbench");
        if (wood || mods.contains("harvestcraft")) mixins.add("MixinWoodenContainer");
        if (mods.contains("aether_legacy") || mods.contains("adventuraarcanacore")) mixins.add("MixinSkyrootContainer");
        if (mods.contains("BiblioCraft")) mixins.add("MixinFancyWorkbench");
        if (mods.contains("TwilightForest")) {
            mixins.add("AccessorGoblinInput");
            mixins.add("MixinUncraftingContainer");
        }
        if (mods.contains("harvestcraft") || mods.contains("TwilightForest")) mixins.add("MixinStation");
        return mixins;
    }
}
