package org.unitedlands.trade.commands.handlers.admin.tradepoints;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.annotations.UnitedSubCommand;
import org.unitedlands.registrars.command.UnitedCommandExecutor;
import org.unitedlands.trade.UnitedTrade;
import org.unitedlands.utils.United;

@UnitedSubCommand(
        parent = CmdTradeAdminTradePoints.class,
        name = "restock",
        description = "Restocks the closest trade point",
        usage = "/uta tradepoints restock",
        playerOnly = true
)
public class CmdTradeAdminTradePointsRestock implements UnitedCommandExecutor {

    @Override
    public void handleCommand(CommandSender sender, String[] args) {

        if (args.length != 0) {
            sendUsage(sender);
            return;
        }

        Player player = (Player) sender;

        var tradePoint = UnitedTrade.instance().getTradePointManager().getClosestTradepointInRadius(player.getLocation(), 2);
        if (tradePoint == null) {
            United.messenger().send(sender, "errors.no-close-tradepoint");
            return;
        }

        tradePoint.restock();
    }

}
