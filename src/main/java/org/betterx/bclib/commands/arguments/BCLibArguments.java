package org.betterx.bclib.commands.arguments;

import org.betterx.bclib.BCLib;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public class BCLibArguments {
    public static void register() {
        Registry.register(BuiltInRegistries.COMMAND_ARGUMENT_TYPE, BCLib.makeID("template_placement"), TemplatePlacementArgument.TYPE);
        Registry.register(BuiltInRegistries.COMMAND_ARGUMENT_TYPE, BCLib.makeID("float3"), Float3ArgumentType.TYPE);
        Registry.register(BuiltInRegistries.COMMAND_ARGUMENT_TYPE, BCLib.makeID("connector"), ConnectorArgument.TYPE);
    }
}
