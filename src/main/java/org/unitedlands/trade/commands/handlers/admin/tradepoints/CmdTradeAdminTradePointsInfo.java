package org.unitedlands.trade.commands.handlers.admin.tradepoints;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.annotations.UnitedSubCommand;
import org.unitedlands.registrars.command.UnitedCommandExecutor;
import org.unitedlands.trade.UnitedTrade;
import org.unitedlands.trade.classes.TradePoint;
import org.unitedlands.trade.utils.FieldHelper;
import org.unitedlands.utils.United;

@UnitedSubCommand(
        parent = CmdTradeAdminTradePoints.class,
        name = "info",
        description = "Shows information about the closest trade point",
        usage = "/uta tradepoints info",
        playerOnly = true
)
public class CmdTradeAdminTradePointsInfo implements UnitedCommandExecutor {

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

        United.messenger().sendRaw(player, FieldHelper.getFieldValuesString(TradePoint.class, tradePoint));
    }

}
