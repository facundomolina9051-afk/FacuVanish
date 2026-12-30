package com.facumc.facuvanish;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class VanishCommand implements CommandExecutor {

    private final FacuVanish plugin;

    public VanishCommand(FacuVanish plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("facuvanish.reload")) {
                sender.sendMessage(plugin.getMsg("sin-permiso"));
                return true;
            }
            plugin.reloadConfig();
            sender.sendMessage(plugin.getMsg("recargado"));
            return true;
        }

        if (!sender.hasPermission("facuvanish.use")) {
            sender.sendMessage(plugin.getMsg("sin-permiso"));
            return true;
        }

        Player target;
        if (args.length == 0) {
            if (!(sender instanceof Player)) {
                sender.sendMessage(plugin.getMsg("solo-jugadores"));
                return true;
            }
            target = (Player) sender;
        } else {
            target = Bukkit.getPlayerExact(args[0]);
            if (target == null) {
                sender.sendMessage(plugin.getMsg("jugador-no-conectado"));
                return true;
            }
        }

        boolean nowVanished = !plugin.isVanished(target.getUniqueId());
        plugin.setVanish(target, nowVanished);

        if (nowVanished) {
            target.sendMessage(plugin.getMsg("activado"));
            if (!sender.equals(target)) {
                sender.sendMessage(plugin.getMsg("activado-otro").replace("%player%", target.getName()));
            }
        } else {
            target.sendMessage(plugin.getMsg("desactivado"));
            if (!sender.equals(target)) {
                sender.sendMessage(plugin.getMsg("desactivado-otro").replace("%player%", target.getName()));
            }
        }

        return true;
    }
}
