package org.unitedlands.trade.managers;

import java.util.List;

import org.unitedlands.trade.classes.TradePoint;

public class TradePointManager extends PointManager<TradePoint> {

    public TradePointManager() {
        super(TradePoint.class, "trade_points", "trade point");
    }

    public void restockAll() {
        for (var tradePoint : getAll()) {
            tradePoint.restock();
        }
    }

    public TradePoint get(String name) {
        if (name == null)
            return null;
        return getAll().stream().filter(t -> name.equalsIgnoreCase(t.getName())).findFirst().orElse(null);
    }

    public List<String> getNames() {
        return getAll().stream().map(TradePoint::getName).toList();
    }

}
