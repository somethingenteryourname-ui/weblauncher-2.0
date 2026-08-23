package com.weblauncher;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;

/**
 * Handles the /webitem command, which gives the player the special
 * "Web Launcher" White Dye.
 */
public class WebItemCommand implements CommandExecutor {

    private final WebLauncherPlugin plugin;

    public WebItemCommand(WebLauncherPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command can only be used by a player in-game.");
            return true;
        }

        if (!player.hasPermission("weblauncher.use")) {
            player.sendMessage(Component.text("You do not have permission to use this command.", NamedTextColor.RED));
            return true;
        }

        player.getInventory().addItem(createWebLauncherItem());
        player.sendMessage(Component.text("You received the Web Launcher! Right-click to throw it.", NamedTextColor.GREEN));
        return true;
    }

    private ItemStack createWebLauncherItem() {
        ItemStack item = new ItemStack(Material.WHITE_DYE, 1);
        ItemMeta meta = item.getItemMeta();

        meta.displayName(
                Component.text("Web Launcher", NamedTextColor.WHITE)
                        .decoration(TextDecoration.ITALIC, false)
        );
        meta.lore(List.of(
                Component.text("Right-click to throw an egg.", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("Hits trap a player in cobwebs!", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false)
        ));

        // This is the tag the plugin checks for later - it's what makes this
        // particular White Dye "special" without needing any config file.
        meta.getPersistentDataContainer().set(plugin.getWebItemKey(), PersistentDataType.BYTE, (byte) 1);

        item.setItemMeta(meta);
        return item;
    }
}
