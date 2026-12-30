package carpetsruaddition.compat;

import carpet.utils.CommandHelper;
import net.minecraft.entity.Entity;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;

public final class MinecraftCompat {
    private MinecraftCompat() {
    }

    public static World world(Entity entity) {
        //? if >=1.21.9 {
        return entity.getEntityWorld();
        //? } else {
        /*return entity.getWorld();
        *///? }
    }

    public static ServerWorld serverWorld(ServerPlayerEntity player) {
        return (ServerWorld) world(player);
    }

    public static boolean hasPermissionLevelTwo(ServerCommandSource source) {
        return CommandHelper.canUseCommand(source, "2");
    }
}
