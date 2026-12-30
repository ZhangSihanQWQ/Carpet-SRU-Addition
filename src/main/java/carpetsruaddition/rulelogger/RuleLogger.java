package carpetsruaddition.rulelogger;

import carpet.logging.Logger;
//? if >=26.1 {
/*import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
*///? } else {
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
//? }

import java.lang.reflect.Field;
import java.util.UUID;

public final class RuleLogger extends Logger {
    public static boolean ACTIVE;

    public RuleLogger() {
        super(acceleratorField(), "rule", null, new String[0]);
    }

    private static Field acceleratorField() {
        try {
            return RuleLogger.class.getField("ACTIVE");
        } catch (NoSuchFieldException exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    @Override
    public void addPlayer(String playerName, String option) {
        super.addPlayer(playerName, option);
        var player = playerFromName(playerName);
        if (player != null) {
            RuleSubscriptionStore.add(playerId(player), option);
            RuleLoggerManager.refreshPlayer(player);
        }
    }

    @Override
    public void removePlayer(String playerName) {
        super.removePlayer(playerName);
        var player = playerFromName(playerName);
        if (player != null) {
            RuleSubscriptionStore.clear(playerId(player));
            RuleLoggerManager.clearFooter(player);
        }
    }

    @Override
    //? if >=26.1 {
    /*public void onPlayerConnect(Player player, boolean firstTime) {
        super.onPlayerConnect(player, firstTime);
        if (player instanceof ServerPlayer serverPlayer) {
    *///? } else {
    public void onPlayerConnect(net.minecraft.entity.player.PlayerEntity player, boolean firstTime) {
        super.onPlayerConnect(player, firstTime);
        if (player instanceof ServerPlayerEntity serverPlayer) {
    //? }
            RuleLoggerManager.refreshPlayer(serverPlayer);
        }
    }

    @Override
    //? if >=26.1 {
    /*public void sendPlayerMessage(ServerPlayer player, Component... messages) {
    *///? } else {
    public void sendPlayerMessage(ServerPlayerEntity player, Text... messages) {
    //? }
        RuleLoggerManager.refreshPlayer(player);
    }

    //? if >=26.1 {
    /*public static UUID playerId(ServerPlayer player) {
        return player.getUUID();
    *///? } else {
    public static UUID playerId(ServerPlayerEntity player) {
        return player.getUuid();
    //? }
    }
}
