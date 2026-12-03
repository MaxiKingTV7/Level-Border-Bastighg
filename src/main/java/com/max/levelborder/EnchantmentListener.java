package com.max.levelborder;

import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.inventory.ItemStack;

/**
 * Listener für Verzauberungen.
 * Wenn ein Item verzaubert wird, sinkt das gemeinsame Level für alle.
 */
public class EnchantmentListener implements Listener {

    private final LevelBorderPlugin plugin;

    public EnchantmentListener(LevelBorderPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onEnchantItem(EnchantItemEvent event) {
        // Level um 1 verringern pro Verzauberung
        // Man könnte auch die Stärke der Verzauberung berücksichtigen
        plugin.decreaseLevel(1);
        
        // Message an alle Spieler senden
        String message = "§c§l[Level]§f §7Durch die Verzauberung sank das gemeinsame Level auf §e" 
                        + plugin.getCurrentLevel() + " §7.";
        
        for (var player : Bukkit.getOnlinePlayers()) {
            player.sendMessage(message);
        }
        
        // Optional: Log für Admin
        plugin.getLogger().info(message);
    }
}