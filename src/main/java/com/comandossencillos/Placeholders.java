package com.comandossencillos;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;

/** %murcialand_prefijo%, %murcialand_bando% y %murcialand_orden% */
final class Placeholders extends PlaceholderExpansion {
    private final Bandos bandos;

    Placeholders(Bandos bandos) { this.bandos = bandos; }

    @Override public String getIdentifier() { return "murcialand"; }
    @Override public String getAuthor() { return "Murcialand"; }
    @Override public String getVersion() { return "1.0"; }
    @Override public boolean persist() { return true; }

    @Override
    public String onRequest(OfflinePlayer p, String parametro) {
        Bandos.Ficha f = p == null ? null : bandos.ficha(p.getUniqueId());
        return switch (parametro) {
            case "prefijo" -> f == null ? "" : f.color() + "[" + f.nombre() + "] ";
            case "bando" -> f == null ? "§7Sin bando" : f.color() + f.nombre();
            case "orden" -> f == null ? "zzz" : f.id();
            default -> null;
        };
    }
}
