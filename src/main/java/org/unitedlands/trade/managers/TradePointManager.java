package org.unitedlands.trade.managers;

import java.io.File;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.unitedlands.trade.UnitedTrade;
import org.unitedlands.trade.classes.TradePoint;
import org.unitedlands.trade.utils.JsonUtils;
import org.unitedlands.trade.utils.PointValidation;
import org.unitedlands.utils.United;

public class TradePointManager {

    private Set<TradePoint> tradePoints = new HashSet<>();

    public void loadTradePoints() {

        tradePoints = new HashSet<>();

        File directory = new File(UnitedTrade.instance().getDataFolder(), "trade_points");
        for (var entry : JsonUtils.loadAll(directory, TradePoint.class).entrySet()) {
            var file = entry.getKey();
            var tradePoint = entry.getValue();
            try {
                var error = PointValidation.validate(tradePoint.getId(), tradePoint.getLocation(),
                        tradePoint.getFacing());
                if (error != null) {
                    United.logger().error("Skipping trade point file " + file.getName() + ": " + error);
                    continue;
                }
                tradePoint.spawnLectern();
                tradePoints.add(tradePoint);
            } catch (Exception ex) {
                United.logger().error("Skipping trade point file " + file.getName() + ": " + JsonUtils.describe(ex));
            }
        }

        United.logger().info("Loaded " + tradePoints.size() + " trade points.");

    }

    public void saveTradePoint(TradePoint tradePoint, CommandSender sender) {
        UnitedTrade.instance().getDataWriter().save(getFile(tradePoint), tradePoint,
                success -> United.messenger().send(sender, success ? "save-success" : "save-error"));
    }

    public void saveTradePoint(TradePoint tradePoint) {
        UnitedTrade.instance().getDataWriter().save(getFile(tradePoint), tradePoint);
    }

    public void deleteFile(TradePoint tradePoint, CommandSender sender) {
        UnitedTrade.instance().getDataWriter().delete(getFile(tradePoint),
                success -> United.messenger().send(sender, success ? "file-delete-success" : "file-delete-error"));
    }

    private File getFile(TradePoint tradePoint) {
        return new File(new File(UnitedTrade.instance().getDataFolder(), "trade_points"), tradePoint.getId() + ".json");
    }

    public void restockTradePoints() {
        for (var tradePoint : tradePoints) {
            tradePoint.restock();
        }
    }

    public TradePoint getClosestTradepointInRadius(Location loc, double radius) {
        TradePoint closestTradePoint = null;
        for (var item : tradePoints) {
            if (!loc.getWorld().equals(item.getLocation().getWorld()))
                continue;
            var dist = item.getLocation().distance(loc);
            if (dist <= radius) {
                radius = dist;
                closestTradePoint = item;
            }
        }

        return closestTradePoint;
    }

    public TradePoint getTradePoint(UUID id) {
        if (id == null)
            return null;
        return tradePoints.stream().filter(t -> t.getId().equals(id)).findFirst().orElse(null);
    }

    public TradePoint getTradePoint(String name) {
        return tradePoints.stream().filter(t -> t.getName().equalsIgnoreCase(name)).findFirst().orElse(null);
    }

    public TradePoint getTradePoint(Block block) {
        for (var tradePoint : tradePoints) {
            if (tradePoint.getLocation().getBlock().equals(block))
                return tradePoint;
        }
        return null;
    }

    public List<String> getTradePointNames() {
        return tradePoints.stream().map(TradePoint::getName).collect(Collectors.toList());
    }

    public boolean registerTradePoint(TradePoint tradePoint) {
        return tradePoints.add(tradePoint);
    }

    public boolean unregisterTradePoint(TradePoint tradePoint) {
        return tradePoints.remove(tradePoint);
    }

}
