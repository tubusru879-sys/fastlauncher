package fastlauncher.client.hooks;

import fastlauncher.client.FastLauncherClient;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Records which render hooks have actually fired, so the Settings tab can show real diagnostics. */
public final class HookStatus {
    private static final Set<String> ACTIVE = ConcurrentHashMap.newKeySet();
    private HookStatus() {}

    public static void mark(String id) {
        if (!ACTIVE.contains(id) && ACTIVE.add(id)) {
            FastLauncherClient.LOGGER.info("Hook active: {}", id);
        }
    }

    public static boolean isActive(String id) { return ACTIVE.contains(id); }
}
