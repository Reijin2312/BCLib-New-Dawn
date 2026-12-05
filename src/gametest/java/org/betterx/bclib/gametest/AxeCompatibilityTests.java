package org.betterx.bclib.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestTicker;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Consumer;

@Mod("bclib_axetest")
public final class AxeCompatibilityTests {
    private static final BlockPos LOG_POS = new BlockPos(1, 1, 1);
    private static final Direction.Axis AXIS = Direction.Axis.X;

    public AxeCompatibilityTests(IEventBus modBus) {
        DeferredRegister<Consumer<GameTestHelper>> tests = DeferredRegister.create(
                Registries.TEST_FUNCTION, "bclib_axetest"
        );
        tests.register("strip_logs_with_an_axe", () -> AxeCompatibilityTests::stripLogs);
        tests.register(modBus);
        // NeoForge does not tick GameTests in a production launch. This test mod
        // enables the ticker so the published JAR can be exercised unchanged.
        if (FMLEnvironment.isProduction() && Boolean.getBoolean("bclib.axetest.tickInProduction")) {
            NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post event) -> GameTestTicker.SINGLETON.tick());
        }
    }

    private static void stripLogs(GameTestHelper helper) {
        assertStrips(helper, "minecraft", "oak_log", "stripped_oak_log");
        assertStrips(helper, "betterend", "dragon_tree_log", "dragon_tree_stripped_log");
        assertStrips(helper, "biomesoplenty", "redwood_log", "stripped_redwood_log");
        assertStrips(helper, "biomesoplenty", "redwood_wood", "stripped_redwood_wood");
        helper.succeed();
    }

    private static void assertStrips(GameTestHelper helper, String namespace, String input, String output) {
        var original = block(namespace, input).defaultBlockState().setValue(BlockStateProperties.AXIS, AXIS);
        var expected = block(namespace, output).defaultBlockState().setValue(BlockStateProperties.AXIS, AXIS);
        helper.setBlock(LOG_POS, original);

        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var axe = new ItemStack(Items.IRON_AXE);
        player.setItemInHand(InteractionHand.MAIN_HAND, axe);
        BlockPos target = helper.absolutePos(LOG_POS);
        var hit = new BlockHitResult(Vec3.atCenterOf(target), Direction.UP, target, false);
        var result = axe.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));

        helper.assertTrue(result.consumesAction(), Component.literal("The axe did not strip " + namespace + ":" + input));
        helper.assertBlockState(LOG_POS, expected);
    }

    private static Block block(String namespace, String path) {
        return BuiltInRegistries.BLOCK.getOptional(Identifier.fromNamespaceAndPath(namespace, path))
                                .orElseThrow(() -> new IllegalStateException("Missing test block " + namespace + ":" + path));
    }
}
