package carpetsruaddition.rulelogger;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class RuleSubscriptionStore {
    private static final Map<UUID, Set<String>> SUBSCRIPTIONS = new ConcurrentHashMap<>();

    private RuleSubscriptionStore() {
    }

    public static Set<String> get(UUID playerId) {
        if (playerId == null) {
            return Set.of();
        }
        return SUBSCRIPTIONS.getOrDefault(playerId, Set.of());
    }

    public static boolean toggle(UUID playerId, String ruleName) {
        Set<String> rules = SUBSCRIPTIONS.computeIfAbsent(playerId, ignored -> ConcurrentHashMap.newKeySet());
        boolean subscribed;
        if (rules.add(ruleName)) {
            subscribed = true;
        } else {
            rules.remove(ruleName);
            subscribed = false;
        }
        if (rules.isEmpty()) {
            SUBSCRIPTIONS.remove(playerId);
        }
        return subscribed;
    }

    public static void add(UUID playerId, String ruleName) {
        if (ruleName != null) {
            SUBSCRIPTIONS.computeIfAbsent(playerId, ignored -> ConcurrentHashMap.newKeySet()).add(ruleName);
        }
    }

    public static void clear(UUID playerId) {
        SUBSCRIPTIONS.remove(playerId);
    }
}
