package com.weblauncher;

import org.bukkit.NamespacedKey;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Main plugin class for WebLauncher.
 * <p>
 * This class only wires everything together and holds the small amount of
 * shared state the plugin needs:
 * - a {@link NamespacedKey} used to mark the special White Dye item
 * - the set of blocks the ability has temporarily turned into cobwebs
 * - a per-player cooldown map
 * <p>
 * All game logic lives in {@link AbilityListener} and
 * {@link ExplosionGuardListener}, and the /webitem command lives in
 * {@link WebItemCommand}.
 */
public final class WebLauncherPlugin extends JavaPlugin {

    /** How long a player must wait between successful ability activations. */
    private static final long COOLDOWN_MILLIS = 5000L; // 5 seconds

    /** How long the temporary cobwebs stay on the ground. 20 ticks = 1 second. */
    private static final long WEB_DURATION_TICKS = 60L; // 3 seconds

    private NamespacedKey webItemKey;

    // Every block currently holding a cobweb that THIS plugin placed.
    // Backed by a ConcurrentHashMap-based set purely for safety; all access
    // happens on the main server thread, but this avoids any surprises if
    // that ever changes.
    private final Set<BlockKey> activeWebBlocks = Collections.newSetFromMap(new ConcurrentHashMap<>());

    // Player UUID -> timestamp (millis) at which their cooldown ends.
    private final Map<UUID, Long> cooldowns = new HashMap<>();

    @Override
    public void onEnable() {
        this.webItemKey = new NamespacedKey(this, "web_launcher_item");

        getServer().getPluginManager().registerEvents(new AbilityListener(this), this);
        getServer().getPluginManager().registerEvents(new ExplosionGuardListener(this), this);

        PluginCommand webItemCommand = getCommand("webitem");
        if (webItemCommand != null) {
            webItemCommand.setExecutor(new WebItemCommand(this));
        } else {
            getLogger().warning("Could not register /webitem command - check plugin.yml.");
        }

        getLogger().info("WebLauncher has been enabled.");
    }

    @Override
    public void onDisable() {
        activeWebBlocks.clear();
        cooldowns.clear();
        getLogger().info("WebLauncher has been disabled.");
    }

    public NamespacedKey getWebItemKey() {
        return webItemKey;
    }

    public Set<BlockKey> getActiveWebBlocks() {
        return activeWebBlocks;
    }

    public Map<UUID, Long> getCooldowns() {
        return cooldowns;
    }

    public static long getCooldownMillis() {
        return COOLDOWN_MILLIS;
    }

    public static long getWebDurationTicks() {
        return WEB_DURATION_TICKS;
    }
}
