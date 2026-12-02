package com.max.levelborder;

import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ExperienceOrbPickupEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class LevelBorderPlugin extends JavaPlugin implements Listener {

    // Shared level for all players
    private int currentLevel = 0;
    // Border management
    private boolean borderInitialized = false;

    // Timer-Instanz für Enderdragon
    private EnderdragonTimer enderdragonTimer;

    // Timer-Instanz für Wither
    private WitherTimer witherTimer;

    // Enchantment-Handler
    private EnchantmentListener enchantmentListener;

    // Temporary ban system: Spieler-UID -> Verfallszeit (in Millis)
    private final Map<UUID, Long> tempBans = new HashMap<>();

    // Prefix für alle Messages
    private final String prefix = "§6§l[LevelBorder]§7 ";

    @Override
    public void onEnable() {
        // Events registrieren
        getServer().getPluginManager().registerEvents(this, this);

        // Enchantment Listener registrieren
        enchantmentListener = new EnchantmentListener(this);
        getServer().getPluginManager().registerEvents(enchantmentListener, this);

        // Timers initialisieren (aber nicht sofort starten)
        enderdragonTimer = new EnderdragonTimer(this, 600); // 600 Sekunden = 10 Min
        witherTimer = new WitherTimer(this, 900); // 900 Sekunden = 15 Min

        // Config laden
        saveDefaultConfig();

        getLogger().info(prefix + "§aLevelBorder-Plugin aktiviert! §7Version 1.0");
        getLogger().info(prefix + "§7Prinzip: Gemeinsames Level & Border für alle Spieler.");
        getLogger().info(prefix + "§7Timer: Enderdragon in 10 Min, Wither in 15 Min (standardmäßig).");
        getLogger().info(prefix + "§7Befehle: /setlevel, /border, /startenderdragon, /startwither");
    }

    @Override
    public void onDisable() {
        // Timers stoppen beim Deaktivieren
        if (enderdragonTimer != null) enderdragonTimer.cancelTimer();
        if (witherTimer != null) witherTimer.cancelTimer();

        getLogger().info(prefix + "§cLevelBorder-Plugin deaktiviert.");
    }

    // --- Getter & Setter ---

    public int getCurrentLevel() {
        return currentLevel;
    }

    public void setCurrentLevel(int newLevel) {
        this.currentLevel = newLevel;
        broadcastLevelToAll();
        updateBorderSize();
        sendMessage("§eLevel §7auf §f" + currentLevel + " §7gesetzt. Border: " + (currentLevel + 1) + "×" + (currentLevel + 1));
    }

    // --- Level ändern ---

    private void increaseLevel(int amount) {
        currentLevel += amount;
        broadcastLevelToAll();
        updateBorderSize();
        sendMessage("§eLevel §7erhöht: §f" + currentLevel);
    }

    public void decreaseLevel(int amount) {
        if (currentLevel >= amount) {
            currentLevel -= amount;
            broadcastLevelToAll();
            updateBorderSize();
            sendMessage("§cLevel §7verringert: §f" + currentLevel);
        }
    }

    // --- Broadcast-Methoden ---

    private void broadcastLevelToAll() {
        String levelMessage = prefix + "§6§lLevel: §f" + currentLevel + " §7(§fBorder: " + (currentLevel + 1) + "×" + (currentLevel + 1) + "§7)";
        for (Player p : Bukkit.getOnlinePlayers()) {
            p.sendMessage(levelMessage);
        }
    }

    private void updateBorderSize() {
        Bukkit.getWorlds().get(0).setSpawnRadius(currentLevel + 1);
    }

    // --- Helper: Message senden (färbt automatisch) ---

    private void sendMessage(String message) {
        for (Player p : Bukkit.getOnlinePlayers()) {
            p.sendMessage(message);
        }
    }

    // Helper: Formatierte Broadcast-Methode
    protected void broadcast(String message) {
        for (Player p : Bukkit.getOnlinePlayers()) {
            p.sendMessage(message);
        }
        getLogger().info(message);
    }

    // --- Events ---

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        sendMessage(prefix + "§aWillkommen zurück, §f" + player.getName() + "!");

        // Prüfen, ob Spieler temporär gebannt ist
        checkTempBan(player);

        // Level-Nachricht senden
        broadcastLevelToAll();

        // Border-Effekt beim Beitreten (einfache Partikel)
        spawnBorderParticles(player);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        sendMessage(prefix + "§7" + player.getName() + " §7hat die Server verlassen.");
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        // Custom Death Message
        Player player = event.getEntity();
        event.setDeathMessage(prefix + "§c" + player.getName() + " §7ist gestorben.");
        
        // Optional: Level verringern beim Tod (deaktiviert nach Regeln, kann aber aktiviert werden)
        // decreaseLevel(1);
    }

    @EventHandler
    public void onXpOrbPickup(ExperienceOrbPickupEvent event) {
        if (event.getEntity() instanceof Player) {
            Player picker = (Player) event.getEntity();
            increaseLevel(1);
        }
    }

    // --- Temp-Ban System ---

    /**
     * Prüft, ob ein Spieler temporär gebannt ist und setzt ihn raus falls nötig
     */
    private void checkTempBan(Player player) {
        UUID uuid = player.getUniqueId();
        if (tempBans.containsKey(uuid)) {
            long expireTime = tempBans.get(uuid);
            long now = System.currentTimeMillis();

            if (now >= expireTime) {
                // Timer abgelaufen, Ban entfernen
                tempBans.remove(uuid);
                sendMessage(prefix + "§e" + player.getName() + " §7ist entbannt worden (Timer abgelaufen).");
            } else {
                // Noch gebannt - Spieler kicken
                long remaining = (expireTime - now) / 1000; // in Sekunden
                player.kickPlayer(prefix + "§cDu bist temporär gebannt! §7Noch übrig: §f" + remaining + " §7Sek.");
                sendMessage(prefix + "§c" + player.getName() + " §7wird temporär gebannt gehalten.");
            }
        }
    }

    /**
     * Spieler für eine bestimmte Dauer temporär bannen (in Sekunden)
     */
    public void tempBanPlayer(Player player, int seconds) {
        UUID uuid = player.getUniqueId();
        long expireTime = System.currentTimeMillis() + (seconds * 1000L);
        tempBans.put(uuid, expireTime);

        player.kickPlayer(prefix + "§cDu wurdest temporär gebannt! §7Dauer: §f" + seconds + " §7Sek.");
        sendMessage(prefix + "§c" + player.getName() + " §wurde für §f" + seconds + " §7Sek. temporär gebannt.");

        // Auto-entban nach Ablauf
        new BukkitRunnable() {
            @Override
            public void run() {
                tempBans.remove(uuid);
                sendMessage(prefix + "§e" + player.getName() + " §7ist nun entbannt (Timer abgelaufen).");
            }
        }.runTaskLater(plugin, seconds * 20L); // 20 Ticks = 1 Sekunde
    }

    // --- Border-Partikel beim Beitreten ---

    private void spawnBorderParticles(Player player) {
        int radius = currentLevel + 1;
        // Partikel am Border-Rand spawnen
        for (int i = 0; i < 10; i++) {
            double angle = Math.toRadians(i * 36);
            double x = Math.cos(angle) * radius;
            double z = Math.sin(angle) * radius;
            player.spawnParticle(Particle.VILLAGER_HAPPY, 
                Bukkit.getWorlds().get(0).getSpawnLocation().getX() + x, 
                Bukkit.getWorlds().get(0).getSpawnLocation().getY(), 
                Bukkit.getWorlds().get(0).getSpawnLocation().getZ() + z, 
                0, 0, 0, 0, 1);
        }
    }

    // --- Command Handling ---

    @Override
    public boolean onCommand(CommandSender sender, org.bukkit.command.Command command, String label, String[] args) {
        String senderName = sender.getName();

        // Gamemode command: /gms-c-a-sp interpretiert als gamemode Befehle
        if (command.getName().equalsIgnoreCase("gms")) {
            if (args.length < 1) {
                sender.sendMessage(prefix + "§7Verwendung: §f/gamemode <overall|survival|creative|spectator> [spieler]");
                return true;
            }

            String mode = args[0].toLowerCase();
            Player target = sender instanceof Player ? (Player) sender : null;

            // Wenn zweite Angabe, ist es ein anderer Spieler
            if (args.length >= 2) {
                target = getPlayer(args[1]);
                if (target == null) {
                    sender.sendMessage(prefix + "§cSpieler nicht gefunden!");
                    return true;
                }
            }

            switch (mode) {
                case "overall":
                case "o":
                    if (target != null) {
                        target.setGameMode(org.bukkit.GameMode.SURVIVAL);
                        sendMessage(prefix + "§e" + target.getName() + " §7auf §fSurvival §7gesetzt.");
                    }
                    break;
                case "creative":
                case "c":
                    if (target != null) {
                        target.setGameMode(org.bukkit.GameMode.CREATIVE);
                        sendMessage(prefix + "§e" + target.getName() + " §7auf §fCreative §7gesetzt.");
                    }
                    break;
                case "spectator":
                case "s":
                    if (target != null) {
                        target.setGameMode(org.bukkit.GameMode.SPECTATOR);
                        sendMessage(prefix + "§e" + target.getName() + " §7auf §fSpectator §7gesetzt.");
                    }
                    break;
                default:
                    sender.sendMessage(prefix + "§cUnbekannter Modus! Nutze: overall, creative, survival, spectator");
            }
            return true;
        }

        // /heal Befehl
        if (command.getName().equalsIgnoreCase("heal")) {
            if (sender instanceof Player) {
                Player player = (Player) sender;
                player.setHealth(player.getMaxHealth());
                player.setFoodLevel(20);
                player.setFireTicks(0);
                sendMessage(prefix + "§eDein Level & Gesundheit wurde geheilt!");
                
                // Experience oderbs spawnen als visuelle Effekte
                player.getWorld().spawnParticle(Particle.EXPLODE, player.getLocation(), 10);
            } else {
                sender.sendMessage(prefix + "§cNur Spieler können geheilt werden!");
            }
            return true;
        }

        // /day Befehl
        if (command.getName().equalsIgnoreCase("day")) {
            Bukkit.getWorlds().get(0).setTime(1000); // Mittag
            sendMessage(prefix + "§dDie Zeit wurde auf §fTag §7gesetzt (1000).");
            return true;
        }

        // /night Befehl
        if (command.getName().equalsIgnoreCase("night")) {
            Bukkit.getWorlds().get(0).setTime(13000); // Nacht
            sendMessage(prefix + "§5Die Zeit wurde auf §fNight §7gesetzt (13000).");
            return true;
        }

        // /setlevel Befehl (bereits vorhanden, aber hier nochmal zur Sicherheit)
        if (command.getName().equalsIgnoreCase("setlevel")) {
            if (args.length < 1) {
                sender.sendMessage(prefix + "§7Verwendung: §f/setlevel <level>");
                return true;
            }

            try {
                int level = Integer.parseInt(args[0]);
                if (level < 0) {
                    sender.sendMessage(prefix + "§cLevel muss positiv sein!");
                    return true;
                }
                setCurrentLevel(level);
                sender.sendMessage(prefix + "§aLevel auf §f" + level + " §7gesetzt. Border automatisch angepasst.");
            } catch (NumberFormatException e) {
                sender.sendMessage(prefix + "§cUngültige Zahl! Nutze: §f/setlevel <level>");
            }
            return true;
        }

        // /border Befehl
        if (command.getName().equalsIgnoreCase("border")) {
            int level = getCurrentLevel();
            int borderSize = level + 1;
            String info = prefix + "§6§lBorder-Info:\n" +
                         "§7Aktuelles Level: §f" + level + "\n" +
                         "§7Border-Größe: §f" + borderSize + "×" + borderSize + " §7Blöcke";
            sender.sendMessage(info);
            return true;
        }

        // /startenderdragon Befehl
        if (command.getName().equalsIgnoreCase("startenderdragon")) {
            startEnderdragonTimer();
            sender.sendMessage(prefix + "§eEnderdragon-Timer gestartet! (§f10 Min§7)");
            return true;
        }

        // /startwither Befehl
        if (command.getName().equalsIgnoreCase("startwither")) {
            startWitherTimer();
            sender.sendMessage(prefix + "§5Wither-Timer gestartet! (§f15 Min§7)");
            return true;
        }

        return false;
    }

    // Helper-Methole zum Finden eines Spielers
    private Player getPlayer(String name) {
        Player player = Bukkit.getPlayerExact(name);
        if (player != null) return player;
        // Fallback: Suche nach Teilnamen
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (p.getName().toLowerCase().contains(name.toLowerCase())) {
                return p;
            }
        }
        return null;
    }

    // Plugin-Referenz für Spätere Nutzung
    public JavaPlugin getPlugin() {
        return this;
    }
}