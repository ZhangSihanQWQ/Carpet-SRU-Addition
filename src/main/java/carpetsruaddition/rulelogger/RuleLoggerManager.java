package carpetsruaddition.rulelogger;

import carpet.CarpetServer;
import carpet.CarpetExtension;
import carpet.api.settings.CarpetRule;
import carpet.api.settings.RuleHelper;
import carpet.api.settings.SettingsManager;
import carpet.utils.Translations;
import net.minecraft.server.MinecraftServer;
//? if >=26.1 {
/*import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundTabListPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;
*///? } else {
import net.minecraft.network.packet.s2c.play.PlayerListHeaderS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.WorldSavePath;
//? }

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.nio.file.Files;
import java.nio.file.Path;

public final class RuleLoggerManager {
    private static final String IGNY_SETTINGS_CLASS = "com.liuyue.igny.IGNYSettings";
    private static final String IGNY_RULE_TREE_FIELD = "MOD_RULE_TREE";

    private RuleLoggerManager() {
    }

    public static void refreshAll() {
        MinecraftServer server = CarpetServer.minecraft_server;
        if (server == null) {
            return;
        }
        //? if >=26.1 {
        /*for (var player : server.getPlayerList().getPlayers()) {
        *///? } else {
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
        //? }
            refreshPlayer(player);
        }
    }

    //? if >=26.1 {
    /*public static void refreshPlayer(ServerPlayer player) {
    *///? } else {
    public static void refreshPlayer(ServerPlayerEntity player) {
    //? }
        if (player == null) {
            return;
        }
        Set<String> subscribedRules = RuleSubscriptionStore.get(RuleLogger.playerId(player));
        if (subscribedRules.isEmpty()) {
            return;
        }

        var footer = emptyFooter();
        boolean first = true;
        Map<String, CarpetRule<?>> rules = collectRules();
        for (String ruleName : subscribedRules) {
            CarpetRule<?> rule = rules.get(ruleName);
            if (rule == null) {
                continue;
            }
            String translatedName = chineseRuleName(rule.name());
            String value;
            try {
                value = RuleHelper.toRuleString(rule.value());
            } catch (Throwable throwable) {
                value = "<error>";
            }
            boolean defaultValue;
            try {
                defaultValue = RuleHelper.isInDefaultValue(rule);
            } catch (Throwable throwable) {
                defaultValue = false;
            }
            if (!first) {
                footer.append("\n");
            }
            first = false;
            footer.append(translatedName + "（" + rule.name() + "）：");
            footer.append(formatValue(value, defaultValue, isConfiguredValue(rule)));
        }
        sendFooter(player, footer);
    }

    //? if >=26.1 {
    /*static void clearFooter(ServerPlayer player) {
    *///? } else {
    static void clearFooter(ServerPlayerEntity player) {
    //? }
        sendFooter(player, emptyFooter());
    }

    //? if >=26.1 {
    /*private static MutableComponent emptyFooter() {
        return Component.empty();
    }

    private static Component formatValue(String value, boolean defaultValue, boolean configuredValue) {
        var result = Component.literal(value).withStyle(defaultValue ? ChatFormatting.GREEN : ChatFormatting.YELLOW);
        if (!configuredValue) {
            result.withStyle(ChatFormatting.UNDERLINE, ChatFormatting.ITALIC);
        }
        if (defaultValue) {
            result.append(Component.literal(" (default)").withStyle(ChatFormatting.GREEN));
        }
        return result;
    }

    private static void sendFooter(ServerPlayer player, Component footer) {
        player.connection.send(new ClientboundTabListPacket(Component.empty(), footer));
    }
    *///? } else {
    private static MutableText emptyFooter() {
        return Text.empty();
    }

    private static Text formatValue(String value, boolean defaultValue, boolean configuredValue) {
        var result = Text.literal(value).formatted(defaultValue ? Formatting.GREEN : Formatting.YELLOW);
        if (!configuredValue) {
            result.formatted(Formatting.UNDERLINE, Formatting.ITALIC);
        }
        if (defaultValue) {
            result.append(Text.literal(" (default)").formatted(Formatting.GREEN));
        }
        return result;
    }

    private static void sendFooter(ServerPlayerEntity player, Text footer) {
        player.networkHandler.sendPacket(new PlayerListHeaderS2CPacket(Text.empty(), footer));
    }
    //? }

    private static String chineseRuleName(String ruleName) {
        String key = "carpet.rule." + ruleName + ".name";
        String translated = Translations.getTranslationFromResourcePath("assets/carpet/lang/zh_cn.json").get(key);
        if (translated != null) {
            return translated;
        }
        for (CarpetExtension extension : CarpetServer.extensions) {
            Map<String, String> translations = extension.canHasTranslations("zh_cn");
            if (translations != null && translations.containsKey(key)) {
                return translations.get(key);
            }
        }
        return Translations.tr(key, ruleName);
    }

    private static boolean isConfiguredValue(CarpetRule<?> rule) {
        try {
            MinecraftServer server = CarpetServer.minecraft_server;
            SettingsManager manager = rule.settingsManager();
            if (server == null || manager == null) {
                return false;
            }
            //? if >=26.1 {
            /*Path file = server.getWorldPath(LevelResource.ROOT).resolve(manager.identifier() + ".conf");
            *///? } else {
            Path file = server.getSavePath(WorldSavePath.ROOT).resolve(manager.identifier() + ".conf");
            //? }
            if (!Files.isRegularFile(file)) {
                return false;
            }
            for (String line : Files.readAllLines(file)) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#") || trimmed.equalsIgnoreCase("locked")) {
                    continue;
                }
                int separator = trimmed.indexOf(' ');
                if (separator < 0) {
                    continue;
                }
                String name = trimmed.substring(0, separator);
                if (name.equals(rule.name())) {
                    String configuredValue = trimmed.substring(separator + 1).trim();
                    return configuredValue.equals(RuleHelper.toRuleString(rule.value()));
                }
            }
        } catch (Throwable ignored) {
            // Rules implemented by custom managers may not expose a configuration file.
        }
        return false;
    }

    public static Map<String, CarpetRule<?>> collectRules() {
        Map<String, CarpetRule<?>> rules = new LinkedHashMap<>();
        for (SettingsManager manager : managers()) {
            if (manager == null) {
                continue;
            }
            for (CarpetRule<?> rule : manager.getCarpetRules()) {
                rules.putIfAbsent(rule.name(), rule);
            }
        }

        List<String> ignyNames = readIgnyRuleNames();
        if (!ignyNames.isEmpty()) {
            Map<String, CarpetRule<?>> ordered = new LinkedHashMap<>();
            for (String name : ignyNames) {
                CarpetRule<?> rule = rules.get(name);
                if (rule != null) {
                    ordered.put(name, rule);
                }
            }
            rules.forEach(ordered::putIfAbsent);
            return ordered;
        }
        return rules;
    }

    private static List<SettingsManager> managers() {
        List<SettingsManager> managers = new ArrayList<>();
        CarpetServer.forEachManager(managers::add);
        return managers;
    }

    private static List<String> readIgnyRuleNames() {
        try {
            Class<?> settingsClass = Class.forName(IGNY_SETTINGS_CLASS);
            Field field = settingsClass.getField(IGNY_RULE_TREE_FIELD);
            Object value = field.get(null);
            if (!(value instanceof Map<?, ?> tree)) {
                return List.of();
            }
            Set<String> names = new LinkedHashSet<>();
            for (Object entry : tree.values()) {
                if (entry instanceof Collection<?> collection) {
                    for (Object name : collection) {
                        if (name instanceof String string) {
                            names.add(string);
                        }
                    }
                }
            }
            return List.copyOf(names);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return List.of();
        }
    }
}
