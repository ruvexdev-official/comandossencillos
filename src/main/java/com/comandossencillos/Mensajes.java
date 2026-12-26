package com.comandossencillos;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static com.comandossencillos.ComandosSencillos.error;

final class Mensajes implements Listener {
    private static final UUID CONSOLA = new UUID(0, 0);
    private final Map<UUID, UUID> ultimo = new HashMap<>();

    boolean enviar(CommandSender de, String[] args) {
        if (args.length < 2) {
            error(de, "Uso: /msg <jugador> <mensaje>");
            return true;
        }
        Player para = Bukkit.getPlayerExact(args[0]);
        if (para == null || (de instanceof Player p && !p.canSee(para))) {
            error(de, "Ese jugador no está conectado.");
            return true;
        }
        entregar(de, para, String.join(" ", Arrays.copyOfRange(args, 1, args.length)));
        return true;
    }

    boolean responder(CommandSender de, String[] args) {
        if (args.length == 0) {
            error(de, "Uso: /r <mensaje>");
            return true;
        }
        UUID id = ultimo.get(id(de));
        CommandSender para = null;
        if (CONSOLA.equals(id)) para = Bukkit.getConsoleSender();
        else if (id != null) para = Bukkit.getPlayer(id);
        if (para == null) error(de, "No tienes a nadie a quien responder.");
        else entregar(de, para, String.join(" ", args));
        return true;
    }

    private void entregar(CommandSender de, CommandSender para, String texto) {
        de.sendMessage(formato("Tú → " + para.getName(), texto));
        para.sendMessage(formato(de.getName() + " → Tú", texto));
        ultimo.put(id(de), id(para));
        ultimo.put(id(para), id(de));
    }

    private static UUID id(CommandSender s) {
        return s instanceof Player p ? p.getUniqueId() : CONSOLA;
    }

    // El texto se añade sin interpretar, así nadie puede colar formato.
    private static Component formato(String cabecera, String texto) {
        return Component.text("[" + cabecera + "] ", NamedTextColor.LIGHT_PURPLE)
                .append(Component.text(texto, NamedTextColor.WHITE));
    }

    @EventHandler
    public void alSalir(PlayerQuitEvent e) {
        ultimo.remove(e.getPlayer().getUniqueId());
    }
}
