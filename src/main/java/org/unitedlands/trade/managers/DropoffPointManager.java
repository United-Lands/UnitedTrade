package org.unitedlands.trade.managers;

import org.unitedlands.trade.classes.DropoffPoint;

public class DropoffPointManager extends PointManager<DropoffPoint> {

    public DropoffPointManager() {
        super(DropoffPoint.class, "dropoff_points", "dropoff point");
    }

}
