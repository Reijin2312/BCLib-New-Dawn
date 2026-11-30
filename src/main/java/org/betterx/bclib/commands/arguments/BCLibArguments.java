package org.betterx.bclib.commands.arguments;

import org.betterx.bclib.BCLib;

import net.minecraft.core.registries.Registries;

import net.neoforged.neoforge.registries.RegisterEvent;

public class BCLibArguments {
    public static void register(RegisterEvent event) {
        event.register(Registries.COMMAND_ARGUMENT_TYPE, helper -> {
            helper.register(BCLib.makeID("template_placement"), TemplatePlacementArgument.TYPE);
            helper.register(BCLib.makeID("float3"), Float3ArgumentType.TYPE);
            helper.register(BCLib.makeID("connector"), ConnectorArgument.TYPE);
        });
    }
}
