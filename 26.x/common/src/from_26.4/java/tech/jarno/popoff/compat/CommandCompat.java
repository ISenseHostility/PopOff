package tech.jarno.popoff.compat;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.commands.arguments.DoubleArgument;
import net.minecraft.commands.suggestions.SuggestionProviders;

import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

/** From 26.4 on, commands only take Minecraft's own kinds of arguments and suggestions. */
final class CommandCompat {

    private CommandCompat() {
    }

    static ArgumentType<Boolean> booleanArgument() {
        return BooleanArgument.bool();
    }

    static ArgumentType<Double> numberArgument(double min, double max) {
        return DoubleArgument.doubleArg(min, max);
    }

    static SuggestionProvider<CommandSourceStack> suggestions(Function<SuggestionsBuilder, CompletableFuture<Suggestions>> suggestions) {
        return SuggestionProviders.serverOnly((server, context, builder) -> suggestions.apply(builder));
    }
}
