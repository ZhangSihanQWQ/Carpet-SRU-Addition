package carpetsruaddition.command;

import carpetsruaddition.rulelogger.RuleLogger;
import carpetsruaddition.rulelogger.RuleLoggerManager;
import carpetsruaddition.rulelogger.RuleSubscriptionStore;
import carpet.logging.LoggerRegistry;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
//? if >=26.1 {
/*import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
*///? } else {
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
//? }

import java.util.concurrent.CompletableFuture;
import java.util.Locale;

public final class RuleLoggerCommand {
    private RuleLoggerCommand() {
    }

    //? if >=26.1 {
    /*public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("log")
            .then(Commands.literal("rule")
                .then(Commands.argument("rule", StringArgumentType.word())
    *///? } else {
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("log")
            .then(CommandManager.literal("rule")
                .then(CommandManager.argument("rule", StringArgumentType.word())
    //? }
                    .suggests((context, builder) -> suggestRules(builder))
                    .executes(context -> toggle(context.getSource(), StringArgumentType.getString(context, "rule"))))));
    }

    private static CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestRules(SuggestionsBuilder builder) {
        String prefix = builder.getRemaining().toLowerCase(Locale.ROOT);
        RuleLoggerManager.collectRules().keySet().stream()
            .filter(ruleName -> ruleName.toLowerCase(Locale.ROOT).startsWith(prefix))
            .sorted(String.CASE_INSENSITIVE_ORDER)
            .forEach(builder::suggest);
        return builder.buildFuture();
    }

    //? if >=26.1 {
    /*private static int toggle(CommandSourceStack source, String ruleName) {
        var player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.literal("This command can only be used by a player."));
            return 0;
        }
        if (!RuleLoggerManager.collectRules().containsKey(ruleName)) {
            source.sendFailure(Component.literal("Unknown Carpet rule: " + ruleName));
            return 0;
        }
    *///? } else {
    private static int toggle(ServerCommandSource source, String ruleName) {
        var player = source.getPlayer();
        if (player == null) {
            source.sendError(Text.literal("This command can only be used by a player."));
            return 0;
        }
        if (!RuleLoggerManager.collectRules().containsKey(ruleName)) {
            source.sendError(Text.literal("Unknown Carpet rule: " + ruleName));
            return 0;
        }
    //? }
        var playerId = RuleLogger.playerId(player);
        boolean subscribed = RuleSubscriptionStore.toggle(playerId, ruleName);
        String playerName = player.getName().getString();
        if (subscribed) {
            LoggerRegistry.subscribePlayer(playerName, "rule", ruleName);
        } else if (RuleSubscriptionStore.get(playerId).isEmpty()) {
            LoggerRegistry.unsubscribePlayer(playerName, "rule");
        } else {
            LoggerRegistry.subscribePlayer(playerName, "rule", RuleSubscriptionStore.get(playerId).iterator().next());
        }
        String message = (subscribed ? "Subscribed to " : "Unsubscribed from ") + ruleName + ".";
        //? if >=26.1 {
        /*source.sendSuccess(() -> Component.literal(message), false);
        *///? } else {
        source.sendFeedback(() -> Text.literal(message), false);
        //? }
        return 1;
    }
}
