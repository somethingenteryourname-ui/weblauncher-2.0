package com.weblauncher;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Egg;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerEggThrowEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Handles the Web Launcher ability: right-clicking with the special White
 * Dye throws a tagged egg, and if that egg hits another player, a 3x3x3
 * cage of cobwebs traps them for a few seconds.
 */
public class AbilityListener implements Listener {

    private final WebLauncherPlugin plugin;

    public AbilityListener(WebLauncherPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Step 1: right-clicking with the Web Launcher launches a tagged egg,
     * as long as the player isn't on cooldown.
     */
    @EventHandler(ignoreCancelled = true)
    public void onPlayerInteract(PlayerInteractEvent event) {
        // PlayerInteractEvent fires once per hand - only handle the main
        // hand so the ability doesn't accidentally trigger twice.
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }

        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        Player player = event.getPlayer();
        ItemStack itemInHand = player.getInventory().getItemInMainHand();

        if (!isWebLauncherItem(itemInHand)) {
            return;
        }

        // This is our special item - prevent any normal White Dye/block
        // interaction from happening alongside the ability.
        event.setCancelled(true);

        if (!player.hasPermission("weblauncher.use")) {
            return;
        }

        UUID playerId = player.getUniqueId();
        long now = System.currentTimeMillis();
        Map<UUID, Long> cooldowns = plugin.getCooldowns();
        Long readyAt = cooldowns.get(playerId);

        if (readyAt != null && now < readyAt) {
            player.sendMessage(Component.text("Ability is on cooldown!", NamedTextColor.RED));
            return;
        }

        // Cooldown starts the moment the egg is thrown, not when/if it
        // lands on someone - this keeps the ability simple and prevents
        // spam-throwing eggs while waiting for one to land.
        cooldowns.put(playerId, now + WebLauncherPlugin.getCooldownMillis());

        Egg egg = player.launchProjectile(Egg.class);
        egg.getPersistentDataContainer().set(plugin.getWebItemKey(), PersistentDataType.BYTE, (byte) 1);
    }

    /**
     * Step 2: our tagged eggs should never hatch into a chicken, whether
     * they hit a block or a player.
     */
    @EventHandler(ignoreCancelled = true)
    public void onEggThrow(PlayerEggThrowEvent event) {
        if (isWebLauncherEgg(event.getEgg())) {
            event.setHatching(false);
        }
    }

    /**
     * Step 3: if a tagged egg hits a player, create the web cage there.
     */
    @EventHandler(ignoreCancelled = true)
    public void onProjectileHit(ProjectileHitEvent event) {
        Projectile projectile = event.getEntity();
        if (!(projectile instanceof Egg egg) || !isWebLauncherEgg(egg)) {
            return;
        }

        Entity hitEntity = event.getHitEntity();
        if (hitEntity instanceof Player target) {
            trapTarget(target);
        }
    }

    private boolean isWebLauncherItem(ItemStack item) {
        if (item == null || item.getType() != Material.WHITE_DYE || !item.hasItemMeta()) {
            return false;
        }
        return item.getItemMeta()
                .getPersistentDataContainer()
                .has(plugin.getWebItemKey(), PersistentDataType.BYTE);
    }

    private boolean isWebLauncherEgg(Egg egg) {
        return egg.getPersistentDataContainer().has(plugin.getWebItemKey(), PersistentDataType.BYTE);
    }

    /**
     * Places a 3x3x3 cage of cobwebs around the target (3 blocks wide,
     * 3 blocks tall, starting at their feet), only on blocks that are
     * currently air, and schedules their removal 3 seconds later. Only
     * the exact blocks placed here are ever touched again.
     */
    private void trapTarget(Player target) {
        Location center = target.getLocation();
        World world = center.getWorld();
        if (world == null) {
            return;
        }

        int centerX = center.getBlockX();
        int baseY = center.getBlockY();
        int centerZ = center.getBlockZ();

        List<Block> placedBlocks = new ArrayList<>(27);

        for (int dy = 0; dy <= 2; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    Block block = world.getBlockAt(centerX + dx, baseY + dy, centerZ + dz);

                    // Never overwrite a block that's already there.
                    if (block.getType() != Material.AIR) {
                        continue;
                    }

                    block.setType(Material.COBWEB, false);
                    placedBlocks.add(block);
                    plugin.getActiveWebBlocks().add(BlockKey.of(block));
                }
            }
        }

        if (placedBlocks.isEmpty()) {
            return;
        }

        new BukkitRunnable() {
            @Override
            public void run() {
                for (Block block : placedBlocks) {
                    // Only remove it if it's still our cobweb - if
                    // something else already changed that block, leave it.
                    if (block.getType() == Material.COBWEB) {
                        block.setType(Material.AIR, false);
                    }
                    plugin.getActiveWebBlocks().remove(BlockKey.of(block));
                }
            }
        }.runTaskLater(plugin, WebLauncherPlugin.getWebDurationTicks());
    }
}
