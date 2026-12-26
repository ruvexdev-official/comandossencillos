package com.comandossencillos;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static com.comandossencillos.ComandosSencillos.error;
import static com.comandossencillos.ComandosSencillos.ok;

/** Homes y spawn. */
final class Casas {
    private final ComandosSencillos plugin;
    private final Teletransporte tp;

    Casas(ComandosSencillos plugin, Teletransporte tp) {
        this.plugin = plugin;
        this.tp = tp;
    }

    private static String base(Player p) { return "casas." + p.getUniqueId(); }

    private static String nombre(String[] args) {
        return args.length == 0 ? "casa" : args[0].toLowerCase(Locale.ROOT);
    }

    private static boolean valido(String nombre) { return nombre.matches("[a-z0-9_-]{1,16}"); }

    List<String> nombres(Player p) {
        ConfigurationSection s = plugin.datos().getConfigurationSection(base(p));
        return s == null ? new ArrayList<>() : new ArrayList<>(s.getKeys(false));
    }

    void fijar(Player p, String[] args) {
        String n = nombre(args);
        if (!valido(n)) {
            error(p, "Nombre no válido: usa letras, números, _ o - (máximo 16).");
            return;
        }
        int maximo = plugin.getConfig().getInt("maximo-casas", 3);
        List<String> actuales = nombres(p);
        if (!p.isOp() && !actuales.contains(n) && actuales.size() >= maximo) {
            error(p, "Has llegado al máximo de " + maximo + " casas. Borra una con /delhome.");
            return;
        }
        plugin.guardarLugar(base(p) + "." + n, p.getLocation());
        ok(p, "Casa '" + n + "' guardada.");
    }

    void ir(Player p, String[] args) {
        String n = nombre(args);
        List<String> actuales = nombres(p);
        if (args.length == 0 && actuales.size() == 1) n = actuales.get(0);
        Location l = valido(n) ? plugin.leerLugar(base(p) + "." + n) : null;
        if (l == null) {
            error(p, "No existe esa casa. Mira tus casas con /homes o crea una con /sethome.");
            return;
        }
        tp.ir(p, () -> l);
    }

    boolean borrar(Player p, String[] args) {
        if (args.length != 1) return false;
        String n = nombre(args);
        if (!nombres(p).contains(n)) {
            error(p, "No existe esa casa.");
        } else {
            plugin.datos().set(base(p) + "." + n, null);
            plugin.guardar();
            ok(p, "Casa '" + n + "' borrada.");
        }
        return true;
    }

    void listar(Player p) {
        List<String> n = nombres(p);
        if (n.isEmpty()) error(p, "No tienes casas. Usa /sethome.");
        else ok(p, "Tus casas: " + String.join(", ", n));
    }

    void spawn(Player p) {
        Location guardado = plugin.leerLugar("spawn");
        Location destino = guardado != null ? guardado : Bukkit.getWorlds().get(0).getSpawnLocation();
        tp.ir(p, () -> destino);
    }

    void fijarSpawn(Player p) {
        plugin.guardarLugar("spawn", p.getLocation());
        ok(p, "Spawn guardado.");
    }
}
