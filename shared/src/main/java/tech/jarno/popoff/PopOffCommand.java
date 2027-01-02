package tech.jarno.popoff;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import tech.jarno.popoff.compat.Compat;
import tech.jarno.popoff.config.MobSettings;
import tech.jarno.popoff.config.PopOffConfig.General;
import tech.jarno.popoff.head.HeadDefinition;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/** {@code /popoff}: reloads the config, and shows or changes the settings of mobs and the general ones without opening the file. */
public final class PopOffCommand {

    private PopOffCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal(PopOff.MOD_ID)
                .requires(Compat.gameMasters())
                .then(Commands.literal("reload").executes(PopOffCommand::reload))
                .then(Commands.literal("mob").then(Commands.argument("mob", Compat.idArgument()).suggests(Compat.suggestions(PopOffCommand::suggestMobs))
                        .executes(context -> show(context, Compat.idArgument(context, "mob"), false))
                        .then(enabled(PopOffCommand::change))
                        .then(chance(PopOffCommand::change))
                        .then(reset(PopOffCommand::change))))
                .then(group("all", mob -> true))
                .then(mods())
                .then(general()));
    }

    /** {@code /popoff general}, for the settings that aren't about one mob. Shows them like in the file, so there is nothing to translate. */
    private static LiteralArgumentBuilder<CommandSourceStack> general() {
        LiteralArgumentBuilder<CommandSourceStack> general = Commands.literal("general")
                .executes(context -> changeGeneral(context, Map.of(), General.values()))
                .then(Commands.literal("reset").executes(context -> changeGeneral(context,
                        Arrays.stream(General.values()).collect(Collectors.toMap(Function.identity(), setting -> setting.initial)), General.values())));
        for (General setting : General.values()) {
            ArgumentType<?> value = setting.initial instanceof Boolean ? Compat.booleanArgument() : Compat.numberArgument(0, 100);
            general.then(Commands.literal(setting.name())
                    .executes(context -> changeGeneral(context, Map.of(), setting))
                    .then(Commands.argument("value", value)
                            .executes(context -> changeGeneral(context, Map.of(setting, context.getArgument("value", setting.initial.getClass())), setting))));
        }
        return general;
    }

    /** {@code /popoff mod}, with the game itself and every supported mod that is installed. */
    private static LiteralArgumentBuilder<CommandSourceStack> mods() {
        LiteralArgumentBuilder<CommandSourceStack> mods = Commands.literal("mod");
        PopOff.heads().values().stream().map(HeadDefinition::namespace).distinct().sorted()
                .forEach(mod -> mods.then(group(mod, mob -> mob.startsWith(mod + ":"))));
        return mods;
    }

    /** Everything that can be done with a group of mobs at once. */
    private static LiteralArgumentBuilder<CommandSourceStack> group(String name, Predicate<String> mobs) {
        Target target = (context, change) -> changeAll(context, mobs, change);
        return Commands.literal(name).then(enabled(target)).then(chance(target)).then(reset(target));
    }

    /** Something that changes settings. The change gets the settings of a mob, and those it starts out with. */
    private interface Target {
        int change(CommandContext<CommandSourceStack> context, BinaryOperator<MobSettings> change);
    }

    private static LiteralArgumentBuilder<CommandSourceStack> enabled(Target target) {
        return Commands.literal("enabled").then(Commands.argument("enabled", Compat.booleanArgument())
                .executes(context -> target.change(context, (settings, defaults) -> settings.withEnabled(context.getArgument("enabled", Boolean.class)))));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> chance(Target target) {
        return Commands.literal("chance").then(Commands.argument("percent", Compat.numberArgument(0, 100))
                .executes(context -> target.change(context, (settings, defaults) -> settings.withChance(context.getArgument("percent", Double.class)))));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> reset(Target target) {
        return Commands.literal("reset").executes(context -> target.change(context, (settings, defaults) -> defaults));
    }

    private static int reload(CommandContext<CommandSourceStack> context) {
        List<String> problems = report(context, PopOff.loadConfig());
        if (problems.isEmpty()) {
            context.getSource().sendSuccess(() -> text("commands.popoff.reload", "Reloaded config/popoff.toml"), true);
        }
        return problems.isEmpty() ? 1 : 0;
    }

    /** Tells who ran the command what is wrong with the config file. */
    private static List<String> report(CommandContext<CommandSourceStack> context, List<String> problems) {
        problems.forEach(problem -> context.getSource().sendFailure(Component.literal(problem)));
        return problems;
    }

    private static int change(CommandContext<CommandSourceStack> context, BinaryOperator<MobSettings> change) {
        String mob = Compat.idArgument(context, "mob");
        if (!PopOff.heads().containsKey(mob)) {
            return show(context, mob, false);
        }
        report(context, PopOff.refreshConfig());
        MobSettings before = PopOff.config().mob(mob);
        MobSettings after = change.apply(before, PopOff.config().defaults(mob));
        if (!after.equals(before)) {
            PopOff.config().setMob(mob, after);
            save(context);
        }
        return show(context, mob, !after.equals(before));
    }

    /** Shows the settings of a mob, also to the other operators when they just changed. */
    private static int show(CommandContext<CommandSourceStack> context, String mob, boolean changed) {
        if (!PopOff.heads().containsKey(mob)) {
            context.getSource().sendFailure(text("commands.popoff.unknown", "%s has no head that Pop Off! knows about", mob));
            return 0;
        }
        MobSettings settings = PopOff.config().mob(mob);
        context.getSource().sendSuccess(() -> settings.enabled()
                ? text("commands.popoff.mob.enabled", "%s drops its head %s%% of the time", Compat.entityName(mob), String.valueOf(settings.chance()))
                : text("commands.popoff.mob.disabled", "%s never drops its head (disabled, chance %s%%)", Compat.entityName(mob), String.valueOf(settings.chance())),
                changed);
        return 1;
    }

    /** Changes all of these mobs that are in the game, and returns how many of them have other settings now. */
    private static int changeAll(CommandContext<CommandSourceStack> context, Predicate<String> mobs, BinaryOperator<MobSettings> change) {
        report(context, PopOff.refreshConfig());
        int changed = 0;
        for (String mob : PopOff.heads().keySet()) {
            if (!mobs.test(mob)) {
                continue;
            }
            MobSettings before = PopOff.config().mob(mob);
            MobSettings after = change.apply(before, PopOff.config().defaults(mob));
            if (!after.equals(before)) {
                PopOff.config().setMob(mob, after);
                changed++;
            }
        }
        if (changed > 0) {
            save(context);
        }
        String count = String.valueOf(changed);
        context.getSource().sendSuccess(() -> text("commands.popoff.all", "Mobs with new settings: %s", count), changed > 0);
        return changed;
    }

    /** Gives general settings these values, if any, and shows some of them. */
    private static int changeGeneral(CommandContext<CommandSourceStack> context, Map<General, ?> values, General... shown) {
        boolean changed = false;
        if (!values.isEmpty()) {
            report(context, PopOff.refreshConfig());
            for (Map.Entry<General, ?> value : values.entrySet()) {
                changed |= !value.getValue().equals(PopOff.config().general(value.getKey()));
                PopOff.config().setGeneral(value.getKey(), value.getValue());
            }
        }
        if (changed) {
            save(context);
        }
        boolean tellOperators = changed;
        for (General setting : shown) {
            Component line = Component.literal(setting + " = " + PopOff.config().general(setting));
            context.getSource().sendSuccess(() -> line, tellOperators);
        }
        return 1;
    }

    private static void save(CommandContext<CommandSourceStack> context) {
        try {
            Path backup = PopOff.config().save();
            if (backup != null) {
                context.getSource().sendFailure(Component.literal("The config file had mistakes. It's kept as config/" + backup.getFileName()));
            }
        } catch (IOException e) {
            PopOff.LOGGER.error("Can't save the config file", e);
            context.getSource().sendFailure(Component.literal(e.toString()));
        }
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
