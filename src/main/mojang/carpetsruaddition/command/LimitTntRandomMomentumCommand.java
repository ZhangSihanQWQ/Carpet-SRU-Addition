package carpetsruaddition.command;

import carpet.utils.CommandHelper;
import carpetsruaddition.CarpetSettings;
import carpetsruaddition.tnt.LimitedYawManager;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public final class LimitTntRandomMomentumCommand {
    private LimitTntRandomMomentumCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("limitTntRandomMomentum")
            .requires(source -> CommandHelper.canUseCommand(source, "2"))
            .then(Commands.literal("add")
                .then(Commands.argument("angle", IntegerArgumentType.integer(0, 90))
                    .executes(context -> {
                        if (!CarpetSettings.limitTntRandomMomentum) {
                            context.getSource().sendFailure(Component.literal("limitTntRandomMomentum rule is not enabled. Use /carpet limitTntRandomMomentum to enable it."));
                            return 0;
                        }
                        int angle = IntegerArgumentType.getInteger(context, "angle");
                        LimitedYawManager.addLimitedAngle(angle);
                        context.getSource().sendSuccess(() -> Component.literal("Added angle: " + angle + "°"), true);
                        return 1;
                    })
                )
            )
            .then(Commands.literal("clear")
                .executes(context -> {
                    if (!CarpetSettings.limitTntRandomMomentum) {
                        context.getSource().sendFailure(Component.literal("limitTntRandomMomentum rule is not enabled. Use /carpet limitTntRandomMomentum to enable it."));
                        return 0;
                    }
                    LimitedYawManager.clearLimitedAngles();
                    context.getSource().sendSuccess(() -> Component.literal("Cleared all limited angles."), true);
                    return 1;
                })
            )
            .executes(context -> {
                if (!CarpetSettings.limitTntRandomMomentum) {
                    context.getSource().sendFailure(Component.literal("limitTntRandomMomentum rule is not enabled. Use /carpet limitTntRandomMomentum to enable it."));
                    return 0;
                }
                displayLimitedAngles(context.getSource());
                return 1;
            })
        );
    }

    private static void displayLimitedAngles(CommandSourceStack source) {
        var limitedAngles = LimitedYawManager.getLimitedAngles();
        if (limitedAngles.isEmpty()) {
            source.sendSuccess(() -> Component.literal("No limited angles set."), false);
        } else {
            source.sendSuccess(() -> Component.literal("Limited angles: " + limitedAngles), false);
        }
    }
}
