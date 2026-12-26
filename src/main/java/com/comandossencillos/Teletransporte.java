package com.comandossencillos;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

/** Teletransporte con espera: se cancela si el jugador se mueve o recibe daño. */
final class Teletransporte implements Listener {
    private final ComandosSencillos plugin;
    private final Map<UUID, BukkitTask> esperando = new HashMap<>();
    private final Map<UUID, Location> anterior = new HashMap<>();

    Teletransporte(ComandosSencillos plugin) { this.plugin = plugin; }

    void ir(Player p, Supplier<Location> destino) {
        cancelar(p, null);
        int segundos = p.isOp() ? 0 : plugin.getConfig().getInt("espera-teletransporte", 3);
        if (segundos <= 0) {
            mover(p, destino.get());
            return;
        }
        ComandosSencillos.ok(p, "Teletransporte en " + segundos + " s. No te muevas.");
        esperando.put(p.getUniqueId(), plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            esperando.remove(p.getUniqueId());
            mover(p, destino.get());
        }, segundos * 20L));
    }

    private void mover(Player p, Location destino) {
        if (destino == null) {
            ComandosSencillos.error(p, "El destino ya no está disponible.");
            return;
        }
        Location desde = p.getLocation();
        p.teleportAsync(destino).thenAccept(hecho -> {
            if (hecho) {
                anterior.put(p.getUniqueId(), desde);
                ComandosSencillos.ok(p, "¡Teletransportado!");
            } else {
                ComandosSencillos.error(p, "No se pudo completar el teletransporte.");
            }
        });
    }

    void volver(Player p) {
        Location l = anterior.get(p.getUniqueId());
        if (l == null) ComandosSencillos.error(p, "No tienes ninguna posición anterior.");
        else ir(p, () -> l);
    }

    private void cancelar(Player p, String motivo) {
        BukkitTask tarea = esperando.remove(p.getUniqueId());
        if (tarea == null) return;
        tarea.cancel();
        if (motivo != null) ComandosSencillos.error(p, motivo);
    }

    @EventHandler(ignoreCancelled = true)
    public void alMoverse(PlayerMoveEvent e) {
        if (e.hasChangedBlock()) cancelar(e.getPlayer(), "Teletransporte cancelado: te has movido.");
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void alRecibirDano(EntityDamageEvent e) {
        if (e.getEntity() instanceof Player p) cancelar(p, "Teletransporte cancelado: has recibido daño.");
    }

    @EventHandler
    public void alMorir(PlayerDeathEvent e) {
        cancelar(e.getEntity(), null);
        anterior.put(e.getEntity().getUniqueId(), e.getEntity().getLocation());
    }

    @EventHandler
    public void alSalir(PlayerQuitEvent e) {
        cancelar(e.getPlayer(), null);
        anterior.remove(e.getPlayer().getUniqueId());
    }
}
