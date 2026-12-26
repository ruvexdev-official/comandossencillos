package com.comandossencillos;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import static com.comandossencillos.ComandosSencillos.error;
import static com.comandossencillos.ComandosSencillos.ok;

final class Tpa implements Listener {
    private record Solicitud(UUID destinatario, boolean aqui, long caduca) {
        boolean vigente() { return System.currentTimeMillis() < caduca; }
    }

    private final ComandosSencillos plugin;
    private final Teletransporte tp;
    private final Bandos bandos;
    /** Una solicitud saliente por jugador (clave = quien la envía). */
    private final Map<UUID, Solicitud> solicitudes = new LinkedHashMap<>();

    Tpa(ComandosSencillos plugin, Teletransporte tp, Bandos bandos) {
        this.plugin = plugin;
        this.tp = tp;
        this.bandos = bandos;
    }

    boolean pedir(Player yo, String[] args, boolean aqui) {
        if (args.length != 1) return false;
        Player otro = Bukkit.getPlayerExact(args[0]);
        if (otro == null || !yo.canSee(otro)) {
            error(yo, "Ese jugador no está conectado.");
        } else if (otro.equals(yo)) {
            error(yo, "No puedes enviarte una solicitud a ti mismo.");
        } else if (plugin.datos().getBoolean("bloqueo." + otro.getUniqueId()) && !yo.isOp()) {
            error(yo, otro.getName() + " no acepta solicitudes.");
        } else if (!aqui && bandos.mismoBando(yo.getUniqueId(), otro.getUniqueId())) {
            solicitudes.remove(yo.getUniqueId());
            ok(yo, "Sois del mismo bando: vas hacia " + otro.getName() + ".");
            ok(otro, yo.getName() + ", de tu bando, se está teletransportando hacia ti.");
            UUID destino = otro.getUniqueId();
            tp.ir(yo, () -> {
                Player p = Bukkit.getPlayer(destino);
                return p == null ? null : p.getLocation();
            });
        } else {
            boolean mismo = bandos.mismoBando(yo.getUniqueId(), otro.getUniqueId());
            if (!mismo && bandos.ficha(yo.getUniqueId()) != null) {
                aviso(yo, otro.getName() + " no pertenece a tu bando.");
            }
            if (!mismo && bandos.ficha(otro.getUniqueId()) != null) {
                aviso(otro, "¡Cuidado! " + yo.getName() + " no pertenece a tu bando.");
            }
            int segundos = plugin.getConfig().getInt("caducidad-tpa", 60);
            // Se quita primero para que la nueva quede al final (la más reciente).
            solicitudes.remove(yo.getUniqueId());
            solicitudes.put(yo.getUniqueId(), new Solicitud(otro.getUniqueId(), aqui,
                    System.currentTimeMillis() + segundos * 1000L));
            ok(yo, "Solicitud enviada a " + otro.getName() + ". Usa /tpacancel para anularla.");
            otro.sendMessage(Component.text(yo.getName()
                    + (aqui ? " quiere que vayas hasta él. " : " quiere teletransportarse hasta ti. "),
                    NamedTextColor.YELLOW)
                    .append(Component.text("[Aceptar] ", NamedTextColor.GREEN)
                            .clickEvent(ClickEvent.runCommand("/tpaccept " + yo.getName())))
                    .append(Component.text("[Rechazar]", NamedTextColor.RED)
                            .clickEvent(ClickEvent.runCommand("/tpdeny " + yo.getName()))));
        }
        return true;
    }

    private static void aviso(Player p, String texto) {
        p.sendMessage(Component.text("⚠ " + texto, NamedTextColor.GOLD));
    }

    void responder(Player yo, String[] args, boolean aceptar) {
        solicitudes.values().removeIf(s -> !s.vigente());
        Player quien = null;
        Solicitud elegida = null;
        for (var entrada : solicitudes.entrySet()) {
            if (!entrada.getValue().destinatario().equals(yo.getUniqueId())) continue;
            Player p = Bukkit.getPlayer(entrada.getKey());
            if (p == null || (args.length > 0 && !p.getName().equalsIgnoreCase(args[0]))) continue;
            quien = p;
            elegida = entrada.getValue();
        }
        if (quien == null) {
            error(yo, "No tienes solicitudes pendientes.");
            return;
        }
        solicitudes.remove(quien.getUniqueId());
        if (!aceptar) {
            ok(yo, "Solicitud rechazada.");
            error(quien, yo.getName() + " ha rechazado tu solicitud.");
            return;
        }
        if (!plugin.activo(elegida.aqui() ? "tpahere" : "tpa")) {
            error(yo, "Ese tipo de teletransporte está desactivado.");
            return;
        }
        ok(yo, "Solicitud aceptada.");
        ok(quien, yo.getName() + " ha aceptado tu solicitud.");
        Player viaja = elegida.aqui() ? yo : quien;
        UUID ancla = (elegida.aqui() ? quien : yo).getUniqueId();
        tp.ir(viaja, () -> {
            Player p = Bukkit.getPlayer(ancla);
            return p == null ? null : p.getLocation();
        });
    }

    void cancelar(Player yo) {
        Solicitud s = solicitudes.remove(yo.getUniqueId());
        if (s == null || !s.vigente()) error(yo, "No tienes ninguna solicitud enviada.");
        else ok(yo, "Solicitud cancelada.");
    }

    void alternarBloqueo(Player yo) {
        String ruta = "bloqueo." + yo.getUniqueId();
        boolean bloquear = !plugin.datos().getBoolean(ruta);
        plugin.datos().set(ruta, bloquear);
        plugin.guardar();
        ok(yo, bloquear ? "Ya no recibirás solicitudes de TPA." : "Vuelves a recibir solicitudes de TPA.");
    }

    @EventHandler
    public void alSalir(PlayerQuitEvent e) {
        UUID id = e.getPlayer().getUniqueId();
        solicitudes.remove(id);
        solicitudes.values().removeIf(s -> s.destinatario().equals(id));
    }
}
