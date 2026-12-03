package com.max.levelborder;

import org.bukkit.Bukkit;
import org.bukkit.entity.EnderDragon;
import org.bukkit.scheduler.BukkitRunnable;

public class EnderdragonTimer extends BukkitRunnable {

    private final LevelBorderPlugin plugin;
    private boolean dragonSpawned = false;

    public EnderdragonTimer(LevelBorderPlugin plugin, int totalTimeSeconds) {
        this.plugin = plugin;
    }

    @Override
    public void run() {
        if (dragonSpawned) {
            cancel();
            return;
        }
        spawnEnderdragon();
        dragonSpawned = true;
        plugin.getLogger().info("§5§lEnderdragon-Event §7appear now!");
        for (var player : Bukkit.getOnlinePlayers()) {
            player.sendMessage("§5§l[Enderdragon] §7The Enderdragon has appeared! Defeat it to win!");
        }
    }

    // Timer starten
    public void start() {
        runTaskTimer(plugin, 0L, 20L);
    }

    private void spawnEnderdragon() {
        var world = Bukkit.getWorlds().get(0);
        int radius = plugin.getCurrentLevel() + 1;
        int randomX = (int) (Math.random() * radius * 2) - radius;
        int randomZ = (int) (Math.random() * radius * 2) - radius;
        var location = world.getHighestBlockAt(randomX, randomZ).getLocation();
        location.setY(location.getY() + 1);
        world.spawnEntity(location, org.bukkit.entity.EntityType.ENDER_DRAGON);
        plugin.getLogger().info("§5§lEnderdragon §7am §fX: " + location.getX() + " §7Z: " + location.getZ() + " §7gespawned.");
    }
}