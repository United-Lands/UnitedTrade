package org.unitedlands.trade.managers;

import java.io.File;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.unitedlands.trade.UnitedTrade;
import org.unitedlands.trade.classes.PlacedPoint;
import org.unitedlands.trade.utils.JsonUtils;
import org.unitedlands.trade.utils.PointValidation;
import org.unitedlands.utils.United;

public abstract class PointManager<T extends PlacedPoint> {

    private record BlockKey(UUID worldId, int x, int y, int z) {

        static BlockKey of(Location location) {
            return new BlockKey(location.getWorld().getUID(), location.getBlockX(), location.getBlockY(),
                    location.getBlockZ());
        }

        static BlockKey of(Block block) {
            return new BlockKey(block.getWorld().getUID(), block.getX(), block.getY(), block.getZ());
        }
    }

    private final Class<T> type;
    private final String folder;
    private final String label;

    private Map<UUID, T> pointsById = new LinkedHashMap<>();
    private Map<BlockKey, T> pointsByBlock = new HashMap<>();

    protected PointManager(Class<T> type, String folder, String label) {
        this.type = type;
        this.folder = folder;
        this.label = label;
    }

    public void load() {
        Map<UUID, T> byId = new LinkedHashMap<>();
        Map<BlockKey, T> byBlock = new HashMap<>();

        for (var entry : JsonUtils.loadAll(getDirectory(), type).entrySet()) {
            var file = entry.getKey();
            var point = entry.getValue();
            try {
                var error = PointValidation.validate(point.getId(), point.getLocation(), point.getFacing());
                if (error == null && byId.containsKey(point.getId()))
                    error = "duplicate id " + point.getId();
                if (error == null && byBlock.containsKey(BlockKey.of(point.getLocation())))
                    error = "another " + label + " already uses this block";
                if (error != null) {
                    United.logger().error("Skipping " + label + " file " + file.getName() + ": " + error);
                    continue;
                }
                point.spawnBlock();
                byId.put(point.getId(), point);
                byBlock.put(BlockKey.of(point.getLocation()), point);
            } catch (Exception ex) {
                United.logger().error("Skipping " + label + " file " + file.getName() + ": " + JsonUtils.describe(ex));
            }
        }

        pointsById = byId;
        pointsByBlock = byBlock;

        United.logger().info("Loaded " + pointsById.size() + " " + label + "s.");
    }

    public void save(T point) {
        UnitedTrade.instance().getDataWriter().save(getFile(point), point);
    }

    public void save(T point, CommandSender sender) {
        UnitedTrade.instance().getDataWriter().save(getFile(point), point,
                success -> United.messenger().send(sender, success ? "save-success" : "save-error"));
    }

    public void delete(T point, CommandSender sender) {
        UnitedTrade.instance().getDataWriter().delete(getFile(point),
                success -> United.messenger().send(sender, success ? "file-delete-success" : "file-delete-error"));
    }

    public boolean register(T point) {
        var key = BlockKey.of(point.getLocation());
        if (pointsById.containsKey(point.getId()) || pointsByBlock.containsKey(key))
            return false;
        pointsById.put(point.getId(), point);
        pointsByBlock.put(key, point);
        return true;
    }

    public boolean unregister(T point) {
        var removed = pointsById.remove(point.getId());
        if (removed == null)
            return false;
        pointsByBlock.remove(BlockKey.of(removed.getLocation()), removed);
        return true;
    }

    public T get(UUID id) {
        if (id == null)
            return null;
        return pointsById.get(id);
    }

    public T getAt(Block block) {
        if (block == null)
            return null;
        return pointsByBlock.get(BlockKey.of(block));
    }

    public T getClosest(Location location, double radius) {
        T closest = null;
        for (var point : pointsById.values()) {
            if (!location.getWorld().equals(point.getLocation().getWorld()))
                continue;
            var distance = point.getLocation().distance(location);
            if (distance <= radius) {
                radius = distance;
                closest = point;
            }
        }
        return closest;
    }

    public Collection<T> getAll() {
        return Collections.unmodifiableCollection(pointsById.values());
    }

    private File getDirectory() {
        return new File(UnitedTrade.instance().getDataFolder(), folder);
    }

    private File getFile(T point) {
        return new File(getDirectory(), point.getId() + ".json");
    }
}
