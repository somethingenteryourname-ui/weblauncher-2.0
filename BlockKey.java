package com.weblauncher;

import org.bukkit.block.Block;

import java.util.UUID;

/**
 * Immutable identifier for a single world block (world + x/y/z).
 * <p>
 * We use this instead of Bukkit's {@link org.bukkit.Location} to track
 * plugin-placed cobwebs, because it only stores exactly the information we
 * need (world + integer coordinates) and has clean, predictable
 * equals()/hashCode() behavior for use in a Set.
 */
public record BlockKey(UUID worldId, int x, int y, int z) {

    public static BlockKey of(Block block) {
        return new BlockKey(block.getWorld().getUID(), block.getX(), block.getY(), block.getZ());
    }
}
