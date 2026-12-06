package org.betterx.bclib.config;

import de.ambertation.wunderlib.configs.ConfigFile;
import org.betterx.bclib.BCLib;

public class MainConfig extends ConfigFile {
    public final static Group PATCH_GROUP = new Group(BCLib.C.namespace, Configs.MAIN_PATCH_CATEGORY, 0);

    public final BooleanValue applyPatches = new BooleanValue(
            PATCH_GROUP.title(),
            "apply_patches",
            true
    ).setGroup(PATCH_GROUP);


    private static final Group WOODEN_CONTENT = new Group(BCLib.C.namespace, "wooden_content", 1);

    public final BooleanValue woodenFurniture = new BooleanValue(
            WOODEN_CONTENT.title(), "wooden_furniture", true
    ).setGroup(WOODEN_CONTENT);
    public final BooleanValue woodenUtilityBlocks = new BooleanValue(
            WOODEN_CONTENT.title(), "wooden_utility_blocks", true
    ).setGroup(WOODEN_CONTENT);

    public final BooleanValue vanillaWoodenUtilityBlocks = new BooleanValue(
            WOODEN_CONTENT.title(), "vanilla_wooden_utility_blocks", true
    ).setGroup(WOODEN_CONTENT);

    public boolean woodenFurniture() {
        return woodenFurniture.get();
    }

    public boolean woodenUtilityBlocks() {
        return woodenUtilityBlocks.get();
    }

    public boolean vanillaWoodenUtilityBlocks() {
        return vanillaWoodenUtilityBlocks.get();
    }

    public MainConfig() {
        super(BCLib.C, "main");
    }

    public boolean applyPatches() {
        return applyPatches.get();
    }
}
