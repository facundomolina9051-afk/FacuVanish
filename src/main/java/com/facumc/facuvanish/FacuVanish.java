package com.facumc.facuvanish;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class FacuVanish extends JavaPlugin implements CommandExecutor, Listener {

    private final Set<UUID> vanishedPlayers = new HashSet<>();

    @Override
    public void onEnable() {
        getCommand("facuvanich").setExecutor(this);
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("FacuVanish activado correctamente.");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("facuvanish.use")) {
            sender.sendMessage(color("&cNo tienes permiso para usar este comando."));
            return true;
        }

        Player target;
        if (args.length == 0) {
            if (!(sender instanceof Player)) {
                sender.sendMessage(color("&cUsa /facuvanich <jugador> desde la consola."));
                return true;
            }
            target = (Player) sender;
        } else {
            target = Bukkit.getPlayerExact(args[0]);
            if (target == null) {
                sender.sendMessage(color("&cEse jugador no esta conectado."));
                return true;
            }
        }

        boolean nowVanished = !vanishedPlayers.contains(target.getUniqueId());
        setVanish(target, nowVanished);

        if (nowVanished) {
            target.sendMessage(color("&a&lVANISH &8» &fAhora eres &ainvisible &fpara los demas."));
            if (!sender.equals(target)) {
                sender.sendMessage(color("&a&lVANISH &8» &fActivaste el vanish para &e" + target.getName() + "&f."));
            }
        } else {
            target.sendMessage(color("&c&lVANISH &8» &fAhora eres &cvisible &fde nuevo."));
            if (!sender.equals(target)) {
                sender.sendMessage(color("&c&lVANISH &8» &fDesactivaste el vanish para &e" + target.getName() + "&f."));
            }
        }

        return true;
    }

    private void setVanish(Player player, boolean state) {
        if (state) {
            vanishedPlayers.add(player.getUniqueId());
            for (Player online : Bukkit.getOnlinePlayers()) {
                if (!online.equals(player) && !online.hasPermission("facuvanish.see")) {
                    online.hidePlayer(this, player);
                }
            }
        } else {
            vanishedPlayers.remove(player.getUniqueId());
            for (Player online : Bukkit.getOnlinePlayers()) {
                online.showPlayer(this, player);
            }
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player joining = event.getPlayer();
        if (joining.hasPermission("facuvanish.see")) {
            return;
        }
        for (UUID uuid : vanishedPlayers) {
            Player vanished = Bukkit.getPlayer(uuid);
            if (vanished != null && vanished.isOnline()) {
                joining.hidePlayer(this, vanished);
            }
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        vanishedPlayers.remove(event.getPlayer().getUniqueId());
    }

    private String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }
}
