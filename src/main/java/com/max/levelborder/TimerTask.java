package com.max.levelborder;

import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitRunnable;

public class TimerTask extends BukkitRunnable {

    protected final LevelBorderPlugin plugin;
    private int timeLeft;
    private final int totalTime; // in seconds
    private final String timerName;
    private boolean running = false;

    public TimerTask(LevelBorderPlugin plugin, String timerName, int totalTimeSeconds) {
        this.plugin = plugin;
        this.timerName = timerName;
        this.totalTime = totalTimeSeconds;
        this.timeLeft = totalTimeSeconds;
    }

    // Start den Timer
    public void start() {
        if (running) return;
        running = true;
        timeLeft = totalTime;
        runTaskTimer(plugin, 0L, 20L); // Alle 1 Sekunde (20 Ticks)
        plugin.getLogger().info("§e§lTimer gestartet: §f" + timerName + " §7(§f" + totalTime + "§7 Sek.)");
    }

    // Timer abbrechen
    public void cancelTimer() {
        running = false;
        cancel();
        plugin.getLogger().info("§c§lTimer gestoppt: §f" + timerName);
    }

    @Override
    public void run() {
        if (timeLeft <= 0) {
            onTimerFinish();
            cancelTimer();
            return;
        }

        timeLeft--;
        broadcastTimerUpdate();

        // Alle 10 Sekunden Log für Debugging
        if (timeLeft % 60 == 0) {
            plugin.getLogger().info("§6§lTimer: §f" + timerName + " §7Noch §f" + (timeLeft/60) + " min §7übrig.");
        }
    }

    // Wird aufgerufen wenn Timer fertig ist
    protected void onTimerFinish() {
        plugin.getLogger().info("§c§lTimer abgelaufen!: §f" + timerName);
        cancel();
        // Hier kann man Aktionen beim Ablauf hinzufügen
        // z.B. "Enderdragon erscheint in 5 Minuten" etc.
    }

    // Update für alle Spieler broadcasten
    private void broadcastTimerUpdate() {
        String timeString = formatTime(timeLeft);
        String message = "§6§l[§fTimer§6]§f " + timerName + " §7: §e" + timeString;
        
        for (var player : Bukkit.getOnlinePlayers()) {
            player.sendMessage(message);
        }
    }

    // Zeit in lesbare Form bringen
    private String formatTime(int seconds) {
        int minutes = seconds / 60;
        int secs = seconds % 60;
        if (minutes > 0) {
            return minutes + " min " + secs + " Sek.";
        }
        return secs + " Sek.";
    }

    // Getter für verbleibende Zeit
    public int getTimeLeft() {
        return timeLeft;
    }

    // Setze neue Zeit (kann während des Laufs genutzt werden)
    public void setTime(int newSeconds) {
        this.timeLeft = newSeconds;
    }
}