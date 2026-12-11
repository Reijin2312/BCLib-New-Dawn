package org.betterx.bclib.commands.arguments;

import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.StringRepresentableArgument;
import net.minecraft.commands.arguments.SerializableArgument;

public class TemplatePlacementArgument
        extends StringRepresentableArgument<PlacementDirections> {
    private static final TemplatePlacementArgument INSTANCE = new TemplatePlacementArgument();
    public static final Type<TemplatePlacementArgument> TYPE = SerializableArgument.singletonType(INSTANCE);

    @Override
    public Type<TemplatePlacementArgument> type() {
        return TYPE;
    }

    private TemplatePlacementArgument() {
        super(PlacementDirections.CODEC, PlacementDirections::values);
    }

    public static TemplatePlacementArgument templatePlacement() {
        return INSTANCE;
    }

    public static PlacementDirections getPlacement(CommandContext<CommandSourceStack> commandContext, String string) {
        return commandContext.getArgument(string, PlacementDirections.class);
    }
}
