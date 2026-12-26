package com.comandossencillos;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

final class MenuGestion implements Listener {
    /** Interruptores del menú. */
    private static final List<String> FUNCIONES = List.of(
            "tpa", "tpahere", "tptoggle", "msg", "r",
            "home", "sethome", "delhome", "spawn", "back", "base");

    private static final class Menu implements InventoryHolder {
        private Inventory inventario;
        @Override public Inventory getInventory() { return inventario; }
    }

    private final ComandosSencillos plugin;

    MenuGestion(ComandosSencillos plugin) { this.plugin = plugin; }

    void abrir(Player p) {
        Menu menu = new Menu();
        menu.inventario = Bukkit.createInventory(menu, 18, Component.text("Gestión de comandos"));
        pintar(menu.inventario);
        p.openInventory(menu.inventario);
    }

    private void pintar(Inventory inv) {
        for (int i = 0; i < FUNCIONES.size(); i++) {
            String f = FUNCIONES.get(i);
            boolean activo = plugin.activo(f);
            ItemStack item = new ItemStack(activo ? Material.LIME_DYE : Material.GRAY_DYE);
            ItemMeta meta = item.getItemMeta();
            String titulo = switch (f) {
                case "msg" -> "/msg /tell /w";
                case "home" -> "/home /homes";
                case "base" -> "/base /setbase /delbase";
                default -> "/" + f;
            };
            meta.displayName(texto(titulo, activo ? NamedTextColor.GREEN : NamedTextColor.RED));
            meta.lore(List.of(
                    texto(activo ? "Activado" : "Desactivado", NamedTextColor.GRAY),
                    texto("Clic para cambiar", NamedTextColor.YELLOW)));
            item.setItemMeta(meta);
            inv.setItem(i, item);
        }
    }

    private static Component texto(String t, NamedTextColor color) {
        return Component.text(t, color).decoration(TextDecoration.ITALIC, false);
    }

    @EventHandler
    public void alHacerClic(InventoryClickEvent e) {
        if (!(e.getView().getTopInventory().getHolder() instanceof Menu)) return;
        e.setCancelled(true);
        if (!(e.getWhoClicked() instanceof Player p) || !p.isOp()) return;
        int hueco = e.getRawSlot();
        if (hueco < 0 || hueco >= FUNCIONES.size()) return;
        plugin.alternar(FUNCIONES.get(hueco));
        pintar(e.getView().getTopInventory());
    }

    @EventHandler
    public void alArrastrar(InventoryDragEvent e) {
        if (e.getView().getTopInventory().getHolder() instanceof Menu) e.setCancelled(true);
    }
}
