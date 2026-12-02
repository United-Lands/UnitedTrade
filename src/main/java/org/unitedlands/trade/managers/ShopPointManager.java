package org.unitedlands.trade.managers;

import java.io.File;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.unitedlands.trade.UnitedTrade;
import org.unitedlands.trade.classes.ShopPoint;
import org.unitedlands.trade.utils.JsonUtils;
import org.unitedlands.trade.utils.PointValidation;
import org.unitedlands.utils.United;

public class ShopPointManager {

    private Set<ShopPoint> shopPoints = new HashSet<>();

    public void loadShopPoints() {

        shopPoints = new HashSet<>();

        File directory = new File(UnitedTrade.instance().getDataFolder(), "shop_points");
        for (var entry : JsonUtils.loadAll(directory, ShopPoint.class).entrySet()) {
            var file = entry.getKey();
            var shopPoint = entry.getValue();
            try {
                var error = PointValidation.validate(shopPoint.getId(), shopPoint.getLocation(),
                        shopPoint.getFacing());
                if (error != null) {
                    United.logger().error("Skipping shop point file " + file.getName() + ": " + error);
                    continue;
                }
                shopPoint.spawnChest();
                shopPoints.add(shopPoint);
            } catch (Exception ex) {
                United.logger().error("Skipping shop point file " + file.getName() + ": " + JsonUtils.describe(ex));
            }
        }

        United.logger().info("Loaded " + shopPoints.size() + " shop points.");

    }

    public void saveShopPoint(ShopPoint shopPoint, CommandSender sender) {
        UnitedTrade.instance().getDataWriter().save(getFile(shopPoint), shopPoint,
                success -> United.messenger().send(sender, success ? "save-success" : "save-error"));
    }

    public void saveShopPoint(ShopPoint shopPoint) {
        UnitedTrade.instance().getDataWriter().save(getFile(shopPoint), shopPoint);
    }

    public void deleteFile(ShopPoint shopPoint, CommandSender sender) {
        UnitedTrade.instance().getDataWriter().delete(getFile(shopPoint),
                success -> United.messenger().send(sender, success ? "file-delete-success" : "file-delete-error"));
    }

    private File getFile(ShopPoint shopPoint) {
        return new File(new File(UnitedTrade.instance().getDataFolder(), "shop_points"), shopPoint.getId() + ".json");
    }

    public ShopPoint getClosestShopPointInRadius(Location loc, double radius) {
        ShopPoint closestShopPoint = null;
        for (var item : shopPoints) {
            if (!loc.getWorld().equals(item.getLocation().getWorld()))
                continue;
            var dist = item.getLocation().distance(loc);
            if (dist <= radius) {
                radius = dist;
                closestShopPoint = item;
            }
        }

        return closestShopPoint;
    }

    public ShopPoint getShopPoint(UUID id) {
        return shopPoints.stream().filter(t -> t.getId().equals(id)).findFirst().orElse(null);
    }

    public ShopPoint getShopPoint(Block block) {
        for (var shopPoint : shopPoints) {
            if (shopPoint.getLocation().getBlock().equals(block))
                return shopPoint;
        }
        return null;
    }

    public boolean registerShopPoint(ShopPoint dropoffPoint) {
        return shopPoints.add(dropoffPoint);
    }

    public boolean unregisterShopPoint(ShopPoint dropoffPoint) {
        return shopPoints.remove(dropoffPoint);
    }
}
