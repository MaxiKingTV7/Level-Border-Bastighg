package com.max.levelborder;

import org.bukkit.Bukkit;
import org.bukkit.entity.Wither;
import org.bukkit.scheduler.BukkitRunnable;

public class WitherTimer extends TimerTask {

    private boolean witherSpawned = false;

    public WitherTimer(LevelBorderPlugin plugin, int totalTimeSeconds) {
        super(plugin, "Wither-Event", totalTimeSeconds);
    }

    @Override
    public void start() {
        super.start();
        plugin.getLogger().info("§5§lWither-Timer gestartet!");
    }

    @Override
    protected void onTimerFinish() {
        super.onTimerFinish();
        
        if (!witherSpawned) {
            spawnWither();
            witherSpawned = true;
            plugin.getLogger().info("§c§lWither erscheint jetzt!");
            
            // Spieler benachrichtigen
            for (var player : Bukkit.getOnlinePlayers()) {
                player.sendMessage("§5§l[Wither] §7Der Wither ist erschienen! Besiegt ihn, um zu gewinnen!");
            }
        } else {
            plugin.getLogger().info("§e§lWither-Event ist bereits ablaufen.");
        }
    }

    // Wither an zufälliger Position innerhalb der Border spawnen
    private void spawnWither() {
        var world = Bukkit.getWorlds().get(0);
        int radius = plugin.getCurrentLevel() + 1;
        
        int randomX = (int) (Math.random() * radius * 2) - radius;
        int randomZ = (int) (Math.random() * radius * 2) - radius;
        
        var location = world.getHighestBlockAt(randomX, randomZ).getLocation();
        location.setY(location.getY() + 1);
        
        Wither wither = world.spawnEntity(location, org.bukkit.entity.EntityType.WITHER);
        
        plugin.getLogger().info("§5§lWither §7am §fX: " + location.getX() + " §7Z: " + location.getZ() + " §7gespawned.");
    }
}