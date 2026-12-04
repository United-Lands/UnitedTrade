package org.unitedlands.trade.commands.handlers.admin.tradepoints;

import java.util.UUID;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.annotations.UnitedSubCommand;
import org.unitedlands.registrars.command.UnitedCommandExecutor;
import org.unitedlands.trade.UnitedTrade;
import org.unitedlands.utils.United;
import org.unitedlands.trade.classes.TradePoint;

@UnitedSubCommand(
        parent = CmdTradeAdminTradePoints.class,
        name = "create",
        description = "Creates a trade point at your location",
        usage = "/uta tradepoints create <name>",
        playerOnly = true
)
public class CmdTradeAdminTradePointsCreate implements UnitedCommandExecutor {

    @Override
    public void handleCommand(CommandSender sender, String[] args) {

        if (args.length != 1) {
            sendUsage(sender);
            return;
        }

        var plugin = UnitedTrade.instance();
        var name = args[0];
        var player = (Player) sender;

        TradePoint tradePoint = new TradePoint();
        tradePoint.setId(UUID.randomUUID());
        tradePoint.setName(name);
        tradePoint.setOwnerName("NPC_Trader");
        tradePoint.setLocation(player.getLocation());
        tradePoint.setFacing(player.getFacing().getOppositeFace().toString());

        if (!plugin.getTradePointManager().register(tradePoint)) {
            United.messenger().send(sender, "errors.point-already-exists");
            return;
        }
        plugin.getTradePointManager().save(tradePoint, sender);

        tradePoint.spawnLectern();
    }

}
