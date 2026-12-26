package com.comandossencillos;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerCommandSendEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class ComandosSencillos extends JavaPlugin implements TabExecutor, Listener {
    private static final Set<String> CHOCAN_CON_VANILLA = Set.of("msg", "tell", "w");

    private File archivo;
    private YamlConfiguration datos;
    private Teletransporte teletransporte;
    private Tpa tpa;
    private Mensajes mensajes;
    private Casas casas;
    private MenuGestion menu;
    private Bandos bandos;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        archivo = new File(getDataFolder(), "datos.yml");
        datos = YamlConfiguration.loadConfiguration(archivo);

        teletransporte = new Teletransporte(this);
        bandos = new Bandos(this, teletransporte);
        tpa = new Tpa(this, teletransporte, bandos);
        mensajes = new Mensajes();
        casas = new Casas(this, teletransporte);
        menu = new MenuGestion(this);
        bandos.refrescar();
        if (getServer().getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new Placeholders(bandos).register();
        }

        for (String nombre : getDescription().getCommands().keySet()) {
            getCommand(nombre).setExecutor(this);
            getCommand(nombre).setTabCompleter(this);
        }
        for (Listener l : new Listener[]{this, teletransporte, tpa, mensajes, menu, bandos}) {
            getServer().getPluginManager().registerEvents(l, this);
        }
    }

    public YamlConfiguration datos() { return datos; }

    public void guardar() {
        try {
            datos.save(archivo);
        } catch (IOException e) {
            getLogger().severe("No se pudo guardar datos.yml: " + e.getMessage());
        }
    }

    /** Nombre del interruptor del menú que controla cada comando. */
    private static String funcion(String comando) {
        return switch (comando) {
            case "tell", "w" -> "msg";
            case "homes" -> "home";
            case "setbase", "delbase" -> "base";
            default -> comando;
        };
    }

    public boolean activo(String comando) {
        return datos.getBoolean("activos." + funcion(comando), true);
    }

    public void alternar(String funcion) {
        datos.set("activos." + funcion, !activo(funcion));
        guardar();
        Bukkit.getOnlinePlayers().forEach(Player::updateCommands);
    }

    public static void error(CommandSender s, String texto) {
        s.sendMessage(Component.text(texto, NamedTextColor.RED));
    }

    public static void ok(CommandSender s, String texto) {
        s.sendMessage(Component.text(texto, NamedTextColor.GREEN));
    }

    public void guardarLugar(String ruta, Location l) {
        datos.set(ruta + ".mundo", l.getWorld().getName());
        datos.set(ruta + ".x", l.getX());
        datos.set(ruta + ".y", l.getY());
        datos.set(ruta + ".z", l.getZ());
        datos.set(ruta + ".yaw", l.getYaw());
        datos.set(ruta + ".pitch", l.getPitch());
        guardar();
    }

    public Location leerLugar(String ruta) {
        ConfigurationSection s = datos.getConfigurationSection(ruta);
        if (s == null) return null;
        World mundo = Bukkit.getWorld(s.getString("mundo", ""));
        if (mundo == null) return null;
        return new Location(mundo, s.getDouble("x"), s.getDouble("y"), s.getDouble("z"),
                (float) s.getDouble("yaw"), (float) s.getDouble("pitch"));
    }

    @Override
    public boolean onCommand(CommandSender emisor, Command comando, String etiqueta, String[] args) {
        String nombre = comando.getName();
        if (nombre.equals("gestioncomandos") || nombre.equals("setspawn") || nombre.equals("bando")) {
            if (!emisor.isOp()) {
                error(emisor, "Solo los OP pueden usar este comando.");
                return true;
            }
        } else if (emisor instanceof Player && !activo(nombre)) {
            error(emisor, "Ese comando está desactivado en este servidor.");
            return true;
        }

        if (CHOCAN_CON_VANILLA.contains(nombre)) return mensajes.enviar(emisor, args);
        if (nombre.equals("r")) return mensajes.responder(emisor, args);
        if (nombre.equals("bando")) return bandos.comando(emisor, args);

        if (!(emisor instanceof Player jugador)) {
            error(emisor, "Este comando solo se puede usar dentro del juego.");
            return true;
        }
        switch (nombre) {
            case "gestioncomandos" -> menu.abrir(jugador);
            case "tpa" -> { return tpa.pedir(jugador, args, false); }
            case "tpahere" -> { return tpa.pedir(jugador, args, true); }
            case "tpaccept" -> tpa.responder(jugador, args, true);
            case "tpdeny" -> tpa.responder(jugador, args, false);
            case "tpacancel" -> tpa.cancelar(jugador);
            case "tptoggle" -> tpa.alternarBloqueo(jugador);
            case "home" -> casas.ir(jugador, args);
            case "sethome" -> casas.fijar(jugador, args);
            case "delhome" -> { return casas.borrar(jugador, args); }
            case "homes" -> casas.listar(jugador);
            case "spawn" -> casas.spawn(jugador);
            case "setspawn" -> casas.fijarSpawn(jugador);
            case "back" -> teletransporte.volver(jugador);
            case "base" -> bandos.irBase(jugador);
            case "setbase" -> bandos.cambiarBase(jugador, args, false);
            case "delbase" -> bandos.cambiarBase(jugador, args, true);
            default -> { return false; }
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender emisor, Command comando, String alias, String[] args) {
        if (args.length == 0) return List.of();
        String inicio = args[args.length - 1].toLowerCase(Locale.ROOT);
        List<String> opciones = new ArrayList<>();
        String nombre = comando.getName();
        if (nombre.equals("bando")) {
            if (emisor.isOp()) opciones.addAll(bandos.completar(args));
        } else if (nombre.equals("setbase") || nombre.equals("delbase")) {
            if (args.length == 1 && emisor.isOp()) opciones.addAll(bandos.ids());
        } else if (args.length == 1 && (nombre.equals("home") || nombre.equals("delhome"))
                && emisor instanceof Player p) {
            opciones.addAll(casas.nombres(p));
        } else if (args.length == 1 && (nombre.startsWith("tpa") || nombre.equals("tpdeny")
                || CHOCAN_CON_VANILLA.contains(nombre)) && !nombre.equals("tpacancel")) {
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (!(emisor instanceof Player yo) || yo.canSee(p)) opciones.add(p.getName());
            }
        }
        opciones.removeIf(o -> !o.toLowerCase(Locale.ROOT).startsWith(inicio));
        return opciones;
    }

    /** Fuerza que /msg, /tell y /w usen este plugin en vez de los de Minecraft. */
    @EventHandler
    public void alEscribirComando(PlayerCommandPreprocessEvent e) {
        String[] partes = e.getMessage().substring(1).split(" ", 2);
        String base = partes[0].toLowerCase(Locale.ROOT).replaceFirst("^minecraft:", "");
        if (CHOCAN_CON_VANILLA.contains(base)) {
            e.setMessage("/comandossencillos:" + base + (partes.length > 1 ? " " + partes[1] : ""));
        }
    }

    /** Oculta del autocompletado lo que el jugador no puede usar. */
    @EventHandler
    public void alEnviarComandos(PlayerCommandSendEvent e) {
        boolean op = e.getPlayer().isOp();
        Set<String> propios = getDescription().getCommands().keySet();
        e.getCommands().removeIf(etiqueta -> {
            String base = etiqueta.substring(etiqueta.indexOf(':') + 1);
            if (!propios.contains(base)) return false;
            if (base.equals("gestioncomandos") || base.equals("setspawn") || base.equals("bando")) return !op;
            return !activo(base);
        });
    }
}
