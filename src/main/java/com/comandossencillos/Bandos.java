package com.comandossencillos;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import static com.comandossencillos.ComandosSencillos.error;
import static com.comandossencillos.ComandosSencillos.ok;

/** Bandos: se muestran como prefijo usando equipos del marcador principal. */
final class Bandos implements Listener {
    private static final String EQUIPO = "cs_";
    private static final Map<String, NamedTextColor> COLORES = new LinkedHashMap<>();
    static {
        COLORES.put("rojo", NamedTextColor.RED);
        COLORES.put("azul", NamedTextColor.BLUE);
        COLORES.put("verde", NamedTextColor.GREEN);
        COLORES.put("amarillo", NamedTextColor.YELLOW);
        COLORES.put("naranja", NamedTextColor.GOLD);
        COLORES.put("morado", NamedTextColor.DARK_PURPLE);
        COLORES.put("rosa", NamedTextColor.LIGHT_PURPLE);
        COLORES.put("celeste", NamedTextColor.AQUA);
        COLORES.put("blanco", NamedTextColor.WHITE);
        COLORES.put("gris", NamedTextColor.GRAY);
        COLORES.put("negro", NamedTextColor.BLACK);
    }

    record Ficha(String id, String nombre, String color) {}

    private final ComandosSencillos plugin;
    private final Teletransporte tp;
    /** Copia en memoria para los placeholders, que pueden consultarse fuera del hilo principal. */
    private volatile Map<UUID, Ficha> fichas = Map.of();

    Ficha ficha(UUID jugador) { return fichas.get(jugador); }

    private void actualizarFichas() {
        Map<UUID, Ficha> nuevas = new java.util.HashMap<>();
        for (String uuid : claves("miembros")) {
            String id = plugin.datos().getString("miembros." + uuid);
            NamedTextColor color = COLORES.getOrDefault(
                    plugin.datos().getString("bandos." + id + ".color"), NamedTextColor.WHITE);
            nuevas.put(UUID.fromString(uuid), new Ficha(id,
                    plugin.datos().getString("bandos." + id + ".nombre", id), codigo(color)));
        }
        fichas = nuevas;
    }

    private static String codigo(NamedTextColor c) {
        // El orden de esta cadena es el de los códigos de color de Minecraft (0-f).
        List<NamedTextColor> orden = List.of(NamedTextColor.BLACK, NamedTextColor.DARK_BLUE,
                NamedTextColor.DARK_GREEN, NamedTextColor.DARK_AQUA, NamedTextColor.DARK_RED,
                NamedTextColor.DARK_PURPLE, NamedTextColor.GOLD, NamedTextColor.GRAY,
                NamedTextColor.DARK_GRAY, NamedTextColor.BLUE, NamedTextColor.GREEN,
                NamedTextColor.AQUA, NamedTextColor.RED, NamedTextColor.LIGHT_PURPLE,
                NamedTextColor.YELLOW, NamedTextColor.WHITE);
        return "§" + "0123456789abcdef".charAt(orden.indexOf(c));
    }

    Bandos(ComandosSencillos plugin, Teletransporte tp) {
        this.plugin = plugin;
        this.tp = tp;
    }

    boolean mismoBando(UUID a, UUID b) {
        Ficha fa = ficha(a), fb = ficha(b);
        return fa != null && fb != null && fa.id().equals(fb.id());
    }

    private boolean esLider(Player p, String id) {
        return p.getUniqueId().toString().equals(plugin.datos().getString("bandos." + id + ".lider"));
    }

    private void quitarLiderazgo(UUID jugador) {
        for (String id : claves("bandos")) {
            if (jugador.toString().equals(plugin.datos().getString("bandos." + id + ".lider"))) {
                plugin.datos().set("bandos." + id + ".lider", null);
            }
        }
    }

    void irBase(Player p) {
        Ficha f = ficha(p.getUniqueId());
        if (f == null) {
            error(p, "No perteneces a ningún bando.");
            return;
        }
        Location base = plugin.leerLugar("bandos." + f.id() + ".base");
        if (base == null) error(p, "Tu bando todavía no tiene base.");
        else tp.ir(p, () -> base);
    }

    /** /setbase y /delbase: el líder sobre su bando; un OP sobre cualquiera. */
    void cambiarBase(Player p, String[] args, boolean borrar) {
        Ficha f = ficha(p.getUniqueId());
        String id = args.length > 0 ? args[0].toLowerCase(Locale.ROOT) : f == null ? null : f.id();
        if (id == null || !claves("bandos").contains(id)) {
            error(p, "Ese bando no existe o no perteneces a ninguno.");
        } else if (!p.isOp() && !esLider(p, id)) {
            error(p, "Solo el líder del bando puede cambiar la base.");
        } else if (borrar) {
            plugin.datos().set("bandos." + id + ".base", null);
            plugin.guardar();
            ok(p, "Base borrada.");
        } else {
            plugin.guardarLugar("bandos." + id + ".base", p.getLocation());
            ok(p, "Base del bando " + id + " guardada.");
        }
    }

    List<String> ids() { return claves("bandos"); }

    private List<String> claves(String ruta) {
        ConfigurationSection s = plugin.datos().getConfigurationSection(ruta);
        return s == null ? new ArrayList<>() : new ArrayList<>(s.getKeys(false));
    }

    /** Reconstruye todos los equipos a partir de datos.yml. */
    void refrescar() {
        actualizarFichas();
        Scoreboard marcador = Bukkit.getScoreboardManager().getMainScoreboard();
        for (Team t : new ArrayList<>(marcador.getTeams())) {
            if (t.getName().startsWith(EQUIPO)) t.unregister();
        }
        // Con TAB y PlaceholderAPI, el prefijo lo pinta TAB.
        if (Bukkit.getPluginManager().getPlugin("TAB") != null
                && Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) return;
        for (String id : claves("bandos")) {
            Team t = marcador.registerNewTeam(EQUIPO + id);
            NamedTextColor color = COLORES.getOrDefault(
                    plugin.datos().getString("bandos." + id + ".color"), NamedTextColor.WHITE);
            t.prefix(Component.text("[" + plugin.datos().getString("bandos." + id + ".nombre", id) + "] ", color));
        }
        for (String uuid : claves("miembros")) {
            Team t = marcador.getTeam(EQUIPO + plugin.datos().getString("miembros." + uuid));
            String nombre = Bukkit.getOfflinePlayer(UUID.fromString(uuid)).getName();
            if (t != null && nombre != null) t.addEntry(nombre);
        }
    }

    @EventHandler
    public void alEntrar(PlayerJoinEvent e) { refrescar(); }

    boolean comando(CommandSender s, String[] args) {
        if (args.length == 0) return false;
        String accion = args[0].toLowerCase(Locale.ROOT);
        switch (accion) {
            case "crear" -> {
                if (args.length < 3) return false;
                String id = args[1].toLowerCase(Locale.ROOT);
                String color = args[2].toLowerCase(Locale.ROOT);
                String nombre = args.length > 3
                        ? String.join(" ", java.util.Arrays.copyOfRange(args, 3, args.length)) : args[1];
                if (!id.matches("[a-z0-9_-]{1,16}")) error(s, "ID no válido: letras, números, _ o - (máximo 16).");
                else if (claves("bandos").contains(id)) error(s, "Ese bando ya existe.");
                else if (!COLORES.containsKey(color)) error(s, "Colores: " + String.join(", ", COLORES.keySet()));
                else if (nombre.length() > 24) error(s, "El nombre no puede pasar de 24 caracteres.");
                else {
                    plugin.datos().set("bandos." + id + ".nombre", nombre);
                    plugin.datos().set("bandos." + id + ".color", color);
                    aplicar();
                    ok(s, "Bando '" + nombre + "' creado.");
                }
            }
            case "borrar" -> {
                if (args.length != 2) return false;
                String id = args[1].toLowerCase(Locale.ROOT);
                if (!claves("bandos").contains(id)) error(s, "Ese bando no existe.");
                else {
                    plugin.datos().set("bandos." + id, null);
                    for (String uuid : claves("miembros")) {
                        if (id.equals(plugin.datos().getString("miembros." + uuid))) {
                            plugin.datos().set("miembros." + uuid, null);
                        }
                    }
                    aplicar();
                    ok(s, "Bando borrado.");
                }
            }
            case "asignar" -> {
                if (args.length != 3) return false;
                OfflinePlayer p = buscar(args[1]);
                String id = args[2].toLowerCase(Locale.ROOT);
                if (p == null) error(s, "Ese jugador nunca ha entrado al servidor.");
                else if (!claves("bandos").contains(id)) error(s, "Ese bando no existe.");
                else {
                    if (!id.equals(plugin.datos().getString("miembros." + p.getUniqueId()))) {
                        quitarLiderazgo(p.getUniqueId());
                    }
                    plugin.datos().set("miembros." + p.getUniqueId(), id);
                    aplicar();
                    ok(s, p.getName() + " asignado al bando " + id + ".");
                }
            }
            case "quitar" -> {
                if (args.length != 2) return false;
                OfflinePlayer p = buscar(args[1]);
                if (p == null || !claves("miembros").contains(p.getUniqueId().toString())) {
                    error(s, "Ese jugador no está en ningún bando.");
                } else {
                    quitarLiderazgo(p.getUniqueId());
                    plugin.datos().set("miembros." + p.getUniqueId(), null);
                    aplicar();
                    ok(s, p.getName() + " ya no tiene bando.");
                }
            }
            case "lider" -> {
                if (args.length != 3) return false;
                String id = args[1].toLowerCase(Locale.ROOT);
                OfflinePlayer p = buscar(args[2]);
                if (!claves("bandos").contains(id)) error(s, "Ese bando no existe.");
                else if (p == null) error(s, "Ese jugador nunca ha entrado al servidor.");
                else {
                    // Si venía de otro bando, deja de ser líder allí y pasa a este.
                    quitarLiderazgo(p.getUniqueId());
                    plugin.datos().set("miembros." + p.getUniqueId(), id);
                    plugin.datos().set("bandos." + id + ".lider", p.getUniqueId().toString());
                    aplicar();
                    ok(s, p.getName() + " es el líder del bando " + id + ".");
                }
            }
            case "lista" -> {
                if (claves("bandos").isEmpty()) error(s, "No hay bandos creados.");
                for (String id : claves("bandos")) {
                    List<String> miembros = new ArrayList<>();
                    for (String uuid : claves("miembros")) {
                        if (id.equals(plugin.datos().getString("miembros." + uuid))) {
                            boolean lider = uuid.equals(plugin.datos().getString("bandos." + id + ".lider"));
                            miembros.add((lider ? "★ " : "")
                                    + Bukkit.getOfflinePlayer(UUID.fromString(uuid)).getName());
                        }
                    }
                    ok(s, id + " (" + plugin.datos().getString("bandos." + id + ".nombre") + "): "
                            + (miembros.isEmpty() ? "sin miembros" : String.join(", ", miembros)));
                }
            }
            default -> { return false; }
        }
        return true;
    }

    private void aplicar() {
        plugin.guardar();
        refrescar();
    }

    private static OfflinePlayer buscar(String nombre) {
        OfflinePlayer p = Bukkit.getPlayerExact(nombre);
        return p != null ? p : Bukkit.getOfflinePlayerIfCached(nombre);
    }

    List<String> completar(String[] args) {
        if (args.length == 1) return new ArrayList<>(List.of("crear", "borrar", "asignar", "quitar", "lider", "lista"));
        String accion = args[0].toLowerCase(Locale.ROOT);
        if (args.length == 2 && (accion.equals("borrar") || accion.equals("lider"))) return claves("bandos");
        if (args.length == 3 && accion.equals("lider")) {
            List<String> nombres = new ArrayList<>();
            Bukkit.getOnlinePlayers().forEach(p -> nombres.add(p.getName()));
            return nombres;
        }
        if (args.length == 2 && (accion.equals("asignar") || accion.equals("quitar"))) {
            List<String> nombres = new ArrayList<>();
            Bukkit.getOnlinePlayers().forEach(p -> nombres.add(p.getName()));
            return nombres;
        }
        if (args.length == 3 && accion.equals("asignar")) return claves("bandos");
        if (args.length == 3 && accion.equals("crear")) return new ArrayList<>(COLORES.keySet());
        return new ArrayList<>();
    }
}
