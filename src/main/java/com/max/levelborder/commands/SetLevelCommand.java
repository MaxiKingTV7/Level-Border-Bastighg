package com.max.levelborder.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import com.max.levelborder.LevelBorderPlugin;

public class SetLevelCommand implements CommandExecutor {

    private final LevelBorderPlugin plugin;

    public SetLevelCommand(LevelBorderPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length < 1) {
            sender.sendMessage("§7Verwendung: §f/setlevel <level>");
            return true;
        }

        try {
            int level = Integer.parseInt(args[0]);
            if (level < 0) {
                sender.sendMessage("§cLevel muss eine positive Zahl sein!");
                return true;
            }

            // Setze das Level für alle Spieler
            plugin.setCurrentLevel(level);
            sender.sendMessage("§a§lErfolg! §7Das gemeinsame Level wurde auf §f" + level + " §7gesetzt.");
            sender.sendMessage("§7Der Border wurde automatisch auf §f" + (level + 1) + "×" + (level + 1) + " §7Blöcke angepasst.");
            return true;
        } catch (NumberFormatException e) {
            sender.sendMessage("§cUngültige Zahl! Nutze: §f/setlevel <level>");
            return true;
        }
    }
}