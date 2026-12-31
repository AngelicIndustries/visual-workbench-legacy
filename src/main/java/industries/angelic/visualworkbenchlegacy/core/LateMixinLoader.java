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
        boolean avaritia = mods.contains("Avaritia");
        boolean smithing = mods.contains("etfuturum");
        if (wood || avaritia
            || smithing
            || mods.contains("TwilightForest")
            || mods.contains("harvestcraft")
            || mods.contains("aether_legacy")
            || mods.contains("adventuraarcanacore")) mixins.add("MixinWoodenWorkbench");
        if (wood || smithing || mods.contains("harvestcraft")) mixins.add("MixinWoodenContainer");
        if (avaritia || mods.contains("aether_legacy") || mods.contains("adventuraarcanacore"))
            mixins.add("MixinSkyrootContainer");
        if (mods.contains("BiblioCraft")) mixins.add("MixinFancyWorkbench");
        if (mods.contains("TwilightForest")) {
            mixins.add("AccessorGoblinInput");
            mixins.add("MixinUncraftingContainer");
        }
        if (smithing || avaritia || mods.contains("harvestcraft") || mods.contains("TwilightForest"))
            mixins.add("MixinStation");
        if (mods.contains("ProjRed|Expansion")) mixins.add("MixinProjectBench");
        if (mods.contains("RIO")) mixins.add("MixinRemoteGrid");
        return mixins;
    }
}
