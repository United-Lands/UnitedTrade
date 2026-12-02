package org.unitedlands.trade.managers;

import java.io.File;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.unitedlands.trade.UnitedTrade;
import org.unitedlands.trade.classes.DropoffPoint;
import org.unitedlands.trade.utils.JsonUtils;
import org.unitedlands.trade.utils.PointValidation;
import org.unitedlands.utils.United;

public class DropoffPointManager {


    private Set<DropoffPoint> dropoffPoints = new HashSet<>();

    public void loadDropoffPoints() {

        dropoffPoints = new HashSet<>();

        File directory = new File(UnitedTrade.instance().getDataFolder(), "dropoff_points");
        for (var entry : JsonUtils.loadAll(directory, DropoffPoint.class).entrySet()) {
            var file = entry.getKey();
            var dropoffPoint = entry.getValue();
            try {
                var error = PointValidation.validate(dropoffPoint.getId(), dropoffPoint.getLocation(),
                        dropoffPoint.getFacing());
                if (error != null) {
                    United.logger().error("Skipping dropoff point file " + file.getName() + ": " + error);
                    continue;
                }
                dropoffPoint.spawnChest();
                dropoffPoints.add(dropoffPoint);
            } catch (Exception ex) {
                United.logger().error("Skipping dropoff point file " + file.getName() + ": " + JsonUtils.describe(ex));
            }
        }

        United.logger().info("Loaded " + dropoffPoints.size() + " dropoff points.");

    }

    public void saveDropoffPoint(DropoffPoint dropoffPoint, CommandSender sender) {
        UnitedTrade.instance().getDataWriter().save(getFile(dropoffPoint), dropoffPoint,
                success -> United.messenger().send(sender, success ? "save-success" : "save-error"));
    }

    public void saveDropoffPoint(DropoffPoint dropoffPoint) {
        UnitedTrade.instance().getDataWriter().save(getFile(dropoffPoint), dropoffPoint);
    }

    public void deleteFile(DropoffPoint dropoffPoint, CommandSender sender) {
        UnitedTrade.instance().getDataWriter().delete(getFile(dropoffPoint),
                success -> United.messenger().send(sender, success ? "file-delete-success" : "file-delete-error"));
    }

    private File getFile(DropoffPoint dropoffPoint) {
        return new File(new File(UnitedTrade.instance().getDataFolder(), "dropoff_points"), dropoffPoint.getId() + ".json");
    }

    public DropoffPoint getClosestDropoffPointInRadius(Location loc, double radius) {
        DropoffPoint closestTradePoint = null;
        for (var item : dropoffPoints) {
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

    public DropoffPoint getDropoffPoint(UUID id) {
        return dropoffPoints.stream().filter(t -> t.getId().equals(id)).findFirst().orElse(null);
    }

    public DropoffPoint getDropoffPoint(Block block) {
        for (var dropoffPoint : dropoffPoints) {
            if (dropoffPoint.getLocation().getBlock().equals(block))
                return dropoffPoint;
        }
        return null;
    }

    public boolean registerDropoffPoint(DropoffPoint dropoffPoint) {
        return dropoffPoints.add(dropoffPoint);
    }

    public boolean unregisterDropoffPoint(DropoffPoint dropoffPoint) {
        return dropoffPoints.remove(dropoffPoint);
    }
}
