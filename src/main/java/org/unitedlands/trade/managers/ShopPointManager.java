package org.unitedlands.trade.managers;

import org.unitedlands.trade.classes.ShopPoint;

public class ShopPointManager extends PointManager<ShopPoint> {

    public ShopPointManager() {
        super(ShopPoint.class, "shop_points", "shop point");
    }

}
