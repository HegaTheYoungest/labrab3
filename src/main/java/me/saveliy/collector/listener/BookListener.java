package me.saveliy.collector.listener;

import me.saveliy.collector.CollectorPlugin;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

public class BookListener implements Listener {

    private final CollectorPlugin plugin;

    public BookListener(CollectorPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onBookUse(PlayerInteractEvent event) {
        Action action = event.getAction();

        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        ItemStack item = event.getItem();

        if (!plugin.isCollectorBook(item)) {
            return;
        }

        if (!plugin.isMainCollectorBook(item)) {
            return;
        }

        Player player = event.getPlayer();
        event.setCancelled(true);
        plugin.openMainMenu(player);
    }

    @EventHandler
    public void onMenuClick(InventoryClickEvent event) {
        String title = event.getView().getTitle();
        Player player = (Player) event.getWhoClicked();

        // ГЛАВНОЕ МЕНЮ
        if (title.equals("§8Коллекционер")) {
            event.setCancelled(true);

            if (event.getCurrentItem() == null) return;
            if (event.getCurrentItem().getItemMeta() == null) return;
            if (!event.getCurrentItem().getItemMeta().hasDisplayName()) return;

            String name = event.getCurrentItem().getItemMeta().getDisplayName();

            switch (name) {
                case "§aУровень 1" -> plugin.openLevelMenu(player, 1);

                case "§aУровень 2" -> plugin.openLevelMenu(player, 2);
                case "§7Уровень 2" -> player.sendMessage("§cУровень 2 пока закрыт.");

                case "§aУровень 3" -> plugin.openLevelMenu(player, 3);
                case "§7Уровень 3" -> player.sendMessage("§cУровень 3 пока закрыт.");

                case "§aУровень 4" -> plugin.openLevelMenu(player, 4);
                case "§7Уровень 4" -> player.sendMessage("§cУровень 4 пока закрыт.");

                case "§aУровень 5" -> plugin.openLevelMenu(player, 5);
                case "§7Уровень 5" -> player.sendMessage("§cУровень 5 пока закрыт.");
            }

            return;
        }

        // МЕНЮ УРОВНЯ
        if (title.startsWith("§8Уровень ")) {
            event.setCancelled(true);

            if (event.getCurrentItem() == null) return;
            if (event.getCurrentItem().getItemMeta() == null) return;
            if (!event.getCurrentItem().getItemMeta().hasDisplayName()) return;

            String name = event.getCurrentItem().getItemMeta().getDisplayName();

            if (name.equals("§fНазад")) {
                plugin.openMainMenu(player);
            }
        }
    }
}