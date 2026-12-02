package org.unitedlands.trade.managers;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.unitedlands.trade.UnitedTrade;
import org.unitedlands.trade.classes.OrderTrackerItem;
import org.unitedlands.trade.classes.TradePoint;
import org.unitedlands.trade.classes.events.TradeOrderCompletedEvent;
import org.unitedlands.trade.classes.events.TradeOrderFailedEvent;
import org.unitedlands.trade.classes.events.TradePointValidationEvent;
import org.unitedlands.trade.utils.JsonUtils;
import org.unitedlands.trade.utils.TradeOrderBookUtil;
import org.unitedlands.utils.United;

import com.google.gson.reflect.TypeToken;

public class OrderTracker {

    private Set<OrderTrackerItem> trackedOrders = new HashSet<>();

    private BukkitTask trackerTask;

    public boolean acceptTradeOrder(Player player, UUID tradePointId, ItemStack book) {

        var order = TradeOrderBookUtil.getOrder(book);
        if (order == null)
            return false;

        var tradePoint = UnitedTrade.instance().getTradePointManager().getTradePoint(tradePointId);
        if (tradePoint == null) {
            United.messenger().send(player, "errors.order-no-longer-available");
            return false;
        }

        if (getTrackedOrder(order.getId()) != null) {
            United.messenger().send(player, "errors.order-already-taken");
            return false;
        }

        var lecternBook = tradePoint.getBook();
        if (lecternBook == null || !TradeOrderBookUtil.isTradeOrderBook(lecternBook)) {
            United.messenger().send(player, "errors.order-no-longer-available");
            return false;
        }
        var lecternOrder = TradeOrderBookUtil.getOrder(lecternBook);
        if (lecternOrder == null || !order.getId().equals(lecternOrder.getId())) {
            United.messenger().send(player, "errors.order-no-longer-available");
            return false;
        }

        var validationEvent = new TradePointValidationEvent(player, tradePoint);
        validationEvent.callEvent();

        if (!validationEvent.isValid()) {
            for (var message : validationEvent.getMessages()) {
                United.messenger().send(player, message);
            }
            return false;
        }

        var timelimit = order.getTimelimit();

        var orderTrackerItem = new OrderTrackerItem(
                order.getId(),
                String.format("%08d", order.getOrderNo()),
                tradePoint.getId(),
                player.getUniqueId(),
                order.getPenalty(),
                System.currentTimeMillis() + timelimit);
        addTrackedOrder(orderTrackerItem);

        tradePoint.removeBook();
        var leftover = player.getInventory().addItem(lecternBook);
        for (var entry : leftover.entrySet()) {
            player.getLocation().getWorld().dropItemNaturally(player.getLocation(), entry.getValue());
        }

        United.messenger().send(player, "tradepoint.order-started", United.formatter().formatDuration(timelimit));
        tradePoint.addPlayerPickupCooldown(player.getUniqueId());

        return true;
    }

    public void addTrackedOrder(OrderTrackerItem item) {
        trackedOrders.add(item);
        saveTrackedOrders();
    }

    public OrderTrackerItem getTrackedOrder(UUID orderId) {
        return trackedOrders.stream().filter(o -> o.getOrderId().equals(orderId)).findFirst().orElse(null);
    }

    public void startTracking() {
        United.logger().info("Starting order tracking...");
        var frequency = UnitedTrade.instance().getConfig().getLong("check-frequency", 1200L);
        trackerTask = new BukkitRunnable() {
            @Override
            public void run() {
                checkTrackedOrders();
            }
        }.runTaskTimer(UnitedTrade.instance(), frequency, frequency);
    }

    public void stopTracking() {
        United.logger().info("Stopping order tracking...");
        if (trackerTask != null)
            trackerTask.cancel();
    }

    protected void checkTrackedOrders() {
        List<OrderTrackerItem> expiredOrders = new ArrayList<>();
        for (var item : trackedOrders) {
            if (System.currentTimeMillis() > item.getEndTime()) {
                expiredOrders.add(item);
            }
        }

        for (var item : expiredOrders) {
            var player = Bukkit.getPlayer(item.getPlayerId());
            if (player == null)
                continue;
            handleExpiredOrder(player, item.getTradepointId(), item.getOrderNo(), item.getPenalty());
            if (player.isOnline()) {
                United.messenger().send(player, "tradepoint.order-failed", item.getOrderNo());
            }
        }

        if (!expiredOrders.isEmpty()) {
            trackedOrders.removeAll(expiredOrders);
            saveTrackedOrders();
        }

        UnitedTrade.instance().getTradePointManager().restockTradePoints();
    }

    public boolean removeTrackedOrder(UUID orderId) {
        var order = trackedOrders.stream().filter(o -> o.getOrderId().equals(orderId)).findFirst().orElse(null);
        if (order == null)
            return false;
        if (trackedOrders.remove(order)) {
            saveTrackedOrders();
            return true;
        }
        return false;
    }

    public void handleExpiredOrder(Player player, UUID tradepointId, String orderNo, double penalty) {
        if (penalty != 0) {
            var success = UnitedTrade.instance().getEconomyProvider().takeMoneyFromPlayer(player, penalty,
                    United.messenger().get("transactions.contract-penalty"));
            if (!success) {
                United.logger().error("Failed to withdraw contract penalty of " + penalty + " from " + player.getName()
                        + " for order " + orderNo + ".");
            }
        }
        TradePoint tradepoint = UnitedTrade.instance().getTradePointManager().getTradePoint(tradepointId);
        (new TradeOrderFailedEvent(player, tradepoint, penalty)).callEvent();
    }

    public TradeOrderCompletedEvent callCompletedEvent(Player player, UUID tradepointId, double payment) {
        TradePoint tradepoint = UnitedTrade.instance().getTradePointManager().getTradePoint(tradepointId);
        var event = new TradeOrderCompletedEvent(player, tradepoint, payment);
        event.callEvent();
        return event;
    }

    public double payoutCompletedOrder(Player player, String orderNo, TradeOrderCompletedEvent event,
            List<ItemStack> barterItems) {

        var bonus = event.getBonus();
        if (bonus != 0) {

            if (bonus > 0) {
                United.messenger().send(player, "checkorder.bonus", 
                    String.format("%,.2f", bonus) + United.messenger().get("currency"), event.getBonusReason());
            } else {
                United.messenger().send(player, "checkorder.malus", 
                    String.format("%,.2f", bonus) + United.messenger().get("currency"), event.getBonusReason());
            }
        }

        var totalPayment = event.getPayment() + event.getBonus();
        double paid = 0d;

        if (totalPayment > 0) {
            var success = UnitedTrade.instance().getEconomyProvider().giveMoneyToPlayer(player, totalPayment,
                    United.messenger().get("transactions.order-payment"));
            if (success) {
                paid = totalPayment;
            } else {
                United.logger().error("Failed to pay " + totalPayment + " to " + player.getName() + " for order "
                        + orderNo + ".");
                United.messenger().send(player, "errors.payout-failed", orderNo);
            }
        }

        if (!barterItems.isEmpty()) {
            for (var item : barterItems) {
                var overflow = player.getInventory().addItem(item);
                for (var set : overflow.entrySet())
                    player.getLocation().getWorld().dropItemNaturally(player.getLocation(), set.getValue());
            }
        }

        return paid;
    }

    public boolean loadTrackedOrders() {

        var filename = "tracked_orders";
        var filePath = File.separator + "orders" + File.separator + filename + ".json";

        File trackedOrdersFile = new File(UnitedTrade.instance().getDataFolder(), filePath);
        if (!trackedOrdersFile.exists())
            return true;

        try {
            Type type = new TypeToken<Set<OrderTrackerItem>>() {
            }.getType();
            Set<OrderTrackerItem> orders = JsonUtils.loadObjectFromFile(trackedOrdersFile, type);
            if (orders == null)
                return true;

            var loaded = new HashSet<OrderTrackerItem>();
            for (var item : orders) {
                if (item == null || item.getOrderId() == null || item.getPlayerId() == null) {
                    United.logger().warning("Skipping invalid entry in " + trackedOrdersFile.getName());
                    continue;
                }
                loaded.add(item);
            }
            trackedOrders = loaded;
            return true;
        } catch (Exception ex) {
            United.logger().error("Could not load tracked orders: " + JsonUtils.describe(ex));
            backupCorruptFile(trackedOrdersFile);
            return false;
        }
    }

    private void backupCorruptFile(File file) {
        var backup = new File(file.getParentFile(), file.getName() + ".corrupt-" + System.currentTimeMillis());
        try {
            Files.copy(file.toPath(), backup.toPath());
            United.logger().warning("Backed up unreadable tracked orders to " + backup.getName()
                    + ". Orders currently in memory are kept and will overwrite " + file.getName() + " on the next save.");
        } catch (IOException ex) {
            United.logger().error("Could not back up " + file.getName() + ": " + JsonUtils.describe(ex));
        }
    }

    public void saveTrackedOrders() {

        var filename = "tracked_orders";
        var filePath = File.separator + "orders" + File.separator + filename + ".json";

        File trackedOrdersFile = new File(UnitedTrade.instance().getDataFolder(), filePath);
        UnitedTrade.instance().getDataWriter().save(trackedOrdersFile, trackedOrders);
    }

}
