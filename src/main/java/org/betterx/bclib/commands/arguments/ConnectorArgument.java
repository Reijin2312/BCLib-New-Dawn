package org.betterx.bclib.commands.arguments;

import org.betterx.bclib.commands.PlaceCommand;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import org.jetbrains.annotations.NotNull;

public class ConnectorArgument implements SerializableArgument.ContextFree<Identifier> {
    private static final ConnectorArgument INSTANCE = new ConnectorArgument();
    public static final Type<ConnectorArgument> TYPE = SerializableArgument.singletonType(INSTANCE);

    @Override
    public Type<ConnectorArgument> type() {
        return TYPE;
    }

    @Override
    public Identifier parse(StringReader reader) throws CommandSyntaxException {
        return Identifier.read(reader);
    }
    private static final Collection<String> EXAMPLES = Arrays.asList("-:building_entrance", "-:bottom", "-:street");

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    @Override
    public CompletableFuture<Suggestions> listSuggestions(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) {
        String namespace;
        try {
            namespace = context.getArgument(PlaceCommand.POOL, Holder.Reference.class).key().identifier().getNamespace();
        } catch (IllegalArgumentException e) {
            namespace = "-";
        }
        return SuggestionContext.suggest(getStrings(
                namespace,
                List.of("bottom", "building_entrance", "street")
        ), builder);
    }

    @NotNull
    private List<String> getStrings(String namespace, List<String> input) {
        return input.stream().map(s -> namespace + ":" + s).toList();
    }

    public static ConnectorArgument id() {
        return INSTANCE;
    }
}
