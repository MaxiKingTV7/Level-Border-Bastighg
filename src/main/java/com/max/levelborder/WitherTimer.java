package com.max.levelborder;

import org.bukkit.Bukkit;
import org.bukkit.entity.Wither;
import org.bukkit.scheduler.BukkitRunnable;

public class WitherTimer extends BukkitRunnable {

    private final LevelBorderPlugin plugin;
    private boolean witherSpawned = false;

    public WitherTimer(LevelBorderPlugin plugin, int totalTimeSeconds) {
        this.plugin = plugin;
    }

    @Override
    public void run() {
        if (witherSpawned) {
            cancel();
            return;
        }
        spawnWither();
        witherSpawned = true;
        plugin.getLogger().info("§5§lWither-Event §7appear now!");
        for (var player : Bukkit.getOnlinePlayers()) {
            player.sendMessage("§5§l[Wither] §7The Wither has appeared! Defeat it to win!");
        }
    }

    // Timer starten
    public void start() {
        runTaskTimer(plugin, 0L, 20L);
    }

    private void spawnWither() {
        var world = Bukkit.getWorlds().get(0);
        int radius = plugin.getCurrentLevel() + 1;
        int randomX = (int) (Math.random() * radius * 2) - radius;
        int randomZ = (int) (Math.random() * radius * 2) - radius;
        var location = world.getHighestBlockAt(randomX, randomZ).getLocation();
        location.setY(location.getY() + 1);
        world.spawnEntity(location, org.bukkit.entity.EntityType.WITHER);
        plugin.getLogger().info("§5§lWither §7am §fX: " + location.getX() + " §7Z: " + location.getZ() + " §7gespawned.");
    }
}