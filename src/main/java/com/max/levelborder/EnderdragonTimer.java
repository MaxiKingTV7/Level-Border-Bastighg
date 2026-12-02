package com.max.levelborder;

import org.bukkit.Bukkit;
import org.bukkit.entity.EnderDragon;
import org.bukkit.scheduler.BukkitRunnable;

public class EnderdragonTimer extends TimerTask {

    private boolean dragonSpawned = false;

    public EnderdragonTimer(LevelBorderPlugin plugin, int totalTimeSeconds) {
        super(plugin, "Enderdragon-Event", totalTimeSeconds);
    }

    @Override
    public void start() {
        super.start();
        plugin.getLogger().info("§d§lEnderdragon-Timer gestartet!");
    }

    @Override
    protected void onTimerFinish() {
        super.onTimerFinish();
        
        // Enderdragon spawnen falls noch nicht geschehen
        if (!dragonSpawned) {
            spawnEnderdragon();
            dragonSpawned = true;
            plugin.getLogger().info("§c§l§l⚠️ Enderdragon erscheint jetzt!");
            
            // Spieler benachrichtigen
            for (var player : Bukkit.getOnlinePlayers()) {
                player.sendMessage("§c§l⚠️ §7Der Enderdragon ist erschienen! Besiegt ihn, um zu gewinnen!");
            }
        } else {
            plugin.getLogger().info("§e§lEnderdragon-Event ist bereits ablaufen.");
        }
    }

    // Enderdragon an Zufallspunkt in der Border spawnen
    private void spawnEnderdragon() {
        // Welt holen
        var world = Bukkit.getWorlds().get(0);
        
        // Border-Radius holen (currentLevel + 1)
        int radius = plugin.getCurrentLevel() + 1;
        
        // Zufälligen Punkt innerhalb der Border suchen
        int randomX = (int) (Math.random() * radius * 2) - radius;
        int randomZ = (int) (Math.random() * radius * 2) - radius;
        
        // Auf Bodenhöhe (Y-Achse prüfen)
        var location = world.getHighestBlockAt(randomX, randomZ).getLocation();
        location.setY(location.getY() + 1); // Auf Boden stellen
        
        // Enderdragon spawnen
        EnderDragon dragon = world.spawnEntity(location, org.bukkit.entity.EntityType.ENDER_DRAGON);
        
        plugin.getLogger().info("§5§lEnderdragon §7am §fX: " + location.getX() + " §7Z: " + location.getZ() + " §7gespawned.");
    }
}