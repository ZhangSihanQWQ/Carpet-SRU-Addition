package carpetsruaddition.command;

import carpet.utils.CommandHelper;
import carpetsruaddition.CarpetSettings;
import carpetsruaddition.sit.access.SitEntity;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.decoration.ArmorStand;
import org.jspecify.annotations.Nullable;

public final class SitCommand {
    private SitCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("sit")
                .requires(source -> CommandHelper.canUseCommand(source, CarpetSettings.commandSit))
                .executes(context -> sitPlayer(context.getSource().getPlayer())));
    }

    public static int sitPlayer(@Nullable ServerPlayer player) {
        if (player == null || !player.onGround()) {
            return 0;
        }

        ServerLevel world = player.level();
        ArmorStand armorStandEntity = new ArmorStand(world, player.getX(), player.getY() - 0.16, player.getZ());

        ((SitEntity) armorStandEntity).sru$setSitEntity(true);
        if (!world.addFreshEntity(armorStandEntity)) {
            return 0;
        }
        player.setShiftKeyDown(false);
        if (!player.startRiding(armorStandEntity)) {
            armorStandEntity.discard();
            return 0;
        }

        return 1;
    }
}
