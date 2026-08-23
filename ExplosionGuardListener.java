package com.weblauncher;

import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityExplodeEvent;

/**
 * Protects the plugin's temporary cobwebs specifically from End Crystal
 * explosions.
 * <p>
 * This only inspects explosions caused by an End Crystal, and only removes
 * blocks from that explosion's destruction list if they are blocks THIS
 * plugin currently has marked as an active temporary web. Every other block
 * in that explosion, and every other kind of explosion (TNT, creepers,
 * etc.), is completely unaffected.
 */
public class ExplosionGuardListener implements Listener {

    private final WebLauncherPlugin plugin;

    public ExplosionGuardListener(WebLauncherPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onEntityExplode(EntityExplodeEvent event) {
        if (event.getEntityType() != EntityType.ENDER_CRYSTAL) {
            return;
        }

        event.blockList().removeIf(block -> plugin.getActiveWebBlocks().contains(BlockKey.of(block)));
    }
}
