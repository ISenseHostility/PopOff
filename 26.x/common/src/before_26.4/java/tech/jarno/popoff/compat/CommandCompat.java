package tech.jarno.popoff.compat;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.CommandSourceStack;

import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

/** From 26.4 on, commands only take Minecraft's own kinds of arguments and suggestions. */
final class CommandCompat {

    private CommandCompat() {
    }

    static ArgumentType<Boolean> booleanArgument() {
        return BoolArgumentType.bool();
    }

    static ArgumentType<Double> numberArgument(double min, double max) {
        return DoubleArgumentType.doubleArg(min, max);
    }

    static SuggestionProvider<CommandSourceStack> suggestions(Function<SuggestionsBuilder, CompletableFuture<Suggestions>> suggestions) {
        return (context, builder) -> suggestions.apply(builder);
    }
}
