package org.unitedlands.trade.commands.handlers.admin.dropoffpoints;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.annotations.UnitedSubCommand;
import org.unitedlands.registrars.command.UnitedCommandExecutor;
import org.unitedlands.trade.UnitedTrade;
import org.unitedlands.trade.classes.DropoffPoint;
import org.unitedlands.trade.classes.TradePoint;
import org.unitedlands.utils.United;

@UnitedSubCommand(
        parent = CmdTradeAdminDropoffPoints.class,
        name = "create",
        description = "Creates a dropoff point for a trade point at your location",
        usage = "/uta dropoffpoints create <tradepoint>",
        playerOnly = true
)
public class CmdTradeAdminDropoffPointsCreate implements UnitedCommandExecutor {

    @Override
    public List<String> handleTab(CommandSender sender, String[] args) {
        if (args.length == 1)
            return UnitedTrade.instance().getTradePointManager().getNames();
        return new ArrayList<>();
    }

    @Override
    public void handleCommand(CommandSender sender, String[] args) {

        if (args.length != 1) {
            sendUsage(sender);
            return;
        }

        var plugin = UnitedTrade.instance();

        var tradepointName = args[0];
        TradePoint tradePoint = plugin.getTradePointManager().get(tradepointName);
        if (tradePoint == null) {
            United.messenger().send(sender, "errors.unknown-tradepoint");
            return;
        }

        var player = (Player) sender;

        DropoffPoint dropoffPoint = new DropoffPoint();
        dropoffPoint.setId(UUID.randomUUID());
        dropoffPoint.setTradepointId(tradePoint.getId());
        dropoffPoint.setLocation(player.getLocation());
        dropoffPoint.setFacing(player.getFacing().getOppositeFace().toString());

        if (!plugin.getDropoffPointManager().register(dropoffPoint)) {
            United.messenger().send(sender, "errors.point-already-exists");
            return;
        }
        plugin.getDropoffPointManager().save(dropoffPoint, sender);

        dropoffPoint.spawnChest();
    }

}
