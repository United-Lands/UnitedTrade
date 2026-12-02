package org.unitedlands.trade.listeners;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.unitedlands.UnitedLib;
import org.unitedlands.trade.UnitedTrade;
import org.unitedlands.trade.classes.ShopPoint;
import org.unitedlands.utils.United;

public class InventoryListener implements Listener {


    @EventHandler
    public void onInventoryClickEvent(InventoryClickEvent event) {

        if (event.getInventory().getHolder() instanceof ShopPoint shopPoint) {

            event.setCancelled(true);

            var inventory = event.getInventory();

            if (event.getRawSlot() < inventory.getSize()) {

                var item = inventory.getItem(event.getRawSlot());
                if (item != null && item.getType() != Material.AIR) {
                    
                    var meta = item.getItemMeta();
                    PersistentDataContainer pdc = meta.getPersistentDataContainer();
                    var price = pdc.get(new NamespacedKey(UnitedTrade.instance(), "shopitem.price"),
                            PersistentDataType.DOUBLE);
                    if (price == null)
                        return;

                    Player player = (Player) event.getWhoClicked();
                    var economy = UnitedTrade.instance().getEconomyProvider();

                    if (price > 0 && economy.getPlayerBalance(player) < price) {
                        United.messenger().send(player, "shop.insufficient-funds");
                        return;
                    }

                    var itemFactory = UnitedLib.getInstance().getItemFactory();
                    var itemId = itemFactory.getFilterName(item);
                    var newItem = itemFactory.getItemStack(itemId, item.getAmount());
                    if (newItem == null) {
                        United.logger().error("Could not create instance of " + itemId);
                        return;
                    }

                    if (price > 0 && !economy.takeMoneyFromPlayer(player, price,
                            United.messenger().get("transactions.shop-purchase"))) {
                        United.messenger().send(player, "shop.insufficient-funds");
                        return;
                    }

                    var leftOver = player.getInventory().addItem(newItem);
                    if (!leftOver.isEmpty())
                        for (var leftoverItemEntry : leftOver.entrySet())
                            shopPoint.getLocation().getWorld().dropItemNaturally(shopPoint.getLocation(),
                                    leftoverItemEntry.getValue());

                    inventory.setItem(event.getRawSlot(), new ItemStack(Material.AIR));
                }
            }
        }
    }

    @EventHandler
    public void onInventoryDragEvent(InventoryDragEvent event) {

        if (!(event.getInventory().getHolder() instanceof ShopPoint))
            return;

        var topSize = event.getInventory().getSize();
        for (var rawSlot : event.getRawSlots()) {
            if (rawSlot < topSize) {
                event.setCancelled(true);
                return;
            }
        }
    }

    @EventHandler
    public void onInventoryCloseEvent(InventoryCloseEvent event) {

        if (event.getInventory().getHolder() instanceof ShopPoint shopPoint) {
            var player = (Player) event.getPlayer();

            String remainingTime = United.formatter().formatDuration(shopPoint.getTimeToRefresh(player));
            United.messenger().send(player, "shop.remaining-time", remainingTime);
        }

    }

}
