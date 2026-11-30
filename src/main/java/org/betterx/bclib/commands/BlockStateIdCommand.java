package org.betterx.bclib.commands;

import com.mojang.brigadier.Command;
import net.minecraft.commands.arguments.IntegerArgument;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class BlockStateIdCommand {
    public static LiteralArgumentBuilder<CommandSourceStack> register(LiteralArgumentBuilder<CommandSourceStack> bnContext) {
        return bnContext
                .then(Commands.literal("blockstate_id")
                              .requires(Commands.hasPermission(new PermissionCheck.Require(Permissions.COMMANDS_OWNER)))
                              .then(Commands.argument("id", IntegerArgument.integer(0))
                                            .executes(BlockStateIdCommand::printBlockState)
                              )
                );
    }

    private static int printBlockState(CommandContext<CommandSourceStack> ctx) {
        int id = IntegerArgument.getInteger(ctx, "id");
        BlockState state = Block.stateById(id);
        if (state == null) {
            ctx.getSource().sendFailure(Component.literal("No blockstate for id " + id));
            return 0;
        }

        String blockId = BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
        StringBuilder props = new StringBuilder();
        state.getValues().forEach(value -> {
            if (props.length() > 0) {
                props.append(",");
            }
            props.append(value.property().getName()).append("=").append(value.valueName());
        });

        String display = props.length() > 0 ? blockId + "[" + props + "]" : blockId;
        int canonicalId = Block.BLOCK_STATE_REGISTRY.getId(state);
        if (canonicalId >= 0 && canonicalId != id) {
            display = display + " (canonical id: " + canonicalId + ")";
        }

        MutableComponent result = Component.literal("BlockState id " + id + ": ")
                                           .setStyle(Style.EMPTY.withBold(true).withColor(ChatFormatting.BLUE));
        result.append(Component.literal(display)
                               .setStyle(Style.EMPTY.withBold(false).withColor(ChatFormatting.WHITE)));
        ctx.getSource().sendSuccess(() -> result, false);
        return Command.SINGLE_SUCCESS;
    }
}
