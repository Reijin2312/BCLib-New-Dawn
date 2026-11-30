package org.betterx.bclib.mixin.common;

import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ChunkGenerator.class)
public class ChunkGeneratorMixin {
    @Unique
    private static final ThreadLocal<Integer> bclib_featureIteratorSeed = ThreadLocal.withInitial(() -> 0);


    @ModifyArg(remap = false,
            method = "applyBiomeDecoration",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/levelgen/WorldgenRandom;setFeatureSeed(JII)V"
            )
    )
    private long bclib_updateFeatureSeed(long seed) {
        final int featureIndex = bclib_featureIteratorSeed.get();
        bclib_featureIteratorSeed.set(featureIndex + 1);
        return Long.rotateRight(seed, featureIndex);
    }

    @Inject(remap = false, method = "applyBiomeDecoration", at = @At("HEAD"))
    private void bclib_obBiomeGenerate(
            WorldGenLevel worldGenLevel,
            ChunkAccess chunkAccess,
            StructureManager structureFeatureManager,
            CallbackInfo ci
    ) {
        bclib_featureIteratorSeed.set(0);
    }

    @Inject(method = "applyBiomeDecoration", at = @At("RETURN"))
    private void bclib_clearFeatureSeed(
            WorldGenLevel worldGenLevel,
            ChunkAccess chunkAccess,
            StructureManager structureFeatureManager,
            CallbackInfo ci
    ) {
        bclib_featureIteratorSeed.remove();
    }
}
