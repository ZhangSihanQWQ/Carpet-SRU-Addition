package carpetsruaddition.command;

import carpet.utils.CommandHelper;
import carpetsruaddition.recipe.SRURecipeToggleState;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractCraftingMenu;

public final class SRURecipeCommand {
    private SRURecipeCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("srurecipe")
            .requires(source -> CommandHelper.canUseCommand(source, "2"))
            .then(Commands.literal("enable")
                .executes(context -> setAllRecipeState(context.getSource(), true)))
            .then(Commands.literal("disable")
                .executes(context -> setAllRecipeState(context.getSource(), false)))
        );
    }

    private static int setAllRecipeState(CommandSourceStack source, boolean enabled) {
        if (enabled != SRURecipeToggleState.allEnabled()) {
            SRURecipeToggleState.setAllEnabled(enabled);
            for (var player : source.getServer().getPlayerList().getPlayers()) {
                player.getRecipeBook().sendInitialRecipeBook(player);
                if (player.containerMenu instanceof AbstractCraftingMenu menu && !menu.getInputGridSlots().isEmpty()) {
                    menu.slotsChanged(menu.getInputGridSlots().getFirst().container);
                }
            }
        }
        source.sendSuccess(() -> Component.literal("SRU recipes are now " + (enabled ? "enabled" : "disabled") + "."), false);
        return 1;
    }
}
