package org.betterx.bclib.client.sound;

import org.betterx.bclib.BCLib;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.sounds.BlockSoundSet;

public class BlockSounds {
    public static final ResourceKey<BlockSoundSet> TERRAIN_SOUND = ResourceKey.create(
            Registries.BLOCK_SOUND_SET,
            Identifier.fromNamespaceAndPath(BCLib.MOD_ID, "terrain")
    );
}
