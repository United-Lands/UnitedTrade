package org.unitedlands.trade.commands.handlers.admin.tradepoints;

import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.annotations.UnitedSubCommand;
import org.unitedlands.registrars.command.UnitedCommandExecutor;
import org.unitedlands.trade.UnitedTrade;
import org.unitedlands.utils.United;

@UnitedSubCommand(
        parent = CmdTradeAdminTradePoints.class,
        name = "remove",
        description = "Removes the closest trade point",
        usage = "/uta tradepoints remove",
        playerOnly = true
)
public class CmdTradeAdminTradePointsRemove implements UnitedCommandExecutor {

    @Override
    public void handleCommand(CommandSender sender, String[] args) {

        if (args.length != 0) {
            sendUsage(sender);
            return;
        }

        var plugin = UnitedTrade.instance();
        Player player = (Player) sender;

        var tradePoint = plugin.getTradePointManager().getClosestTradepointInRadius(player.getLocation(), 2);
        if (tradePoint == null) {
            United.messenger().send(sender, "errors.no-close-tradepoint");
            return;
        }

        tradePoint.getLocation().getBlock().setType(Material.AIR);

        plugin.getTradePointManager().unregisterTradePoint(tradePoint);
        plugin.getTradePointManager().deleteFile(tradePoint, sender);
    }

}
