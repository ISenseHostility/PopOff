package tech.jarno.popoff;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import tech.jarno.popoff.compat.Compat;
import tech.jarno.popoff.config.MobSettings;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.UnaryOperator;

/** {@code /popoff}: reloads the config, and shows or changes the settings of a mob without opening the file. */
public final class PopOffCommand {

    private PopOffCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal(PopOff.MOD_ID)
                .requires(Compat.gameMasters())
                .then(Commands.literal("reload").executes(PopOffCommand::reload))
                .then(Commands.literal("mob").then(Commands.argument("mob", Compat.idArgument()).suggests(Compat.suggestions(PopOffCommand::suggestMobs))
                        .executes(context -> change(context, settings -> settings))
                        .then(Commands.literal("enabled").then(Commands.argument("enabled", Compat.booleanArgument())
                                .executes(context -> change(context, settings -> settings.withEnabled(context.getArgument("enabled", Boolean.class))))))
                        .then(Commands.literal("chance").then(Commands.argument("percent", Compat.numberArgument(0, 100))
                                .executes(context -> change(context, settings -> settings.withChance(context.getArgument("percent", Double.class)))))))));
    }

    private static int reload(CommandContext<CommandSourceStack> context) {
        List<String> problems = PopOff.loadConfig();
        problems.forEach(problem -> context.getSource().sendFailure(Component.literal(problem)));
        if (problems.isEmpty()) {
            context.getSource().sendSuccess(() -> text("commands.popoff.reload", "Reloaded config/popoff.toml"), true);
        }
        return problems.isEmpty() ? 1 : 0;
    }

    private static int change(CommandContext<CommandSourceStack> context, UnaryOperator<MobSettings> change) {
        String mob = Compat.idArgument(context, "mob");
        MobSettings before = PopOff.config().mob(mob);
        if (before == null || !PopOff.heads().containsKey(mob)) {
            context.getSource().sendFailure(text("commands.popoff.unknown", "%s has no head that Pop Off! knows about", mob));
            return 0;
        }
        MobSettings after = change.apply(before);
        if (!after.equals(before)) {
            PopOff.config().setMob(mob, after);
            try {
                PopOff.config().save();
            } catch (IOException e) {
                PopOff.LOGGER.error("Can't save the config file", e);
                context.getSource().sendFailure(Component.literal(e.toString()));
            }
        }
        context.getSource().sendSuccess(() -> after.enabled()
                ? text("commands.popoff.mob.enabled", "%s drops its head %s%% of the time", Compat.entityName(mob), String.valueOf(after.chance()))
                : text("commands.popoff.mob.disabled", "%s never drops its head (disabled, chance %s%%)", Compat.entityName(mob), String.valueOf(after.chance())),
                !after.equals(before));
        return 1;
    }

    /** Suggests every mob with a head, also when only the part after {@code minecraft:} is typed. */
    private static CompletableFuture<Suggestions> suggestMobs(SuggestionsBuilder builder) {
        String typed = builder.getRemainingLowerCase();
        PopOff.heads().keySet().stream().sorted()
                .filter(mob -> mob.startsWith(typed) || mob.substring(mob.indexOf(':') + 1).startsWith(typed))
                .forEach(builder::suggest);
        return builder.buildFuture();
    }

    /** A translated text, with English for the console of a Forge server, which doesn't load the translations of mods. */
    private static Component text(String key, String english, Object... args) {
        return Component.translatableWithFallback(key, english, args);
    }
}
