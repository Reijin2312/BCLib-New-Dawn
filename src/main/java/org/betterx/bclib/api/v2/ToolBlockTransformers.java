package org.betterx.bclib.api.v2;

import org.betterx.bclib.interfaces.tools.AxeCanStrip;

import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.component.BlockTransformers;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.CopyPropertiesProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.RuleBasedStateProvider;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Runtime extensions for vanilla tool transformers.
 *
 * <p>The holder stored on an axe or shovel must remain registry-backed. Replacing it with a direct
 * holder breaks mods such as GlitchCore/Biomes O' Plenty which identify the transformer by its
 * registry key. The common mixin calls {@link #appendTo(Holder, List)} without changing the item
 * component, so independently registered transformations remain composable.</p>
 */
public final class ToolBlockTransformers {
    private static volatile List<BlockTransformer.BlockTransformData> cachedAxeTransforms;
    private static volatile List<BlockTransformer.BlockTransformData> cachedShovelTransforms;

    private ToolBlockTransformers() {
    }

    public static List<BlockTransformer.BlockTransformData> appendTo(
            Holder<BlockTransformer> transformer,
            List<BlockTransformer.BlockTransformData> original
    ) {
        if (transformer == null) return original;

        final List<BlockTransformer.BlockTransformData> extra;
        if (transformer.is(BlockTransformers.AXE)) {
            extra = axeTransforms();
        } else if (transformer.is(BlockTransformers.SHOVEL)) {
            extra = shovelTransforms();
        } else {
            return original;
        }

        if (extra.isEmpty()) return original;

        final List<BlockTransformer.BlockTransformData> merged = new ArrayList<>(original.size() + extra.size());
        merged.addAll(original);
        merged.addAll(extra);
        return merged;
    }

    private static synchronized List<BlockTransformer.BlockTransformData> axeTransforms() {
        if (cachedAxeTransforms != null) return cachedAxeTransforms;

        final List<BlockTransformer.BlockTransformData> result = new ArrayList<>();
        for (Block block : BuiltInRegistries.BLOCK) {
            if (!(block instanceof AxeCanStrip stripable)) continue;

            final BlockState stripped = stripable.strippedState(block.defaultBlockState());
            if (stripped == null) continue;

            result.add(BlockTransformer.BlockTransformData
                    .builder(RuleBasedStateProvider.ifTrueThenProvide(
                            BlockPredicate.matchesBlocks(block),
                            new CopyPropertiesProvider(stripped.getBlock())
                    ))
                    .sound(SoundEvents.AXE_STRIP)
                    .build());
        }
        cachedAxeTransforms = List.copyOf(result);
        return cachedAxeTransforms;
    }

    private static synchronized List<BlockTransformer.BlockTransformData> shovelTransforms() {
        if (cachedShovelTransforms != null) return cachedShovelTransforms;

        final List<BlockTransformer.BlockTransformData> result = new ArrayList<>();
        for (Map.Entry<Block, BlockState> entry : ShovelAPI.flattenables().entrySet()) {
            result.add(BlockTransformer.BlockTransformData
                    .builder(
                            RuleBasedStateProvider.ifTrueThenProvide(
                                    BlockPredicate.allOf(
                                            BlockPredicate.matchesBlocks(entry.getKey()),
                                            BlockPredicate.matchesTag(Direction.UP, BlockTags.AIR)
                                    ),
                                    BlockStateProvider.of(entry.getValue())
                            )
                    )
                    .sound(SoundEvents.SHOVEL_FLATTEN)
                    .disallowedFaces(List.of(Direction.DOWN))
                    .build());
        }
        cachedShovelTransforms = List.copyOf(result);
        return cachedShovelTransforms;
    }
}
