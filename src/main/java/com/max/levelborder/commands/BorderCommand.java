package com.max.levelborder.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import com.max.levelborder.LevelBorderPlugin;

public class BorderCommand implements CommandExecutor {

    private final LevelBorderPlugin plugin;

    public BorderCommand(LevelBorderPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        int level = plugin.getCurrentLevel();
        int borderSize = level + 1;
        
        String message;
        if (sender instanceof Player) {
            Player player = (Player) sender;
            message = "§6§lBorder-Info §7für §f" + player.getName() + ":\n" +
                     "§7Aktuelles Level: §f" + level + "\n" +
                     "§7Border-Größe: §f" + borderSize + "×" + borderSize + " §7Blöcke\n" +
                     "§7Radius: §f" + borderSize + " §7Blöcke vom Spawn";
        } else {
            message = "§6§lBorder-Info:\n" +
                     "§7Aktuelles Level: §f" + level + "\n" +
                     "§7Border-Größe: §f" + borderSize + "×" + borderSize + " §7Blöcke";
        }
        
        sender.sendMessage(message);
        return true;
    }
}