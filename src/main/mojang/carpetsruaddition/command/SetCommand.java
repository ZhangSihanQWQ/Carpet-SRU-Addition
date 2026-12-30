package carpetsruaddition.command;

import carpet.utils.CommandHelper;
import carpetsruaddition.CarpetSettings;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class SetCommand {
    private static final double MIN_SCALE = 0.0625D;
    private static final double MAX_SCALE = 1.5D;

    private SetCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("set")
                .requires(source -> CommandHelper.canUseCommand(source, CarpetSettings.commandSet))
                .then(Commands.argument("scale", DoubleArgumentType.doubleArg(MIN_SCALE, MAX_SCALE))
                        .executes(context -> setScale(context.getSource(), DoubleArgumentType.getDouble(context, "scale")))));
        registerAlias(dispatcher, "small", 0.5D);
        registerAlias(dispatcher, "smallpro", 0.1D);
        registerAlias(dispatcher, "smallpromax", MIN_SCALE);
        registerAlias(dispatcher, "big", 1.0D);
        registerAlias(dispatcher, "bigpro", 1.2D);
        registerAlias(dispatcher, "bigpromax", MAX_SCALE);
    }

    private static void registerAlias(CommandDispatcher<CommandSourceStack> dispatcher, String name, double scale) {
        dispatcher.register(Commands.literal(name)
                .requires(source -> CommandHelper.canUseCommand(source, CarpetSettings.commandSet))
                .executes(context -> setScale(context.getSource(), scale)));
    }

    private static int setScale(CommandSourceStack source, double scale) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            source.sendFailure(Component.literal("This command can only be used by a player."));
            return 0;
        }

        AttributeInstance scaleAttribute = player.getAttribute(Attributes.SCALE);
        if (scaleAttribute == null) {
            source.sendFailure(Component.literal("This player does not have the scale attribute."));
            return 0;
        }

        scaleAttribute.setBaseValue(scale);
        source.sendSuccess(() -> Component.literal(String.format("Set your scale to %.4f.", scale)), false);
        return 1;
    }
}
