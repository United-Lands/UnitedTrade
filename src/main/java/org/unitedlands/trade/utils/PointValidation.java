package org.unitedlands.trade.utils;

import java.util.Set;
import java.util.UUID;

import org.bukkit.Location;
import org.bukkit.block.BlockFace;

public class PointValidation {

    private static final Set<BlockFace> HORIZONTAL_FACES = Set.of(BlockFace.NORTH, BlockFace.EAST, BlockFace.SOUTH,
            BlockFace.WEST);

    public static String validate(UUID id, Location location, String facing) {
        if (id == null)
            return "missing id";
        if (location == null)
            return "missing location";
        if (!location.isWorldLoaded())
            return "world not loaded";
        if (facing == null)
            return "missing facing";
        try {
            if (!HORIZONTAL_FACES.contains(BlockFace.valueOf(facing)))
                return "facing must be NORTH, EAST, SOUTH or WEST, was " + facing;
        } catch (IllegalArgumentException ex) {
            return "invalid facing " + facing;
        }
        return null;
    }
}
