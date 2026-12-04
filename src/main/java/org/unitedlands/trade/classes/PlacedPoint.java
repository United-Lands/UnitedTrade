package org.unitedlands.trade.classes;

import java.util.UUID;

import org.bukkit.Location;

public interface PlacedPoint {

    UUID getId();

    Location getLocation();

    String getFacing();

    void spawnBlock();
}
